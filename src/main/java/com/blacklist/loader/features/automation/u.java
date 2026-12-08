/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.features.automation.m;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;

public final class u {
    public static final double d = 1.62;
    public static final double a = 4.3;
    public static final int n = 32;

    public static int K(a a2, int n2, int n3, int n4, Map<Long, Integer> map) {
        if (!a2.a()) {
            return 0;
        }
        int n5 = 0;
        for (int i2 = 0; i2 < 16; ++i2) {
            for (int i3 = 0; i3 < 16; ++i3) {
                for (int i4 = 0; i4 < 16; ++i4) {
                    BlockState blockState = a2.G(i4, i2, i3);
                    if (!blockState.isOf(Blocks.RESPAWN_ANCHOR)) continue;
                    map.put(m.L(n2 + i4, n3 + i2, n4 + i3), u.n(blockState));
                    ++n5;
                }
            }
        }
        return n5;
    }

    public static int n(BlockState blockState) {
        return blockState.contains(RespawnAnchorBlock.CHARGES) ? blockState.get(RespawnAnchorBlock.CHARGES) : 0;
    }

    public static j z(w w10, int n2, int n3, int n4, p p2) {
        int n5;
        ArrayList<f> arrayList = new ArrayList<f>();
        ArrayList<f> arrayList2 = new ArrayList<f>();
        int n6 = 0;
        int n7 = 0;
        int n8 = (int)Math.ceil(4.3);
        for (int i2 = (int)Math.floor((double)n3 + 0.5 - 4.3 - 1.62); i2 <= (int)Math.ceil((double)n3 + 0.5 + 4.3 - 1.62); ++i2) {
            for (n5 = n2 - n8; n5 <= n2 + n8; ++n5) {
                for (int i3 = n4 - n8; i3 <= n4 + n8; ++i3) {
                    double d2;
                    double d3;
                    double d4;
                    if (n5 == n2 && i3 == n4 && i2 >= n3 - 1 && i2 <= n3 + 1 || u.e(d4 = (double)n5 + 0.5, d3 = (double)i2 + 1.62, d2 = (double)i3 + 0.5, n2, n3, n4) > 4.3 || !w10.B(n5, i2, i3) || !w10.k(n5, i2 - 1, i3) || !w10.p(n5, i2, i3) || !w10.p(n5, i2 + 1, i3) || n5 == n2 && i3 == n4 && i2 - 1 == n3) continue;
                    if (u.q(w10, n5, i2, i3) || u.q(w10, n5, i2 + 1, i3)) {
                        ++n6;
                        continue;
                    }
                    if (w10.e(n5, i2, i3) || w10.e(n5, i2 + 1, i3)) {
                        ++n7;
                        continue;
                    }
                    if (p2 == null || !p2.G(d4, d3, d2, n2, n3, n4)) continue;
                    arrayList.add(new f(n5, i2, i3, true, 0, u.U(w10, n5, i2, i3, n2, n3, n4)));
                }
            }
        }
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (n5 = 0; n5 >= -1; --n5) {
            for (int[] nArray : nArrayArray) {
                int n9 = n2 + nArray[0];
                int n10 = n3 + n5;
                int n11 = n4 + nArray[1];
                if (!w10.B(n9, n10, n11) || !w10.k(n9, n10 - 1, n11)) continue;
                if (u.q(w10, n9, n10, n11) || u.q(w10, n9, n10 + 1, n11)) {
                    ++n6;
                    continue;
                }
                int n12 = 0;
                boolean bl = true;
                for (int i4 = 0; i4 <= 1 && bl; ++i4) {
                    if (w10.p(n9, n10 + i4, n11)) continue;
                    if (w10.e(n9, n10 + i4, n11) || w10.T(n9, n10 + i4, n11) < 0.0) {
                        bl = false;
                        continue;
                    }
                    ++n12;
                }
                if (!bl || n12 == 0) continue;
                arrayList2.add(new f(n9, n10, n11, false, n12, (double)(2 + n12) + u.U(w10, n9, n10, n11, n2, n3, n4)));
            }
        }
        Comparator<f> comparator = Comparator.comparingDouble(f::h).thenComparingInt(f::x).thenComparingInt(f::V).thenComparingInt(f::S);
        arrayList.sort(comparator);
        arrayList2.sort(comparator);
        return new j(List.copyOf(arrayList), List.copyOf(arrayList2), n6, n7);
    }

