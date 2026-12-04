/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

public final class mi {
    private final int[] G = new int[4];
    private int l;

    public void reset() {
        Arrays.fill(this.G, 0);
        this.l = 0;
    }

    public int t(int n2) {
        int n3;
        if (this.l == 0) {
            this.l = n2;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n4 = this.G[1] + this.G[2] + this.G[3];
        for (n3 = 1; n3 <= 3; ++n3) {
            if (this.G[n3] >= 3 || n3 != this.l && this.G[n3] >= 2 && this.G[this.l] != 3 || n3 == this.l && this.G[n3] == 2 && n4 < 4) continue;
            for (int i2 = this.G[n3]; i2 < 3; ++i2) {
                arrayList.add(n3);
            }
        }
        if (arrayList.isEmpty()) {
            return this.l;
        }
        int n5 = n3 = ((Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()))).intValue();
        this.G[n5] = this.G[n5] + 1;
        return n3;
    }

    public static int[] P(int[] nArray) {
        int[] nArray2 = new int[3];
        int[] nArray3 = new int[9];
        if (nArray.length != 9) {
            throw new IllegalArgumentException("Horse Racing requires nine items.");
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            int n2 = nArray[i2];
            if (n2 < 0 || n2 > 2) {
                throw new IllegalArgumentException("Use three armor types, three of each.");
            }
            int n3 = n2;
            nArray2[n3] = nArray2[n3] + 1;
            nArray3[i2] = n2 + 1;
        }
        for (int n4 : nArray2) {
            if (n4 == 3) continue;
            throw new IllegalArgumentException("Use three armor types, three of each.");
        }
        return nArray3;
    }
}

