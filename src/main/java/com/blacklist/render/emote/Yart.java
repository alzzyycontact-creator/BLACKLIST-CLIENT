/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.render.emote;

import com.blacklist.render.Poses;
import com.blacklist.render.emote.PropQuads;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class Yart {
    public static final String MODEL = "yart";
    public static final double GRIP_X = -1.0;
    public static final double GRIP_Y = 10.3;
    public static final double GRIP_Z = -1.2;
    public static final float BACK = 2.2f;
    public static final float FRONT = 3.3f;
    public static final int LIT_TICK = 6;
    public static final int FLOATS = 8;
    public static final int PAPER = 0;
    public static final int CRUTCH = 1;
    public static final int ASH = 2;
    public static final int EMBER = 3;
    public static final int GLOW = 4;
    public static final int PALETTE = 8;
    public static final float[] BODY = Yart.s();
    public static final float[] EMBER_SHELL = Yart.O();

    private Yart() {
    }

    public static void place(MatrixStack matrixStack, double d, double d2, double d3, double d4) {
        matrixStack.translate(-0.0625, 0.64375, -0.075);
        Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationZYX((float)d3, (float)d2, (float)d));
        matrixStack.scale((float)d4, (float)d4, (float)d4);
    }

    private static float[] s() {
        return new PropQuads(8).frustum(2.2f, 0.3f, 1.4f, 0.33f, 1, true, false).frustum(1.4f, 0.33f, -2.8f, 0.5f, 0, false, false).frustum(-2.8f, 0.5f, -3.3f, 0.46f, 2, false, true).build();
    }

    private static float[] O() {
        float f = 0.06f;
        return new PropQuads(8).frustum(-2.85f, 0.48f + f, -3.3f - f, 0.46f + f, 4, false, true).build();
    }

    private static float K(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    public static float glow(float f) {
        float f2 = 0.05f * (float)Math.sin(43.982297150257104 * (double)f / 64.0) + 0.03f * (float)Math.sin(81.68140899333463 * (double)f / 64.0 + 1.0);
        float f3 = Yart.K(5.0f, 9.0f, f) * (1.0f - Yart.K(52.0f, 57.0f, f));
        float f4 = Yart.K(10.0f, 12.5f, f) * (1.0f - Yart.K(24.5f, 27.0f, f));
        return Math.clamp(f3 * (0.45f + 0.55f * f4 + f2), 0.0f, 1.0f);
    }
}

