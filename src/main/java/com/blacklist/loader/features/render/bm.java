/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KnifeKind
 *  com.blacklist.render.Poses
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.features.render.g5;
import com.blacklist.loader.features.render.i;
import com.blacklist.render.Poses;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class bm {
    private final Matrix4f V;
    private final Matrix4f A;

    public bm(Matrix4f matrix4f, Matrix4f matrix4f2) {
        this.V = matrix4f;
        this.A = matrix4f2;
    }

    public static bm S(i i2, KnifeKind knifeKind, int n2, float f2, int n3, float f3) {
        MatrixStack matrixStack = new MatrixStack();
        i2.A().R(matrixStack, n2, f2, n3);
        float f4 = i2.E() * f3;
        matrixStack.translate((float)n3 * knifeKind.gripX * i2.E(), knifeKind.gripY * i2.E(), knifeKind.gripZ * i2.E());
        matrixStack.scale(f4, f4, f4);
        matrixStack.translate((float)(-n3) * knifeKind.gripX, -knifeKind.gripY, -knifeKind.gripZ);
        MatrixStack matrixStack2 = new MatrixStack();
        i2.j().R(matrixStack2, n2, f2, n3);
        if (i2.q() != null) {
            i2.q().X(matrixStack2, n2, f2, n3);
        }
        Quaternionf quaternionf = g5.r(i2, knifeKind);
        Vector3f vector3f = g5.y(i2, knifeKind, quaternionf, f3);
        Poses.rotate((MatrixStack)matrixStack2, (Quaternionfc)new Quaternionf(quaternionf.x, (float)n3 * quaternionf.y, (float)n3 * quaternionf.z, quaternionf.w));
        matrixStack2.translate((float)n3 * vector3f.x, vector3f.y, vector3f.z);
        return new bm(new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()), new Matrix4f((Matrix4fc)matrixStack2.peek().getPositionMatrix()));
    }




    public Matrix4f c() {
        return this.V;
    }

    public Matrix4f I() {
        return this.A;
    }
}

