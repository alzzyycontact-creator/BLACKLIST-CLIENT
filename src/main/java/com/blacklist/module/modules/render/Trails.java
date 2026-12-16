/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.PlayerTrailFactory
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.PlayerTrails;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;

public final class Trails
extends Module {
    private static final boolean R = Trails.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<PlayerTrails> Q;
    private static Supplier<PlayerTrails> W;
    private static Trails H;
    private static final int O = 3;
    private final ModeSetting o = this.addSetting(new ModeSetting("Style", "Movement effect", "Ribbon", "Ribbon", "Glow", "Comet", "Ghost Echo", "Helix", "Stardust"));
    private final ModeSetting S = this.addSetting(new ModeSetting("Alpha Curve", "Trail lifetime fade", "LINEAR", "LINEAR", "SMOOTH", "FADE_IN_OUT", "HOLD_FADE", "QUICK_FADE"));
    private final ModeSetting C = this.addSetting(new ModeSetting("Width Curve", "Strand taper", "TAPER_TAIL", "CONSTANT", "TAPER_TAIL", "TAPER_BOTH", "HEAD_HEAVY"));
    private final NumberSetting A = this.addSetting(new NumberSetting("Snapshot Interval", "Seconds between frozen poses", 1.2, 0.1, 4.0, 0.1));
    private final NumberSetting P = this.addSetting(new NumberSetting("Ghost Lifetime", "Seconds until fully faded", 2.4, 0.3, 8.0, 0.1));
    private final NumberSetting d = this.addSetting(new NumberSetting("Maximum Ghosts", "Hard snapshot limit", 6.0, 1.0, 12.0, 1.0));
    private final NumberSetting K = this.addSetting(new NumberSetting("Ghost Opacity", "Starting opacity", 0.45, 0.05, 0.9, 0.05));
    private final ModeSetting b = this.addSetting(new ModeSetting("Ghost Style", "Snapshot material", "Original", "Original", "Theme Tint", "Custom Tint", "Hologram", "Silhouette"));
    private final ModeSetting j = this.addSetting(new ModeSetting("Ghost Fade", "Lifetime opacity", "Smooth", "Smooth", "Linear"));
    private final BooleanSetting h = this.addSetting(new BooleanSetting("Player", "Trail behind yourself", true));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Entities", "Nearby living entities", false));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Projectiles", "Arrows and projectiles", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Full Body", "Span the whole body instead of a low band at the feet", true));
    private final NumberSetting f = this.addSetting(new NumberSetting("Width", "Strand thickness", 0.12, 0.02, 0.6, 0.01));
    private final NumberSetting F = this.addSetting(new NumberSetting("Lifetime", "Seconds", 1.2, 0.2, 5.0, 0.1));
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Bloom", "Submit glow mask", true));
    private final BooleanSetting c = this.addSetting(new BooleanSetting("Smoothing", "Smooth trail curves", true));
    private final ColorSetting p = this.addSetting(new ColorSetting("Color", "Head color", Theme.accent));
    private final ColorSetting x = this.addSetting(new ColorSetting("Gradient", "Tail color", Theme.secondary));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Trail Particles", "Style particles shed from the whole body while moving", true));
    private final NumberSetting N = this.addSetting(new NumberSetting("Particle Density", "Particles per block travelled", 1.0, 0.25, 3.0, 0.05));
    private final PlayerTrails U = R ? null : new com.blacklist.loader.features.render.ws();

    public Trails() {
        super("Player Trail", "Leaves a fading trail and copies of your player behind you", Category.VISUALS, -1);
        H = this;
        for (Setting setting : new Setting[]{this.A, this.P, this.d, this.K, this.b, this.j}) {
            setting.visibleWhen(() -> this.o.is("Ghost Echo"));
        }
        for (Setting setting : new Setting[]{this.S, this.h, this.s, this.l, this.M, this.f, this.F, this.c, this.x}) {
            setting.visibleWhen(() -> !this.o.is("Ghost Echo"));
        }
        this.N.visibleWhen(this.G::getValue);
        this.p.visibleWhen(() -> !this.o.is("Ghost Echo") || this.b.is("Custom Tint") || this.b.is("Hologram") || this.b.is("Silhouette"));
        this.C.visibleWhen(() -> !this.o.is("Ghost Echo") && !this.o.is("Comet") && !this.o.is("Stardust"));
        this.o.onChange(string -> {
            VisualRuntime.PARTICLES.clear(3);
            VisualRuntime.TRAILS.clear();
            VisualRuntime.BODY_TRAILS.clear();
            this.Y();
            BlacklistLog.info("Trails", "Style changed: {}", string);
        });
    }

    public static Trails getInstance() {
        return H;
    }

    public List<Setting<?>> styleSettings() {
        return List.of(this.o, this.h, this.s, this.l, this.M, this.b);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.f, this.p, this.x, this.u, this.K);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.F, this.S, this.C, this.c, this.G, this.N, this.A, this.P, this.j);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.d);
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Trails", "Style: {}; full body: {}; particles: {} at density {}", this.o.getValue(), this.M.getValue(), this.G.getValue(), this.N.getValue());
        BlacklistLog.info("GhostEcho", "Snapshot interval: {}s; lifetime: {}s; limit: {}", this.A.getValue(), this.P.getValue(), this.d.getValue());
    }

    @Override
    public void onTick() {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isInGame()) {
            return;
        }
        PlayerTrails playerTrails = this.C();
        if (playerTrails != null) {
            playerTrails.tick(mc, this.X());
        }
    }

    private PlayerTrails.Options X() {
        return new PlayerTrails.Options((String)this.o.getValue(), (String)this.S.getValue(), (String)this.C.getValue(), (Double)this.A.getValue(), (Double)this.P.getValue(), ((Double)this.d.getValue()).intValue(), (Double)this.K.getValue(), (String)this.b.getValue(), (String)this.j.getValue(), (Boolean)this.h.getValue(), (Boolean)this.s.getValue(), (Boolean)this.l.getValue(), (Boolean)this.M.getValue(), (Double)this.f.getValue(), (Double)this.F.getValue(), (Boolean)this.u.getValue(), (Boolean)this.c.getValue(), (Integer)this.p.getValue(), (Integer)this.x.getValue(), (Boolean)this.G.getValue(), (Double)this.N.getValue());
    }

    @Override
    public void onDisable() {
        VisualRuntime.PARTICLES.clear(3);
        VisualRuntime.TRAILS.clear();
        VisualRuntime.BODY_TRAILS.clear();
        this.Y();
    }

    private void Y() {
        PlayerTrails playerTrails = this.x();
        if (playerTrails != null) {
            playerTrails.clearGhosts();
        }
    }

    public static void prepareGhosts(Vec3d vec3d) {
        PlayerTrails playerTrails = Trails.I();
        if (playerTrails != null) {
            playerTrails.prepareGhosts(vec3d);
        }
    }

    public static void tickGhosts() {
        PlayerTrails playerTrails = Trails.I();
        if (playerTrails != null) {
            playerTrails.tickGhosts();
        }
    }

    public static boolean ghostsGlowing() {
        PlayerTrails playerTrails = Trails.I();
        return playerTrails != null && playerTrails.ghostsGlowing();
    }

    public static void renderGhosts(MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(getInstance())) return;
        PlayerTrails playerTrails = Trails.I();
        if (playerTrails != null) {
            playerTrails.renderGhosts(matrixStack, renderBatch, bl);
        }
    }

    public static void clearGhosts() {
        PlayerTrails playerTrails = Trails.I();
        if (playerTrails != null) {
            playerTrails.clearGhosts();
        }
    }

    private static PlayerTrails I() {
        Trails trails = H;
        return trails == null ? null : trails.x();
    }

    private PlayerTrails C() {
        return R ? (Q == null ? null : Q.get()) : this.U;
    }

    private PlayerTrails x() {
        return R ? (W == null ? null : W.get()) : this.U;
    }

    public static void useStreamedTrails(Supplier<PlayerTrails> supplier, Supplier<PlayerTrails> supplier2) {
        if (!R) {
            throw new IllegalStateException("The streamed Player Trail host requires its bootstrap marker");
        }
        Q = Objects.requireNonNull(supplier);
        W = Objects.requireNonNull(supplier2);
    }
}

