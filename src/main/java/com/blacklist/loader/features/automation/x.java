/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.GlideModel
 *  com.blacklist.bot.GlideModel$Body
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.GlideModel;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.MathHelper;

public final class x {
    public static final double A = 45.0;
    public static final double e = 14.0;
    public static final double q = 0.095;
    public static final int f = 60;
    public static final int d = 90;
    public static final float T = 12.0f;
    public static final float H = 9.0f;
    private static final float[] t = new float[]{0.0f, -12.0f, 12.0f};
    private static final float[] i = new float[]{-30.0f, 30.0f, -55.0f, 55.0f, -90.0f, 90.0f, -140.0f, 140.0f};
    private static final float[] K = new float[]{-62.0f, -46.0f, -33.0f, -23.0f, -15.0f, -9.0f, -4.0f, 1.0f, 6.0f, 12.0f, 19.0f, 27.0f, 36.0f};
    private static final float[] n = new float[]{0.0f, -18.0f, 18.0f, -36.0f, 36.0f, -60.0f, 60.0f, -90.0f, 90.0f};
    private static final float[] u = new float[]{-28.0f, -18.0f, -10.0f, -4.0f, 0.0f, 4.0f, 8.0f, 12.0f, 16.0f, 21.0f, 27.0f, 34.0f};
    private static final float[] Z = new float[]{-4.0f, 0.0f, 4.0f, 8.0f, 12.0f, 16.0f};
    private static final float[] Y = new float[]{-28.0f, -18.0f};
    private static final int[] k = new int[]{10, 25, 45};
    private final GlideModel.Body S = new GlideModel.Body();
    private double w = Double.NEGATIVE_INFINITY;
    private int Q;

    public double H() {
        return this.w;
    }

    public int y() {
        return this.Q;
    }

    public j h(m m10, GlideModel.Body body, int n2, boolean bl, l l5) {
        this.Q = 0;
        float f2 = GlideModel.yawToward((double)body.x, (double)body.z, (double)l5.e, (double)l5.F);
        float f3 = body.yaw + MathHelper.wrapDegrees(f2 - body.yaw);
        this.w = this.s(m10, body.x, body.z, f2, l5) + l5.c + 4.0;
        j j2 = this.F(m10, body, n2, bl, l5, f3, t, false, null);
        if (x.u(j2, l5, body)) {
            j2 = this.F(m10, body, n2, bl, l5, f3, i, true, j2);
        }
        return j2;
    }

    private j F(m m10, GlideModel.Body body, int n2, boolean bl, l l5, float f2, float[] fArray, boolean bl2, j j2) {
        boolean bl3 = bl && l5.H && n2 <= 0;
        for (float f3 : fArray) {
            for (float f4 : K) {
                for (int i2 = 0; i2 < (bl3 ? 2 : 1); ++i2) {
                    j j3 = this.M(m10, body, n2, i2 == 1, l5, f2 + f3, f4, bl2);
                    double d2 = j3.k() + (double)Math.abs(f3) * 0.08;
                    if (j2 != null && !(d2 < j2.k())) continue;
                    j2 = new j(j3.Z(), j3.J(), j3.T(), d2, j3.E(), j3.F(), j3.x(), j3.I(), bl2);
                }
            }
        }
        return j2;
    }

    public static boolean u(j j2, l l5, GlideModel.Body body) {
        double d2 = l5.o(l5.B(body.x, body.z));
        return j2.E() || j2.F() < d2 * 0.6 || j2.k() > 400.0 || j2.I() < 0.45 && j2.F() < 40.0;
    }

