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
import com.blacklist.module.modules.render.AmbientParticles;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.TargetAura;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.setting.Setting;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

public final class BlacklistPreset {
    private static final Gson M = new Gson();
    private boolean x;
    private boolean p;
    private String K = "";
    private JsonObject A;
    private int I = 3;

    public boolean enabled() {
        return this.x && this.p;
    }

    public void profileChanged(String string, String string2) {
        if (this.x && this.K.equals(string)) {
            this.K = Profiles.safeName(string2);
        }
    }

    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("active", Boolean.valueOf(this.x));
        jsonObject.addProperty("version", (Number)this.I);
        if (this.x && this.A != null) {
            jsonObject.addProperty("profile", this.K);
            jsonObject.add("previous", (JsonElement)this.A.deepCopy());
        }
        return jsonObject;
    }

    public static BlacklistPreset load(JsonObject jsonObject) {
        BlacklistPreset blacklistPreset = new BlacklistPreset();
        try {
            int n;
            if (!Profiles.bool(jsonObject.get("active"))) {
                return blacklistPreset;
            }
            String string = Profiles.safeName(Profiles.text(jsonObject, "profile", 128));
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("previous");
            if (jsonObject.has("version")) {
                Profiles.number(jsonObject.get("version"), 1.0, 3.0, true);
            }
            int n2 = n = jsonObject.has("version") ? jsonObject.get("version").getAsInt() : 1;
            if (jsonObject2 == null || jsonObject2.size() != (n == 1 ? 6 : 8)) {
                throw new IllegalArgumentException("Incomplete restore journal");
            }
            blacklistPreset.I = n;
            blacklistPreset.x = true;
            blacklistPreset.K = string;
            blacklistPreset.A = jsonObject2.deepCopy();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Blacklist Preset", "Invalid local restore journal ignored; profile values retained: {}", runtimeException.toString());
        }
        return blacklistPreset;
    }

    private static <T extends Module> T N(List<Module> list, Class<T> clazz) {
        return (T)list.stream().filter(clazz::isInstance).map(clazz::cast).findFirst().orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + clazz.getSimpleName()));
    }

    private static Target P(List<Module> list, Class<? extends Module> clazz, Object ... objectArray) {
        Module module = BlacklistPreset.N(list, clazz);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (int i = 0; i < objectArray.length; i += 2) {
            String string = (String)objectArray[i];
            Setting setting2 = module.getSettings().stream().filter(setting -> setting.getName().equals(string)).findFirst().orElseThrow(() -> new IllegalStateException("Missing preset field: " + module.getName() + "/" + string));
            Object object = SettingValues.decode(setting2, M.toJsonTree(objectArray[i + 1]), true);
            linkedHashMap.put(setting2, object);
        }
        return new Target(module, linkedHashMap);
    }

    private static List<Target> M(List<Module> list) {
        return List.of(BlacklistPreset.P(list, CustomSky.class, "Sky Style", "Nebula", "Nebula Brightness", 0.75, "Nebula Saturation", 0.85, "Nebula Intensity", 0.65, "Nebula Motion", "Flow", "Nebula Animation Speed", 1.0, "Nebula Flow Strength", 0.35, "Nebula Scale", 1.0, "Nebula Color", -1, "Nebula Rotation Speed", 0.02, "Match Fog", true, "Clouds", false), BlacklistPreset.P(list, SelfVisuals.class, "Style", "Outline", "Model Opacity", 0.85, "Outline", true, "Outline Color", -988929, "Outline Thickness", 1.5, "Outline Opacity", 0.8, "Outline Bloom", true, "Model Bloom", false, "Third Person", true), BlacklistPreset.P(list, Trails.class, "Style", "Glow", "Player", true, "Width", 0.09, "Lifetime", 0.8, "Bloom", true, "Smoothing", true, "Color", -2043905, "Gradient", -7909428, "Trail Particles", true), BlacklistPreset.P(list, TargetAura.class, "Style", "Halo", "Speed", 0.45, "Width", 0.035, "Particles Per Second", 12.0, "Bloom", true, "Theme Colors", false, "Color", -1780481, "Gradient", -7054365), BlacklistPreset.P(list, HitFX.class, "Preset", "Energy", "Particles", true, "Hit Rings", true, "Amount", 14.0, "Size", 0.07, "Lifetime", 0.6, "Bloom", true, "Color", -2571009, "Gradient", -7977523, "Ring Size", 0.7, "Ring Fade", 0.55), BlacklistPreset.P(list, JumpFX.class, "Mode", "Terrain", "Color Theme", "Custom", "Color", -3758859, "Maximum Radius", 3.0, "Pulse Duration", 0.9, "Opacity", 0.7, "Glow Intensity", 0.55), BlacklistPreset.P(list, WorldColor.class, "Ambient Color", -5342721, "Ambient Strength", 0.65, "Tint", -1517057, "Shadow Tint", -3363084, "Highlight Tint", -923393, "Saturation", 0.85, "Contrast", 1.0, "Exposure", 0.05, "Gamma", 1.0, "Vignette", 0.08), BlacklistPreset.P(list, AmbientParticles.class, "Style", "Both", "Radius", 12.0, "Height", 10.0, "Density", 160.0, "Lifetime", 5.0, "Speed", 1.5, "Size", 0.05, "Comet Count", 12.0, "Vertical Travel", 3.0, "Sideways Travel", 2.5, "Motion Period", 5.0, "Maximum Particles", 1536.0, "Trail Length", 0.8, "Trail Width", 0.025, "Color", -1517057, "Tail Color", -6794006, "Opacity", 0.7, "Bloom", true));
    }

    private static JsonObject t(List<Target> list) {
        JsonObject jsonObject = new JsonObject();
        for (Target target : list) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("enabled", Boolean.valueOf(target.module.isEnabled()));
            JsonObject jsonObject3 = new JsonObject();
            target.values.keySet().forEach(setting -> jsonObject3.add(setting.getName(), M.toJsonTree(setting.getValue())));
            jsonObject2.add("settings", (JsonElement)jsonObject3);
            jsonObject.add(target.module.getName(), (JsonElement)jsonObject2);
        }
        return jsonObject;
    }

    private static List<Target> e(List<Target> list, JsonObject jsonObject) {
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

    private static void T(List<Target> list, JsonObject jsonObject) {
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

    private static void v(BooleanSupplier booleanSupplier, RuntimeException runtimeException) {
        try {
            if (!booleanSupplier.getAsBoolean()) {
                BlacklistLog.warn("Blacklist Preset", "Recovery preference save failed; in-memory state retained for retry", new Object[0]);
            }
        }
        catch (RuntimeException runtimeException2) {
            runtimeException.addSuppressed(runtimeException2);
        }
    }

    public boolean setEnabled(boolean bl, List<Module> list, String string, BooleanSupplier booleanSupplier) {
        if (bl == this.enabled()) {
            return true;
        }
        try {
            List<Target> list2 = BlacklistPreset.M(list);
            if (bl) {
                this.I = 3;
                this.A = BlacklistPreset.t(list2);
                this.K = Profiles.safeName(string);
                this.x = true;
                try {
                    if (!booleanSupplier.getAsBoolean()) {
                        this.x = false;
                        this.A = null;
                        this.K = "";
                        return false;
                    }
                }
                catch (RuntimeException runtimeException) {
                    this.x = false;
                    this.A = null;
                    this.K = "";
                    throw runtimeException;
                }
                this.p = true;
                try {
                    BlacklistPreset.T(list2, null);
                }
                catch (RuntimeException runtimeException) {
                    try {
                        BlacklistPreset.T(BlacklistPreset.e(list2, this.A), this.A);
                        this.p = false;
                        this.x = false;
                    }
                    catch (RuntimeException runtimeException2) {
                        runtimeException.addSuppressed(runtimeException2);
                    }
                    BlacklistPreset.v(booleanSupplier, runtimeException);
                    throw runtimeException;
                }
            }
            List<Target> list3 = BlacklistPreset.e(list2, this.A);
            this.x = false;
            try {
                if (!booleanSupplier.getAsBoolean()) {
                    this.x = true;
                    return false;
                }
            }
            catch (RuntimeException runtimeException) {
                this.x = true;
                throw runtimeException;
            }
            try {
                BlacklistPreset.T(list3, this.A);
                this.p = false;
                this.A = null;
                this.K = "";
            }
            catch (RuntimeException runtimeException) {
                this.x = true;
                try {
                    BlacklistPreset.T(list2, null);
                }
                catch (RuntimeException runtimeException3) {
                    runtimeException.addSuppressed(runtimeException3);
                }
                BlacklistPreset.v(booleanSupplier, runtimeException);
                throw runtimeException;
            }
            BlacklistLog.info("Blacklist Preset", bl ? "Enabled eight cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored", new Object[0]);
            return true;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Blacklist Preset", "Could not change cosmetic preset; restore journal retained where needed", runtimeException);
            return false;
        }
    }

    public boolean resume(List<Module> list, String string, BooleanSupplier booleanSupplier) {
        if (!this.x || this.p) {
            return true;
        }
        try {
            if (!this.K.equals(string)) {
                throw new IllegalArgumentException("Active profile changed outside the client");
            }
            List<Target> list2 = BlacklistPreset.M(list);
            if (this.I < 3 && !this.i(list2, booleanSupplier)) {
                return false;
            }
            List<Target> list3 = BlacklistPreset.e(list2, this.A);
            try {
                BlacklistPreset.T(list2, null);
                this.p = true;
            }
            catch (RuntimeException runtimeException) {
                try {
                    BlacklistPreset.T(list3, this.A);
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                    this.p = true;
                    BlacklistLog.error("Blacklist Preset", "Preset recovery failed; local restore journal retained for Off retry", runtimeException);
                    return false;
                }
                throw runtimeException;
            }
            BlacklistLog.info("Blacklist Preset", "Resumed local cosmetic preset for {}", this.K);
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.p = false;
            this.x = false;
            this.A = null;
            this.K = "";
            BlacklistPreset.v(booleanSupplier, runtimeException);
            BlacklistLog.error("Blacklist Preset", "Could not resume preset; loaded profile retained", runtimeException);
            return false;
        }
    }

    private boolean i(List<Target> list, BooleanSupplier booleanSupplier) {
        JsonObject jsonObject = BlacklistPreset.t(list);
        Set<String> set = Set.of("Sky Style", "Nebula Brightness", "Nebula Saturation", "Nebula Intensity");
        Set<String> set2 = Set.of("Vertical Travel", "Sideways Travel", "Motion Period", "Maximum Particles");
        int n = 0;
        for (Target target : list) {
            Set<String> set3;
            if (this.I == 1 && (target.module instanceof WorldColor || target.module instanceof AmbientParticles)) continue;
            JsonObject jsonObject2 = this.A.getAsJsonObject(target.module.getName());
            Profiles.bool(jsonObject2.get("enabled"));
            JsonObject jsonObject3 = jsonObject2.getAsJsonObject("settings");
            Set<String> set4 = set3 = this.I == 1 && target.module instanceof CustomSky ? set : target.values.keySet().stream().map(Setting::getName).filter(string -> !(target.module instanceof AmbientParticles) || !set2.contains(string)).collect(Collectors.toSet());
            if (!jsonObject3.keySet().equals(set3)) {
                throw new IllegalArgumentException("Invalid legacy restore fields");
            }
            JsonObject jsonObject4 = jsonObject.getAsJsonObject(target.module.getName());
            jsonObject4.add("enabled", jsonObject2.get("enabled").deepCopy());
            for (Setting<?> setting : target.values.keySet()) {
                if (!jsonObject3.has(setting.getName())) continue;
                SettingValues.decode(setting, jsonObject3.get(setting.getName()), true);
                jsonObject4.getAsJsonObject("settings").add(setting.getName(), jsonObject3.get(setting.getName()).deepCopy());
            }
            ++n;
        }
        if (n != this.A.size()) {
            throw new IllegalArgumentException("Invalid legacy restore modules");
        }
        JsonObject jsonObject5 = this.A;
        int n2 = this.I;
        this.A = jsonObject;
        this.I = 3;
        try {
            if (booleanSupplier.getAsBoolean()) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Blacklist Preset", "Preset journal upgrade save failed; loaded profile retained: {}", runtimeException.toString());
        }
        this.A = jsonObject5;
        this.I = n2;
        return false;
    }

    public void beforeProfileLoad(List<Module> list, BooleanSupplier booleanSupplier) {
        if (this.enabled() && !this.setEnabled(false, list, this.K, booleanSupplier)) {
            throw new IllegalStateException("Blacklist Preset restore/save failed; configuration load cancelled");
        }
    }

    public void preserveBaseline(Module module, JsonObject jsonObject) {
        if (!this.enabled() || this.A == null || !this.A.has(module.getName())) {
            return;
        }
        JsonObject jsonObject2 = this.A.getAsJsonObject(module.getName());
        jsonObject.add("enabled", jsonObject2.get("enabled").deepCopy());
        JsonObject jsonObject3 = jsonObject.getAsJsonObject("settings");
        jsonObject2.getAsJsonObject("settings").entrySet().forEach(entry -> jsonObject3.add((String)entry.getKey(), ((JsonElement)entry.getValue()).deepCopy()));
    }

    private record Target(Module module, Map<Setting<?>, Object> values) {
    }
}

