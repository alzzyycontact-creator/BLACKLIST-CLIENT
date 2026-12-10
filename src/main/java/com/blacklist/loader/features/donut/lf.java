/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.blacklist.module.modules.player.FakeSpawner
 *  com.blacklist.spawner.SpawnerFeedback
 */
package com.blacklist.loader.features.donut;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.spawner.SpawnerFeedback;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public final class lf {
    private static final lf E = new lf();
    private static final String F = "https://api.donutsmp.net/v1/auction/list/";
    private static final long J = 10000L;
    private static final long g = 600L;
    private static final Pattern S = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    private static final Pattern G = Pattern.compile("(?<![A-Za-z0-9])[A-Za-z0-9]{16,}(?![A-Za-z0-9])");
    private final HttpClient A = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private final Map<String, u> X = new HashMap<String, u>();
    private final ArrayDeque<f> T = new ArrayDeque();
    private long Z;
    private boolean x;

    private lf() {
    }

    public static lf x() {
        return E;
    }

    public void observeChat(Text text) {
        if (!this.authorized()) return;
        if (text == null) {
            return;
        }
        String string = text.getString();
        if (string == null || string.isBlank()) {
            return;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        if (!string2.contains("api") || !string2.contains("key") && !string2.contains("token")) {
            return;
        }
        String string3 = lf.p(string);
        if (string3 == null || string3.equals(FakeSpawner.getInstance().getDonutApiKey())) {
            return;
        }
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        fakeSpawner.setDonutApiKey(string3);
        fakeSpawner.saveLocalPreferences();
        lf.f("DonutSMP API token captured", Formatting.GREEN);
    }

    static boolean trustedDonutServer(String address) {
        if (address == null) return false;
        String host = address.trim().toLowerCase(Locale.ROOT);
        int colon = host.indexOf(':');
        if (colon >= 0) host = host.substring(0, colon);
        return host.equals("donutsmp.net") || host.endsWith(".donutsmp.net");
    }

    private boolean authorized() {
        FakeSpawner spawner = FakeSpawner.getInstance();
        MinecraftClient client = MinecraftClient.getInstance();
        return spawner != null && spawner.captureDonutApiKey.getValue() && client != null
                && client.getCurrentServerEntry() != null && trustedDonutServer(client.getCurrentServerEntry().address);
    }

    public void tick() {
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.x = bl = minecraftClient != null && minecraftClient.player != null && minecraftClient.world != null;
        if (!bl) {
            return;
        }
        if (!this.c()) {
            return;
        }
        long l5 = System.currentTimeMillis();
        if (l5 - this.Z >= 600L && !this.T.isEmpty()) {
            f f2 = this.T.poll();
            this.Z = l5;
            this.P(minecraftClient, f2, 0);
        }
    }

    public boolean c() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        return this.authorized() && fakeSpawner != null && !fakeSpawner.getDonutApiKey().isBlank();
    }

    public void c(String string, Consumer<Long> consumer) {
        if (!this.c()) return;
        String string2 = lf.f(string);
        if (string2.isEmpty()) {
            return;
        }
        u u2 = this.X.get(string2);
        if (u2 != null && System.currentTimeMillis() - u2.I() < 10000L) {
            consumer.accept(u2.u());
            return;
        }
        for (f f2 : this.T) {
            if (!f2.B().equals(string2)) continue;
            return;
        }
        if (FakeSpawner.getInstance().getDonutApiKey().isBlank()) {
            return;
        }
        this.m(new f(string2, consumer));
    }

    public long e(String string) {
        u u2 = this.X.get(lf.f(string));
        return u2 == null ? 0L : u2.u();
    }

    private void m(f f2) {
        this.T.add(f2);
    }

    private void P(MinecraftClient minecraftClient, f f2, int n2) {
        String string = FakeSpawner.getInstance().getDonutApiKey();
        if (!this.c() || string == null || string.isBlank() || n2 > 1) {
            this.X.put(f2.B(), new u(0L, System.currentTimeMillis()));
            f2.l().accept(0L);
            return;
        }
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("https://api.donutsmp.net/v1/auction/list/1")).timeout(Duration.ofSeconds(15L)).header("Authorization", "Bearer " + string).header("Accept", "application/json");
        if (n2 == 0) {
            builder.header("Content-Type", "application/json").method("GET", HttpRequest.BodyPublishers.ofString("{\"search\":\"" + f2.B() + "\",\"sort\":\"lowest_price\"}"));
        } else {
            builder.GET();
        }
        this.A.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString()).whenComplete((httpResponse, throwable) -> minecraftClient.execute(() -> {
            if (throwable != null || httpResponse.statusCode() == 401) {
                if (httpResponse != null && httpResponse.statusCode() == 401) {
                    this.X.put(f2.B(), new u(0L, System.currentTimeMillis()));
                    f2.l().accept(0L);
                    return;
                }
                this.P(minecraftClient, f2, n2 + 1);
                return;
            }
            if (httpResponse.statusCode() != 200) {
                this.P(minecraftClient, f2, n2 + 1);
                return;
            }
            long l5 = lf.j((String)httpResponse.body(), f2.B());
            this.X.put(f2.B(), new u(l5, System.currentTimeMillis()));
            f2.l().accept(l5);
        }));
    }

    private static long j(String string, String string2) {
        try {
            JsonElement jsonElement = JsonParser.parseString((String)string);
            if (!jsonElement.isJsonObject()) {
                return 0L;
            }
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            JsonElement jsonElement2 = jsonObject.get("result");
            if (jsonElement2 == null || !jsonElement2.isJsonArray()) {
                return 0L;
            }
            long l5 = Long.MAX_VALUE;
            for (JsonElement jsonElement3 : jsonElement2.getAsJsonArray()) {
                JsonObject jsonObject2;
                JsonElement jsonElement4;
                double d2;
                JsonObject jsonObject3;
                JsonElement jsonElement5;
                if (!jsonElement3.isJsonObject() || (jsonElement5 = (jsonObject3 = jsonElement3.getAsJsonObject()).get("price")) == null || jsonElement5.isJsonNull()) continue;
                try {
                    d2 = jsonElement5.getAsDouble();
                }
                catch (NumberFormatException numberFormatException) {
                    continue;
                }
                if (d2 <= 0.0 || (jsonElement4 = jsonObject3.get("item")) == null || !jsonElement4.isJsonObject() || !lf.x(jsonObject2 = jsonElement4.getAsJsonObject(), string2)) continue;
                long l9 = 1L;
                JsonElement jsonElement6 = jsonObject2.get("count");
                if (jsonElement6 != null && !jsonElement6.isJsonNull()) {
                    l9 = Math.max(1L, jsonElement6.getAsLong());
                }
                l5 = Math.min(l5, Math.max(1L, Math.round(d2 / (double)l9)));
            }
            return l5 == Long.MAX_VALUE ? 0L : l5;
        }
        catch (Exception exception) {
            return 0L;
        }
    }

    private static boolean x(JsonObject jsonObject, String string) {
        String string2 = lf.I(string);
        String string3 = lf.j(jsonObject, "id");
        if (string3 != null) {
            return lf.I(string3).equals(string2);
        }
        String string4 = lf.j(jsonObject, "display_name");
        return string4 != null && lf.I(string4).equals(string2);
    }

    private static String I(String string) {
        String string2 = lf.f(string).replace(' ', '_').replace('-', '_');
        int n2 = string2.indexOf(58);
        return n2 >= 0 ? string2.substring(n2 + 1) : string2;
    }

    private static String f(String string) {
        return string == null ? "" : string.trim().toLowerCase(Locale.ROOT);
    }

    private static String j(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return null;
        }
        String string2 = jsonElement.getAsString();
        return string2 == null || string2.isBlank() ? null : string2;
    }

    private static String p(String string) {
        Matcher matcher = S.matcher(string);
        if (matcher.find()) {
            return matcher.group();
        }
        Matcher matcher2 = G.matcher(string);
        String string2 = null;
        while (matcher2.find()) {
            if (string2 != null && matcher2.group().length() <= string2.length()) continue;
            string2 = matcher2.group();
        }
        return string2;
    }

    private static void f(String string, Formatting formatting) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        minecraftClient.execute(() -> {
            if (minecraftClient.player != null) {
                SpawnerFeedback.show((Text)Text.literal("[Fake Elytra] " + string).formatted(formatting), (boolean)false);
            }
        });
    }

    private static final class f {
        private final String v;
        private final Consumer<Long> b;

        private f(String string, Consumer<Long> consumer) {
            this.v = string;
            this.b = consumer;
        }




        public String B() {
            return this.v;
        }

        public Consumer<Long> l() {
            return this.b;
        }
    }

    private static final class u {
        private final long y;
        private final long f;

        private u(long l5, long l9) {
            this.y = l5;
            this.f = l9;
        }




        public long u() {
            return this.y;
        }

        public long I() {
            return this.f;
        }
    }
}