    public static double U(w w10, int n2, int n3, int n4, int n5, int n6, int n7) {
        double d2 = (double)n2 + 0.5;
        double d3 = (double)n3 + 1.62;
        double d4 = (double)n4 + 0.5;
        double d5 = u.e(d2, d3, d4, n5, n6, n7);
        double d6 = Math.toDegrees(Math.atan2(d3 - ((double)n6 + 0.5), Math.hypot((double)n5 + 0.5 - d2, (double)n7 + 0.5 - d4)));
        double d7 = d5;
        if (d5 < 1.5) {
            d7 += (1.5 - d5) * 2.0;
        }
        if (d5 > 3.5) {
            d7 += (d5 - 3.5) * 2.0;
        }
        if (d6 < -20.0) {
            d7 += (-20.0 - d6) / 10.0;
        }
        if (d6 > 60.0) {
            d7 += (d6 - 60.0) / 10.0;
        }
        if (u.Y(w10, n2, n3, n4)) {
            d7 += 2.0;
        }
        return d7;
    }

    private static boolean Y(w w10, int n2, int n3, int n4) {
        int[][] nArrayArray;
        for (int[] nArray : nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int n5;
            int n6 = n2 + nArray[0];
            int n7 = n4 + nArray[1];
            if (!w10.p(n6, n3, n7) || !w10.p(n6, n3 + 1, n7)) continue;
            for (n5 = 0; n5 < 4 && w10.B(n6, n3 - 1 - n5, n7) && !w10.l(n6, n3 - 1 - n5, n7) && !w10.e(n6, n3 - 1 - n5, n7); ++n5) {
            }
            if (n5 <= 3) continue;
            return true;
        }
        return false;
    }

    public static boolean q(w w10, int n2, int n3, int n4) {
        return w10.Q(n2 + 1, n3, n4) || w10.Q(n2 - 1, n3, n4) || w10.Q(n2, n3 + 1, n4) || w10.Q(n2, n3 - 1, n4) || w10.Q(n2, n3, n4 + 1) || w10.Q(n2, n3, n4 - 1);
    }

    public static String T(w w10, int n2, int n3, int n4, int n5, j j2, boolean bl, boolean bl2) {
        if (bl2) {
            return "protected";
        }
        if (u.q(w10, n2, n3, n4)) {
            return "lava";
        }
        if (n5 - n3 > 32) {
            return "deep";
        }
        if (j2 == null) {
            return "unreachable";
        }
        if (!j2.W().isEmpty()) {
            return null;
        }
        if (!j2.r().isEmpty()) {
            return bl ? null : "hidden";
        }
        if (j2.C() > 0) {
            return "underwater";
        }
        if (j2.N() > 0) {
            return "lava nearby";
        }
        return "unreachable";
    }

