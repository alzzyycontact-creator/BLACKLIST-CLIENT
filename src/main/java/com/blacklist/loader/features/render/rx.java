/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.Render3D
 *  org.joml.Quaternionf
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gr;
import com.blacklist.loader.features.render.h;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.wj;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public final class rx {
    public static final double S = 0.4;
    public static final double c = 0.35;
    public static final double I = 2.3;
    public static final double U = 2.6;
    public static final double N = 2.82;
    public static final double t = 3.25;
    public static final double g = 2.7;
    public static final double C = 5.3;
    public static final double G = 5.6;
    public static final double wl = 6.4;
    public static final int w3 = 1000;
    public static final int F = -67000;
    public static final double wS = -2.7;
    public static final double j = 1.45;
    public static final double o = 0.1;
    public static final double p = 3.95;
    public static final double wN = -2.35;
    public static final double D = -0.32;
    public static final double l = 0.6;
    public static final double wy = 3.3;
    public static final double u = 1.12;
    public static final double Y = 0.45;
    public static final double A = 1.9;
    public static final double W = 0.18;
    public static final int f = 48;
    public static final int R = 12;
    public static final int n = 16;
    public static final int wr = 7;
    public static final int z = 18;
    public static final double i = 1.35;
    public static final double v = 2.8;
    public static final double E = 1.05;
    public static final double m = 1.55;
    public static final String Z = "YOU JUST GOT RUG PULLED";
    public static final String b = "LOSER.";
    public static final double x = 2.75;
    public static final double wo = 2.24;
    public static final double B = 0.42;
    public static final double r = 0.32;
    public static final double w = 0.25;
    public static final double a = 0.93;
    public static final double J = 0.45;
    public static final double P = 0.7;
    public static final double V = 0.7;
    private static final int wL = -3549466;
    private static final int wX = -10656141;
    private static final int y = -6217428;
    private static final int O = -1920436;
    private static final int ww = -13242230;
    private static final int T = -50360;
    private final w3 X;
    private final double[] q = new double[49];
    private final double[] L = new double[49];
    private final double[] Q = new double[12];
    private final double[] wA = new double[12];
    private final double[] d = new double[16];
    private final double[] M = new double[16];
    private final double[] wM = new double[16];
    private final double[] K = new double[7];
    private final double[] h = new double[7];
    private final double[] k = new double[18];
    private final double[] H = new double[18];
    private final double[] s = new double[18];
    private double e = Double.NaN;
    private double wJ = Double.NaN;

    rx(w3 w32) {
        int n2;
        this.X = w32;
        double d2 = Math.exp(2.4) - 1.0;
        double[] dArray = new double[]{w32.o(15000) * Math.PI * 2.0, w32.o(15001) * Math.PI * 2.0, w32.o(15002) * Math.PI * 2.0};
        for (n2 = 0; n2 <= 48; ++n2) {
            double d3 = (double)n2 / 48.0;
            double d4 = (Math.exp(2.4 * d3) - 1.0) / d2;
            double d5 = Math.sin(d3 * Math.PI * 5.0 + dArray[0]) * 0.5 + Math.sin(d3 * Math.PI * 9.0 + dArray[1]) * 0.25 + Math.sin(d3 * Math.PI * 15.0 + dArray[2]) * 0.17;
            this.q[n2] = -2.35 + 2.0300000000000002 * d3;
            this.L[n2] = 0.6 + 2.6999999999999997 * d4 + d5 * 0.16 * Math.sin(Math.PI * d3);
        }
        for (n2 = 0; n2 < 12; ++n2) {
            this.Q[n2] = 0.03 + w32.o(15100 + n2) * 0.07;
            this.wA[n2] = 0.03 + w32.o(15200 + n2) * 0.07;
        }
        for (n2 = 0; n2 < 16; ++n2) {
            this.d[n2] = 0.7 + 1.5499999999999998 * (double)n2 / 15.0 + w32.o(15300 + n2) * 0.08;
            this.M[n2] = w32.o(15400 + n2) * 2.0 - 1.0;
            this.wM[n2] = w32.o(15500 + n2) * Math.PI * 2.0;
        }
        for (n2 = 0; n2 < 7; ++n2) {
            this.K[n2] = ((double)n2 + w32.o(15600 + n2) * 0.6) * Math.PI * 2.0 / 7.0;
            this.h[n2] = 0.9 + w32.o(15700 + n2) * 0.8;
        }
        for (n2 = 0; n2 < 18; ++n2) {
            this.k[n2] = w32.o(15800 + n2) * Math.PI * 2.0;
            this.H[n2] = 0.9 + w32.o(15900 + n2) * 1.4;
            this.s[n2] = 2.6 + w32.o(16000 + n2) * 2.4;
        }
    }

    public static double f(double d2) {
        return com.blacklist.loader.features.render.w3.N((d2 - 0.35) / 1.9499999999999997);
    }

    public static double S(double d2) {
        return com.blacklist.loader.features.render.w3.N(d2 / 0.4);
    }

    public static double B(double d2) {
        return com.blacklist.loader.features.render.w3.N((6.4 - d2) / 0.8000000000000007);
    }

    public static double i(double d2) {
        if (d2 < 2.6) {
            return 0.0;
        }
        if (d2 < 2.82) {
            double d3 = (d2 - 2.6) / 0.21999999999999975;
            return d3 * d3;
        }
        return 1.0 + Math.min(1.0, (d2 - 2.82) / 0.18);
    }

    public int v() {
        return 49;
    }

    public double V(int n2) {
        return this.q[n2];
    }

    public double k(int n2) {
        return this.L[n2];
    }

    public double[] U(double d2) {
        double d3 = rx.f(d2) * 48.0;
        int n2 = Math.min(47, (int)Math.floor(d3));
        double d4 = d3 - (double)n2;
        return new double[]{this.q[n2] + (this.q[n2 + 1] - this.q[n2]) * d4, this.L[n2] + (this.L[n2 + 1] - this.L[n2]) * d4};
    }

    public double q(double d2) {
        if (d2 < 2.6) {
            double d3 = this.U(d2)[1];
            return Math.round(1000.0 * Math.clamp((d3 - 0.6) / 2.6999999999999997, 0.0, 1.0));
        }
        double d4 = Math.clamp((d2 - 2.6) / 0.6499999999999999, 0.0, 1.0);
        double d5 = 1.0 - Math.pow(1.0 - d4, 3.0);
        return Math.round(1000.0 + -68000.0 * d5);
    }

    public static String R(double d2) {
        long l5 = Math.round(d2);
        return (l5 < 0L ? "-$" : "$") + String.format(Locale.ROOT, "%,d", Math.abs(l5));
    }

    public h.f i(Vec3d vec3d, double d2) {
        double d3 = 0.0d;
        double d4 = vec3d.x - this.X.P.x;
        double d5 = vec3d.z - this.X.P.z;
        double d6 = d4 * d4 + d5 * d5 < 1.0E-6 ? (Double.isNaN(this.e) ? this.X.u : this.e) : (d3 = Math.atan2(d4, d5));
        if (Double.isNaN(this.e) || Double.isNaN(this.wJ) || d2 < this.wJ) {
            this.e = d3;
        } else {
            double d7 = Math.IEEEremainder(d3 - this.e, Math.PI * 2);
            this.e += d7 * (1.0 - Math.exp(-Math.min(0.25, d2 - this.wJ) * 9.0));
        }
        this.wJ = d2;
        return rx.c(this.e);
    }

    public static h.f c(double d2) {
        double d3 = Math.sin(d2);
        double d4 = Math.cos(d2);
        return new h.f(new Vec3d(d4, 0.0, -d3), new Vec3d(0.0, 1.0, 0.0), new Vec3d(d3, 0.0, d4));
    }

    public Vec3d G(h.f f2, double d2, double d3) {
        Vec3d vec3d = this.X.P.subtract(f2.J().multiply(0.45));
        return vec3d.add(f2.I().multiply(d2)).add(0.0, d3, 0.0);
    }

    public Vec3d A(h.f f2, double d2) {
        double d3 = rx.i(d2);
        Vec3d vec3d = this.G(f2, -0.32, 3.3);
        Vec3d vec3d2 = this.X.P;
        Vec3d vec3d3 = this.X.P.add(0.0, -1.9, 0.0);
        return d3 <= 1.0 ? vec3d.lerp(vec3d2, d3) : vec3d2.lerp(vec3d3, d3 - 1.0);
    }

    private Vec3d b() {
        return new Vec3d(-Math.sin(this.X.u), 0.0, Math.cos(this.X.u));
    }

    private Vec3d s() {
        return new Vec3d(Math.cos(this.X.u), 0.0, Math.sin(this.X.u));
    }

    public static double u(double d2) {
        if (d2 < 2.6) {
            return 0.0;
        }
        double d3 = d2 - 2.6;
        return 11.0 * d3 * d3 + 0.4 * d3;
    }

    public static w3.n i(w3 w32, int n2, double d2) {
        double d3 = com.blacklist.loader.features.render.w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d4 = (24.0 - com.blacklist.loader.features.render.w3.V[n2][1]) / 16.0 * 0.9375;
        double d5 = com.blacklist.loader.features.render.w3.N((d2 - 0.35) / 0.5) * com.blacklist.loader.features.render.w3.N((2.6 - d2) / 0.15);
        double d6 = 0.035 * Math.abs(Math.sin((d2 - 0.35) * Math.PI * 2.6)) * d5;
        double d7 = d2 < 2.6 ? 0.0 : Math.pow(Math.min(1.0, (d2 - 2.6) / 0.32), 2.0);
        double d8 = 1.35 * d7;
        double d9 = 0.26 * com.blacklist.loader.features.render.w3.N((d2 - 0.35) / 0.5) + 0.7 * com.blacklist.loader.features.render.w3.N((d2 - 2.6) / 0.25);
        double d10 = n2 == 2 ? -d9 : (n2 == 3 ? d9 : 0.0);
        double d11 = 0.35 * com.blacklist.loader.features.render.w3.N((d2 - 2.6) / 0.3);
        double d12 = d2 < 2.82 ? 0.0 : Math.min(2.8, 6.5 * (d2 - 2.82) * (d2 - 2.82));
        double d13 = Math.cos(w32.u);
        double d14 = Math.sin(w32.u);
        double d15 = d4 * Math.sin(d8);
        Vec3d vec3d = w32.P.add(d3 * d13 + d15 * d14 - d11 * d14, d4 * Math.cos(d8) + d6 - d12, d3 * d14 - d15 * d13 + d11 * d13);
        double d16 = 1.0 - com.blacklist.loader.features.render.w3.N((d2 - 2.82 - 0.3) / 0.45);
        return new w3.n(vec3d, d8, 0.0, d10, 1.0, d16, 0.0, false);
    }

    public void Z(h.f f2, double d2, double d3, ToIntFunction<String> toIntFunction, List<gr.s> list) {
        Object object;
        double d4;
        double d5 = rx.S(d2) * rx.B(d2) * d3;
        if (d5 < 0.01) {
            return;
        }
        Quaternionf quaternionf = new Quaternionf().rotateY((float)Math.atan2(f2.J().x, f2.J().z));
        double d6 = com.blacklist.loader.features.render.w3.N((d2 - 2.6) / 0.12);
        for (int i2 = 0; i2 <= 2; ++i2) {
            d4 = 0.6 + 2.6999999999999997 * (double)i2 / 2.0;
            String string = i2 == 0 ? "$0" : (i2 == 1 ? "$500" : "$1K");
            rx.C(list, toIntFunction, string, this.G(f2, 1.2400000000000002, d4), f2, 0.26, ColorUtil.fade((int)-6641994, (double)(d5 * 0.75)), quaternionf, true);
        }
        double[] dArray = this.U(Math.min(d2, 2.6));
        d4 = d2 < 2.6 ? 0.0 : 0.045 * (1.0 - com.blacklist.loader.features.render.w3.N((d2 - 3.25) / 0.6));
        double d7 = d4 * Math.sin(d2 * 71.0);
        double d8 = d4 * Math.sin(d2 * 53.0 + 1.3);
        double d9 = 1.0 + 0.35 * com.blacklist.loader.features.render.w3.c(d2, 2.6, 3.1500000000000004) + 0.06 * d6;
        double d10 = com.blacklist.loader.features.render.w3.N((d2 - 0.35) / 0.2);
        Vec3d vec3d = this.G(f2, dArray[0] + d7, dArray[1] + 0.48 + d8);
        int n2 = ColorUtil.mix((int)-13242230, (int)-50360, (double)d6);
        rx.C(list, toIntFunction, rx.R(this.q(d2)), vec3d, f2, 0.62 * d9, ColorUtil.fade((int)n2, (double)(d5 * d10)), quaternionf, false);
        if (d2 >= 2.6) {
            object = "-" + String.format(Locale.ROOT, "%,d", Math.round((1000.0 - this.q(d2)) * 100.0 / 1000.0)) + "%";
            rx.C(list, toIntFunction, (String)object, this.G(f2, dArray[0] + d7, dArray[1] + 0.02 + d8), f2, 0.3, ColorUtil.fade((int)-50360, (double)(d5 * d6 * 0.9)), quaternionf, false);
        }
        if (d2 >= 2.7) {
            object = this.X.P.add(f2.J().multiply(0.25));
            double d11 = Math.clamp((d2 - 5.3) / 0.7, 0.0, 1.0);
            rx.T(list, Z, ((Vec3d)object).add(0.0, 2.75, 0.0), 0.42, -50360, (d2 - 2.7) / 0.93, d11, d2, d3, quaternionf);
            rx.T(list, b, ((Vec3d)object).add(0.0, 2.24, 0.0), 0.32, -854792, (d2 - 2.7 - 0.45) / 0.7, d11, d2, d3, quaternionf);
        }
    }

    private static void T(List<gr.s> list, String string, Vec3d vec3d, double d2, int n2, double d3, double d4, double d5, double d6, Quaternionf quaternionf) {
        if (d3 <= 0.0 || d4 >= 1.0 || d6 <= 0.004) {
            return;
        }
        gr.q q2 = new gr.q(3, Math.min(1.0, d3), d4, d5, 0);
        list.add(new gr.s(string, vec3d.x, vec3d.y, vec3d.z, d2 / 0.605, ColorUtil.fade((int)n2, (double)d6), quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w, true, q2));
    }

    private static void C(List<gr.s> list, ToIntFunction<String> toIntFunction, String string, Vec3d vec3d, h.f f2, double d2, int n2, Quaternionf quaternionf, boolean bl) {
        if (n2 >>> 24 == 0) {
            return;
        }
        double d3 = d2 / 0.605;
        Vec3d vec3d2 = vec3d.add(f2.J().multiply(0.01));
        if (bl) {
            vec3d2 = vec3d2.add(f2.I().multiply((double)toIntFunction.applyAsInt(string) * d2 / 32.0 * 0.5));
        }
        list.add(new gr.s(string, vec3d2.x, vec3d2.y, vec3d2.z, d3, n2, quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w, true));
    }

    public static void O(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3, boolean bl, h.f f2) {
        double d4;
        rx rx2 = w32.V();
        if (rx2 == null || f2 == null) {
            return;
        }
        double d5 = rx.S(d2);
        double d6 = d3 * d5 * (d4 = rx.B(d2));
        if (d6 <= 0.001) {
            return;
        }
        double d7 = com.blacklist.loader.features.render.w3.N((d2 - 2.6) / 0.6);
        int n4 = ColorUtil.mix((int)n2, (int)-10656141, (double)(d7 * 0.7));
        if (!bl) {
            render3D.blend(ParticleEmitter.Blend.ALPHA);
            rx2.u(render3D, f2, d6);
            rx2.X(render3D, f2, d2, n4, d6 * (1.0 - d7 * 0.6));
            rx2.B(render3D, f2, d2, n2, n3, d7, d6);
            rx2.E(render3D, d2, d3 * d4);
            rx2.o(render3D, d2, n3, d3 * d4);
            rx2.A(render3D, f2, d2, d3 * d4);
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        rx2.y(render3D, f2, d2, n4, d6 * (bl ? 0.8 : 1.0));
        rx2.H(render3D, f2, d2, n4, n3, d6);
        rx2.Y(render3D, f2, d2, n3, d6);
        rx2.i(render3D, d2, n3, d3 * d4);
    }

    private void H(Render3D render3D, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, int n2, int n3, int n4, int n5) {
        render3D.vertex(vec3d.x, vec3d.y, vec3d.z, n2);
        render3D.vertex(vec3d2.x, vec3d2.y, vec3d2.z, n3);
        render3D.vertex(vec3d3.x, vec3d3.y, vec3d3.z, n4);
        render3D.vertex(vec3d4.x, vec3d4.y, vec3d4.z, n5);
    }

    private void T(Render3D render3D, h.f f2, double d2, double d3, double d4, double d5, int n2, int n3) {
        this.H(render3D, this.G(f2, d2, d3), this.G(f2, d4, d3), this.G(f2, d4, d5), this.G(f2, d2, d5), n2, n2, n3, n3);
    }

    private void Z(Render3D render3D, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, int n2) {
        Vec3d vec3d5 = vec3d2.subtract(vec3d).crossProduct(vec3d3.subtract(vec3d));
        if (vec3d5.y >= 0.0) {
            this.H(render3D, vec3d, vec3d2, vec3d3, vec3d4, n2, n2, n2, n2);
        } else {
            this.H(render3D, vec3d4, vec3d3, vec3d2, vec3d, n2, n2, n2, n2);
        }
    }

    private void u(Render3D render3D, h.f f2, double d2) {
        double d3;
        int n2;
        double d4 = com.blacklist.loader.features.render.w3.N((d2 - 0.3) / 0.7);
        int n3 = ColorUtil.fade((int)-3549466, (double)(d2 * 0.075 * d4));
        for (n2 = 0; n2 <= 4; ++n2) {
            d3 = 0.6 + 2.6999999999999997 * (double)n2 / 4.0;
            render3D.ribbon(this.G(f2, -2.58, d3), this.G(f2, 1.08, d3), 0.012, n3, n3);
        }
        for (n2 = 0; n2 <= 5; ++n2) {
            d3 = -2.35 + 3.47 * (double)n2 / 5.0;
            render3D.ribbon(this.G(f2, d3, 0.2), this.G(f2, d3, 3.5), 0.012, n3, n3);
        }
        n2 = ColorUtil.fade((int)-3549466, (double)(d2 * 0.22 * d4));
        render3D.ribbon(this.G(f2, 1.12, 0.2), this.G(f2, 1.12, 3.5), 0.016, n2, n2);
    }

    private void X(Render3D render3D, h.f f2, double d2, int n2, double d3) {
        if (d2 < 0.35 || d3 <= 0.001) {
            return;
        }
        double d4 = rx.f(d2) * 48.0;
        int n3 = ColorUtil.fade((int)n2, (double)(d3 * 0.3));
        int n4 = ColorUtil.fade((int)n2, (double)0.0);
        double d5 = 0.16;
        for (int i2 = 0; i2 < 48 && (double)i2 < d4; ++i2) {
            double d6 = Math.min(1.0, d4 - (double)i2);
            double d7 = this.q[i2] + (this.q[i2 + 1] - this.q[i2]) * d6;
            double d8 = this.L[i2] + (this.L[i2 + 1] - this.L[i2]) * d6;
            this.H(render3D, this.G(f2, this.q[i2], d5), this.G(f2, d7, d5), this.G(f2, d7, d8), this.G(f2, this.q[i2], this.L[i2]), n4, n4, n3, n3);
        }
    }

    private void B(Render3D render3D, h.f f2, double d2, int n2, int n3, double d3, double d4) {
        int n4;
        if (d2 < 0.35) {
            return;
        }
        double d5 = rx.f(d2) * 48.0;
        int n5 = 4;
        double d6 = 0.1691666666666667;
        double d7 = d6 * 0.62;
        for (int i2 = 0; i2 < 12 && !(d5 <= (double)(n4 = i2 * n5)); ++i2) {
            int n6 = Math.min((i2 + 1) * n5, 48);
            double d8 = Math.min(d5, (double)n6);
            double d9 = this.L[n4];
            double d10 = this.H(d8);
            double d11 = Math.max(d9, d10);
            double d12 = Math.min(d9, d10);
            int n7 = n4 + 1;
            while ((double)n7 < d8) {
                d11 = Math.max(d11, this.L[n7]);
                d12 = Math.min(d12, this.L[n7]);
                ++n7;
            }
            n7 = d5 < (double)n6 ? 1 : 0;
            double d13 = n7 != 0 ? 1.0 : com.blacklist.loader.features.render.w3.N((d5 - (double)n6) / 2.0 + 0.5);
            d11 += this.Q[i2] * d13;
            d12 -= this.wA[i2] * d13;
            double d14 = -2.35 + d6 * ((double)i2 + 0.5);
            boolean bl = d10 >= d9;
            int n8 = ColorUtil.mix((int)(bl ? n2 : n3), (int)-10656141, (double)(d3 * 0.65));
            double d15 = d4 * (0.55 + 0.2 * (1.0 - d3));
            int n9 = ColorUtil.fade((int)n8, (double)(d15 * 0.8));
            render3D.ribbon(this.G(f2, d14, d12), this.G(f2, d14, d11), 0.018, n9, n9);
            double d16 = Math.min(d9, d10);
            double d17 = Math.max(Math.max(d9, d10), d16 + 0.02);
            int n10 = ColorUtil.fade((int)n8, (double)d15);
            this.T(render3D, f2, d14 - d7 * 0.5, d16, d14 + d7 * 0.5, d17, n10, n10);
        }
    }

    private double H(double d2) {
        int n2 = Math.min(47, (int)Math.floor(d2));
        return this.L[n2] + (this.L[n2 + 1] - this.L[n2]) * (d2 - (double)n2);
    }

    private void y(Render3D render3D, h.f f2, double d2, int n2, double d3) {
        if (d2 < 0.35 || d3 <= 0.001) {
            return;
        }
        double d4 = rx.f(d2) * 48.0;
        Vec3d vec3d = this.G(f2, this.q[0], this.L[0]);
        for (int i2 = 0; i2 < 48 && (double)i2 < d4; ++i2) {
            double d5 = Math.min(1.0, d4 - (double)i2);
            Vec3d vec3d2 = this.G(f2, this.q[i2] + (this.q[i2 + 1] - this.q[i2]) * d5, this.L[i2] + (this.L[i2 + 1] - this.L[i2]) * d5);
            wj.F(render3D, vec3d, vec3d2, 0.055, n2, n2, d3);
            vec3d = vec3d2;
        }
        double[] dArray = this.U(d2);
        Vec3d vec3d3 = this.G(f2, dArray[0], dArray[1]);
        double d6 = 0.5 + 0.5 * Math.sin(d2 * 9.0);
        double d7 = d2 < 2.6 ? 1.0 : 1.0 - com.blacklist.loader.features.render.w3.N((d2 - 2.6) / 0.2);
        render3D.sprite(vec3d3.x, vec3d3.y, vec3d3.z, 0.07 + d6 * 0.03, d2, ColorUtil.fade((int)-1, (double)(d3 * d7)));
        render3D.sprite(vec3d3.x, vec3d3.y, vec3d3.z, 0.16 + d6 * 0.05, -d2, ColorUtil.fade((int)n2, (double)(d3 * 0.55 * d7)));
    }

    private void H(Render3D render3D, h.f f2, double d2, int n2, int n3, double d3) {
        double d4;
        double var11_10;
        if (d2 < 0.35) {
            return;
        }
        if (d2 < 2.6) {
            double[] dArray = this.U(d2);
            d4 = dArray[1];
            var11_10 = dArray[0];
        } else {
            d4 = Math.max(0.18, 3.3 * (1.0 - Math.min(1.0, rx.i(d2))));
            var11_10 = -0.22;
        }
        int n4 = ColorUtil.fade((int)(d2 < 2.6 ? n2 : n3), (double)(d3 * 0.45 * com.blacklist.loader.features.render.w3.N((d2 - 0.35) / 0.3)));
        double d5 = 0.11;
        double d6 = 0.07;
        for (double d7 = var11_10 + 0.1; d7 < 1.1; d7 += d5 + d6) {
            render3D.ribbon(this.G(f2, d7, d4), this.G(f2, Math.min(1.1, d7 + d5), d4), 0.014, n4, n4);
        }
    }

    private void Y(Render3D render3D, h.f f2, double d2, int n2, double d3) {
        if (d2 < 2.6) {
            return;
        }
        double d4 = rx.i(d2);
        Vec3d vec3d = this.G(f2, -0.32, 3.3);
        Vec3d vec3d2 = this.A(f2, d2);
        if (d4 <= 1.0) {
            wj.F(render3D, vec3d, vec3d2, 0.085, n2, n2, d3);
        } else {
            wj.F(render3D, vec3d, this.X.P, 0.085, n2, n2, d3);
            wj.F(render3D, this.X.P, vec3d2, 0.085, n2, n2, d3);
        }
        double d5 = -0.15083333333333332;
        double d6 = 0.0609;
        double d7 = Math.max(0.12000000000000001, 3.3 * (1.0 - Math.min(1.0, d4)));
        this.T(render3D, f2, d5 - d6, d7, d5 + d6, 3.3, ColorUtil.fade((int)n2, (double)(d3 * 0.55)), ColorUtil.fade((int)n2, (double)(d3 * 0.8)));
        if (d4 < 1.0) {
            render3D.sprite(vec3d2.x, vec3d2.y, vec3d2.z, 0.14, d2 * 3.0, ColorUtil.fade((int)-1, (double)d3));
        }
    }

    private void i(Render3D render3D, double d2, int n2, double d3) {
        double d4 = d2 - 2.82;
        if (d4 < 0.0) {
            return;
        }
        Vec3d vec3d = this.X.P.add(0.0, 0.03, 0.0);
        double d5 = com.blacklist.loader.features.render.w3.c(d4, 0.0, 0.8) * d3;
        wj.D(render3D, vec3d, 0.15 + d4 * 3.4, 0.07, n2, d5);
        wj.D(render3D, vec3d.add(0.0, 0.005, 0.0), 0.1 + d4 * 2.2, 0.02, -1, d5 * 0.6);
        double d6 = com.blacklist.loader.features.render.w3.N(d4 / 0.12) * (1.0 - com.blacklist.loader.features.render.w3.N((d2 - 5.6 + 0.4) / 0.8)) * d3;
        wj.D(render3D, vec3d, 0.42 + 0.03 * Math.sin(d2 * 6.0), 0.05, n2, d6 * 0.5);
        double d7 = com.blacklist.loader.features.render.w3.N(d4 / 0.35);
        for (int i2 = 0; i2 < 7; ++i2) {
            double d8 = this.K[i2];
            double d9 = this.h[i2] * d7;
            Vec3d vec3d2 = vec3d;
            for (int i3 = 1; i3 <= 4; ++i3) {
                double d10 = (double)i3 / 4.0;
                double d11 = (this.X.o(16200 + i2 * 8 + i3) - 0.5) * 0.5 * d10;
                Vec3d vec3d3 = vec3d.add(Math.cos(d8 + d11) * d9 * d10, 0.0, Math.sin(d8 + d11) * d9 * d10);
                wj.F(render3D, vec3d2, vec3d3, 0.05 * (1.2 - d10), n2, n2, d6 * 0.85);
                vec3d2 = vec3d3;
            }
        }
        wj.D(render3D, this.X, d4, vec3d.add(0.0, 0.1, 0.0), n2, -11566, 34, 2.1, d3);
    }

    private void o(Render3D render3D, double d2, int n2, double d3) {
        double d4 = d2 - 2.82;
        if (d4 < 0.0 || d4 > 1.6) {
            return;
        }
        for (int i2 = 0; i2 < 18; ++i2) {
            double d5 = this.H[i2];
            double d6 = this.k[i2];
            double d7 = this.s[i2] * d4 - 4.9 * d4 * d4;
            double d8 = d7 < 0.0 ? 0.0 : 1.0;
            double d9 = d5 * d4;
            double d10 = d3 * com.blacklist.loader.features.render.w3.N((1.6 - d4) / 0.4) * d8;
            if (d10 <= 0.002) continue;
            Vec3d vec3d = this.X.P.add(Math.cos(d6) * d9, Math.max(0.0, d7) + 0.04, Math.sin(d6) * d9);
            int n3 = ColorUtil.fade((int)ColorUtil.mix((int)-14016476, (int)n2, (double)(this.X.o(16300 + i2) * 0.35)), (double)d10);
            render3D.shard(vec3d.x, vec3d.y, vec3d.z, 0.06 + this.X.o(16400 + i2) * 0.05, d6 + d4 * 7.0, d4 * 9.0, d4 * 5.0, n3);
        }
    }

    private void A(Render3D render3D, h.f f2, double d2, double d3) {
        Vec3d vec3d = this.X.P.add(0.0, -0.4, 0.0);
        for (int i2 = 0; i2 < 16; ++i2) {
            double d4 = d2 - this.d[i2];
            if (d4 < 0.0) continue;
            double[] dArray = this.U(this.d[i2]);
            Vec3d vec3d2 = this.G(f2, dArray[0], dArray[1]).add(f2.J().multiply(0.2));
            double d5 = Math.min(d4, Math.max(0.0, 2.6 - this.d[i2]));
            Vec3d vec3d3 = vec3d2.add(f2.I().multiply(this.M[i2] * 0.35 * d5)).add(0.0, 0.45 * d5, 0.0).add(f2.J().multiply(0.25 * d5));
            double d6 = d2 < 2.6 ? 0.0 : com.blacklist.loader.features.render.w3.N((d2 - 2.6 - (double)i2 * 0.012) / 0.5);
            Vec3d vec3d4 = vec3d3.lerp(vec3d, d6 * d6);
            double d7 = d3 * com.blacklist.loader.features.render.w3.N(d4 / 0.2) * (1.0 - com.blacklist.loader.features.render.w3.N((d6 - 0.75) / 0.25));
            if (d7 <= 0.002) continue;
            double d8 = this.wM[i2] + d4 * 2.4 + d6 * 8.0;
            render3D.cash(vec3d4.x, vec3d4.y, vec3d4.z, 0.17 * (1.0 - d6 * 0.5), d8, 0.4 * Math.sin(d4 * 3.0 + (double)i2), 0.3 * Math.cos(d4 * 2.3 + (double)i2), Math.sin(d4 * 6.0 + (double)i2) * 0.6, ColorUtil.fade((int)-1, (double)d7));
        }
    }

    private void E(Render3D render3D, double d2, double d3) {
        double d4;
        double d5 = com.blacklist.loader.features.render.w3.N(d2 / 0.5);
        double d6 = d3 * d5 * (d4 = 1.0 - com.blacklist.loader.features.render.w3.N((d2 - 2.6 - 0.25) / 0.3));
        if (d6 <= 0.002) {
            return;
        }
        Vec3d vec3d = this.b();
        Vec3d vec3d2 = this.s();
        double d7 = rx.u(d2);
        double d8 = d2 < 2.6 ? 0.0 : 0.5 * Math.sin(Math.min(1.0, (d2 - 2.6) / 0.45) * Math.PI);
        double d9 = -0.775 + d7;
        double d10 = d9 + 1.55 * d5;
        Vec3d vec3d3 = this.X.P.add(0.0, 0.012, 0.0);
        double[] dArray = new double[]{d9, d10};
        double[] dArray2 = new double[]{d8, d8 * 0.35};
        int n2 = ColorUtil.fade((int)ColorUtil.mix((int)-6217428, (int)-16777216, (double)0.2), (double)d6);
        this.X(render3D, vec3d3, vec3d, vec3d2, dArray, dArray2, 0.525, ColorUtil.fade((int)-1920436, (double)d6));
        this.X(render3D, vec3d3.add(0.0, 0.002, 0.0), vec3d, vec3d2, new double[]{dArray[0] + 0.09, dArray[1] - 0.09}, dArray2, 0.43500000000000005, n2);
        this.X(render3D, vec3d3.add(0.0, 0.004, 0.0), vec3d, vec3d2, new double[]{dArray[0] + 0.15, dArray[1] - 0.15}, dArray2, 0.375, ColorUtil.fade((int)-6217428, (double)d6));
        double d11 = (dArray[0] + dArray[1]) * 0.5;
        double d12 = 0.22 * d5;
        double d13 = (dArray2[0] + dArray2[1]) * 0.5;
        Vec3d vec3d4 = vec3d3.add(0.0, 0.006 + d13, 0.0).add(vec3d.multiply(d11));
        this.Z(render3D, vec3d4.add(vec3d.multiply(d12)), vec3d4.add(vec3d2.multiply(d12 * 0.7)), vec3d4.add(vec3d.multiply(-d12)), vec3d4.add(vec3d2.multiply(-d12 * 0.7)), ColorUtil.fade((int)-1920436, (double)d6));
        int n3 = ColorUtil.fade((int)-792892, (double)(d6 * 0.9));
        for (int i2 = 0; i2 < 2; ++i2) {
            double d14 = dArray[i2];
            double d15 = i2 == 0 ? -1.0 : 1.0;
            for (int i3 = 0; i3 < 9; ++i3) {
                double d16 = ((double)i3 / 8.0 - 0.5) * 0.93;
                Vec3d vec3d5 = vec3d3.add(0.0, dArray2[i2] + 0.008, 0.0).add(vec3d.multiply(d14)).add(vec3d2.multiply(d16));
                render3D.ribbon(vec3d5, vec3d5.add(vec3d.multiply(d15 * 0.1)), 0.018, n3, ColorUtil.fade((int)n3, (double)0.0));
            }
        }
    }

    private void X(Render3D render3D, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, double[] dArray, double[] dArray2, double d2, int n2) {
        if (dArray[1] - dArray[0] <= 0.001) {
            return;
        }
        Vec3d vec3d4 = vec3d.add(vec3d2.multiply(dArray[0])).add(0.0, dArray2[0], 0.0);
        Vec3d vec3d5 = vec3d.add(vec3d2.multiply(dArray[1])).add(0.0, dArray2[1], 0.0);
        this.Z(render3D, vec3d4.add(vec3d3.multiply(-d2)), vec3d4.add(vec3d3.multiply(d2)), vec3d5.add(vec3d3.multiply(d2)), vec3d5.add(vec3d3.multiply(-d2)), n2);
    }
}

