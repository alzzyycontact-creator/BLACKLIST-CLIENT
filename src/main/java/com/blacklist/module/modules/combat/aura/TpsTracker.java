/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.module.modules.combat.aura;

import java.util.Arrays;
import net.minecraft.util.math.MathHelper;

public final class TpsTracker {
    private static final float[] S = new float[20];
    private static int Y;
    private static long I;

    private TpsTracker() {
    }

    public static void onTimeUpdate() {
        long l = System.nanoTime();
        if (I != -1L) {
            float f = (float)(l - I) / 1.0E9f;
            TpsTracker.S[TpsTracker.Y % TpsTracker.S.length] = MathHelper.clamp((float)(20.0f / f), (float)0.0f, (float)20.0f);
            ++Y;
        }
        I = l;
    }

    public static void reset() {
        Arrays.fill(S, 0.0f);
        Y = 0;
        I = -1L;
    }

    public static float tps() {
        float f = 0.0f;
        float f2 = 0.0f;
        for (float f3 : S) {
            if (!(f3 > 0.0f)) continue;
            f += f3;
            f2 += 1.0f;
        }
        return MathHelper.clamp((float)(f / f2), (float)0.0f, (float)20.0f);
    }

    public static float effective() {
        float f = TpsTracker.tps();
        return Float.isFinite(f) && f > 0.0f ? f : 20.0f;
    }

    static {
        I = -1L;
    }
}

