/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.cosmetic.SahurMesh$Data
 *  com.blacklist.render.kill.TungTungMesh
 *  com.blacklist.render.kill.TungTungMesh$Articulation
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.cosmetic.SahurMesh;
import com.blacklist.loader.features.render.w3;
import com.blacklist.render.kill.TungTungMesh;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class r8 {
    public static final double g = 3.6;
    public static final double Q = 0.78;
    public static final double B = 1.62;
    public static final double z = 2.16;
    public static final double t = 1.12;
    public static final double c = 6.640000000000001;
    public static final double O = 7.5;
    public static final double q = 0.42;
    public static final double D = 0.84;
    private static final double f = 0.028;
    private static final double a = -0.062;
    private static final double J = -0.105;
    private static final Vec3d U = new Vec3d(0.028, -0.105, -0.062);
    private static final Vec3d[] m = new Vec3d[]{new Vec3d(-0.031, 0.08, -0.067), new Vec3d(0.088, 0.08, -0.067)};
    private static final Vec3d[] d = new Vec3d[]{new Vec3d(-0.038, 0.002, -0.068), new Vec3d(0.096, 0.002, -0.068)};
    private static final Vec3d[] y = new Vec3d[]{new Vec3d(-0.027, -0.077, -0.05), new Vec3d(0.077, -0.077, -0.05)};
    private static final Vec3d[] s = new Vec3d[]{new Vec3d(0.001, -0.105, -0.062), new Vec3d(0.055, -0.105, -0.062)};
    private static final Vec3d[] x = new Vec3d[]{new Vec3d(-0.001, -0.194, -0.067), new Vec3d(0.057, -0.194, -0.067)};
    private static final Vec3d[] Y = new Vec3d[]{new Vec3d(-0.003, -0.28, -0.068), new Vec3d(0.057, -0.28, -0.068)};
    private static final double[] C = new double[]{1.0, 1.0, 1.0, -1.0, -1.0, -1.0, 1.0};
    private static final double[] M = new double[]{0.0, 1.0, 0.0, 0.0, 1.0, 0.0, 0.0};
    private static final Vec3d j = new Vec3d(0.0, 0.0, 1.0);
    private static final Vec3d V = new Vec3d(0.0, 0.0, -1.0);
    private final SahurMesh.Data h;
    private final int[] W;
    private final float[] v;
    private final double F;
    private final Matrix4f i = new Matrix4f();
    private final Matrix4f N = new Matrix4f();
    private final l[] K = new l[]{new l(), new l()};
    private final l[] E = new l[]{new l(), new l()};
    private final Vector3f e = new Vector3f();
    private final Vector3f Z = new Vector3f();

    public r8(SahurMesh.Data data) {
        TungTungMesh.Articulation articulation = TungTungMesh.dance((SahurMesh.Data)data);
        this.h = articulation.mesh();
        this.W = articulation.joints();
        this.v = (float[])this.h.vertices().clone();
        this.F = 3.6 / (double)data.height();
    }

    private static double p(double d2) {
        return w3.N(d2);
    }

    private static double U(double d2, double d3, double d4) {
        return d2 + (d3 - d2) * d4;
    }

    public static z j(double d2) {
        double d3 = Math.max(0.0, d2);
        double d4 = Math.clamp((d3 - 0.78) / 0.8400000000000001, 0.0, 1.0);
        double d5 = r8.p(d4);
        double d6 = 4.0 * d4 * (1.0 - d4);
        double d7 = d3 < 0.78 ? r8.p((d3 - 0.32) / 0.34) : 0.0;
        double d8 = 1.0 - r8.p((d3 - 0.78) / 0.14);
        double d9 = r8.p((d3 - 1.62) / 0.085) * (1.0 - r8.p((d3 - 1.62 - 0.085) / 0.31));
        double d10 = r8.p((d3 - 2.16) / 0.22) * (1.0 - r8.p((d3 - 6.640000000000001) / 0.3));
        double d11 = Math.max(0.0, d3 - 2.16) / 1.12;
        double d12 = (d11 - Math.floor(d11)) * 6.0;
        int n2 = (int)d12;
        double d13 = r8.p(d12 - (double)n2);
        double d14 = r8.U(C[n2], C[n2 + 1], d13);
        double d15 = r8.U(M[n2], M[n2 + 1], d13);
        double d16 = -d14 * 0.018 * d10;
        double d17 = 0.008 + 0.043 * d7 + 0.043 * (d3 >= 0.78 && d3 < 1.62 ? d8 : 0.0) + 0.05 * d9 + 0.007 * d10 * (0.5 + 0.5 * Math.cos(d11 * Math.PI * 4.0));
        double d18 = 0.18 * d7 + (d3 >= 0.78 && d3 < 1.62 ? 0.18 * d8 - 0.09 * d6 : 0.0) + 0.15 * d9;
        double d19 = d3 >= 0.78 && d3 < 1.62 ? 0.05 * d6 : 0.0;
        Vec3d[] Vec3dArray = new Vec3d[2];
        for (int i2 = 0; i2 < 2; ++i2) {
            double d20;
            double d21 = i2 == 0 ? -1.0 : 1.0;
            double d22 = (1.0 + d21 * d14) * 0.5;
            Vec3d vec3d3 = new Vec3d(0.028 + d14 * 0.102 + d21 * 0.017, -0.02, r8.U(0.025, -0.173, d15 * d22));
            double d23 = d20 = d3 >= 0.78 && d3 < 1.62 ? d6 : 0.0;
            double d24 = d3 < 0.78 ? d7 : (d3 < 1.62 ? d8 : 0.0);
            Vec3d vec3d4 = y[i2].add(d21 * 0.028 * d20, 0.105 * d20, -0.055 * d24 + 0.095 * d20);
            Vec3dArray[i2] = vec3d4.lerp(vec3d3, d10);
        }
        return new z(new Vec3d(0.0, 0.42 * d5 + 1.75 * d6, r8.U(-1.48, 0.84, d5)), d17, d16, d18, -d14 * 0.045 * d10, d19, Vec3dArray[0], Vec3dArray[1], d10);
    }

    private static Vec3d H(Matrix4f matrix4f, Vec3d vec3d3) {
        Vector3f vector3f = matrix4f.transformPosition(new Vector3f((float)vec3d3.x, (float)vec3d3.y, (float)vec3d3.z));
        return new Vec3d(vector3f.x, vector3f.y, vector3f.z);
    }

    public e z(w3 w32, double d2, Vec3d vec3d3) {
        z z2 = r8.j(d2);
        this.i.identity().translate((float)(r8.U.x + z2.D), (float)(r8.U.y - z2.S), (float)r8.U.z).rotateY((float)(z2.q * 2.2)).rotateX((float)z2.X).rotateZ((float)z2.q).translate((float)(-r8.U.x), (float)(-r8.U.y), (float)(-r8.U.z));
        this.N.set((Matrix4fc)this.i).translate(0.028f, 0.135f, -0.062f).rotateY((float)(-z2.q * 1.5)).rotateZ((float)(-z2.q * 0.7)).rotateX((float)(-z2.X * 0.55)).translate(-0.028f, -0.135f, 0.062f);
        for (int i2 = 0; i2 < 2; ++i2) {
            this.K[i2].G(m[i2], d[i2], y[i2], r8.H(this.i, m[i2]), i2 == 0 ? z2.M : z2.I, V);
            Vec3d vec3d4 = Y[i2].add(i2 == 0 ? 0.011 : -0.011, z2.r, -0.007 + z2.r * 0.42);
            this.E[i2].G(s[i2], x[i2], Y[i2], r8.H(this.i, s[i2]), vec3d4, j);
        }
        float[] fArray = this.h.vertices();
        for (int i3 = 0; i3 < this.W.length; ++i3) {
            int n2 = i3 * 5;
            int n3 = this.W[i3];
            float f2 = fArray[n2];
            float f3 = fArray[n2 + 1];
            float f4 = fArray[n2 + 2];
            this.e.set(f2, f3, f4);
            this.Z.set((Vector3fc)this.e);
            if (n3 == 0) {
                this.i.transformPosition(this.e);
                this.N.transformPosition(this.Z);
                this.e.lerp((Vector3fc)this.Z, (float)r8.p(((double)f3 - 0.105) / 0.07));
            } else {
                boolean bl = n3 >= 3;
                l l5 = (bl ? this.E : this.K)[(n3 - 1) % 2];
                l5.q.transformPosition(this.e);
                l5.F.transformPosition(this.Z);
                this.e.lerp((Vector3fc)this.Z, (float)r8.p(((bl ? -0.194 : 0.002) + 0.013 - (double)f3) / 0.026));
                if (bl) {
                    this.Z.set(f2, f3, f4);
                    l5.J.transformPosition(this.Z);
                    this.e.lerp((Vector3fc)this.Z, (float)r8.p((-0.257 - (double)f3) / 0.018));
                }
            }
            this.v[n2] = this.e.x;
            this.v[n2 + 1] = this.e.y;
            this.v[n2 + 2] = this.e.z;
        }
        double d3 = Math.cos(w32.u);
        double d4 = Math.sin(w32.u);
        Vec3d vec3d5 = w32.P.add(z2.R.x * d3 - z2.R.z * d4, z2.R.y, z2.R.x * d4 + z2.R.z * d3);
        Matrix4f matrix4f = new Matrix4f().translation((float)(vec3d5.x - vec3d3.x), (float)(vec3d5.y - vec3d3.y), (float)(vec3d5.z - vec3d3.z)).rotateY((float)(-w32.u)).scale((float)this.F).translate(-0.028f, -this.h.minimumY(), 0.062f);
        double d5 = r8.p(d2 / 0.3) * r8.p((7.5 - d2) / 0.65);
        return new e(this.v, this.h.colors(), matrix4f, d5, vec3d5, r8.w(matrix4f, this.K[0].Q, vec3d3), r8.w(matrix4f, this.K[1].Q, vec3d3), r8.w(matrix4f, this.E[0].Q, vec3d3), r8.w(matrix4f, this.E[1].Q, vec3d3));
    }

    private static Vec3d w(Matrix4f matrix4f, Vec3d vec3d3, Vec3d vec3d4) {
        return r8.H(matrix4f, vec3d3).add(vec3d4);
    }

    public static w3.n J(w3 w32, int n2, double d2) {
        double d3 = r8.p((d2 - 0.22) / 0.48);
        double d4 = d3 * Math.PI / 2.0;
        double d5 = w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d6 = (24.0 - w3.V[n2][1]) / 16.0 * 0.9375;
        double d7 = d6 * Math.sin(d4);
        double d8 = Math.cos(w32.u);
        double d9 = Math.sin(w32.u);
        Vec3d vec3d3 = w32.P.add(d5 * d8 - d7 * d9, d6 * Math.cos(d4) + 0.27 * d3, d5 * d9 + d7 * d8);
        double d10 = r8.p((d2 - 6.790000000000001) / 0.65);
        double d11 = r8.p((7.5 - d2) / 0.65);
        return new w3.n(vec3d3, -d4, 0.0, 0.0, 1.0, d11, d10, d3 >= 1.0);
    }

    private static final class l {
        final Matrix4f q = new Matrix4f();
        final Matrix4f F = new Matrix4f();
        final Matrix4f J = new Matrix4f();
        Vec3d Q = Vec3d.ZERO;

        private l() {
        }

        void G(Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5, Vec3d vec3d6, Vec3d vec3d7, Vec3d vec3d8) {
            double d2 = vec3d3.distanceTo(vec3d4);
            double d3 = vec3d4.distanceTo(vec3d5);
            Vec3d vec3d9 = vec3d7.subtract(vec3d6);
            double d4 = Math.clamp(vec3d9.length(), 0.001, d2 + d3 - 1.0E-5);
            Vec3d vec3d10 = vec3d9.lengthSquared() < 1.0E-12 ? new Vec3d(0.0, -1.0, 0.0) : vec3d9.normalize();
            this.Q = vec3d6.add(vec3d10.multiply(d4));
            Vec3d vec3d = vec3d8.subtract(vec3d10.multiply(vec3d8.dotProduct(vec3d10)));
            if (vec3d.lengthSquared() < 1.0E-10) {
                vec3d = new Vec3d(1.0, 0.0, 0.0).crossProduct(vec3d10);
            }
            vec3d = vec3d.normalize();
            double d5 = (d2 * d2 - d3 * d3 + d4 * d4) / (2.0 * d4);
            Vec3d vec3d2 = vec3d6.add(vec3d10.multiply(d5)).add(vec3d.multiply(Math.sqrt(Math.max(0.0, d2 * d2 - d5 * d5))));
            l.t(this.q, vec3d3, vec3d4, vec3d6, vec3d2);
            l.t(this.F, vec3d4, vec3d5, vec3d2, this.Q);
            this.J.translation((float)(this.Q.x - vec3d5.x), (float)(this.Q.y - vec3d5.y), (float)(this.Q.z - vec3d5.z));
        }

        private static void t(Matrix4f matrix4f, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5, Vec3d vec3d6) {
            Vector3f vector3f = new Vector3f((float)(vec3d4.x - vec3d3.x), (float)(vec3d4.y - vec3d3.y), (float)(vec3d4.z - vec3d3.z)).normalize();
            Vector3f vector3f2 = new Vector3f((float)(vec3d6.x - vec3d5.x), (float)(vec3d6.y - vec3d5.y), (float)(vec3d6.z - vec3d5.z)).normalize();
            matrix4f.translation((float)vec3d5.x, (float)vec3d5.y, (float)vec3d5.z).rotate((Quaternionfc)new Quaternionf().rotationTo((Vector3fc)vector3f, (Vector3fc)vector3f2)).translate((float)(-vec3d3.x), (float)(-vec3d3.y), (float)(-vec3d3.z));
        }
    }

    public static final class z {
        private final Vec3d R;
        private final double S;
        private final double D;
        private final double X;
        private final double q;
        private final double r;
        private final Vec3d M;
        private final Vec3d I;
        private final double a;

        public z(Vec3d vec3d3, double d2, double d3, double d4, double d5, double d6, Vec3d vec3d4, Vec3d vec3d5, double d7) {
            this.R = vec3d3;
            this.S = d2;
            this.D = d3;
            this.X = d4;
            this.q = d5;
            this.r = d6;
            this.M = vec3d4;
            this.I = vec3d5;
            this.a = d7;
        }




        public Vec3d m() {
            return this.R;
        }

        public double F() {
            return this.S;
        }

        public double P() {
            return this.D;
        }

        public double H() {
            return this.X;
        }

        public double J() {
            return this.q;
        }

        public double y() {
            return this.r;
        }

        public Vec3d T() {
            return this.M;
        }

        public Vec3d C() {
            return this.I;
        }

        public double v() {
            return this.a;
        }
    }

    public static final class e {
        private final float[] N;
        private final int[] J;
        private final Matrix4f K;
        private final double I;
        private final Vec3d p;
        private final Vec3d b;
        private final Vec3d u;
        private final Vec3d y;
        private final Vec3d M;

        public e(float[] fArray, int[] nArray, Matrix4f matrix4f, double d2, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5, Vec3d vec3d6, Vec3d vec3d7) {
            this.N = fArray;
            this.J = nArray;
            this.K = matrix4f;
            this.I = d2;
            this.p = vec3d3;
            this.b = vec3d4;
            this.u = vec3d5;
            this.y = vec3d6;
            this.M = vec3d7;
        }




        public float[] g() {
            return this.N;
        }

        public int[] u() {
            return this.J;
        }

        public Matrix4f P() {
            return this.K;
        }

        public double C() {
            return this.I;
        }

        public Vec3d j() {
            return this.p;
        }

        public Vec3d n() {
            return this.b;
        }

        public Vec3d E() {
            return this.u;
        }

        public Vec3d x() {
            return this.y;
        }

        public Vec3d O() {
            return this.M;
        }
    }
}

