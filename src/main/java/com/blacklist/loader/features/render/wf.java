/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear$HornStyle
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.SplittableRandom;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class wf {
    public static final int Q = 288;
    static final double B = 0.85;
    static final double S = 72.25;
    static final double c = 102.0;
    public static final float j = 0.24f;
    static final double q = 0.5294117647058824;
    static final double u = 0.23529411764705885;
    static final double w = 0.7058823529411765;
    static final double D = 0.29411764705882354;
    static final double U = 0.6375;
    static final double M = 0.7224999999999999;
    static final double s = 0.255;
    static final double k = 1.1560000000000001;
    static final double e = 1.5895000000000001;
    static final double l = 0.34;
    static final double E = 0.19;
    static final double T = 0.1;
    static final double o = 0.06;
    static final double P = 0.1;
    static final double m = 0.05;
    public static final double h = 1.15;
    public static final double K = 1.1;
    static final double r = 0.5;
    public static final double x = 0.25;
    private final double[] Z = new double[288];
    private final double[] H = new double[288];
    private final double[] bV = new double[288];
    private final double[] g = new double[288];
    private final double[] i = new double[288];
    private final double[] F = new double[288];
    private final float[] f = new float[288];
    private final float[] O = new float[288];
    private final float[] v = new float[288];
    private final float[] t = new float[288];
    private final float[] V = new float[288];
    private final boolean[] J = new boolean[288];
    private final SplittableRandom I;
    private int N;
    private double a = Double.NaN;
    private double y;
    private double z;
    private double p;
    private double d;
    private double G;
    private double W;
    private double X;
    private double L;
    public final Matrix4f n = new Matrix4f();
    public long C = -1L;

    public wf(long l5) {
        this.I = new SplittableRandom(l5);
    }

    public int R() {
        return this.N;
    }

    public void clear() {
        this.N = 0;
        this.a = Double.NaN;
        this.L = 0.0;
        this.X = 0.0;
        this.W = 0.0;
        this.z = 0.0;
        this.y = 0.0;
    }

    public static double d(double d2, double d3) {
        double d4 = 0.85;
        double d5 = 0.9774999999999999;
        return (d5 * d4 + 0.7947500000000001 * d4 * d4) * d3 * d2 + 0.08360000000000001 * d2;
    }

    public void x(double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10) {
        double d11 = d2 - this.a;
        double d12 = (d3 - this.p) * (d3 - this.p) + (d4 - this.d) * (d4 - this.d) + (d5 - this.G) * (d5 - this.G);
        if (!(d11 >= 0.0) || d11 > 0.25 || d12 > 4.0) {
            this.clear();
            this.a = d2;
            this.p = d3;
            this.d = d4;
            this.G = d5;
            return;
        }
        if (d11 == 0.0) {
            return;
        }
        float f2 = (float)d11;
        double d13 = 1.0 - Math.exp(-d11 * 12.0);
        this.W += ((d3 - this.p) / d11 - this.W) * d13;
        this.X += ((d4 - this.d) / d11 - this.X) * d13;
        this.L += ((d5 - this.G) / d11 - this.L) * d13;
        double d14 = Math.exp(-2.125 * d11);
        int n2 = 0;
        while (n2 < this.N) {
            int n3 = n2;
            this.f[n3] = this.f[n3] + f2;
            if (this.f[n2] >= this.O[n2]) {
                this.v(n2);
                continue;
            }
            double d15 = (this.J[n2] ? 1.5895000000000001 : 1.1560000000000001) * d10 * d9 * d11;
            double d16 = this.g[n2] * d6 + this.i[n2] * d7 + this.F[n2] * d8 + d15;
            this.g[n2] = (this.g[n2] - d6 * (d16 - d15)) * d14 + d6 * d16;
            this.i[n2] = (this.i[n2] - d7 * (d16 - d15)) * d14 + d7 * d16;
            this.F[n2] = (this.F[n2] - d8 * (d16 - d15)) * d14 + d8 * d16;
            int n4 = n2;
            this.Z[n4] = this.Z[n4] + this.g[n2] * d11;
            int n5 = n2;
            this.H[n5] = this.H[n5] + this.i[n2] * d11;
            int n6 = n2;
            this.bV[n6] = this.bV[n6] + this.F[n2] * d11;
            int n7 = n2;
            this.t[n7] = this.t[n7] + this.V[n2] * f2;
            ++n2;
        }
        double d17 = Math.abs(d7) < 0.9 ? 0.0 : 1.0;
        double d18 = Math.abs(d7) < 0.9 ? 1.0 : 0.0;
        double d19 = d18 * d8 - 0.0 * d7;
        double d20 = 0.0 * d6 - d17 * d8;
        double d21 = d17 * d7 - d18 * d6;
        double d22 = Math.sqrt(d19 * d19 + d20 * d20 + d21 * d21);
        double d23 = d7 * (d21 /= d22) - d8 * (d20 /= d22);
        double d24 = d8 * (d19 /= d22) - d6 * d21;
        double d25 = d6 * d20 - d7 * d19;
        this.y += 72.25 * d11;
        this.z += 102.0 * d11;
        while (this.y >= 1.0 || this.z >= 1.0) {
            boolean bl;
            boolean bl2 = bl = this.z >= this.y;
            if (bl) {
                this.z -= 1.0;
            } else {
                this.y -= 1.0;
            }
            if (this.N == 288) continue;
            double d26 = this.I.nextDouble();
            double d27 = (bl ? 0.06 : 0.1) * d9 * Math.sqrt(this.I.nextDouble());
            double d28 = this.I.nextDouble() * Math.PI * 2.0;
            double d29 = Math.cos(d28);
            double d30 = Math.sin(d28);
            double d31 = ((bl ? 0.7224999999999999 : 0.6375) + this.I.nextDouble() * 0.255) * d10 * d9;
            double d32 = (bl ? 0.05 : 0.1) * d9 * this.I.nextDouble();
            int var61_35 = this.N++;
            this.J[var61_35] = bl;
            this.Z[var61_35] = this.p + (d3 - this.p) * d26 + (d19 * d29 + d23 * d30) * d27;
            this.H[var61_35] = this.d + (d4 - this.d) * d26 + (d20 * d29 + d24 * d30) * d27;
            this.bV[var61_35] = this.G + (d5 - this.G) * d26 + (d21 * d29 + d25 * d30) * d27;
            this.g[var61_35] = d6 * d31 + (d19 * d29 + d23 * d30) * d32 + this.W * 0.5;
            this.i[var61_35] = d7 * d31 + (d20 * d29 + d24 * d30) * d32 + this.X * 0.5;
            this.F[var61_35] = d8 * d31 + (d21 * d29 + d25 * d30) * d32 + this.L * 0.5;
            this.O[var61_35] = (float)(bl ? 0.7058823529411765 + this.I.nextDouble() * 0.29411764705882354 : 0.5294117647058824 + this.I.nextDouble() * 0.23529411764705885);
            this.f[var61_35] = (float)((1.0 - d26) * d11);
            this.v[var61_35] = (float)((bl ? 0.19 : 0.34) * d9 * (0.8 + this.I.nextDouble() * 0.4));
            this.t[var61_35] = (float)(this.I.nextDouble() * Math.PI * 2.0);
            this.V[var61_35] = (float)((this.I.nextDouble() - 0.5) * 3.0 * 0.85);
        }
        this.a = d2;
        this.p = d3;
        this.d = d4;
        this.G = d5;
    }

    private void v(int n2) {
        int n3 = --this.N;
        this.Z[n2] = this.Z[n3];
        this.H[n2] = this.H[n3];
        this.bV[n2] = this.bV[n3];
        this.g[n2] = this.g[n3];
        this.i[n2] = this.i[n3];
        this.F[n2] = this.F[n3];
        this.f[n2] = this.f[n3];
        this.O[n2] = this.O[n3];
        this.v[n2] = this.v[n3];
        this.t[n2] = this.t[n3];
        this.V[n2] = this.V[n3];
        this.J[n2] = this.J[n3];
    }

    public void m(m m10, boolean bl, int n2, int n3, double d2) {
        this.d(m10, bl, n2, n3, Headwear.HornStyle.FIERY.ember, d2);
    }

    public void d(m m10, boolean bl, int n2, int n3, int n4, double d2) {
        int n5 = ColorUtil.mix((int)n2, (int)n4, (double)0.45);
        int n6 = ColorUtil.mix((int)n3, (int)-1, (double)0.4);
        int n7 = ColorUtil.mix((int)n3, (int)n2, (double)0.55);
        for (int i2 = 0; i2 < this.N; ++i2) {
            int n8;
            double d3;
            double d4;
            if (this.J[i2] != bl) continue;
            double d5 = Math.clamp(this.f[i2] / this.O[i2], 0.0f, 1.0f);
            if (bl) {
                d4 = 1.0 - 0.65 * d5;
                d3 = wf.X(d5, 0.12) * (1.0 - wf.X(d5 - 0.35, 0.65)) * 0.55;
                n8 = d5 < 0.45 ? ColorUtil.mix((int)n6, (int)n3, (double)(d5 / 0.45)) : ColorUtil.mix((int)n3, (int)n7, (double)((d5 - 0.45) / 0.55));
            } else {
                d4 = d5 < 0.15 ? 0.55 + 0.45 * d5 / 0.15 : 1.0 - 0.7 * (d5 - 0.15) / 0.85;
                d3 = wf.X(d5, 0.14) * (1.0 - wf.X(d5 - 0.5, 0.5)) * 0.9;
                n8 = d5 < 0.5 ? n2 : ColorUtil.mix((int)n2, (int)n5, (double)((d5 - 0.5) / 0.5));
            }
            int n9 = (int)Math.round(Math.clamp(d3 * d2, 0.0, 1.0) * 255.0);
            if (n9 == 0) continue;
            m10.o(this.Z[i2], this.H[i2], this.bV[i2], (double)this.v[i2] * d4, bl ? 1.1 : 1.15, this.t[i2], n9 << 24 | n8 & 0xFFFFFF);
        }
    }

    static double X(double d2, double d3) {
        double d4 = Math.clamp(d2 / d3, 0.0, 1.0);
        return d4 * d4 * (3.0 - 2.0 * d4);
    }

    public static RenderLayer x(boolean bl) {
        wf.x();
        return bl ? com.blacklist.loader.features.render.wf.b.p : com.blacklist.loader.features.render.wf.b.a;
    }

    public static RenderLayer O() {
        wf.x();
        return com.blacklist.loader.features.render.wf.b.U;
    }

    private static void x() {
        if (com.blacklist.loader.features.render.wf.b.r != (long)PostEffects.resourceGeneration) {
            ShaderManager.check((RenderPipeline)com.blacklist.loader.features.render.wf.b.u);
            ShaderManager.check((RenderPipeline)com.blacklist.loader.features.render.wf.b.e);
            ShaderManager.check((RenderPipeline)com.blacklist.loader.features.render.wf.b.B);
            com.blacklist.loader.features.render.wf.b.r = PostEffects.resourceGeneration;
        }
    }

    @FunctionalInterface
    public static interface m {
        public void o(double var1, double var3, double var5, double var7, double var9, double var11, int var13);
    }

    private static final class b {
        static final Identifier n = Identifier.of("blacklist-client", "textures/particles/horn_fire.png");
        static final RenderPipeline u = com.blacklist.loader.features.render.wf.b.U("china_hat_fire_outer", BlendFunction.TRANSLUCENT);
        static final RenderPipeline e = com.blacklist.loader.features.render.wf.b.U("china_hat_fire", BlendFunction.LIGHTNING);
        static final RenderLayer a = RenderLayer.of("blacklist_china_hat_fire_outer", RenderSetup.builder(u).texture("Sampler0", n).build());
        static final RenderLayer p = RenderLayer.of("blacklist_china_hat_fire", RenderSetup.builder(e).texture("Sampler0", n).build());
        static final RenderPipeline B = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "china_hat_fire_depth")).withFragmentShader(Identifier.of("blacklist-client", "particle/sprite")).withShaderDefine("DEPTH_CUTOUT", 0.25f).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withColorWrite(false, false).withCull(false).build();
        static final RenderLayer U = RenderLayer.of("blacklist_china_hat_fire_depth", RenderSetup.builder(B).texture("Sampler0", n).build());
        private static long r = -1L;

        private b() {
        }

        private static RenderPipeline U(String string, BlendFunction blendFunction) {
            return RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", string)).withFragmentShader(Identifier.of("blacklist-client", "particle/sprite")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(blendFunction).withCull(false).build();
        }
    }
}

