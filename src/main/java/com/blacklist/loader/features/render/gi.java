/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class gi {
    private static final int o = 64;
    private static final int k = 3;
    public static final List<a> b = gi.D();
    private static final double[] c = new double[65];
    private static final double[] L = new double[65];

    private static j s(double d2, int n2, double d3) {
        double d4 = (double)n2 * Math.PI * 2.0 / 64.0;
        double d5 = Math.cos(d4);
        double d6 = Math.sin(d4);
        double d7 = 0.76 + 0.18 * Math.max(0.0, -0.6 * d5 + 0.8 * d6);
        return new j(d5 * d2, d3, d6 * d2, d2, d7);
    }

    private static List<a> D() {
        int n2;
        ArrayList<a> arrayList = new ArrayList<a>();
        for (n2 = 0; n2 < 3; ++n2) {
            double d2 = (double)n2 / 3.0;
            double d3 = (double)(n2 + 1) / 3.0;
            for (int i2 = 0; i2 < 64; ++i2) {
                arrayList.add(new a(gi.s(d2, i2, 1.0 - d2), gi.s(d3, i2, 1.0 - d3), gi.s(d3, i2 + 1, 1.0 - d3), gi.s(d2, i2 + 1, 1.0 - d2), false));
            }
        }
        for (n2 = 0; n2 < 64; ++n2) {
            arrayList.add(new a(gi.s(0.96, n2, -0.022), gi.s(1.0, n2, 0.0), gi.s(1.0, n2 + 1, 0.0), gi.s(0.96, n2 + 1, -0.022), true));
        }
        return List.copyOf(arrayList);
    }

    public static int Z(int n2, double d2) {
        return n2 & 0xFF000000 | (int)((double)(n2 >>> 16 & 0xFF) * d2) << 16 | (int)((double)(n2 >>> 8 & 0xFF) * d2) << 8 | (int)((double)(n2 & 0xFF) * d2);
    }

    public static void J(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, double d4, int n2, int n3, boolean bl) {
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        for (a a2 : b) {
            gi.g(geometrySink, matrix4f, a2.f, a2.S, d2, d3, d4, n2, n3);
            gi.g(geometrySink, matrix4f, a2.H, a2.S, d2, d3, d4, n2, n3);
            gi.g(geometrySink, matrix4f, a2.O, a2.S, d2, d3, d4, n2, n3);
            gi.g(geometrySink, matrix4f, a2.P, a2.S, d2, d3, d4, n2, n3);
        }
        if (!bl) {
            return;
        }
        geometrySink.blend(ParticleEmitter.Blend.ADDITIVE);
        gi.l(geometrySink, matrix4f, d2, d4, 0.014, ColorUtil.fade((int)n3, (double)0.22));
        gi.l(geometrySink, matrix4f, d2, d4, 0.004, ColorUtil.mix((int)n3, (int)(n3 & 0xFF000000 | 0xFFFFFF), (double)0.52));
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
    }

    private static void l(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, double d4, int n2) {
        float f2 = (float)(-0.503 - d3);
        for (int i2 = 0; i2 < 64; ++i2) {
            geometrySink.modelVertex(matrix4f, (float)(c[i2] * (d2 - d4)), f2, (float)(L[i2] * (d2 - d4)), n2);
            geometrySink.modelVertex(matrix4f, (float)(c[i2] * (d2 + d4)), f2, (float)(L[i2] * (d2 + d4)), n2);
            geometrySink.modelVertex(matrix4f, (float)(c[i2 + 1] * (d2 + d4)), f2, (float)(L[i2 + 1] * (d2 + d4)), n2);
            geometrySink.modelVertex(matrix4f, (float)(c[i2 + 1] * (d2 - d4)), f2, (float)(L[i2 + 1] * (d2 - d4)), n2);
        }
    }

    private static void g(GeometrySink geometrySink, Matrix4f matrix4f, j j2, boolean bl, double d2, double d3, double d4, int n2, int n3) {
        int n4 = bl ? gi.Z(n3, 0.58) : gi.Z(ColorUtil.mix((int)n2, (int)n3, (double)j2.G), j2.m);
        gi.H(geometrySink, matrix4f, j2, d2, d3, d4, n4);
    }

    private static void H(GeometrySink geometrySink, Matrix4f matrix4f, j j2, double d2, double d3, double d4, int n2) {
        geometrySink.modelVertex(matrix4f, (float)(j2.M * d2), (float)(-0.5 - d4 - j2.c * d3), (float)(j2.Y * d2), n2);
    }

    private gi() {
    }

    static {
        for (int i2 = 0; i2 <= 64; ++i2) {
            gi.c[i2] = Math.cos((double)i2 * Math.PI * 2.0 / 64.0);
            gi.L[i2] = Math.sin((double)i2 * Math.PI * 2.0 / 64.0);
        }
    }

    public static final class j {
        private final double M;
        private final double c;
        private final double Y;
        private final double G;
        private final double m;

        public j(double d2, double d3, double d4, double d5, double d6) {
            this.M = d2;
            this.c = d3;
            this.Y = d4;
            this.G = d5;
            this.m = d6;
        }




        public double T() {
            return this.M;
        }

        public double q() {
            return this.c;
        }

        public double Z() {
            return this.Y;
        }

        public double D() {
            return this.G;
        }

        public double z() {
            return this.m;
        }
    }

    public static final class a {
        private final j f;
        private final j H;
        private final j O;
        private final j P;
        private final boolean S;

        public a(j j2, j j3, j j4, j j5, boolean bl) {
            this.f = j2;
            this.H = j3;
            this.O = j4;
            this.P = j5;
            this.S = bl;
        }




        public j z() {
            return this.f;
        }

        public j j() {
            return this.H;
        }

        public j l() {
            return this.O;
        }

        public j n() {
            return this.P;
        }

        public boolean R() {
            return this.S;
        }
    }
}

