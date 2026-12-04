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

public final class SignatureMode {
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

    public static SignatureMode load(JsonObject jsonObject) {
        SignatureMode signatureMode = new SignatureMode();
        try {
            JsonObject jsonObject2;
            if (!Profiles.bool(jsonObject.get("active"))) {
                return signatureMode;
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
            migrateMode(jsonObject3, "CustomSky", "Sky Style", "Israel Flag", "Blacklist Flag");
            migrateMode(jsonObject3, "JumpFX", "Mode", "Star of David", "BL");
            migrateMode(jsonObject3, "JumpFX", "Mode", "Hex Star", "BL");
            migrateMode(jsonObject3, "HitFX", "Preset", "Cash", "BL");
            signatureMode.J = true;
            signatureMode.G = string;
            signatureMode.T = jsonObject3.deepCopy();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Signature Mode", "Invalid local restore journal ignored; profile values retained: {}", runtimeException.toString());
        }
        return signatureMode;
    }

    private static void migrateMode(JsonObject journal, String module, String key, String oldValue, String newValue) {
        JsonObject saved = journal.getAsJsonObject(module);
        if (saved == null || !saved.has("settings") || !saved.get("settings").isJsonObject()) return;
        JsonObject settings = saved.getAsJsonObject("settings");
        JsonElement value = settings.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                && oldValue.equals(value.getAsString())) settings.addProperty(key, newValue);
    }

    private static <T extends Module> T q(List<Module> list, Class<T> clazz) {
        return (T)list.stream().filter(clazz::isInstance).map(clazz::cast).findFirst().orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + clazz.getSimpleName()));
    }

    private static List<Target> i(List<Module> list) {
        CustomSky customSky = SignatureMode.q(list, CustomSky.class);
        ChinaHat chinaHat = SignatureMode.q(list, ChinaHat.class);
        JumpFX jumpFX = SignatureMode.q(list, JumpFX.class);
        HitFX hitFX = SignatureMode.q(list, HitFX.class);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Setting<?> setting : chinaHat.styleSettings()) {
            linkedHashMap.put(setting, setting.getName().equals("Crown"));
        }
        linkedHashMap.put(chinaHat.selfSetting(), true);
        return List.of(new Target(customSky, Map.of(customSky.styleSelector(), "Blacklist Flag")), new Target(chinaHat, linkedHashMap), new Target(jumpFX, Map.of(jumpFX.modeSetting(), "Ripple")), new Target(hitFX, Map.of(hitFX.presetSetting(), "BL", hitFX.particlesSetting(), true)));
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
            List<Target> list2 = SignatureMode.i(list);
            if (bl) {
                this.T = SignatureMode.r(list2);
                this.G = Profiles.safeName(string);
                this.J = true;
                if (!booleanSupplier.getAsBoolean()) {
                    this.J = false;
                    this.T = null;
                    return false;
                }
                this.y = true;
                try {
                    SignatureMode.Z(list2, null);
                }
                catch (RuntimeException runtimeException) {
                    try {
                        SignatureMode.Z(SignatureMode.N(list2, this.T), this.T);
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
            List<Target> list3 = SignatureMode.N(list2, this.T);
            this.J = false;
            if (!booleanSupplier.getAsBoolean()) {
                this.J = true;
                return false;
            }
            try {
                SignatureMode.Z(list3, this.T);
                this.y = false;
                this.T = null;
                this.G = "";
            }
            catch (RuntimeException runtimeException) {
                this.J = true;
                try {
                    SignatureMode.Z(list2, null);
                }
                catch (RuntimeException runtimeException3) {
                    runtimeException.addSuppressed(runtimeException3);
                }
                booleanSupplier.getAsBoolean();
                throw runtimeException;
            }
            BlacklistLog.info("Signature Mode", bl ? "Enabled four cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored", new Object[0]);
            return true;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Signature Mode", "Could not change cosmetic preset; restore journal retained where needed", runtimeException);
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
            List<Target> list2 = SignatureMode.i(list);
            List<Target> list3 = SignatureMode.N(list2, this.T);
            try {
                SignatureMode.Z(list2, null);
                this.y = true;
            }
            catch (RuntimeException runtimeException) {
                try {
                    SignatureMode.Z(list3, this.T);
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                    this.y = true;
                    BlacklistLog.error("Signature Mode", "Preset recovery failed; local restore journal retained for Off retry", runtimeException);
                    return false;
                }
                throw runtimeException;
            }
            BlacklistLog.info("Signature Mode", "Resumed local cosmetic preset for {}", this.G);
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.y = false;
            this.J = false;
            this.T = null;
            this.G = "";
            booleanSupplier.getAsBoolean();
            BlacklistLog.error("Signature Mode", "Could not resume preset; loaded profile retained", runtimeException);
            return false;
        }
    }

    public void beforeProfileLoad(List<Module> list, BooleanSupplier booleanSupplier) {
        if (this.enabled() && !this.setEnabled(false, list, this.G, booleanSupplier)) {
            throw new IllegalStateException("Signature Mode restore/save failed; configuration load cancelled");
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

