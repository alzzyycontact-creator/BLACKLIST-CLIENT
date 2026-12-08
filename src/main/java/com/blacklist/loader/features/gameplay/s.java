/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

import net.minecraft.util.math.Vec3d;

public final class s {
    public static final double y = -0.03125;
    public static final int H = 80;
    public static final int h = 40;
    public static final int k = 2;
    public static final double x = 0.04;
    public static final double l = 0.02;
    private Vec3d b = Vec3d.ZERO;
    private int X;
    private int B;
    private int U;
    private double d;
    private boolean w;

    public void p(double d2, boolean bl) {
        this.X = bl || d2 < -0.03125 ? 0 : this.X + 1;
    }

    public Vec3d C(Vec3d vec3d, double d2, int n2, int n3, double d3, double d4, boolean bl) {
        double d5;
        Vec3d vec3d2 = new Vec3d(vec3d.x * d2, 0.0, vec3d.z * d2);
        if (n2 <= 0) {
            this.b = vec3d2;
        } else {
            Vec3d vec3d3 = vec3d2.subtract(this.b);
            double d6 = Math.max(d2, this.b.length()) / (double)n2;
            double d7 = vec3d3.length();
            this.b = d7 > d6 ? this.b.add(vec3d3.multiply(d6 / d7)) : vec3d2;
        }
        double d8 = d5 = n3 != 0 ? (double)n3 * d3 : -d4;
        if (n3 != 0) {
            this.d = 0.0;
        }
        if (!bl) {
            this.B = 0;
            this.d = 0.0;
        } else if (this.B == 0 && this.X >= 40) {
            this.B = 2;
            ++this.U;
        }
        boolean bl2 = this.w = this.B > 0;
        if (this.w) {
            --this.B;
            if (d5 > -0.04) {
                if (n3 == 0) {
                    this.d += d5 + 0.04;
                }
                d5 = -0.04;
            }
        } else if (n3 == 0 && this.d > 0.0) {
            double d9 = Math.min(this.d, 0.02);
            this.d -= d9;
            d5 += d9;
        }
        return new Vec3d(this.b.x, d5, this.b.z);
    }

    public void f() {
        this.b = Vec3d.ZERO;
    }

    public Vec3d w() {
        return this.b;
    }

    public int O() {
        return this.X;
    }

    public boolean e() {
        return this.w;
    }

    public int h() {
        return this.U;
    }
}

