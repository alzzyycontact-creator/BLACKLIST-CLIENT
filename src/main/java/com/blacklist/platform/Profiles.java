/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.platform;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.blacklist.config.GameplayConfigMigration;
import com.blacklist.config.UiState;
import com.blacklist.module.Module;
import com.blacklist.platform.ClientVersion;
import com.blacklist.platform.PlatformException;
import com.blacklist.render.BlacklistLog;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class Profiles {
    private static final Pattern M = Pattern.compile("^(?:license[_ -]?key|(?:access|refresh|install|session)[_ -]?token|token|password|client[_ -]?secret|authorization|auth(?:\\.json)?|hwid)$", 2);
    private static final Pattern s = Pattern.compile("-----BEGIN .*PRIVATE KEY-----|\\bBearer\\s+\\S+", 2);

    public static String safeName(String string) {
        if (string == null || !string.matches("[A-Za-z0-9 _-]{1,32}") || string.isBlank()) {
            throw new IllegalArgumentException("Profile name must be 1\u201332 letters, digits, spaces, _ or -");
        }
        return string;
    }

    public static JsonObject upload(String string, JsonObject jsonObject, List<Module> list) {
        JsonObject jsonObject2;
        jsonObject = Profiles.compatibleConfig(jsonObject);
        Profiles.cloudScales(jsonObject);
        JsonObject jsonObject3 = new JsonObject();
        jsonObject3.addProperty("name", Profiles.safeName(string));
        jsonObject3.addProperty("description", "");
        jsonObject3.add("tags", (JsonElement)new JsonArray());
        jsonObject3.addProperty("minecraftVersion", ClientVersion.MINECRAFT);
        jsonObject3.addProperty("blacklistVersion", ClientVersion.VERSION);
        jsonObject3.add("schemaVersion", jsonObject.get("schema").deepCopy());
        JsonObject jsonObject4 = jsonObject.deepCopy();
        if (jsonObject4.has("ui")) {
            jsonObject2 = jsonObject4.getAsJsonObject("ui");
            if (jsonObject2.has("category") && Set.of("MISC", "DONUT_RIGS", "BOTS").contains(jsonObject2.get("category").getAsString())) {
                jsonObject2.addProperty("category", "PLAYER");
            }
            if (jsonObject2.has("category") && Set.of("BASE_FINDING", "COSMETICS").contains(jsonObject2.get("category").getAsString())) {
                jsonObject2.addProperty("category", "RENDER");
            }
        }
        if (jsonObject4.has("ui") && jsonObject4.getAsJsonObject("ui").has("clickGui") && (jsonObject2 = jsonObject4.getAsJsonObject("ui").getAsJsonObject("clickGui")).has("page")) {
            String string2 = jsonObject2.get("page").getAsString();
            if (Set.of("Settings", "Appearance", "Account", "HUD Editor", "Local", "Cloud", "Import", "Marketplace", "Experimental").contains(string2)) {
                string2 = UiState.restorePage(string2);
            }
            jsonObject2.addProperty("page", string2.equals("Settings") ? "Appearance" : string2);
        }
        jsonObject3.add("config", (JsonElement)jsonObject4);
        return jsonObject3;
    }

    static void cloudScales(JsonObject jsonObject) {
        JsonObject jsonObject2;
        double d = 0.5;
        double d2 = 2.5;
        Object object = jsonObject.get("ui");
        if (!(object instanceof JsonObject) || !((object = (jsonObject2 = (JsonObject)object).get("hudStyles")) instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)object;
        for (Map.Entry entry : jsonObject3.entrySet()) {
            double d3;
            JsonPrimitive jsonPrimitive;
            JsonObject jsonObject4;
            Object object2 = entry.getValue();
            if (!(object2 instanceof JsonObject) || !((object2 = (jsonObject4 = (JsonObject)object2).get("scale")) instanceof JsonPrimitive) || !(jsonPrimitive = (JsonPrimitive)object2).isNumber() || !((d3 = jsonPrimitive.getAsDouble()) < d) && !(d3 > d2)) continue;
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Cloud profiles support HUD widget sizes from %d%% to %d%%. Resize the %s widget (%d%%), then upload again.", Math.round(d * 100.0), Math.round(d2 * 100.0), entry.getKey(), Math.round(d3 * 100.0)));
        }
    }

    public static Preview preview(JsonObject jsonObject, List<Module> list) {
        String string = Profiles.safeName(Profiles.text(jsonObject, "name", 32));
        String string2 = Profiles.text(jsonObject, "blacklistVersion", 40);
        String string3 = Profiles.text(jsonObject, "minecraftVersion", 40);
        for (String string4 : List.of(string2, string3)) {
            if (string4.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,39}")) continue;
            throw new IllegalArgumentException("Invalid source version label");
        }
        if (jsonObject.has("schemaVersion")) {
            Profiles.number(jsonObject.get("schemaVersion"), 1.0, 2.147483647E9, true);
        }
        JsonObject jsonObject2 = Profiles.compatibleConfig(Profiles.object(jsonObject.get("config")));
        if (!string2.equals(ClientVersion.VERSION) || !string3.equals(ClientVersion.MINECRAFT)) {
            BlacklistLog.info("Config", "Accepted profile from Blacklist {} / Minecraft {} for Blacklist {} / Minecraft {}; unavailable settings stay saved", string2, string3, ClientVersion.VERSION, ClientVersion.MINECRAFT);
        }
        int n = 0;
        for (Map.Entry entry : jsonObject2.getAsJsonObject("modules").entrySet()) {
            if (!((JsonElement)entry.getValue()).getAsJsonObject().has("enabled") || !((JsonElement)entry.getValue()).getAsJsonObject().get("enabled").getAsBoolean()) continue;
            ++n;
        }
        return new Preview(string, string2, string3, jsonObject2.getAsJsonObject("modules").size(), n, jsonObject2.deepCopy());
    }

    public static void validate(JsonObject jsonObject, List<Module> list) {
        Profiles.compatibleConfig(jsonObject);
    }

    public static JsonObject compatibleConfig(JsonObject jsonObject) {
        return Profiles.W(jsonObject, true);
    }

    public static JsonObject localConfig(JsonObject jsonObject) {
        return Profiles.W(jsonObject, false);
    }

    private static JsonObject W(JsonObject jsonObject, boolean bl) {
        JsonObject jsonObject2;
        Profiles.validateJson((JsonElement)jsonObject, bl);
        JsonObject jsonObject3 = jsonObject.deepCopy();
        if (!jsonObject3.has("modules") && !jsonObject3.has("schema")) {
            jsonObject2 = jsonObject3;
            jsonObject3 = new JsonObject();
            jsonObject3.add("modules", (JsonElement)jsonObject2);
        }
        Profiles.keys(jsonObject3, "schema", "ui", "modules");
        if (!jsonObject3.has("schema")) {
            jsonObject3.addProperty("schema", (Number)2);
        }
        if (!jsonObject3.has("ui")) {
            jsonObject3.add("ui", (JsonElement)new JsonObject());
        }
        Profiles.number(jsonObject3.get("schema"), 1.0, 2.147483647E9, true);
        jsonObject2 = Profiles.object(jsonObject3.get("modules"));
        if (jsonObject2.size() > 500) {
            throw new IllegalArgumentException("Too many modules");
        }
        for (Map.Entry entry : jsonObject2.entrySet()) {
            JsonObject jsonObject4 = Profiles.object((JsonElement)entry.getValue());
            Profiles.keys(jsonObject4, "enabled", "keybind", "settings", "legacySettings");
            GameplayConfigMigration.validateArchive(jsonObject4);
            if (jsonObject4.has("enabled")) {
                Profiles.bool(jsonObject4.get("enabled"));
            }
            if (jsonObject4.has("keybind")) {
                Profiles.number(jsonObject4.get("keybind"), -1.0, 348.0, true);
            }
            if (!jsonObject4.has("settings") || Profiles.object(jsonObject4.get("settings")).size() <= 200) continue;
            throw new IllegalArgumentException("Too many settings");
        }
        Profiles.r(Profiles.object(jsonObject3.get("ui")));
        jsonObject3 = GameplayConfigMigration.normalize(jsonObject3);
        Profiles.validateJson((JsonElement)jsonObject3, bl);
        return jsonObject3;
    }

    public static void validateJson(JsonElement jsonElement) {
        Profiles.validateJson(jsonElement, true);
    }

    public static void validateJson(JsonElement jsonElement, boolean bl) {
        Profiles.C(jsonElement, 0, new int[1], bl);
        if (jsonElement.toString().getBytes(StandardCharsets.UTF_8).length > 131072) {
            throw new IllegalArgumentException("Profile exceeds 128 KiB");
        }
    }

    private static void C(JsonElement jsonElement, int n2, int[] nArray, boolean bl) {
        nArray[0] = nArray[0] + 1;
        if (nArray[0] > 20000 || n2 > 10) {
            throw new IllegalArgumentException("Profile data is too complex");
        }
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return;
        }
        if (jsonElement.isJsonObject()) {
            if (jsonElement.getAsJsonObject().size() > 512) {
                throw new IllegalArgumentException("Too many profile fields");
            }
            for (Map.Entry entry : jsonElement.getAsJsonObject().entrySet()) {
                String string = (String)entry.getKey();
                if (string.isEmpty() || string.length() > 128 || string.chars().anyMatch(Character::isISOControl)) {
                    throw new IllegalArgumentException("Invalid profile field name");
                }
                if (Set.of("__proto__", "constructor", "prototype").contains(string) || M.matcher(string).matches()) {
                    throw new IllegalArgumentException("Remove unsafe or authentication fields before sharing");
                }
                Profiles.C((JsonElement)entry.getValue(), n2 + 1, nArray, bl);
            }
        } else if (jsonElement.isJsonArray()) {
            if (jsonElement.getAsJsonArray().size() > 512) {
                throw new IllegalArgumentException("Too many profile entries");
            }
            for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                Profiles.C(jsonElement2, n2 + 1, nArray, bl);
            }
        } else if (jsonElement.getAsJsonPrimitive().isNumber()) {
            Profiles.number(jsonElement, -1.0E15, 1.0E15, false);
        } else if (jsonElement.getAsJsonPrimitive().isString()) {
            String string = jsonElement.getAsString();
            if (string.length() > 8192 || string.chars().anyMatch(n -> Character.isISOControl(n) && n != 9 && n != 10 && n != 13)) {
                throw new IllegalArgumentException("Invalid profile text");
            }
            if (bl && s.matcher(string).find()) {
                throw new IllegalArgumentException("Text that looks like a credential, such as \"Bearer ...\", cannot be shared. Change it, then share again.");
            }
        }
    }

    private static void r(JsonObject jsonObject) {
        for (String object : List.of("moduleFavorites", "favorites", "moduleFavoritesOpen")) {
            if (!jsonObject.has(object)) continue;
            throw new IllegalArgumentException("Local preferences are not profile settings");
        }
        block24: for (Map.Entry entry : jsonObject.entrySet()) {
            JsonElement jsonElement = (JsonElement)entry.getValue();
            switch ((String)entry.getKey()) {
                case "category": {
                    Profiles.text(jsonObject, (String)entry.getKey(), 128);
                    break;
                }
                case "accent": 
                case "secondary": {
                    Profiles.number(jsonElement, -2.147483648E9, 2.147483647E9, true);
                    break;
                }
                case "bloom": 
                case "blur": {
                    Profiles.text(jsonObject, (String)entry.getKey(), 128);
                    break;
                }
                case "bloomIntensity": {
                    Profiles.number(jsonElement, 0.0, 2.0, false);
                    break;
                }
                case "bloomRadius": {
                    Profiles.number(jsonElement, 0.5, 3.0, false);
                    break;
                }
                case "hudEditor": {
                    JsonObject jsonObject2 = Profiles.object(jsonElement);
                    for (String string : List.of("x", "y")) {
                        if (!jsonObject2.has(string)) continue;
                        Profiles.number(jsonObject2.get(string), 0.0, 1.0, false);
                    }
                    for (String string : List.of("collapsed", "snapping", "grid")) {
                        if (!jsonObject2.has(string)) continue;
                        Profiles.bool(jsonObject2.get(string));
                    }
                    continue block24;
                }
                case "clickGui": {
                    JsonObject jsonObject2 = Profiles.object(jsonElement);
                    if (jsonObject2.has("page")) {
                        Profiles.text(jsonObject2, "page", 128);
                    }
                    if (jsonObject2.has("module")) {
                        Profiles.text(jsonObject2, "module", 128);
                    }
                    if (jsonObject2.has("query")) {
                        Profiles.text(jsonObject2, "query", 256);
                    }
                    for (String string : List.of("moduleScroll", "settingScroll")) {
                        if (!jsonObject2.has(string)) continue;
                        Profiles.number(jsonObject2.get(string), 0.0, 100000.0, true);
                    }
                    continue block24;
                }
                case "hud": 
                case "hudStyles": {
                    JsonObject jsonObject2 = Profiles.object(jsonElement);
                    if (jsonObject2.size() > 100) {
                        throw new IllegalArgumentException("Too many HUD entries");
                    }
                    for (Map.Entry entry2 : jsonObject2.entrySet()) {
                        if (((String)entry.getKey()).equals("hud")) {
                            if (!((JsonElement)entry2.getValue()).isJsonArray() || ((JsonElement)entry2.getValue()).getAsJsonArray().size() != 2) {
                                throw new IllegalArgumentException("Invalid HUD position");
                            }
                            for (JsonElement jsonElement2 : ((JsonElement)entry2.getValue()).getAsJsonArray()) {
                                Profiles.number(jsonElement2, 0.0, 1.0, false);
                            }
                            continue;
                        }
                        JsonObject jsonObject3 = Profiles.object((JsonElement)entry2.getValue());
                        if (jsonObject3.has("scale")) {
                            Profiles.number(jsonObject3.get("scale"), 0.2, 4.0, false);
                        }
                        if (jsonObject3.has("hidden")) {
                            Profiles.bool(jsonObject3.get("hidden"));
                        }
                        if (!jsonObject3.has("dock")) continue;
                        Profiles.text(jsonObject3, "dock", 64);
                    }
                    break;
                }
            }
        }
    }

    public static JsonObject object(JsonElement jsonElement) {
        if (jsonElement == null || !jsonElement.isJsonObject()) {
            throw new IllegalArgumentException("Expected config object");
        }
        return jsonElement.getAsJsonObject();
    }

    public static void keys(JsonObject jsonObject, String ... stringArray) {
        Set<String> set = Set.of(stringArray);
        if (!set.containsAll(jsonObject.keySet())) {
            throw new IllegalArgumentException("Unsupported config fields");
        }
    }

    public static String text(JsonObject jsonObject, String string, int n2) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString() || jsonElement.getAsString().length() > n2 || jsonElement.getAsString().chars().anyMatch(n -> n < 32 && n != 10 && n != 13 && n != 9)) {
            throw PlatformException.invalid();
        }
        return jsonElement.getAsString().replace('\u00a7', ' ');
    }

    public static void number(JsonElement jsonElement, double d, double d2, boolean bl) {
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Expected number");
        }
        double d3 = jsonElement.getAsDouble();
        if (!Double.isFinite(d3) || d3 < d || d3 > d2 || bl && d3 != Math.rint(d3)) {
            throw new IllegalArgumentException("Number outside supported range");
        }
    }

    public static boolean bool(JsonElement jsonElement) {
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException("Expected boolean");
        }
        return jsonElement.getAsBoolean();
    }

    public static String choice(JsonElement jsonElement, String ... stringArray) {
        if (!(jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString() && List.of(stringArray).contains(jsonElement.getAsString()))) {
            throw new IllegalArgumentException("Unsupported value");
        }
        return jsonElement.getAsString();
    }

    public record Preview(String name, String blacklistVersion, String minecraftVersion, int modules, int enabled, JsonObject config) {
    }
}

