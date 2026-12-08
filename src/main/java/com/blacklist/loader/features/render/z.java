/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear$Accessory
 *  com.blacklist.render.GeometrySink
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.loader.features.render.gg;
import com.blacklist.loader.features.render.s;
import com.blacklist.render.GeometrySink;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class z {
    public static final double p = 0.995;
    public static final float a = 0.118f;
    public static final float j = 0.19666666f;
    private static final int[] w = new int[]{0, 1, 3, 2};
    private static final float E = 0.32f;
    private static final List<c> F = z.n();

    private static List<c> n() {
        ArrayList<c> arrayList = new ArrayList<c>();
        for (int i2 = 0; i2 < w.length; ++i2) {
            float f2 = (float)Math.toRadians(90 * i2);
            arrayList.add(new c(w[i2], 0.32f * (float)Math.sin(f2), 0.0f, -0.32f * (float)Math.cos(f2), f2));
        }
        return List.copyOf(arrayList);
    }

    public static List<c> z(Headwear.Accessory accessory) {
        return accessory == Headwear.Accessory.CROWN ? F : List.of();
    }

    public static Matrix4f B(Matrix4f matrix4f, c c2, double d2, Matrix4f matrix4f2) {
        float f2 = (float)d2;
        return matrix4f2.set((Matrix4fc)matrix4f).translate(c2.f() * f2, -0.5f - c2.B() * f2, c2.O() * f2).rotateY((float)Math.PI - c2.Y()).rotateZ((float)Math.PI).scale(0.19666666f * f2);
    }

    private z() {
    }

    public static double w(Headwear.Accessory accessory, double d2) {
        return (double)(accessory == Headwear.Accessory.CROWN ? s.d().D() : gg.c) * d2;
    }

    public static void c(GeometrySink geometrySink, Matrix4f matrix4f, Headwear.Accessory accessory, double d2, double d3, boolean bl, double d4, double d5) {
        if (accessory == Headwear.Accessory.CROWN) {
            s.B(geometrySink, matrix4f, d2, d3, bl, d4);
        } else {
            gg.c(geometrySink, matrix4f, d2, d3, d5);
        }
    }

    public static final class c {
        private final int e;
        private final float N;
        private final float n;
        private final float I;
        private final float w;

        public c(int n2, float f2, float f3, float f4, float f5) {
            this.e = n2;
            this.N = f2;
            this.n = f3;
            this.I = f4;
            this.w = f5;
        }




        public int N() {
            return this.e;
        }

        public float f() {
            return this.N;
        }

        public float B() {
            return this.n;
        }

        public float O() {
            return this.I;
        }

        public float Y() {
            return this.w;
        }
    }
}

