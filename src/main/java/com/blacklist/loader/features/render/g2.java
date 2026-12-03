/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.PlayerLikeEntity;

final class g2 {
    static final float s = 0.05f;
    static final float J = 0.12f;
    static final float y = 0.5f;
    static final float j = 1.2f;
    static final float T = 22.0f;
    static final float l = 40.0f;
    static final float u = 3.1f;
    static final float Y = 0.17f;
    static final float G = 3.5f;
    static final float c = 0.24f;
    static final float k = 1.1f;
    static final float i = 0.8f;
    static final float M = 1.1f;
    static final float q = 0.55f;
    static final float R = 0.6662f;
    private static final int o = 10;
    private static final double b = 2.0;
    private static final Map<PlayerLikeEntity, g2> N = new WeakHashMap<PlayerLikeEntity, g2>();
    final v E = new v(3.1f, 0.17f);
    final v v = new v(3.1f, 0.17f);
    final v K = new v(3.5f, 0.24f);
    final v m = new v(3.5f, 0.24f);
    private final v[] W = new v[]{this.E, this.v, this.K, this.m};
    private boolean w;
    private int t;
    private int C;
    private float g;
    private float D;
    private float L;
    private float h;

    g2() {
    }

    static void K(PlayerLikeEntity playerLikeEntity2, float f2, float f3, float[] fArray) {
        g2 g22 = N.computeIfAbsent(playerLikeEntity2, playerLikeEntity -> new g2());
        g22.x(playerLikeEntity2);
        g22.V(f2, f3, fArray);
    }

    private void x(PlayerLikeEntity playerLikeEntity) {
        int n2 = playerLikeEntity.age;
        double d2 = playerLikeEntity.getX() - playerLikeEntity.lastX;
        double d3 = playerLikeEntity.getY() - playerLikeEntity.lastY;
        double d4 = playerLikeEntity.getZ() - playerLikeEntity.lastZ;
        if (!this.w || n2 < this.t || n2 - this.t > 10 || d2 * d2 + d3 * d3 + d4 * d4 > 4.0) {
            if (this.w && n2 == this.t) {
                return;
            }
            this.C(n2, playerLikeEntity, d2, d3, d4);
            return;
        }
        if (n2 == this.t) {
            return;
        }
        while (this.t < n2 - 1) {
            this.C();
            ++this.t;
        }
        float f2 = (float)Math.toRadians(playerLikeEntity.bodyYaw);
        float f3 = (float)(-d2 * Math.sin(f2) + d4 * Math.cos(f2));
        float f4 = g2.j(playerLikeEntity);
        float f5 = playerLikeEntity.isInSneakingPose() ? -1.2f : 0.0f;
        float f6 = 1.92f * (float)d3 + (f4 - this.L) + (f5 - this.h);
        float f7 = 1.92f * f3;
        boolean bl = playerLikeEntity.hurtTime > this.C;
        this.C = playerLikeEntity.hurtTime;
        this.L = f4;
        this.h = f5;
        this.I(f6, f7, bl);
        this.t = n2;
    }

    private void C(int n2, PlayerLikeEntity playerLikeEntity, double d2, double d3, double d4) {
        this.w = true;
        this.t = n2;
        this.C = playerLikeEntity.hurtTime;
        this.L = g2.j(playerLikeEntity);
        this.h = playerLikeEntity.isInSneakingPose() ? -1.2f : 0.0f;
        float f2 = (float)Math.toRadians(playerLikeEntity.bodyYaw);
        this.g = 1.92f * (float)d3;
        this.D = 1.92f * (float)(-d2 * Math.sin(f2) + d4 * Math.cos(f2));
        for (v v2 : this.W) {
            v2.P();
        }
    }

    private static float j(PlayerLikeEntity playerLikeEntity) {
        return 0.5f * Math.min(1.0f, playerLikeEntity.limbAnimator.getSpeed()) * Math.abs((float)Math.sin(playerLikeEntity.limbAnimator.getAnimationProgress() * 0.6662f));
    }

    void I(float f2, float f3, boolean bl) {
        this.C();
        g2.p(this.E, this.K, f2 - this.g);
        g2.p(this.v, this.m, f3 - this.D);
        this.g = f2;
        this.D = f3;
        if (bl) {
            this.E.H += 22.0f;
            this.K.H += 22.0f;
            this.v.H -= 11.0f;
            this.m.H += 11.0f;
        }
    }

    private void C() {
        for (v v2 : this.W) {
            v2.Z(0.05f);
        }
    }

    private static void p(v v2, v v3, float f2) {
        float f3 = Math.clamp(-f2 / 0.05f, -40.0f, 40.0f);
        v2.H += f3;
        v3.H += f3;
    }

    void V(float f2, float f3, float[] fArray) {
        float f4 = Math.clamp(f2, 0.0f, 1.0f) * 0.05f;
        fArray[0] = g2.o(this.E.V(f4), 1.1f, f3);
        fArray[1] = g2.o(this.v.V(f4), 0.8f, f3);
        fArray[2] = g2.o(this.K.V(f4), 1.1f, f3);
        fArray[3] = g2.o(this.m.V(f4), 0.55f, f3);
    }

    static float o(float f2, float f3, float f4) {
        return f4 * f3 * (float)Math.tanh(f2 / f3);
    }

    static final class v {
        final float d;
        final float a;
        final float g;
        float I;
        float H;

        v(float f2, float f3) {
            this.d = (float)(Math.PI * 2 * (double)f2);
            this.a = f3;
            this.g = this.d * (float)Math.sqrt(1.0f - f3 * f3);
        }

        float V(float f2) {
            float f3 = this.a * this.d;
            float f4 = (float)Math.exp(-f3 * f2);
            return f4 * (this.I * (float)Math.cos(this.g * f2) + (this.H + f3 * this.I) / this.g * (float)Math.sin(this.g * f2));
        }

        void Z(float f2) {
            float f3 = this.a * this.d;
            float f4 = (float)Math.exp(-f3 * f2);
            float f5 = (float)Math.cos(this.g * f2);
            float f6 = (float)Math.sin(this.g * f2);
            float f7 = f4 * (this.I * f5 + (this.H + f3 * this.I) / this.g * f6);
            float f8 = f4 * (this.H * f5 - (f3 * this.H + this.d * this.d * this.I) / this.g * f6);
            this.I = f7;
            this.H = f8;
            if (Math.abs(this.I) < 1.0E-4f && Math.abs(this.H) < 0.001f) {
                this.H = 0.0f;
                this.I = 0.0f;
            }
        }

        void P() {
            this.H = 0.0f;
            this.I = 0.0f;
        }
    }
}

