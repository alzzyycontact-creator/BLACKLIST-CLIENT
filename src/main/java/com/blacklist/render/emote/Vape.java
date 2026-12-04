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

public final class Vape {
    public static final String MODEL = "vape";
    public static final double GRIP_X = -1.0;
    public static final double GRIP_Y = 10.2;
    public static final double GRIP_Z = -0.4;
    public static final float BACK = 4.7f;
    public static final float FRONT = 1.0f;
    public static final int FLOATS = 8;
    public static final int BODY_METAL = 0;
    public static final int PLATE = 1;
    public static final int SCREEN = 2;
    public static final int SCREEN_LIT = 3;
    public static final int BUTTON = 4;
    public static final int METAL = 5;
    public static final int GLASS = 6;
    public static final int CHIMNEY = 7;
    public static final int LIQUID = 8;
    public static final int TIP = 9;
    public static final int PALETTE = 16;
    public static final float[] SOLID = Vape.Z();
    public static final float[] TANK = Vape.c();
    public static final float[] LIT = Vape.x();

    private Vape() {
    }

    public static void place(MatrixStack matrixStack, double d, double d2, double d3, double d4) {
        matrixStack.translate(-0.0625, 0.6375, -0.025);
        Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationZYX((float)d3, (float)d2, (float)d));
        matrixStack.scale((float)d4, (float)d4, (float)d4);
    }

    private static float[] Z() {
        return new PropQuads(16).box(-0.65f, -0.6f, -1.0f, 1.35f, 0.6f, 2.2f, 0).box(0.35f, -0.68f, -0.7f, 1.2f, -0.6f, 1.9f, 1).box(-0.4f, 0.6f, -0.65f, 0.55f, 0.64f, 1.0f, 2).box(0.78f, 0.6f, 1.2f, 1.18f, 0.72f, 1.75f, 4).box(-0.5f, -0.5f, 2.2f, 0.5f, 0.5f, 2.35f, 5).box(0.78f, -0.32f, 2.2f, 1.2f, 0.32f, 2.42f, 5).box(-0.2f, -0.2f, 2.35f, 0.2f, 0.2f, 3.75f, 7).box(-0.48f, -0.48f, 2.36f, 0.48f, 0.48f, 3.0f, 8).box(-0.56f, -0.56f, 3.75f, 0.56f, 0.56f, 4.05f, 5).box(-0.26f, -0.26f, 4.05f, 0.26f, 0.26f, 4.7f, 9).build();
    }

    private static float[] c() {
        return new PropQuads(16).box(-0.53f, -0.53f, 2.35f, 0.53f, 0.53f, 3.75f, 6).build();
    }

    private static float[] x() {
        return new PropQuads(16).front(-0.4f, 0.55f, 0.66f, -0.65f, 1.0f, 3).front(0.78f, 1.18f, 0.74f, 1.2f, 1.75f, 3).build();
    }

    private static float s(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    public static float glow(float f) {
        float f2 = Vape.s(3.0f, 6.0f, f) * (1.0f - Vape.s(50.0f, 55.0f, f));
        float f3 = Vape.s(10.0f, 11.5f, f) * (1.0f - Vape.s(25.5f, 27.0f, f));
        return Math.clamp(f2 * (0.25f + 0.75f * f3), 0.0f, 1.0f);
    }
}

