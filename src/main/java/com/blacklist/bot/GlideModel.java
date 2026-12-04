/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.bot;

import net.minecraft.util.math.MathHelper;

public final class GlideModel {
    public static final double GRAVITY = 0.08;
    public static final double SLOW_FALLING_GRAVITY = 0.01;

    public static double lookX(float f, float f2) {
        return MathHelper.sin((double)(-f * ((float)Math.PI / 180))) * MathHelper.cos((double)(f2 * ((float)Math.PI / 180)));
    }

    public static double lookY(float f) {
        return -MathHelper.sin((double)(f * ((float)Math.PI / 180)));
    }

    public static double lookZ(float f, float f2) {
        return MathHelper.cos((double)(-f * ((float)Math.PI / 180))) * MathHelper.cos((double)(f2 * ((float)Math.PI / 180)));
    }

    public static void glide(Body body, double d) {
        double d2;
        double d3 = GlideModel.lookX(body.yaw, body.pitch);
        double d4 = GlideModel.lookZ(body.yaw, body.pitch);
        float f = body.pitch * ((float)Math.PI / 180);
        double d5 = Math.sqrt(d3 * d3 + d4 * d4);
        double d6 = Math.sqrt(body.vx * body.vx + body.vz * body.vz);
        double d7 = MathHelper.square((double)Math.cos(f));
        double d8 = body.vx;
        double d9 = body.vy + d * (-1.0 + d7 * 0.75);
        double d10 = body.vz;
        if (d9 < 0.0 && d5 > 0.0) {
            d2 = d9 * -0.1 * d7;
            d8 += d3 * d2 / d5;
            d9 += d2;
            d10 += d4 * d2 / d5;
        }
        if (f < 0.0f && d5 > 0.0) {
            d2 = d6 * (double)(-MathHelper.sin((double)f)) * 0.04;
            d8 += -d3 * d2 / d5;
            d9 += d2 * 3.2;
            d10 += -d4 * d2 / d5;
        }
        if (d5 > 0.0) {
            d8 += (d3 / d5 * d6 - d8) * 0.1;
            d10 += (d4 / d5 * d6 - d10) * 0.1;
        }
        body.vx = d8 * (double)0.99f;
        body.vy = d9 * (double)0.98f;
        body.vz = d10 * (double)0.99f;
    }

    public static void boost(Body body) {
        double d = GlideModel.lookX(body.yaw, body.pitch);
        double d2 = GlideModel.lookY(body.pitch);
        double d3 = GlideModel.lookZ(body.yaw, body.pitch);
        body.vx += d * 0.1 + (d * 1.5 - body.vx) * 0.5;
        body.vy += d2 * 0.1 + (d2 * 1.5 - body.vy) * 0.5;
        body.vz += d3 * 0.1 + (d3 * 1.5 - body.vz) * 0.5;
    }

    public static void move(Body body) {
        body.x += body.vx;
        body.y += body.vy;
        body.z += body.vz;
    }

    public static int boostTicks(int n) {
        return 10 * (1 + Math.max(0, n)) + 5;
    }

    public static float yawToward(double d, double d2, double d3, double d4) {
        return (float)Math.toDegrees(Math.atan2(-(d3 - d), d4 - d2));
    }

    public static float approach(float f, float f2, float f3) {
        float f4 = MathHelper.wrapDegrees((float)(f2 - f));
        float f5 = Math.min(Math.abs(f4), Math.max(0.5f, Math.min(f3, Math.abs(f4) * 0.45f)));
        return f + Math.copySign(f5, f4);
    }

    private GlideModel() {
    }

    public static final class Body {
        public double x;
        public double y;
        public double z;
        public double vx;
        public double vy;
        public double vz;
        public float yaw;
        public float pitch;

        public Body set(double d, double d2, double d3, double d4, double d5, double d6, float f, float f2) {
            this.x = d;
            this.y = d2;
            this.z = d3;
            this.vx = d4;
            this.vy = d5;
            this.vz = d6;
            this.yaw = f;
            this.pitch = f2;
            return this;
        }

        public Body copy(Body body) {
            return this.set(body.x, body.y, body.z, body.vx, body.vy, body.vz, body.yaw, body.pitch);
        }

        public double speed() {
            return Math.sqrt(this.vx * this.vx + this.vz * this.vz);
        }
    }
}

