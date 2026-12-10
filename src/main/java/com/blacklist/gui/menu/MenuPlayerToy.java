/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.menu.MenuPlayerPresentation;
import java.util.Arrays;

final class MenuPlayerToy {
    static final double FEET = 1.15;
    static final double HEAD = 0.85;
    static final float MODEL_CENTER = 0.35f;
    private static final double[][] c = new double[][]{{-0.25, -0.85}, {0.25, -0.85}, {-0.5, -0.33}, {0.5, -0.33}, {-0.5, 0.38}, {0.5, 0.38}, {-0.25, 1.15}, {0.25, 1.15}};
    static final double STEP = 0.004166666666666667;
    private static final double xQ = 30.0;
    private static final double xj = 0.6;
    private static final double n = 34.0;
    private static final double D = 22.0;
    private static final double P = 4.2;
    private static final double A = 0.75;
    private static final double xz = 1.8;
    private static final double l = 60.0;
    private static final double B = 0.8;
    private static final double f = 6.0;
    private static final double p = 0.32;
    private static final double H = 0.45;
    private static final double x = 0.6;
    private static final double G = 3.0;
    private static final double K = 5.6;
    private static final double xo = 20.0;
    private static final double x4 = 16.0;
    private static final double z = 0.22;
    private static final double s = 0.5;
    private static final double C = 0.55;
    private static final double h = 0.62;
    private static final double q = 0.7;
    private static final double r = 2.2;
    private MenuPlayerPresentation.Stage Y;
    private double e;
    private double o;
    private double E;
    private double W;
    private double i;
    private double v;
    private double b;
    private double g;
    private double V;
    private double a;
    private double k;
    private double xH;
    private double t;
    private double xW;
    private double xG;
    private double w;
    private double xI;
    private double S;
    private double O;
    private double xu;
    private double j;
    private double T;
    private double Z;
    private double xw;
    private double N;
    private double U;
    private double m;
    private double L;
    private double F;
    private double R;
    private double I;
    private double xm;
    private double M;
    private double X;
    private boolean u;
    private boolean xq;
    private boolean xc;
    private boolean y;
    private float J;
    private final double[] Q = new double[10];
    private final double[] d = new double[10];

    MenuPlayerToy(double d, double d2, double d3) {
        this.e = d;
        this.o = d2;
        this.U = d3;
    }

    MenuPlayerPresentation.Stage phase() {
        return this.Y;
    }

    boolean held() {
        return this.Y == MenuPlayerPresentation.Stage.HELD;
    }

    void grab(double d, double d2, double d3) {
        double d4 = (d - this.e) / d3;
        double d5 = (d2 - this.o) / d3;
        double d6 = Math.cos(this.i);
        double d7 = Math.sin(this.i);
        this.b = d4 * d6 + d5 * d7;
        this.g = -d4 * d7 + d5 * d6;
        this.V = this.k = d;
        this.a = this.xH = d2;
        this.xW = 0.0;
        this.t = 0.0;
        if (this.Y != MenuPlayerPresentation.Stage.THROWN && this.Y != MenuPlayerPresentation.Stage.RUNNING) {
            this.v = 0.0;
            this.W = 0.0;
            this.E = 0.0;
        }
        if (this.Y == MenuPlayerPresentation.Stage.RUNNING) {
            this.v = 0.0;
            this.W = 0.0;
        }
        this.O = 0.0;
        this.xu = 0.0;
        this.P(MenuPlayerPresentation.Stage.HELD);
    }

    void pointer(double d, double d2) {
        this.V = d;
        this.a = d2;
    }

    boolean release() {
        if (this.Y != MenuPlayerPresentation.Stage.HELD) {
            return false;
        }
        this.P(MenuPlayerPresentation.Stage.THROWN);
        return true;
    }

