/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Locale;
import java.util.function.BiPredicate;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class sy {
    public static final float g = 1.15f;
    public static final double b = 0.35;
    public static final double I = 1.5;
    public static final double F = -0.3;
    public static final double h = 0.1;
    public static final double G = 16.0;
    public static final double Y = 1.8;
    public static final double v = 0.3;

    public static int w(k[] kArray, boolean bl, boolean bl2) {
        int n2 = -1;
        boolean bl3 = false;
        float f2 = 0.0f;
        for (k k2 : kArray) {
            boolean bl4;
            if (k2 == null || !k2.B() || k2.n() || !bl && k2.W() == 0) continue;
            boolean bl5 = bl4 = bl && bl2 && k2.L() > 0;
            if (n2 >= 0 && (bl3 && !bl4 || bl3 == bl4 && k2.N() <= f2)) continue;
            n2 = k2.H();
            bl3 = bl4;
            f2 = k2.N();
        }
        return n2;
    }

    public static boolean b(boolean bl, float f2, float f3) {
        return bl || !(f2 < f3 * 1.15f);
    }

    public static double m(double d2) {
        if (d2 <= 3.0) {
            return 4.0 * d2;
        }
        if (d2 <= 8.0) {
            return 12.0 + 2.0 * (d2 - 3.0);
        }
        return 22.0 + d2 - 8.0;
    }

    public static float w(float f2, float f3, float f4, int n2) {
        float f5 = Math.clamp(f3 - f2 / (2.0f + f4 / 4.0f), f3 * 0.2f, 20.0f) / 25.0f;
        return f2 * (1.0f - Math.clamp(f5 - 0.15f * (float)n2, 0.0f, 1.0f));
    }

    public static float o(double d2, float f2, double d3, boolean bl, boolean bl2, int n2, boolean bl3, int n3, float f3, float f4, int n4) {
        float f5 = (float)(1.0 + d2) * (0.2f + 0.8f * f2 * f2);
        if (bl && bl2) {
            f5 += (float)(sy.m(d3) + 0.5 * (double)n2 * d3);
        }
        if (bl3) {
            f5 *= 1.5f;
        }
        if (n3 > 0) {
            f5 += f2 * (0.5f * (float)n3 + 0.5f);
        }
        return sy.w(f5, f3, f4, n4);
    }

    public static boolean Y(boolean bl, boolean bl2, boolean bl3, double d2, double d3, boolean bl4, boolean bl5, boolean bl6) {
        return bl && !bl2 && bl3 && d2 >= d3 && (bl4 || bl5 && bl6);
    }

    public static double n(double d2, double d3, double d4) {
        if (Double.isNaN(d3)) {
            return d2;
        }
        return Math.max(0.0, Math.min(d2, d3 - d4));
    }

    public static boolean N(boolean bl, boolean bl2, float f2, float f3, int n2, boolean bl3) {
        boolean bl4 = f2 <= 0.9f && f3 > 0.9f;
        return bl && (bl2 || bl4 || n2 > 0 || bl3);
    }

    public static n B(String string, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (!bl || bl2 || !bl3) {
            return n.b;
        }
        if (!bl4 || "Off".equals(string)) {
            return n.A;
        }
        return "Next Tick".equals(string) ? n.I : n.x;
    }

    public static String J(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7, double d2, double d3, boolean bl8, boolean bl9, boolean bl10, boolean bl11) {
        if (bl) {
            return "another action this tick";
        }
        if (bl2) {
            return "your own click this tick";
        }
        if (bl3) {
            return "an item use this tick";
        }
        if (bl4) {
            return "another rotation owner";
        }
        if (!bl5) {
            return "busy hands";
        }
        if (!bl6) {
            return "not falling";
        }
        if (!bl7) {
            return "fall of 1.5 blocks not reached";
        }
        if (d2 < d3) {
            return String.format(Locale.ROOT, "fall %.1f under Min Fall %.1f", d2, d3);
        }
        if (bl8) {
            return "smash already landed this fall";
        }
        if (bl9) {
            return "waiting for the server to confirm the last smash";
        }
        if (!bl10) {
            return "no usable mace";
        }
        if (!bl11) {
            return "facing not on the target yet";
        }
        return null;
    }

    public static boolean r(double d2, double d3, int n2, int n3) {
        return d2 < -0.3 && d3 > -0.1 || n3 > n2;
    }

    public static int b(int n2) {
        return Math.max(0, n2) + 3;
    }

    public static double r(double d2, boolean bl, double d3, int n2, double d4) {
        if (!bl || d3 <= 0.0) {
            return d2;
        }
        return Math.max(d2, Math.min(16.0, d4 + d3 * (double)(Math.max(0, n2) + 1)));
    }

    public static double ringRadius(double d2, double d3, double d4) {
        double d5 = Math.max(0.0, d3 - (d4 + 1.8));
        if (d2 <= 0.0 || d5 >= d2) {
            return 0.0;
        }
        return Math.sqrt(d2 * d2 - d5 * d5) + 0.3;
    }

    public static boolean M(boolean bl, double d2, Vec3d vec3d, Vec3d vec3d3, Box box, Vec3d vec3d4, float f2, Vec3d vec3d5, BiPredicate<Vec3d, Vec3d> biPredicate) {
        double d3 = d2 - 0.35;
        if (!bl || d3 <= 0.0) {
            return false;
        }
        Vec3d vec3d6 = vec3d.add(vec3d3);
        Box box2 = box.offset(vec3d4).expand(f2);
        if (box2.contains(vec3d6)) {
            return true;
        }
        return box2.raycast(vec3d6, vec3d6.add(vec3d5.multiply(d3))).filter(vec3d2 -> biPredicate.test(vec3d6, (Vec3d)vec3d2)).isPresent();
    }

    private sy() {
    }

    public static final class k {
        private final int N;
        private final boolean X;
        private final boolean L;
        private final int y;
        private final int z;
        private final float n;

        public k(int n2, boolean bl, boolean bl2, int n3, int n4, float f2) {
            this.N = n2;
            this.X = bl;
            this.L = bl2;
            this.y = n3;
            this.z = n4;
            this.n = f2;
        }




        public int H() {
            return this.N;
        }

        public boolean B() {
            return this.X;
        }

        public boolean n() {
            return this.L;
        }

        public int W() {
            return this.y;
        }

        public int L() {
            return this.z;
        }

        public float N() {
            return this.n;
        }
    }

    public static enum n {

        b,
        x,
        I,
        A;

    }
}

