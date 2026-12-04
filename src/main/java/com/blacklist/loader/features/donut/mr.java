/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

public final class mr {
    private final int[] y = new int[36];
    private final boolean[] o = new boolean[36];
    private long S = -1L;
    private long T = -1L;
    private long x;
    private int[] B;

    public mr() {
        for (int i2 = 0; i2 < 36; ++i2) {
            this.y[i2] = i2;
        }
    }

    public int[] u(long l5, long l9) {
        if (this.B != null && l5 == this.S && l9 == this.T) {
            return this.B;
        }
        boolean[] blArray = new boolean[36];
        boolean[] blArray2 = new boolean[36];
        for (int i2 = 0; i2 < 36; ++i2) {
            blArray[i2] = (l5 & 1L << i2) != 0L;
            blArray2[i2] = (l9 & 1L << i2) != 0L;
        }
        this.o(blArray, blArray2);
        this.S = l5;
        this.T = l9;
        this.B = this.R(blArray2);
        ++this.x;
        return this.B;
    }

    public long T() {
        return this.x;
    }

    public void a(int[] nArray) {
        if (nArray.length != 36) {
            throw new IllegalArgumentException("Expected 36 slots");
        }
        System.arraycopy(nArray, 0, this.y, 0, 36);
        this.B = null;
    }

    public void o(boolean[] blArray, boolean[] blArray2) {
        int n2;
        int n3;
        this.B = null;
        if (blArray.length != 36 || blArray2.length != 36) {
            throw new IllegalArgumentException("Expected 36 slots");
        }
        boolean[] blArray3 = new boolean[36];
        for (n3 = 0; n3 < 36; ++n3) {
            n2 = this.y[n3];
            if (n2 < 0 || blArray2[n2] || blArray3[n2]) {
                this.y[n3] = -1;
                this.o[n3] = false;
                continue;
            }
            blArray3[n2] = true;
        }
        block1: for (n3 = 0; n3 < 9; ++n3) {
            if (this.y[n3] >= 0) continue;
            for (n2 = 9; n2 < 36; ++n2) {
                int n4 = this.y[n2];
                if (n4 < 0 || !blArray[n4] || this.o[n2]) continue;
                this.y[n3] = n4;
                this.y[n2] = -1;
                continue block1;
            }
        }
        for (n3 = 0; n3 < 36; ++n3) {
            if (blArray2[n3] || blArray3[n3]) continue;
            int n5 = n2 = this.y[n3] < 0 ? n3 : this.Q();
            if (n2 < 0) break;
            this.y[n2] = n3;
            blArray3[n3] = true;
        }
    }

    private int Q() {
        for (int i2 = 0; i2 < 36; ++i2) {
            if (this.y[i2] >= 0) continue;
            return i2;
        }
        return -1;
    }

    public int[] R(boolean[] blArray) {
        int[] nArray = (int[])this.y.clone();
        for (int i2 = 0; i2 < 36; ++i2) {
            if (nArray[i2] < 0 || !blArray[nArray[i2]]) continue;
            nArray[i2] = -1;
        }
        return nArray;
    }

    public void q(int n2, int n3) {
        int n4;
        if (n2 < 0 || n2 >= 36 || n3 < 0 || n3 >= 36) {
            return;
        }
        this.B = null;
        int n5 = this.y[n2];
        boolean bl = false;
        for (n4 = 0; n4 < 36; ++n4) {
            if (n4 == n2 || this.y[n4] != n3) continue;
            this.y[n4] = n5;
            this.o[n4] = false;
            bl = true;
            break;
        }
        this.y[n2] = n3;
        this.o[n2] = true;
        if (!bl && n5 >= 0 && n5 != n3 && (n4 = this.Q()) >= 0) {
            this.y[n4] = n5;
            this.o[n4] = false;
        }
    }

    public void d(int n2, int n3) {
        this.B = null;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (this.y[i2] == n2) {
                this.y[i2] = n3;
                continue;
            }
            if (this.y[i2] != n3) continue;
            this.y[i2] = n2;
        }
    }
}