    boolean contains(double d, double d2, double d3) {
        double d4 = (d - this.e) / d3;
        double d5 = (d2 - this.o) / d3;
        double d6 = Math.cos(this.i);
        double d7 = Math.sin(this.i);
        return MenuPlayerToy.hit(d4 * d6 + d5 * d7, -d4 * d7 + d5 * d6, Math.abs(this.U) > 45.0);
    }

    static boolean hit(double d, double d2, boolean bl) {
        double d3 = 0.06;
        if (d2 < -0.85 - d3 || d2 > 1.15 + d3) {
            return false;
        }
        double d4 = d2 < -0.35 || d2 > 0.4 ? 0.27 : (bl ? 0.3 : 0.5);
        return Math.abs(d) <= d4 + d3;
    }

    MenuPlayerPresentation.Frame step(double d, double d2, double d3, double d4, double d5, float f, float f2, float f3, float f4) {
        double d6;
        double d7;
        double d8;
        d = Math.min(d, 0.05);
        this.J = 0.0f;
        if (d > 0.0) {
            d8 = -Math.expm1(-d / 0.035);
            this.t += ((this.V - this.k) / d - this.t) * d8;
            this.xW += ((this.a - this.xH) / d - this.xW) * d8;
        }
        d8 = this.k;
        double d9 = this.xH;
        this.k = this.V;
        this.xH = this.a;
        this.xG = Math.min(this.xG + d, 0.25);
        // Fast pointer sweeps must advance every missed physics step. Capping the
        // accumulator at one rendered frame made slow frames skip collision and
        // return-home updates, so the character could appear frozen after a throw.
        int n = Math.min(60, (int)(this.xG / 0.004166666666666667));
        this.xG -= (double)n * 0.004166666666666667;
        if (this.xG >= 0.004166666666666667) {
            n = Math.min(60, n + 1);
            this.xG -= 0.004166666666666667;
        }
        for (int i = 0; i < n && this.Y != null; ++i) {
            double d10 = ((double)i + 1.0) / (double)n;
            this.U(d2, d3, d4, d5, d8 + (this.V - d8) * d10, d9 + (this.a - d9) * d10, f);
        }
        if (this.Y == null) {
            return null;
        }
        float f5 = (float)this.U;
        float f6 = (float)this.m;
        float f7 = (float)this.L;
        if (this.Y == MenuPlayerPresentation.Stage.SETTLING) {
            d7 = MenuPlayerToy.M(this.w / 0.48);
            d6 = MenuPlayerToy.M(this.w / 0.33599999999999997);
            f5 = (float)(this.F + ((double)f - this.F) * d7);
            f6 = (float)(Math.clamp(Math.toRadians(f5 - f) + (double)f2, -0.75, 0.75) * d6);
            f7 = (float)((double)f3 * d6);
        }
        d7 = 1.0 - Math.clamp(Math.hypot(this.t, this.xW) / (4.0 * d2), 0.0, 1.0);
        double d11 = d6 = this.Y == MenuPlayerPresentation.Stage.HELD ? 0.014 * Math.sin(this.S * 53.0) * this.N * d7 : 0.0;
        double d12 = !this.xc ? 0.0 : (this.Y == MenuPlayerPresentation.Stage.DOWN ? 1.0 : (this.Y == MenuPlayerPresentation.Stage.RISING ? 1.0 - MenuPlayerToy.M(this.w / 0.45) : 0.0));
        double d13 = (d3 - (this.o + MenuPlayerToy.lowest(this.i) * d2)) / d2;
        MenuPlayerPresentation.Limbs limbs = new MenuPlayerPresentation.Limbs((float)this.Q[0], (float)this.Q[1], (float)this.Q[2], (float)this.Q[3], (float)this.Q[4], (float)this.Q[5], (float)this.Q[6], (float)this.Q[7], (float)this.Q[8], (float)Math.clamp(this.Q[9], 0.0, 1.0), this.y);
        return new MenuPlayerPresentation.Frame(this.Y, this.e - d5, 0.0, new MenuPlayerPresentation.Pose(f5, f6, f7, (float)this.T, (float)this.Z, f4), new MenuPlayerPresentation.Toy(this.e, this.o, (float)(this.i + d6), Math.max(0.0, d13), limbs, (float)d12, this.J, this.E / d2, this.W / d2, (float)this.v));
    }

