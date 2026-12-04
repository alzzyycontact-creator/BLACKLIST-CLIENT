/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.Frustum
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.TrailEngine;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Frustum;

public final class AmbientParticleField {
    private final ParticleEngine a = new ParticleEngine();
    private final TrailEngine v = new TrailEngine();
    private final Random O = new Random();
    private final Vec3d[] k = new Vec3d[32];
    private final Vec3d[] t = new Vec3d[32];
    private final Vec3d[] X = new Vec3d[32];
    private final Vec3d[] f = new Vec3d[32];
    private final double[] P = new double[32];
    private final double[] H = new double[32];
    private final double[] o = new double[32];
    private final int[] U = new int[32];
    private final PreparedHead[] V = new PreparedHead[32];
    private int e;
    private boolean l;
    private final ParticleEmitter K = new ParticleEmitter();
    private Vec3d i;
    private Options M;
    private double E;
    private int s;

    public AmbientParticleField() {
        this.a.maximum = 1536;
        this.v.core = true;
        this.K.maximum = 1536;
        this.K.owner = 4;
        this.K.upward = 0.0;
        this.K.drag = 0.0;
        this.K.gravity = 0.0;
        this.K.alpha = EffectCurve.Alpha.FADE_IN_OUT;
        this.K.scale = EffectCurve.Scale.PULSE;
    }

    public void clear() {
        this.a.clear();
        this.v.clear();
        Arrays.fill(this.k, null);
        Arrays.fill(this.t, null);
        Arrays.fill(this.X, null);
        Arrays.fill(this.f, null);
        Arrays.fill(this.P, 0.0);
        Arrays.fill(this.H, 0.0);
        Arrays.fill(this.o, 0.0);
        Arrays.fill(this.U, 0);
        Arrays.fill(this.V, null);
        this.e = 0;
        this.l = false;
        this.E = 0.0;
        this.s = 0;
        this.i = null;
        this.M = null;
    }

    private Vec3d a(Vec3d vec3d, Options options) {
        return AmbientParticleField.worldPoint(vec3d, options.radius, options.height, this.O);
    }

    public static Vec3d worldPoint(Vec3d vec3d, double d, double d2, Random random) {
        double d3 = random.nextDouble() * Math.PI * 2.0;
        double d4 = Math.sqrt(0.04 + random.nextDouble() * 0.96) * d;
        return vec3d.add(Math.cos(d3) * d4, (random.nextDouble() - 0.5) * d2, Math.sin(d3) * d4);
    }

