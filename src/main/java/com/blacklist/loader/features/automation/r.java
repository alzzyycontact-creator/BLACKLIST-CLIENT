/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class r {
    private static final int[][] U = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int[][] n = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    public static List<f> e(x x2, int n2, int n3, t t2, p p2, int n4) {
        if (t2.C(n2, n3)) {
            return List.of();
        }
        HashMap<Long, Long> hashMap = new HashMap<Long, Long>();
        ArrayDeque<long[]> arrayDeque = new ArrayDeque<long[]>();
        long l5 = r.P(n2, n3);
        hashMap.put(l5, l5);
        arrayDeque.add(new long[]{n2, n3});
        while (!arrayDeque.isEmpty() && hashMap.size() <= n4) {
            List<f> list;
            int n5;
            int n6;
            long[] lArray = (long[])arrayDeque.poll();
            int n7 = (int)lArray[0];
            int n8 = (int)lArray[1];
            for (int[] nArray : U) {
                n6 = n7 + nArray[0];
                n5 = n8 + nArray[1];
                list = r.h(x2, t2, p2, hashMap, arrayDeque, n7, n8, n6, n5, l5);
                if (list == null) continue;
                return list;
            }
            for (int[] nArray : n) {
                n6 = n7 + nArray[0];
                n5 = n8 + nArray[1];
                if (!r.J(x2, p2, n7 + nArray[0], n8) || !r.J(x2, p2, n7, n8 + nArray[1]) || (list = r.h(x2, t2, p2, hashMap, arrayDeque, n7, n8, n6, n5, l5)) == null) continue;
                return list;
            }
        }
        return null;
    }

    private static boolean J(x x2, p p2, int n2, int n3) {
        return p2.q(n2, n3) && x2.l(n2, n3);
    }

    private static List<f> h(x x2, t t2, p p2, Map<Long, Long> map, ArrayDeque<long[]> arrayDeque, int n2, int n3, int n4, int n5, long l5) {
        long l9 = r.P(n4, n5);
        if (map.containsKey(l9) || !r.J(x2, p2, n4, n5)) {
            return null;
        }
        map.put(l9, r.P(n2, n3));
        if (t2.C(n4, n5)) {
            return r.x(map, l9, l5);
        }
        arrayDeque.add(new long[]{n4, n5});
        return null;
    }

    private static List<f> x(Map<Long, Long> map, long l5, long l9) {
        ArrayList<f> arrayList = new ArrayList<f>();
        long l10 = l5;
        while (l10 != l9) {
            arrayList.add(new f(r.m(l10), r.H(l10)));
            l10 = map.get(l10);
        }
        Collections.reverse(arrayList);
        return arrayList;
    }

    public static long P(int n2, int n3) {
        return (long)n2 << 32 ^ (long)n3 & 0xFFFFFFFFL;
    }

    public static int m(long l5) {
        return (int)(l5 >> 32);
    }

    public static int H(long l5) {
        return (int)l5;
    }

    private r() {
    }

    public static interface t {
        public boolean C(int var1, int var2);
    }

    public static interface x {
        public boolean l(int var1, int var2);
    }

    public static final class p {
        private final int o;
        private final int C;
        private final int r;
        private final int h;

        public p(int n2, int n3, int n4, int n5) {
            this.o = n2;
            this.C = n3;
            this.r = n4;
            this.h = n5;
        }

        public boolean q(int n2, int n3) {
            return n2 >= this.o && n2 <= this.r && n3 >= this.C && n3 <= this.h;
        }




        public int T() {
            return this.o;
        }

        public int n() {
            return this.C;
        }

        public int k() {
            return this.r;
        }

        public int P() {
            return this.h;
        }
    }

    public static final class f {
        private final int o;
        private final int A;

        public f(int n2, int n3) {
            this.o = n2;
            this.A = n3;
        }




        public int h() {
            return this.o;
        }

        public int p() {
            return this.A;
        }
    }
}

