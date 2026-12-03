/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.Frustum
 */
package com.blacklist.render.effect.celestial;

import com.blacklist.render.AmbientParticleField;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Frustum;

public final class CelestialField {
    public static final int MAX_TRAJECTORIES = 256;
    public static final int MAX_METEORS = 32;
    public static final int HISTORY = 12;
    public static final int MAX_SPRITES = 1024;
    public static final int QUERIES_PER_TICK = 4;
    private static final double t = 0.05;
    private final Random L;
    private final ParticleEngine H = new ParticleEngine();
    private final ParticleEmitter K = new ParticleEmitter();
    private final Flight[] z = new Flight[256];
    private final Prepared[] Y = new Prepared[256];
    private int j;
    private int s;
    private int G;
    private int o;
    private int B;
    private int I;
    private int X;
    private boolean b;
    private double i;
    private double Q;
    private double g;
    private Vec3d p;
    private Vec3d P = Vec3d.ZERO;
    private Options f;
    private boolean M;
    private float y;

    public CelestialField() {
        this(new Random());
    }

    public CelestialField(Random random) {
        this.L = random;
        this.H.maximum = 1024;
        this.K.maximum = 2048;
        this.K.owner = 7;
        for (int i = 0; i < this.z.length; ++i) {
            this.z[i] = new Flight();
            this.Y[i] = new Prepared();
        }
    }

    public void clear() {
        for (Flight object : this.z) {
            Arrays.fill(object.history, null);
            object.velocity = null;
            object.previous = null;
            object.position = null;
            object.hit = null;
        }
        for (Prepared prepared : this.Y) {
            Arrays.fill(prepared.path, null);
            prepared.points = 0;
        }
        this.H.clear();
        this.I = 0;
        this.B = 0;
        this.o = 0;
        this.G = 0;
        this.s = 0;
        this.j = 0;
        this.g = 0.0;
        this.Q = 0.0;
        this.i = 0.0;
        this.p = null;
        this.f = null;
        this.b = false;
        this.M = false;
        this.X = 0;
    }

    public void tick(Vec3d vec3d, Options options, boolean bl, ParticleContact.Trace trace) {
        this.tick(vec3d, options, bl, trace, null);
    }