    public j M(m m10, GlideModel.Body body, int n2, boolean bl, l l5, float f2, float f3, boolean bl2) {
        double d2;
        GlideModel.Body body2 = this.S.copy(body);
        int n3 = bl ? GlideModel.boostTicks((int)l5.C) : Math.max(0, n2);
        double d3 = l5.B(body2.x, body2.z);
        double d4 = Double.MAX_VALUE;
        double d5 = 0.0;
        double d6 = 0.0;
        double d7 = 0.0;
        double d8 = 0.0;
        double d9 = 0.0;
        double d10 = 0.0;
        int n4 = -1;
        for (int i2 = 0; i2 < 60; ++i2) {
            double d11;
            body2.yaw = GlideModel.approach((float)body2.yaw, (float)f2, (float)12.0f);
            body2.pitch = MathHelper.clamp(GlideModel.approach((float)body2.pitch, (float)f3, (float)9.0f), -90.0f, 90.0f);
            GlideModel.glide((GlideModel.Body)body2, (double)l5.u);
            GlideModel.move((GlideModel.Body)body2);
            if (n3 > 0) {
                GlideModel.boost((GlideModel.Body)body2);
                --n3;
            }
            double d12 = l5.B(body2.x, body2.z);
            double d13 = body2.y - (double)this.j(m10, body2.x, body2.z, l5);
            if (d13 < 0.05) {
                n4 = i2;
                break;
            }
            if (d13 < 24.0 && i2 > 0 && body2.y - body2.vy * 0.5 - (double)this.j(m10, body2.x - body2.vx * 0.5, body2.z - body2.vz * 0.5, l5) < 0.05) {
                n4 = i2;
                break;
            }
            d4 = Math.min(d4, d13);
            double d14 = Math.max(Math.max(l5.o(d12), body2.speed() * 5.0), -body2.vy * 25.0);
            if (d13 < d14) {
                d11 = d14 - d13;
                d5 += d11 * d11 * 0.5 + d11 * 2.0;
            }
            if (body2.vy < -0.5) {
                d8 += (-body2.vy - 0.5) * 25.0;
            }
            if (d13 < 8.0 && body2.vy < -0.5) {
                d9 += (-body2.vy - 0.5) * 30.0;
            }
            if (body2.y < l5.U) {
                d10 += (l5.U - body2.y) * 4.0;
            }
            d11 = i2 < 20 ? 0.4 : 1.0;
            d6 += Math.abs(this.o(l5, body2.y, d12)) * d11;
            d7 += d11;
        }
        double d15 = l5.B(body2.x, body2.z);
        double d16 = body2.speed();
        double d17 = d3 - d15;
        if (n4 >= 0) {
            d2 = 1000000 + (60 - n4) * 1000;
        } else {
            double d18 = this.o(l5, body2.y, d15);
            d2 = (d18 < 0.0 ? -d18 * (l5.L() ? 4.0 : 2.2) : d18 * (l5.L() ? 1.6 : 0.6)) + d6 / Math.max(1.0E-6, d7) * 0.4 - d17 * (l5.L() ? 0.35 : 1.0) - (l5.L() ? 0.0 : (this.X(l5, body2.y, d15) - this.X(l5, body.y, d3) + x.M(d16) - x.M(body.speed())) * 9.0) + d5 / 60.0 * 10.0 + d10 / 60.0 + d9 + d8 / 60.0 * 10.0 + (bl ? l5.O : 0.0);
            if (d16 < 0.55) {
                d2 += (0.55 - d16) * 60.0;
            }
            if (l5.L() && d15 < 120.0 && d16 > l5.j) {
                d2 += (d16 - l5.j) * 40.0;
            }
            double d19 = Math.atan2(-body2.vx, body2.vz);
            double d20 = Math.atan2(-(l5.e - body2.x), l5.F - body2.z);
            if (d15 > 8.0) {
                d2 += Math.abs(MathHelper.wrapDegrees(Math.toDegrees(d19 - d20))) * 0.06;
            }
        }
        return new j(f2, f3, bl, d2, n4 >= 0, n4 >= 0 ? -1.0 : d4, body2.y, d16, bl2);
    }

    public double M(l l5, double d2) {
        double d3 = l5.X(d2);
        double d4 = d3 - (double)(l5.L() ? 6 : 45);
        if (!l5.L() || d2 >= 67.5) {
            d4 = Math.max(d4, Math.min(this.w, d3 + 400.0));
        }
        return d4;
    }

    public double z(l l5, double d2) {
        return Math.max(l5.X(d2) + (double)(l5.L() ? 6 : 15), this.M(l5, d2) + 10.0);
    }

    public double o(l l5, double d2, double d3) {
        double d4 = this.M(l5, d3);
        double d5 = this.z(l5, d3);
        return d2 < d4 ? d2 - d4 : (d2 > d5 ? d2 - d5 : 0.0);
    }

    private double X(l l5, double d2, double d3) {
        return Math.min(d2, this.z(l5, d3));
    }

    public static double M(double d2) {
        return d2 * d2 / 0.16 * 0.8;
    }

    public int j(m m10, double d2, double d3, l l5) {
        int n2 = Integer.MIN_VALUE;
        boolean bl = false;
        for (int i2 = MathHelper.floor(d2 - 0.3); i2 <= MathHelper.floor(d2 + 0.3); ++i2) {
            for (int i3 = MathHelper.floor(d3 - 0.3); i3 <= MathHelper.floor(d3 + 0.3); ++i3) {
                int n3 = m10.T(i2, i3);
                ++this.Q;
                if (n3 == Integer.MIN_VALUE) {
                    bl = true;
                    continue;
                }
                n2 = Math.max(n2, n3);
            }
        }
        if (bl) {
            n2 = Math.max(n2, (int)Math.ceil(l5.W - l5.c));
        }
        return n2 == Integer.MIN_VALUE ? -100000 : n2;
    }

