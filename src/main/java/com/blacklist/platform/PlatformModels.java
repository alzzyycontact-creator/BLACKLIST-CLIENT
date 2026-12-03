/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.platform;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.platform.ClientVersion;
import com.blacklist.platform.PlatformException;
import com.blacklist.platform.Profiles;
import java.lang.invoke.CallSite;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class PlatformModels {
    public static String identifier(JsonObject jsonObject, String string) {
        String string2 = Profiles.text(jsonObject, string, 128);
        if (!string2.matches("[A-Za-z0-9_-]{1,128}")) {
            throw PlatformException.invalid();
        }
        return string2;
    }

    public static String code(String string) {
        if (!(string = string.trim().toUpperCase(Locale.ROOT)).matches("(?:BLACKLIST-)?[A-F0-9]{16}")) {
            throw new IllegalArgumentException("Enter a Blacklist share code with 16 hexadecimal characters.");
        }
        return string.startsWith("BLACKLIST-") ? string : "BLACKLIST-" + string;
    }

    public static String shareCode(JsonObject jsonObject) {
        String string = Profiles.text(jsonObject, "shareCode", 21);
        if (!string.matches("BLACKLIST-[A-F0-9]{16}")) {
            throw PlatformException.invalid();
        }
        return string;
    }

    public static String reportId(JsonObject jsonObject) {
        String string = Profiles.text(jsonObject, "id", 16);
        if (!string.matches("LRP-[A-F0-9]{12}")) {
            throw PlatformException.invalid();
        }
        return string;
    }

    public static String state(JsonObject jsonObject) {
        return switch (Profiles.choice(jsonObject.get("marketplaceState"), "private", "submitted", "approved", "rejected", "removed")) {
            case "private" -> "Private (unlisted)";
            case "submitted" -> "Pending review";
            case "approved" -> "Approved";
            case "rejected" -> "Rejected";
            default -> "Removed";
        };
    }

    public static boolean discordSharing(JsonObject jsonObject) {
        return jsonObject.has("discordSharing") && Profiles.bool(jsonObject.get("discordSharing"));
    }

    public static String discord(JsonObject jsonObject) {
        if (!PlatformModels.discordSharing(jsonObject)) {
            return "";
        }
        String string = Profiles.choice(jsonObject.get("marketplaceState"), "private", "submitted", "approved", "rejected", "removed");
        return string.equals("removed") ? "Taken off Discord by staff" : "Posted in Discord";
    }

    public static List<JsonObject> items(JsonObject jsonObject, boolean bl) {
        if (!jsonObject.has("items") || !jsonObject.get("items").isJsonArray() || jsonObject.getAsJsonArray("items").size() > 100) {
            throw PlatformException.invalid();
        }
        ArrayList<JsonObject> arrayList = new ArrayList<JsonObject>();
        for (JsonElement jsonElement : jsonObject.getAsJsonArray("items")) {
            JsonObject jsonObject2 = Profiles.object(jsonElement);
            PlatformModels.identifier(jsonObject2, "id");
            PlatformModels.identifier(jsonObject2, "revision");
            Profiles.safeName(Profiles.text(jsonObject2, "name", 32));
            Profiles.text(jsonObject2, "updatedAt", 40);
            if (!bl) {
                PlatformModels.shareCode(jsonObject2);
                PlatformModels.state(jsonObject2);
                Profiles.text(jsonObject2, "rejectionReason", 500);
                PlatformModels.discord(jsonObject2);
            }
            arrayList.add(jsonObject2.deepCopy());
        }
        return List.copyOf(arrayList);
    }

    public static Release release(JsonObject jsonObject) {
        try {
            String[] stringArray;
            Boolean bl;
            String string = Profiles.text(jsonObject, "version", 40);
            if (!string.matches("[A-Za-z0-9][A-Za-z0-9.+_-]*")) {
                throw PlatformException.invalid();
            }
            if (!jsonObject.has("updateAvailable")) {
                throw PlatformException.invalid();
            }
            Boolean bl2 = bl = jsonObject.get("updateAvailable").isJsonNull() ? null : Boolean.valueOf(Profiles.bool(jsonObject.get("updateAvailable")));
            if (Boolean.TRUE.equals(bl) && string.matches("\\d+(?:\\.\\d+){0,3}") && ClientVersion.VERSION.matches("\\d+(?:\\.\\d+){0,3}")) {
                stringArray = string.split("\\.");
                String[] stringArray2 = ClientVersion.VERSION.split("\\.");
                int n = 0;
                for (int i = 0; i < Math.max(stringArray.length, stringArray2.length) && n == 0; ++i) {
                    n = new BigInteger(i < stringArray.length ? stringArray[i] : "0").compareTo(new BigInteger(i < stringArray2.length ? stringArray2[i] : "0"));
                }
                if (n <= 0) {
                    bl = false;
                }
            }
            ArrayList<String> releaseLines = new ArrayList<>();
            releaseLines.add("Blacklist " + string + " \u2014 " + Profiles.text(jsonObject, "title", 120));
            releaseLines.add(Profiles.text(jsonObject, "releaseDate", 10) + " / Minecraft " + Profiles.text(jsonObject, "minecraftVersion", 40) + " / " + Profiles.choice(jsonObject.get("status"), "stable", "beta", "experimental"));
            releaseLines.add(Profiles.text(jsonObject, "summary", 500));
            if (jsonObject.has("notice") && !jsonObject.get("notice").isJsonNull()) {
                releaseLines.add(Profiles.text(jsonObject, "notice", 1000));
            }
            if (!jsonObject.has("notes") || !jsonObject.get("notes").isJsonArray() || jsonObject.getAsJsonArray("notes").size() > 100) {
                throw PlatformException.invalid();
            }
            for (JsonElement jsonElement : jsonObject.getAsJsonArray("notes")) {
                JsonObject jsonObject2 = Profiles.object(jsonElement);
                releaseLines.add(Profiles.choice(jsonObject2.get("category"), "Added", "Changed", "Fixed", "Visuals", "Performance", "Notes") + ": " + Profiles.text(jsonObject2, "text", 2000));
            }
            return new Release(string, bl, List.copyOf(releaseLines));
        }
        catch (RuntimeException runtimeException) {
            throw PlatformException.invalid();
        }
    }

    public static Status status(JsonObject jsonObject) {
        try {
            String string = Profiles.choice(jsonObject.get("state"), "Operational", "Degraded", "Unavailable");
            if (!jsonObject.has("services") || !jsonObject.get("services").isJsonArray() || jsonObject.getAsJsonArray("services").size() > 20) {
                throw PlatformException.invalid();
            }
            boolean bl = false;
            ArrayList<CallSite> arrayList = new ArrayList<CallSite>();
            for (JsonElement jsonElement : jsonObject.getAsJsonArray("services")) {
                JsonObject jsonObject2 = Profiles.object(jsonElement);
                String string2 = PlatformModels.identifier(jsonObject2, "id");
                String string3 = Profiles.choice(jsonObject2.get("state"), "Operational", "Degraded", "Unavailable");
                if (Set.of("authentication", "client-session").contains(string2) && !string3.equals("Operational")) {
                    bl = true;
                }
                arrayList.add((CallSite)((Object)(Profiles.text(jsonObject2, "name", 120) + ": " + string3)));
            }
            return new Status(string, bl, List.copyOf(arrayList));
        }
        catch (RuntimeException runtimeException) {
            throw PlatformException.invalid();
        }
    }

    public record Release(String version, Boolean updateAvailable, List<String> lines) {
    }

    public record Status(String state, boolean authIssue, List<String> lines) {
    }
}

