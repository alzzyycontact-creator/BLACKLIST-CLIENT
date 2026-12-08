/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KnifeKind
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.features.render.bm;
import com.blacklist.loader.features.render.i;
import com.blacklist.loader.features.render.j;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class gn {
    public static final double i = 0.08;
    private i z;
    private int n;
    private int D;
    private float F;
    private double s = Double.NaN;
    private double I = Double.NEGATIVE_INFINITY;
    private Matrix4f[] N;
    private Matrix4f[] T;

    public void clear() {
        this.z = null;
        this.T = null;
        this.N = null;
        this.s = Double.NaN;
        this.I = Double.NEGATIVE_INFINITY;
    }

    public Matrix4f[] K(i i2, KnifeKind knifeKind, j.p p2, int n2, float f2, double d2) {
        boolean bl;
        boolean bl2 = bl = this.z != i2 || this.n != n2 || this.F != f2 || !Double.isFinite(d2) || !Double.isFinite(this.s) || d2 < this.s || d2 - this.s > 0.5;
        if (bl) {
            this.clear();
            this.z = i2;
            this.n = n2;
            this.F = f2;
            this.N = gn.q(i2.Z().size() + 2);
            this.T = gn.q(this.N.length);
        } else if (p2.C || d2 - this.I < 0.08 && p2.T != this.D) {
            for (int i3 = 0; i3 < this.N.length; ++i3) {
                this.T[i3].set((Matrix4fc)this.N[i3]);
            }
            this.I = d2;
        }
        bm bm2 = bm.S(i2, knifeKind, p2.T, p2.f, n2, f2);
        this.N[0].set((Matrix4fc)bm2.c());
        this.N[1].set((Matrix4fc)bm2.I());
        MatrixStack matrixStack = new MatrixStack();
        for (int i4 = 0; i4 < i2.Z().size(); ++i4) {
            matrixStack.push();
            i2.Z().get(i4).L(matrixStack, p2.T, p2.f, n2);
            this.N[i4 + 2].set((Matrix4fc)matrixStack.peek().getPositionMatrix());
            matrixStack.pop();
        }
        float f3 = (float)Math.clamp((d2 - this.I) / 0.08, 0.0, 1.0);
        if (f3 < 1.0f) {
            f3 = 1.0f - (1.0f - f3) * (1.0f - f3);
            Matrix4f matrix4f = new Matrix4f((Matrix4fc)this.N[0]).invert().mul((Matrix4fc)this.N[1]);
            Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)this.T[0]).invert().mul((Matrix4fc)this.T[1]);
            gn.v(matrix4f2, matrix4f, f3);
            gn.v(this.T[0], this.N[0], f3);
            this.N[1].set((Matrix4fc)this.N[0]).mul((Matrix4fc)matrix4f);
            for (int i5 = 2; i5 < this.N.length; ++i5) {
                gn.v(this.T[i5], this.N[i5], f3);
            }
        }
        this.s = d2;
        this.D = p2.T;
        return this.N;
    }

    private static Matrix4f[] q(int n2) {
        Matrix4f[] matrix4fArray = new Matrix4f[n2];
        for (int i2 = 0; i2 < n2; ++i2) {
            matrix4fArray[i2] = new Matrix4f();
        }
        return matrix4fArray;
    }

    private static void v(Matrix4f matrix4f, Matrix4f matrix4f2, float f2) {
        Vector3f vector3f = matrix4f.getTranslation(new Vector3f()).lerp((Vector3fc)matrix4f2.getTranslation(new Vector3f()), f2);
        Quaternionf quaternionf = matrix4f.getUnnormalizedRotation(new Quaternionf()).normalize().slerp((Quaternionfc)matrix4f2.getUnnormalizedRotation(new Quaternionf()).normalize(), f2);
        Vector3f vector3f2 = matrix4f.getScale(new Vector3f()).lerp((Vector3fc)matrix4f2.getScale(new Vector3f()), f2);
        matrix4f2.translationRotateScale((Vector3fc)vector3f, (Quaternionfc)quaternionf, (Vector3fc)vector3f2);
    }
}