    public void tick(Vec3d vec3d, Options options, boolean bl, ParticleContact.Trace trace, Ground ground) {
        Flight flight;
        int n;
        if (this.f != null && (this.f.style != options.style || this.p.squaredDistanceTo(vec3d) > 4096.0)) {
            this.clear();
        }
        if (this.f != null && (this.f.speed != options.speed || this.f.impacts != options.impacts)) {
            for (n = 0; n < this.j; ++n) {
                this.z[n].hit = null;
                this.z[n].scannedUntil = 0.0;
            }
        }
        this.p = vec3d;
        this.f = options;
        this.X = 0;
        this.o = 0;
        this.g = this.Q;
        this.Q += Math.clamp((double)(bl ? 1 : 0) - this.Q, -0.075, 0.075);
        this.H.tick(options.speed);
        if (options.impacts && trace != null && options.speed > 0.0) {
            n = 0;
            while (n++ < this.j && this.o < 4 && this.j > 0) {
                if (this.G >= this.j) {
                    this.G = 0;
                }
                flight = this.z[this.G++];
                if (!flight.near || flight.hit != null || flight.scannedUntil > flight.age + 0.15) continue;
                double d = flight.velocity.length() * options.speed;
                double d2 = Math.min(flight.life, flight.age + 7.5 / Math.max(0.01, d));
                Vec3d vec3d2 = flight.position;
                Vec3d vec3d3 = flight.position.add(flight.velocity.multiply((d2 - flight.age) * options.speed));
                ++this.o;
                flight.hit = trace.trace(vec3d2, vec3d3);
                flight.scannedUntil = d2;
                if (flight.hit == null) continue;
                flight.hitAge = flight.age + vec3d2.distanceTo(flight.hit.point()) / d;
            }
        }
        n = 0;
        while (n < this.j) {
            flight = this.z[n];
            flight.previous = flight.position;
            flight.age += 0.05;
            flight.position = flight.position.add(flight.velocity.multiply(0.05 * options.speed));
            if (flight.hit != null && flight.age >= flight.hitAge) {
                this.z(flight.hit, flight.width);
                this.A(n);
                continue;
            }
            if (options.style == Style.METEOR_SHOWER && !flight.split && flight.age >= flight.life * 0.62) {
                flight.split = true;
                if (flight.tone > 0.65) {
                    this.j(flight);
                    flight.life = Math.min(flight.life, flight.age + 0.28);
                }
            }
            if (flight.age >= flight.life || flight.position.squaredDistanceTo(this.p) > Math.pow(options.distance * 1.3, 2.0)) {
                this.A(n);
                continue;
            }
            if (options.style == Style.METEOR_SHOWER) {
                System.arraycopy(flight.history, 0, flight.history, 1, 11);
                flight.history[0] = flight.previous;
                flight.historyCount = Math.min(12, flight.historyCount + 1);
            }
            ++n;
        }
        n = options.style == Style.METEOR_SHOWER ? Math.min(32, Math.max(1, options.maximum * 32 / 256)) : Math.min(options.maximum, 256);
        double d = options.density;
        double d3 = d * (switch (options.style.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> 2.5;
            case 1 -> 42.0;
            case 3 -> 48.0;
            case 2 -> 62.0;
        });
        this.i = Math.min(8.0, this.i + d3 * 0.05 * this.Q);
        int n2 = (int)this.i;
        this.i -= (double)n2;
        int n3 = Math.min(928, Math.max(32, options.maximum * 3));
        if (options.style == Style.STARDUST) {
            for (int i = 0; i < n2 && this.H.count() < n3; ++i) {
                this.V();
            }
        } else if (options.style == Style.GLOWING_SNOW) {
            if (!this.b && this.Q >= 1.0) {
                this.b = true;
                n2 += (int)Math.min((double)n3 * 0.6, d3 * 3.0);
            }
            for (int i = 0; i < n2 && this.H.count() < n3; ++i) {
                this.K(ground);
            }
        } else {
            for (int i = 0; i < n2 && this.j < n; ++i) {
                this.r();
            }
        }
        RenderProfiler.add("Celestial active flights", this.j);
        RenderProfiler.add("Celestial sprites", this.H.count());
        RenderProfiler.add("Celestial terrain queries", this.o);
        if (options.style == Style.GLOWING_SNOW) {
            RenderProfiler.add("Celestial roofed snow columns", this.X);
        }
    }

    private void A(int n) {
        Flight flight = this.z[n];
        this.z[n] = this.z[--this.j];
        this.z[this.j] = flight;
        flight.hit = null;
        Arrays.fill(flight.history, null);
        flight.historyCount = 0;
    }

