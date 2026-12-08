/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import net.minecraft.util.math.MathHelper;

public final class CrystalAim {
    private long J = Long.MIN_VALUE;
    private int K;

    public static float[] step(float f, float f2, float f3, float f4, double d) {
        float f5;
        float f6 = MathHelper.wrapDegrees((float)(f3 - f));
        double d2 = Math.hypot(f6, f5 = MathHelper.clamp((float)f4, (float)-90.0f, (float)90.0f) - f2);
        double d3 = d2 == 0.0 ? 1.0 : Math.min(1.0, Math.max(1.0, d) / d2);
        return new float[]{f + (float)((double)f6 * d3), MathHelper.clamp((float)(f2 + (float)((double)f5 * d3)), (float)-90.0f, (float)90.0f)};
    }

    public void sample(long l, boolean bl) {
        if (l == this.J) {
            return;
        }
        this.K = bl ? (this.J == l - 1L ? Math.min(5, this.K + 1) : 1) : 0;
        this.J = l;
    }

    public boolean ready(long l, int n) {
        return l == this.J && this.K >= Math.max(1, n);
    }

    public void clear() {
        this.J = Long.MIN_VALUE;
        this.K = 0;
    }
}

