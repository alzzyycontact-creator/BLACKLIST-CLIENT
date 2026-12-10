/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public final class mf {
    private int[] m;
    private int[] T;
    private final Map<Integer, ArrayDeque<Integer>> c = new HashMap<Integer, ArrayDeque<Integer>>();

    public void reset() {
        this.m = null;
        this.T = null;
        this.c.clear();
    }

    public int I(int n2, int n3) {
        ArrayDeque<Integer> arrayDeque = this.c.get(n2);
        return arrayDeque == null || arrayDeque.isEmpty() ? n3 : arrayDeque.removeFirst();
    }

    public boolean f(int n2, int n3) {
        if (this.m == null || this.m[n2] <= 0 || this.m[n2] != this.m[n3] || this.T[n2] == this.T[n3]) {
            return false;
        }
        int n4 = this.T[n2];
        this.T[n2] = this.T[n3];
        this.T[n3] = n4;
        return true;
    }

    public boolean d() {
        return this.m != null;
    }

    public int b(int n2) {
        return this.T[n2];
    }

    public void v(int[] nArray, int[] nArray2) {
        int n3;
        if (this.m == null) {
            this.m = (int[])nArray.clone();
            this.T = (int[])nArray2.clone();
            return;
        }
        for (n3 = 0; n3 < nArray.length; ++n3) {
            if (nArray[n3] == -2 || nArray[n3] == this.m[n3] || this.m[n3] <= 0) continue;
            this.c.computeIfAbsent(this.m[n3], n2 -> new ArrayDeque()).add(this.T[n3]);
        }
        for (n3 = 0; n3 < nArray.length; ++n3) {
            if (nArray[n3] == -2 || nArray[n3] == this.m[n3]) continue;
            ArrayDeque<Integer> arrayDeque = this.c.get(nArray[n3]);
            this.T[n3] = arrayDeque != null && !arrayDeque.isEmpty() ? arrayDeque.removeFirst() : nArray2[n3];
            this.m[n3] = nArray[n3];
        }
    }
}