    /*
     * Unable to fully structure code
     */
    private void r() {
        Flight var1_1 = this.z[this.j++];
        boolean var2_2 = this.f.style == Style.METEOR_SHOWER;
        boolean v3;
        if (this.f.impacts && this.L.nextDouble() < (var2_2 ? 0.23 : 0.16)) {
            v3 = true;
        } else {
            v3 = false;
        }
        var1_1.near = v3;
        double var3_3 = 0.65 + (this.L.nextDouble() - 0.5) * (var2_2 ? 0.17 : 0.08);
        double var5_4 = this.f.wind;
        var1_1.velocity = var2_2 ? new Vec3d(Math.cos(var3_3) * (18.0 + this.L.nextDouble() * 7.0), -8.0 - this.L.nextDouble() * 4.0, Math.sin(var3_3) * (18.0 + this.L.nextDouble() * 7.0)).add(var5_4, 0.0, var5_4 * 0.4) : new Vec3d(var5_4 * 0.75, -10.0 - this.L.nextDouble() * 5.0, var5_4 * 0.3);
        Vec3d var7_5 = this.p;
        double var8_6;
        if (var2_2) {
            var7_5 = this.p.add(-var1_1.velocity.x * 0.65, var1_1.near ? 8.0 : Math.min(32.0, this.f.radius * 0.7), -var1_1.velocity.z * 0.65);
            var8_6 = var1_1.near ? 8.0 : 18.0;
        } else {
            var7_5 = this.p.add(0.0, 9.0, 0.0);
            var8_6 = 16.0;
        }
        var1_1.position = var1_1.previous = AmbientParticleField.worldPoint(var7_5, var1_1.near ? Math.min(12.0, this.f.radius) : this.f.radius, var8_6, this.L);
        var1_1.age = 0.0;
        var1_1.life = var2_2 ? 1.6 + this.L.nextDouble() * 1.8 : 2.3 + this.L.nextDouble() * 1.3;
        var1_1.width = this.f.size * (var2_2 ? 0.055 : 0.014) * (0.65 + this.L.nextDouble() * 0.7);
        var1_1.tone = this.L.nextDouble();
        var1_1.split = false;
        var1_1.hit = null;
        var1_1.scannedUntil = 0.0;
        var1_1.hitAge = Double.POSITIVE_INFINITY;
        var1_1.historyCount = 0;
    }

    private void b() {
        this.K.count = 1;
        this.K.from = this.f.primary;
        this.K.to = ColorUtil.fade(this.f.secondary, 0.55);
        this.K.bloom = this.f.bloom;
        this.K.distance = this.f.distance;
        this.K.upward = 0.0;
        this.K.speed = 0.0;
        this.K.biasZ = 0.0;
        this.K.biasY = 0.0;
        this.K.biasX = 0.0;
        this.K.rotation = 0.0;
        this.K.orbit = 0.0;
        this.K.turbulence = 0.0;
        this.K.drag = 0.0;
        this.K.gravity = 0.0;
        this.K.sidewaysAmplitude = 0.0;
        this.K.verticalAmplitude = 0.0;
        this.K.alpha = EffectCurve.Alpha.FADE_IN_OUT;
        this.K.scale = EffectCurve.Scale.PULSE;
        this.K.sprite = ParticleEngine.Style.Glow;
    }

    private void V() {
        this.b();
        this.K.sprite = this.L.nextDouble() < 0.2 ? ParticleEngine.Style.Star : ParticleEngine.Style.Glow;
        this.K.minLife = 3.0;
        this.K.maxLife = 6.0;
        this.K.minSize = this.f.size * 0.022;
        this.K.maxSize = this.f.size * 0.07;
        this.K.biasX = this.f.wind * 0.12;
        this.K.biasZ = this.f.wind * 0.05;
        this.K.verticalAmplitude = 0.35 + this.L.nextDouble() * 0.5;
        this.K.sidewaysAmplitude = 0.4 + this.L.nextDouble();
        this.K.motionPeriod = 4.0 + this.L.nextDouble() * 4.0;
        this.K.from = ColorUtil.fade(ColorUtil.mix(this.f.primary, this.f.secondary, this.L.nextDouble()), 0.4 + this.L.nextDouble() * 0.5);
        boolean bl = this.L.nextDouble() < 0.22;
        this.H.emit(AmbientParticleField.worldPoint(this.p, bl ? Math.min(3.0, this.f.radius * 0.16) : this.f.radius, bl ? 4.0 : Math.min(20.0, this.f.radius), this.L), this.K);
    }

