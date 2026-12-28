/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.HitFxFactory
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.ImpactBursts;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HitFX
extends Module {
    private static final boolean K = HitFX.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ImpactBursts> N;
    private static Supplier<ImpactBursts> i;
    private static HitFX g;
    private final ModeSetting O = this.addSetting(new ModeSetting("Preset", "Choose a complete impact style; its behavior is explained below", "Clean", "Clean", "Energy", "Spark", "Petal", "Heavy", "BL", "Bloom"));
    private final BooleanSetting d = this.addSetting(new BooleanSetting("Screen Impact", "Brief subtle exposure and edge pulse", false));
    private final NumberSetting h = this.addSetting(new NumberSetting("Ring Thickness", "Shockwave width", 0.045, 0.01, 0.2, 0.005));
    private final ImpactBursts z = K ? null : new com.blacklist.loader.features.render.gk();
    private final ModeSetting r = this.addSetting(new ModeSetting("Particle Type", "Accent shape for Clean; the other presets choose their own shapes", "Star", "Spark", "Glow", "Circle", "Star", "Triangle", "Streak", "Textured"));
    private final NumberSetting A = this.addSetting(new NumberSetting("Amount", "Burst density: higher values emit more particles in every layer", 18.0, 1.0, 100.0, 1.0));
    private final NumberSetting H = this.addSetting(new NumberSetting("Size", "World-space particle size", 0.08, 0.02, 0.3, 0.01));
    private final NumberSetting M = this.addSetting(new NumberSetting("Lifetime", "Seconds", 0.8, 0.2, 4.0, 0.1));
    private final NumberSetting b = this.addSetting(new NumberSetting("Maximum", "HitFX particle limit; raise only if repeated bursts reach the limit", 1000.0, 100.0, 2000.0, 100.0));
    private final NumberSetting l = this.addSetting(new NumberSetting("Distance", "Render distance", 64.0, 8.0, 128.0, 8.0));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
    private final ColorSetting F = this.addSetting(new ColorSetting("Color", "Start color", Theme.accent));
    private final ColorSetting Q = this.addSetting(new ColorSetting("Gradient", "End color", Theme.secondary));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Bloom", "Submit glow mask", true));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Particles", "Emit particles", true));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Hit Rings", "Expanding surface or airborne impact rings", true));
    private final NumberSetting v = this.addSetting(new NumberSetting("Ring Size", "Final radius", 0.8, 0.2, 2.0, 0.1));
    private final NumberSetting R = this.addSetting(new NumberSetting("Ring Speed", "Expansion multiplier", 1.0, 0.5, 3.0, 0.1));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Entity Hit Color", "Tint hurt entity models", false));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Hit Trails", "Additional streaks on impact", true));
    private final NumberSetting n = this.addSetting(new NumberSetting("Ring Fade", "Ring lifetime in seconds", 0.7, 0.2, 3.0, 0.1));
    private final NumberSetting T = this.addSetting(HitFX.u("Bloom Count", "Soft sprites per impact", 15.0, 3.0, 30.0, 1.0));
    private final NumberSetting m = this.addSetting(HitFX.u("Bloom Size", "Full sprite width in blocks", 0.25, 0.05, 0.5, 0.01));
    private final NumberSetting S = this.addSetting(HitFX.u("Bloom Lifetime", "Seconds before the sprites expire", 1.5, 0.5, 3.0, 0.1));
    private final NumberSetting p = this.addSetting(HitFX.u("Bloom Spread", "Initial travel in blocks per tick", 0.08, 0.02, 0.15, 0.01));
    private final NumberSetting G = this.addSetting(HitFX.u("Bloom Gravity", "Downward acceleration per tick", 0.015, 0.005, 0.03, 0.001));
    private final NumberSetting W = this.addSetting(HitFX.u("Bloom Fade Speed", "Higher values fade faster", 1.0, 0.3, 2.0, 0.1));
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Bloom Color Animation", "Cycle each sprite through rainbow colors", false));
    private Object o;
    private Object f;
    private int w = -1;

    public boolean suppressesVanillaHitParticles() {
        return this.isOperational();
    }

    public boolean suppressesVanillaSpawnParticles() {
        return this.isRuntimeActive();
    }

    public boolean tintEnabled() {
        return this.isOperational() && (Boolean)this.Y.getValue() != false;
    }

    public int hitColor() {
        return (Boolean)this.s.getValue() != false ? Theme.accent : (Integer)this.F.getValue();
    }

    private int z() {
        return (Boolean)this.s.getValue() != false ? Theme.secondary : (Integer)this.Q.getValue();
    }

    private static NumberSetting u(String string, String string2, double d, double d2, double d3, final double d4) {
        return new NumberSetting(string, string2, d, d2, d3, d4){

            @Override
            public String getValueAsString() {
                return String.format(Locale.ROOT, d4 >= 1.0 ? "%.0f" : (d4 >= 0.1 ? "%.1f" : (d4 >= 0.01 ? "%.2f" : "%.3f")), this.getValue());
            }
        };
    }

    public HitFX() {
        super("HitFX", "Adds particles and rings when you hit something", Category.VISUALS, -1);
        g = this;
        for (Setting setting : new Setting[]{this.v, this.R, this.n, this.h}) {
            setting.visibleWhen(() -> (Boolean)this.x.getValue());
        }
        this.r.visibleWhen(() -> (Boolean)this.B.getValue() != false && this.O.is("Clean"));
        for (Setting setting : new Setting[]{this.A, this.H, this.M, this.t}) {
            setting.visibleWhen(() -> (Boolean)this.B.getValue() != false && !this.O.is("Bloom"));
        }
        for (Setting setting : new Setting[]{this.T, this.m, this.S, this.p, this.G, this.W, this.u}) {
            setting.visibleWhen(() -> (Boolean)this.B.getValue() != false && this.O.is("Bloom"));
        }
        this.F.visibleWhen(() -> (Boolean)this.s.getValue() == false);
        this.Q.visibleWhen(() -> (Boolean)this.s.getValue() == false && ((Boolean)this.x.getValue() != false || (Boolean)this.B.getValue() != false && !this.O.is("Bloom")));
        this.u.visibleWhen(() -> (Boolean)this.s.getValue() == false && (Boolean)this.B.getValue() != false && this.O.is("Bloom"));
        this.s.onChange(bl -> BlacklistLog.info("HitFX", "Theme colors: {}", bl));
        this.O.onChange(string -> BlacklistLog.info("HitFX", "Preset changed: {}", string));
    }

    public Setting<?> particlesSetting() {
        return this.B;
    }

    public static HitFX getInstance() {
        return g;
    }

    public Setting<?> presetSetting() {
        return this.O;
    }

    public List<Setting<?>> impactSettings() {
        return List.of(this.O, this.B, this.r, this.A, this.H, this.M, this.t, this.T, this.m, this.S);
    }

    public List<Setting<?>> ringSettings() {
        return List.of(this.x, this.v, this.R);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.s, this.F, this.Q, this.L, this.u);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.h, this.n, this.p, this.G, this.W, this.d, this.Y, this.b, this.l);
    }

    public String presetDescription() {
        return switch ((String)this.O.getValue()) {
            case "Bloom" -> "Bloom: soft glowing sprites with tumbling drift, gravity and a smooth fade. Choose a fixed color or animated rainbow.";
            case "Energy" -> "Energy: bright energy flares, drifting light and a delayed second ring.";
            case "Spark" -> "Spark: a dense spray of narrow sparks and streaks that slow and fade around the hit.";
            case "Petal" -> "Petal: a cloud of gently turning petals with light sparks and a soft glow.";
            case "BL" -> "BL: large white paper sheets with bold BL ON TOP text and a gentle falling flutter.";
            case "Heavy" -> "Heavy: chunky tumbling shards, stronger outward motion and a delayed second ring.";
            default -> "Clean: a full, balanced burst of colorful accents with light sparks. Particle Type changes its accent shape.";
        };
    }

    @Override
    public void onEnable() {
        this.f = null;
        this.o = null;
        this.w = -1;
        BlacklistLog.info("HitFX", "Impact style={}; contact-local bursts, surface/airborne rings and tumbling Heavy shards; particle counts retained", this.O.getValue());
    }

    @Override
    public void onTick() {
        if (!this.isInGame() || !this.O.is("Bloom")) {
            this.f = null;
            this.o = null;
            this.w = -1;
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        if (this.o != clientPlayerEntity || this.f != HitFX.getMc().world) {
            this.o = clientPlayerEntity;
            this.f = HitFX.getMc().world;
            this.w = -1;
        }
        if (clientPlayerEntity.hurtTime == 10 && clientPlayerEntity.age != this.w) {
            this.w = clientPlayerEntity.age;
            this.emit((LivingEntity)clientPlayerEntity);
        }
    }

    private ImpactBursts.Recipe G() {
        return new ImpactBursts.Recipe((String)this.O.getValue(), (String)this.r.getValue(), (Double)this.A.getValue(), (Double)this.H.getValue(), (Double)this.M.getValue(), ((Double)this.b.getValue()).intValue(), (Double)this.l.getValue(), this.hitColor(), this.z(), (Boolean)this.L.getValue(), (Boolean)this.B.getValue(), (Boolean)this.x.getValue(), (Double)this.v.getValue(), (Double)this.R.getValue(), (Double)this.h.getValue(), (Boolean)this.t.getValue(), (Double)this.n.getValue(), ((Double)this.T.getValue()).intValue(), (Double)this.m.getValue(), (Double)this.S.getValue(), (Double)this.p.getValue(), (Double)this.G.getValue(), (Double)this.W.getValue(), (Boolean)this.s.getValue() == false && (Boolean)this.u.getValue() != false);
    }

    public void emit(LivingEntity livingEntity) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) {
            com.blacklist.render.vamp.ExpandedVisuals.hit(livingEntity);return;
        }
        ImpactBursts impactBursts = this.U();
        if (impactBursts == null) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        Vec3d vec3d3 = clientPlayerEntity == null || clientPlayerEntity == livingEntity ? livingEntity.getBoundingBox().getCenter() : clientPlayerEntity.getEyePos();
        Vec3d vec3d4 = clientPlayerEntity == null || clientPlayerEntity == livingEntity ? new Vec3d(0.0, 0.0, 1.0) : clientPlayerEntity.getRotationVec(1.0f);
        impactBursts.emit(VisualRuntime.PARTICLES, livingEntity.getEntityPos(), livingEntity.getWidth(), livingEntity.getHeight(), livingEntity.getBoundingBox(), vec3d3, vec3d4, (vec3d, vec3d2) -> ParticleContact.trace(HitFX.getMc().world, vec3d, vec3d2), this.G());
        if (((Boolean)this.d.getValue()).booleanValue()) {
            WorldColor.screenImpact(this.hitColor());
        }
    }

    public void emitImpact(ParticleEngine particleEngine, Vec3d vec3d, double d, double d2, Vec3d vec3d2) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        ImpactBursts impactBursts = this.U();
        if (impactBursts == null) {
            return;
        }
        impactBursts.emitImpact(particleEngine, vec3d, d, d2, vec3d2, this.G());
        if (((Boolean)this.d.getValue()).booleanValue()) {
            WorldColor.screenImpact(this.hitColor());
        }
    }

    @Override
    public void onDisable() {
        this.f = null;
        this.o = null;
        this.w = -1;
        VisualRuntime.PARTICLES.clear(1);
    }

    private ImpactBursts U() {
        return K ? (N == null ? null : N.get()) : this.z;
    }

    public static void useStreamedBursts(Supplier<ImpactBursts> supplier, Supplier<ImpactBursts> supplier2) {
        if (!K) {
            throw new IllegalStateException("The streamed HitFX host requires its bootstrap marker");
        }
        N = Objects.requireNonNull(supplier);
        i = Objects.requireNonNull(supplier2);
    }
}

