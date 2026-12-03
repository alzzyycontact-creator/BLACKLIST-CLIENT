/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.blacklist.config.SettingValues;
import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public record ModuleState(boolean enabled, int keybind, Map<Setting<?>, Object> settings, JsonObject archive) {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();
    private static final Pattern PRIVATE_FIELD = Pattern.compile("^(?:license[_ -]?key|(?:access|refresh|install|session)[_ -]?token|token|password|client[_ -]?secret|authorization|auth(?:\\.json)?|hwid)$", 2);

    public static ModuleState decode(Module module, JsonObject jsonObject) {
        JsonElement jsonElement;
        JsonObject jsonObject2 = ModuleState.readArchive(jsonObject);
        boolean bl = module.isEnabled();
        if (jsonObject.has("enabled")) {
            JsonElement jsonElement2 = jsonObject.get("enabled");
            if (!jsonElement2.isJsonPrimitive() || !jsonElement2.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException("Expected boolean");
            }
            bl = jsonElement2.getAsBoolean();
        }
        int n = module.getKeyBind();
        if (jsonObject.has("keybind")) {
            jsonElement = jsonObject.get("keybind");
            if (!jsonElement.isJsonPrimitive()) {
                throw new IllegalArgumentException("Invalid module keybind");
            }
            double d = jsonElement.getAsDouble();
            if (!Double.isFinite(d) || d != Math.rint(d) || d < -1.0 || d > 348.0) {
                throw new IllegalArgumentException("Invalid module keybind");
            }
            n = (int)d;
        }
        jsonElement = jsonObject.has("settings") ? jsonObject.getAsJsonObject("settings") : new JsonObject();
        LinkedHashMap<Setting, Object> linkedHashMap = new LinkedHashMap<Setting, Object>();
        for (Map.Entry<String, JsonElement> entry : jsonElement.getAsJsonObject().entrySet()) {
            Setting setting2 = module.getSettings().stream().filter(setting -> setting.getName().equals(entry.getKey())).findFirst().orElse(null);
            if (setting2 == null) {
                BlacklistLog.info("Config", "Unknown setting {}.{} ignored; its value is kept for future saves", module.getName(), entry.getKey());
                continue;
            }
            try {
                linkedHashMap.put(setting2, SettingValues.decode(setting2, (JsonElement)entry.getValue(), true));
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.warn("Config", "Invalid {}.{}; keeping prior/default value: {}", module.getName(), setting2.getName(), runtimeException.toString());
            }
        }
        return new ModuleState(bl, n, Collections.unmodifiableMap(linkedHashMap), jsonObject2);
    }

    public void apply(Module module) {
        boolean bl = module.isEnabled();
        int n = module.getKeyBind();
        LinkedHashMap<Setting<?>, Object> linkedHashMap = new LinkedHashMap<>();
        for (Setting<?> object2 : module.getSettings()) {
            linkedHashMap.put(object2, object2.getValue());
        }
        try {
            if (bl) {
                module.disable();
            }
            module.setKeyBind(this.keybind);
            this.settings.forEach((setting, object) -> ((Setting)setting).setValue(object));
            module.setEnabled(this.enabled);
        }
        catch (RuntimeException runtimeException) {
            module.setKeyBind(n);
            for (Map.Entry entry : linkedHashMap.entrySet()) {
                try {
                    ((Setting)entry.getKey()).setValue(entry.getValue());
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                }
            }
            module.setEnabled(bl);
            throw runtimeException;
        }
    }

    public static JsonObject snapshot(Module module) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("enabled", Boolean.valueOf(module.isEnabledPreference()));
        jsonObject.addProperty("keybind", (Number)module.getKeyBind());
        JsonObject jsonObject2 = new JsonObject();
        for (Setting<?> setting : module.getSettings()) {
            jsonObject2.add(setting.getName(), GSON.toJsonTree(setting.getValue()));
        }
        jsonObject.add("settings", (JsonElement)jsonObject2);
        return jsonObject;
    }

    public static JsonElement preserveUnchanged(JsonElement jsonElement, JsonElement jsonElement2, JsonElement jsonElement3) {
        if (jsonElement instanceof JsonObject) {
            JsonObject jsonObject = (JsonObject)jsonElement;
            if (jsonElement2 instanceof JsonObject) {
                JsonObject jsonObject2 = (JsonObject)jsonElement2;
                JsonObject jsonObject3 = jsonObject.deepCopy();
                for (Map.Entry entry : jsonObject2.entrySet()) {
                    JsonElement jsonElement4;
                    if (jsonElement3 instanceof JsonObject) {
                        JsonObject jsonObject4 = (JsonObject)jsonElement3;
                        jsonElement4 = jsonObject4.get((String)entry.getKey());
                    } else {
                        jsonElement4 = null;
                    }
                    JsonElement jsonElement5 = jsonElement4;
                    jsonObject3.add((String)entry.getKey(), ModuleState.preserveUnchanged(jsonObject.get((String)entry.getKey()), (JsonElement)entry.getValue(), jsonElement5));
                }
                return jsonObject3;
            }
        }
        return jsonElement != null && jsonElement2.equals(jsonElement3) ? jsonElement.deepCopy() : jsonElement2.deepCopy();
    }

    private static JsonObject readArchive(JsonObject jsonObject) {
        if (!jsonObject.has("legacySettings")) {
            return null;
        }
        JsonElement jsonElement = jsonObject.get("legacySettings");
        if (!jsonElement.isJsonObject()) {
            throw new IllegalArgumentException("Expected object");
        }
        JsonObject jsonObject2 = jsonElement.getAsJsonObject();
        if (jsonObject2.size() > 200) {
            throw new IllegalArgumentException("Too many legacy settings");
        }
        for (Map.Entry entry : jsonObject2.entrySet()) {
            String string = (String)entry.getKey();
            if (string.isEmpty() || string.length() > 128 || string.chars().anyMatch(Character::isISOControl)) {
                throw new IllegalArgumentException("Invalid profile field name");
            }
            if (Set.of("__proto__", "constructor", "prototype").contains(string) || PRIVATE_FIELD.matcher(string).matches()) {
                throw new IllegalArgumentException("Remove unsafe or authentication fields before sharing");
            }
            JsonElement jsonElement2 = (JsonElement)entry.getValue();
            if (!jsonElement2.isJsonPrimitive()) {
                throw new IllegalArgumentException("Invalid legacy value");
            }
            JsonPrimitive jsonPrimitive = jsonElement2.getAsJsonPrimitive();
            if (jsonPrimitive.isNumber()) {
                double d = jsonPrimitive.getAsDouble();
                if (!Double.isFinite(d) || d < -1.0E15 || d > 1.0E15) {
                    throw new IllegalArgumentException("Number outside supported range");
                }
            } else if (jsonPrimitive.isString()) {
                String string2 = jsonPrimitive.getAsString();
                if (string2.length() > 8192 || string2.chars().anyMatch(n -> Character.isISOControl(n) && n != 9 && n != 10 && n != 13)) {
                    throw new IllegalArgumentException("Invalid profile text");
                }
                if (string.equals("Text List")) continue;
            }
            if (jsonElement2.toString().length() <= 128) continue;
            throw new IllegalArgumentException("Invalid legacy value");
        }
        if (jsonObject2.toString().getBytes(StandardCharsets.UTF_8).length > 131072) {
            throw new IllegalArgumentException("Profile exceeds 128 KiB");
        }
        return jsonObject2.deepCopy();
    }
}

