/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class l8 {
    private static final List<j> A = new ArrayList<j>();

    private l8() {
    }

    public static long v() {
        return 250L + ThreadLocalRandom.current().nextLong(500L);
    }

    public static void o(long l5, Runnable runnable) {
        A.add(new j(System.currentTimeMillis() + Math.max(0L, l5), runnable));
    }

    public static void reset() {
        A.clear();
    }

    public static void tick() {
        if (A.isEmpty()) {
            return;
        }
        long l5 = System.currentTimeMillis();
        ArrayList<j> arrayList = new ArrayList<>();
        A.removeIf(j2 -> {
            if (j2.W <= l5) {
                arrayList.add(j2);
                return true;
            }
            return false;
        });
        for (j j3 : arrayList) {
            j3.I.run();
        }
    }

    private static final class j {
        private final long W;
        private final Runnable I;

        private j(long l5, Runnable runnable) {
            this.W = l5;
            this.I = runnable;
        }




        public long R() {
            return this.W;
        }

        public Runnable r() {
            return this.I;
        }
    }
}