    public static int[] C(w w10, int n2, int n3, int n4) {
        int[] nArray = null;
        double d2 = Double.MAX_VALUE;
        for (int i2 = n3 - 1; i2 <= n3 + 1; ++i2) {
            for (int i3 = n2 - 2; i3 <= n2 + 2; ++i3) {
                for (int i4 = n4 - 2; i4 <= n4 + 2; ++i4) {
                    double d3;
                    double d4;
                    if (i3 == n2 && i4 == n4 || !w10.B(i3, i2, i4) || !w10.p(i3, i2, i4) || w10.e(i3, i2, i4) || w10.Q(i3, i2, i4) || !w10.k(i3, i2 - 1, i4) || w10.l(i3, i2 + 1, i4) || u.q(w10, i3, i2, i4) || (d4 = u.e((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5, i3, i2, i4)) > 4.0 || !((d3 = Math.abs(d4 - 2.0) + (double)Math.abs(i2 - n3) * 0.5) < d2)) continue;
                    d2 = d3;
                    nArray = new int[]{i3, i2, i4};
                }
            }
        }
        return nArray;
    }

    public static double e(double d2, double d3, double d4, int n2, int n3, int n4) {
        double d5 = (double)n2 + 0.5 - d2;
        double d6 = (double)n3 + 0.5 - d3;
        double d7 = (double)n4 + 0.5 - d4;
        return Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7);
    }

    public static p H(w w10) {
        return (d2, d3, d4, n2, n3, n4) -> {
            double[][] dArrayArray;
            for (double[] dArray : dArrayArray = new double[][]{{0.5, 0.99, 0.5}, {0.5, 0.01, 0.5}, {0.01, 0.5, 0.5}, {0.99, 0.5, 0.5}, {0.5, 0.5, 0.01}, {0.5, 0.5, 0.99}}) {
                if (!u.e(w10, d2, d3, d4, (double)n2 + dArray[0], (double)n3 + dArray[1], (double)n4 + dArray[2], n2, n3, n4)) continue;
                return true;
            }
            return false;
        };
    }

    private static boolean e(w w10, double d2, double d3, double d4, double d5, double d6, double d7, int n2, int n3, int n4) {
        double d8 = d5 - d2;
        double d9 = d6 - d3;
        double d10 = d7 - d4;
        int n5 = Math.max(1, (int)Math.ceil(Math.sqrt(d8 * d8 + d9 * d9 + d10 * d10) / 0.05));
        for (int i2 = 1; i2 <= n5; ++i2) {
            double d11 = (double)i2 / (double)n5;
            int n6 = (int)Math.floor(d2 + d8 * d11);
            int n7 = (int)Math.floor(d3 + d9 * d11);
            int n8 = (int)Math.floor(d4 + d10 * d11);
            if (n6 == n2 && n7 == n3 && n8 == n4) {
                return true;
            }
            if (!w10.l(n6, n7, n8)) continue;
            return false;
        }
        return false;
    }

    private u() {
    }

    public static interface a {
        public boolean a();

        public BlockState G(int var1, int var2, int var3);
    }

    public static interface w
    extends m.c {
        public boolean Q(int var1, int var2, int var3);

        public boolean e(int var1, int var2, int var3);

        public boolean l(int var1, int var2, int var3);
    }

    public static interface p {
        public boolean G(double var1, double var3, double var5, int var7, int var8, int var9);
    }

    public static final class f {
        private final int R;
        private final int f;
        private final int A;
        private final boolean V;
        private final int N;
        private final double l;

        public f(int n2, int n3, int n4, boolean bl, int n5, double d2) {
            this.R = n2;
            this.f = n3;
            this.A = n4;
            this.V = bl;
            this.N = n5;
            this.l = d2;
        }




        public int V() {
            return this.R;
        }

        public int x() {
            return this.f;
        }

        public int S() {
            return this.A;
        }

        public boolean l() {
            return this.V;
        }

        public int y() {
            return this.N;
        }

        public double h() {
            return this.l;
        }
    }

    public static final class j {
        private final List<f> n;
        private final List<f> z;
        private final int U;
        private final int c;

        public j(List<f> list, List<f> list2, int n2, int n3) {
            this.n = list;
            this.z = list2;
            this.U = n2;
            this.c = n3;
        }

        public List<f> w(boolean bl) {
            return !this.n.isEmpty() || !bl ? this.n : this.z;
        }




        public List<f> W() {
            return this.n;
        }

        public List<f> r() {
            return this.z;
        }

        public int N() {
            return this.U;
        }

        public int C() {
            return this.c;
        }
    }
}