    private void U(double d, double d2, double d3, double d4, double d5, double d6, float f) {
        double d7 = 0.004166666666666667;
        this.w += d7;
        this.S += d7;
        switch (this.Y) {
            case HELD: 
            case THROWN: {
                this.l(d7, d, d2, d3, d5, d6);
                break;
            }
            case DOWN: {
                if (!(this.w >= this.M)) break;
                this.R = MenuPlayerToy.r(this.i);
                this.I = this.e;
                this.xm = this.o;
                this.P(MenuPlayerPresentation.Stage.RISING);
                break;
            }
            case RISING: {
                this.a(d, d2, d3);
                break;
            }
            case STEADYING: {
                this.K(d, d2, d4);
                break;
            }
            case RUNNING: {
                this.F(d7, d, d2, d4);
                break;
            }
            case SETTLING: {
                if (!(this.w >= 0.48)) break;
                this.Y = null;
                return;
            }
        }
        this.E(d7, d);
    }

    private void l(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7;
        double d8;
        double d9;
        double d10;
        double d11 = 30.0 * d2;
        double d12 = 0.36 * d2 * d2;
        double d13 = 0.0;
        double d14 = d11;
        double d15 = 0.0;
        if (this.Y == MenuPlayerPresentation.Stage.HELD) {
            double d16;
            double d17;
            double d18;
            double d19;
            double d20 = 26.389378290154262;
            d10 = Math.cos(this.i);
            d8 = (this.b * d10 - this.g * (d9 = Math.sin(this.i))) * d2;
            double d21 = d20 * d20 * (d5 - this.e - d8) + 1.5 * d20 * (this.t - (d19 = this.E - this.v * (d7 = (this.b * d9 + this.g * d10) * d2)));
            double d22 = Math.hypot(d21, d18 = d20 * d20 * (d6 - this.o - d7) + 1.5 * d20 * (this.xW - (d17 = this.W + this.v * d8)));
            if (d22 > (d16 = 60.0 * d11)) {
                d21 *= d16 / d22;
                d18 *= d16 / d22;
            }
            d13 += d21;
            d14 += d18;
            d15 += d8 * d18 - d7 * d21;
            double d23 = this.v * Math.exp(-1.8 * d) - this.v;
            this.v += d23;
            this.E += d23 * d7;
            this.W -= d23 * d8;
            d15 += this.N * 0.8 * Math.sin(this.j * 0.5) * d12;
            if (d7 > 0.2 * d2) {
                d15 += this.N * 6.0 * (double)(d8 > 0.0 ? -1 : 1) * d12;
            }
        }
        this.E += d13 * d;
        this.W += d14 * d;
        this.v += d15 / d12 * d;
        this.E *= Math.exp(-0.12 * d);
        this.W *= Math.exp(-0.12 * d);
        this.v *= Math.exp(-0.35 * d);
        if (this.u) {
            this.E *= Math.exp(-2.5 * d);
            this.v *= Math.exp(-4.0 * d);
        }
        if ((d10 = Math.hypot(this.E, this.W)) > (d9 = 34.0 * d2)) {
            this.E *= d9 / d10;
            this.W *= d9 / d10;
        }
        this.v = Math.clamp(this.v, -22.0, 22.0);
        this.e += this.E * d;
        this.o += this.W * d;
        this.i = MenuPlayerToy.r(this.i + this.v * d);
        this.J(d2, d3, d4, d12);
        d8 = (d3 - (this.o + MenuPlayerToy.lowest(this.i) * d2)) / d2;
        d7 = this.Y == MenuPlayerPresentation.Stage.THROWN ? (double)(!this.u ? 1 : 0) : MenuPlayerToy.M((d8 - 0.04) / 0.46);
        this.N += (d7 - this.N) * -Math.expm1(-d * 10.0);
        if (this.Y == MenuPlayerPresentation.Stage.THROWN) {
            boolean bl = this.u && Math.hypot(this.E, this.W) < 0.8 * d2 && Math.abs(this.v) < 1.2;
            double d24 = this.O = bl ? this.O + d : 0.0;
            if (this.O > 0.16 || this.w > 8.0) {
                this.J();
            }
        }
    }

