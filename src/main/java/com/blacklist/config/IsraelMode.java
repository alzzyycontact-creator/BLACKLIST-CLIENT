/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.config.SettingValues;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.setting.Setting;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class IsraelMode {
    private static final Gson S = new Gson();
    private boolean J;
    private boolean y;
    private String G = "";
    private JsonObject T;

    public boolean enabled() {
        return this.J && this.y;
    }

    public void profileChanged(String string, String string2) {
        if (this.J && this.G.equals(string)) {
            this.G = Profiles.safeName(string2);
        }
    }

    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("active", Boolean.valueOf(this.J));
        if (this.J && this.T != null) {
            jsonObject.addProperty("profile", this.G);
            jsonObject.add("previous", (JsonElement)this.T.deepCopy());
        }
        return jsonObject;
    }

    public static IsraelMode load(JsonObject jsonObject) {
        IsraelMode israelMode = new IsraelMode();
        try {
            JsonObject jsonObject2;
            if (!Profiles.bool(jsonObject.get("active"))) {
                return israelMode;
            }
            String string = Profiles.safeName(Profiles.text(jsonObject, "profile", 128));
            JsonObject jsonObject3 = jsonObject.getAsJsonObject("previous");
            if (jsonObject3 == null || jsonObject3.size() != 4) {
                throw new IllegalArgumentException("Incomplete restore journal");
            }
            JsonElement jsonElement = jsonObject3.get("China Hat");
            if (jsonElement instanceof JsonObject && (jsonElement = (jsonObject2 = (JsonObject)jsonElement).get("settings")) instanceof JsonObject) {
                JsonObject jsonObject4 = (JsonObject)jsonElement;
                ChinaHat.migrate(jsonObject4);
                ChinaHat.addMissingHats(jsonObject4);
            }
            israelMode.J = true;
            israelMode.G = string;
            israelMode.T = jsonObject3.deepCopy();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Israel mode", "Invalid local restore journal ignored; profile values retained: {}", runtimeException.toString());
        }
        return israelMode;
    }

    private static <T extends Module> T q(List<Module> list, Class<T> clazz) {
        return (T)list.stream().filter(clazz::isInstance).map(clazz::cast).findFirst().orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + clazz.getSimpleName()));
    }

    private static List<Target> i(List<Module> list) {
        CustomSky customSky = IsraelMode.q(list, CustomSky.class);
        ChinaHat chinaHat = IsraelMode.q(list, ChinaHat.class);
        JumpFX jumpFX = IsraelMode.q(list, JumpFX.class);
        HitFX hitFX = IsraelMode.q(list, HitFX.class);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Setting<?> setting : chinaHat.styleSettings()) {
            linkedHashMap.put(setting, setting.getName().equals("Kippah"));
        }
        linkedHashMap.put(chinaHat.selfSetting(), true);
        return List.of(new Target(customSky, Map.of(customSky.styleSelector(), "Israel Flag")), new Target(chinaHat, linkedHashMap), new Target(jumpFX, Map.of(jumpFX.modeSetting(), "Star of David")), new Target(hitFX, Map.of(hitFX.presetSetting(), "Cash", hitFX.particlesSetting(), true)));
    }

    private static JsonObject r(List<Target> list) {
        JsonObject jsonObject = new JsonObject();
        for (Target target : list) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("enabled", Boolean.valueOf(target.module.isEnabled()));
            JsonObject jsonObject3 = new JsonObject();
            target.values.keySet().forEach(setting -> jsonObject3.add(setting.getName(), S.toJsonTree(setting.getValue())));
            jsonObject2.add("settings", (JsonElement)jsonObject3);
            jsonObject.add(target.module.getName(), (JsonElement)jsonObject2);
        }
        return jsonObject;
    }

    private static List<Target> N(List<Target> list, JsonObject jsonObject) {
        if (jsonObject == null || jsonObject.size() != list.size()) {
            throw new IllegalArgumentException("Invalid restore journal");
        }
        ArrayList<Target> arrayList = new ArrayList<Target>();
        for (Target target : list) {
            JsonObject jsonObject2 = jsonObject.getAsJsonObject(target.module.getName());
            Profiles.bool(jsonObject2.get("enabled"));
            JsonObject jsonObject3 = jsonObject2.getAsJsonObject("settings");
            if (jsonObject3.size() != target.values.size()) {
                throw new IllegalArgumentException("Unexpected restore settings");
            }
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (Setting<?> setting : target.values.keySet()) {
                linkedHashMap.put(setting, SettingValues.decode(setting, jsonObject3.get(setting.getName()), true));
            }
            arrayList.add(new Target(target.module, linkedHashMap));
        }
        return arrayList;
    }

    private static void Z(List<Target> list, JsonObject jsonObject) {
        for (Target target : list) {
            target.values.forEach((setting, object) -> {
                if (!Objects.equals(setting.getValue(), object)) {
                    ((Setting)setting).setValue(object);
                }
            });
            boolean bl = jsonObject == null || Profiles.bool(jsonObject.getAsJsonObject(target.module.getName()).get("enabled"));
            target.module.setEnabled(bl);
            if (target.module.isEnabled() == bl) continue;
            throw new IllegalStateException("Cosmetic activation failed: " + target.module.getName());
        }
    }

    public boolean setEnabled(boolean bl, List<Module> list, String string, BooleanSupplier booleanSupplier) {
        if (bl == this.enabled()) {
            return true;
        }
        try {
            List<Target> list2 = IsraelMode.i(list);
            if (bl) {
                this.T = IsraelMode.r(list2);
                this.G = Profiles.safeName(string);
                this.J = true;
                if (!booleanSupplier.getAsBoolean()) {
                    this.J = false;
                    this.T = null;
                    return false;
                }
                this.y = true;
                try {
                    IsraelMode.Z(list2, null);
                }
                catch (RuntimeException runtimeException) {
                    try {
                        IsraelMode.Z(IsraelMode.N(list2, this.T), this.T);
                        this.y = false;
                        this.J = false;
                    }
                    catch (RuntimeException runtimeException2) {
                        runtimeException.addSuppressed(runtimeException2);
                    }
                    booleanSupplier.getAsBoolean();
                    throw runtimeException;
                }
            }
            List<Target> list3 = IsraelMode.N(list2, this.T);
            this.J = false;
            if (!booleanSupplier.getAsBoolean()) {
                this.J = true;
                return false;
            }
            try {
                IsraelMode.Z(list3, this.T);
                this.y = false;
                this.T = null;
                this.G = "";
            }
            catch (RuntimeException runtimeException) {
                this.J = true;
                try {
                    IsraelMode.Z(list2, null);
                }
                catch (RuntimeException runtimeException3) {
                    runtimeException.addSuppressed(runtimeException3);
                }
                booleanSupplier.getAsBoolean();
                throw runtimeException;
            }
            BlacklistLog.info("Israel mode", bl ? "Enabled four cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored", new Object[0]);
            return true;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Israel mode", "Could not change cosmetic preset; restore journal retained where needed", runtimeException);
            return false;
        }
    }

    public boolean resume(List<Module> list, String string, BooleanSupplier booleanSupplier) {
        if (!this.J || this.y) {
            return true;
        }
        try {
            if (!this.G.equals(string)) {
                throw new IllegalArgumentException("Active profile changed outside the client");
            }
            List<Target> list2 = IsraelMode.i(list);
            List<Target> list3 = IsraelMode.N(list2, this.T);
            try {
                IsraelMode.Z(list2, null);
                this.y = true;
            }
            catch (RuntimeException runtimeException) {
                try {
                    IsraelMode.Z(list3, this.T);
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                    this.y = true;
                    BlacklistLog.error("Israel mode", "Preset recovery failed; local restore journal retained for Off retry", runtimeException);
                    return false;
                }
                throw runtimeException;
            }
            BlacklistLog.info("Israel mode", "Resumed local cosmetic preset for {}", this.G);
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.y = false;
            this.J = false;
            this.T = null;
            this.G = "";
            booleanSupplier.getAsBoolean();
            BlacklistLog.error("Israel mode", "Could not resume preset; loaded profile retained", runtimeException);
            return false;
        }
    }

    public void beforeProfileLoad(List<Module> list, BooleanSupplier booleanSupplier) {
        if (this.enabled() && !this.setEnabled(false, list, this.G, booleanSupplier)) {
            throw new IllegalStateException("Israel mode restore/save failed; configuration load cancelled");
        }
    }

    public void preserveBaseline(Module module, JsonObject jsonObject) {
        if (!this.enabled() || this.T == null || !this.T.has(module.getName())) {
            return;
        }
        JsonObject jsonObject2 = this.T.getAsJsonObject(module.getName());
        jsonObject.add("enabled", jsonObject2.get("enabled").deepCopy());
        JsonObject jsonObject3 = jsonObject.getAsJsonObject("settings");
        jsonObject2.getAsJsonObject("settings").entrySet().forEach(entry -> jsonObject3.add((String)entry.getKey(), ((JsonElement)entry.getValue()).deepCopy()));
    }

    private record Target(Module module, Map<Setting<?>, Object> values) {
    }
}

