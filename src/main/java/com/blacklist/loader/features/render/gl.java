/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.bx;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class gl {
    public static Matrix4f K(Matrix4f matrix4f, bx.r r10, float f2, float f3, float f4, float f5, float f6, float[] fArray, float f7) {
        matrix4f.identity().translate(f2, f3, f4).rotateY(-f5);
        if (f7 > 0.0f) {
            bx.E(matrix4f, fArray, f7);
        }
        return matrix4f.scale(f6 * 1.8f / r10.D());
    }

    public static void Y(MatrixStack matrixStack, bx.r r10, Vector3f vector3f, boolean bl, float f2, boolean bl2, float f3, float[] fArray, float f4) {
        float f5 = 1.8f / r10.D() * f2;
        float f6 = f3 * 0.9375f;
        Vector3f vector3f2 = new Vector3f(0.0f, bl2 ? f3 * 0.125f : 0.0f, 0.0f);
        if (bl2 && f4 > 0.0f) {
            bx.E(new Matrix4f(), fArray, f4).invert().transformDirection(vector3f2);
        }
        float f7 = vector3f.x * f5 + vector3f2.x;
        float f8 = vector3f.y * f5 + vector3f2.y;
        float f9 = vector3f.z * f5 + vector3f2.z;
        matrixStack.translate(f7 / f6, 1.501 - (double)(f8 / f6), -f9 / f6);
        matrixStack.translate((float)(bl ? 1 : -1) / 16.0f, -0.625f, 0.125f);
    }

    private gl() {
    }
}

