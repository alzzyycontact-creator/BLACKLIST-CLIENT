/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.EffectCurve
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.EffectCurve;
import java.util.Arrays;
import net.minecraft.util.math.Vec3d;

public final class ga {
    public static final int Y = 3;
    public static final int k = 256;
    private static final double y = 0.008333333333333333;
    private final Vec3d[][] L = new Vec3d[3][256];
    private final double[] v = new double[256];
    private final Vec3d[] O = new Vec3d[3];
    private int d;
    private int a;
    private double G = Double.NaN;
    private double H;
    private double K;
    private double z;
    private double R;

    public void clear() {
        this.a = 0;
        this.d = 0;
        this.G = Double.NaN;
        this.K = 0.0;
        Arrays.fill(this.O, null);
        for (Object[] objectArray : this.L) {
            Arrays.fill(objectArray, null);
        }
    }

    public void U(double d2, double d3, double d4, double d5) {
        if (!Double.isNaN(this.G) && (d2 < this.G || d2 - this.G > 1.0)) {
            this.clear();
        }
        if (Double.isNaN(this.G)) {
            this.G = this.H = d2;
            this.R = d2;
            this.z = d4;
            this.x(d2, this.K, d4);
        }
        double d6 = d2 - this.G;
        double d7 = this.K + d6 * d3 * Math.PI * 2.0;
        while (this.H + 0.008333333333333333 <= d2) {
            this.H += 0.008333333333333333;
            double d8 = d6 > 0.0 ? Math.clamp((this.H - this.G) / d6, 0.0, 1.0) : 1.0;
            this.x(this.H, this.K + (d7 - this.K) * d8, this.z + (d4 - this.z) * d8);
        }
        this.K = d7;
        for (int i2 = 0; i2 < 3; ++i2) {
            this.O[i2] = ga.c(this.K, d4, i2);
        }
        this.G = d2;
        this.z = d4;
        while (this.a > 0 && d2 - this.v[this.d] > d5) {
            this.d = (this.d + 1) % 256;
            --this.a;
        }
    }

    private void x(double d2, double d3, double d4) {
        if (this.a == 256) {
            this.d = (this.d + 1) % 256;
            --this.a;
        }
        int n2 = (this.d + this.a++) % 256;
        this.v[n2] = d2;
        for (int i2 = 0; i2 < 3; ++i2) {
            this.L[i2][n2] = ga.c(d3, d4, i2);
        }
    }

    private static Vec3d c(double d2, double d3, int n2) {
        double d4 = (double)n2 * Math.PI * 2.0 / 3.0;
        double d5 = d2 + d4;
        return new Vec3d(Math.cos(d5) * d3, 0.5 + 0.5 * Math.sin(d2 * 0.65 + d4), Math.sin(d5) * d3);
    }

    public int size() {
        return this.a;
    }

    public double I(double d2) {
        return Double.isNaN(this.G) ? 0.0 : EffectCurve.smooth((double)((d2 - this.R) / 0.15));
    }

    public Vec3d j(int n2) {
        return this.O[n2];
    }

    public Vec3d I(int n2, int n3) {
        return this.L[n2][(this.d + n3) % 256];
    }

    public double C(int n2) {
        return this.v[(this.d + n2) % 256];
    }

    public static double y(double d2, double d3) {
        return Math.min(d2, d3 / 8.0);
    }

    public static Vec3d H(Vec3d vec3d, Vec3d vec3d2, double d2, double d3) {
        double d4 = d3 * 3.2;
        return vec3d2.add(vec3d.x, d4 + vec3d.y * Math.max(0.0, d2 - d4 * 2.0), vec3d.z);
    }
}

