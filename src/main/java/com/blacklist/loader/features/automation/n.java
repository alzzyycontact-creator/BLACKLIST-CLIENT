/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.util.ArrayDeque;
import java.util.Iterator;

public final class n {
    public static final int W = 10;
    public static final int t = 4;
    private final ArrayDeque<b> B = new ArrayDeque();

    public void k(long l5) {
        this.B.addLast(new b(l5));
        if (this.B.size() > 10) {
            this.B.removeFirst();
        }
    }

    public void X(long l5) {
        Iterator<b> iterator = this.B.descendingIterator();
        while (iterator.hasNext()) {
            b b3 = iterator.next();
            if (b3.V != l5 || b3.q) continue;
            b3.q = true;
            return;
        }
    }

    public int T() {
        int n2 = 0;
        for (b b3 : this.B) {
            if (!b3.q) continue;
            ++n2;
        }
        return n2;
    }

    public boolean h() {
        return this.T() >= 4;
    }

    public void c() {
        this.B.clear();
    }

    private static final class b {
        public final long V;
        public boolean q;

        public b(long l5) {
            this.V = l5;
        }
    }
}

