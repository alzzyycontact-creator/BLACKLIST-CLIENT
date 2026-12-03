/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

public final class i {
    private i() {
    }

    public static boolean V(int n2, int n3, boolean bl) {
        return bl || n3 >= 0 && n3 != n2;
    }

    public static int X(int n2, int n3, int n4, boolean bl) {
        if (!bl || n3 < 0 || n4 < 0 || n3 == n4) {
            return n2;
        }
        return n2 == n3 ? n4 : (n2 == n4 ? n3 : n2);
    }
}

