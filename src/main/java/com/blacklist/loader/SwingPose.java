/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.loader;

import net.minecraft.client.util.math.MatrixStack;

public interface SwingPose
extends AutoCloseable {
    public static final String[] MODES = new String[]{"Mode 1", "Mode 2", "Mode 3", "Mode 4", "Mode 5", "Module 1", "Module 2", "Module 3", "Module 4", "Module 5", "Module 6", "Module 7", "Module 8", "360", "Slant", "Triangle", "Shift", "Break", "Lunge", "Spear", "Down", "Jelly", "Shake"};

    public void context(Object var1, Object var2);

    public void swing(MatrixStack var1, String var2, boolean var3, float var4, Parameters var5);

    public void spin(MatrixStack var1, String var2, double var3);

    public void resetCycle();

    public void reset();

    @Override
    default public void close() {
        this.reset();
    }

    public record Parameters(float legacyStrength, float strength, float angle, float turn, float down, float distance, boolean smooth, float smoothAmount, float curve) {
    }
}

