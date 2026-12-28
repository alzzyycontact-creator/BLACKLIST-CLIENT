/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.option.CloudRenderMode
 *  net.minecraft.particle.ParticlesMode
 *  net.minecraft.client.render.ChunkBuilderMode
 */
package com.blacklist.module.modules.player;

import com.blacklist.gui.MenuServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.effect.EffectBudgets;
import java.util.List;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.render.ChunkBuilderMode;

public final class Performance
extends Module {
    private static Performance j;
    public final ModeSetting visualProfile = addSetting(new ModeSetting("Visual Profile",
            "Temporary quality ceiling while Performance is enabled; saved render preferences are retained",
            "Balanced", "Light", "Balanced", "Cinematic"));
    public final BooleanSetting crowdGuard = addSetting(new BooleanSetting("Crowd Guard",
            "Cap cosmetic detail around 12 or more nearby players; never hides players", true));
    private int nearbyPlayers, crowdTick;

    @Override public void onTick() {
        if (++crowdTick % 20 != 0) return;
        var mc = getMc();
        nearbyPlayers = mc.world == null || mc.player == null ? 0 : (int) mc.world.getPlayers().stream()
                .filter(p -> p != mc.player && p.squaredDistanceTo(mc.player) <= 32 * 32).count();
    }

    public static boolean crowded() {
        return j != null && j.isRuntimeActive() && j.crowdGuard.getValue() && j.nearbyPlayers >= 12;
    }

    public static int geometryLimit() {
        if (crowded()) return 4000;
        return j != null && j.isRuntimeActive() && j.visualProfile.is("Light") ? 6000 : 24000;
    }

    public String measurementStatus() {
        return com.blacklist.render.RenderProfiler.frames.snapshot().label();
    }

    public String budgetStatus() {
        return "Nearby players (32m): " + nearbyPlayers + " · crowd cap " + (crowded() ? "active" : "inactive")
                + " · geometry ceiling " + geometryLimit() + "/effect";
    }

    public final ModeSetting chunks = this.addSetting(new ModeSetting("Chunk Updates", "Balanced threads terrain updates but keeps player edits immediate; Threaded may delay visible block updates", "Balanced", "Balanced", "Threaded", "Unchanged"));
    public final BooleanSetting streaming = this.addSetting(new BooleanSetting("Streaming FPS Limit", "Cap gameplay FPS to leave GPU headroom for recording; never raises Minecraft's existing limit", false));
    public final NumberSetting streamingFps = this.addSetting(new NumberSetting("Streaming FPS", "Gameplay frame limit while recording or streaming", 120.0, 30.0, 240.0, 1.0));
    public final BooleanSetting mobile = this.addSetting(new BooleanSetting("Mobile Mode", "Reduces particles, clouds, effects and entity render distance while Performance is active; does not change saved video settings", false));
    public final BooleanSetting aggressive = this.addSetting(new BooleanSetting("Aggressive Mode", "Applies the reductions below together while Performance is on. Your video, effect and module settings stay as saved", false));
    public final BooleanSetting singleColor = this.addSetting(new BooleanSetting("Single Color Blocks", "Draws solid and cutout terrain in one color with its shapes, face shading and light. Water and glass keep their textures", false));
    public final ColorSetting blockColor = this.addSetting(new ColorSetting("Block Color", "Terrain color for Single Color Blocks", -4932926));
    public final ModeSetting particles = this.addSetting(new ModeSetting("Particles", "Caps Minecraft's particle setting; Unchanged keeps your video setting", "Decreased", "Unchanged", "Decreased", "Minimal"));
    public final ModeSetting clientEffects = this.addSetting(new ModeSetting("Client Effects", "Caps Blacklist effect detail and glow; Unchanged keeps your Render quality choices", "Low", "Unchanged", "Low", "Off"));
    public final BooleanSetting hideClouds = this.addSetting(new BooleanSetting("Hide Clouds", "Skips cloud rendering", true));
    public final NumberSetting entityDistance = this.addSetting(new NumberSetting("Entity Distance", "Share of your entity render distance; 100 keeps it", 100.0, 25.0, 100.0, 5.0));

    public Performance() {
        super("Performance", "Client effect quality settings always apply. Turn it on for smoother chunk updates and an optional FPS cap for recording", Category.PLAYER, -1);
        j = this;
        visualProfile.onChange(value -> com.blacklist.render.RenderProfiler.frames.reset());
        this.streamingFps.visibleWhen(this.streaming::getValue);
        this.chunks.onChange(string -> this.o());
        this.streaming.onChange(bl -> this.o());
        this.streamingFps.onChange(d -> this.o());
        this.mobile.onChange(bl -> this.o());
        for (Setting<?> setting : this.aggressiveSettings()) {
            if (setting != this.aggressive) {
                setting.visibleWhen(this.aggressive::getValue);
            }
            setting.onChange(object -> this.o());
        }
        this.blockColor.visibleWhen(() -> (Boolean)this.aggressive.getValue() != false && (Boolean)this.singleColor.getValue() != false);
        PostEffects.qualityCap = Performance::effectsCap;
    }

    public List<Setting<?>> policySettings() {
        return List.of(this.visualProfile, this.crowdGuard, this.chunks, this.streaming, this.streamingFps, this.mobile);
    }

    public List<Setting<?>> aggressiveSettings() {
        return List.of(this.aggressive, this.singleColor, this.blockColor, this.particles, this.clientEffects, this.hideClouds, this.entityDistance);
    }

    public List<Setting<?>> renderQualitySettings() {
        ModeSetting modeSetting = new ModeSetting("Bloom", "Glow quality for effects that request bloom", PostEffects.bloom.name(), "Off", "Low", "Medium", "High", "Ultra");
        modeSetting.onChange(string -> {
            PostEffects.bloom = PostEffects.Quality.valueOf(string);
        });
        ModeSetting modeSetting2 = new ModeSetting("Blur", "Blur quality behind the ClickGUI window and HUD panels", PostEffects.blur.name(), "Off", "Low", "Medium", "High", "Ultra");
        modeSetting2.onChange(string -> {
            PostEffects.blur = PostEffects.Quality.valueOf(string);
        });
        PostEffects.Quality quality = EffectBudgets.preference();
        ModeSetting modeSetting3 = new ModeSetting("Effects", "Particle detail, glow and refraction for trails and weather", quality == PostEffects.Quality.Medium ? "Balanced" : quality.name(), "Off", "Low", "Balanced", "High", "Ultra");
        modeSetting3.onChange(string -> {
            PostEffects.Quality quality2d;
            PostEffects.Quality quality2 = quality2d = string.equals("Balanced") ? PostEffects.Quality.Medium : PostEffects.Quality.valueOf(string);
            if (!MenuServices.setEffectsQuality(quality2d)) {
                PostEffects.Quality quality3 = MenuServices.preferences().effectsQuality;
                modeSetting3.setValue(quality3 == PostEffects.Quality.Medium ? "Balanced" : quality3.name());
            }
        });
        BooleanSetting booleanSetting = new BooleanSetting("Soft particles", "Fade glow and smoke where they meet solid surfaces", SoftParticles.enabled);
        booleanSetting.onChange(bl -> {
            if (!MenuServices.setSoftParticles(bl)) {
                booleanSetting.setValue(MenuServices.preferences().softParticles);
            }
        });
        return List.of(modeSetting, modeSetting2, modeSetting3, booleanSetting);
    }

    public static ChunkBuilderMode chunkPriority(ChunkBuilderMode chunkBuilderMode) {
        Performance performance = j;
        if (performance == null || !performance.isRuntimeActive()) {
            return chunkBuilderMode;
        }
        if (performance.chunks.is("Threaded")) {
            return ChunkBuilderMode.NONE;
        }
        if (performance.chunks.is("Balanced") && chunkBuilderMode == ChunkBuilderMode.NEARBY) {
            return ChunkBuilderMode.PLAYER_AFFECTED;
        }
        return chunkBuilderMode;
    }

    private static Performance O() {
        Performance performance = j;
        return performance != null && performance.isRuntimeActive() && (Boolean)performance.aggressive.getValue() != false ? performance : null;
    }

    public static boolean singleColorBlocks() {
        Performance performance = Performance.O();
        return performance != null && (Boolean)performance.singleColor.getValue() != false;
    }

    public static int blockColor() {
        Performance performance = j;
        return performance == null ? -4932926 : (Integer)performance.blockColor.getValue();
    }

    private static boolean mobileActive() {
        return j != null && j.isRuntimeActive() && j.mobile.getValue();
    }

    public static ParticlesMode particleStatus(ParticlesMode particlesMode) {
        if (mobileActive() || crowded() || j != null && j.isRuntimeActive() && j.visualProfile.is("Light")) return ParticlesMode.MINIMAL;
        Performance performance = Performance.O();
        if (performance == null || performance.particles.is("Unchanged")) {
            return particlesMode;
        }
        ParticlesMode particlesMode2 = performance.particles.is("Minimal") ? ParticlesMode.MINIMAL : ParticlesMode.DECREASED;
        return particlesMode.ordinal() >= particlesMode2.ordinal() ? particlesMode : particlesMode2;
    }

    public static CloudRenderMode cloudStatus(CloudRenderMode cloudRenderMode) {
        Performance performance = Performance.O();
        return mobileActive() || performance != null && (Boolean)performance.hideClouds.getValue() != false ? CloudRenderMode.OFF : cloudRenderMode;
    }

    public static double entityViewScale(double d) {
        Performance performance = Performance.O();
        double scale = performance == null ? 1.0 : (Double)performance.entityDistance.getValue() / 100.0;
        if (mobileActive()) scale = Math.min(scale, 0.5);
        return d * scale;
    }

    public static PostEffects.Quality effectsCap() {
        Performance performance = Performance.O();
        if (performance != null && performance.clientEffects.is("Off")) return PostEffects.Quality.Off;
        if (mobileActive() || crowded() || performance != null && performance.clientEffects.is("Low")) return PostEffects.Quality.Low;
        if (j == null || !j.isRuntimeActive()) return null;
        if (j.visualProfile.is("Light")) return PostEffects.Quality.Low;
        if (j.visualProfile.is("Balanced")) return PostEffects.Quality.Medium;
        return null; // Cinematic releases the ceiling; it never forces preferences upward.
    }

    public static int frameLimit(int n) {
        Performance performance = j;
        return performance != null && performance.isRuntimeActive() && (Boolean)performance.streaming.getValue() != false ? Math.min(n, ((Double)performance.streamingFps.getValue()).intValue()) : n;
    }

    private void o() {
        if (this.isRuntimeActive()) {
            this.R();
        }
    }

    private void R() {
        BlacklistLog.info("Performance", "Chunk updates={}; recording FPS limit={}", this.chunks.getValue(), (Boolean)this.streaming.getValue() != false ? Integer.valueOf(((Double)this.streamingFps.getValue()).intValue()) : "off");
        if (this.mobile.getValue()) {
            BlacklistLog.info("Performance", "Mobile mode: minimal particles, hidden clouds, low effects, at most 50% entity distance", new Object[0]);
        }
        if (((Boolean)this.aggressive.getValue()).booleanValue()) {
            BlacklistLog.info("Performance", "Aggressive: single color={} ({}), particles={}, client effects={}, clouds={}, entity distance={}%", this.singleColor.getValue(), this.blockColor.getValueAsString(), this.particles.getValue(), this.clientEffects.getValue(), (Boolean)this.hideClouds.getValue() != false ? "hidden" : "unchanged", ((Double)this.entityDistance.getValue()).intValue());
        }
    }

    @Override
    public void onEnable() {
        this.R();
    }

    @Override
    public void onDisable() {
        nearbyPlayers = crowdTick = 0;
        BlacklistLog.info("Performance", "Native render policy released; video preferences retained", new Object[0]);
    }
}