    private void J(double d, double d2, double d3, double d4) {
        this.u = false;
        double d5 = Math.cos(this.i);
        double d6 = Math.sin(this.i);
        for (int i = 0; i < 4; ++i) {
            double d7;
            double d8;
            double d9;
            double d10 = 0.0d;
            if (i != 0 && this.Y == MenuPlayerPresentation.Stage.HELD) continue;
            d10 = i == 2 ? 1.0 : (i == 3 ? -1.0 : 0.0);
            double d12 = i == 0 ? -1.0 : (i == 1 ? 1.0 : 0.0);
            double d13 = 0.0;
            for (double[] dArray : c) {
                d13 = Math.max(d13, this.d(i, dArray, d5, d6, d, d2, d3));
            }
            if (d13 <= 0.0) continue;
            double d14 = 0.0;
            double d15 = 0.0;
            int n = 0;
            for (double[] dArray : c) {
                if (this.d(i, dArray, d5, d6, d, d2, d3) < d13 - 0.015 * d) continue;
                d14 += (dArray[0] * d5 - dArray[1] * d6) * d;
                d15 += (dArray[0] * d6 + dArray[1] * d5) * d;
                ++n;
            }
            d14 /= (double)n;
            d15 /= (double)n;
            if (i == 0) {
                this.o -= d13;
                this.u = true;
            }
            if ((d9 = (d8 = this.E - this.v * d15) * d10 + (d7 = this.W + this.v * d14) * d12) >= 0.0) continue;
            double d16 = i != 0 ? 0.45 : (-d9 > 3.0 * d ? 0.32 : 0.0);
            double d17 = d14 * d12 - d15 * d10;
            double d18 = -(1.0 + d16) * d9 / (1.0 + d17 * d17 / d4);
            this.E += d18 * d10;
            this.W += d18 * d12;
            this.v += d17 * d18 / d4;
            double d19 = -d12;
            double d20 = d10;
            d8 = this.E - this.v * d15;
            d7 = this.W + this.v * d14;
            double d21 = d14 * d20 - d15 * d19;
            double d22 = Math.clamp(-(d8 * d19 + d7 * d20) / (1.0 + d21 * d21 / d4), -0.6 * d18, 0.6 * d18);
            this.E += d22 * d19;
            this.W += d22 * d20;
            this.v += d21 * d22 / d4;
            this.J = (float)Math.max((double)this.J, -d9 / d);
            this.xu = Math.max(this.xu, -d9 / d);
        }
    }

    private double d(int n, double[] dArray, double d, double d2, double d3, double d4, double d5) {
        double d6 = this.e + (dArray[0] * d - dArray[1] * d2) * d3;
        double d7 = this.o + (dArray[0] * d2 + dArray[1] * d) * d3;
        return switch (n) {
            case 0 -> d7 - d4;
            case 1 -> -d7;
            case 2 -> -d6;
            default -> d6 - d5;
        };
    }

    private void J() {
        this.i = MenuPlayerToy.r(this.i);
        this.v = 0.0;
        this.W = 0.0;
        this.E = 0.0;
        this.xq = Math.abs(this.i) < 0.5;
        this.xc = !this.xq && this.xu > 9.0;
        this.R = this.i;
        this.I = this.e;
        this.xm = this.o;
        if (this.xq) {
            this.P(MenuPlayerPresentation.Stage.STEADYING);
        } else {
            this.M = 0.5 + Math.min(0.5, this.xu / 30.0);
            this.P(MenuPlayerPresentation.Stage.DOWN);
        }
    }