    public double s(m m10, double d2, double d3, float f2, l l5) {
        double d4 = l5.B(d2, d3);
        double d5 = Math.min(320.0, l5.L() ? Math.max(0.0, d4 - 27.0) : d4 + 24.0);
        double d6 = GlideModel.lookX((float)f2, (float)0.0f);
        double d7 = GlideModel.lookZ((float)f2, (float)0.0f);
        double d8 = Double.NEGATIVE_INFINITY;
        for (double d9 = 0.0; d9 <= d5; d9 += 4.0) {
            for (int i2 = -8; i2 <= 8; i2 += 8) {
                int n2 = m10.T(MathHelper.floor(d2 + d6 * d9 - d7 * (double)i2), MathHelper.floor(d3 + d7 * d9 + d6 * (double)i2));
                ++this.Q;
                if (n2 == Integer.MIN_VALUE) {
                    if (!(d9 <= 200.0)) continue;
                    d8 = Math.max(d8, l5.W - l5.c);
                    continue;
                }
                d8 = Math.max(d8, (double)n2);
            }
        }
        return d8 == Double.NEGATIVE_INFINITY ? -100000.0 : d8;
    }

    public v q(m m10, g g10, GlideModel.Body body, double d2, double d3, double d4, int n2, double d5) {
        double d6 = Math.hypot(d2 - body.x, d4 - body.z);
        float f2 = d6 > 2.5 ? body.yaw + MathHelper.wrapDegrees(GlideModel.yawToward((double)body.x, (double)body.z, (double)d2, (double)d4) - body.yaw) : body.yaw;
        double d7 = Double.MAX_VALUE;
        float f3 = f2;
        float f4 = 0.0f;
        boolean bl = false;
        for (float f5 : n) {
            for (float f6 : u) {
                double[] objectArray = this.x(m10, g10, body, f2 + f5, f6, -1, f6, d2, d3, d4, n2, d5);
                double d8 = objectArray[0] + (double)Math.abs(f5) * 0.15;
                if (!(d8 < d7)) continue;
                d7 = d8;
                f3 = f2 + f5;
                f4 = f6;
                bl = objectArray[1] > 0.0;
            }
        }
        if (d6 > 8.0 && (!bl || d7 >= 40.0)) {
            for (float f5 : t) {
                for (float f6 : Z) {
                    for (int n3 : k) {
                        for (float f7 : Y) {
                            double[] dArray = this.x(m10, g10, body, f2 + f5 * 1.5f, f6, n3, f7, d2, d3, d4, n2, d5);
                            double d9 = dArray[0] + (double)Math.abs(f5 * 1.5f) * 0.15 + 2.0;
                            if (!(d9 < d7)) continue;
                            d7 = d9;
                            f3 = f2 + f5 * 1.5f;
                            f4 = f6;
                            bl = dArray[1] > 0.0;
                        }
                    }
                }
            }
        }
        return new v(f3, f4, d7, bl);
    }

    public double[] x(m m10, g g10, GlideModel.Body body, float f2, float f3, int n2, float f4, double d2, double d3, double d4, int n3, double d5) {
        GlideModel.Body body2 = this.S.copy(body);
        int n4 = Math.max(0, n3);
        double d6 = 0.0;
        double d7 = d2 - body2.x;
        double d8 = d4 - body2.z;
        double d9 = Math.hypot(d7, d8);
        double d10 = d9 > 0.001 ? d7 / d9 : 0.0;
        double d11 = d9 > 0.001 ? d8 / d9 : 0.0;
        for (int i2 = 0; i2 < 90; ++i2) {
            int n5;
            body2.yaw = GlideModel.approach((float)body2.yaw, (float)f2, (float)20.0f);
            body2.pitch = MathHelper.clamp(GlideModel.approach((float)body2.pitch, (float)(n2 >= 0 && i2 >= n2 ? f4 : f3), (float)13.0f), -90.0f, 90.0f);
            double d12 = body2.speed();
            GlideModel.glide((GlideModel.Body)body2, (double)d5);
            double d13 = body2.x + body2.vx;
            double d14 = body2.z + body2.vz;
            double d15 = body2.y + body2.vy;
            int n6 = this.L(m10, d13, d14);
            if (n6 != Integer.MIN_VALUE && (double)n6 > body2.y + 0.6) {
                double d16 = d12 * 10.0 - 3.0;
                if (d16 > 0.0) {
                    return new double[]{1000.0 + d16 * 60.0, 0.0};
                }
                d6 += 12.0;
                body2.vz = 0.0;
                body2.vx = 0.0;
                d13 = body2.x;
                d14 = body2.z;
            }
            if ((n5 = this.L(m10, d13, d14)) != Integer.MIN_VALUE && d15 <= (double)n5) {
                double d17 = body2.vy;
                body2.x = d13;
                body2.z = d14;
                body2.y = n5;
                if (d17 > 0.0) {
                    return new double[]{600 + i2, 0.0};
                }
                int n7 = MathHelper.floor(body2.x);
                int n8 = MathHelper.floor(body2.z);
                double d18 = Math.hypot(body2.x - d2, body2.z - d4);
                if (g10 != null && !g10.P(n7, n5, n8)) {
                    return new double[]{850.0 + d18, 0.0};
                }
                boolean bl = Math.abs(body2.y - d3) < 1.2 && d18 < 7.0;
                double d19 = this.i(m10, body2.x, body2.y, body2.z, body2.vx, body2.vz);
                double d20 = (double)(bl ? 0 : 150) + d19 + d18 * 0.6 + body2.speed() * 7.0 + Math.max(0.0, -d17 - 0.5) * 45.0 + d6;
                return new double[]{d20, bl && d19 == 0.0 ? 1.0 : 0.0};
            }
            body2.x = d13;
            body2.y = d15;
            body2.z = d14;
            if (n4 > 0) {
                GlideModel.boost((GlideModel.Body)body2);
                --n4;
            }
            if (!(body2.y < d3 - 6.0)) continue;
            return new double[]{800.0, 0.0};
        }
        double d21 = Math.hypot(body2.x - d2, body2.z - d4);
        double d22 = body2.y - d3;
        double d23 = Math.max(0.0, -((d2 - body2.x) * d10 + (d4 - body2.z) * d11));
        return new double[]{Math.min(280.0, 120.0 + Math.abs(d22 - d21 * 0.22) * 4.0 + d21 * 0.4 + Math.max(0.0, body2.speed() - 1.15) * 25.0 + d23 * 1.5 + d6), 0.0};
    }

