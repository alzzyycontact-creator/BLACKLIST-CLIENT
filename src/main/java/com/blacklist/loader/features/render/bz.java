/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;

public final class bz {
    public static boolean E(int n2, int n3) {
        return n2 > 0 && n2 > n3;
    }

    /**
     * Eight colours from Light Debug, one per light band: 1-2, 3-4, 5-6, 7-8,
     * 9-10, 11-12, 13-14 and 15. Null keeps the automatic orange-to-cyan ramp.
     */
    private static volatile int[] q = null;

    public static void palette(int[] nArray) {
        q = nArray == null ? null : (int[])nArray.clone();
    }

    public static int M(int n2, int n3) {
        int[] nArray = bz.q;
        if (nArray != null && nArray.length == 8 && n2 > 0) {
            int n4 = Math.min(nArray.length - 1, (n2 - 1) >> 1);
            return Math.clamp((long)n3, 0, 255) << 24 | nArray[n4] & 0xFFFFFF;
        }
        float f2 = Math.clamp((float)n2 / 15.0f, 0.0f, 1.0f);
        return Math.clamp((long)n3, 0, 255) << 24 | Math.round(50.0f + 150.0f * f2) << 16 | Math.round(130.0f * f2) << 8 | Math.round(70.0f + 185.0f * f2);
    }

    public static List<x> P(byte[] byArray, int n2, int n3, int n4) {
        if (byArray.length % 256 != 0) {
            throw new IllegalArgumentException("Incomplete light layers");
        }
        ArrayList<x> arrayList = new ArrayList<x>();
        int n5 = 0;
        while (n5 < byArray.length) {
            int n6 = byArray[n5] & 0xF;
            int n7 = n5++;
            if (n6 == 0) continue;
            while ((++n5 & 0xF) != 0 && n5 < byArray.length && byArray[n5] == n6) {
            }
            arrayList.add(new x(n2 * 16 + (n7 & 0xF), n4 + (n7 >> 8), n3 * 16 + (n7 >> 4 & 0xF), n5 - n7, n6));
        }
        return List.copyOf(arrayList);
    }

    private bz() {
    }

    public static final class x {
        private final int j;
        private final int E;
        private final int n;
        private final int a;
        private final int t;

        public x(int n2, int n3, int n4, int n5, int n6) {
            this.j = n2;
            this.E = n3;
            this.n = n4;
            this.a = n5;
            this.t = n6;
        }




        public int o() {
            return this.j;
        }

        public int P() {
            return this.E;
        }

        public int I() {
            return this.n;
        }

        public int y() {
            return this.a;
        }

        public int m() {
            return this.t;
        }
    }
}

