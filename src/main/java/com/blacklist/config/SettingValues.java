/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;

public final class SettingValues {
    public static Object decode(Setting<?> setting, JsonElement jsonElement, boolean bl) {
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            throw new IllegalArgumentException("Expected setting primitive");
        }
        JsonPrimitive jsonPrimitive = jsonElement.getAsJsonPrimitive();
        if (setting instanceof BooleanSetting) {
            if (!jsonPrimitive.isBoolean()) {
                throw new IllegalArgumentException("Expected boolean");
            }
            return jsonPrimitive.getAsBoolean();
        }
        if (setting instanceof StringSetting) {
            StringSetting stringSetting = (StringSetting)setting;
            if (!jsonPrimitive.isString()) {
                throw new IllegalArgumentException("Expected text");
            }
            return stringSetting.check(jsonPrimitive.getAsString());
        }
        if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting)setting;
            if (!jsonPrimitive.isString()) throw new IllegalArgumentException("Expected mode text");
            String normalized = modeSetting.normalizeStoredValue(jsonPrimitive.getAsString());
            if (!modeSetting.acceptsValue(normalized)) {
                throw new IllegalArgumentException("Unsupported mode");
            }
            return normalized;
        }
        if (bl && !jsonPrimitive.isNumber()) {
            Integer hexColor = SettingValues.parseHexColor(setting, jsonPrimitive);
            if (hexColor == null) {
                throw new IllegalArgumentException("Expected number");
            }
            if (setting instanceof NumberSetting) {
                NumberSetting numberSetting = (NumberSetting)setting;
                double value = hexColor.doubleValue();
                return Math.max(numberSetting.getMin(), Math.min(numberSetting.getMax(), value));
            }
            return hexColor;
        }
        double d = jsonPrimitive.getAsDouble();
        if (!Double.isFinite(d)) {
            throw new IllegalArgumentException("Nonfinite setting");
        }
        if (setting instanceof NumberSetting) {
            NumberSetting numberSetting = (NumberSetting)setting;
            if (bl && (d < numberSetting.getMin() || d > numberSetting.getMax())) {
                // Clamp legacy/out-of-range saved values into the valid range
                // instead of discarding the setting back to its default.
                return Math.max(numberSetting.getMin(), Math.min(numberSetting.getMax(), d));
            }
            return d;
        }
        if (bl && (d != Math.rint(d) || d < -2.147483648E9 || d > 2.147483647E9)) {
            throw new IllegalArgumentException("Expected integer");
        }
        int n = jsonPrimitive.getAsInt();
        if (setting instanceof KeybindSetting && (n < -1 || n > 348)) {
            throw new IllegalArgumentException("Invalid keybind");
        }
        return n;
    }

    // Legacy configs sometimes stored colors as "#RRGGBB"/"AARRGGBB" strings.
    // Only unambiguous 6/8-digit hex is converted; anything else stays invalid.
    private static Integer parseHexColor(Setting<?> setting, JsonPrimitive jsonPrimitive) {
        if (setting instanceof KeybindSetting || !jsonPrimitive.isString()) {
            return null;
        }
        String raw = jsonPrimitive.getAsString().trim();
        if (raw.startsWith("#")) {
            raw = raw.substring(1);
        }
        try {
            if (raw.matches("[0-9a-fA-F]{6}")) {
                return 0xFF000000 | Integer.parseInt(raw, 16);
            }
            if (raw.matches("[0-9a-fA-F]{8}")) {
                return (int)Long.parseLong(raw, 16);
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }

    public static void apply(Setting setting, JsonElement jsonElement) {
        setting.setValue(SettingValues.decode(setting, jsonElement, false));
    }
}

