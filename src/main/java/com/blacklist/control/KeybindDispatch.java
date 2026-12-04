/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.control;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

public final class KeybindDispatch<T> {
    private final boolean[] h;
    private final boolean[] i;
    private final boolean[] r;
    private final LinkedHashSet<T> Y = new LinkedHashSet();

    public KeybindDispatch(int n) {
        this.h = new boolean[n];
        this.i = new boolean[n];
        this.r = new boolean[n];
    }

    public void press(int n) {
        if (n > 0 && n < this.r.length) {
            this.r[n] = true;
        }
    }

    public void suppress(int n) {
        if (n > 0 && n < this.r.length) {
            this.h[n] = true;
            this.r[n] = false;
        }
    }

    public void discardPresses() {
        Arrays.fill(this.r, false);
    }

    public void begin() {
        this.Y.clear();
        Arrays.fill(this.i, false);
    }

    public void request(T t) {
        if (t != null) {
            this.Y.add(t);
        }
    }

    public void sample(T t, int n, boolean bl) {
        if (n <= 0 || n >= this.i.length) {
            return;
        }
        this.i[n] = bl;
        if (this.r[n] || bl && !this.h[n]) {
            this.request(t);
        }
    }

    public List<T> finish() {
        System.arraycopy(this.i, 0, this.h, 0, this.i.length);
        this.discardPresses();
        return List.copyOf(this.Y);
    }
}

