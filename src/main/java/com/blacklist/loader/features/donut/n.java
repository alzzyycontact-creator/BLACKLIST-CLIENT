/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.function.IntPredicate;

final class n {
    private final int G;
    private final int l;

    n(int n2, int n3) {
        this.G = n2;
        this.l = n3;
    }

    static void M(int[] nArray, int[] nArray2, int n2, int n3, int n4) {
        if (nArray2[n2] < 1 || n3 != n2 && nArray2[n3] != 0 && nArray[n3] != n4 || n3 == n2 && nArray2[n2] != 1) {
            throw new IllegalArgumentException("draw baseline cannot preserve original destination items");
        }
        int n5 = n2;
        nArray2[n5] = nArray2[n5] - 1;
        if (nArray2[n5] == 0) {
            nArray[n2] = -1;
        }
        nArray[n3] = n4;
        int n6 = n3;
        nArray2[n6] = nArray2[n6] + 1;
    }

    static int B(int n2, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, int n3) {
        int n4 = -1;
        for (int i2 = 0; i2 < nArray3.length; ++i2) {
            int n5;
            int n6 = n5 = nArray[i2] == n2 ? nArray2[i2] : 0;
            if (nArray3[i2] != n2 || nArray4[i2] != n5 + 1) continue;
            if (i2 == n3) {
                return i2;
            }
            if (n4 >= 0) {
                n4 = -2;
                continue;
            }
            if (n4 == -2) continue;
            n4 = i2;
        }
        return n4 < 0 ? -1 : n4;
    }

    static i W(int n2, int n3, int n4, int n5, boolean bl, int n6, int n7) {
        if (n2 < 0 || n3 < 0 || n2 == n3 || n4 > n6) {
            return null;
        }
        int n8 = n4 == 1 ? 0 : 1;
        n n9 = n.B(n4, 0, n8, true, n6);
        if (n9 == null) {
            return null;
        }
        n n10 = n.B(n5, n9.q(), 1, bl, n7);
        if (n10 == null) {
            return null;
        }
        n n11 = n10.q() == 0 ? new n(n9.K(), 0) : n.B(n9.K(), n10.q(), 0, true, n6);
        return n11 == null ? null : new i(n9, n10, n11, n8);
    }

    static int X(int n2) {
        return n2 / 2 + n2 % 2;
    }

    static int e(int n2, boolean bl, int n3, int n4) {
        if (!bl) {
            return n2;
        }
        if (n2 == 2 && n.X(n3 + 1) == 1) {
            return 3;
        }
        if (n2 == 5 && n.X(n4) == 1) {
            return 6;
        }
        return n2;
    }

    static n B(int n2, int n3, int n4, boolean bl, int n5) {
        int n6;
        if (n2 < 0 || n3 < 0 || n4 != 0 && n4 != 1) {
            return null;
        }
        if (n3 == 0) {
            if (n2 == 0) {
                return null;
            }
            int n7 = n4 == 0 ? n2 : n.X(n2);
            return new n(n2 - n7, n7);
        }
        int n8 = n6 = n4 == 1 ? 1 : n3;
        if (!bl || n2 + n6 > n5) {
            return null;
        }
        return new n(n2 + n6, n3 - n6);
    }




    public int K() {
        return this.G;
    }

    public int q() {
        return this.l;
    }

    static final class i {
        private final n J;
        private final n c;
        private final n h;
        private final int O;

        i(n n2, n n3, n n4, int n5) {
            this.J = n2;
            this.c = n3;
            this.h = n4;
            this.O = n5;
        }

        int u() {
            return this.c.q() == 0 ? 2 : 3;
        }

        boolean l(IntPredicate intPredicate) {
            for (int i2 = 0; i2 < this.u(); ++i2) {
                if (intPredicate.test(i2)) continue;
                return false;
            }
            return true;
        }




        public n S() {
            return this.J;
        }

        public n i() {
            return this.c;
        }

        public n f() {
            return this.h;
        }

        public int J() {
            return this.O;
        }
    }
}

