/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntPredicate;

final class m4 {
    m4() {
    }

    static int c(int n3, int[] nArray) {
        return m4.T(n3, nArray, n2 -> false);
    }

    static int T(int n2, int[] nArray, IntPredicate intPredicate) {
        int n3;
        for (n3 = 0; n3 < 36; ++n3) {
            int n4 = (n3 + 9) % 36;
            if (n4 == n2 || nArray[n4] <= 0 || !intPredicate.test(n4)) continue;
            return n4;
        }
        if (nArray[n2] == 1) {
            return n2;
        }
        for (n3 = 0; n3 < 36; ++n3) {
            if (nArray[n3] != 0) continue;
            return n3;
        }
        return -1;
    }

    static <T> Map<Integer, T> s(int n2, int n3, int n4, T t2, T t3, BiFunction<T, Integer, T> biFunction) {
        return m4.W(n2, n3, n4, 0, t2, t3, biFunction);
    }

    static <T> Map<Integer, T> W(int n2, int n3, int n4, int n5, T t2, T t3, BiFunction<T, Integer, T> biFunction) {
        if (n3 < 0) {
            return Map.of();
        }
        if (n2 == n3) {
            return Map.of(n2, biFunction.apply(t3, 1));
        }
        return Map.of(n2, biFunction.apply(t2, n4 - 1), n3, biFunction.apply(t3, n5 + 1));
    }
}

