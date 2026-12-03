/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.cosmetic.SahurMesh$Data
 *  com.blacklist.render.kill.TungTungMesh
 *  com.blacklist.render.kill.TungTungMesh$Rig
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.cosmetic.SahurMesh;
import com.blacklist.loader.features.render.w3;
import com.blacklist.render.kill.TungTungMesh;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class gb {
    public static final double c = 3.6;
    public static final double t = 1.56;
    public static final double a = 1.28;
    public static final double I = 1.12;
    public static final Vec3d R = new Vec3d(-0.031, 0.08, -0.067);
    public static final Vec3d l = new Vec3d(-0.02649, -0.064244, -0.046604);
    public static final Vec3d q = new Vec3d(-0.088521, -0.283297, 0.098837);
    private static final double g = -0.105;
    private static final double r = 1.65;
    private final SahurMesh.Data K;
    private final float[] V;
    private final float[] M;
    private final float[] p;
    private final double i;
    private final double F;
    private final Vec3d D;
    private final Matrix4f b = new Matrix4f();
    private final Matrix4f X = new Matrix4f();
    private final Vector3f L = new Vector3f();

    public gb(SahurMesh.Data data) {
        TungTungMesh.Rig rig = TungTungMesh.build((SahurMesh.Data)data);
        this.K = rig.mesh();
        this.V = (float[])this.K.vertices().clone();
        this.M = new float[this.K.colors().length];
        this.p = new float[this.M.length];
        this.i = 3.6 / (double)data.height();
        for (int i2 = 0; i2 < this.M.length; ++i2) {
            double d2 = this.V[i2 * 5 + 1];
            this.M[i2] = rig.arm()[i2] ? 1.0f : 0.0f;
            this.p[i2] = (float)Math.max((double)this.M[i2], w3.N((d2 + 0.17) / 0.1));
        }
        double d3 = -1.5;
        double d4 = 0.0;
        for (int i3 = 0; i3 < 40; ++i3) {
            double d5 = (d3 + d4) * 0.5;
            if (this.Z(d5) > 1.65) {
                d3 = d5;
                continue;
            }
            d4 = d5;
        }
        this.F = (d3 + d4) * 0.5;
        Vec3d vec3d = this.o(q, 1.56);
        this.D = new Vec3d(-vec3d.x * this.i, 0.0, -vec3d.z * this.i);
    }

    private double Z(double d2) {
        this.p(d2, gb.Q(1.56), 0.0);
        this.L.set((float)gb.q.x, (float)gb.q.y, (float)gb.q.z);
        this.b.transformPosition(this.L);
        this.X.transformPosition(this.L);
        return (double)(this.L.y - this.K.minimumY()) * this.i;
    }

    private void p(double d2, double d3, double d4) {
        this.b.identity().translate((float)gb.R.x, (float)gb.R.y, (float)gb.R.z).rotateY((float)d4).rotateX((float)d2).translate((float)(-gb.R.x), (float)(-gb.R.y), (float)(-gb.R.z));
        this.X.identity().translate(0.0f, -0.105f, 0.0f).rotateX((float)d3).translate(0.0f, 0.105f, 0.0f);
    }

    public double m(double d2) {
        if (d2 < 1.28) {
            return -2.65 * w3.N((d2 - 0.36) / 0.7600000000000001);
        }
        if (d2 < 1.56) {
            double d3 = Math.clamp((d2 - 1.28) / 0.28, 0.0, 1.0);
            return -2.65 + (this.F + 2.65) * d3 * d3;
        }
        if (d2 < 1.6800000000000002) {
            return this.F + 0.13 * w3.N((d2 - 1.56) / 0.12);
        }
        if (d2 < 2.12) {
            return this.F + 0.13 - 0.27 * w3.N((d2 - 1.56 - 0.12) / 0.44000000000000006);
        }
        return (this.F - 0.14) * (1.0 - w3.N((d2 - 2.35) / 0.8));
    }

    private static double L(double d2) {
        return 0.7 * Math.sin(Math.PI * w3.N((d2 - 0.36) / 0.7600000000000001));
    }

    public static double Q(double d2) {
        double d3 = -0.055 * w3.N((d2 - 0.36) / 0.7600000000000001);
        if (d2 < 1.28) {
            return d3;
        }
        if (d2 < 1.56) {
            return -0.055 + 0.235 * w3.N((d2 - 1.28) / 0.28);
        }
        if (d2 < 2.12) {
            return 0.18 - 0.12 * w3.N((d2 - 1.56) / 0.56);
        }
        return 0.06 * (1.0 - w3.N((d2 - 2.35) / 0.8));
    }

    private Vec3d o(Vec3d vec3d, double d2) {
        this.p(this.m(d2), gb.Q(d2), gb.L(d2));
        this.L.set((float)vec3d.x, (float)vec3d.y, (float)vec3d.z);
        this.b.transformPosition(this.L);
        this.X.transformPosition(this.L);
        return new Vec3d(this.L.x, this.L.y, this.L.z);
    }

    private Vec3d p(w3 w32, Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.add(0.0, -this.K.minimumY(), 0.0).multiply(this.i).add(this.D);
        double d2 = Math.cos(w32.u);
        double d3 = Math.sin(w32.u);
        return w32.P.add(vec3d2.x * d2 - vec3d2.z * d3, vec3d2.y, vec3d2.x * d3 + vec3d2.z * d2);
    }

    public Vec3d z(w3 w32, double d2) {
        return this.p(w32, this.o(q, d2));
    }

    public Vec3d H(w3 w32, double d2) {
        return this.p(w32, this.o(l, d2));
    }

    public l Q(w3 w32, double d2, Vec3d vec3d) {
        this.p(this.m(d2), gb.Q(d2), gb.L(d2));
        float[] fArray = this.K.vertices();
        for (int i2 = 0; i2 < this.M.length; ++i2) {
            int n2 = i2 * 5;
            float f2 = fArray[n2];
            float f3 = fArray[n2 + 1];
            float f4 = fArray[n2 + 2];
            this.L.set(f2, f3, f4);
            this.b.transformPosition(this.L);
            float f5 = this.M[i2];
            float f6 = this.p[i2];
            float f7 = f2 + (this.L.x - f2) * f5;
            float f8 = f3 + (this.L.y - f3) * f5;
            float f9 = f4 + (this.L.z - f4) * f5;
            this.L.set(f7, f8, f9);
            this.X.transformPosition(this.L);
            this.V[n2] = f7 + (this.L.x - f7) * f6;
            this.V[n2 + 1] = f8 + (this.L.y - f8) * f6;
            this.V[n2 + 2] = f9 + (this.L.z - f9) * f6;
        }
        double d3 = Math.cos(w32.u);
        double d4 = Math.sin(w32.u);
        Vec3d vec3d2 = w32.P.add(this.D.x * d3 - this.D.z * d4, 0.0, this.D.x * d4 + this.D.z * d3);
        Matrix4f matrix4f = new Matrix4f().translation((float)(vec3d2.x - vec3d.x), (float)(vec3d2.y - vec3d.y), (float)(vec3d2.z - vec3d.z)).rotateY((float)(-w32.u)).scale((float)this.i).translate(0.0f, -this.K.minimumY(), 0.0f);
        Vec3d[] Vec3dArray = new Vec3d[14];
        for (int i3 = 0; i3 < Vec3dArray.length; ++i3) {
            Vec3dArray[i3] = this.z(w32, Math.max(1.28, d2 - 0.13 + (double)i3 * 0.13 / (double)(Vec3dArray.length - 1)));
        }
        double d5 = w3.N(d2 / 0.42) * w3.N((4.6 - d2) / 1.15);
        return new l(this.V, this.K.colors(), matrix4f, d5, vec3d2, this.H(w32, d2), this.z(w32, d2), Vec3dArray);
    }

    public static w3.n i(w3 w32, int n2, double d2) {
        double d3 = w3.N((d2 - 1.56) / 0.28);
        double d4 = d3 * Math.PI / 2.0;
        double d5 = w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d6 = (24.0 - w3.V[n2][1]) / 16.0 * 0.9375;
        double d7 = d6 * Math.sin(d4);
        double d8 = Math.cos(w32.u);
        double d9 = Math.sin(w32.u);
        Vec3d vec3d = w32.P.add(d5 * d8 - d7 * d9, d6 * Math.cos(d4) + 0.27 * d3, d5 * d9 + d7 * d8);
        double d10 = w3.N((3.65 - d2) / 0.9);
        double d11 = w3.N((d2 - 2.6) / 1.05);
        return new w3.n(vec3d, -d4, 0.0, 0.0, 1.0, d10, d11, d3 >= 1.0);
    }

    public static final class l {
        private final float[] m;
        private final int[] e;
        private final Matrix4f w;
        private final double i;
        private final Vec3d O;
        private final Vec3d n;
        private final Vec3d s;
        private final Vec3d[] a;

        public l(float[] fArray, int[] nArray, Matrix4f matrix4f, double d2, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d[] Vec3dArray) {
            this.m = fArray;
            this.e = nArray;
            this.w = matrix4f;
            this.i = d2;
            this.O = vec3d;
            this.n = vec3d2;
            this.s = vec3d3;
            this.a = Vec3dArray;
        }




        public float[] d() {
            return this.m;
        }

        public int[] V() {
            return this.e;
        }

        public Matrix4f L() {
            return this.w;
        }

        public double X() {
            return this.i;
        }

        public Vec3d M() {
            return this.O;
        }

        public Vec3d G() {
            return this.n;
        }

        public Vec3d e() {
            return this.s;
        }

        public Vec3d[] Q() {
            return this.a;
        }
    }
}

