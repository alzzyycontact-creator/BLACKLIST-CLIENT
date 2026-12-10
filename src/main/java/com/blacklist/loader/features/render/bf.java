/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.Poses
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.bm;
import com.blacklist.render.Poses;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class bf {
    private static final Vector3f X = new Vector3f(0.0f, -0.375f, 0.21f);

    public static void f(MatrixStack matrixStack, int n2, float f2, float f3) {
        float f4 = Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
        float f5 = Float.isFinite(f3) ? Math.clamp(f3, 0.0f, 1.0f) : 0.0f;
        matrixStack.translate((float)n2 * 0.56f, -0.52f - f5 * 0.6f, -0.72f);
        float f6 = MathHelper.sqrt(f4);
        matrixStack.translate((float)n2 * -0.4f * MathHelper.sin(f6 * (float)Math.PI), 0.2f * MathHelper.sin(f6 * ((float)Math.PI * 2)), -0.2f * MathHelper.sin(f4 * (float)Math.PI));
        float f7 = MathHelper.sin(f4 * f4 * (float)Math.PI);
        float f8 = MathHelper.sin(f6 * (float)Math.PI);
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotationDegrees((float)n2 * (45.0f + f7 * -20.0f)));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotationDegrees((float)n2 * f8 * -20.0f));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotationDegrees(f8 * -80.0f));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotationDegrees(n2 * -45));
    }

    public static bm p(int n2, float f2, float f3) {
        MatrixStack matrixStack = new MatrixStack();
        bf.f(matrixStack, n2, f2, f3);
        matrixStack.translate((float)n2 * -0.25f, 0.35f, -0.18f);
        Quaternionf quaternionf = new Quaternionf().rotationXYZ((float)Math.toRadians(-50.0), 0.0f, (float)Math.toRadians(25.0));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)new Quaternionf(quaternionf.x, (float)n2 * quaternionf.y, (float)n2 * quaternionf.z, quaternionf.w));
        MatrixStack matrixStack2 = new MatrixStack();
        Poses.rotate((MatrixStack)matrixStack2, (Matrix4fc)matrixStack.peek().getPositionMatrix());
        // The knife meshes are authored at exactly two blocks tall now, twice the old
        // one-block size, so the first-person scale halves to keep the blade inside
        // the hand instead of swallowing the screen.
        matrixStack2.scale(0.36f, 0.36f, 0.36f);
        Poses.rotate((MatrixStack)matrixStack2, (Quaternionfc)RotationAxis.POSITIVE_Z.rotation((float)n2 * 0.1f));
        return new bm(new Matrix4f((Matrix4fc)matrixStack2.peek().getPositionMatrix()), new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()));
    }

    public static bm g(int n2, float f2, float f3) {
        Matrix4f matrix4f = bf.p(n2, 0.0f, f2).I();
        MatrixStack matrixStack = new MatrixStack();
        bf.f(matrixStack, n2, 0.0f, f2);
        matrixStack.translate((float)n2 * -0.25f, 0.35f, -0.18f);
        Quaternionf quaternionf = new Quaternionf().rotationXYZ((float)Math.toRadians(15.0), (float)Math.toRadians(-20.0), (float)Math.toRadians(15.0));
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)new Quaternionf(quaternionf.x, (float)n2 * quaternionf.y, (float)n2 * quaternionf.z, quaternionf.w));
        matrixStack.scale(0.36f * f3, 0.36f * f3, 0.36f * f3);
        return new bm(new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()), new Matrix4f((Matrix4fc)matrix4f));
    }

    static bm S(int n2, float f2, float f3) {
        bm bm2 = bf.g(n2, f2, f3);
        bm2.c().translateLocal(0.0f, -0.065f, 0.0f);
        bm2.I().translateLocal(0.0f, -0.065f, 0.0f);
        return bm2;
    }

    public static Matrix4f Q(float f2, float f3, float f4, float f5) {
        return new Matrix4f().translation(f2, f3, f4).rotateZ((float)Math.toRadians(f5)).translate(-f2, -f3, -f4);
    }

    public static float J(float f2) {
        float f3 = Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
        float f4 = bf.j(Math.clamp(f3 / 0.22f, 0.0f, 1.0f));
        float f5 = bf.j(Math.clamp((1.0f - f3) / 0.22f, 0.0f, 1.0f));
        return f4 * f5;
    }

    public static bm z(bm bm2, int n2, float f2, float f3) {
        float f4;
        float f5 = f4 = Float.isFinite(f3) ? Math.clamp(f3, 0.0f, 1.0f) : 0.0f;
        if (f4 <= 0.0f) {
            return bm2;
        }
        float f6 = Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
        Matrix4f matrix4f = bm2.c();
        Vector3f vector3f = matrix4f.transformPosition(new Vector3f((Vector3fc)X));
        Matrix3f matrix3f = bf.z(matrix4f.transformDirection(new Vector3f(0.0f, 0.0f, 1.0f)), matrix4f.transformDirection(new Vector3f(0.0f, -1.0f, 0.0f)));
        Vector3f vector3f2 = new Vector3f((float)n2 * 0.09f, -0.18f, -0.5f);
        Vector3f vector3f3 = new Vector3f((float)n2 * 0.72f, -0.5f, 0.48f);
        Matrix3f matrix3f2 = bf.z(new Vector3f((Vector3fc)vector3f2).negate().add(0.0f, 0.1f, 0.0f), vector3f3);
        Quaternionf quaternionf = new Quaternionf().setFromNormalized((Matrix3fc)matrix3f2.mul((Matrix3fc)matrix3f.transpose(new Matrix3f()), new Matrix3f()));
        Quaternionf quaternionf2 = new Quaternionf().slerp((Quaternionfc)quaternionf, f4);
        float f7 = Math.clamp((f6 - 0.22f) / 0.56f, 0.0f, 1.0f);
        float f8 = (float)Math.toRadians(11.0) * (float)Math.sin((double)f7 * Math.PI * 2.0);
        Vector3f vector3f4 = quaternionf2.transform(matrix4f.transformDirection(new Vector3f(0.0f, -1.0f, 0.0f)).normalize());
        quaternionf2.premul((Quaternionfc)new Quaternionf().rotationAxis((float)n2 * f8 * f4, (Vector3fc)vector3f4));
        float f9 = 0.012f * (float)Math.sin((double)f7 * Math.PI) * f4;
        Vector3f vector3f5 = new Vector3f((Vector3fc)vector3f).lerp((Vector3fc)vector3f2, f4).add(0.0f, f9, 0.0f);
        Matrix4f matrix4f2 = new Matrix4f().translation((Vector3fc)vector3f5).rotate((Quaternionfc)quaternionf2).translate(-vector3f.x, -vector3f.y, -vector3f.z);
        return new bm(new Matrix4f((Matrix4fc)matrix4f2).mul((Matrix4fc)bm2.c()), new Matrix4f((Matrix4fc)matrix4f2).mul((Matrix4fc)bm2.I()));
    }

    private static Matrix3f z(Vector3f vector3f, Vector3f vector3f2) {
        Vector3f vector3f3 = new Vector3f((Vector3fc)vector3f).normalize();
        Vector3f vector3f4 = new Vector3f((Vector3fc)vector3f2).sub((Vector3fc)new Vector3f((Vector3fc)vector3f3).mul(vector3f3.dot((Vector3fc)vector3f2))).normalize();
        return new Matrix3f((Vector3fc)vector3f3, (Vector3fc)vector3f4, (Vector3fc)new Vector3f((Vector3fc)vector3f3).cross((Vector3fc)vector3f4));
    }

    private static float j(float f2) {
        return f2 * f2 * f2 * (f2 * (f2 * 6.0f - 15.0f) + 10.0f);
    }

    public static void r(MatrixStack matrixStack, float f2) {
        matrixStack.translate(0.0f, -0.375f, 0.165f);
        matrixStack.scale(f2, f2, f2);
        matrixStack.translate(0.0f, 0.375f, -0.165f);
    }

    private bf() {
    }
}

