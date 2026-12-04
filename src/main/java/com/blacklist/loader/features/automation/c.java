/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.util.ArrayDeque;
import java.util.Iterator;

public final class c {
    public static final long D = 180000L;
    public static final long U = 20000L;
    private final ArrayDeque<long[]> P = new ArrayDeque();
    private long i;
    private long q;
    private int j = -1;

    public void reset() {
        this.P.clear();
        this.q = 0L;
        this.i = 0L;
        this.j = -1;
    }

    public void Q(long l5, int n2) {
        if (n2 < 0) {
            this.reset();
            return;
        }
        if (this.j >= 0 && n2 < this.j) {
            this.i += (long)(this.j - n2);
        }
        this.j = n2;
        this.q = l5;
        this.P.addLast(new long[]{l5, this.i});
        while (this.P.size() > 2) {
            Iterator<long[]> iterator = this.P.iterator();
            iterator.next();
            if (iterator.next()[0] > l5 - 180000L) break;
            this.P.removeFirst();
        }
    }

    public double F() {
        if (this.P.size() < 2) {
            return 0.0;
        }
        long[] lArray = this.P.peekFirst();
        long l5 = this.q - lArray[0];
        long l9 = this.i - lArray[1];
        return l5 < 20000L || l9 <= 0L ? 0.0 : (double)l9 * 60000.0 / (double)l5;
    }

    public long S(long l5) {
        if (this.j < 0) {
            return -1L;
        }
        if (this.j == 0) {
            return 0L;
        }
        double d2 = this.F();
        if (d2 <= 0.0) {
            return -1L;
        }
        return Math.max(0L, Math.round((double)this.j * 60000.0 / d2) - Math.max(0L, l5 - this.q));
    }

    public static String P(long l5) {
        long l9 = Math.max(0L, (l5 + 999L) / 1000L);
        long l10 = Math.max(5L, c.t(l9, 5L));
        if (l10 < 60L) {
            return "about " + l10 + "s";
        }
        l10 = c.t(l9, 10L);
        if (l10 < 600L) {
            return "about " + l10 / 60L + "m" + (String)(l10 % 60L == 0L ? "" : " " + l10 % 60L + "s");
        }
        l10 = c.t(l9, 60L);
        if (l10 < 3600L) {
            return "about " + l10 / 60L + "m";
        }
        long l11 = c.t(l9, 300L) / 60L;
        return "about " + l11 / 60L + "h" + (String)(l11 % 60L == 0L ? "" : " " + l11 % 60L + "m");
    }

    private static long t(long l5, long l9) {
        return (l5 + l9 / 2L) / l9 * l9;
    }
}

