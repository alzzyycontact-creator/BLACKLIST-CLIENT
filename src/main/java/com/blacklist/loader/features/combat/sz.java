/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.util.math.MathHelper;

public final class sz {
    private float F;
    private float o;
    private int b = Integer.MIN_VALUE;
    private float[] X;

    public void clear() {
        this.o = 0.0f;
        this.F = 0.0f;
        this.b = Integer.MIN_VALUE;
        this.X = null;
    }

    public float[] S(int n2, float f2, float f3, float f4, float f5, double d2) {
        if (n2 == this.b && this.X != null) {
            return (float[])this.X.clone();
        }
        if (n2 - this.b != 1) {
            this.o = 0.0f;
            this.F = 0.0f;
        }
        this.b = n2;
        float f6 = (float)Math.clamp(d2, 30.0, 360.0) / 20.0f;
        float f7 = f6 / 4.0f;
        float f8 = MathHelper.wrapDegrees(f4 - f2);
        float f9 = MathHelper.clamp(f5, -90.0f, 90.0f) - f3;
        double d3 = Math.hypot(f8, f9);
        double d4 = Math.sqrt((double)(f7 * f7) + (double)(2.0f * f7) * d3) - (double)f7;
        double d5 = Math.min((double)f6, d4);
        float f10 = d3 < 1.0E-9 ? 0.0f : (float)(d5 / d3);
        this.F = sz.u(this.F, f8 * f10, f7);
        this.o = sz.u(this.o, f9 * f10, f7);
        double d6 = Math.hypot(this.F, this.o);
        if (d6 > (double)f6) {
            this.F = (float)((double)this.F * ((double)f6 / d6));
            this.o = (float)((double)this.o * ((double)f6 / d6));
        }
        float f11 = sz.X(f8, this.F);
        float f12 = sz.X(f9, this.o);
        if (f11 != this.F) {
            this.F = f11;
        }
        if (f12 != this.o) {
            this.o = f12;
        }
        this.X = new float[]{f2 + f11, MathHelper.clamp(f3 + f12, -90.0f, 90.0f)};
        return (float[])this.X.clone();
    }

    private static float u(float f2, float f3, float f4) {
        return f2 + MathHelper.clamp(f3 - f2, -f4, f4);
    }

    private static float X(float f2, float f3) {
        if (f2 == 0.0f) {
            return 0.0f;
        }
        return Math.signum(f2) == Math.signum(f3) && Math.abs(f3) > Math.abs(f2) ? f2 : f3;
    }
}

