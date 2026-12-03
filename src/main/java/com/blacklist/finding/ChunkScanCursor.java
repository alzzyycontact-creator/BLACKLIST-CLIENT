/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.finding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ChunkScanCursor<C> {
    private C y;
    private int L;
    private int K;
    private int z;
    private int r;
    private int I;
    private List<int[]> X = List.of();

    public void reset() {
        this.y = null;
        this.r = 0;
        this.z = 0;
    }

    public void invalidate(int n, int n2) {
        if (this.y != null && this.L == n && this.K == n2) {
            this.y = null;
        }
    }

    public void step(Source<C> source, int n, int n2, int n3, int n4) {
        int n5;
        int n6;
        if (n3 < 1 || n3 > 12 || n4 < 1 || n4 > 8) {
            throw new IllegalArgumentException("Invalid chunk scan budget");
        }
        if (this.I != n3) {
            ArrayList<int[]> arrayList = new ArrayList<int[]>();
            for (n6 = -n3; n6 <= n3; ++n6) {
                n5 = -n3;
                while (n5 <= n3) {
                    arrayList.add(new int[]{n6, n5++});
                }
            }
            arrayList.sort(Comparator.comparingInt(nArray -> nArray[0] * nArray[0] + nArray[1] * nArray[1]));
            this.X = List.copyOf(arrayList);
            this.I = n3;
            this.r = 0;
        }
        int n7 = 0;
        n6 = 0;
        n5 = 0;
        int n8 = 2 * n3 + 1;
        int n9 = n8 * n8;
        if (this.y != null) {
            ++n7;
            if (Math.abs((long)this.L - (long)n) > (long)n3 || Math.abs((long)this.K - (long)n2) > (long)n3 || source.loaded(this.L, this.K) != this.y) {
                this.y = null;
            }
        }
        while (n7 < 16 && n6 < 64 && n5 < n4) {
            int n10 = 0;
            if (this.y == null) {
                n10 = this.r++ % n9;
                this.r %= n9;
                this.L = n + this.X.get(n10)[0];
                this.K = n2 + this.X.get(n10)[1];
                ++n7;
                if (!source.due(this.L, this.K)) continue;
                this.y = source.loaded(this.L, this.K);
                if (this.y == null) continue;
                this.z = 0;
                source.begin(this.y);
            }
            if (this.z >= source.sections(this.y)) {
                source.finish(this.L, this.K);
                this.y = null;
                continue;
            }
            n10 = this.z++;
            ++n6;
            if (!source.candidate(this.y, n10)) continue;
            ++n5;
            source.scan(this.y, n10);
        }
    }

    public static interface Source<C> {
        public C loaded(int var1, int var2);

        public boolean due(int var1, int var2);

        public int sections(C var1);

        public boolean candidate(C var1, int var2);

        public void begin();

        default public void begin(C c) {
            this.begin();
        }

        public void scan(C var1, int var2);

        public void finish(int var1, int var2);
    }
}

