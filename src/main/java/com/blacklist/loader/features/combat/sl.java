/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.GlideModel
 *  com.blacklist.bot.GlideModel$Body
 */
package com.blacklist.loader.features.combat;

import com.blacklist.bot.GlideModel;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.MathHelper;

public final class sl {
    public static final double W = sl.h(0.91f);
    public static final double H = sl.h(0.98f);
    public static final double i = 1.0;
    public static final int I = 20;
    public static final double b = 0.6;

    private static double h(float f2) {
        return MathHelper.clamp(1.0f - (1.0f - f2) * 1.0f, 0.0f, 1.0f);
    }

    public static void i(GlideModel.Body body, double d2) {
        GlideModel.move((GlideModel.Body)body);
        body.vy = (body.vy - d2) * H;
        body.vx *= W;
        body.vz *= W;
    }

    public static void z(GlideModel.Body body, double d2) {
        GlideModel.glide((GlideModel.Body)body, (double)d2);
        GlideModel.move((GlideModel.Body)body);
    }

    public static c d(GlideModel.Body body, double d2, int n2, l l5, double d3, double d4, int n3) {
        return sl.N(body, d2, n2, l5, d3, d4, n3, 0.0);
    }

    public static c N(GlideModel.Body body, double d2, int n2, l l5, double d3, double d4, int n3, double d5) {
        return sl.K(body, d2, n2, l5, d3, d4, n3, d5, Double.NEGATIVE_INFINITY);
    }

    public static c K(GlideModel.Body body, double d2, int n2, l l5, double d3, double d4, int n3, double d5, double d6) {
        double d7 = Math.max(l5.t(), d6);
        GlideModel.Body body2 = new GlideModel.Body().copy(body);
        double d8 = n2 > 0 ? 0.0 : Math.max(0.0, d5);
        double d9 = Double.MAX_VALUE;
        double d10 = Double.MAX_VALUE;
        double d11 = body2.x;
        double d12 = body2.z;
        double d13 = Math.max(0.0, d4 - 0.6);
        for (int i2 = 1; i2 <= n3; ++i2) {
            double d14 = body2.y;
            if (i2 <= n2) {
                sl.z(body2, d2);
            } else {
                sl.i(body2, d2);
            }
            if (i2 > n2) {
                d8 = body2.y < d14 ? d8 + (d14 - body2.y) : 0.0;
            }
            double d15 = l5.G(body2.x, body2.y + d3, body2.z, i2);
            double d16 = Math.hypot(body2.x - l5.k(i2), body2.z - l5.Z(i2));
            if (i2 > n2 && d15 < d9) {
                d9 = d15;
                d10 = d16;
                d11 = body2.x;
                d12 = body2.z;
            }
            if (i2 > n2 && d15 <= d13 && d8 > 1.5) {
                return new c(i2, d16, d9, d8, i2, body2.x, body2.z);
            }
            if (!(body2.y <= d7)) continue;
            return new c(-1, d10, d9, d8, i2, d11, d12);
        }
        return new c(-1, d10, d9, d8, n3, d11, d12);
    }

    private sl() {
    }

    public static final class l {
        private final double U;
        private final double Z;
        private final double W;
        private final double Y;
        private final double e;
        private final double I;
        private final double C;

        public l(double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
            this.U = d2;
            this.Z = d3;
            this.W = d4;
            this.Y = d5;
            this.e = d6;
            this.I = d7;
            this.C = d8;
        }

        public static l R(double d2, double d3, double d4, double d5, double d6) {
            return new l(d2, d3, d4, d5, d6, 0.3, 1.8);
        }

        public double k(int n2) {
            return this.U + this.Y * (double)Math.min(Math.max(0, n2), 20);
        }

        public double Z(int n2) {
            return this.W + this.e * (double)Math.min(Math.max(0, n2), 20);
        }

        public double G(double d2, double d3, double d4, int n2) {
            double d5 = this.k(n2);
            double d6 = this.Z(n2);
            double d7 = Math.max(0.0, Math.abs(d2 - d5) - this.I);
            double d8 = Math.max(0.0, Math.abs(d4 - d6) - this.I);
            double d9 = d3 < this.Z ? this.Z - d3 : (d3 > this.Z + this.C ? d3 - (this.Z + this.C) : 0.0);
            return Math.sqrt(d7 * d7 + d9 * d9 + d8 * d8);
        }




        public double M() {
            return this.U;
        }

        public double t() {
            return this.Z;
        }

        public double U() {
            return this.W;
        }

        public double w() {
            return this.Y;
        }

        public double V() {
            return this.e;
        }

        public double i() {
            return this.I;
        }

        public double E() {
            return this.C;
        }
    }

    public static final class c {
        private final int l;
        private final double D;
        private final double z;
        private final double o;
        private final int j;
        private final double U;
        private final double O;

        public c(int n2, double d2, double d3, double d4, int n3, double d5, double d6) {
            this.l = n2;
            this.D = d2;
            this.z = d3;
            this.o = d4;
            this.j = n3;
            this.U = d5;
            this.O = d6;
        }

        public boolean W() {
            return this.l >= 0;
        }




        public int N() {
            return this.l;
        }

        public double X() {
            return this.D;
        }

        public double C() {
            return this.z;
        }

        public double e() {
            return this.o;
        }

        public int x() {
            return this.j;
        }

        public double v() {
            return this.U;
        }

        public double P() {
            return this.O;
        }
    }

    public static final class q {
        private double r;
        private boolean b;

        public void reset() {
            this.r = 0.0;
            this.b = false;
        }

        public void T(double d2, boolean bl, boolean bl2) {
            this.r = bl || d2 > 0.0 ? 0.0 : (this.r -= d2);
            this.b = bl2;
            if (this.b && this.r > 1.0) {
                this.r = 1.0;
            }
        }

        public void g() {
            this.r = 0.0;
        }

        public double X() {
            return this.r;
        }

        public boolean G() {
            return this.b;
        }

        public boolean p(double d2) {
            return !this.b && this.r > 1.5 && this.r >= d2;
        }
    }
}

