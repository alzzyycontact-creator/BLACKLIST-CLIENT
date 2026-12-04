/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;

public final class s_ {
    public static a I(int n2, boolean bl, int n3, boolean bl2, boolean bl3, int n4, boolean bl4) {
        if (n2 < 0 || !bl || n3 == 40) {
            return null;
        }
        if (!bl2) {
            return new a(n2, 40);
        }
        if (!bl3 || n4 < 1 || n4 > 9 || bl4) {
            return null;
        }
        int n5 = n4 - 1;
        return n3 == n5 ? null : new a(n2, n5);
    }

    public static boolean K(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7) {
        return !bl && !bl2 && !bl3 && !bl4 && !bl5 && !bl6 && !bl7;
    }

    private s_() {
    }

    public static final class a {
        private final int g;
        private final int I;

        public a(int n2, int n3) {
            this.g = n2;
            this.I = n3;
        }




        public int c() {
            return this.g;
        }

        public int D() {
            return this.I;
        }
    }
}