    public void tick(Vec3d vec3d, Options options) {
        int n;
        if (this.i != null && (vec3d.squaredDistanceTo(this.i) > 4096.0 || this.M.sparkles != options.sparkles || this.M.comets != options.comets || this.M.radius != options.radius || this.M.height != options.height || this.M.cometCount != options.cometCount || this.M.maximum != options.maximum || this.M.verticalTravel != options.verticalTravel || this.M.sidewaysTravel != options.sidewaysTravel || this.M.motionPeriod != options.motionPeriod)) {
            this.clear();
        }
        boolean bl = this.i == null;
        this.i = vec3d;
        this.M = options;
        ++this.s;
        int n2 = options.comets ? Math.clamp((long)options.cometCount, 0, this.k.length) : 0;
        this.a.maximum = Math.clamp((long)options.maximum, 128, 2048) - n2;
        this.a.tick(options.speed);
        this.v.tick();
        this.K.from = ColorUtil.alpha(options.color, options.opacity);
        this.K.to = ColorUtil.alpha(options.tailColor, options.opacity * 0.35);
        this.K.bloom = options.bloom;
        this.K.distance = options.radius * 2.0 + options.height + 8.0;
        if (options.sparkles) {
            n = this.a.maximum - n2 * 3;
            this.K.maximum = 2048;
            this.E += options.rate * 0.05;
            int n3 = (int)this.E + (bl ? (int)Math.min((double)n, options.rate * options.lifetime * 0.825) : 0);
            this.E -= (double)((int)this.E);
            this.K.minLife = options.lifetime * 0.65;
            this.K.maxLife = options.lifetime;
            this.K.minSize = options.size * 0.6;
            this.K.maxSize = options.size;
            this.K.alpha = EffectCurve.Alpha.FADE_IN_OUT;
            this.K.scale = EffectCurve.Scale.PULSE;
            this.K.turbulence = 0.0;
            this.K.speed = 0.0;
            this.K.verticalAmplitude = options.verticalTravel * 0.5;
            this.K.sidewaysAmplitude = options.sidewaysTravel * 0.5;
            this.K.motionPeriod = options.motionPeriod;
            this.K.count = 1;
            int n4 = Math.max(0, n - this.a.count());
            for (int i = 0; i < Math.min(n4, n3); ++i) {
                this.K.sprite = (this.s + i) % 3 == 0 ? ParticleEngine.Style.Star : ParticleEngine.Style.Glow;
                this.a.emit(this.a(vec3d, options), this.K);
            }
        }
        for (n = 0; n < this.k.length; ++n) {
            if (n >= n2) {
                this.f[n] = null;
                this.X[n] = null;
                this.k[n] = null;
                this.v.clear(n);
                continue;
            }
            if (this.k[n] == null || Math.hypot(this.X[n].x - vec3d.x, this.X[n].z - vec3d.z) > options.radius * 1.4 || Math.abs(this.X[n].y - vec3d.y) > options.height * 0.7 || this.P[n] > 12.0) {
                this.v.clear(n);
                this.X[n] = this.a(vec3d, options);
                double d = this.O.nextDouble() * Math.PI * 2.0;
                this.t[n] = new Vec3d(Math.cos(d), (this.O.nextDouble() - 0.5) * 0.4, Math.sin(d));
                this.P[n] = 0.0;
                this.U[n] = 0;
                this.f[n] = null;
                this.H[n] = this.O.nextDouble() * Math.PI * 2.0;
            } else {
                this.f[n] = this.k[n];
            }
            int n5 = n;
            this.U[n5] = this.U[n5] + 1;
            if (options.speed > 0.0) {
                int n6 = n;
                this.P[n6] = this.P[n6] + 0.05;
            }
            int n7 = n;
            this.H[n7] = this.H[n7] + 0.05 * options.speed * Math.PI * 2.0 / options.motionPeriod;
            this.X[n] = this.X[n].add(this.t[n].multiply(options.speed * 0.01));
            double d = this.H[n];
            this.k[n] = this.X[n].add(Math.sin(d * 0.83) * options.sidewaysTravel * 0.5, Math.sin(d) * options.verticalTravel * 0.5, Math.cos(d * 0.67) * options.sidewaysTravel * 0.5);
            double d2 = this.o[n] = AmbientParticleField.W((double)this.U[n] * 0.05, this.P[n], this.X[n], vec3d, options);
            TrailEngine.Profile profile = new TrailEngine.Profile(options.trailLength, options.trailWidth, ColorUtil.alpha(options.color, options.opacity * d2), ColorUtil.alpha(options.tailColor, options.opacity * 0.3 * d2), options.bloom, true, ParticleEmitter.Blend.ADDITIVE, TrailEngine.WidthCurve.HEAD_HEAVY, EffectCurve.Alpha.LINEAR);
            this.v.sample(n, this.k[n], profile);
            this.K.sprite = ParticleEngine.Style.Glow;
            this.K.maximum = 2048;
            this.K.count = 1;
            this.K.maxLife = 0.15;
            this.K.minLife = 0.15;
            this.K.minSize = this.K.maxSize = options.size * 1.6;
            this.K.alpha = EffectCurve.Alpha.LINEAR;
            this.K.scale = EffectCurve.Scale.SHRINK;
            this.K.from = ColorUtil.alpha(options.color, options.opacity * d2);
            this.K.to = ColorUtil.alpha(options.tailColor, options.opacity * 0.35 * d2);
            this.K.turbulence = 0.0;
            this.K.speed = 0.0;
            this.K.sidewaysAmplitude = 0.0;
            this.K.verticalAmplitude = 0.0;
            this.a.emit(this.k[n], this.K);
        }
    }

