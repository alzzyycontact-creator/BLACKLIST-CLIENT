/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.RemovalFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.RemovalPolicy;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class Removals
extends Module {
    public static final List<String> EFFECTS = List.of("hurtCam", "scoreboard", "bossBar", "portal", "fire", "clip", "water", "nausea", "blindness", "darkness", "pumpkin", "fov", "breakParticles", "weather", "glowing", "lava");
    public static final List<String> SOUNDS = List.of("beacon", "weatherSound", "phantoms", "waterSound", "lavaSound");
    private static final boolean b = Removals.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<RemovalPolicy> h;
    private static Removals Q;
    private final Map<String, BooleanSetting> W = new LinkedHashMap<String, BooleanSetting>();

    public Removals() {
        super("Removals", "Hides screen effects and mutes ambient sounds", Category.VISUALS, -1);
        Q = this;
        this.Z("hurtCam", "Hurt Cam", "Hide hurt camera shake", true);
        this.Z("scoreboard", "Scoreboard", "Hide the sidebar scoreboard", false);
        this.Z("bossBar", "Boss Bar", "Hide boss health bars", false);
        this.Z("portal", "Portal", "Hide the portal screen overlay", false);
        this.Z("fire", "Fire", "Hide the first-person fire overlay", false);
        this.Z("clip", "Clip", "Hide the in-wall overlay and third-person camera collision", false);
        this.Z("water", "Water", "Clear Water: hide the underwater overlay and water fog", false);
        this.Z("nausea", "Nausea", "Hide nausea distortion and status-effect fog", false);
        this.Z("blindness", "Blindness", "Hide status-effect fog and nausea distortion", false);
        this.Z("darkness", "Darkness", "Hide status-effect fog and nausea distortion", false);
        this.Z("pumpkin", "Pumpkin", "Hide the carved pumpkin overlay", false);
        this.Z("fov", "FOV", "Hide dynamic field-of-view changes", false);
        this.Z("breakParticles", "Break Particles", "Hide block breaking and hit particles", false);
        this.Z("weather", "Weather", "Hide precipitation and rain splash particles", false);
        this.Z("glowing", "Glowing", "Hide vanilla glowing outlines", false);
        this.Z("lava", "Lava", "Hide lava fog", false);
        this.Z("beacon", "Beacon", "Mute beacon sounds", false);
        this.Z("weatherSound", "Weather Sound", "Mute rain and thunder sounds", false);
        this.Z("phantoms", "Phantoms", "Mute phantom sounds and parrot phantom imitations", false);
        this.Z("waterSound", "Water Sound", "Mute ambient underwater sounds", false);
        this.Z("lavaSound", "Lava Sound", "Mute lava bubbling and popping", false);
    }

    private void Z(String string, final String string2, String string3, boolean bl) {
        this.W.put(string, this.addSetting(new BooleanSetting(this, string, string3, bl){

            @Override
            public String getDisplayName() {
                return string2;
            }
        }));
    }

    public List<Setting<?>> effectSettings() {
        return EFFECTS.stream().<Setting<?>>map(this.W::get).toList();
    }

    public List<Setting<?>> soundSettings() {
        return SOUNDS.stream().<Setting<?>>map(this.W::get).toList();
    }

    @Override
    public List<String> getSearchAliases() { return List.of("Clear Water", "No Water Fog"); }

    public static Removals getInstance() {
        return Q;
    }

    public static boolean removes(String string) {
        if (Q == null || !Q.isRuntimeActive()) {
            return false;
        }
        BooleanSetting booleanSetting = Removals.Q.W.get(string);
        return booleanSetting != null && (Boolean)booleanSetting.getValue() != false && Removals.m() != null;
    }

    public static boolean removesStatusFog() {
        RemovalPolicy removalPolicy = Removals.m();
        return removalPolicy != null && removalPolicy.removesStatusFog(Removals::removes);
    }

    public static boolean removesNauseaWarp() {
        RemovalPolicy removalPolicy = Removals.m();
        return removalPolicy != null && removalPolicy.removesNauseaWarp(Removals::removes);
    }

    public static boolean blocksSound(String string) {
        RemovalPolicy removalPolicy = Removals.m();
        return removalPolicy != null && removalPolicy.blocksSound(string, Removals::removes);
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Removals", "Enabled; selected={}; existing camera and weather preferences retained", this.W.entrySet().stream().filter(entry -> (Boolean)((BooleanSetting)entry.getValue()).getValue()).map(Map.Entry::getKey).toList());
    }

    @Override
    public void onDisable() {
        BlacklistLog.info("Removals", "Disabled; native visual and sound decisions restored", new Object[0]);
    }

    private static RemovalPolicy m() {
        return b ? (h == null ? null : h.get()) : com.blacklist.loader.features.render.w4.B;
    }

    public static void useStreamedPolicy(Supplier<RemovalPolicy> supplier) {
        if (!b) {
            throw new IllegalStateException("The streamed Removals host requires its bootstrap marker");
        }
        h = Objects.requireNonNull(supplier);
    }
}

