/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.util.math.Vec3d;

public final class rl {
    public static final int z = 48;
    public static final int J = 800;
    private final Vec3d[] c = new Vec3d[47];
    private final double[] a = new double[47];
    private int v;
    private int f;
    private int L = -1;
    private Vec3d I;
    private Vec3d C;
    private Vec3d P;
    private double R = Double.NaN;

    public int size() {
        return this.v;
    }

    public void clear() {
        Arrays.fill(this.c, null);
        this.f = 0;
        this.v = 0;
        this.P = null;
        this.C = null;
        this.I = null;
        this.L = -1;
        this.R = Double.NaN;
    }

    public void p(Vec3d vec3d, boolean bl, double d2, double d3) {
        if (!Double.isFinite(d2) || !Double.isFinite(vec3d.x + vec3d.y + vec3d.z)) {
            this.clear();
            return;
        }
        if (Double.isFinite(this.R) && (d2 < this.R || this.I != null && this.I.squaredDistanceTo(vec3d) > 9.0)) {
            this.clear();
        }
        this.R = d2;
        this.I = vec3d;
        for (int i2 = 0; i2 < this.c.length; ++i2) {
            if (this.c[i2] == null || !(d2 - this.a[i2] >= d3)) continue;
            this.c[i2] = null;
            --this.v;
        }
        Vec3d vec3d2 = this.P = bl ? vec3d : null;
        if (!bl) {
            this.C = null;
            return;
        }
        if (this.C != null && this.C.squaredDistanceTo(vec3d) < 0.2025 && this.c[this.L] != null) {
            this.a[this.L] = d2;
            return;
        }
        if (this.c[this.f] == null) {
            ++this.v;
        }
        this.c[this.f] = vec3d;
        this.a[this.f] = d2;
        this.L = this.f;
        this.f = (this.f + 1) % this.c.length;
        this.C = vec3d;
    }

    public void h(ByteBuffer byteBuffer, Vec3d vec3d, Vec3d vec3d2, double d2, double d3, boolean bl) {
        int n2;
        float f2;
        float f3;
        int n3 = 0;
        float f4 = f3 = Float.POSITIVE_INFINITY;
        float f5 = f2 = Float.NEGATIVE_INFINITY;
        int n4 = byteBuffer.position();
        byteBuffer.position(n4 + 32);
        for (n2 = -1; n2 < this.c.length; ++n2) {
            Vec3d vec3d3 = n2 < 0 ? (this.P == null ? null : vec3d2) : this.c[n2];
            float f6 = n2 < 0 ? 1.0f : (float)Math.clamp(1.0 - (d2 - this.a[n2]) / Math.max(0.1, d3), 0.0, 1.0);
            float f7 = f6 = f6 >= 0.35f ? 1.0f : f6 / 0.35f;
            if (!bl || vec3d3 == null || f6 <= 0.0f || vec3d3.squaredDistanceTo(vec3d) > 9216.0) continue;
            float f8 = (float)(vec3d3.x - vec3d.x);
            float f9 = (float)(vec3d3.y - vec3d.y);
            float f10 = (float)(vec3d3.z - vec3d.z);
            byteBuffer.putFloat(f8).putFloat(f9).putFloat(f10).putFloat(f6);
            f3 = Math.min(f3, f8);
            f2 = Math.max(f2, f8);
            f4 = Math.min(f4, f10);
            f5 = Math.max(f5, f10);
            ++n3;
        }
        for (n2 = n3; n2 < 48; ++n2) {
            byteBuffer.putLong(0L).putLong(0L);
        }
        n2 = byteBuffer.position();
        byteBuffer.position(n4);
        byteBuffer.putFloat(n3).putFloat(0.0f).putFloat(0.0f).putFloat(0.0f);
        byteBuffer.putFloat(n3 == 0 ? 0.0f : f3 - 1.8f).putFloat(n3 == 0 ? 0.0f : f4 - 1.8f).putFloat(n3 == 0 ? 0.0f : f2 + 1.8f).putFloat(n3 == 0 ? 0.0f : f5 + 1.8f);
        byteBuffer.position(n2);
    }
}