    private void a(double d, double d2, double d3) {
        boolean bl = Math.abs(this.R) > 2.2;
        double d4 = Math.min(1.0, this.w / (bl ? 0.7 : 0.62));
        double d5 = bl ? MenuPlayerToy.M(d4) : MenuPlayerToy.M((d4 - 0.14) / 0.86);
        this.i = this.R * (1.0 - d5);
        double d6 = (this.xm - (d2 - MenuPlayerToy.lowest(this.R) * d)) * (1.0 - d5);
        double d7 = d2 - MenuPlayerToy.lowest(this.i) * d + d6;
        if (bl) {
            this.e = this.I;
            this.o = d7 - Math.sin(Math.PI * d5) * 0.9 * d;
        } else {
            this.e = this.I - 1.15 * d * (Math.sin(this.R) - Math.sin(this.i));
            this.o = d7;
        }
        this.e = MenuPlayerToy.T(this.e, this.i, d, d3);
        if (d4 >= 1.0) {
            this.R = 0.0;
            this.i = 0.0;
            this.o = d2 - 1.15 * d;
            this.I = this.e;
            this.P(MenuPlayerPresentation.Stage.STEADYING);
        }
    }

    private void K(double d, double d2, double d3) {
        double d4 = this.w;
        double d5 = this.R * (1.0 - MenuPlayerToy.M(d4 / 0.22)) + (this.xq ? 0.07 : 0.1) * Math.sin(d4 * 13.0) * Math.exp(-d4 * 5.5);
        double d6 = this.I - 1.15 * d * Math.sin(this.R);
        this.i = d5;
        this.e = d6 + 1.15 * d * Math.sin(d5);
        this.o = d2 - MenuPlayerToy.lowest(d5) * d;
        boolean bl = this.y = this.xq && this.xu > 7.0 && d4 < 0.16;
        if (d4 < 0.55) {
            return;
        }
        this.i = 0.0;
        this.e = d6;
        this.o = d2 - 1.15 * d;
        this.y = false;
        this.F = this.U;
        this.xw = 0.0;
        this.X = Math.signum(d3 - this.e);
        this.P(Math.abs(d3 - this.e) > 0.12 * d ? MenuPlayerPresentation.Stage.RUNNING : MenuPlayerPresentation.Stage.SETTLING);
    }

    private void F(double d, double d2, double d3, double d4) {
        double d5;
        double d6 = d4 - this.e;
        double d7 = Math.abs(d6);
        double d8 = Math.signum(d6);
        if (d8 != 0.0 && d8 != this.X) {
            this.X = d8;
            this.F = this.U;
            this.xI = 0.0;
        }
        this.xw = d7 <= this.xw * this.xw / (2.0 * (d5 = 16.0 * d2)) ? Math.max(0.5 * d2, this.xw - d5 * d) : Math.min(5.6 * d2, this.xw + 20.0 * d2 * d);
        double d9 = Math.min(d7, this.xw * d);
        this.e += d8 * d9;
        this.o = d3 - 1.15 * d2;
        this.i = 0.0;
        this.E = d8 * this.xw;
        this.T += d9 / d2 * 4.0;
        this.Z = Math.min(1.0, this.xw / d2 / 5.0);
        if (d7 - d9 > 1.0E-6) {
            return;
        }
        this.e = d4;
        this.Z = 0.0;
        this.xw = 0.0;
        this.E = 0.0;
        this.F = this.U;
        this.P(MenuPlayerPresentation.Stage.SETTLING);
    }

