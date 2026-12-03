/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public interface CameraReturn {
    public static final float SETTLED = 0.15f;

    public float[] step(float var1, float var2, float var3, float var4, double var5, boolean var7, float var8);

    public void mark();

    public String summary();

    public static boolean settled(float f, float f2, float f3, float f4, float f5) {
        float f6 = Math.max(0.15f, f5);
        return Math.abs(MathHelper.wrapDegrees((float)(f3 - f))) <= f6 && Math.abs(f4 - f2) <= f6;
    }

    public static float mouseStep() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.options == null || minecraftClient.options.getMouseSensitivity() == null) {
            return 0.00405f;
        }
        double d = (Double)minecraftClient.options.getMouseSensitivity().getValue();
        double d2 = d * (double)0.6f + (double)0.2f;
        return (float)(d2 * d2 * d2 * (double)1.2f);
    }
}

