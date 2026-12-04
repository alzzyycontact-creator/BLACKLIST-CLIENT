/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.render.effect.weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class WeaponTrailHistory {
    public static final int MAX_SAMPLES = 64;
    private final Sample[] Z = new Sample[64];
    private int H;
    private int V;
    private int d;
    private long c;
    private boolean G;
    private double T = Double.NaN;
    private float W;
    private Object n;

    public int size() {
        return this.V;
    }

    public void clear() {
        Arrays.fill(this.Z, null);
        this.d = 0;
        this.V = 0;
        this.H = 0;
        this.G = false;
        this.T = Double.NaN;
        this.n = null;
    }

    public void expire(double d, double d2) {
        while (this.V > 0 && d - this.Z[this.H].time() > d2) {
            this.Z[this.H] = null;
            this.H = (this.H + 1) % 64;
            --this.V;
        }
    }

    public boolean capture(Object object, Vec3d vec3d, Vec3d vec3d2, double d, float f, boolean bl, double d2, int n) {
        Sample sample;
        boolean bl2;
        if (!(WeaponTrailHistory.Q(vec3d) && WeaponTrailHistory.Q(vec3d2) && Double.isFinite(d))) {
            this.clear();
            return false;
        }
        if (this.n != object || Double.isFinite(this.T) && (d < this.T || d - this.T > 0.25)) {
            this.clear();
            this.n = object;
        }
        this.T = d;
        this.expire(d, d2);
        while (this.V > Math.clamp((long)n, 4, 64)) {
            this.Z[this.H] = null;
            this.H = (this.H + 1) % 64;
            --this.V;
        }
        if (!bl || f <= 0.0f || f >= 1.0f) {
            this.G = false;
            return false;
        }
        boolean bl3 = bl2 = !this.G || f + 0.05f < this.W;
        if (bl2) {
            ++this.d;
        }
        this.G = true;
        this.W = f;
        Sample sample2 = sample = this.V > 0 ? this.at(this.V - 1) : null;
        if (sample != null && sample.stroke() == this.d) {
            double d3 = Math.max(vec3d.distanceTo(sample.root()), vec3d2.distanceTo(sample.tip()));
            if (d3 > 2.5) {
                this.clear();
                this.n = object;
                ++this.d;
                this.G = true;
            } else {
                double d4 = d - sample.time();
                if (d4 <= 1.0E-7 || d3 < 0.012 && d4 < 0.045) {
                    return false;
                }
                if (d3 < 0.001) {
                    return false;
                }
                int n2 = Math.clamp((long)((int)Math.ceil(d3 / 0.09)), 1, 6);
                for (int i = 1; i <= n2; ++i) {
                    double d5 = (double)i / (double)n2;
                    this.k(new Sample(sample.root().lerp(vec3d, d5), sample.tip().lerp(vec3d2, d5), sample.time() + d4 * d5, this.d, ++this.c), n);
                }
                return true;
            }
        }
        this.k(new Sample(vec3d, vec3d2, d, this.d, ++this.c), n);
        return true;
    }

    private void k(Sample sample, int n) {
        int n2 = Math.clamp((long)n, 4, 64);
        while (this.V >= n2) {
            this.Z[this.H] = null;
            this.H = (this.H + 1) % 64;
            --this.V;
        }
        this.Z[(this.H + this.V++) % 64] = sample;
    }

    public Sample at(int n) {
        return this.Z[(this.H + n) % 64];
    }

    public List<Sample> snapshot() {
        ArrayList<Sample> arrayList = new ArrayList<Sample>(this.V);
        for (int i = 0; i < this.V; ++i) {
            arrayList.add(this.at(i));
        }
        return List.copyOf(arrayList);
    }

    private static boolean Q(Vec3d vec3d) {
        return vec3d != null && Double.isFinite(vec3d.x + vec3d.y + vec3d.z);
    }

    public record Sample(Vec3d root, Vec3d tip, double time, int stroke, long serial) {
    }
}