    private void K(Ground ground) {
        double d;
        double d2 = 0.0d;
        boolean bl;
        this.b();
        double d3 = this.L.nextDouble();
        boolean bl2 = d3 < 0.06;
        boolean bl3 = bl = d3 < 0.32;
        double d4 = bl2 ? Math.min(4.0, this.f.radius * 0.2) : (d2 = bl ? Math.min(9.0, this.f.radius * 0.4) : this.f.radius);
        Vec3d vec3d = AmbientParticleField.worldPoint(this.p.add(0.0, bl2 ? 1.0 : (bl ? 3.0 : 7.0), 0.0), d2, bl2 ? 4.0 : (bl ? 12.0 : 22.0), this.L);
        double d5 = 0.55 + this.L.nextDouble() * 0.55;
        double d6 = this.f.wind * 0.35;
        double d7 = this.f.wind * 0.15;
        double d8 = 6.0 + this.L.nextDouble() * 6.0;
        double d9 = d5 * this.f.speed;
        if (ground != null) {
            double d10 = ground.top((int)Math.floor(vec3d.x), (int)Math.floor(vec3d.z));
            if (Double.isFinite(d10) && vec3d.y < d10 + 0.25) {
                ++this.X;
                return;
            }
            if (d9 > 0.05) {
                double d11 = vec3d.x + d6 * this.f.speed * d8;
                double d12 = vec3d.z + d7 * this.f.speed * d8;
                double d13 = ground.top((int)Math.floor(d11), (int)Math.floor(d12));
                if (Double.isFinite(d13)) {
                    d8 = Math.min(d8, Math.max(0.4, (vec3d.y - d13) / d9));
                }
            }
        }
        this.K.minLife = this.K.maxLife = d8;
        this.K.biasX = d6;
        this.K.biasY = -d5;
        this.K.biasZ = d7;
        this.K.turbulence = 0.12;
        this.K.sidewaysAmplitude = 0.2 + this.L.nextDouble() * 0.45;
        this.K.verticalAmplitude = 0.06;
        this.K.motionPeriod = 3.0 + this.L.nextDouble() * 3.5;
        this.K.alpha = EffectCurve.Alpha.HOLD_FADE;
        boolean bl4 = !bl2 && this.L.nextDouble() < 0.12;
        this.K.sprite = bl4 ? ParticleEngine.Style.Star : ParticleEngine.Style.Glow;
        this.K.scale = bl4 ? EffectCurve.Scale.PULSE : EffectCurve.Scale.CONSTANT;
        this.K.minSize = this.K.maxSize = (d = this.f.size * (0.02 + this.L.nextDouble() * 0.032) * (bl2 ? 2.6 : (bl ? 1.2 : 1.0)));
        int n = ColorUtil.mix(this.f.primary, this.f.primary & 0xFF000000 | 0xFFFFFF, 0.35 + this.L.nextDouble() * 0.3);
        this.K.from = ColorUtil.fade(n, bl2 ? 0.28 : 0.55 + this.L.nextDouble() * 0.4);
        this.K.to = ColorUtil.fade(this.f.secondary, bl2 ? 0.12 : 0.35);
        this.H.emit(vec3d, this.K);
    }

    private void j(Flight flight) {
        this.b();
        this.K.sprite = ParticleEngine.Style.Spark;
        this.K.count = 3;
        this.K.minLife = 0.25;
        this.K.maxLife = 0.55;
        this.K.minSize = flight.width * 0.65;
        this.K.maxSize = flight.width;
        this.K.speed = 1.4;
        this.K.gravity = 2.0;
        this.K.drag = 0.4;
        this.K.biasX = flight.velocity.x * 0.65;
        this.K.biasY = flight.velocity.y * 0.65;
        this.K.biasZ = flight.velocity.z * 0.65;
        this.K.alpha = EffectCurve.Alpha.LINEAR;
        this.K.scale = EffectCurve.Scale.SHRINK;
        this.H.emit(flight.position, this.K);
        ++this.I;
    }