    private int L(m m10, double d2, double d3) {
        ++this.Q;
        return m10.T(MathHelper.floor(d2), MathHelper.floor(d3));
    }

    public double i(m m10, double d2, double d3, double d4, double d5, double d6) {
        for (int i2 = 0; i2 < 14; ++i2) {
            int n2 = this.L(m10, d2 += d5, d4 += d6);
            if (n2 == Integer.MIN_VALUE || d3 - (double)n2 > 1.2) {
                return 400.0;
            }
            if ((double)n2 > d3 + 0.6) {
                return 0.0;
            }
            if (!(Math.hypot(d5 *= 0.546, d6 *= 0.546) < 0.02)) continue;
            return 0.0;
        }
        return 0.0;
    }

    public static final class l {
        public double e;
        public double F;
        public double b = 290.0;
        public double z = Double.NaN;
        public double c = 14.0;
        public double W = 262.0;
        public double U = Double.NEGATIVE_INFINITY;
        public double u = 0.08;
        public boolean H = true;
        public double O = 70.0;
        public int C = 3;
        public double j = 1.45;

        public boolean L() {
            return !Double.isNaN(this.z);
        }

        public double X(double d2) {
            if (!this.L()) {
                return this.b;
            }
            return Math.min(this.b, this.z + 14.0 + Math.max(0.0, d2 - 45.0) * 0.095);
        }

        public double o(double d2) {
            if (!this.L()) {
                return this.c;
            }
            return Math.max(3.0, Math.min(this.c, (d2 - 45.0) * 0.25 + 4.0));
        }

        public double B(double d2, double d3) {
            return Math.hypot(this.e - d2, this.F - d3);
        }
    }

    public static interface m {
        public static final int t = Integer.MIN_VALUE;

        public int T(int var1, int var2);
    }

    public static final class j {
        private final float u;
        private final float l;
        private final boolean v;
        private final double D;
        private final boolean h;
        private final double N;
        private final double r;
        private final double Y;
        private final boolean t;

        public j(float f2, float f3, boolean bl, double d2, boolean bl2, double d3, double d4, double d5, boolean bl3) {
            this.u = f2;
            this.l = f3;
            this.v = bl;
            this.D = d2;
            this.h = bl2;
            this.N = d3;
            this.r = d4;
            this.Y = d5;
            this.t = bl3;
        }




        public float Z() {
            return this.u;
        }

        public float J() {
            return this.l;
        }

        public boolean T() {
            return this.v;
        }

        public double k() {
            return this.D;
        }

        public boolean E() {
            return this.h;
        }

        public double F() {
            return this.N;
        }

        public double x() {
            return this.r;
        }

        public double I() {
            return this.Y;
        }

        public boolean p() {
            return this.t;
        }
    }

    public static interface g {
        public boolean P(int var1, int var2, int var3);
    }

    public static final class v {
        private final float b;
        private final float O;
        private final double C;
        private final boolean W;

        public v(float f2, float f3, double d2, boolean bl) {
            this.b = f2;
            this.O = f3;
            this.C = d2;
            this.W = bl;
        }




        public float t() {
            return this.b;
        }

        public float X() {
            return this.O;
        }

        public double l() {
            return this.C;
        }

        public boolean Z() {
            return this.W;
        }
    }
}

