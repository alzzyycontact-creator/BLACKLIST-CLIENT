/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

public final class b7 {
    public int e = 32;
    // Recovered sources omit the camera-follow smoothing rate; keep it configurable.
    public double followRate = 2.5;
    public double Y = 4.0;
    public double S = 14.0;
    public double uV = -2.0;
    public double wV = 7.0;
    public double x = 1.8;
    public double gV = 1.0;
    public double A = 0.3;
    public double B = 0.1;
    public double a = 1.0;
    public double b = 3.0;
    public double W = 1.2;
    public double m = 1.2;
    public double k = 24.0;
    public double jV = 18.0;
    public double R = 28.0;
    public double r = 0.9;
    public double L = 0.35;
    public boolean c = true;
    public boolean P = false;
    public boolean z = true;
    public int C = -2109441;
    public int H = -7873035;
    public g Z = com.blacklist.loader.features.render.b7.g.O;
    public j q = com.blacklist.loader.features.render.b7.j.a;
    public u O = com.blacklist.loader.features.render.b7.u.V;
    public f o = com.blacklist.loader.features.render.b7.f.l;
    public s G = com.blacklist.loader.features.render.b7.s.s;
    public w sV = com.blacklist.loader.features.render.b7.w.k;

    public double P() {
        return Math.min(this.Y, this.S);
    }

    public double k() {
        return Math.max(this.Y, this.S);
    }

    public double O() {
        return Math.min(this.uV, this.wV);
    }

    public double V() {
        return Math.max(this.uV, this.wV);
    }

    public static enum g {

        O,
        M;

    }

    public static enum j {

        a,
        l,
        F;

    }

    public static enum u {

        V,
        T,
        R;

    }

    public static enum f {

        l,
        z,
        p,
        M,
        W;

    }

    public static enum s {

        s,
        z,
        C;

    }

    public static enum w {

        h,
        k,
        t;

    }
}

