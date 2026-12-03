/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.IntPredicate;

final class le {
    le() {
    }

    static v S(List<Integer> list, List<Integer> list2, List<Integer> list3, BiPredicate<Integer, Integer> biPredicate, IntPredicate intPredicate) {
        for (int n2 : list3) {
            if (!intPredicate.test(n2)) continue;
            for (int n3 : list) {
                if (n3 == n2) continue;
                for (int n4 : list2) {
                    if (!biPredicate.test(n3, n4)) continue;
                    return new v(n3, n4, n2);
                }
            }
        }
        return null;
    }

    static final class v {
        private final int J;
        private final int w;
        private final int U;

        v(int n2, int n3, int n4) {
            this.J = n2;
            this.w = n3;
            this.U = n4;
        }




        public int w() {
            return this.J;
        }

        public int T() {
            return this.w;
        }

        public int r() {
            return this.U;
        }
    }
}

