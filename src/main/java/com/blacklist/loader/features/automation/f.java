/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.features.automation.z;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class f {
    public static long d(int n2, int n3, int n4) {
        return ((long)n2 & 0x3FFFFFFL) << 38 | ((long)n4 & 0x3FFFFFFL) << 12 | (long)(n3 & 0xFFF);
    }

    public static List<r> a(z z2, int n2, int n3) {
        return f.b(z2, n2, n3, false);
    }

    public static List<r> b(z z2, int n2, int n3, boolean bl) {
        z.u u2 = z2.V(n2);
        int n4 = u2.a();
        int n5 = u2.N();
        z.l l5 = z2.z();
        boolean bl2 = z2.X();
        int n6 = bl2 ? l5.v() : l5.T();
        int n7 = bl2 ? l5.Q() : l5.H();
        ArrayList<r> arrayList = new ArrayList<r>();
        HashSet<Long> hashSet = new HashSet<Long>();
        int[] nArray = new int[]{Integer.MIN_VALUE};
        int n8 = z2.W();
        int n9 = n3 - n4;
        for (int i2 = 0; i2 < n8; ++i2) {
            int n10;
            int[] nArray2 = z2.A(i2, n2);
            int n11 = z2.k(i2, n2);
            int n12 = bl ? -z2.J(i2, n2) : z2.J(i2, n2);
            int n13 = n12 > 0 ? n6 : n7;
            int n14 = n12 > 0 ? n7 : n6;
            int n15 = Math.abs(n14 - n13) + 1;
            boolean bl3 = z2.Q(i2, n2);
            int n16 = 0;
            if (i2 == 0) {
                if (n9 > 0 && n3 <= n5 + 1 && n15 >= n9 + 1) {
                    for (n10 = 1; n10 <= n9; ++n10) {
                        int var26_28 = n3 + 1 - n10;
                        ArrayList<y> arrayList2 = new ArrayList<y>(3);
                        for (int var28_31 = var26_28 + 1; var28_31 >= var26_28 - 1; --var28_31) {
                            if (var28_31 < n4 || var28_31 > n5) continue;
                            arrayList2.add(f.b(bl2, n13 + n10 * n12, var28_31, n11));
                        }
                        arrayList.add(f.A(i.R, bl2, n13 + (n10 - 1) * n12, var26_28, n11, n12, 0, arrayList2, false));
                    }
                    for (n10 = n9 - 1; n10 >= 0; --n10) {
                        arrayList.add(f.T(i.W, bl2, n13 + n10 * n12, -n12, nArray2, n11, n4, n5, bl3, hashSet, nArray));
                    }
                    n16 = n9;
                }
            } else {
                int[] nArray3 = z2.A(i2 - 1, n2);
                int var26_28 = nArray2[0] > nArray3[0] ? 1 : -1;
                int n17 = var26_28 > 0 ? nArray2[0] : nArray2[1];
                int var28_31 = var26_28 > 0 ? nArray2[1] : nArray2[0];
                for (int i3 = n17; i3 != var28_31 + var26_28; i3 += var26_28) {
                    int n18 = var26_28 > 0 ? Math.min(i3 - 1, n11) : Math.max(i3 + 1, n11);
                    ArrayList<y> arrayList3 = new ArrayList<y>();
                    for (int i4 = n5; i4 >= n4; --i4) {
                        y y2 = f.b(bl2, n13, i4, i3);
                        if (!hashSet.add(y2.p())) continue;
                        arrayList3.add(y2);
                    }
                    nArray[0] = i3;
                    arrayList.add(f.A(i.h, bl2, n13, n4, n18, 0, var26_28, arrayList3, false));
                }
                n16 = 1;
            }
            for (n10 = n16; n10 < n15; ++n10) {
                arrayList.add(f.T(i.Q, bl2, n13 + n10 * n12, n12, nArray2, n11, n4, n5, bl3, hashSet, nArray));
            }
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static r T(i i2, boolean bl, int n2, int n3, int[] nArray, int n4, int n5, int n6, boolean bl2, Set<Long> set, int[] nArray2) {
        ArrayList<y> arrayList = new ArrayList<y>();
        boolean bl3 = nArray2[0] == Integer.MIN_VALUE || Math.abs(nArray2[0] - nArray[0]) <= Math.abs(nArray2[0] - nArray[1]);
        for (int i3 = n6; i3 >= n5; --i3) {
            for (int i4 = 0; i4 <= nArray[1] - nArray[0]; ++i4) {
                int n7 = bl3 ? nArray[0] + i4 : nArray[1] - i4;
                y y2 = f.b(bl, n2, i3, n7);
                if (set.add(y2.p())) {
                    arrayList.add(y2);
                }
                nArray2[0] = n7;
            }
            bl3 = !bl3;
        }
        return f.A(i2, bl, n2 - n3, n5, n4, n3, 0, arrayList, bl2);
    }

    private static r A(i i2, boolean bl, int n2, int n3, int n4, int n5, int n6, List<y> list, boolean bl2) {
        int n7 = bl ? n2 : n4;
        int n8 = bl ? n4 : n2;
        int n9 = bl ? n5 : n6;
        int n10 = bl ? n6 : n5;
        return new r(i2, n7, n3, n8, n9, n10, List.copyOf(list), bl2);
    }

    private static y b(boolean bl, int n2, int n3, int n4) {
        return bl ? new y(n2, n3, n4) : new y(n4, n3, n2);
    }

    public static r R(List<r> list, Collection<Long> collection, int n2, int n3) {
        r r10 = null;
        boolean bl = false;
        int n4 = Integer.MAX_VALUE;
        for (r r11 : list) {
            boolean bl2 = collection.contains(com.blacklist.loader.features.automation.r.P(r11.r(), r11.x()));
            int n5 = Math.abs(r11.r() - n2) + Math.abs(r11.x() - n3);
            if (r10 != null && (!bl2 || bl) && (bl2 != bl || n5 >= n4)) continue;
            r10 = r11;
            bl = bl2;
            n4 = n5;
        }
        return r10;
    }

    public static List<x> o(Collection<Long> collection, int n2, int n3, int n4) {
        ArrayList<x> arrayList = new ArrayList<x>();
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (long l5 : collection) {
            int n5 = com.blacklist.loader.features.automation.r.m(l5);
            int n6 = com.blacklist.loader.features.automation.r.H(l5);
            int n7 = Math.abs(n5 - n2) + Math.abs(n6 - n3);
            for (int[] nArray : nArrayArray) {
                int n8 = n5 + nArray[0];
                int n9 = n6 + nArray[1];
                if (Math.abs(n8 - n2) + Math.abs(n9 - n3) >= n7 || collection.contains(com.blacklist.loader.features.automation.r.P(n8, n9))) continue;
                arrayList.add(new x(n5, n6, nArray[0], nArray[1]));
            }
        }
        arrayList.sort(Comparator.comparingInt((x x2) -> Math.abs(x2.c() + x2.B() - n2) + Math.abs(x2.b() + x2.n() - n3)).thenComparingInt(x2 -> Math.min(Math.abs(x2.c() + x2.B() - n2), Math.abs(x2.b() + x2.n() - n3))).thenComparingInt(x::c).thenComparingInt(x::b).thenComparingInt(x::B).thenComparingInt(x::n));
        return arrayList.size() > n4 ? List.copyOf(arrayList.subList(0, n4)) : List.copyOf(arrayList);
    }

    private f() {
    }

    public static final class y {
        private final int W;
        private final int H;
        private final int h;

        public y(int n2, int n3, int n4) {
            this.W = n2;
            this.H = n3;
            this.h = n4;
        }

        public long p() {
            return f.d(this.W, this.H, this.h);
        }




        public int C() {
            return this.W;
        }

        public int d() {
            return this.H;
        }

        public int b() {
            return this.h;
        }
    }

    public static enum i {

        R,
        W,
        Q,
        h;

    }

    public static final class r {
        private final i p;
        private final int y;
        private final int k;
        private final int a;
        private final int g;
        private final int J;
        private final List<y> W;
        private final boolean A;

        public r(i i2, int n2, int n3, int n4, int n5, int n6, List<y> list, boolean bl) {
            this.p = i2;
            this.y = n2;
            this.k = n3;
            this.a = n4;
            this.g = n5;
            this.J = n6;
            this.W = list;
            this.A = bl;
        }

        public y D() {
            return new y(this.y + this.g, this.k + 1, this.a + this.J);
        }




        public i J() {
            return this.p;
        }

        public int r() {
            return this.y;
        }

        public int p() {
            return this.k;
        }

        public int x() {
            return this.a;
        }

        public int h() {
            return this.g;
        }

        public int E() {
            return this.J;
        }

        public List<y> U() {
            return this.W;
        }

        public boolean K() {
            return this.A;
        }
    }

    public static final class x {
        private final int W;
        private final int g;
        private final int i;
        private final int n;

        public x(int n2, int n3, int n4, int n5) {
            this.W = n2;
            this.g = n3;
            this.i = n4;
            this.n = n5;
        }




        public int c() {
            return this.W;
        }

        public int b() {
            return this.g;
        }

        public int B() {
            return this.i;
        }

        public int n() {
            return this.n;
        }
    }
}

