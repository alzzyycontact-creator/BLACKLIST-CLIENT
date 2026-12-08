/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.cosmetic.SahurMesh$Data
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.cosmetic.SahurMesh;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class r2 {
    public static Matrix4f G(Matrix4f matrix4f, SahurMesh.Data data, float f2, float f3, float f4, float f5, float f6, boolean bl) {
        float f7 = 1.8f / data.height() * f6;
        return matrix4f.identity().translate(f2, f3, f4).rotateY(-f5).scale(f7, f7 * (bl ? 0.8333334f : 1.0f), f7).translate(0.0f, -data.minimumY(), 0.0f);
    }

    public static Vector3f G(boolean bl) {
        return bl ? new Vector3f(-0.035f, -0.1025f, -0.03f) : new Vector3f(0.066f, -0.105f, -0.053f);
    }

    public static Vector3f D(SahurMesh.Data data, Vector3f vector3f, float f2, boolean bl) {
        float f3 = 1.8f / data.height() * f2;
        return new Vector3f(vector3f.x * f3, (vector3f.y - data.minimumY()) * f3 * (bl ? 0.8333334f : 1.0f), vector3f.z * f3);
    }

    public static Vector3f g(SahurMesh.Data data, boolean bl, float f2, boolean bl2) {
        return r2.D(data, r2.G(bl), f2, bl2);
    }

    public static void l(MatrixStack matrixStack, SahurMesh.Data data, boolean bl, float f2, boolean bl2, float f3) {
        r2.h(matrixStack, data, bl, r2.G(bl), f2, bl2, f3);
    }

    public static void h(MatrixStack matrixStack, SahurMesh.Data data, boolean bl, Vector3f vector3f, float f2, boolean bl2, float f3) {
        Vector3f vector3f2 = r2.D(data, vector3f, f2, bl2);
        float f4 = f3 * 0.9375f;
        matrixStack.translate(vector3f2.x / f4, 1.501 - (double)((vector3f2.y + (bl2 ? f3 * 0.125f : 0.0f)) / f4), -vector3f2.z / f4);
        matrixStack.translate((float)(bl ? 1 : -1) / 16.0f, -0.625f, 0.125f);
    }

    private r2() {
    }
}