    private void z(ParticleContact.Hit hit, double d) {
        this.b();
        this.K.sprite = ParticleEngine.Style.Ring;
        this.K.ringNormal = hit.normal();
        this.K.maxLife = 0.42;
        this.K.minLife = 0.42;
        this.K.radius = Math.clamp(d * 7.0, 0.12, 0.45);
        this.K.thickness = 0.015;
        this.K.alpha = EffectCurve.Alpha.HOLD_FADE;
        this.K.scale = EffectCurve.Scale.CONSTANT;
        this.K.from = ColorUtil.fade(this.f.primary, 0.5);
        this.K.to = ColorUtil.fade(this.f.secondary, 0.1);
        Vec3d vec3d = hit.point().add(hit.normal().multiply(0.012));
        this.H.emit(vec3d, this.K);
        this.K.sprite = ParticleEngine.Style.Glow;
        this.K.count = 2;
        this.K.minLife = 0.18;
        this.K.maxLife = 0.32;
        this.K.minSize = 0.025;
        this.K.maxSize = 0.045;
        this.K.radius = 1.0;
        this.K.biasY = 0.2;
        this.K.speed = 0.35;
        this.K.scale = EffectCurve.Scale.SHRINK;
        this.H.emit(vec3d, this.K);
        ++this.B;
    }

    public void prepare(Vec3d vec3d, float f, Frustum frustum) {
        long l = RenderProfiler.begin();
        this.P = vec3d;
        this.y = Math.clamp(f, 0.0f, 1.0f);
        this.s = 0;
        this.M = false;
        this.H.prepare(vec3d, this.y, frustum);
        if (this.f == null) {
            return;
        }
        double d = this.g + (this.Q - this.g) * (double)this.y;
        for (int i = 0; i < this.j; ++i) {
            Flight flight = this.z[i];
            Vec3d vec3d2 = flight.previous.lerp(flight.position, (double)this.y);
            double d2 = Math.max(0.0, flight.age - 0.05 + (double)this.y * 0.05);
            double d3 = vec3d2.distanceTo(vec3d);
            double d4 = CelestialField.envelope(d2, flight.life) * EffectCurve.smooth((this.f.distance - d3) / Math.max(2.0, this.f.distance * 0.18)) * d;
            if (d4 < 0.005) continue;
            boolean bl = this.f.style == Style.METEOR_SHOWER;
            Vec3d vec3d3 = bl && flight.historyCount > 0 ? flight.history[flight.historyCount - 1] : vec3d2.subtract(flight.velocity.multiply(0.045 + flight.tone * 0.025));
            double d5 = Math.max(0.1, flight.width * 3.0);
            if (frustum != null && !frustum.isVisible(new Box(vec3d2, vec3d3).expand(d5))) continue;
            Prepared prepared = this.Y[this.s++];
            prepared.width = flight.width;
            prepared.meteor = bl;
            prepared.color = ColorUtil.fade(ColorUtil.mix(this.f.primary, this.f.primary & 0xFF000000 | 0xFFFFFF, bl ? 0.55 : 0.18), d4 * (bl ? 0.95 : 0.6));
            prepared.tail = ColorUtil.fade(this.f.secondary, d4 * (bl ? 0.6 : 0.3));
            if (prepared.color >>> 24 == 0 && prepared.tail >>> 24 == 0) {
                --this.s;
                continue;
            }
            prepared.path[0] = vec3d2;
            prepared.points = 1;
            if (bl) {
                for (int j = 0; j < flight.historyCount; ++j) {
                    prepared.path[prepared.points++] = flight.history[j];
                }
                continue;
            }
            prepared.path[prepared.points++] = vec3d3;
        }
        this.M = this.f.bloom && (this.s > 0 || this.H.preparedGlowing());
        RenderProfiler.add("Celestial prepared flights", this.s);
        RenderProfiler.add("Celestial ribbon segments", this.preparedSegments());
        RenderProfiler.add("Celestial culled flights", this.j - this.s);
        RenderProfiler.end("Celestial prepare", l);
    }

    public static double envelope(double d, double d2) {
        return EffectCurve.smooth(d / 0.22) * EffectCurve.smooth((d2 - d) / 0.45);
    }

