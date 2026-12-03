/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.BlacklistLog;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class g7 {
    public static final int M = 9;
    static final double V = 0.004166666666666667;
    static final double a = 20.0;
    static final double G = 3.2;
    static final int w = 30;
    static final int t = 8;
    static final double O = 0.6;
    static final double N = 0.8;
    static final double L = 0.5;
    static final double q = 0.9;
    static final double f = 0.2875;
    static final double P = -0.5375;
    static final double F = 0.03749999999999998;
    private final double[] T = new double[54];
    private final double[] d = new double[54];
    private final boolean[] z = new boolean[18];
    private final float[] k = new float[54];
    private final double[] c = new double[12];
    private final double[] i = new double[12];
    private final double[] D = new double[12];
    private final double[] H = new double[]{0.0, 1.7};
    private final Matrix4f g = new Matrix4f();
    private final Matrix4f h = new Matrix4f();
    private final Matrix4f j = new Matrix4f();
    private final Matrix4f s = new Matrix4f();
    private final Matrix4f x = new Matrix4f();
    private final Matrix4f o = new Matrix4f();
    private final Vector3f C = new Vector3f();
    private double y = Double.NaN;
    private double l;
    private double S;
    private double Y;
    private double u;
    private double B;
    private double X;
    private double E;
    private double m;
    private double Z;
    private double b;
    private double e;
    private double R;
    private double p;
    private boolean v;
    private int J;

    public void clear() {
        this.v = false;
        this.y = Double.NaN;
    }

    public int F() {
        return this.J;
    }

    public boolean H() {
        return this.v;
    }

    static double x(int n2, double d2) {
        return d2 * (n2 == 0 ? 1.0 : 0.9) / 8.0;
    }

    static void r(int n2, int n3, double d2, Vector3f vector3f) {
        double d3 = n2 == 0 ? 1.0 : -1.0;
        vector3f.set((float)(d3 * 0.012), -0.357f, (float)(0.3105 + (double)n2 * 0.004));
        if (n3 == 0) {
            return;
        }
        double d4 = d3 * 0.45;
        double d5 = 0.45;
        double d6 = 0.84;
        double d7 = g7.x(n2, d2) / Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
        vector3f.add((float)(d4 * d7), (float)(d5 * d7), (float)(d6 * d7));
    }

    public void X(double d2, Matrix4f matrix4f, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        double d10 = matrix4f.transformDirection(1.0f, 0.0f, 0.0f, this.C).length();
        double d11 = Math.sqrt(d6 * d6 + d7 * d7 + d8 * d8);
        if (!(d10 > 1.0E-6 && Double.isFinite(d10) && d11 > 1.0E-9 && (double)Math.abs(matrix4f.determinant()) > 1.0E-18)) {
            return;
        }
        d6 /= d11;
        d7 /= d11;
        d8 /= d11;
        this.g.set((Matrix4fc)matrix4f);
        this.g.invert(this.h);
        this.S = d3;
        this.Y = d4;
        this.u = d5;
        this.k(this.g, d3, d4, d5, d9, this.i);
        double d12 = d2 - this.y;
        double d13 = this.i[0] - this.c[0];
        double d14 = this.i[1] - this.c[1];
        double d15 = this.i[2] - this.c[2];
        if (!this.v || !(d12 > -0.25) || d12 > 0.25 || d13 * d13 + d14 * d14 + d15 * d15 > 4.0 * d10 * d10) {
            this.e(d6, d7, d8, d10, d9);
            this.y = this.l = d2;
            this.R();
            this.h(0.0);
            return;
        }
        if (d12 > 0.0) {
            this.g.transformDirection(1.0f, 0.0f, 0.0f, this.C).normalize();
            double d16 = this.C.x;
            double d17 = this.C.y;
            double d18 = this.C.z;
            for (int i2 = 0; this.l + 0.004166666666666667 <= d2 && i2 < 30; ++i2) {
                double d19 = this.l + 0.004166666666666667;
                double d20 = Math.clamp((d19 - this.y) / d12, 0.0, 1.0);
                this.o.set((Matrix4fc)this.x);
                this.e = this.m;
                this.R = this.Z;
                this.p = this.b;
                this.j.lerp((Matrix4fc)this.g, (float)d20, this.s);
                this.s.invert(this.x);
                this.m = this.B + (this.S - this.B) * d20;
                this.Z = this.X + (this.Y - this.X) * d20;
                this.b = this.E + (this.u - this.E) * d20;
                this.W(d9);
                this.Q(d6, d7, d8, d10, d16, d17, d18);
                for (int i3 = 0; i3 < 8; ++i3) {
                    this.n(d10, d9);
                    this.i();
                }
                this.o();
                this.l = d19;
            }
            if (this.l + 0.004166666666666667 <= d2) {
                this.l = d2;
            }
            this.y = d2;
            this.R();
        }
        this.h(Math.clamp((d2 - this.l) / 0.004166666666666667, 0.0, 1.0));
    }

    private void k(Matrix4f matrix4f, double d2, double d3, double d4, double d5, double[] dArray) {
        for (int i2 = 0; i2 < 2; ++i2) {
            for (int i3 = 0; i3 < 2; ++i3) {
                g7.r(i2, i3, d5, this.C);
                matrix4f.transformPosition(this.C);
                int n2 = (i2 * 2 + i3) * 3;
                dArray[n2] = (double)this.C.x + d2;
                dArray[n2 + 1] = (double)this.C.y + d3;
                dArray[n2 + 2] = (double)this.C.z + d4;
            }
        }
    }

    private void R() {
        this.j.set((Matrix4fc)this.g);
        this.B = this.S;
        this.X = this.Y;
        this.E = this.u;
        System.arraycopy(this.i, 0, this.c, 0, this.i.length);
    }

    private void W(double d2) {
        this.k(this.s, this.m, this.Z, this.b, d2, this.D);
        for (int i2 = 0; i2 < 2; ++i2) {
            System.arraycopy(this.D, i2 * 6, this.T, i2 * 9 * 3, 6);
            System.arraycopy(this.D, i2 * 6, this.d, i2 * 9 * 3, 6);
        }
    }

    private void Q(double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        double d9 = Math.exp(-0.013333333333333334);
        double d10 = 20.0 * d5 * 0.004166666666666667 * 0.004166666666666667;
        for (int i2 = 0; i2 < 2; ++i2) {
            double d11;
            double d12;
            double d13;
            int n2;
            int n3;
            double d14 = 0.0;
            for (n3 = 2; n3 < 9; ++n3) {
                n2 = (i2 * 9 + n3) * 3;
                d13 = this.T[n2] - this.d[n2];
                d12 = this.T[n2 + 1] - this.d[n2 + 1];
                d11 = this.T[n2 + 2] - this.d[n2 + 2];
                d14 += Math.sqrt(d13 * d13 + d12 * d12 + d11 * d11);
            }
            d14 = Math.min(d14 / 7.0 / 0.004166666666666667 / d5, 8.0);
            int n4 = i2;
            this.H[n4] = this.H[n4] + 0.004166666666666667 * (8.0 + 2.5 * d14);
            for (n3 = 2; n3 < 9; ++n3) {
                n2 = (i2 * 9 + n3) * 3;
                d13 = d2 * d10;
                d12 = d3 * d10;
                d11 = d4 * d10;
                double d15 = this.T[n2 + 1] - this.T[n2 - 2];
                double d16 = this.T[n2 + 2] - this.T[n2 - 1];
                double d17 = d15 * d8 - d16 * d7;
                double d18 = this.T[n2] - this.T[n2 - 3];
                double d19 = d16 * d6 - d18 * d8;
                double d20 = d18 * d7 - d15 * d6;
                double d21 = Math.sqrt(d17 * d17 + d19 * d19 + d20 * d20);
                if (d21 > 1.0E-12) {
                    double d22 = (0.6 + 0.8 * d14) * d5 * (double)n3 / 8.0 * Math.sin(this.H[i2] - (double)n3 * 1.1) * 0.004166666666666667 * 0.004166666666666667 / d21;
                    d13 += d17 * d22;
                    d12 += d19 * d22;
                    d11 += d20 * d22;
                }
                for (int i3 = 0; i3 < 3; ++i3) {
                    double d23 = (this.T[n2 + i3] - this.d[n2 + i3]) * d9;
                    this.d[n2 + i3] = this.T[n2 + i3];
                    int n5 = n2 + i3;
                    this.T[n5] = this.T[n5] + (d23 + (i3 == 0 ? d13 : (i3 == 1 ? d12 : d11)));
                }
            }
        }
    }

    private void n(double d2, double d3) {
        for (int i2 = 0; i2 < 2; ++i2) {
            int n2;
            double d4 = g7.x(i2, d3) * d2;
            double d5 = d4 * 1.4;
            for (n2 = 2; n2 < 9; ++n2) {
                this.Y(i2, n2 - 1, n2, d4, false);
            }
            for (n2 = 3; n2 < 9; ++n2) {
                this.Y(i2, n2 - 2, n2, d5, true);
            }
        }
    }

    private void Y(int n2, int n3, int n4, double d2, boolean bl) {
        int n5 = (n2 * 9 + n4) * 3;
        int n6 = (n2 * 9 + n3) * 3;
        double d3 = this.T[n5] - this.T[n6];
        double d4 = this.T[n5 + 1] - this.T[n6 + 1];
        double d5 = this.T[n5 + 2] - this.T[n6 + 2];
        double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        if (d6 < 1.0E-12 || bl && d6 >= d2) {
            return;
        }
        double d7 = (d6 - d2) / d6 * (bl ? 0.5 : 1.0);
        if (n3 <= 1) {
            int n7 = n5;
            this.T[n7] = this.T[n7] - d3 * d7;
            int n8 = n5 + 1;
            this.T[n8] = this.T[n8] - d4 * d7;
            int n9 = n5 + 2;
            this.T[n9] = this.T[n9] - d5 * d7;
            return;
        }
        int n10 = n5;
        this.T[n10] = this.T[n10] - d3 * (d7 *= 0.5);
        int n11 = n5 + 1;
        this.T[n11] = this.T[n11] - d4 * d7;
        int n12 = n5 + 2;
        this.T[n12] = this.T[n12] - d5 * d7;
        int n13 = n6;
        this.T[n13] = this.T[n13] + d3 * d7;
        int n14 = n6 + 1;
        this.T[n14] = this.T[n14] + d4 * d7;
        int n15 = n6 + 2;
        this.T[n15] = this.T[n15] + d5 * d7;
    }

    private void i() {
        for (int i2 = 0; i2 < 2; ++i2) {
            for (int i3 = 2; i3 < 9; ++i3) {
                int n2 = (i2 * 9 + i3) * 3;
                this.C.set((float)(this.T[n2] - this.m), (float)(this.T[n2 + 1] - this.Z), (float)(this.T[n2 + 2] - this.b));
                this.x.transformPosition(this.C);
                if (!((double)Math.abs(this.C.x) < 0.2875 && (double)Math.abs(this.C.z) < 0.2875 && (double)this.C.y > -0.5375 && (double)this.C.y < 0.03749999999999998)) continue;
                double d2 = this.C.x;
                double d3 = this.C.y;
                double d4 = this.C.z;
                this.C.set((float)(this.d[n2] - this.e), (float)(this.d[n2 + 1] - this.R), (float)(this.d[n2 + 2] - this.p));
                this.o.transformPosition(this.C);
                double d5 = (double)this.C.x - 0.2875;
                double d6 = -0.2875 - (double)this.C.x;
                double d7 = (double)this.C.z - 0.2875;
                double d8 = -0.2875 - (double)this.C.z;
                double d9 = (double)this.C.y - 0.03749999999999998;
                double d10 = -0.5375 - (double)this.C.y;
                double d11 = Math.max(Math.max(Math.max(d5, d6), Math.max(d7, d8)), Math.max(d9, d10));
                if (!(d11 > 0.0)) {
                    d5 = -(0.2875 - d2);
                    d6 = -(d2 + 0.2875);
                    d7 = -(0.2875 - d4);
                    d8 = -(d4 + 0.2875);
                    d9 = -(0.03749999999999998 - d3);
                    d10 = -(d3 - -0.5375);
                    d11 = Math.max(Math.max(Math.max(d5, d6), Math.max(d7, d8)), Math.max(d9, d10));
                }
                if (d11 == d5) {
                    d2 = 0.2875;
                } else if (d11 == d6) {
                    d2 = -0.2875;
                } else if (d11 == d7) {
                    d4 = 0.2875;
                } else if (d11 == d8) {
                    d4 = -0.2875;
                } else {
                    d3 = d11 == d9 ? 0.03749999999999998 : -0.5375;
                }
                this.C.set((float)d2, (float)d3, (float)d4);
                this.s.transformPosition(this.C);
                this.T[n2] = (double)this.C.x + this.m;
                this.T[n2 + 1] = (double)this.C.y + this.Z;
                this.T[n2 + 2] = (double)this.C.z + this.b;
                this.z[n2 / 3] = true;
            }
        }
    }

    private void o() {
        for (int i2 = 0; i2 < this.z.length; ++i2) {
            if (!this.z[i2]) continue;
            this.z[i2] = false;
            int n2 = i2 * 3;
            for (int i3 = 0; i3 < 3; ++i3) {
                int n3 = n2 + i3;
                this.d[n3] = this.d[n3] + (this.T[n2 + i3] - this.d[n2 + i3]) * 0.5;
            }
        }
    }

    private void e(double d2, double d3, double d4, double d5, double d6) {
        int n2;
        ++this.J;
        this.s.set((Matrix4fc)this.g);
        this.x.set((Matrix4fc)this.h);
        this.o.set((Matrix4fc)this.h);
        this.m = this.e = this.S;
        this.Z = this.R = this.Y;
        this.b = this.p = this.u;
        for (n2 = 0; n2 < 2; ++n2) {
            int n3 = n2 * 9 * 3;
            System.arraycopy(this.i, n2 * 6, this.T, n3, 6);
            double d7 = g7.x(n2, d6) * d5;
            for (int i2 = 2; i2 < 9; ++i2) {
                int n4 = n3 + i2 * 3;
                this.T[n4] = this.T[n3 + 3] + d2 * d7 * (double)(i2 - 1);
                this.T[n4 + 1] = this.T[n3 + 4] + d3 * d7 * (double)(i2 - 1);
                this.T[n4 + 2] = this.T[n3 + 5] + d4 * d7 * (double)(i2 - 1);
            }
        }
        for (n2 = 0; n2 < 8; ++n2) {
            System.arraycopy(this.T, 0, this.d, 0, this.T.length);
            this.i();
            this.n(d5, d6);
        }
        Arrays.fill(this.z, false);
        System.arraycopy(this.T, 0, this.d, 0, this.T.length);
        this.v = true;
    }

    private void h(double d2) {
        for (int i2 = 0; i2 < this.T.length; i2 += 3) {
            double d3;
            double d4;
            double d5;
            int n2 = i2 / 3 % 9;
            if (n2 < 2) {
                int n3 = (i2 / 3 / 9 * 2 + n2) * 3;
                d5 = this.i[n3];
                d4 = this.i[n3 + 1];
                d3 = this.i[n3 + 2];
            } else {
                d5 = this.T[i2] + (this.T[i2] - this.d[i2]) * d2;
                d4 = this.T[i2 + 1] + (this.T[i2 + 1] - this.d[i2 + 1]) * d2;
                d3 = this.T[i2 + 2] + (this.T[i2 + 2] - this.d[i2 + 2]) * d2;
            }
            this.C.set((float)(d5 - this.S), (float)(d4 - this.Y), (float)(d3 - this.u));
            this.h.transformPosition(this.C);
            if (!Float.isFinite(this.C.x + this.C.y + this.C.z)) {
                this.v = false;
                BlacklistLog.warn((String)"ChinaHat", (String)"Headband tails lost their place; restarting them", (Object[])new Object[0]);
                return;
            }
            this.k[i2] = this.C.x;
            this.k[i2 + 1] = this.C.y;
            this.k[i2 + 2] = this.C.z;
        }
    }

    float[] q() {
        return this.k;
    }
}

