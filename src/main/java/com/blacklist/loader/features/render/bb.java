/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector2f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import org.joml.Vector2f;
import org.joml.Vector3f;

public final class bb {
    private static final double W = 19.0;
    private static final double y = 6.0;
    private static final double S = 1.2;
    static final float V = 0.095f;
    static final float P = 0.55f;
    private static final float r = -0.8f;
    private static final float E = 0.6f;
    private Object e;
    private boolean O;
    private int w;
    private double z;
    private double K;
    private double D;

    public void clear() {
        this.e = null;
        this.O = false;
        this.D = 0.0;
        this.K = 0.0;
    }

    public float i(Object object, boolean bl, int n2, double d2) {
        boolean bl2;
        boolean bl3 = bl2 = object != this.e;
        if (bl2) {
            this.clear();
            this.e = object;
        }
        boolean bl4 = bl && (bl2 ? n2 <= 0 : !this.O || n2 < this.w);
        this.O = bl;
        this.w = n2;
        double d3 = Math.max(0.0, d2 - this.z);
        double d4 = 0.0;
        double d5 = 0.0;
        if (d3 < 1.2 && (this.K != 0.0 || this.D != 0.0)) {
            double d6 = Math.exp(-6.0 * d3);
            double d7 = Math.cos(19.0 * d3);
            double d8 = Math.sin(19.0 * d3);
            double d9 = (this.D + 6.0 * this.K) / 19.0;
            d4 = d6 * (this.K * d7 + d9 * d8);
            d5 = d6 * 19.0 * (d9 * d7 - this.K * d8) - 6.0 * d4;
        }
        if (bl4) {
            this.K = d4;
            this.D = Math.clamp(d5 + 34.0, -42.0, 42.0);
            this.z = d2;
        }
        return (float)Math.clamp(d4, -1.2, 1.2);
    }

    static Vector2f n(float f2, float f3, float f4) {
        float f5 = Math.clamp((f4 - 0.025f) / 0.6f, 0.0f, 1.0f);
        float f6 = -0.8f * f2 + 0.62f * f5 * (float)Math.sin(f3 - 0.7f);
        float f7 = 0.6f * f2 + 0.27f * f5 * (float)Math.sin(f3 * 2.0f - 1.1f);
        return new Vector2f(f6, f7);
    }

    static void n(float f2, float f3, float f4, Vector3f vector3f, Vector3f vector3f2) {
        if (vector3f.y <= 0.095f || f2 < 1.0E-5f) {
            return;
        }
        float f5 = vector3f.y - 0.095f;
        float f6 = f2 * f5;
        float f7 = (float)Math.sin(f6);
        float f8 = (float)Math.cos(f6);
        float f9 = (float)Math.sin(f6 * 0.5f);
        float f10 = f3 * vector3f.x + f4 * vector3f.z;
        float f11 = 2.0f * f9 * f9 / f2 + f10 * (f8 - 1.0f);
        vector3f.set(vector3f.x + f3 * f11, 0.095f + f7 / f2 - f10 * f7, vector3f.z + f4 * f11);
        float f12 = f3 * vector3f2.x + f4 * vector3f2.z;
        float f13 = vector3f2.y / (1.0f - f2 * f10);
        float f14 = f13 * f7 + f12 * (f8 - 1.0f);
        vector3f2.set(vector3f2.x + f3 * f14, f13 * f8 - f12 * f7, vector3f2.z + f4 * f14).normalize();
    }
}

