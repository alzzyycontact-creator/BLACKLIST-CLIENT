/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PlayerTrails
 *  com.blacklist.loader.PlayerTrails$Options
 *  com.blacklist.render.BodyTrailEngine
 *  com.blacklist.render.BodyTrailEngine$Style
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EffectCurve$Alpha
 *  com.blacklist.render.EffectCurve$Scale
 *  com.blacklist.render.ParticleEmitter
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEmitter$Shape
 *  com.blacklist.render.ParticleEngine$Style
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.TrailEngine
 *  com.blacklist.render.TrailEngine$WidthCurve
 *  com.blacklist.render.VisualRuntime
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.PlayerTrails;
import com.blacklist.loader.features.render.w8;
import com.blacklist.render.BodyTrailEngine;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.TrailEngine;
import com.blacklist.render.VisualRuntime;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class ws
implements PlayerTrails {
    private static final int A = 3;
    private final ParticleEmitter j = new ParticleEmitter();
    private final w8 o = new w8();

    public void tick(MinecraftClient minecraftClient, PlayerTrails.Options options) {
        if (ws.s(options.style(), "Ghost Echo")) {
            this.o.y = options.interval();
            this.o.m = options.ghostLife();
            this.o.q = options.ghostCount();
            this.o.j = options.ghostOpacity();
            this.o.O = options.ghostStyle();
            this.o.H = options.ghostFade();
            this.o.k = options.bloom();
            this.o.r = options.from();
            this.o.e();
            if (options.sparks()) {
                this.w(options, minecraftClient.player, minecraftClient.player.getHeight(), 1.0);
            }
            return;
        }
        TrailEngine.WidthCurve widthCurve = ws.s(options.style(), "Comet") ? TrailEngine.WidthCurve.HEAD_HEAVY : (ws.s(options.style(), "Stardust") ? TrailEngine.WidthCurve.TAPER_TAIL : TrailEngine.WidthCurve.valueOf((String)options.taper()));
        BodyTrailEngine bodyTrailEngine = VisualRuntime.BODY_TRAILS;
        bodyTrailEngine.style = ws.D(options);
        bodyTrailEngine.alphaCurve = EffectCurve.Alpha.valueOf((String)options.alpha());
        bodyTrailEngine.widthCurve = widthCurve;
        bodyTrailEngine.width = options.width();
        bodyTrailEngine.lifetime = options.life();
        bodyTrailEngine.glow = options.bloom();
        bodyTrailEngine.smoothing = options.smooth();
        bodyTrailEngine.from = options.from();
        bodyTrailEngine.to = options.to();
        TrailEngine trailEngine = VisualRuntime.TRAILS;
        trailEngine.alphaCurve = bodyTrailEngine.alphaCurve;
        trailEngine.core = !ws.s(options.style(), "Ribbon");
        trailEngine.widthCurve = widthCurve;
        trailEngine.blend = ws.s(options.style(), "Ribbon") ? ParticleEmitter.Blend.ALPHA : ParticleEmitter.Blend.ADDITIVE;
        trailEngine.width = options.width();
        trailEngine.lifetime = options.life();
        trailEngine.glow = options.bloom();
        trailEngine.smoothing = options.smooth();
        trailEngine.from = options.from();
        trailEngine.to = options.to();
        if (options.player()) {
            this.k(options, minecraftClient.player, 1.0);
        }
        int n2 = 0;
        int n3 = 0;
        for (Entity entity : minecraftClient.world.getEntities()) {
            if (entity == minecraftClient.player || entity.squaredDistanceTo(minecraftClient.player) > 2304.0) continue;
            if (options.entities() && entity instanceof LivingEntity && n2 < 15) {
                this.k(options, entity, 0.35);
                ++n2;
                continue;
            }
            if (!options.projectiles() || !(entity instanceof ProjectileEntity)) continue;
            trailEngine.sample(entity.getId(), entity.getEntityPos().add(0.0, 0.15, 0.0));
            if (++n3 < 31) continue;
            break;
        }
    }

    private static boolean s(String string, String string2) {
        return string.equalsIgnoreCase(string2);
    }

    private static BodyTrailEngine.Style D(PlayerTrails.Options options) {
        return switch (options.style()) {
            case "Glow" -> BodyTrailEngine.Style.AURA;
            case "Comet" -> BodyTrailEngine.Style.COMET;
            case "Helix" -> BodyTrailEngine.Style.HELIX;
            case "Stardust" -> BodyTrailEngine.Style.STARDUST;
            default -> BodyTrailEngine.Style.SILK;
        };
    }

    private void k(PlayerTrails.Options options, Entity entity, double d2) {
        double d3 = options.fullBody() ? (double)entity.getHeight() : 0.3;
        VisualRuntime.BODY_TRAILS.sample(entity.getId(), entity.getEntityPos(), d3, (double)entity.getWidth());
        if (options.sparks()) {
            this.w(options, entity, d3, d2);
        }
    }

    private void w(PlayerTrails.Options options, Entity entity, double d2, double d3) {
        Vec3d vec3d;
        Vec3d vec3d2 = entity.getEntityPos();
        double d4 = vec3d2.distanceTo(vec3d = new Vec3d(entity.lastX, entity.lastY, entity.lastZ));
        if (d4 > 4.0) {
            vec3d = vec3d2;
            d4 = 0.0;
        }
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        double d5 = switch (options.style()) {
            case "Glow" -> 8.0;
            case "Comet" -> 9.0;
            case "Helix" -> 6.0;
            case "Stardust" -> 12.0;
            default -> 4.0;
        };
        double d6 = ws.s(options.style(), "Stardust") ? 0.12 : 0.0;
        double d7 = (d5 * d4 + d6) * options.density() * d3;
        int n2 = (int)d7 + (threadLocalRandom.nextDouble() < d7 - (double)((int)d7) ? 1 : 0);
        if (n2 == 0) {
            return;
        }
        ParticleEmitter particleEmitter = this.j;
        ws.e(options, particleEmitter, d2);
        particleEmitter.width = particleEmitter.depth = (double)entity.getWidth() * 1.15;
        double d8 = ws.s(options.style(), "Comet") ? 7.0 : (ws.s(options.style(), "Stardust") ? 1.2 : 3.0);
        particleEmitter.biasX = (vec3d.x - vec3d2.x) * d8;
        particleEmitter.biasZ = (vec3d.z - vec3d2.z) * d8;
        double d9 = ws.s(options.style(), "Comet") ? 0.55 : 0.5;
        for (int i2 = 0; i2 < Math.min(n2, 24); ++i2) {
            particleEmitter.sprite = ws.y(options, threadLocalRandom.nextDouble());
            Vec3d vec3d3 = vec3d.lerp(vec3d2, threadLocalRandom.nextDouble()).add(0.0, d2 * d9, 0.0);
            VisualRuntime.PARTICLES.emit(vec3d3, particleEmitter);
        }
    }

    private static void e(PlayerTrails.Options options, ParticleEmitter particleEmitter, double d2) {
        int n2 = options.from();
        int n3 = options.to();
        particleEmitter.owner = 3;
        particleEmitter.count = 1;
        particleEmitter.shape = ParticleEmitter.Shape.CYLINDER;
        particleEmitter.height = d2;
        particleEmitter.blend = ParticleEmitter.Blend.ADDITIVE;
        particleEmitter.bloom = options.bloom();
        particleEmitter.maximum = (int)Math.round(140.0 + 260.0 * options.density());
        particleEmitter.from = ColorUtil.fade((int)n2, (double)0.9);
        particleEmitter.to = ColorUtil.fade((int)n3, (double)0.25);
        particleEmitter.orbit = 0.0;
        particleEmitter.spread = 1.0;
        particleEmitter.biasY = 0.0;
        particleEmitter.drift = 0.0;
        particleEmitter.rotation = 3.0;
        switch (options.style()) {
            case "Glow": {
                particleEmitter.minSize = 0.025;
                particleEmitter.maxSize = 0.06;
                particleEmitter.minLife = 0.45;
                particleEmitter.maxLife = 0.95;
                particleEmitter.speed = 0.18;
                particleEmitter.upward = 0.45;
                particleEmitter.gravity = -0.35;
                particleEmitter.drag = 1.6;
                particleEmitter.turbulence = 0.4;
                particleEmitter.alpha = EffectCurve.Alpha.FADE_IN_OUT;
                particleEmitter.scale = EffectCurve.Scale.SHRINK;
                break;
            }
            case "Comet": {
                particleEmitter.height = d2 * 0.5;
                particleEmitter.minSize = 0.018;
                particleEmitter.maxSize = 0.038;
                particleEmitter.minLife = 0.25;
                particleEmitter.maxLife = 0.55;
                particleEmitter.speed = 0.9;
                particleEmitter.upward = 0.2;
                particleEmitter.gravity = 0.7;
                particleEmitter.drag = 1.8;
                particleEmitter.turbulence = 0.1;
                particleEmitter.alpha = EffectCurve.Alpha.QUICK_FADE;
                particleEmitter.scale = EffectCurve.Scale.SHRINK;
                particleEmitter.to = ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)0.6), (double)0.3);
                break;
            }
            case "Helix": {
                particleEmitter.minSize = 0.02;
                particleEmitter.maxSize = 0.045;
                particleEmitter.minLife = 0.5;
                particleEmitter.maxLife = 0.9;
                particleEmitter.speed = 0.45;
                particleEmitter.upward = 0.05;
                particleEmitter.gravity = -0.05;
                particleEmitter.drag = 1.4;
                particleEmitter.turbulence = 0.15;
                particleEmitter.orbit = 3.2;
                particleEmitter.spread = 1.2;
                particleEmitter.alpha = EffectCurve.Alpha.FADE_IN_OUT;
                particleEmitter.scale = EffectCurve.Scale.POP;
                break;
            }
            case "Stardust": {
                particleEmitter.minSize = 0.016;
                particleEmitter.maxSize = 0.05;
                particleEmitter.minLife = 0.8;
                particleEmitter.maxLife = 1.7;
                particleEmitter.speed = 0.06;
                particleEmitter.upward = 0.02;
                particleEmitter.gravity = -0.03;
                particleEmitter.drag = 2.5;
                particleEmitter.turbulence = 0.15;
                particleEmitter.rotation = 1.2;
                particleEmitter.alpha = EffectCurve.Alpha.HOLD_FADE;
                particleEmitter.scale = EffectCurve.Scale.PULSE;
                particleEmitter.from = ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)-1, (double)0.35), (double)0.95);
                particleEmitter.to = ColorUtil.fade((int)n3, (double)0.35);
                break;
            }
            default: {
                particleEmitter.minSize = 0.02;
                particleEmitter.maxSize = 0.045;
                particleEmitter.minLife = 0.55;
                particleEmitter.maxLife = 1.0;
                particleEmitter.speed = 0.06;
                particleEmitter.upward = 0.08;
                particleEmitter.gravity = -0.04;
                particleEmitter.drag = 2.0;
                particleEmitter.turbulence = 0.25;
                particleEmitter.alpha = EffectCurve.Alpha.FADE_IN_OUT;
                particleEmitter.scale = EffectCurve.Scale.SHRINK;
            }
        }
    }

    private static ParticleEngine.Style y(PlayerTrails.Options options, double d2) {
        return switch (options.style()) {
            case "Glow" -> {
                if (d2 < 0.72) {
                    yield ParticleEngine.Style.Glow;
                }
                yield ParticleEngine.Style.Spark;
            }
            case "Comet" -> {
                if (d2 < 0.6) {
                    yield ParticleEngine.Style.Streak;
                }
                if (d2 < 0.85) {
                    yield ParticleEngine.Style.Spark;
                }
                yield ParticleEngine.Style.Star;
            }
            case "Helix" -> {
                if (d2 < 0.5) {
                    yield ParticleEngine.Style.Diamond;
                }
                yield ParticleEngine.Style.Glow;
            }
            case "Stardust" -> {
                if (d2 < 0.5) {
                    yield ParticleEngine.Style.Star;
                }
                if (d2 < 0.75) {
                    yield ParticleEngine.Style.Diamond;
                }
                yield ParticleEngine.Style.Glow;
            }
            case "Ghost Echo" -> {
                if (d2 < 0.6) {
                    yield ParticleEngine.Style.Diamond;
                }
                yield ParticleEngine.Style.Glow;
            }
            default -> d2 < 0.7 ? ParticleEngine.Style.Circle : ParticleEngine.Style.Glow;
        };
    }

    public void prepareGhosts(Vec3d vec3d) {
        this.o.V(vec3d);
    }

    public void tickGhosts() {
        this.o.tick();
    }

    public boolean ghostsGlowing() {
        return this.o.y();
    }

    public void renderGhosts(MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        this.o.render(matrixStack, renderBatch, bl);
    }

    public void clearGhosts() {
        this.o.clear();
    }

    public void close() {
        VisualRuntime.PARTICLES.clear(3);
        VisualRuntime.TRAILS.clear();
        VisualRuntime.BODY_TRAILS.clear();
        this.o.clear();
    }
}

