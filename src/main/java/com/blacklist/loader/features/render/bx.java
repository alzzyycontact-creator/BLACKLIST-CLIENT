/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.emote.EmoteAnimation
 *  com.blacklist.render.emote.EmoteAnimation$Part
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.emote.EmoteAnimation;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class bx {
    public static final int H = 1112424753;
    public static final int G = 11;
    public static final int m = 8000;
    public static final int D = 6000;
    public static final int F = 0;
    public static final int P = 1;
    public static final int C = 2;
    public static final int I = 3;
    public static final int p = 4;
    public static final int J = 5;
    public static final int t = 6;
    public static final int Y = 7;
    public static final int b = 8;
    public static final int v = 9;
    public static final int l = 10;
    private static final byte[] R = new byte[]{-1, 0, 1, 1, 3, 1, 5, 0, 7, 0, 9};
    private static final int B = 10;
    private static final float[][] r = new float[][]{{0.0f, 0.0f, 0.0f}, {0.0f, 0.0f, 0.0f}, {-5.0f, 2.0f, 0.0f}, {5.0f, 2.0f, 0.0f}, {-1.9f, 12.0f, 0.1f}, {1.9f, 12.0f, 0.1f}};
    private static final float q = 0.05859375f;
    private static final float u = 0.35f;
    private static final float j = 0.8f;
    private static final float s = 0.48f;
    private final r c;
    private final float[] y = new float[EmoteAnimation.VALUES];
    private final float[] h = new float[EmoteAnimation.VALUES];
    private final float[] x = new float[176];
    private final Matrix4f[] g = new Matrix4f[11];
    private final float[] N;
    private final float[] n;
    private final float[] i;
    private final int[] M;
    private final int[] L;
    private final Matrix4f Z = new Matrix4f();
    private final Matrix4f A = new Matrix4f();
    private final Vector3f z = new Vector3f();
    private final float V;
    private float k = -1.0f;
    private float f;
    private boolean w;

    public static r L(InputStream inputStream) throws IOException {
        int n2;
        int n3;
        int n4;
        int n5;
        if (inputStream == null) {
            throw new IOException("Banana mesh missing");
        }
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        if (dataInputStream.readInt() != 1112424753) {
            throw new IOException("Invalid Banana mesh header");
        }
        if (dataInputStream.readInt() != 11) {
            throw new IOException("Unexpected Banana bone count");
        }
        float[] fArray = new float[33];
        for (int i2 = 0; i2 < 11; ++i2) {
            if (dataInputStream.readByte() != R[i2]) {
                throw new IOException("Unexpected Banana bone hierarchy");
            }
            for (n5 = 0; n5 < 3; ++n5) {
                fArray[i2 * 3 + n5] = bx.N(dataInputStream.readFloat());
            }
        }
        float[] fArray2 = new float[6];
        for (n5 = 0; n5 < fArray2.length; ++n5) {
            fArray2[n5] = bx.N(dataInputStream.readFloat());
        }
        n5 = dataInputStream.readInt();
        if (n5 < 3 || n5 > 8000) {
            throw new IOException("Invalid Banana vertex budget");
        }
        float[] fArray3 = new float[n5 * 3];
        float[] fArray4 = new float[n5 * 3];
        float[] fArray5 = new float[n5 * 2];
        float[] fArray6 = new float[n5 * 4];
        byte[] byArray = new byte[n5 * 4];
        float f2 = Float.POSITIVE_INFINITY;
        float f3 = Float.NEGATIVE_INFINITY;
        for (n4 = 0; n4 < n5; ++n4) {
            float f4;
            for (int i3 = 0; i3 < 3; ++i3) {
                fArray3[n4 * 3 + i3] = bx.N(dataInputStream.readFloat());
            }
            f2 = Math.min(f2, fArray3[n4 * 3 + 1]);
            f3 = Math.max(f3, fArray3[n4 * 3 + 1]);
            float f5 = 0.0f;
            for (n3 = 0; n3 < 3; ++n3) {
                f4 = dataInputStream.readFloat();
                if (!Float.isFinite(f4)) {
                    throw new IOException("Invalid Banana normal");
                }
                fArray4[n4 * 3 + n3] = f4;
                f5 += f4 * f4;
            }
            if (Math.abs(f5 - 1.0f) > 0.01f) {
                throw new IOException("Banana normal is not unit length");
            }
            for (n3 = 0; n3 < 2; ++n3) {
                f4 = dataInputStream.readFloat();
                if (!Float.isFinite(f4) || f4 < 0.0f || f4 > 1.0f) {
                    throw new IOException("Invalid Banana texture coordinate");
                }
                fArray5[n4 * 2 + n3] = f4;
            }
            for (n3 = 0; n3 < 4; ++n3) {
                int n6 = dataInputStream.readUnsignedByte();
                if (n6 >= 11) {
                    throw new IOException("Invalid Banana bone index");
                }
                byArray[n4 * 4 + n3] = (byte)n6;
            }
            n3 = 0;
            for (n2 = 0; n2 < 4; ++n2) {
                int n7 = dataInputStream.readUnsignedByte();
                n3 += n7;
                fArray6[n4 * 4 + n2] = (float)n7 / 255.0f;
            }
            if (n3 == 255) continue;
            throw new IOException("Banana weights must total 255");
        }
        n4 = dataInputStream.readInt();
        if (n4 < 3 || n4 % 3 != 0 || n4 > 18000) {
            throw new IOException("Invalid Banana triangle budget");
        }
        int[] nArray = new int[n4];
        for (n3 = 0; n3 < n4; ++n3) {
            n2 = dataInputStream.readUnsignedShort();
            if (n2 >= n5) {
                throw new IOException("Banana index out of range");
            }
            nArray[n3] = n2;
        }
        if (dataInputStream.read() != -1) {
            throw new IOException("Unexpected Banana mesh trailer");
        }
        if (Math.abs(f2) > 0.001f || f3 - f2 < 0.5f) {
            throw new IOException("Banana mesh must stand on y=0");
        }
        return new r(fArray, fArray2, fArray3, fArray4, fArray5, byArray, fArray6, nArray, f3 - f2);
    }

    private static float N(float f2) throws IOException {
        if (!Float.isFinite(f2) || Math.abs(f2) > 3.0f) {
            throw new IOException("Invalid Banana coordinate");
        }
        return f2;
    }

    public static float[] p(float[] fArray, float f2, float f3, float f4, float f5, float f6, boolean bl) {
        for (int i2 = 0; i2 < r.length; ++i2) {
            int n2 = i2 * 10;
            Arrays.fill(fArray, n2, n2 + 10, 0.0f);
            fArray[n2] = r[i2][0];
            fArray[n2 + 1] = r[i2][1];
            fArray[n2 + 2] = r[i2][2];
        }
        float f7 = Math.clamp(f3, 0.0f, 1.0f);
        float f8 = f2 * 0.6662f;
        float f9 = (float)Math.cos(f8) * f7;
        float f10 = (float)Math.sin(f8) * f7;
        bx.r(fArray, EmoteAnimation.Part.HEAD, 3, Math.clamp((float)Math.toRadians(f6) * 0.5f, -0.45f, 0.45f));
        bx.r(fArray, EmoteAnimation.Part.HEAD, 4, Math.clamp((float)Math.toRadians(f5), -1.3f, 1.3f));
        bx.r(fArray, EmoteAnimation.Part.RIGHT_ARM, 3, -f9 * 0.7f);
        bx.r(fArray, EmoteAnimation.Part.LEFT_ARM, 3, f9 * 0.7f);
        bx.r(fArray, EmoteAnimation.Part.RIGHT_LEG, 3, f9 * 0.9f);
        bx.r(fArray, EmoteAnimation.Part.LEFT_LEG, 3, -f9 * 0.9f);
        bx.r(fArray, EmoteAnimation.Part.RIGHT_LEG, 6, Math.max(0.0f, f10) * 0.9f);
        bx.r(fArray, EmoteAnimation.Part.LEFT_LEG, 6, Math.max(0.0f, -f10) * 0.9f);
        float f11 = (float)Math.cos(f4 * 0.09f) * 0.05f + 0.05f;
        float f12 = (float)Math.sin(f4 * 0.067f) * 0.05f;
        bx.e(fArray, EmoteAnimation.Part.RIGHT_ARM, 5, f11);
        bx.e(fArray, EmoteAnimation.Part.RIGHT_ARM, 3, f12);
        bx.e(fArray, EmoteAnimation.Part.LEFT_ARM, 5, -f11);
        bx.e(fArray, EmoteAnimation.Part.LEFT_ARM, 3, -f12);
        if (bl) {
            bx.r(fArray, EmoteAnimation.Part.TORSO, 3, 0.5f);
            bx.e(fArray, EmoteAnimation.Part.RIGHT_ARM, 3, 0.4f);
            bx.e(fArray, EmoteAnimation.Part.LEFT_ARM, 3, 0.4f);
            bx.e(fArray, EmoteAnimation.Part.RIGHT_LEG, 3, -0.8f);
            bx.e(fArray, EmoteAnimation.Part.LEFT_LEG, 3, -0.8f);
            bx.e(fArray, EmoteAnimation.Part.RIGHT_LEG, 6, 0.8f);
            bx.e(fArray, EmoteAnimation.Part.LEFT_LEG, 6, 0.8f);
        }
        return fArray;
    }

    public static void D(float[] fArray, float[] fArray2, float f2) {
        if (f2 <= 0.0f) {
            return;
        }
        for (int i2 = 0; i2 < r.length; ++i2) {
            for (int i3 = 0; i3 <= 6; ++i3) {
                int n2 = i2 * 10 + i3;
                float f3 = fArray2[n2];
                if (Float.isNaN(f3)) {
                    if (i3 != 6 || !EmoteAnimation.limb((EmoteAnimation.Part)EmoteAnimation.Part.values()[i2]) || !bx.t(fArray2)) continue;
                    int n3 = n2;
                    fArray[n3] = fArray[n3] - fArray[n2] * f2;
                    continue;
                }
                int n4 = n2;
                fArray[n4] = fArray[n4] + (f3 - fArray[n2]) * f2;
            }
        }
    }

    private static boolean t(float[] fArray) {
        for (EmoteAnimation.Part part : new EmoteAnimation.Part[]{EmoteAnimation.Part.RIGHT_ARM, EmoteAnimation.Part.LEFT_ARM, EmoteAnimation.Part.RIGHT_LEG, EmoteAnimation.Part.LEFT_LEG}) {
            if (Float.isNaN(fArray[part.ordinal() * 10 + 6])) continue;
            return true;
        }
        return false;
    }

    public static Matrix4f E(Matrix4f matrix4f, float[] fArray, float f2) {
        int n2 = EmoteAnimation.Part.BODY.ordinal() * 10;
        float f3 = bx.G(fArray[n2], f2);
        float f4 = bx.G(fArray[n2 + 1], f2);
        float f5 = bx.G(fArray[n2 + 2], f2);
        return matrix4f.translate(-f3, f4 + 0.7f, -f5).rotateZ(-bx.G(fArray[n2 + 5], f2)).rotateY(bx.G(fArray[n2 + 4], f2)).rotateX(-bx.G(fArray[n2 + 3], f2)).translate(0.0f, -0.7f, 0.0f);
    }

    private static float G(float f2, float f3) {
        return Float.isNaN(f2) ? 0.0f : f2 * f3;
    }

    private static void r(float[] fArray, EmoteAnimation.Part part, int n2, float f2) {
        fArray[part.ordinal() * 10 + n2] = f2;
    }

    private static void e(float[] fArray, EmoteAnimation.Part part, int n2, float f2) {
        int n3 = part.ordinal() * 10 + n2;
        fArray[n3] = fArray[n3] + f2;
    }

    public bx(r r10) {
        int n2;
        this.c = r10;
        for (n2 = 0; n2 < 11; ++n2) {
            this.g[n2] = new Matrix4f();
        }
        this.N = new float[r10.T() * 3];
        this.n = new float[r10.T()];
        this.i = new float[r10.F().length * 5];
        this.M = new int[r10.F().length];
        this.V = 0.05859375f * r10.D() / 1.8f;
        n2 = 0;
        int[] nArray = new int[r10.T()];
        for (int i2 = 0; i2 < r10.T(); ++i2) {
            byte by = r10.S()[i2 * 4];
            if (by != 8 && by != 10 || !(r10.W()[i2 * 4] > 0.5f)) continue;
            nArray[n2++] = i2;
        }
        this.L = Arrays.copyOf(nArray, n2);
    }

    public r S() {
        return this.c;
    }

    public float[] x() {
        return this.i;
    }

    public int[] s() {
        return this.M;
    }

    public float w() {
        return this.f;
    }

    public void f(float[] fArray, float f2) {
        if (this.w && f2 == this.k && Arrays.equals(fArray, 0, EmoteAnimation.VALUES, this.h, 0, EmoteAnimation.VALUES)) {
            return;
        }
        System.arraycopy(fArray, 0, this.y, 0, EmoteAnimation.VALUES);
        System.arraycopy(fArray, 0, this.h, 0, EmoteAnimation.VALUES);
        this.k = f2;
        this.m();
        this.A();
        this.w = true;
    }

    private void m() {
        int n2;
        float f2 = (this.s(EmoteAnimation.Part.RIGHT_LEG, 0) + this.s(EmoteAnimation.Part.LEFT_LEG, 0)) / 2.0f;
        float f3 = (this.s(EmoteAnimation.Part.RIGHT_LEG, 1) + this.s(EmoteAnimation.Part.LEFT_LEG, 1)) / 2.0f;
        float f4 = (this.s(EmoteAnimation.Part.RIGHT_LEG, 2) + this.s(EmoteAnimation.Part.LEFT_LEG, 2)) / 2.0f;
        this.g[0].translation(this.H(f2), this.g(f3), this.d(f4));
        this.g[1].set((Matrix4fc)this.g[0]).translate(this.H(this.s(EmoteAnimation.Part.TORSO, 0)), this.g(this.s(EmoteAnimation.Part.TORSO, 1)), this.d(this.s(EmoteAnimation.Part.TORSO, 2)));
        this.y(this.g[1], 1, this.x(EmoteAnimation.Part.TORSO));
        this.g(2, EmoteAnimation.Part.HEAD, 0.0f, 0.0f, 0.0f);
        this.g(3, EmoteAnimation.Part.RIGHT_ARM, r[2][0], r[2][1], r[2][2]);
        this.g(5, EmoteAnimation.Part.LEFT_ARM, r[3][0], r[3][1], r[3][2]);
        this.l(4, 3, EmoteAnimation.Part.RIGHT_ARM);
        this.l(6, 5, EmoteAnimation.Part.LEFT_ARM);
        for (n2 = 0; n2 < 2; ++n2) {
            EmoteAnimation.Part part = n2 == 0 ? EmoteAnimation.Part.RIGHT_LEG : EmoteAnimation.Part.LEFT_LEG;
            int n3 = n2 == 0 ? 7 : 9;
            this.g[n3].set((Matrix4fc)this.g[0]).translate(this.H(this.s(part, 0) - f2), this.g(this.s(part, 1) - f3), this.d(this.s(part, 2) - f4));
            this.y(this.g[n3], n3, this.x(part));
            this.l(n3 + 1, n3, part);
        }
        for (n2 = 0; n2 < 11; ++n2) {
            this.g[n2].get(this.x, n2 * 16);
        }
    }

    private void y(Matrix4f matrix4f, int n2, Matrix4f matrix4f2) {
        float f2 = this.c.E()[n2 * 3];
        float f3 = this.c.E()[n2 * 3 + 1];
        float f4 = this.c.E()[n2 * 3 + 2];
        matrix4f.translate(f2, f3, f4).mul((Matrix4fc)matrix4f2).translate(-f2, -f3, -f4);
    }

    private void g(int n2, EmoteAnimation.Part part, float f2, float f3, float f4) {
        int n3 = EmoteAnimation.Part.TORSO.ordinal() * 10;
        int n4 = part.ordinal() * 10;
        this.z.set(f2, f3, f4);
        this.Z.identity().rotateZ(this.y[n3 + 5]).rotateY(this.y[n3 + 4]).rotateX(this.y[n3 + 3]);
        this.Z.transformDirection(this.z).add(this.y[n3], this.y[n3 + 1], this.y[n3 + 2]);
        float f5 = this.y[n4] - this.z.x;
        float f6 = this.y[n4 + 1] - this.z.y;
        float f7 = this.y[n4 + 2] - this.z.z;
        this.z.set(this.c.E()[n2 * 3], this.c.E()[n2 * 3 + 1], this.c.E()[n2 * 3 + 2]);
        this.g[1].transformPosition(this.z).add(this.H(f5), this.g(f6), this.d(f7));
        this.g[n2].translation((Vector3fc)this.z).mul((Matrix4fc)this.x(part));
        this.g[n2].translate(-this.c.E()[n2 * 3], -this.c.E()[n2 * 3 + 1], -this.c.E()[n2 * 3 + 2]);
    }

    private void l(int n2, int n3, EmoteAnimation.Part part) {
        this.g[n2].set((Matrix4fc)this.g[n3]);
        this.y(this.g[n2], n2, this.A.identity().rotateX(this.y[part.ordinal() * 10 + 6]));
    }

    private Matrix4f x(EmoteAnimation.Part part) {
        int n2 = part.ordinal() * 10;
        return this.Z.identity().rotateZ(-this.y[n2 + 5]).rotateY(-this.y[n2 + 4]).rotateX(this.y[n2 + 3]);
    }

    private float s(EmoteAnimation.Part part, int n2) {
        return this.y[part.ordinal() * 10 + n2] - r[part.ordinal()][n2];
    }

    private float H(float f2) {
        return f2 * this.V;
    }

    private float g(float f2) {
        return -f2 * this.V;
    }

    private float d(float f2) {
        return -f2 * this.V;
    }

    private void A() {
        float[] fArray = this.c.I();
        float[] fArray2 = this.c.n();
        float[] fArray3 = this.c.W();
        float[] fArray4 = this.x;
        byte[] byArray = this.c.S();
        float f2 = (float)Math.sqrt(0.9929f);
        int n2 = this.c.T();
        for (int i2 = 0; i2 < n2; ++i2) {
            float f3;
            float f4 = fArray[i2 * 3];
            float f5 = fArray[i2 * 3 + 1];
            float f6 = fArray[i2 * 3 + 2];
            float f7 = fArray2[i2 * 3];
            float f8 = fArray2[i2 * 3 + 1];
            float f9 = fArray2[i2 * 3 + 2];
            float f10 = 0.0f;
            float f11 = 0.0f;
            float f12 = 0.0f;
            float f13 = 0.0f;
            float f14 = 0.0f;
            float f15 = 0.0f;
            for (int i3 = 0; i3 < 4; ++i3) {
                f3 = fArray3[i2 * 4 + i3];
                if (f3 == 0.0f) continue;
                int n3 = byArray[i2 * 4 + i3] * 16;
                f10 += f3 * (fArray4[n3] * f4 + fArray4[n3 + 4] * f5 + fArray4[n3 + 8] * f6 + fArray4[n3 + 12]);
                f11 += f3 * (fArray4[n3 + 1] * f4 + fArray4[n3 + 5] * f5 + fArray4[n3 + 9] * f6 + fArray4[n3 + 13]);
                f12 += f3 * (fArray4[n3 + 2] * f4 + fArray4[n3 + 6] * f5 + fArray4[n3 + 10] * f6 + fArray4[n3 + 14]);
                f13 += f3 * (fArray4[n3] * f7 + fArray4[n3 + 4] * f8 + fArray4[n3 + 8] * f9);
                f14 += f3 * (fArray4[n3 + 1] * f7 + fArray4[n3 + 5] * f8 + fArray4[n3 + 9] * f9);
                f15 += f3 * (fArray4[n3 + 2] * f7 + fArray4[n3 + 6] * f8 + fArray4[n3 + 10] * f9);
            }
            this.N[i2 * 3] = f10;
            this.N[i2 * 3 + 1] = f11;
            this.N[i2 * 3 + 2] = f12;
            float f16 = (float)Math.sqrt(f13 * f13 + f14 * f14 + f15 * f15);
            f3 = f16 < 1.0E-6f ? 0.0f : (f13 * 0.35f + f14 * 0.8f + f15 * 0.48f) / (f16 * f2);
            this.n[i2] = 0.7f + 0.3f * Math.max(0.0f, f3);
        }
        float f17 = Float.POSITIVE_INFINITY;
        for (int n4 : this.L) {
            f17 = Math.min(f17, this.N[n4 * 3 + 1]);
        }
        this.f = this.L.length == 0 ? 0.0f : f17 * this.k;
        int[] nArray = this.c.F();
        float[] fArray5 = this.c.t();
        for (int i4 = 0; i4 < nArray.length; ++i4) {
            int n5 = nArray[i4];
            int n6 = i4 * 5;
            this.i[n6] = this.N[n5 * 3];
            this.i[n6 + 1] = this.N[n5 * 3 + 1] - this.f;
            this.i[n6 + 2] = this.N[n5 * 3 + 2];
            this.i[n6 + 3] = fArray5[n5 * 2];
            this.i[n6 + 4] = fArray5[n5 * 2 + 1];
            int n7 = Math.round(this.n[n5] * 255.0f);
            this.M[i4] = 0xFF000000 | n7 << 16 | n7 << 8 | n7;
        }
    }

    public Vector3f N(int n2, Vector3f vector3f) {
        return this.g[n2].transformPosition(vector3f).sub(0.0f, this.f, 0.0f);
    }

    public Vector3f q(boolean bl) {
        return this.N(bl ? 4 : 6, this.c.N(bl));
    }

    public static final class r {
        private final float[] m;
        private final float[] E;
        private final float[] C;
        private final float[] W;
        private final float[] J;
        private final byte[] K;
        private final float[] w;
        private final int[] S;
        private final float O;

        public r(float[] fArray, float[] fArray2, float[] fArray3, float[] fArray4, float[] fArray5, byte[] byArray, float[] fArray6, int[] nArray, float f2) {
            this.m = fArray;
            this.E = fArray2;
            this.C = fArray3;
            this.W = fArray4;
            this.J = fArray5;
            this.K = byArray;
            this.w = fArray6;
            this.S = nArray;
            this.O = f2;
        }

        public int T() {
            return this.C.length / 3;
        }

        public int i() {
            return this.S.length / 3;
        }

        public Vector3f Z(int n2) {
            return new Vector3f(this.m[n2 * 3], this.m[n2 * 3 + 1], this.m[n2 * 3 + 2]);
        }

        public Vector3f N(boolean bl) {
            int n2 = bl ? 0 : 3;
            return new Vector3f(this.E[n2], this.E[n2 + 1], this.E[n2 + 2]);
        }




        public float[] E() {
            return this.m;
        }

        public float[] Q() {
            return this.E;
        }

        public float[] I() {
            return this.C;
        }

        public float[] n() {
            return this.W;
        }

        public float[] t() {
            return this.J;
        }

        public byte[] S() {
            return this.K;
        }

        public float[] W() {
            return this.w;
        }

        public int[] F() {
            return this.S;
        }

        public float D() {
            return this.O;
        }
    }
}

