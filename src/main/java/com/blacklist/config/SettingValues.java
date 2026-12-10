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
            throw new IllegalArgumentException("Expected number");
        }
        double d = jsonPrimitive.getAsDouble();
        if (!Double.isFinite(d)) {
            throw new IllegalArgumentException("Nonfinite setting");
        }
        if (setting instanceof NumberSetting) {
            NumberSetting numberSetting = (NumberSetting)setting;
            if (bl && (d < numberSetting.getMin() || d > numberSetting.getMax())) {
                throw new IllegalArgumentException("Setting outside range");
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

    public static void apply(Setting setting, JsonElement jsonElement) {
        setting.setValue(SettingValues.decode(setting, jsonElement, false));
    }
}