    private void E(double d, double d2) {
        double d3;
        double d4;
        double d5 = this.w;
        double d6 = Math.hypot(this.E, this.W) / d2;
        double d7 = this.U;
        double d8 = 0.0;
        double d9 = 0.0;
        double d10 = 0.0;
        Arrays.fill(this.d, 0, 9, 0.0);
        switch (this.Y) {
            case HELD: {
                d4 = Math.clamp(Math.hypot(this.t, this.xW) / d2 / 5.0, 0.0, 1.0);
                this.j += d * (9.0 + 9.0 * d4) * (0.4 + 0.6 * this.N);
                d7 = -10.0 - Math.clamp(this.E / d2 * 4.0, -28.0, 28.0);
                d8 = this.N * (0.42 * Math.sin(this.S * 2.2) + 0.14 * Math.sin(this.S * 5.7));
                d9 = 0.2 + 0.35 * this.N;
                d3 = -0.9 - 1.65 * this.N;
                double d11 = 0.25 + 0.35 * this.N;
                double d12 = 0.15 + 0.65 * this.N;
                this.b(d3 + d11 * Math.sin(this.j * 1.3), 0.25 + 0.35 * this.N + 0.25 * Math.sin(this.j * 0.9 + 1.0), d3 + d11 * Math.sin(this.j * 1.3 + 2.7), -(0.25 + 0.35 * this.N + 0.25 * Math.sin(this.j * 0.9 + 2.4)), d12 * Math.sin(this.j), 0.06 + 0.1 * this.N, -d12 * Math.sin(this.j + 0.3), -(0.06 + 0.1 * this.N));
                this.d[8] = Math.clamp(-MenuPlayerToy.r(this.i) * 0.45, -0.6, 0.6) * this.N;
                d10 = 1.0;
                break;
            }
            case THROWN: {
                this.j += d * (double)(this.u ? 8 : 18);
                d7 = -6.0 - Math.clamp(this.E / d2 * 2.5, -35.0, 35.0);
                d8 = 0.2 * Math.sin(this.S * 3.0);
                d9 = 0.45 * this.N;
                d4 = 0.4 + 0.6 * this.N;
                this.b(-1.5 + 1.25 * d4 * Math.sin(this.j), 0.55 + 0.4 * Math.cos(this.j), -1.5 + 1.25 * d4 * Math.sin(this.j + Math.PI), -(0.55 + 0.4 * Math.cos(this.j + Math.PI)), 0.9 * d4 * Math.sin(this.j * 0.85), 0.12, -0.9 * d4 * Math.sin(this.j * 0.85), -0.12);
                d10 = 1.0;
                break;
            }
            case DOWN: {
                d7 = 0.0;
                d8 = this.xc ? 0.4 * Math.sin(this.S * 3.2) : 0.12;
                d9 = -0.1;
                d4 = 0.25 * Math.sin(d5 * 30.0) * Math.exp(-d5 * 7.0);
                d3 = Math.clamp(Math.sin(this.i) * 1.4, -1.0, 1.0);
                double d11 = 1.0 - Math.abs(d3);
                double d12 = Math.max(0.0, d3);
                double d13 = Math.max(0.0, -d3);
                this.b(0.15 + d4, 0.65 * d11 - 1.25 * d12 + 0.1 * d13, 0.15 - d4, -0.65 * d11 + 1.25 * d13 - 0.1 * d12, d4, 0.25 * d11 - 0.3 * d12 + 0.08 * d13, -d4, -0.25 * d11 + 0.3 * d13 - 0.08 * d12);
                this.d[8] = this.xc ? 0.2 * Math.sin(this.S * 3.2 + 1.0) : 0.0;
                d10 = 1.0;
                break;
            }
            case RISING: {
                d7 = 0.0;
                d9 = 0.1;
                this.b(-0.5, 0.3, -0.5, -0.3, -0.2, 0.12, 0.2, -0.12);
                d10 = 1.0 - MenuPlayerToy.M(this.w / (Math.abs(this.R) > 2.2 ? 0.7 : 0.62));
                break;
            }
            case STEADYING: {
                d7 = -12.0;
                d8 = 0.55 * Math.sin(d5 * 17.0) * Math.exp(-d5 * 4.5);
                d9 = 0.1 * (1.0 - MenuPlayerToy.M(d5 / 0.55));
                d4 = 1.2 + 0.35 * Math.sin(d5 * 11.0) * Math.exp(-d5 * 2.5);
                this.b(-0.1, d4, -0.1, -d4, 0.0, 0.12, 0.0, -0.12);
                d10 = 1.0 - MenuPlayerToy.M((d5 - 0.2) / 0.3);
                break;
            }
            case RUNNING: {
                this.xI += d;
                d7 = this.U = this.F + ((double)(this.X < 0.0 ? -90 : 90) - this.F) * MenuPlayerToy.M(this.xI / 0.22);
                break;
            }
        }
        this.d[9] = d10;
        if (this.Y != MenuPlayerPresentation.Stage.RUNNING && this.Y != MenuPlayerPresentation.Stage.SETTLING) {
            this.U += (d7 - this.U) * -Math.expm1(-d * 9.0);
        }
        d4 = -Math.expm1(-d * 14.0);
        this.m += (d8 - this.m) * d4;
        this.L += (d9 - this.L) * d4;
        d3 = -Math.expm1(-d * 22.0);
        for (int i = 0; i < this.Q.length; ++i) {
            int n = i;
            this.Q[n] = this.Q[n] + (this.d[i] - this.Q[i]) * d3;
        }
        if (this.Y == MenuPlayerPresentation.Stage.HELD || this.Y == MenuPlayerPresentation.Stage.THROWN) {
            this.Z += (Math.min(1.0, d6 / 6.0) - this.Z) * d4;
            this.T += d6 * d * 2.0;
        } else if (this.Y != MenuPlayerPresentation.Stage.RUNNING) {
            this.Z += (0.0 - this.Z) * d4;
        }
    }

