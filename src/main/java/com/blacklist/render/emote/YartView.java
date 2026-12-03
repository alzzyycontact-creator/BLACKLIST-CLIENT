/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Hand
 *  net.minecraft.util.Arm
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.render.emote;

import com.blacklist.module.modules.render.YartHit;
import com.blacklist.render.Poses;
import com.blacklist.render.emote.HitProp;
import com.blacklist.render.emote.YartRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class YartView {
    private static final float v = 0.75f;
    private static final float F = 3.0f;
    private static final float M = 4.0f;
    private static final int a = 0;
    private static final int o = 1;
    private static final int I = 2;
    private static final int e = 3;
    private static final int x = 4;
    private static final int H = 5;
    private static final float[][] N = new float[][]{{0.42f, -1.05f, -0.62f, -90.0f, 12.0f, 0.0f}, {0.38f, -0.37f, -0.68f, -86.0f, 14.0f, 6.0f}, {0.04f, -0.26f, -0.5f, -45.0f, 4.0f, 0.0f}};
    private static final float[][] k = new float[][]{{0.42f, -1.0f, -0.6f, 20.0f, -14.0f, 0.0f}, {0.36f, -0.33f, -0.62f, 22.0f, -16.0f, -8.0f}, {0.04f, -0.2f, -0.38f, 4.0f, -6.0f, 0.0f}};
    private static final float p = 1.0f;

    private YartView() {
    }

    private static float d(YartHit.View view) {
        float f = YartView.J(0.0f, 3.0f, view.age());
        float f2 = YartView.J(59.0f, 63.0f, view.age());
        return Math.max(0.0f, f - f2 - YartView.J(0.5f, 1.0f, view.exit()));
    }

    private static boolean w(YartHit.View view) {
        return view.age() >= 3.0f && view.age() < 59.0f && view.exit() < 0.5f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean render(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, float f, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        if (hand != Hand.field_5808 || abstractClientPlayerEntity != MinecraftClient.getInstance().player) {
            return false;
        }
        YartHit.View view = YartHit.view(f);
        if (view == null || !YartView.w(view) || !YartRenderer.ready(view.prop())) {
            return false;
        }
        int n2 = abstractClientPlayerEntity.getMainArm() == Arm.field_6183 ? 1 : -1;
        float[][] fArray = view.prop() == HitProp.VAPE ? N : k;
        float f2 = view.age();
        float[] fArray2 = YartView.m(fArray[0], fArray[2], YartView.J(3.0f, 10.0f, f2));
        fArray2 = YartView.m(fArray2, fArray[1], YartView.J(27.0f, 35.0f, f2));
        fArray2 = YartView.m(fArray2, fArray[0], Math.max(YartView.J(50.0f, 58.0f, f2), YartView.J(0.0f, 0.5f, view.exit())));
        float f3 = YartView.J(10.0f, 13.0f, f2) * (1.0f - YartView.J(24.0f, 27.0f, f2));
        float f4 = f3 * 0.012f * (float)(1.0 - Math.cos((double)(f2 - 10.0f) * 0.35));
        matrixStack.push();
        try {
            matrixStack.translate((float)n2 * fArray2[0], fArray2[1], fArray2[2] + f4);
            Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationY((float)Math.toRadians((float)n2 * fArray2[4])).rotateX((float)Math.toRadians(fArray2[3])).rotateZ((float)Math.toRadians((float)n2 * fArray2[5] + 180.0f)));
            matrixStack.scale(1.0f, 1.0f, 1.0f);
            YartRenderer.draw(view.prop(), matrixStack, orderedRenderCommandQueue, n, view.prop().glow(f2));
        }
        finally {
            matrixStack.pop();
        }
        return true;
    }

    public static void lower(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, float f, MatrixStack matrixStack) {
        if (hand != Hand.field_5808 || abstractClientPlayerEntity != MinecraftClient.getInstance().player) {
            return;
        }
        YartHit.View view = YartHit.view(f);
        if (view == null) {
            return;
        }
        float f2 = YartView.d(view);
        if (f2 > 0.0f) {
            matrixStack.translate(0.0f, -0.75f * f2, 0.0f);
        }
    }

    private static float[] m(float[] fArray, float[] fArray2, float f) {
        float[] fArray3 = new float[fArray.length];
        for (int i = 0; i < fArray.length; ++i) {
            fArray3[i] = fArray[i] + (fArray2[i] - fArray[i]) * f;
        }
        return fArray3;
    }

    private static float J(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }
}

