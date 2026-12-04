/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.b7;
import com.blacklist.loader.features.render.b_;
import com.blacklist.loader.features.render.gf;
import com.blacklist.loader.features.render.n;
import com.blacklist.loader.features.render.re;
import java.util.Random;

public final class g6 {
    public static final int r = 96;
    private static final double g = 48.0;
    private final b_[] B = new b_[96];
    private final Random e;
    private final gf s;
    private re i;
    private boolean R;
    private double U;
    private double H;
    private double o;
    private double d;
    private int C;
    public double c;
    public double Y;
    public double Q;
    public double N;

    public g6(long l5, re re2) {
        this.e = new Random(l5);
        this.s = new gf(this.e);
        this.i = re2;
        for (int i2 = 0; i2 < 96; ++i2) {
            this.B[i2] = new b_();
        }
    }

    public b_[] G() {
        return this.B;
    }

    public double W() {
        return this.d;
    }

    public void C(re re2) {
        this.i = re2;
        this.j();
    }

    public void j() {
        ++this.C;
    }

    public void clear() {
        this.R = false;
        this.d = 0.0;
        this.N = 0.0;
        for (b_ b_2 : this.B) {
            b_2.T = false;
            b_2.L = b_.g.a;
            b_2.b = 0.0;
            b_2.j = 0.0;
            b_2.d = "";
        }
    }

    public static double U(double d2, double d3) {
        return -Math.expm1(-d2 * Math.max(0.0, d3));
    }

    public static double Q(double d2) {
        return Math.atan2(Math.sin(d2), Math.cos(d2));
    }

    public boolean q(b7 b72, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        boolean bl;
        d9 = Math.clamp(d9, 0.0, 0.1);
        double d10 = d2 - this.U;
        double d11 = d3 - this.H;
        double d12 = d4 - this.o;
        boolean bl2 = bl = this.R && d10 * d10 + d11 * d11 + d12 * d12 > 2304.0;
        if (!this.R || bl) {
            this.clear();
            this.c = d2;
            this.Y = d3;
            this.Q = d4;
            this.R = true;
            this.N = b72.Z == b7.g.M ? d5 : 0.0;
        }
        this.U = d2;
        this.H = d3;
        this.o = d4;
        double d13 = g6.U(b72.followRate, d9);
        this.c += (d2 - this.c) * d13;
        this.Y += (d3 - this.Y) * d13;
        this.Q += (d4 - this.Q) * d13;
        double d14 = b72.Z == b7.g.O ? 0.0 : d5;
        this.N = g6.Q(this.N + g6.Q(d14 - this.N) * g6.U(2.5, d9));
        this.d += d9;
        boolean bl3 = d7 * d7 + d8 * d8 > 1.0E-4;
        boolean bl4 = b72.O == b7.u.R || b72.O == b7.u.T && bl3;
        double d15 = (b72.O == b7.u.T ? Math.atan2(d7, d8) : d6) - this.N;
        int n2 = Math.clamp((long)b72.e, 0, 96);
        for (int i2 = 0; i2 < 96; ++i2) {
            b_ b_2 = this.B[i2];
            if (i2 >= n2 || b_2.S != this.C) {
                b_2.j();
            }
            if (b_2.L != b_.g.a) {
                n.q(b_2, b72, d9);
            }
            if (b_2.L != b_.g.a || i2 >= n2) continue;
            b_2.b -= d9;
            if (b_2.b > 0.0) continue;
            String string = this.i.M(this.d, this.e);
            if (string == null || string.isBlank()) {
                b_2.b = 0.1;
                continue;
            }
            if (!this.s.b(b_2, this.B, b72, this.e, d15, bl4)) {
                b_2.b = 0.75 + this.e.nextDouble() * 0.5;
                continue;
            }
            b_2.d = string;
            b_2.c = this.e.nextDouble() * 2.0 - 1.0;
            b_2.V = this.e.nextDouble() * Math.PI * 2.0;
            b_2.E = 0.5 + this.e.nextDouble() * 0.7;
            b_2.Q = this.e.nextDouble() * Math.PI * 2.0;
            b_2.I = (this.e.nextDouble() - 0.5) * 0.3;
            b_2.u = (this.e.nextDouble() - 0.5) * 0.16;
            b_2.j = 0.0;
            b_2.x = 0.0;
            b_2.q = 0.0;
            b_2.h = b72.k * (0.65 + this.e.nextDouble() * 0.7);
            b_2.S = this.C;
            b_2.T = true;
            b_2.L = b_.g.H;
            n.q(b_2, b72, 0.0);
        }
        return bl;
    }
}

