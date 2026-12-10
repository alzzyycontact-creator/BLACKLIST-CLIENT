/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.control.InputBinding;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SettingBinds {
    private static final int B = 256;
    private final Map<String, Map<String, Integer>> d = new LinkedHashMap<String, Map<String, Integer>>();
    private List<Binding> z;
    private List<Module> w;

    public static boolean bindable(Setting<?> setting) {
        ModeSetting modeSetting;
        return setting instanceof BooleanSetting || setting instanceof ModeSetting && !(modeSetting = (ModeSetting)setting).isSearchable();
    }

    public static Module owner(List<Module> list, Setting<?> setting) {
        for (Module module : list) {
            for (Setting<?> setting2 : module.getSettings()) {
                if (setting2 != setting) continue;
                return module;
            }
        }
        return null;
    }

    public int get(Module module, Setting<?> setting) {
        Map<String, Integer> map = this.d.get(module.getName());
        return map == null ? -1 : map.getOrDefault(setting.getName(), -1);
    }

    public void set(Module module, Setting<?> setting, int n) {
        if (!SettingBinds.bindable(setting)) {
            throw new IllegalArgumentException("Only toggle and choice settings take a shortcut");
        }
        if (n != -1 && !InputBinding.bound(n)) {
            throw new IllegalArgumentException("Invalid bind code");
        }
        String string2 = SettingBinds.k(module.getName());
        String string3 = SettingBinds.t(setting.getName());
        if (n == -1) {
            Map<String, Integer> map = this.d.get(string2);
            if (map != null && map.remove(string3) != null && map.isEmpty()) {
                this.d.remove(string2);
            }
        } else {
            if (this.get(module, setting) == -1 && this.size() >= 256) {
                throw new IllegalArgumentException("Too many setting shortcuts");
            }
            this.d.computeIfAbsent(string2, string -> new LinkedHashMap()).put(string3, n);
        }
        this.z = null;
    }

    public int size() {
        return this.d.values().stream().mapToInt(Map::size).sum();
    }

    public List<Binding> resolve(List<Module> list) {
        if (this.z != null && this.w == list) {
            return this.z;
        }
        ArrayList<Binding> arrayList = new ArrayList<Binding>();
        for (Module module : list) {
            Map<String, Integer> map = this.d.get(module.getName());
            if (map == null) continue;
            for (Setting<?> setting : module.getSettings()) {
                Integer n = map.get(setting.getName());
                if (n == null || !SettingBinds.bindable(setting)) continue;
                arrayList.add(new Binding(module, setting, n));
            }
        }
        this.w = list;
        this.z = List.copyOf(arrayList);
        return this.z;
    }

    public SettingBinds copy() {
        return SettingBinds.load((JsonElement)this.save());
    }

    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        this.d.forEach((string, map) -> {
            JsonObject jsonObject2 = new JsonObject();
            map.forEach((arg_0, arg_1) -> ((JsonObject)jsonObject2).addProperty(arg_0, arg_1));
            jsonObject.add(string, (JsonElement)jsonObject2);
        });
        return jsonObject;
    }

    public static SettingBinds load(JsonElement jsonElement) {
        SettingBinds settingBinds = new SettingBinds();
        if (jsonElement == null || !jsonElement.isJsonObject()) {
            return settingBinds;
        }
        for (Map.Entry entry : jsonElement.getAsJsonObject().entrySet()) {
            if (!((JsonElement)entry.getValue()).isJsonObject()) continue;
            for (Map.Entry entry2 : ((JsonElement)entry.getValue()).getAsJsonObject().entrySet()) {
                try {
                    double d;
                    if (settingBinds.size() >= 256) {
                        return settingBinds;
                    }
                    JsonElement jsonElement2 = (JsonElement)entry2.getValue();
                    if (!jsonElement2.isJsonPrimitive() || !jsonElement2.getAsJsonPrimitive().isNumber() || (d = jsonElement2.getAsDouble()) != Math.rint(d) || !InputBinding.bound((int)d)) continue;
                    settingBinds.d.computeIfAbsent(SettingBinds.k((String)entry.getKey()), string -> new LinkedHashMap()).put(SettingBinds.t((String)entry2.getKey()), (int)d);
                }
                catch (RuntimeException runtimeException) {}
            }
        }
        return settingBinds;
    }

    private static String k(String string) {
        if (string == null || !string.matches("[A-Za-z0-9 _-]{1,128}") || string.isBlank()) {
            throw new IllegalArgumentException("Invalid module identifier");
        }
        return string;
    }

    private static String t(String string) {
        if (string == null || string.isEmpty() || string.length() > 128 || string.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid setting identifier");
        }
        return string;
    }

    public record Binding(Module module, Setting<?> setting, int code) {
    }
}

