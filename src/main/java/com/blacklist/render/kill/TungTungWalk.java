/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.render.kill;

import com.blacklist.cosmetic.SahurMesh;
import com.blacklist.render.kill.TungTungMesh;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class TungTungWalk {
    private static final Vector3f[] Y = new Vector3f[]{new Vector3f(-0.031f, 0.08f, -0.067f), new Vector3f(0.088f, 0.08f, -0.067f)};
    private static final Vector3f[] c = new Vector3f[]{new Vector3f(-0.038f, 0.002f, -0.068f), new Vector3f(0.096f, 0.002f, -0.068f)};
    private static final Vector3f[] n = new Vector3f[]{new Vector3f(0.001f, -0.105f, -0.062f), new Vector3f(0.055f, -0.105f, -0.062f)};
    private static final Vector3f[] z = new Vector3f[]{new Vector3f(-0.001f, -0.194f, -0.067f), new Vector3f(0.057f, -0.194f, -0.067f)};
    private static final float d = 0.002f;
    private static final float K = -0.194f;
    private static final float X = 0.9f;
    private static final float D = 0.7f;
    private final SahurMesh.Data F;
    private final SahurMesh.Data e;
    private final int[] J;
    private final float[] C;
    private final Matrix4f[] l = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
    private final Matrix4f[] I = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
    private final Vector3f h = new Vector3f();
    private final Vector3f Q = new Vector3f();
    private float Z;

    public TungTungWalk(SahurMesh.Data data) {
        TungTungMesh.Articulation articulation = TungTungMesh.walk(data);
        this.F = data;
        this.e = articulation.mesh();
        this.J = articulation.joints();
        this.C = (float[])this.e.vertices().clone();
    }

    public SahurMesh.Data source() {
        return this.F;
    }

    public SahurMesh.Data mesh() {
        return this.e;
    }

    public float[] vertices() {
        return this.C;
    }

    private static void B(Matrix4f matrix4f, Matrix4f matrix4f2, Vector3f vector3f, float f) {
        matrix4f.set((Matrix4fc)matrix4f2).translate((Vector3fc)vector3f).rotateX(f).translate(-vector3f.x, -vector3f.y, -vector3f.z);
    }

    private static float u(float f) {
        f = Math.clamp(f, 0.0f, 1.0f);
        return f * f * (3.0f - 2.0f * f);
    }

    public float[] pose(float f, float f2) {
        int n;
        float f3;
        float f4 = Math.clamp(f2, 0.0f, 1.0f);
        float f5 = f * 0.6662f;
        float f6 = (float)Math.cos(f5) * f4;
        float f7 = (float)Math.sin(f5) * f4;
        float[] fArray = new float[]{f6 * 0.9f, -f6 * 0.9f};
        float[] fArray2 = new float[]{-f6 * 0.7f, f6 * 0.7f};
        float[] fArray3 = new float[]{Math.max(0.0f, f7) * 0.9f, Math.max(0.0f, -f7) * 0.9f};
        Matrix4f matrix4f = new Matrix4f();
        for (int i = 0; i < 2; ++i) {
            f3 = -0.3f * f4 - (i == 0 ? Math.max(0.0f, fArray2[i]) : 0.0f);
            TungTungWalk.B(this.l[i], matrix4f, Y[i], fArray2[i]);
            TungTungWalk.B(this.I[i], this.l[i], c[i], f3);
            TungTungWalk.B(this.l[i + 2], matrix4f, TungTungWalk.n[i], fArray[i]);
            TungTungWalk.B(this.I[i + 2], this.l[i + 2], z[i], fArray3[i]);
        }
        float[] fArray4 = this.e.vertices();
        f3 = Float.POSITIVE_INFINITY;
        for (n = 0; n < this.J.length; ++n) {
            int n2 = n * 5;
            int n3 = this.J[n];
            float f8 = fArray4[n2];
            float f9 = fArray4[n2 + 1];
            float f10 = fArray4[n2 + 2];
            this.h.set(f8, f9, f10);
            if (n3 > 0) {
                boolean bl = n3 >= 3;
                int n4 = (n3 - 1) % 2 + (bl ? 2 : 0);
                this.Q.set((Vector3fc)this.h);
                this.l[n4].transformPosition(this.h);
                this.I[n4].transformPosition(this.Q);
                this.h.lerp((Vector3fc)this.Q, TungTungWalk.u(((bl ? -0.194f : 0.002f) + 0.013f - f9) / 0.026f));
                if (bl) {
                    f3 = Math.min(f3, this.h.y);
                }
            }
            this.C[n2] = this.h.x;
            this.C[n2 + 1] = this.h.y;
            this.C[n2 + 2] = this.h.z;
        }
        this.Z = Float.isFinite(f3) ? f3 - this.e.minimumY() : 0.0f;
        for (n = 1; n < this.C.length; n += 5) {
            int n5 = n;
            this.C[n5] = this.C[n5] - this.Z;
        }
        return this.C;
    }

    public Vector3f palm(boolean bl, Vector3f vector3f) {
        return this.I[bl ? 0 : 1].transformPosition(vector3f).sub(0.0f, this.Z, 0.0f);
    }
}

