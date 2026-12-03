/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.auth;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.protection.ReleaseLicense;
import com.blacklist.auth.AuthApi;
import com.blacklist.auth.DeviceIdentity;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class AuthProtection {
    public static final long MAX_LEASE_SECONDS = 600L;

    private AuthProtection() {
    }

    public static Request request(boolean bl, String string, String string2, String string3, DeviceIdentity deviceIdentity, long l) throws IOException {
        String string4 = ReleaseLicense.releaseId();
        long l2 = System.nanoTime();
        return AuthProtection.request(bl, string, string2, string3, deviceIdentity, l, string4, string4.isEmpty() ? "" : ReleaseLicense.prepare(), ReleaseLicense.protocolVersion(), l2);
    }

    static Request request(boolean bl, String string, String string2, String string3, DeviceIdentity deviceIdentity, long l, String string4) throws IOException {
        long l2 = System.nanoTime();
        return AuthProtection.request(bl, string, string2, string3, deviceIdentity, l, string4, string4.isEmpty() ? "" : ReleaseLicense.prepare(), string4.isEmpty() ? 1 : 3, l2);
    }

    static Request request(boolean bl, String string, String string2, String string3, DeviceIdentity deviceIdentity, long l, String string4, String string5) throws IOException {
        return AuthProtection.request(bl, string, string2, string3, deviceIdentity, l, string4, string5, string4.isEmpty() ? 1 : 3, System.nanoTime());
    }

    static Request request(boolean bl, String string, String string2, String string3, DeviceIdentity deviceIdentity, long l, String string4, String string5, int n, long l2) throws IOException {
        if (!string4.isEmpty() && !string4.matches("[a-f0-9]{32}")) {
            throw new IOException("Invalid protected release identifier");
        }
        if (!AuthProtection.N(string4, n)) {
            throw new IOException("Invalid compiled authorization protocol");
        }
        String string6 = bl ? "activate" : "session";
        String string7 = DeviceIdentity.nonce();
        JsonObject jsonObject = AuthApi.request(bl ? "key" : "token", string, string2, string3);
        jsonObject.addProperty("protectionVersion", (Number)n);
        if (!string4.isEmpty()) {
            jsonObject.addProperty("release", string4);
        }
        if (!(string4.isEmpty() || string5 != null && string5.matches("[a-f0-9]{64}"))) {
            throw new IOException("Protected runtime refused key preparation; remove agents, restore the intact release and restart");
        }
        if (!string4.isEmpty()) {
            jsonObject.addProperty("wrapKey", string5);
        }
        jsonObject.addProperty("challenge", string7);
        jsonObject.addProperty("deviceKey", deviceIdentity.publicKey());
        jsonObject.addProperty("timestamp", (Number)l);
        Object object = AuthProtection.i(n, string6, string, string2, string3, string7, deviceIdentity.publicKey(), l, string4);
        if (!string4.isEmpty()) {
            object = (String)object + "\n" + string5;
        }
        jsonObject.addProperty("deviceSignature", deviceIdentity.sign((String)object));
        return new Request(jsonObject, string7, deviceIdentity.fingerprint(), string6, string2, string3, string4, n, l2);
    }

    static String authMessage(String string, String string2, String string3, String string4, String string5, String string6, long l) {
        return AuthProtection.authMessage(string, string2, string3, string4, string5, string6, l, "");
    }

    static String authMessage(String string, String string2, String string3, String string4, String string5, String string6, long l, String string7) {
        return AuthProtection.i(string7.isEmpty() ? 1 : 2, string, string2, string3, string4, string5, string6, l, string7);
    }

    private static String i(int n, String string, String string2, String string3, String string4, String string5, String string6, long l, String string7) {
        String string8 = String.join((CharSequence)"\n", "blacklist-auth-v" + n, string, DeviceIdentity.hash(string2), string3, string4.toLowerCase(Locale.ROOT), string5, string6, Long.toString(l));
        return string7.isEmpty() ? string8 : string8 + "\n" + string7;
    }

    private static boolean N(String string, int n) {
        return string.isEmpty() ? n == 1 : n == 3 || n == 4;
    }

    public static Lease verify(AuthApi.Result result, Request request, String string, long l, long l2) throws IOException {
        return AuthProtection.verify(result.grant(), request, string, l, l2, AuthProtection.trustKeys());
    }

    static Lease verify(String string, Request request, String string2, long l, long l2, Map<String, PublicKey> map) throws IOException {
        try {
            boolean bl;
            if (string.length() > 4096) {
                throw new GeneralSecurityException();
            }
            String[] stringArray = string.split("\\.", -1);
            if (stringArray.length != 3 || !stringArray[0].matches("[A-Za-z0-9_-]{1,32}")) {
                throw new GeneralSecurityException();
            }
            PublicKey publicKey = map.get(stringArray[0]);
            if (publicKey == null) {
                throw new GeneralSecurityException();
            }
            Signature signature = Signature.getInstance("Ed25519");
            signature.initVerify(publicKey);
            signature.update((stringArray[0] + "." + stringArray[1]).getBytes(StandardCharsets.UTF_8));
            if (!signature.verify(DeviceIdentity.decode(stringArray[2]))) {
                throw new GeneralSecurityException();
            }
            JsonObject jsonObject = JsonParser.parseString((String)new String(DeviceIdentity.decode(stringArray[1]), StandardCharsets.UTF_8)).getAsJsonObject();
            long l3 = AuthProtection.I(jsonObject, "iat");
            long l4 = AuthProtection.I(jsonObject, "exp");
            int n = request.protectionVersion();
            if (!AuthProtection.N(request.release(), n)) {
                throw new GeneralSecurityException();
            }
            boolean bl2 = bl = n != 1;
            if (!((bl || l3 <= l + 30L && l3 >= l - 60L && l4 > l) && l3 >= 1L && l4 > l3 && l4 - l3 <= 600L && AuthProtection.M(jsonObject, "iss").equals("https://blacklistclient.invalid") && AuthProtection.M(jsonObject, "aud").equals("blacklist-client") && !AuthProtection.M(jsonObject, "sub").isBlank() && AuthProtection.M(jsonObject, "operation").equals(request.operation()) && AuthProtection.M(jsonObject, "challenge").equals(request.challenge()) && AuthProtection.M(jsonObject, "device").equals(request.device()) && AuthProtection.M(jsonObject, "hwid").equals(request.hwid()) && AuthProtection.M(jsonObject, "player").equalsIgnoreCase(request.player()) && string2.matches("[a-f0-9]{64}") && AuthProtection.M(jsonObject, "tokenHash").equals(DeviceIdentity.hash(string2)))) {
                throw new GeneralSecurityException();
            }
            if (!(request.release().isEmpty() || AuthProtection.M(jsonObject, "release").equals(request.release()) && !jsonObject.has("codeKey") && AuthProtection.M(jsonObject, "wrapKey").equals(AuthProtection.M(request.body(), "wrapKey")) && AuthProtection.M(jsonObject, "wrapped").matches(n == 4 ? "[a-f0-9]{280}" : "[a-f0-9]{216}") && AuthProtection.M(jsonObject, "bodyHash").matches("[a-f0-9]{128}"))) {
                throw new GeneralSecurityException();
            }
            long l5 = Math.min(l4 - (bl ? l3 : l), 600L);
            long l6 = l2 + l5 * 1000000000L;
            if (bl) {
                long l7 = l2 - request.startedNanos();
                if (l7 < 0L || l7 > 30000000000L) {
                    throw new GeneralSecurityException();
                }
                l6 = request.startedNanos() + l5 * 1000000000L;
                l5 = (l6 - l2) / 1000000000L;
                if (l5 <= 0L) {
                    throw new GeneralSecurityException();
                }
            }
            return new Lease(request.player(), DeviceIdentity.hash(string2), bl ? l + l5 : l4, l6);
        }
        catch (RuntimeException | GeneralSecurityException exception) {
            throw new IOException("Invalid signed authorization; update the client or retry activation", exception);
        }
    }

    private static String M(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException();
        }
        return jsonElement.getAsString();
    }

    private static long I(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject.get(string);
        if (!(jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber() && jsonElement.getAsString().matches("[0-9]{1,12}"))) {
            throw new IllegalArgumentException();
        }
        return jsonElement.getAsLong();
    }

    static Map<String, PublicKey> trustKeys() {
        return Trust.KEYS;
    }

    public record Request(JsonObject body, String challenge, String device, String operation, String hwid, String player, String release, int protectionVersion, long startedNanos) {
        public Request(JsonObject jsonObject, String string, String string2, String string3, String string4, String string5, String string6, long l) {
            this(jsonObject, string, string2, string3, string4, string5, string6, string6.isEmpty() ? 1 : 3, l);
        }

        public Request(JsonObject jsonObject, String string, String string2, String string3, String string4, String string5, String string6) {
            this(jsonObject, string, string2, string3, string4, string5, string6, System.nanoTime());
        }

        public Request(JsonObject jsonObject, String string, String string2, String string3, String string4, String string5) {
            this(jsonObject, string, string2, string3, string4, string5, "");
        }
    }

    public record Lease(String player, String tokenHash, long expiresAt, long deadlineNanos) {
        public boolean active(long l, long l2, String string) {
            return l < this.expiresAt && l2 - this.deadlineNanos < 0L && this.player.equalsIgnoreCase(string);
        }
    }

    private static final class Trust {
        static final Map<String, PublicKey> KEYS = Trust.load();

        private Trust() {
        }

        static Map<String, PublicKey> load() {
            Map map;
            block10: {
                InputStream inputStream = AuthProtection.class.getResourceAsStream("/assets/blacklist-client/auth/trust.json");
                try {
                    if (inputStream == null) {
                        throw new IOException("Missing authorization trust keys");
                    }
                    JsonObject jsonObject = JsonParser.parseString((String)new String(inputStream.readNBytes(8192), StandardCharsets.UTF_8)).getAsJsonObject();
                    HashMap<String, PublicKey> hashMap = new HashMap<String, PublicKey>();
                    KeyFactory keyFactory = KeyFactory.getInstance("Ed25519");
                    for (Map.Entry entry : jsonObject.entrySet()) {
                        hashMap.put((String)entry.getKey(), keyFactory.generatePublic(new X509EncodedKeySpec(DeviceIdentity.decode(((JsonElement)entry.getValue()).getAsString()))));
                    }
                    map = Map.copyOf(hashMap);
                    if (inputStream == null) break block10;
                }
                catch (Throwable throwable) {
                    try {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            }
                            catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }
                        throw throwable;
                    }
                    catch (IOException | RuntimeException | GeneralSecurityException exception) {
                        throw new IllegalStateException("Authorization trust unavailable", exception);
                    }
                }
                inputStream.close();
            }
            return map;
        }
    }
}

