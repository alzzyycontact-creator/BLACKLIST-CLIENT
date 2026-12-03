/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Locale;

public final class z {
    private final l A;
    private final int t;
    private final int q;
    private final boolean K;
    private final boolean N;
    private final boolean l;

    public z(l l5, int n2, int n3, int n4, int n5) {
        this.A = l5;
        this.t = Math.max(1, n2);
        this.q = Math.max(1, n3);
        this.K = l5.D();
        int n6 = this.K ? n4 : n5;
        int n7 = this.K ? n5 : n4;
        this.l = Math.abs(n6 - this.o()) <= Math.abs(n6 - this.U());
        this.N = Math.abs(n7 - this.p()) <= Math.abs(n7 - this.j());
    }

    public l z() {
        return this.A;
    }

    public boolean X() {
        return this.K;
    }

    public int r() {
        return this.t;
    }

    public int T() {
        return this.q;
    }

    public int s() {
        return (this.A.B() + this.t - 1) / this.t;
    }

    public u V(int n2) {
        int n3 = this.A.C - n2 * this.t;
        return new u(n2, Math.max(this.A.f, n3 - this.t + 1), n3);
    }

    public int Z(int n2) {
        if (n2 > this.A.C || n2 < this.A.f) {
            return -1;
        }
        return (this.A.C - n2) / this.t;
    }

    private int o() {
        return this.K ? this.A.e : this.A.u;
    }

    private int U() {
        return this.K ? this.A.U : this.A.A;
    }

    private int p() {
        return this.K ? this.A.u : this.A.e;
    }

    private int j() {
        return this.K ? this.A.A : this.A.U;
    }

    public int W() {
        return (this.j() - this.p() + this.q) / this.q;
    }

    public int J(int n2, int n3, int n4) {
        int n5 = this.K ? n3 : n2;
        int n6 = this.N ? n5 - this.p() : this.j() - n5;
        int n7 = n6 / this.q;
        return n4 % 2 == 0 ? n7 : this.W() - 1 - n7;
    }

    public int[] A(int n2, int n3) {
        int n4 = n3 % 2 == 0 ? n2 : this.W() - 1 - n2;
        int n5 = this.N ? this.p() + n4 * this.q : this.j() - n4 * this.q;
        int n6 = this.N ? Math.min(this.j(), n5 + this.q - 1) : Math.max(this.p(), n5 - this.q + 1);
        return new int[]{Math.min(n5, n6), Math.max(n5, n6)};
    }

    public int J(int n2, int n3) {
        int n4 = n2 + this.l(n3);
        boolean bl = this.l == (n4 % 2 == 0);
        return bl ? 1 : -1;
    }

    private int l(int n2) {
        return (int)((long)this.W() * (long)n2 % 2L);
    }

    public long c(int n2, int n3, int n4, int n5) {
        int n6 = this.J(n2, n4, n5);
        int n7 = this.K ? n2 : n4;
        int n8 = this.J(n6, n5);
        int n9 = n8 > 0 ? n7 - this.o() : this.U() - n7;
        int n10 = this.A.C - n3;
        return (long)n6 << 40 | (long)n9 << 12 | (long)Math.min(n10, 4095);
    }

    public boolean Q(int n2, int n3) {
        int[] nArray = this.A(n2, n3);
        u u2 = this.V(n3);
        return nArray[1] - nArray[0] == 2 && u2.k() == 3;
    }

    public int k(int n2, int n3) {
        int[] nArray = this.A(n2, n3);
        return (nArray[0] + nArray[1]) / 2;
    }

    public static int[] K(String string) {
        if (string == null) {
            return null;
        }
        String[] stringArray = string.trim().replace(',', ' ').split("\\s+");
        if (stringArray.length != 3) {
            return null;
        }
        try {
            return new int[]{Integer.parseInt(stringArray[0]), Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2])};
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    public static String y(int n2, int n3, int n4) {
        return n2 + " " + n3 + " " + n4;
    }

    public static boolean M(int n2, int n3, int n4) {
        return n2 - (n3 + 1) <= n4;
    }

    public static final class l {
        private final int e;
        private final int f;
        private final int u;
        private final int U;
        private final int C;
        private final int A;

        public l(int n2, int n3, int n4, int n5, int n6, int n7) {
            this.e = n2;
            this.f = n3;
            this.u = n4;
            this.U = n5;
            this.C = n6;
            this.A = n7;
        }

        public static l T(int[] nArray, int[] nArray2) {
            return new l(Math.min(nArray[0], nArray2[0]), Math.min(nArray[1], nArray2[1]), Math.min(nArray[2], nArray2[2]), Math.max(nArray[0], nArray2[0]), Math.max(nArray[1], nArray2[1]), Math.max(nArray[2], nArray2[2]));
        }

        public int e() {
            return this.U - this.e + 1;
        }

        public int B() {
            return this.C - this.f + 1;
        }

        public int f() {
            return this.A - this.u + 1;
        }

        public long l() {
            return (long)this.e() * (long)this.B() * (long)this.f();
        }

        public boolean R(int n2, int n3, int n4) {
            return n2 >= this.e && n2 <= this.U && n3 >= this.f && n3 <= this.C && n4 >= this.u && n4 <= this.A;
        }

        public boolean Y(int n2, int n3) {
            return n2 >= this.e && n2 <= this.U && n3 >= this.u && n3 <= this.A;
        }

        public boolean D() {
            return this.e() >= this.f();
        }

        public String u() {
            return String.format(Locale.ROOT, "%d x %d x %d (%,d blocks)", this.e(), this.B(), this.f(), this.l());
        }




        public int v() {
            return this.e;
        }

        public int N() {
            return this.f;
        }

        public int T() {
            return this.u;
        }

        public int Q() {
            return this.U;
        }

        public int Y() {
            return this.C;
        }

        public int H() {
            return this.A;
        }
    }

    public static final class u {
        private final int u;
        private final int q;
        private final int F;

        public u(int n2, int n3, int n4) {
            this.u = n2;
            this.q = n3;
            this.F = n4;
        }

        public int k() {
            return this.F - this.q + 1;
        }

        public boolean Y(int n2) {
            return n2 >= this.q && n2 <= this.F;
        }




        public int y() {
            return this.u;
        }

        public int a() {
            return this.q;
        }

        public int N() {
            return this.F;
        }
    }
}

