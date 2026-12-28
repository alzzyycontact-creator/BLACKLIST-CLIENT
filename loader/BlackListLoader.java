import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Enumeration;

/**
 * BlackList Loader: tek dosyalik, bagimliliksiz istemci.
 *
 * Akis: lisans anahtari sorulur -> sunucuda HWID ile dogrulanir (ilk kullanimda
 * cihaza baglanir, sure baslar) -> VIP paketi indirilir (SHA-256 kontroluyle)
 * -> Minecraft mods klasorune kurulur. Kullanici dosyayi elde etmez; loader
 * calistirir. Fabric 1.21.11 profiliyle Minecraft'i baslatmak kullanicinin
 * launcher'ina kalir (cikti bunu soyler).
 *
 * Kullanim:
 *   java -jar loader.jar [--api https://site] [--key BL-XXXX-...]
 *                        [--out yol/blacklist-vip.jar] [--mc-dir yol] [--no-install]
 *
 * Ortam degiskenleri: BLACKLIST_API (varsayilan http://127.0.0.1:8787),
 * BLACKLIST_MC_DIR.
 */
public final class BlackListLoader {

    public static void main(String[] args) throws Exception {
        String api = envOr("BLACKLIST_API", "http://127.0.0.1:8787");
        String cliKey = null;
        Path out = Paths.get("blacklist-vip.jar");
        Path mcDir = null;
        boolean install = true;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--api":
                    api = args[++i];
                    break;
                case "--key":
                    cliKey = args[++i];
                    break;
                case "--out":
                    out = Paths.get(args[++i]);
                    break;
                case "--mc-dir":
                    mcDir = Paths.get(args[++i]);
                    break;
                case "--no-install":
                    install = false;
                    break;
                default:
                    System.err.println("Bilinmeyen arguman: " + args[i]);
                    System.exit(2);
            }
        }
        if (mcDir == null && envOr("BLACKLIST_MC_DIR", null) != null) {
            mcDir = Paths.get(System.getenv("BLACKLIST_MC_DIR"));
        }
        api = api.replaceAll("/+$", "");

        String key = cliKey;
        if (key == null) {
            System.out.print("BlackList lisans anahtari: ");
            System.out.flush();
            BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            String line = in.readLine();
            key = line == null ? "" : line.trim();
        }
        key = key.replaceAll("\\s+", "").toUpperCase();
        if (!key.matches("BL-[0-9A-F-]{39}")) {
            System.out.println("Gecersiz anahtar bicimi (BL-XXXX-... olmali).");
            System.exit(2);
        }

        String hwid = hwid();
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        // 1) Dogrula: anahtar + HWID. Sunucu ilk kullanimda sureyi baslatir.
        String body = "{\"key\":\"" + key + "\",\"hwid\":\"" + hwid + "\"}";
        HttpResponse<String> validation = client.send(
                HttpRequest.newBuilder(URI.create(api + "/api/loader/validate"))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (validation.statusCode() != 200) {
            System.out.println("Dogrulama basarisiz: " + errorMessage(validation.body()));
            System.exit(3);
        }
        String plan = jsonString(validation.body(), "plan");
        String expires = jsonString(validation.body(), "expiresAt");
        System.out.println("Lisans aktif. Paket: " + plan
                + (expires != null ? ", bitis: " + expires : ", lifetime"));

        // 2) Paketi indir (kullanici dosyayi dogrudan gormez/almaz).
        HttpResponse<Path> payload = client.send(
                HttpRequest.newBuilder(URI.create(api + "/api/loader/payload"))
                        .timeout(Duration.ofMinutes(5))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofFile(out));
        if (payload.statusCode() != 200) {
            Files.deleteIfExists(out);
            System.out.println("Paket alinamadi: HTTP " + payload.statusCode());
            System.exit(4);
        }
        String expected = payload.headers().firstValue("X-Checksum-Sha256").orElse(null);
        if (expected != null) {
            String actual = sha256Hex(Files.readAllBytes(out));
            if (!actual.equalsIgnoreCase(expected)) {
                Files.deleteIfExists(out);
                System.out.println("Dogrulama hatasi: dosya ozeti uyusmuyor, indirme silindi.");
                System.exit(5);
            }
            System.out.println("Dosya ozeti dogrulandi (SHA-256).");
        }

        // 3) Kur: mods klasorune kopyala.
        if (install) {
            Path target = modsDir(mcDir).resolve("blacklist-vip.jar");
            Files.createDirectories(target.getParent());
            Files.copy(out, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Kuruldu: " + target);
            Files.deleteIfExists(out);
        } else {
            System.out.println("Paket hazir: " + out.toAbsolutePath());
        }
        System.out.println();
        System.out.println("Simdi Minecraft Launcher'dan Fabric 1.21.11 profilini baslat.");
        System.out.println("BlackList oyunda otomatik yuklenecek. Iyi oyunlar!");
    }

    private static String envOr(String name, String fallback) {
        String v = System.getenv(name);
        return v == null || v.isBlank() ? fallback : v;
    }

    private static Path modsDir(Path mcDir) {
        if (mcDir != null) {
            Path mods = mcDir.resolve("mods");
            Path versioned = mods.resolve("1.21.11");
            return Files.isDirectory(versioned) ? versioned : mods;
        }
        String os = System.getProperty("os.name", "").toLowerCase();
        String home = System.getProperty("user.home", ".");
        Path base;
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            base = Paths.get(appData != null ? appData : home, ".minecraft");
        } else if (os.contains("mac")) {
            base = Paths.get(home, "Library", "Application Support", "minecraft");
        } else {
            base = Paths.get(home, ".minecraft");
        }
        Path mods = base.resolve("mods");
        Path versioned = mods.resolve("1.21.11");
        return Files.isDirectory(versioned) ? versioned : mods;
    }

    private static String hwid() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(System.getProperty("os.name", "")).append('|');
        sb.append(System.getProperty("os.arch", "")).append('|');
        sb.append(System.getProperty("user.name", "")).append('|');
        try {
            sb.append(InetAddress.getLocalHost().getHostName());
        } catch (Exception ignored) {
            // hostname opsiyonel; kalan alanlar yeterli
        }
        try {
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            while (ifs.hasMoreElements()) {
                NetworkInterface n = ifs.nextElement();
                byte[] mac = n.getHardwareAddress();
                if (mac != null && mac.length > 0 && !n.isLoopback()) {
                    for (byte b : mac) {
                        sb.append(String.format("%02X", b));
                    }
                    break;
                }
            }
        } catch (Exception ignored) {
            // MAC opsiyonel
        }
        return sha256Hex(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256Hex(byte[] data) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String jsonString(String body, String field) {
        if (body == null) {
            return null;
        }
        String pattern = "\"" + field + "\"";
        int i = body.indexOf(pattern);
        if (i < 0) {
            return null;
        }
        int colon = body.indexOf(':', i + pattern.length());
        if (colon < 0) {
            return null;
        }
        int q1 = colon + 1;
        while (q1 < body.length() && Character.isWhitespace(body.charAt(q1))) {
            q1++;
        }
        if (q1 >= body.length()) {
            return null;
        }
        if (body.charAt(q1) == '"') {
            int q2 = body.indexOf('"', q1 + 1);
            return q2 < 0 ? null : body.substring(q1 + 1, q2);
        }
        int end = q1;
        while (end < body.length() && body.charAt(end) != ',' && body.charAt(end) != '}') {
            end++;
        }
        String raw = body.substring(q1, end).trim();
        return raw.equals("null") ? null : raw;
    }

    private static String errorMessage(String body) {
        String message = jsonString(body, "message");
        if (message != null) {
            return message;
        }
        String error = jsonString(body, "error");
        return error != null ? error : "bilinmeyen hata";
    }
}
