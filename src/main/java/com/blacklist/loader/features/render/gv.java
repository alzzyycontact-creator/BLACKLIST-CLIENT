/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ParticleContact$Hit
 *  com.blacklist.render.ParticleContact$Trace
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ParticleContact;
import net.minecraft.util.math.Vec3d;

public final class gv {
    public static final int m = 12;
    public static final int q = 48;
    public static final double F = 1.25;
    public static final double K = 4.5;
    private static final int o = 25;
    private final float[] V = new float[625];
    private final byte[] S = new byte[625];
    private final int[] W = new int[625];
    private final int M;
    private final int a;
    private final double X;
    private int i;
    private int e;

    public gv(Vec3d vec3d) {
        this.M = (int)Math.floor(vec3d.x);
        this.a = (int)Math.floor(vec3d.z);
        this.X = vec3d.y;
    }

    private int A(double d2, double d3) {
        int n2 = (int)Math.floor(d2) - this.M + 12;
        int n3 = (int)Math.floor(d3) - this.a + 12;
        return n2 < 0 || n3 < 0 || n2 >= 25 || n3 >= 25 ? -1 : n2 * 25 + n3;
    }

    public void c(double d2, double d3) {
        int n2 = this.A(d2, d3);
        if (n2 >= 0 && this.S[n2] == 0) {
            this.S[n2] = 1;
            this.W[this.e++] = n2;
        }
    }

    public void B(double d2, double d3, double d4) {
        int n2 = (int)Math.ceil(d4);
        for (int i2 = -n2; i2 <= n2; ++i2) {
            for (int i3 = -n2; i3 <= n2; ++i3) {
                if (!((double)(i2 * i2 + i3 * i3) <= (d4 + 0.75) * (d4 + 0.75))) continue;
                this.c(d2 + (double)i2, d3 + (double)i3);
            }
        }
    }

    public void I(ParticleContact.Trace trace, int n2) {
        while (this.i < this.e && n2-- > 0) {
            int n3 = this.W[this.i++];
            int n4 = n3 / 25 - 12;
            int n5 = n3 % 25 - 12;
            double d2 = (double)(this.M + n4) + 0.5;
            double d3 = (double)(this.a + n5) + 0.5;
            ParticleContact.Hit hit = trace == null ? null : trace.trace(new Vec3d(d2, this.X + 1.25, d3), new Vec3d(d2, this.X - 4.5, d3));
            this.V[n3] = hit != null && hit.normal().y > 0.5 ? (float)hit.point().y : Float.NaN;
            this.S[n3] = 2;
        }
    }

    public double x(double d2, double d3) {
        int n2 = this.A(d2, d3);
        return n2 < 0 || this.S[n2] != 2 ? Double.NaN : (double)this.V[n2];
    }

    public double z() {
        double d2 = this.x((double)this.M + 0.5, (double)this.a + 0.5);
        return Double.isNaN(d2) ? this.X : d2;
    }

    public int u() {
        return this.e - this.i;
    }
}

