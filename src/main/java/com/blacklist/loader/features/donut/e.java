/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

public final class e {
    private e() {
    }

    public static int[] I(int[] nArray, int n2, int n3, boolean bl) {
        int[] nArray2 = (int[])nArray.clone();
        if (!bl || n2 == n3 || n2 < 0 || n3 < 0 || n2 >= nArray.length || n3 >= nArray.length || nArray[n3] < 1) {
            return nArray2;
        }
        int n4 = n2;
        nArray2[n4] = nArray2[n4] + 1;
        int n5 = n3;
        nArray2[n5] = nArray2[n5] - 1;
        return nArray2;
    }
}

