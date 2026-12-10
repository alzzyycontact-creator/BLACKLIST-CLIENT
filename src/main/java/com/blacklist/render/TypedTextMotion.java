/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.Animation;
import java.util.Arrays;

public final class TypedTextMotion {
    private String A = "";
    private long[] Q = new long[0];
    private long t;

    public void update(String string, long l, boolean bl) {
        int n;
        int n2;
        this.t = l;
        if (!bl) {
            if (!string.equals(this.A)) {
                this.Q = new long[string.length()];
            }
            this.A = string;
            Arrays.fill(this.Q, Long.MIN_VALUE);
            return;
        }
        if (string.equals(this.A)) {
            return;
        }
        for (n2 = 0; n2 < this.A.length() && n2 < string.length() && this.A.codePointAt(n2) == string.codePointAt(n2); n2 += Character.charCount(string.codePointAt(n2))) {
        }
        int n3 = this.A.length();
        for (n = string.length(); n3 > n2 && n > n2 && this.A.codePointBefore(n3) == string.codePointBefore(n); n3 -= Character.charCount(this.A.codePointBefore(n3)), n -= Character.charCount(string.codePointBefore(n))) {
        }
        long[] lArray = new long[string.length()];
        System.arraycopy(this.Q, 0, lArray, 0, n2);
        Arrays.fill(lArray, n2, n, l);
        System.arraycopy(this.Q, n3, lArray, n, this.A.length() - n3);
        this.A = string;
        this.Q = lArray;
    }

    public double progress(int n) {
        if (n < 0 || n >= this.Q.length || this.Q[n] == Long.MIN_VALUE) {
            return 1.0;
        }
        return Animation.Ease.CUBIC_OUT.apply((double)(this.t - this.Q[n]) / 1.8E8);
    }

    public double offset(int n) {
        return 3.0 * (1.0 - this.progress(n));
    }

    public int color(int n, int n2) {
        int n3 = n >>> 24;
        if (n3 == 0) {
            n3 = 255;
        }
        return n & 0xFFFFFF | (int)Math.round((double)n3 * (0.4 + 0.6 * this.progress(n2))) << 24;
    }

    public boolean moving() {
        for (int i = 0; i < this.Q.length; ++i) {
            if (!(this.progress(i) < 1.0)) continue;
            return true;
        }
        return false;
    }

    public int length() {
        return this.Q.length;
    }

    public static final class Cursor {
        private int K;

        public Cursor(int n) {
            this.K = n;
        }

        public int next(int n) {
            int n2 = this.K;
            this.K += Character.charCount(n);
            return n2;
        }
    }
}