    private void b(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        this.d[0] = d;
        this.d[1] = d2;
        this.d[2] = d3;
        this.d[3] = d4;
        this.d[4] = d5;
        this.d[5] = d6;
        this.d[6] = d7;
        this.d[7] = d8;
    }

    private void P(MenuPlayerPresentation.Stage stage) {
        this.Y = stage;
        this.xI = 0.0;
        this.w = 0.0;
        this.O = 0.0;
    }

    static double lowest(double d) {
        double d2 = Math.cos(d);
        double d3 = Math.sin(d);
        double d4 = -1.7976931348623157E308;
        for (double[] dArray : c) {
            d4 = Math.max(d4, dArray[0] * d3 + dArray[1] * d2);
        }
        return d4;
    }

    private static double T(double d, double d2, double d3, double d4) {
        double d5 = Math.cos(d2);
        double d6 = Math.sin(d2);
        double d7 = Double.MAX_VALUE;
        double d8 = -1.7976931348623157E308;
        for (double[] dArray : c) {
            double d9 = (dArray[0] * d5 - dArray[1] * d6) * d3;
            d7 = Math.min(d7, d9);
            d8 = Math.max(d8, d9);
        }
        return Math.clamp(d, -d7, Math.max(-d7, d4 - d8));
    }

    double[][] hull(double d) {
        double d2 = Math.cos(this.i);
        double d3 = Math.sin(this.i);
        double[][] dArrayArray = new double[c.length][];
        for (int i = 0; i < c.length; ++i) {
            dArrayArray[i] = new double[]{this.e + (c[i][0] * d2 - c[i][1] * d3) * d, this.o + (c[i][0] * d3 + c[i][1] * d2) * d};
        }
        return dArrayArray;
    }

    private static double r(double d) {
        return Math.IEEEremainder(d, Math.PI * 2);
    }

    private static double M(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return d * d * d * (d * (d * 6.0 - 15.0) + 10.0);
    }
}

