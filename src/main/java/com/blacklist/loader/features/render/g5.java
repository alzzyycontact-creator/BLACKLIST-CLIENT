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
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.features.render.i;
import com.blacklist.render.Poses;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class g5 {
    public static final float r = 0.72f;
    public static final float x = (float)Math.toRadians(70.0);

    public static float K(KnifeKind knifeKind) {
        return knifeKind == KnifeKind.KARAMBIT ? Float.NaN : x;
    }

    public static float F(KnifeKind knifeKind) {
        return switch (knifeKind) {
            case BAYONET, M9, STILETTO, BUTTERFLY, KARAMBIT -> 7.5f;
            default -> 8.0f;
        };
    }

    public static float a(KnifeKind knifeKind) {
        return 0.0f;
    }

    public static Quaternionf r(i i2, KnifeKind knifeKind) {
        float f2 = g5.K(knifeKind);
        float[] fArray = i2.A().idle()[0];
        float[] fArray2 = i2.j().idle()[0];
        Quaternionf quaternionf = new Quaternionf(fArray2[3], fArray2[4], fArray2[5], fArray2[6]);
        Quaternionf quaternionf2 = new Quaternionf().rotateZ(0.1f);
        Vector3f vector3f = new Quaternionf(fArray[3], fArray[4], fArray[5], fArray[6]).transform(new Vector3f(0.0f, 1.0f, 0.0f));
        Vector3f vector3f2 = quaternionf.transform(quaternionf2.transform(new Vector3f(0.0f, 1.0f, 0.0f)));
        Vector3f vector3f3 = quaternionf.transform(quaternionf2.transform(new Vector3f(1.0f, 0.0f, 0.0f)));
        Vector3f vector3f4 = new Vector3f((Vector3fc)vector3f2).cross((Vector3fc)vector3f);
        Quaternionf quaternionf3 = new Quaternionf();
        if (!Float.isNaN(f2) && vector3f4.lengthSquared() > 1.0E-8f) {
            quaternionf3.fromAxisAngleRad((Vector3fc)vector3f4.normalize(), (float)Math.acos(Math.clamp(vector3f2.dot((Vector3fc)vector3f), -1.0f, 1.0f)) - f2);
        }
        quaternionf3.transform(vector3f2);
        quaternionf3.transform(vector3f3);
        Vector3f vector3f5 = new Vector3f((Vector3fc)vector3f).fma(-vector3f.dot((Vector3fc)vector3f2), (Vector3fc)vector3f2).normalize();
        if (vector3f3.dot((Vector3fc)vector3f5) < 0.0f) {
            vector3f3.negate();
        }
        Quaternionf quaternionf4 = new Quaternionf().fromAxisAngleRad((Vector3fc)vector3f2, (float)Math.atan2(new Vector3f((Vector3fc)vector3f3).cross((Vector3fc)vector3f5).dot((Vector3fc)vector3f2), vector3f3.dot((Vector3fc)vector3f5)));
        return new Quaternionf((Quaternionfc)quaternionf).conjugate().mul((Quaternionfc)quaternionf4).mul((Quaternionfc)quaternionf3).mul((Quaternionfc)quaternionf).normalize();
    }

    public static float l(KnifeKind knifeKind) {
        return switch (knifeKind) {
            case BAYONET, M9 -> -0.03f;
            case STILETTO -> -0.07f;
            case BUTTERFLY -> -0.09f;
            default -> 0.0f;
        };
    }

    public static Vector3f y(i i2, KnifeKind knifeKind, Quaternionf quaternionf, float f2) {
        float[] fArray = i2.A().idle()[0];
        float[] fArray2 = i2.j().idle()[0];
        Vector3f vector3f = new Quaternionf(fArray[3], fArray[4], fArray[5], fArray[6]).transform(new Vector3f(0.0f, g5.l(knifeKind) * i2.E() * f2, 0.0f));
        return new Quaternionf(fArray2[3], fArray2[4], fArray2[5], fArray2[6]).mul((Quaternionfc)quaternionf).conjugate().transform(vector3f);
    }

    public static void l(MatrixStack matrixStack, KnifeKind knifeKind, int n2, boolean bl) {
        double d2 = bl ? -0.5 : -1.0;
        double d3 = g5.F(knifeKind);
        matrixStack.translate((double)n2 * (5.0 - d2 * Math.cos(0.1) + d3 * Math.sin(0.1)) / 16.0, -(2.0 + d2 * Math.sin(0.1) + d3 * Math.cos(0.1)) / 16.0, -g5.a(knifeKind) / 16.0f);
    }

    public static Matrix4f G(Matrix4f matrix4f, KnifeKind knifeKind, int n2, boolean bl) {
        MatrixStack matrixStack = new MatrixStack();
        Poses.rotate((MatrixStack)matrixStack, (Matrix4fc)matrix4f);
        matrixStack.scale(0.72f, 0.72f, 0.72f);
        g5.l(matrixStack, knifeKind, n2, bl);
        matrixStack.translate((float)(n2 * -5) / 16.0f, 0.125f, 0.0f);
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotation((float)n2 * 0.1f));
        return new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix());
    }

    private g5() {
    }
}