    public void prepare(Vec3d vec3d, float f, Frustum frustum) {
        this.a.prepare(vec3d, f, frustum);
        this.v.prepare(vec3d, f);
        this.e = 0;
        this.l = false;
        if (this.M == null) {
            return;
        }
        double d = this.M.radius * 2.0 + this.M.height + 8.0;
        for (int i = 0; i < this.k.length; ++i) {
            Vec3d vec3d2;
            if (this.k[i] == null) continue;
            Vec3d vec3d3 = vec3d2 = this.f[i] == null ? this.k[i] : this.f[i].lerp(this.k[i], (double)f);
            if (vec3d2.squaredDistanceTo(vec3d) > d * d) continue;
            double d2 = this.M.size * 0.65;
            if (frustum != null && !frustum.isVisible(new Box(vec3d2.x - d2, vec3d2.y - d2, vec3d2.z - d2, vec3d2.x + d2, vec3d2.y + d2, vec3d2.z + d2))) continue;
            int n = ColorUtil.alpha(this.M.color, this.M.opacity * this.o[i]);
            if ((n = ColorUtil.mix(n, n & 0xFF000000 | 0xFFFFFF, 0.7)) >>> 24 == 0) continue;
            this.V[this.e++] = new PreparedHead(vec3d2, d2, n);
        }
        this.l = this.e > 0 && this.M.bloom;
    }

    public boolean glowing() {
        return this.a.preparedGlowing() || this.v.preparedGlowing() || this.l;
    }

    public boolean soft() {
        return this.a.preparedSoft();
    }

    public int particleCount() {
        return this.a.count() + this.cometCount();
    }

    public int cometCount() {
        int n = 0;
        for (Vec3d vec3d : this.k) {
            if (vec3d == null) continue;
            ++n;
        }
        return n;
    }

    public int trailPoints() {
        return this.v.pointCount();
    }

    public Vec3d cometPosition(int n) {
        return this.k[n];
    }

    public Vec3d preparedCometPosition(int n) {
        return this.V[n].position;
    }

    public int preparedCometCount() {
        return this.e;
    }

    public double cometOpacity(int n) {
        return this.o[n];
    }

    public void render(Render3D render3D, Vec3d vec3d, float f, boolean bl) {
        this.a.render(render3D, vec3d, f, bl);
        this.v.render(render3D, f, bl);
        if (bl && !this.l) {
            return;
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (int i = 0; i < this.e; ++i) {
            PreparedHead preparedHead = this.V[i];
            render3D.particle(preparedHead.position.x, preparedHead.position.y, preparedHead.position.z, preparedHead.size, 0.0, preparedHead.color, ParticleEngine.Style.Circle, 0.0, 0.0, 0.0);
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
    }

    private static double W(double d, double d2, Vec3d vec3d, Vec3d vec3d2, Options options) {
        double d3 = Math.hypot(vec3d.x - vec3d2.x, vec3d.z - vec3d2.z);
        double d4 = Math.abs(vec3d.y - vec3d2.y);
        return EffectCurve.smooth(d / 0.15) * EffectCurve.smooth((12.0 - d2) / 0.35) * EffectCurve.smooth((options.radius * 1.4 - d3) / (options.radius * 0.15)) * EffectCurve.smooth((options.height * 0.7 - d4) / (options.height * 0.1));
    }

    private record PreparedHead(Vec3d position, double size, int color) {
    }

    public record Options(boolean sparkles, boolean comets, double radius, double height, double rate, double lifetime, double speed, double size, int cometCount, double trailLength, double trailWidth, int color, int tailColor, double opacity, boolean bloom, double verticalTravel, double sidewaysTravel, double motionPeriod, int maximum) {
    }
}

