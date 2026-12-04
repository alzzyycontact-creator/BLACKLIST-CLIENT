/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.Render3D
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class wz {
    public static final float I = 0.12f;
    public static final int k = 73;
    private static final int[] n = new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 0};
    private static final float[] K = new float[]{0.27f, 0.2f, 0.2f, 0.1f};
    public static final List<w> r = wz.r();
    public static final List<k> P;
    public static final List<o> M;
    public static final float g = -0.2617994f;
    public static final float d = -1.5707964f;
    public static final float b = 0.08f;
    public static final float j = 0.5f;
    public static final float N = 0.57119864f;
    public static final float a = 40.0f;
    public static final float f = 8.0f;
    public static final float A = 16.0f;
    public static final float y = 14.0f;
    public static final float m = 10.0f;
    public static final float c = 1.38f;
    public static final float V = 0.16f;
    public static final float F = 2.0f;

    private static List<w> r() {
        ArrayList<w> arrayList = new ArrayList<w>(List.of(new w(0.0f, 0.0f, 0.0f), new w(0.21f, 0.29f, -0.015f), new w(0.48f, 0.47f, 0.045f), new w(1.14f, 0.49f, 0.05f), new w(1.52f, 0.12f, 0.08f), new w(0.0f, 0.0f, 0.0f), new w(0.0f, 0.0f, 0.0f), new w(1.18f, -0.45f, 0.06f), new w(0.0f, 0.0f, 0.0f), new w(0.0f, 0.0f, 0.0f), new w(0.68f, -0.55f, 0.03f), new w(0.0f, 0.0f, 0.0f), new w(0.0f, 0.0f, 0.0f), new w(0.1f, -0.7f, 0.005f), new w(0.0f, 0.0f, 0.0f), new w(0.0f, 0.0f, 0.0f)));
        for (int i2 = 0; i2 < 4; ++i2) {
            w w10 = arrayList.get(n[i2 * 3]);
            w w11 = arrayList.get(n[i2 * 3 + 3]);
            w w12 = wz.g(wz.g(w10, w11, 0.5f), arrayList.get(2), K[i2] * 2.0f);
            for (int i3 = 1; i3 < 3; ++i3) {
                float f2 = (float)i3 / 3.0f;
                arrayList.set(n[i2 * 3 + i3], wz.g(wz.g(w10, w12, f2), wz.g(w12, w11, f2), f2));
            }
        }
        return List.copyOf(arrayList);
    }

    public static float k(float f2) {
        return 1.0f - Math.clamp((f2 - -0.2617994f) / -1.3089969f, 0.0f, 1.0f);
    }

    public static e l(boolean bl, boolean bl2, float f2, float f3) {
        return wz.d(bl ? 1.0f : 0.0f, bl2 ? 1.0f : 0.0f, f2, f3);
    }

    public static e d(float f2, float f3, float f4, float f5) {
        return wz.R(f2, f3, f4, f5, 0.0f, 0.0f, 0.0f);
    }

    public static e R(float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        float f9 = Math.clamp(f2, 0.0f, 1.0f);
        float f10 = Math.clamp(f3, 0.0f, 1.0f);
        float f11 = Math.clamp(f6, 0.0f, 1.0f) * f10;
        float f12 = Math.clamp(f7, 0.0f, 1.0f) * f10;
        float f13 = Math.clamp(f4 * f4 / 100.0f, 0.0f, 1.0f) * (-90.0f - f5);
        return new e(0.34f * f10, 0.46f * f10, (1.38f - 0.42f * f9) * (1.0f - f10), 0.16f * (1.0f - f10), 18.0f * f9 * (1.0f - f10) + f13 * f10, 1.0f - 0.24f * f10, 1.0f - 0.08f * f10, 7.0f * (1.0f - f10) + 2.0f * f10, (11.0f * (1.0f - f10) + 1.5f * f10) * (1.0f - 0.8f * f11), 0.09f, 0.025f, -6.0f - 3.0f * f9, -3.0f, 0.12f, 40.0f * f11 + f12 * (8.0f + 16.0f * (float)Math.sin(f8)));
    }

    public static Matrix4f e(e e2, float f2, float f3, float f4, float f5, int n2) {
        return wz.A(new Matrix4f().rotateY(wz.r(180.0f - f2)).translate(0.0f, e2.p, e2.F).rotateX(wz.r(e2.H)).translate(0.0f, e2.J, e2.Q), e2, f3, f4, f5, n2);
    }

    public static Matrix4f F(e e2, float f2, float f3, float f4, int n2, boolean bl) {
        return wz.A(new Matrix4f().translate(0.0f, bl ? 0.125f : 0.0f, 0.0f).translate(0.0f, 1.501f, 0.0f).scale(1.0666667f).scale(-1.0f, -1.0f, 1.0f).translate(0.0f, 1.38f, 0.16f), e2, f2, f3, f4, n2);
    }

    private static Matrix4f A(Matrix4f matrix4f, e e2, float f2, float f3, float f4, int n2) {
        float f5 = f2 * e2.r;
        float f6 = (float)(Math.sin(f5) + 0.16 * Math.sin(f5 * 2.0f)) * e2.b;
        float f7 = (18.0f + f6 + Math.clamp(f3, 0.0f, 1.0f) * e2.o) * e2.V + e2.M;
        return matrix4f.scale(f4 * e2.k).translate((float)n2 * e2.K, 0.0f, e2.O).rotateY(wz.r((float)(-n2) * f7)).rotateZ(wz.r((float)n2 * (e2.v + 3.5f * (float)Math.cos(f5)))).rotateX(wz.r(e2.h));
    }

    public static j D(float f2, float f3, float f4, float f5) {
        return wz.L(f2, f3, f4, f5, 0.0f, 0.0f, 0.0f);
    }

    public static j L(float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        float f9 = Math.clamp(f5, 0.0f, 1.0f);
        float f10 = wz.r(-14.0f * Math.clamp(f6, 0.0f, 1.0f) * f9 + 10.0f * Math.clamp(f7, 0.0f, 1.0f) * f9 * (float)Math.cos(f8 - 0.55f));
        ArrayList<w> arrayList = new ArrayList<w>(r);
        w w10 = arrayList.get(2);
        float f11 = f2 * 0.12f;
        float f12 = 0.075f + 0.018f * (float)Math.sin(f11 - 0.7f);
        for (int i2 = 0; i2 < 13; ++i2) {
            w w11 = wz.g(w10, arrayList.get(n[i2]), 0.5f);
            arrayList.add(new w(w11.A, w11.B, w11.x + (i2 % 3 != 0 ? f12 : 0.008f)));
        }
        float f13 = wz.r(8.0f + 7.0f * (float)Math.sin(f11 - 0.65f) + 5.0f * Math.clamp(f3, 0.0f, 1.0f) + 7.0f * f4);
        float f14 = wz.r(-4.0f * f4 + 2.0f * (float)Math.sin(f11 - 0.95f));
        float f15 = 1.0f - 0.7f * Math.clamp(f5, 0.0f, 1.0f);
        for (int i3 = 0; i3 < arrayList.size(); ++i3) {
            if (i3 == 0 || i3 == 1 || i3 == 2) continue;
            w w12 = arrayList.get(i3);
            float f16 = Math.clamp(w12.A / 0.48f, 0.0f, 1.0f);
            float f17 = f13 * f16 * f15 + f10 * f16;
            float f18 = f14 * f16 * f15;
            float f19 = w12.A - w10.A;
            float f20 = w12.B - w10.B;
            float f21 = w12.x - w10.x;
            float f22 = f19 * (float)Math.cos(f17) + f21 * (float)Math.sin(f17);
            float f23 = -f19 * (float)Math.sin(f17) + f21 * (float)Math.cos(f17);
            arrayList.set(i3, new w(w10.A + f22 * (float)Math.cos(f18) - f20 * (float)Math.sin(f18), w10.B + f22 * (float)Math.sin(f18) + f20 * (float)Math.cos(f18), w10.x + f23));
        }
        return new j(List.copyOf(arrayList), 0.88f + 0.12f * (float)Math.sin(f11 - 0.25f));
    }

    public static Vec3d p(Vec3d vec3d, Matrix4f matrix4f, int n2, w w10) {
        float f2 = (float)n2 * w10.A;
        float f3 = w10.B;
        float f4 = w10.x;
        return vec3d.add(matrix4f.m00() * f2 + matrix4f.m10() * f3 + matrix4f.m20() * f4 + matrix4f.m30(), matrix4f.m01() * f2 + matrix4f.m11() * f3 + matrix4f.m21() * f4 + matrix4f.m31(), matrix4f.m02() * f2 + matrix4f.m12() * f3 + matrix4f.m22() * f4 + matrix4f.m32());
    }

    public static n Y(Vec3d vec3d, Matrix4f matrix4f, int n2, j j2, int n3, int n4, float f2) {
        return new n(j2.A.stream().map(w10 -> wz.p(vec3d, matrix4f, n2, w10)).toList(), new Vec3d(matrix4f.m20(), matrix4f.m21(), matrix4f.m22()).normalize(), n3, n4, f2, j2.c);
    }

    public static int x(n n2, int n3) {
        double d2 = 0.0d;
        boolean bl;
        float f2 = n3 < r.size() ? wz.r.get((int)n3).A / 1.52f : 0.4f;
        int n4 = ColorUtil.mix((int)n2.t, (int)n2.s, (double)Math.clamp(f2, 0.0f, 1.0f));
        boolean bl2 = bl = n3 >= r.size() && (n3 - r.size()) % 3 != 0;
        double d3 = bl ? 0.9 : (n3 >= r.size() ? 0.56 : (d2 = n3 < 3 ? 0.3 : 0.62));
        int n5 = n3 >= r.size() ? 212 : (n3 < 3 ? 225 : 145);
        return wz.D(ColorUtil.mix((int)-15526620, (int)n4, (double)d2), Math.round((float)(n5 * (n4 >>> 24)) / 255.0f));
    }

    public static int n(n n2, int n3, boolean bl) {
        double d2 = n3 >= r.size() ? 0.4 : (double)Math.clamp(wz.r.get((int)n3).A / 1.52f, 0.0f, 1.0f);
        int n4 = ColorUtil.mix((int)n2.t, (int)n2.s, (double)d2);
        return wz.D(ColorUtil.mix((int)n4, (int)-1, (double)(bl ? 0.22 : 0.38)), Math.round((float)(bl ? 88 : 215) * n2.a * (float)(n4 >>> 24) / 255.0f));
    }

    public static boolean R(n n2) {
        return n2.t >>> 24 > 0 || n2.s >>> 24 > 0;
    }

    public static void O(GeometrySink geometrySink, n n2, u u2) {
        List<Vec3d> list = n2.c;
        if (u2 == u.u) {
            geometrySink.blend(ParticleEmitter.Blend.ALPHA);
            for (k record : P) {
                wz.m(geometrySink, list.get(record.s), wz.x(n2, record.s));
                wz.m(geometrySink, list.get(record.u), wz.x(n2, record.u));
                wz.m(geometrySink, list.get(record.G), wz.x(n2, record.G));
                wz.m(geometrySink, list.get(record.w), wz.x(n2, record.w));
            }
            for (o o2 : M) {
                int n3 = wz.n(n2, o2.D, false);
                int n4 = wz.n(n2, o2.X, false);
                geometrySink.ribbon(list.get(o2.D), list.get(o2.X), (double)(o2.h * n2.H), n3, n4);
                if (!o2.M) continue;
                wz.N(geometrySink, list.get(o2.D), list.get(o2.X), n2.B, o2.h * n2.H, n3, n4);
            }
            wz.J(geometrySink, list.get(1), list.get(0), list.get(2), n2.B, 0.045 * (double)n2.H, wz.n(n2, 1, false));
            wz.J(geometrySink, list.get(2), list.get(1), list.get(3), n2.B, 0.036 * (double)n2.H, wz.n(n2, 2, false));
            return;
        }
        geometrySink.blend(ParticleEmitter.Blend.ADDITIVE);
        double d2 = (u2 == u.d ? 0.047 : 0.008) * (double)n2.H;
        for (int i2 = 0; i2 < r.size(); ++i2) {
            geometrySink.ribbon(list.get(i2), list.get((i2 + 1) % r.size()), d2, wz.n(n2, i2, u2 == u.d), wz.n(n2, (i2 + 1) % r.size(), u2 == u.d));
        }
    }

    public static void P(Render3D render3D, n n2) {
        if (!wz.R(n2)) {
            return;
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        List<Vec3d> list = n2.c;
        for (int i2 = 0; i2 < r.size(); ++i2) {
            render3D.ribbon(list.get(i2), list.get((i2 + 1) % r.size()), 0.016 * (double)n2.H, wz.n(n2, i2, false), wz.n(n2, (i2 + 1) % r.size(), false));
        }
        for (o o2 : M) {
            if (o2.D != 2) continue;
            render3D.ribbon(list.get(o2.D), list.get(o2.X), 0.01 * (double)n2.H, wz.n(n2, o2.D, false), wz.n(n2, o2.X, false));
        }
    }

    private static void N(GeometrySink geometrySink, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, double d2, int n2, int n3) {
        Vec3d vec3d4 = vec3d3.multiply(d2 * 0.4);
        wz.m(geometrySink, vec3d.add(vec3d4), ColorUtil.fade((int)n2, (double)0.72));
        wz.m(geometrySink, vec3d2.add(vec3d4), ColorUtil.fade((int)n3, (double)0.72));
        wz.m(geometrySink, vec3d2.subtract(vec3d4), ColorUtil.fade((int)n3, (double)0.45));
        wz.m(geometrySink, vec3d.subtract(vec3d4), ColorUtil.fade((int)n2, (double)0.45));
    }

    private static void J(GeometrySink geometrySink, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, double d2, int n2) {
        Vec3d vec3d5 = vec3d3.subtract(vec3d2).normalize().multiply(d2);
        Vec3d vec3d6 = vec3d5.crossProduct(vec3d4).normalize().multiply(d2);
        wz.m(geometrySink, vec3d.add(vec3d5), n2);
        wz.m(geometrySink, vec3d.add(vec3d6), ColorUtil.fade((int)n2, (double)0.75));
        wz.m(geometrySink, vec3d.subtract(vec3d5), ColorUtil.fade((int)n2, (double)0.55));
        wz.m(geometrySink, vec3d.subtract(vec3d6), n2);
    }

    private static w g(w w10, w w11, float f2) {
        return new w(w10.A + (w11.A - w10.A) * f2, w10.B + (w11.B - w10.B) * f2, w10.x + (w11.x - w10.x) * f2);
    }

    private static void m(GeometrySink geometrySink, Vec3d vec3d, int n2) {
        geometrySink.vertex(vec3d.x, vec3d.y, vec3d.z, n2);
    }

    private static int D(int n2, int n3) {
        return n3 << 24 | n2 & 0xFFFFFF;
    }

    private static float r(float f2) {
        return f2 * ((float)Math.PI / 180);
    }

    private wz() {
    }

    static {
        M = List.of(new o(0, 1, 0.028f, true), new o(1, 2, 0.024f, true), new o(2, 3, 0.019f, true), new o(3, 4, 0.012f, false), new o(2, 19, 0.013f, false), new o(19, 7, 0.008f, false), new o(2, 22, 0.012f, false), new o(22, 10, 0.007f, false), new o(2, 25, 0.01f, false), new o(25, 13, 0.005f, false));
        ArrayList<k> arrayList = new ArrayList<k>();
        for (int i2 = 0; i2 < 12; ++i2) {
            arrayList.add(new k(2, 16 + i2, 17 + i2, 2));
            arrayList.add(new k(16 + i2, n[i2], n[i2 + 1], 17 + i2));
        }
        arrayList.add(new k(0, 1, 2, 28));
        arrayList.add(new k(2, 3, 4, 16));
        P = List.copyOf(arrayList);
    }

    public static final class w {
        private final float A;
        private final float B;
        private final float x;

        public w(float f2, float f3, float f4) {
            this.A = f2;
            this.B = f3;
            this.x = f4;
        }




        public float I() {
            return this.A;
        }

        public float M() {
            return this.B;
        }

        public float H() {
            return this.x;
        }
    }

    public static final class e {
        private final float p;
        private final float F;
        private final float J;
        private final float Q;
        private final float H;
        private final float V;
        private final float k;
        private final float o;
        private final float b;
        private final float K;
        private final float O;
        private final float v;
        private final float h;
        private final float r;
        private final float M;

        public e(float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16) {
            this.p = f2;
            this.F = f3;
            this.J = f4;
            this.Q = f5;
            this.H = f6;
            this.V = f7;
            this.k = f8;
            this.o = f9;
            this.b = f10;
            this.K = f11;
            this.O = f12;
            this.v = f13;
            this.h = f14;
            this.r = f15;
            this.M = f16;
        }




        public float Y() {
            return this.p;
        }

        public float B() {
            return this.F;
        }

        public float b() {
            return this.J;
        }

        public float U() {
            return this.Q;
        }

        public float z() {
            return this.H;
        }

        public float X() {
            return this.V;
        }

        public float o() {
            return this.k;
        }

        public float q() {
            return this.o;
        }

        public float t() {
            return this.b;
        }

        public float O() {
            return this.K;
        }

        public float y() {
            return this.O;
        }

        public float D() {
            return this.v;
        }

        public float e() {
            return this.h;
        }

        public float T() {
            return this.r;
        }

        public float i() {
            return this.M;
        }
    }

    public static final class j {
        private final List<w> A;
        private final float c;

        public j(List<w> list, float f2) {
            this.A = list;
            this.c = f2;
        }




        public List<w> y() {
            return this.A;
        }

        public float q() {
            return this.c;
        }
    }

    public static final class n {
        private final List<Vec3d> c;
        private final Vec3d B;
        private final int t;
        private final int s;
        private final float H;
        private final float a;

        public n(List<Vec3d> list, Vec3d vec3d, int n2, int n3, float f2, float f3) {
            this.c = list;
            this.B = vec3d;
            this.t = n2;
            this.s = n3;
            this.H = f2;
            this.a = f3;
        }




        public List<Vec3d> H() {
            return this.c;
        }

        public Vec3d K() {
            return this.B;
        }

        public int R() {
            return this.t;
        }

        public int j() {
            return this.s;
        }

        public float size() {
            return this.H;
        }

        public float z() {
            return this.a;
        }
    }

    public static enum u {

        d,
        u,
        i;

    }

    public static final class k {
        private final int s;
        private final int u;
        private final int G;
        private final int w;

        public k(int n2, int n3, int n4, int n5) {
            this.s = n2;
            this.u = n3;
            this.G = n4;
            this.w = n5;
        }




        public int b() {
            return this.s;
        }

        public int X() {
            return this.u;
        }

        public int A() {
            return this.G;
        }

        public int G() {
            return this.w;
        }
    }

    public static final class o {
        private final int D;
        private final int X;
        private final float h;
        private final boolean M;

        public o(int n2, int n3, float f2, boolean bl) {
            this.D = n2;
            this.X = n3;
            this.h = f2;
            this.M = bl;
        }




        public int c() {
            return this.D;
        }

        public int L() {
            return this.X;
        }

        public float j() {
            return this.h;
        }

        public boolean g() {
            return this.M;
        }
    }

    public static final class i {
        private boolean I;
        private boolean L;
        private float W;
        private float D;
        private float H;
        private float S;
        private float v;
        private float G;
        private float K;
        private float F;
        private float i;
        private Vec3d s;

        public void G(float f2, boolean bl, float f3, boolean bl2, Vec3d vec3d) {
            this.d(f2, bl, f3, bl2, false, vec3d);
        }

        public void d(float f2, boolean bl, float f3, boolean bl2, boolean bl3, Vec3d vec3d) {
            boolean bl4;
            float f4 = Math.clamp(f3, 0.0f, 1.0f);
            this.L = bl4 = !this.I || f2 < this.W || f2 - this.W > 10.0f || this.s != null && vec3d.squaredDistanceTo(this.s) > 64.0;
            if (bl4) {
                this.D = bl ? 1.0f : 0.0f;
                this.H = f4;
                this.S = bl2 ? 1.0f : 0.0f;
                this.v = bl3 ? 1.0f : 0.0f;
                this.G = 0.0f;
            } else {
                float f5 = Math.clamp((f2 - this.W) * 0.05f, 0.0f, 0.1f);
                float f6 = 1.0f - (float)Math.exp(-f5 / 0.13f);
                float f7 = 1.0f - (float)Math.exp(-f5 / 0.19f);
                this.D += ((float)(bl ? 1 : 0) - this.D) * f6;
                this.S += ((float)(bl2 ? 1 : 0) - this.S) * f6;
                this.v += ((float)(bl3 ? 1 : 0) - this.v) * f6;
                this.H += (f4 - this.H) * f7;
                this.G = f5 * 20.0f;
            }
            this.W = f2;
            this.s = vec3d;
            this.I = true;
        }

        public void S(float f2) {
            this.K = (float)((double)(this.K + this.G * f2) % (Math.PI * 2));
        }

        public void A(boolean bl) {
            float f2;
            float f3 = f2 = bl ? 1.0f : 0.0f;
            if (this.L) {
                this.F = f2;
                this.i = 0.0f;
                return;
            }
            float f4 = this.G * 0.05f;
            this.F += (f2 - this.F) * (1.0f - (float)Math.exp(-f4 / (f2 > this.F ? 0.08f : 0.5f)));
            if (!bl && this.F < 0.001f) {
                this.F = 0.0f;
                this.i = 0.0f;
                return;
            }
            this.i = (float)((double)(this.i + this.G * 0.57119864f) % (Math.PI * 2));
        }

        public float a() {
            return this.F;
        }

        public float X() {
            return this.i;
        }

        public float T() {
            return this.D;
        }

        public float Y() {
            return this.H;
        }

        public float N() {
            return this.S;
        }

        public float i() {
            return this.v;
        }

        public float Z() {
            return this.K;
        }
    }
}