    public boolean glowing() {
        return this.M;
    }

    public boolean soft() {
        return this.H.preparedSoft();
    }

    public void render(Render3D render3D, boolean bl) {
        if (bl && !this.M) {
            return;
        }
        this.H.render(render3D, this.P, this.y, bl);
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (int i = 0; i < this.s; ++i) {
            Prepared prepared = this.Y[i];
            for (int j = 1; j < prepared.points; ++j) {
                Vec3d vec3d = prepared.path[j - 1];
                Vec3d vec3d2 = prepared.path[j];
                double d = 1.0 - ((double)j - 1.0) / (double)(prepared.points - 1);
                double d2 = 1.0 - (double)j / (double)(prepared.points - 1);
                double d3 = prepared.width * (prepared.meteor ? 0.08 + 0.92 * d : 1.0);
                double d4 = prepared.width * (prepared.meteor ? 0.08 + 0.92 * d2 : 0.2);
                int n = ColorUtil.fade(ColorUtil.mix(prepared.tail, prepared.color, d), d);
                int n2 = ColorUtil.fade(ColorUtil.mix(prepared.tail, prepared.color, d2), d2);
                render3D.ribbon(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z, d3 * 3.0, d4 * 3.0, ColorUtil.fade(n, 0.15), ColorUtil.fade(n2, 0.15));
                render3D.ribbon(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z, d3, d4, n, n2);
                if (!prepared.meteor) continue;
                render3D.ribbon(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z, d3 * 0.26, d4 * 0.26, ColorUtil.mix(n, n & 0xFF000000 | 0xFFFFFF, 0.75), ColorUtil.mix(n2, n2 & 0xFF000000 | 0xFFFFFF, 0.75));
            }
            if (!prepared.meteor) continue;
            Vec3d vec3d3 = prepared.path[0];
            render3D.particle(vec3d3.x, vec3d3.y, vec3d3.z, prepared.width * 1.5, 0.0, prepared.color, ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
    }

    public int flightCount() {
        return this.j;
    }

    public int spriteCount() {
        return this.H.count();
    }

    public int historyPoints() {
        int n = 0;
        for (int i = 0; i < this.j; ++i) {
            n += this.z[i].historyCount;
        }
        return n;
    }

    public int preparedCount() {
        return this.s;
    }

    public int preparedSegments() {
        int n = 0;
        for (int i = 0; i < this.s; ++i) {
            n += Math.max(0, this.Y[i].points - 1);
        }
        return n;
    }

    public int queriesLastTick() {
        return this.o;
    }

    public int shelteredSnow() {
        return this.X;
    }

    public int impactCount() {
        return this.B;
    }

    public int fragmentationCount() {
        return this.I;
    }

    public Vec3d flightPosition(int n) {
        return this.z[n].position;
    }

    public Vec3d flightVelocity(int n) {
        return this.z[n].velocity;
    }

    private static final class Flight {
        Vec3d position;
        Vec3d previous;
        Vec3d velocity;
        final Vec3d[] history = new Vec3d[12];
        int historyCount;
        double age;
        double life;
        double width;
        double tone;
        double scannedUntil;
        double hitAge;
        boolean near;
        boolean split;
        ParticleContact.Hit hit;

        private Flight() {
        }
    }

    private static final class Prepared {
        final Vec3d[] path = new Vec3d[13];
        int points;
        int color;
        int tail;
        double width;
        boolean meteor;

        private Prepared() {
        }
    }

    public record Options(Style style, double density, double radius, double speed, double size, double wind, double distance, int primary, int secondary, boolean bloom, boolean impacts, int maximum) {
    }

    @FunctionalInterface
    public static interface Ground {
        public double top(int var1, int var2);
    }

    public static enum Style {

        METEOR_SHOWER,
        STARDUST,
        ASTRAL_RAIN,
        GLOWING_SNOW;

    }
}

