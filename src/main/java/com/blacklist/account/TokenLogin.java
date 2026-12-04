/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.util.UndashedUuid
 */
package com.blacklist.account;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.account.AccountVault;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

public final class TokenLogin {
    static final URI PROFILE = URI.create("https://api.minecraftservices.com/minecraft/profile");
    static final String KIND = "blacklistToken";
    public static final int MAX_LENGTH = 8192;

    private TokenLogin() {
    }

    public static String normalize(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.strip();
        if (string2.regionMatches(true, 0, "Authorization:", 0, 14)) {
            string2 = string2.substring(14).strip();
        }
        if (string2.regionMatches(true, 0, "Bearer ", 0, 7)) {
            string2 = string2.substring(7).strip();
        }
        if (string2.length() >= 2 && string2.startsWith("\"") && string2.endsWith("\"")) {
            string2 = string2.substring(1, string2.length() - 1).strip();
        }
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Paste a Minecraft access token first.");
        }
        if (string2.length() < 32 || string2.length() > 8192 || !string2.matches("[A-Za-z0-9._~+/=-]+")) {
            throw new IllegalArgumentException("That does not look like a Minecraft access token.");
        }
        return string2;
    }

    public static Instant expiry(String string) {
        String[] stringArray = string.split("\\.", -1);
        if (stringArray.length != 3) {
            return null;
        }
        try {
            JsonObject jsonObject = JsonParser.parseString((String)new String(Base64.getUrlDecoder().decode(stringArray[1]), StandardCharsets.UTF_8)).getAsJsonObject();
            return jsonObject.has("exp") && jsonObject.get("exp").isJsonPrimitive() ? Instant.ofEpochSecond(jsonObject.get("exp").getAsLong()) : null;
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    static JsonObject state(String string, Instant instant) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("accessToken", string);
        if (instant != null) {
            jsonObject.addProperty("expiresAt", (Number)instant.getEpochSecond());
        }
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.add(KIND, (JsonElement)jsonObject);
        return jsonObject2;
    }

    public static boolean saved(JsonObject jsonObject) {
        return jsonObject.has(KIND) && jsonObject.get(KIND).isJsonObject();
    }

    static String token(JsonObject jsonObject) {
        return jsonObject.getAsJsonObject(KIND).get("accessToken").getAsString();
    }

    public static Instant expiresAt(JsonObject jsonObject) {
        if (!TokenLogin.saved(jsonObject)) {
            return null;
        }
        JsonObject jsonObject2 = jsonObject.getAsJsonObject(KIND);
        return jsonObject2.has("expiresAt") ? Instant.ofEpochSecond(jsonObject2.get("expiresAt").getAsLong()) : null;
    }

    static Profile profile(String string, Proxy proxy) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection)PROFILE.toURL().openConnection(proxy);
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setInstanceFollowRedirects(false);
        httpURLConnection.setUseCaches(false);
        httpURLConnection.setRequestProperty("Authorization", "Bearer " + string);
        httpURLConnection.setRequestProperty("Accept", "application/json");
        try {
            byte[] byArray;
            int n = httpURLConnection.getResponseCode();
            if (n == 401 || n == 403) {
                throw new AccountVault.Failure("Minecraft rejected this token. It may have expired; get a new one and try again.");
            }
            if (n == 404) {
                throw new AccountVault.Failure("This token's account does not own Minecraft: Java Edition or has no profile yet.");
            }
            if (n == 429) {
                throw new AccountVault.Failure("Minecraft is limiting token checks. Wait a minute and retry.");
            }
            if (n != 200) {
                throw new AccountVault.Failure("Minecraft could not check this token right now (HTTP " + n + "). Retry later.");
            }
            try (InputStream inputStream = httpURLConnection.getInputStream();){
                byArray = inputStream.readNBytes(262144);
            }
            JsonObject inputStream = JsonParser.parseString((String)new String(byArray, StandardCharsets.UTF_8)).getAsJsonObject();
            UUID uUID = UndashedUuid.fromStringLenient((String)inputStream.get("id").getAsString());
            String string2 = inputStream.get("name").getAsString();
            if (!string2.matches("[A-Za-z0-9_]{1,16}")) {
                throw new AccountVault.Failure("Minecraft returned an unexpected account name for this token.");
            }
            Profile profile = new Profile(uUID, string2);
            return profile;
        }
        catch (AccountVault.Failure failure) {
            throw failure;
        }
        catch (IOException | RuntimeException exception) {
            throw new AccountVault.Failure("Could not reach Minecraft to check the token. Check your connection and retry.");
        }
        finally {
            httpURLConnection.disconnect();
        }
    }

    public record Profile(UUID id, String name) {
    }
}

