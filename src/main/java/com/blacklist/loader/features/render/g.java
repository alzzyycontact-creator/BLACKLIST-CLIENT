/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.TargetEffect
 *  com.blacklist.loader.TargetEffect$Settings
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EffectCurve
 *  com.blacklist.render.EffectPhase
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ParticleEmitter
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEmitter$Shape
 *  com.blacklist.render.ParticleEngine$Style
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.Theme
 *  com.blacklist.render.TrailGeometry$Path
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.VisualRuntime
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.TargetEffect;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.EffectPhase;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.VisualClock;
import com.blacklist.render.VisualRuntime;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public final class g
implements TargetEffect {
    private TargetEffect.Settings i;
    private final ParticleEmitter r = new ParticleEmitter();
    private double L;
    private int H;
    private final EffectPhase b = new EffectPhase();
    private final TrailGeometry.Path[] A = new TrailGeometry.Path[18];
    private double u;
    private final ArrayList<h> n;
    private final ArrayList<y> N;
    private static final int C = 900;
    private static final int c = 900;
    private final double[] a;
    private final int[] S;
    private final boolean[] w;
    private final double[] D;
    private final int[] t;
    private int Z;
    private int G;
    private boolean P;
    private final Vec3d[] J;
    private final boolean[] E;
    private boolean f;
    private boolean O;
    private Object j;
    private int y;
    private Vec3d T;
    private double q;
    private static final double[][] M = new double[][]{{15.0, 0.92, 1.18, 1.0}, {62.0, 0.3, 1.32, 0.72}, {108.0, 0.66, 1.12, 0.88}, {152.0, 1.08, 1.26, 0.68}, {200.0, 0.22, 1.2, 0.84}, {247.0, 0.78, 1.36, 1.05}, {292.0, 0.46, 1.14, 0.74}, {336.0, 1.14, 1.28, 0.8}};
    private static final int g = 4;
    private static final int m = 14;
    private static final int l = 10;

    public g() {
        for (int i2 = 0; i2 < this.A.length; ++i2) {
            this.A[i2] = new TrailGeometry.Path(65);
        }
        this.u = Double.NaN;
        this.n = new ArrayList(10);
        this.N = new ArrayList(8);
        this.a = new double[8100];
        this.S = new int[2700];
        this.w = new boolean[900];
        this.D = new double[6300];
        this.t = new int[1800];
        this.J = new Vec3d[6];
        this.E = new boolean[8];
        this.y = -1;
        this.q = Double.NaN;
    }

    public boolean glowing() {
        return this.f && this.O;
    }

    public void restyle() {
        this.P = false;
    }

    public void tick(TargetEffect.Settings settings, LivingEntity livingEntity) {
        this.i = settings;
        if (livingEntity == null) {
            this.L = 0.0;
            return;
        }
        this.L(livingEntity, livingEntity.getEntityPos());
        this.L += (Double)settings.rate().getValue() * 0.05;
        int n2 = (int)this.L;
        this.L -= (double)n2;
        if (n2 == 0) {
            return;
        }
        ParticleEmitter particleEmitter = this.P(settings, n2, (double)livingEntity.getWidth(), livingEntity.getHeight());
        VisualRuntime.PARTICLES.emit(livingEntity.getEntityPos().add(0.0, this.S(livingEntity.getHeight()), 0.0), particleEmitter);
    }

    private double S(double d2) {
        if (this.i.style().is("Halo")) {
            return d2 + 0.22;
        }
        return this.i.style().is("Star of David") && Double.isFinite(this.u) ? this.u : d2 * 0.65;
    }

    public ParticleEmitter P(TargetEffect.Settings settings, int n2, double d2, double d3) {
        this.i = settings;
        this.r.owner = 2;
        this.r.count = n2;
        this.r.shape = ParticleEmitter.Shape.CYLINDER;
        boolean bl = settings.style().is("Star of David");
        boolean bl2 = settings.style().is("Holo Diamonds");
        boolean bl3 = settings.style().is("Lightning");
        this.r.width = this.r.depth = (d2 * 0.75 + 0.35) * (bl || bl2 ? 2.6 : 2.0);
        this.r.height = d3 * (settings.style().is("Halo") ? 0.08 : (bl ? 0.1 : 0.8));
        this.r.from = (Boolean)settings.theme().getValue() != false ? Theme.accent : (Integer)settings.color().getValue();
        this.r.to = (Boolean)settings.theme().getValue() != false ? Theme.secondary : (Integer)settings.end().getValue();
        this.r.minLife = 0.85;
        this.r.maxLife = 1.4;
        this.r.minSize = 0.055;
        this.r.maxSize = 0.13;
        this.r.maximum = 128;
        this.r.gravity = -0.05;
        this.r.speed = 0.1;
        this.r.upward = 0.12;
        this.r.turbulence = 0.3;
        this.r.orbit = 1.5;
        this.r.bloom = (Boolean)settings.bloom().getValue();
        this.r.sprite = ParticleEngine.Style.Glow;
        this.r.blend = ParticleEmitter.Blend.ADDITIVE;
        this.r.spread = 1.0;
        if (bl) {
            this.r.orbit = 0.6;
            this.r.turbulence = 0.18;
        }
        boolean bl4 = false;
        if (!settings.style().is("Halo")) {
            this.r.from = ColorUtil.fade((int)this.r.from, (double)0.85);
            this.r.to = ColorUtil.fade((int)this.r.to, (double)0.65);
            this.r.maxSize = 0.11;
            if (++this.H % 9 == 0) {
                bl4 = true;
                this.r.sprite = ParticleEngine.Style.Spark;
                this.r.minSize = 0.025;
                this.r.maxSize = 0.045;
                this.r.minLife = 0.18;
                this.r.maxLife = 0.35;
                this.r.speed = 0.75;
                this.r.spread = 0.35;
                this.r.turbulence = 0.08;
                this.r.from = ColorUtil.mix((int)this.r.from, (int)(this.r.from & 0xFF000000 | 0xFFFFFF), (double)0.35);
            }
        }
        if (bl2 && !bl4) {
            this.r.sprite = ParticleEngine.Style.Diamond;
            this.r.minSize = 0.03;
            this.r.maxSize = 0.065;
            this.r.upward = 0.16;
            this.r.turbulence = 0.1;
            this.r.orbit = 0.9;
        }
        if (bl3) {
            this.r.sprite = ParticleEngine.Style.Spark;
            this.r.minSize = 0.02;
            this.r.maxSize = 0.045;
            this.r.minLife = 0.12;
            this.r.maxLife = 0.32;
            this.r.speed = 0.85;
            this.r.spread = 0.45;
            this.r.turbulence = 0.06;
            this.r.orbit = 0.4;
            if (!bl4) {
                this.r.from = ColorUtil.mix((int)this.r.from, (int)(this.r.from & 0xFF000000 | 0xFFFFFF), (double)0.35);
            }
        }
        return this.r;
    }

    public void prepare(TargetEffect.Settings settings, LivingEntity livingEntity, float f2, boolean bl) {
        double d2;
        Object object22d;
        this.i = settings;
        this.f = false;
        this.u = Double.NaN;
        this.n.clear();
        this.N.clear();
        this.G = 0;
        this.Z = 0;
        for (TrailGeometry.Path path : this.A) {
            path.clear();
        }
        if (!bl) {
            return;
        }
        double d3 = this.b.advance(VisualClock.time(), ((Double)settings.speed().getValue()).doubleValue());
        if (livingEntity == null) {
            this.T = null;
            this.y = -1;
            return;
        }
        Vec3d vec3d = livingEntity.getLerpedPos(f2);
        this.L(livingEntity, vec3d);
        this.f = true;
        this.O = (Boolean)settings.bloom().getValue();
        object22d = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        double d4 = (double)livingEntity.getWidth() * 0.75 + 0.35;
        double d5 = livingEntity.getHeight();
        int n2 = (Boolean)settings.theme().getValue() != false ? Theme.accent : (Integer)settings.color().getValue();
        int n3 = (Boolean)settings.theme().getValue() != false ? Theme.secondary : (Integer)settings.end().getValue();
        int n4 = livingEntity.maxHurtTime > 0 ? livingEntity.maxHurtTime : 10;
        double d6 = d2 = livingEntity.hurtTime > 0 ? (double)Math.clamp(((float)livingEntity.hurtTime - f2) / (float)n4, 0.0f, 1.0f) : 0.0;
        if (settings.style().is("Holo Diamonds")) {
            this.z(vec3d, d4, d5, d3, (Vec3d)object22d, n2, n3);
        } else if (settings.style().is("Lock On")) {
            this.u(vec3d, livingEntity.getWidth(), d5, d3, (Vec3d)object22d, d2, n2);
        } else if (settings.style().is("Lightning")) {
            this.W(vec3d, d4, d5, d3, n2, n3);
        } else if (settings.style().is("Hex Shield")) {
            this.h(vec3d, d4, d5, d3, (Vec3d)object22d, d2, n2, n3);
        } else if (settings.style().is("Orbit") || settings.style().is("Helix")) {
            boolean bl2 = settings.style().is("Helix");
            for (int i2 = 0; i2 < 2; ++i2) {
                TrailGeometry.Path path = this.A[i2];
                for (int i3 = 0; i3 <= 64; ++i3) {
                    double d7 = (double)i3 / 64.0;
                    Vec3d vec3d2 = com.blacklist.loader.features.render.g.M(vec3d, d4, d5, d3, i2, d7, bl2);
                    double d8 = bl2 ? Math.sin(Math.PI * d7) : com.blacklist.loader.features.render.g.T(d7);
                    double d9 = (Double)settings.width().getValue() * d8 * 3.4;
                    int n5 = ColorUtil.fade((int)ColorUtil.mix((int)n3, (int)n2, (double)d7), (double)(0.92 * (bl2 ? Math.sin(Math.PI * d7) : Math.pow(d7, 0.65))));
                    path.add(vec3d2, d9, n5);
                }
                double d10 = bl2 ? 0.5 + 0.44 * Math.sin(d3 * 0.33 + (double)i2 * Math.PI) : 1.0;
                this.I(com.blacklist.loader.features.render.g.M(vec3d, d4, d5, d3, i2, d10, bl2), (Double)settings.width().getValue() * (bl2 ? 1.6 : 2.1), ColorUtil.mix((int)n3, (int)n2, (double)d10));
            }
            this.P(vec3d.add(0.0, 0.055, 0.0), d4 * 1.05, (Double)settings.width().getValue() * 2.0, ColorUtil.fade((int)n3, (double)0.55));
        } else if (settings.style().is("Energy")) {
            this.H(this.A[0], vec3d, d4, d5 * 0.48, d5, d3, n2, n3);
            this.H(this.A[1], vec3d, d4 * 0.92, d5 * 0.88, d5, -d3 * 0.83 + 2.1, n3, n2);
            this.I(com.blacklist.loader.features.render.g.r(vec3d, d4, d5 * 0.48, d5, d3, VisualClock.time(), 1.0), (Double)settings.width().getValue() * 2.1, n2);
            this.I(com.blacklist.loader.features.render.g.r(vec3d, d4 * 0.92, d5 * 0.88, d5, -d3 * 0.83 + 2.1, VisualClock.time(), 1.0), (Double)settings.width().getValue() * 2.1, n3);
            this.P(vec3d.add(0.0, 0.055, 0.0), d4 * 1.1, (Double)settings.width().getValue() * 2.5, ColorUtil.fade((int)n2, (double)0.6));
        } else if (settings.style().is("Atom")) {
            this.A(vec3d, d4, d5, d3, n2, n3);
        } else if (settings.style().is("Vortex")) {
            this.p(vec3d, d4, d5, d3, n2, n3);
        } else if (settings.style().is("Scanner")) {
            this.u(vec3d, d4, d5, d3, n2, n3);
        } else if (settings.style().is("Star of David")) {
            this.X(vec3d, d4, d5, d3, n2, n3);
        } else {
            Vec3d vec3d3 = vec3d.add(0.0, d5 + 0.22 + Math.sin(d3 * 0.6) * 0.045, 0.0);
            this.P(vec3d3, d4 * 1.05, (Double)settings.width().getValue() * 3.0, ColorUtil.fade((int)n2, (double)0.95));
            this.P(vec3d3, d4 * 1.05, (Double)settings.width().getValue() * 6.0, ColorUtil.fade((int)n3, (double)0.25));
            this.H(this.A[0], vec3d, d4 * 1.05, vec3d3.y - vec3d.y, d5 * 0.08, d3 * 0.65, n2, n3);
            this.I(com.blacklist.loader.features.render.g.r(vec3d, d4 * 1.05, vec3d3.y - vec3d.y, d5 * 0.08, d3 * 0.65, VisualClock.time(), 1.0), (Double)settings.width().getValue() * 1.8, n2);
            this.P(vec3d.add(0.0, 0.055, 0.0), d4 * 1.05, (Double)settings.width().getValue() * 2.0, ColorUtil.fade((int)n3, (double)0.55));
        }
        for (TrailGeometry.Path path : this.A) {
            path.join((Vec3d)object22d);
        }
    }

    private void L(LivingEntity livingEntity, Vec3d vec3d) {
        World world = livingEntity.getEntityWorld();
        if (this.j != world || this.y != livingEntity.getId() || this.T != null && this.T.squaredDistanceTo(vec3d) > 64.0) {
            this.L = 0.0;
            this.q = VisualClock.time();
            VisualRuntime.PARTICLES.clear(2);
        }
        this.j = world;
        this.y = livingEntity.getId();
        this.T = vec3d;
    }

    private void P(Vec3d vec3d, double d2, double d3, int n2) {
        this.n.add(new h(vec3d, d2, d3, n2));
    }

    private void I(Vec3d vec3d, double d2, int n2) {
        this.N.add(new y(vec3d, d2, ColorUtil.mix((int)n2, (int)(n2 & 0xFF000000 | 0xFFFFFF), (double)0.55)));
    }

    private void X(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, int n2, int n3, int n4, boolean bl) {
        if (this.Z == 900) {
            this.A("facet");
            return;
        }
        this.w[this.Z] = bl;
        int n5 = this.Z * 9;
        int n6 = this.Z++ * 3;
        this.a[n5] = vec3d.x;
        this.a[n5 + 1] = vec3d.y;
        this.a[n5 + 2] = vec3d.z;
        this.a[n5 + 3] = vec3d2.x;
        this.a[n5 + 4] = vec3d2.y;
        this.a[n5 + 5] = vec3d2.z;
        this.a[n5 + 6] = vec3d3.x;
        this.a[n5 + 7] = vec3d3.y;
        this.a[n5 + 8] = vec3d3.z;
        this.S[n6] = n2;
        this.S[n6 + 1] = n3;
        this.S[n6 + 2] = n4;
    }

    private void I(Vec3d vec3d, Vec3d vec3d2, double d2, int n2, int n3) {
        if (n2 >>> 24 == 0 && n3 >>> 24 == 0) {
            return;
        }
        if (this.G == 900) {
            this.A("stroke");
            return;
        }
        int n4 = this.G * 7;
        int n5 = this.G++ * 2;
        this.D[n4] = vec3d.x;
        this.D[n4 + 1] = vec3d.y;
        this.D[n4 + 2] = vec3d.z;
        this.D[n4 + 3] = vec3d2.x;
        this.D[n4 + 4] = vec3d2.y;
        this.D[n4 + 5] = vec3d2.z;
        this.D[n4 + 6] = d2;
        this.t[n5] = n2;
        this.t[n5 + 1] = n3;
    }

    private void A(String string) {
        if (this.P) {
            return;
        }
        this.P = true;
        BlacklistLog.warn((String)"TargetAura", (String)"{} buffer full for style {}; skipping the rest of this frame's {}s", (Object[])new Object[]{string, this.i.style().getValue(), string});
    }

    private static double F(int n2, int n3) {
        int n4 = n2 * -1640531527 + n3 * -2048144789;
        n4 ^= n4 >>> 16;
        n4 *= 2146121005;
        n4 ^= n4 >>> 15;
        n4 *= -2073254261;
        n4 ^= n4 >>> 16;
        return (double)(n4 >>> 8) / 1.6777216E7;
    }

    private static int V(int n2, double d2) {
        return ColorUtil.mix((int)n2, (int)(n2 & 0xFF000000 | 0xFFFFFF), (double)d2);
    }

    private void z(Vec3d vec3d, double d2, double d3, double d4, Vec3d vec3d2, int n2, int n3) {
        double d5 = (Double)this.i.width().getValue();
        double d6 = VisualClock.time();
        for (int i2 = 0; i2 < M.length; ++i2) {
            double d7;
            double d8;
            double d9;
            int n4;
            int n5;
            double d10;
            double d11;
            double d12 = com.blacklist.loader.features.render.g.K(d2, i2);
            Vec3d vec3d3 = com.blacklist.loader.features.render.g.m(vec3d, d2, d3, d4, i2);
            boolean bl = com.blacklist.loader.features.render.g.F(i2, (int)Math.floor(d6 * 14.0)) < 0.035;
            double d13 = d11 = bl ? 0.35 : 1.0;
            if (bl) {
                d10 = Math.toRadians(M[i2][0]);
                vec3d3 = vec3d3.add(-Math.sin(d10) * 0.045, 0.0, Math.cos(d10) * 0.045);
            }
            d10 = d4 * 0.8 * (double)(i2 % 2 == 0 ? 1 : -1) + (double)i2 * 1.3;
            double d14 = 0.14 * Math.sin(d4 * 0.41 + (double)i2 * 1.7);
            for (n5 = 0; n5 < 6; ++n5) {
                this.J[n5] = com.blacklist.loader.features.render.g.e(vec3d3, d12, d10, d14, n5);
            }
            for (n5 = 0; n5 < 8; ++n5) {
                double d15;
                int n6;
                Vec3d vec3d4;
                n4 = n5 & 3;
                boolean bl2 = n5 < 4;
                Vec3d vec3d5 = this.J[bl2 ? 4 : 5];
                Vec3d vec3d6 = this.J[n4];
                Vec3d vec3d7 = this.J[n4 + 1 & 3];
                Vec3d vec3d8 = vec3d6.subtract(vec3d5).crossProduct(vec3d7.subtract(vec3d5));
                if (vec3d8.dotProduct((vec3d4 = vec3d5.add(vec3d6).add(vec3d7).multiply(0.3333333333333333)).subtract(vec3d3)) < 0.0) {
                    vec3d8 = vec3d8.multiply(-1.0);
                }
                this.E[n5] = (d9 = (vec3d8 = vec3d8.normalize()).dotProduct(vec3d2.subtract(vec3d4).normalize())) > 0.0;
                d8 = 0.5 + 0.5 * Math.sin(2.0 * (d10 + ((double)n4 + 0.5) * Math.PI / 2.0) + d4 * 0.6 + (double)i2);
                double d16 = Math.max(0.0, vec3d8.x * 0.3 + vec3d8.y * 0.8 + vec3d8.z * 0.52);
                if (d9 > 0.0) {
                    double d17 = Math.pow(1.0 - d9, 1.5);
                    n6 = com.blacklist.loader.features.render.g.V(ColorUtil.mix((int)n2, (int)n3, (double)d8), 0.12 * d16);
                    d15 = (0.3 + 0.3 * d17 + 0.1 * d16) * d11;
                } else {
                    n6 = ColorUtil.mix((int)n3, (int)n2, (double)d8);
                    d15 = 0.12 * d11;
                }
                int n7 = ColorUtil.fade((int)n6, (double)d15);
                this.X(vec3d5, vec3d6, vec3d7, ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n6, 0.2), (double)d15), n7, n7, false);
            }
            for (n5 = 0; n5 < 4; ++n5) {
                n4 = n5 + 3 & 3;
                double d18 = 0.5 + 0.5 * Math.sin(d10 + (double)n5 * Math.PI / 2.0 + d4 * 0.6);
                int n8 = com.blacklist.loader.features.render.g.V(ColorUtil.mix((int)n2, (int)n3, (double)d18), 0.12);
                this.Y(this.J[n5], this.J[n5 + 1 & 3], this.E[n5] || this.E[4 + n5], d5, n8, n8, d11);
                this.Y(this.J[4], this.J[n5], this.E[n4] || this.E[n5], d5, com.blacklist.loader.features.render.g.V(n2, 0.25), n8, d11);
                this.Y(this.J[5], this.J[n5], this.E[4 + n4] || this.E[4 + n5], d5, com.blacklist.loader.features.render.g.V(n3, 0.25), n8, d11);
            }
            double d19 = com.blacklist.loader.features.render.g.i(d4 * 0.12 + (double)i2 * 0.37);
            if (!bl) {
                double d20 = -1.6 * d12 + d19 * 2.85 * d12;
                double d21 = d12 * (1.0 - (d20 >= 0.0 ? d20 / (1.25 * d12) : -d20 / (1.6 * d12)));
                int n9 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n2, 0.35), (double)(0.75 * Math.pow(Math.sin(Math.PI * d19), 0.7)));
                for (int i3 = 0; i3 < 4; ++i3) {
                    d9 = (double)i3 * Math.PI / 2.0;
                    d8 = (double)(i3 + 1) * Math.PI / 2.0;
                    this.I(com.blacklist.loader.features.render.g.f(vec3d3, Math.cos(d9) * d21, d20, Math.sin(d9) * d21, d10, d14), com.blacklist.loader.features.render.g.f(vec3d3, Math.cos(d8) * d21, d20, Math.sin(d8) * d21, d10, d14), d5 * 0.3, n9, n9);
                }
            }
            if (!((d7 = Math.exp(-com.blacklist.loader.features.render.g.j((d19 - 0.93) / 0.05))) > 0.05)) continue;
            this.I(this.J[4], d5 * 1.7 * d7, n2);
        }
    }

    private void Y(Vec3d vec3d, Vec3d vec3d2, boolean bl, double d2, int n2, int n3, double d3) {
        double d4 = (bl ? 0.9 : 0.3) * d3;
        this.I(vec3d, vec3d2, d2 * 0.45, ColorUtil.fade((int)n2, (double)d4), ColorUtil.fade((int)n3, (double)d4));
    }

    public static double K(double d2, int n2) {
        return Math.clamp(d2 * 0.17, 0.08, 0.36) * M[n2][3];
    }

    public static Vec3d m(Vec3d vec3d, double d2, double d3, double d4, int n2) {
        double[] dArray = M[n2];
        double d5 = Math.toRadians(dArray[0]) + 0.06 * Math.sin(d4 * 0.23 + (double)n2);
        double d6 = d2 * dArray[2] * (1.0 + 0.035 * Math.sin(d4 * 0.31 + (double)n2 * 2.3));
        double d7 = Math.max(d3 * (dArray[1] + 0.035 * Math.sin(d4 * 0.5 + (double)n2 * 1.9)), com.blacklist.loader.features.render.g.K(d2, n2) * 1.75);
        return vec3d.add(Math.cos(d5) * d6, d7, Math.sin(d5) * d6);
    }

    public static Vec3d e(Vec3d vec3d, double d2, double d3, double d4, int n2) {
        if (n2 >= 4) {
            return com.blacklist.loader.features.render.g.f(vec3d, 0.0, n2 == 4 ? d2 * 1.25 : -d2 * 1.6, 0.0, d3, d4);
        }
        double d5 = (double)n2 * Math.PI / 2.0;
        return com.blacklist.loader.features.render.g.f(vec3d, Math.cos(d5) * d2, 0.0, Math.sin(d5) * d2, d3, d4);
    }

    private static Vec3d f(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6) {
        double d7 = Math.cos(d6);
        double d8 = Math.sin(d6);
        double d9 = Math.cos(d5);
        double d10 = Math.sin(d5);
        double d11 = d3 * d7 - d4 * d8;
        double d12 = d3 * d8 + d4 * d7;
        return vec3d.add(d2 * d9 - d12 * d10, d11, d2 * d10 + d12 * d9);
    }

    private void u(Vec3d vec3d, double d2, double d3, double d4, Vec3d vec3d2, double d5, int n2) {
        double d6 = (Double)this.i.width().getValue();
        double d7 = VisualClock.time();
        Vec3d vec3d3 = com.blacklist.loader.features.render.g.d(vec3d, vec3d2);
        Vec3d vec3d4 = new Vec3d(vec3d3.z, 0.0, -vec3d3.x);
        double d8 = 0.04;
        double d9 = d3 + 0.16;
        Vec3d vec3d5 = vec3d.add(0.0, (d8 + d9) / 2.0, 0.0).add(vec3d4.multiply(d2 * 0.5 + 0.12));
        double d10 = Double.isFinite(this.q) ? EffectCurve.smooth((double)((d7 - this.q) / 0.35)) : 1.0;
        double d11 = (1.0 + 0.6 * (1.0 - d10)) * (1.0 + 0.025 * Math.sin(d4 * 0.8)) * (1.0 - 0.08 * d5);
        double d12 = (d2 * 0.5 + 0.34) * d11;
        double d13 = (d9 - d8) / 2.0;
        double d14 = d13 * (1.0 + 0.6 * (1.0 - d10)) * (1.0 - 0.04 * d5);
        double d15 = Math.min(d12, d13) * 0.42;
        double d16 = 0.35 + 0.65 * d10;
        int n3 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n2, 0.55 * d5), (double)d16);
        for (int i2 = 0; i2 < 4; ++i2) {
            double d17 = i2 == 0 || i2 == 3 ? -1.0 : 1.0;
            double d18 = i2 < 2 ? 1.0 : -1.0;
            double d19 = d18 > 0.0 ? d14 : -d13;
            TrailGeometry.Path path = this.A[i2];
            path.add(com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, d17 * d12, d19 - d18 * d15), d6 * 1.5, ColorUtil.fade((int)n3, (double)0.55));
            path.add(com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, d17 * d12, d19), d6 * 1.5, n3);
            path.add(com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, d17 * (d12 - d15), d19), d6 * 1.5, ColorUtil.fade((int)n3, (double)0.55));
        }
        double d20 = d14 + 0.2 + 0.05 * Math.sin(d4 * 0.9);
        double d21 = 0.11 * d11;
        Vec3d vec3d6 = com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, 0.0, d20);
        Vec3d vec3d7 = com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, -d21, d20 + d21 * 1.3);
        Vec3d vec3d8 = com.blacklist.loader.features.render.g.u(vec3d5, vec3d3, d21, d20 + d21 * 1.3);
        int n4 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n2, 0.55 * d5), (double)(0.55 * d16));
        this.X(vec3d6, vec3d7, vec3d8, n4, ColorUtil.fade((int)n4, (double)0.7), ColorUtil.fade((int)n4, (double)0.7), false);
        int n5 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n2, 0.2), (double)d16);
        this.I(vec3d6, vec3d7, d6 * 0.8, n5, n5);
        this.I(vec3d7, vec3d8, d6 * 0.8, n5, n5);
        this.I(vec3d8, vec3d6, d6 * 0.8, n5, n5);
    }

    public static Vec3d d(Vec3d vec3d, Vec3d vec3d2) {
        double d2 = vec3d2.x - vec3d.x;
        double d3 = vec3d2.z - vec3d.z;
        double d4 = Math.hypot(d2, d3);
        if (d4 < 1.0E-6) {
            return new Vec3d(1.0, 0.0, 0.0);
        }
        return new Vec3d(-d3 / d4, 0.0, d2 / d4);
    }

    private static Vec3d u(Vec3d vec3d, Vec3d vec3d2, double d2, double d3) {
        return vec3d.add(vec3d2.x * d2, d3, vec3d2.z * d2);
    }

    private void W(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3) {
        double d5 = (Double)this.i.width().getValue();
        double d6 = d4 * 1.5;
        for (int i2 = 0; i2 < 4; ++i2) {
            double d7 = d6 + (double)i2 * 0.37 + com.blacklist.loader.features.render.g.F(i2, 91) * 0.5;
            int n4 = (int)Math.floor(d7);
            double d8 = d7 - (double)n4;
            int n5 = n4 * 31 + i2 * 7919;
            if (com.blacklist.loader.features.render.g.F(n5, 0) < 0.22) continue;
            double d9 = d8 < 0.35 ? 1.0 : com.blacklist.loader.features.render.g.j(1.0 - (d8 - 0.35) / 0.65);
            d9 *= 0.72 + 0.28 * com.blacklist.loader.features.render.g.F(n5, 40 + (int)(d8 * 5.0));
            TrailGeometry.Path path = this.A[i2];
            for (int i3 = 0; i3 <= 16; ++i3) {
                double d10 = (double)i3 / 16.0;
                double d11 = 0.35 + 0.65 * Math.sqrt(Math.sin(Math.PI * d10));
                path.add(com.blacklist.loader.features.render.g.w(vec3d, d2, d3, n5, d10), d5 * 2.3 * d11 * (0.8 + 0.4 * d9), ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(ColorUtil.mix((int)n2, (int)n3, (double)d10), 0.1), (double)d9));
            }
            if (d8 < 0.45) {
                this.I(com.blacklist.loader.features.render.g.w(vec3d, d2, d3, n5, 0.0), d5 * 2.2 * (1.0 - d8), n2);
                this.I(com.blacklist.loader.features.render.g.w(vec3d, d2, d3, n5, 1.0), d5 * 2.2 * (1.0 - d8), n3);
            }
            if (com.blacklist.loader.features.render.g.F(n5, 12) < 0.35) continue;
            TrailGeometry.Path path2 = this.A[4 + i2];
            for (int i4 = 0; i4 <= 8; ++i4) {
                double d12 = (double)i4 / 8.0;
                path2.add(com.blacklist.loader.features.render.g.P(vec3d, d2, d3, n5, d12), d5 * 1.4 * (1.0 - 0.7 * d12) * (0.8 + 0.4 * d9), ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n3, 0.1), (double)(0.85 * d9 * (1.0 - 0.5 * d12))));
            }
        }
    }

    public static Vec3d w(Vec3d vec3d, double d2, double d3, int n2, double d4) {
        double d5 = Math.clamp(d4, 0.0, 1.0);
        double d6 = com.blacklist.loader.features.render.g.F(n2, 1) * Math.PI * 2.0;
        double d7 = (0.9 + 1.1 * com.blacklist.loader.features.render.g.F(n2, 2)) * (double)(com.blacklist.loader.features.render.g.F(n2, 3) < 0.5 ? -1 : 1);
        double d8 = d3 * (0.1 + 0.8 * com.blacklist.loader.features.render.g.F(n2, 4));
        double d9 = d3 * (0.1 + 0.8 * com.blacklist.loader.features.render.g.F(n2, 5));
        double d10 = d2 * (0.92 + 0.2 * com.blacklist.loader.features.render.g.F(n2, 6));
        double d11 = d6 + d7 * d5;
        double d12 = d10 * (1.0 + 0.16 * com.blacklist.loader.features.render.g.W(n2, 100, d5));
        double d13 = d8 + (d9 - d8) * d5 + com.blacklist.loader.features.render.g.W(n2, 200, d5) * Math.abs(d7) * d10 * 0.14;
        return vec3d.add(Math.cos(d11) * d12, Math.clamp(d13, 0.02, d3 * 1.06), Math.sin(d11) * d12);
    }

    public static Vec3d P(Vec3d vec3d, double d2, double d3, int n2, double d4) {
        double d5 = Math.clamp(d4, 0.0, 1.0);
        Vec3d vec3d2 = com.blacklist.loader.features.render.g.w(vec3d, d2, d3, n2, 0.3 + 0.4 * com.blacklist.loader.features.render.g.F(n2, 7));
        double d6 = Math.atan2(vec3d2.z - vec3d.z, vec3d2.x - vec3d.x) + (com.blacklist.loader.features.render.g.F(n2, 8) - 0.5) * 0.9;
        double d7 = d2 * (1.3 + 0.2 * com.blacklist.loader.features.render.g.F(n2, 9));
        double d8 = Math.clamp(vec3d2.y - vec3d.y + (com.blacklist.loader.features.render.g.F(n2, 11) - 0.5) * d3 * 0.3, 0.02, d3 * 1.06);
        Vec3d vec3d3 = vec3d.add(Math.cos(d6) * d7, d8, Math.sin(d6) * d7);
        double d9 = com.blacklist.loader.features.render.g.W(n2, 300, d5) * vec3d2.distanceTo(vec3d3) * 0.18;
        Vec3d vec3d4 = vec3d2.lerp(vec3d3, d5);
        return new Vec3d(vec3d4.x, vec3d.y + Math.clamp(vec3d4.y - vec3d.y + d9, 0.02, d3 * 1.06), vec3d4.z);
    }

    private static double W(int n2, int n3, double d2) {
        double d3 = 0.0;
        double d4 = 1.0;
        double d5 = 0.0;
        int n4 = 0;
        while (n4 < 4) {
            int n5 = 2 << n4;
            int n6 = Math.min((int)(d2 * (double)n5), n5 - 1);
            double d6 = d2 * (double)n5 - (double)n6;
            double d7 = n6 == 0 ? 0.0 : com.blacklist.loader.features.render.g.F(n2, n3 + n4 * 20 + n6) * 2.0 - 1.0;
            double d8 = n6 + 1 == n5 ? 0.0 : com.blacklist.loader.features.render.g.F(n2, n3 + n4 * 20 + n6 + 1) * 2.0 - 1.0;
            d3 += d4 * (d7 + (d8 - d7) * d6);
            d5 += d4;
            ++n4;
            d4 *= 0.62;
        }
        return d3 / d5;
    }

    private void h(Vec3d vec3d, double d2, double d3, double d4, Vec3d vec3d2, double d5, int n2, int n3) {
        double d6 = (Double)this.i.width().getValue();
        double d7 = d2 * 1.05;
        double d8 = 0.4487989505128276;
        double d9 = d8 * d7 / Math.sqrt(3.0);
        double d10 = d9 * 1.5;
        double d11 = d3 + 0.12;
        double d12 = d4 * 0.04;
        int n4 = Math.clamp((long)((int)Math.ceil(d11 / d10) + 1), 2, 10);
        double d13 = (com.blacklist.loader.features.render.g.i(d4 * 0.09) * 1.4 - 0.2) * d11;
        double d14 = Math.atan2(vec3d2.z - vec3d.z, vec3d2.x - vec3d.x);
        double d15 = d3 * 0.55;
        double d16 = (1.0 - d5) * Math.PI * d7;
        for (int i2 = 0; i2 < n4; ++i2) {
            double d17 = d9 * 0.9 + (double)i2 * d10;
            double d18 = EffectCurve.smooth((double)(d17 / (d9 * 1.2))) * EffectCurve.smooth((double)((d11 + d9 * 0.5 - d17) / (d9 * 1.6)));
            if (d18 < 0.01) continue;
            int n5 = ColorUtil.mix((int)n2, (int)n3, (double)Math.clamp(d17 / d11, 0.0, 1.0));
            for (int i3 = 0; i3 < 14; ++i3) {
                double d19;
                double d20;
                double d21 = d12 + ((double)i3 + (double)(i2 & 1) * 0.5) * d8;
                double d22 = Math.cos(d21 - d14);
                double d23 = 0.25 + 0.75 * EffectCurve.smooth((double)((d22 + 0.25) / 0.75));
                double d24 = Math.exp(-com.blacklist.loader.features.render.g.j((d17 - d13) / (d9 * 1.3)));
                double d25 = d4 * 0.22 + com.blacklist.loader.features.render.g.F(i3, i2 + 400) * 8.0;
                int n6 = (int)Math.floor(d25);
                double d26 = com.blacklist.loader.features.render.g.F(i3 * 131 + i2, n6) < 0.1 ? com.blacklist.loader.features.render.g.j(1.0 - (d25 - (double)n6)) : 0.0;
                double d27 = 0.0;
                if (d5 > 0.0) {
                    d20 = Math.IEEEremainder(d21 - d14, Math.PI * 2);
                    d19 = Math.hypot(d20 * d7, d17 - d15);
                    d27 = Math.exp(-com.blacklist.loader.features.render.g.j((d19 - d16) / (d9 * 1.4))) * Math.pow(d5, 0.6) + 0.5 * d5 * d5 * d5;
                }
                d20 = d18 * d23;
                d19 = Math.min(1.0, (0.2 + 0.45 * d24 + 0.5 * d26 + 0.8 * d27) * d20);
                double d28 = Math.min(1.0, (0.05 * d24 + 0.3 * d26 + 0.4 * d27) * d20);
                int n7 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(n5, 0.08 + 0.5 * Math.min(1.0, d27)), (double)d19);
                Vec3d vec3d3 = com.blacklist.loader.features.render.g.s(vec3d, d7, d9, d21, d17, 5, 0.88);
                Vec3d vec3d4 = null;
                if (d28 > 0.01) {
                    vec3d4 = vec3d.add(Math.cos(d21) * d7, d17, Math.sin(d21) * d7);
                }
                int n8 = ColorUtil.fade((int)com.blacklist.loader.features.render.g.V(ColorUtil.mix((int)n3, (int)n2, (double)d26), 0.3 * Math.min(1.0, d27)), (double)d28);
                for (int i4 = 0; i4 < 6; ++i4) {
                    Vec3d vec3d5 = com.blacklist.loader.features.render.g.s(vec3d, d7, d9, d21, d17, i4, 0.88);
                    this.I(vec3d3, vec3d5, d6 * 0.38, n7, n7);
                    if (vec3d4 != null) {
                        this.X(vec3d4, vec3d3, vec3d5, n8, ColorUtil.fade((int)n8, (double)0.45), ColorUtil.fade((int)n8, (double)0.45), true);
                    }
                    vec3d3 = vec3d5;
                }
            }
        }
    }

    public static Vec3d s(Vec3d vec3d, double d2, double d3, double d4, double d5, int n2, double d6) {
        double d7 = 1.5707963267948966 + (double)Math.floorMod(n2, 6) * Math.PI / 3.0;
        double d8 = Math.cos(d7) * d3 * d6;
        double d9 = Math.sin(d7) * d3 * d6;
        double d10 = d4 + d8 / d2;
        return vec3d.add(Math.cos(d10) * d2, d5 + d9, Math.sin(d10) * d2);
    }

    public static Vec3d M(Vec3d vec3d, double d2, double d3, double d4, int n2, double d5, boolean bl) {
        double d6 = d4 + (double)n2 * Math.PI + (bl ? d5 * Math.PI * 4.0 : -(1.0 - d5) * Math.PI * 1.85);
        double d7 = Math.sin(d6 * 2.3 + d4 * 0.23 + (double)n2);
        double d8 = d2 * (1.0 + 0.045 * d7);
        double d9 = bl ? d3 * (0.06 + 0.97 * d5) : 0.54 * d3 + Math.sin(d6 * 1.2) * d3 * 0.34;
        return vec3d.add(Math.cos(d6) * d8, d9 += Math.sin(d6 * 1.7 - d4 * 0.31) * d3 * 0.025, Math.sin(d6) * d8);
    }

    private void A(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3) {
        Vec3d vec3d2 = vec3d.add(0.0, d3 * 0.55, 0.0);
        double d5 = d2 * 1.15;
        double d6 = (Double)this.i.width().getValue();
        for (int i2 = 0; i2 < 3; ++i2) {
            int n4;
            double d7 = d4 * 0.18 + (double)i2 * Math.PI * 2.0 / 3.0;
            double d8 = d4 * (1.0 + (double)i2 * 0.17) + (double)i2 * 2.1;
            int n5 = ColorUtil.mix((int)n2, (int)n3, (double)((double)i2 / 2.0));
            for (n4 = 0; n4 <= 48; ++n4) {
                this.A[i2].add(com.blacklist.loader.features.render.g.w(vec3d2, d5, d3, d7, (double)n4 / 48.0 * Math.PI * 2.0), d6 * 1.3, ColorUtil.fade((int)n5, (double)0.24));
            }
            for (n4 = 0; n4 <= 32; ++n4) {
                double d9 = (double)n4 / 32.0;
                this.A[i2 + 3].add(com.blacklist.loader.features.render.g.w(vec3d2, d5, d3, d7, d8 - (1.0 - d9) * Math.PI * 1.1), d6 * com.blacklist.loader.features.render.g.T(d9) * 3.2, ColorUtil.fade((int)ColorUtil.mix((int)n3, (int)n2, (double)d9), (double)(0.95 * Math.pow(d9, 0.65))));
            }
            this.I(com.blacklist.loader.features.render.g.w(vec3d2, d5, d3, d7, d8), d6 * 2.0, n5);
        }
        this.P(vec3d.add(0.0, 0.055, 0.0), d2 * 1.05, d6 * 2.0, ColorUtil.fade((int)n3, (double)0.5));
    }

    public static Vec3d w(Vec3d vec3d, double d2, double d3, double d4, double d5) {
        double d6 = Math.toRadians(56.0);
        double d7 = Math.min(d2 * Math.sin(d6), d3 * 0.42);
        double d8 = Math.cos(d5);
        double d9 = Math.sin(d5);
        double d10 = d2 * Math.cos(d6) * d9;
        return vec3d.add(Math.cos(d4) * d2 * d8 - Math.sin(d4) * d10, d7 * d9, Math.sin(d4) * d2 * d8 + Math.cos(d4) * d10);
    }

    private void p(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3) {
        double d5 = (Double)this.i.width().getValue();
        for (int i2 = 0; i2 < 3; ++i2) {
            double d6 = com.blacklist.loader.features.render.g.i(d4 * 0.12 + (double)i2 / 3.0);
            for (int i3 = 0; i3 <= 64; ++i3) {
                double d7 = (double)i3 / 64.0;
                double d8 = com.blacklist.loader.features.render.g.P(d7);
                double d9 = Math.exp(-com.blacklist.loader.features.render.g.j((d7 - d6) / 0.09));
                this.A[i2].add(com.blacklist.loader.features.render.g.B(vec3d, d2, d3, d4, i2, d7), d5 * (1.6 + 1.6 * d7) * (1.0 + 0.7 * d9) * d8, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)d7), (double)((0.38 + 0.57 * d9) * d8)));
            }
            this.I(com.blacklist.loader.features.render.g.B(vec3d, d2, d3, d4, i2, d6), d5 * 1.9 * com.blacklist.loader.features.render.g.P(d6), ColorUtil.mix((int)n2, (int)n3, (double)d6));
        }
        this.P(vec3d.add(0.0, 0.055, 0.0), d2 * 0.8, d5 * 2.0, ColorUtil.fade((int)n2, (double)0.55));
        this.P(vec3d.add(0.0, d3 * 1.1, 0.0), d2 * 1.36, d5 * 1.6, ColorUtil.fade((int)n3, (double)0.32));
    }

    public static Vec3d B(Vec3d vec3d, double d2, double d3, double d4, int n2, double d5) {
        double d6 = d4 * 0.9 + (double)n2 * Math.PI * 2.0 / 3.0 - d5 * Math.PI * 2.3;
        double d7 = d2 * (0.72 + 0.62 * Math.pow(d5, 1.3));
        return vec3d.add(Math.cos(d6) * d7, d3 * (0.02 + 1.08 * d5), Math.sin(d6) * d7);
    }

    private static double P(double d2) {
        return Math.pow(Math.sin(Math.PI * Math.clamp(d2, 0.0, 1.0)), 0.6);
    }

    private void u(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3) {
        double d5;
        int n4;
        double d6 = (Double)this.i.width().getValue();
        double d7 = d4 * 0.45;
        double d8 = com.blacklist.loader.features.render.g.F(d3, d7);
        double d9 = Math.sin(d7);
        double d10 = Math.abs(d9) * d3 * 0.32;
        double d11 = Math.min(1.0, d10 * 8.0);
        this.P(vec3d.add(0.0, d8, 0.0), d2 * 1.02, d6 * 2.6, ColorUtil.fade((int)n2, (double)0.95));
        this.P(vec3d.add(0.0, d8, 0.0), d2 * 1.02, d6 * 7.0, ColorUtil.fade((int)n3, (double)0.28));
        for (n4 = 1; n4 <= 6 && d11 > 0.02; ++n4) {
            d5 = (double)n4 / 6.0;
            this.P(vec3d.add(0.0, d8 - Math.signum(d9) * d10 * d5, 0.0), d2 * (1.02 - 0.04 * d5), d6 * 1.6, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)d5), (double)(0.55 * Math.pow(1.0 - d5, 1.4) * d11)));
        }
        for (n4 = 0; n4 < 2; ++n4) {
            d5 = d4 * 1.1 + (double)n4 * Math.PI;
            this.I(vec3d.add(Math.cos(d5) * d2 * 1.02, d8, Math.sin(d5) * d2 * 1.02), d6 * 1.8, n4 == 0 ? n2 : n3);
        }
    }

    public static double F(double d2, double d3) {
        return 0.04 + (0.5 - 0.5 * Math.cos(d3)) * (d2 + 0.06);
    }

    private void X(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3) {
        double d5;
        int n4;
        double d6 = (Double)this.i.width().getValue();
        double d7 = d4 * 0.45;
        double d8 = Math.sin(d7);
        double d9 = d2 * 1.3 * (1.0 + 0.025 * Math.sin(d4 * 0.5));
        double d10 = d4 * 0.1;
        double d11 = com.blacklist.loader.features.render.g.F(d3, d7);
        double d12 = Math.abs(d8) * d3 * 0.32;
        double d13 = Math.min(1.0, d12 * 8.0);
        this.u = d11;
        Vec3d vec3d2 = vec3d.add(0.0, d11, 0.0);
        this.Q(vec3d2, d9, d10, d4, n2, n3, 1.0, 1.0, 0, true);
        for (n4 = 1; n4 <= 2 && d13 > 0.02; ++n4) {
            d5 = (double)n4 / 2.0;
            this.Q(vec3d.add(0.0, d11 - Math.signum(d8) * d12 * d5, 0.0), d9 * (1.0 - 0.04 * d5), d10, d4, n2, n3, (n4 == 1 ? 0.42 : 0.16) * d13, 0.7, n4 * 6, false);
        }
        this.P(vec3d2, d9 * 1.12, d6 * 2.4, ColorUtil.fade((int)n2, (double)0.85));
        this.P(vec3d2, d9 * 1.24, d6 * 1.2, ColorUtil.fade((int)n3, (double)0.45));
        for (n4 = 1; n4 <= 4 && d13 > 0.02; ++n4) {
            d5 = (double)n4 / 4.0;
            this.P(vec3d.add(0.0, d11 - Math.signum(d8) * d12 * d5, 0.0), d9 * 1.12 * (1.0 - 0.04 * d5), d6 * 1.4, ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)d5), (double)(0.4 * Math.pow(1.0 - d5, 1.4) * d13)));
        }
    }

    private void Q(Vec3d vec3d, double d2, double d3, double d4, int n2, int n3, double d5, double d6, int n4, boolean bl) {
        int n5;
        double d7 = (Double)this.i.width().getValue();
        for (n5 = 0; n5 < 2; ++n5) {
            int n6;
            int n7 = n5 == 0 ? n2 : n3;
            double d8 = com.blacklist.loader.features.render.g.i(d4 * 0.09 * (double)(n5 == 0 ? 1 : -1) + (double)n5 * 0.5);
            for (n6 = 0; n6 < 3; ++n6) {
                Vec3d vec3d2 = com.blacklist.loader.features.render.g.i(vec3d, d2, d3, n5 + n6 * 2);
                Vec3d vec3d3 = com.blacklist.loader.features.render.g.i(vec3d, d2, d3, n5 + n6 * 2 + 2);
                for (int i2 = 0; i2 <= 16; ++i2) {
                    double d9 = (double)i2 / 16.0;
                    double d10 = ((double)n6 + d9) / 3.0 - d8;
                    double d11 = Math.exp(-com.blacklist.loader.features.render.g.j(d10 - Math.rint(d10)) / 0.006);
                    this.A[n4 + n5 * 3 + n6].add(vec3d2.lerp(vec3d3, d9), d7 * (2.6 + 1.6 * d11) * d6, ColorUtil.fade((int)n7, (double)((0.72 + 0.28 * d11) * d5)));
                }
            }
            if (!bl) continue;
            n6 = (int)(d8 * 3.0);
            this.I(com.blacklist.loader.features.render.g.i(vec3d, d2, d3, n5 + n6 * 2).lerp(com.blacklist.loader.features.render.g.i(vec3d, d2, d3, n5 + n6 * 2 + 2), d8 * 3.0 - (double)n6), d7 * 2.3, n7);
        }
        if (bl) {
            for (n5 = 0; n5 < 6; ++n5) {
                this.I(com.blacklist.loader.features.render.g.i(vec3d, d2, d3, n5), d7 * 1.5, n5 % 2 == 0 ? n2 : n3);
            }
        }
    }

    public static Vec3d i(Vec3d vec3d, double d2, double d3, int n2) {
        double d4 = d3 + (double)Math.floorMod(n2, 6) * Math.PI / 3.0;
        return vec3d.add(Math.cos(d4) * d2, 0.0, Math.sin(d4) * d2);
    }

    private static double i(double d2) {
        return d2 - Math.floor(d2);
    }

    private static double j(double d2) {
        return d2 * d2;
    }

    private static double T(double d2) {
        return (0.12 + 0.88 * Math.pow(d2, 0.8)) * EffectCurve.smooth((double)(d2 / 0.08));
    }

    private static Vec3d r(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, double d7) {
        double d8 = d5 - (1.0 - d7) * 2.4;
        double d9 = Math.sin(d8 * 2.1 + d6 * 0.7);
        double d10 = d2 * (1.0 + d9 * 0.045);
        return vec3d.add(Math.cos(d8) * d10, d3 + d4 * 0.045 * Math.sin(d8 * 1.6), Math.sin(d8) * d10);
    }

    public void render(Render3D render3D, boolean bl) {
        if (!this.f || bl && !this.O) {
            return;
        }
        long l5 = RenderProfiler.begin();
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (TrailGeometry.Path path : this.A) {
            render3D.joinedRibbon(path, true);
        }
        double d2 = bl ? 0.5 : 1.0;
        for (boolean bl2 : new boolean[]{false, true}) {
            render3D.blend(bl2 ? ParticleEmitter.Blend.ADDITIVE : ParticleEmitter.Blend.ALPHA);
            for (int i2 = 0; i2 < this.Z; ++i2) {
                if (this.w[i2] != bl2) continue;
                int n2 = i2 * 9;
                int n3 = i2 * 3;
                int n4 = ColorUtil.fade((int)this.S[n3 + 2], (double)d2);
                render3D.vertex(this.a[n2], this.a[n2 + 1], this.a[n2 + 2], ColorUtil.fade((int)this.S[n3], (double)d2));
                render3D.vertex(this.a[n2 + 3], this.a[n2 + 4], this.a[n2 + 5], ColorUtil.fade((int)this.S[n3 + 1], (double)d2));
                render3D.vertex(this.a[n2 + 6], this.a[n2 + 7], this.a[n2 + 8], n4);
                render3D.vertex(this.a[n2 + 6], this.a[n2 + 7], this.a[n2 + 8], n4);
            }
        }
        for (int i3 = 0; i3 < this.G; ++i3) {
            int n5 = i3 * 7;
            int n6 = i3 * 2;
            render3D.layeredRibbon(this.D[n5], this.D[n5 + 1], this.D[n5 + 2], this.D[n5 + 3], this.D[n5 + 4], this.D[n5 + 5], this.D[n5 + 6], this.D[n5 + 6], this.t[n6], this.t[n6 + 1]);
        }
        for (h h2 : this.n) {
            render3D.softRing(h2.N(), h2.V(), h2.X(), h2.o());
        }
        for (y y2 : this.N) {
            Vec3d vec3d = y2.h();
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, y2.size() * (bl ? 1.8 : 2.6), 0.0, ColorUtil.fade((int)y2.V(), (double)(bl ? 0.35 : 0.18)));
            if (bl) continue;
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, y2.size(), 0.0, y2.V());
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        RenderProfiler.end((String)"TargetAura", (long)l5);
    }

    private void H(TrailGeometry.Path path, Vec3d vec3d, double d2, double d3, double d4, double d5, int n2, int n3) {
        for (int i2 = 0; i2 <= 32; ++i2) {
            double d6 = (double)i2 / 32.0;
            Vec3d vec3d2 = com.blacklist.loader.features.render.g.r(vec3d, d2, d3, d4, d5, VisualClock.time(), d6);
            double d7 = (Double)this.i.width().getValue() * com.blacklist.loader.features.render.g.T(d6) * 3.4;
            int n4 = ColorUtil.fade((int)ColorUtil.mix((int)n3, (int)n2, (double)d6), (double)Math.pow(d6, 0.65));
            path.add(vec3d2, d7, n4);
        }
    }

    public void clear() {
        this.L = 0.0;
        this.H = 0;
        this.f = false;
        this.u = Double.NaN;
        this.T = null;
        this.j = null;
        this.y = -1;
        this.q = Double.NaN;
        this.n.clear();
        this.N.clear();
        this.G = 0;
        this.Z = 0;
        for (TrailGeometry.Path path : this.A) {
            path.clear();
        }
        this.b.reset();
        VisualRuntime.PARTICLES.clear(2);
    }

    private static final class h {
        private final Vec3d e;
        private final double n;
        private final double E;
        private final int X;

        private h(Vec3d vec3d, double d2, double d3, int n2) {
            this.e = vec3d;
            this.n = d2;
            this.E = d3;
            this.X = n2;
        }




        public Vec3d N() {
            return this.e;
        }

        public double V() {
            return this.n;
        }

        public double X() {
            return this.E;
        }

        public int o() {
            return this.X;
        }
    }

    private static final class y {
        private final Vec3d y;
        private final double M;
        private final int p;

        private y(Vec3d vec3d, double d2, int n2) {
            this.y = vec3d;
            this.M = d2;
            this.p = n2;
        }




        public Vec3d h() {
            return this.y;
        }

        public double size() {
            return this.M;
        }

        public int V() {
            return this.p;
        }
    }
}

