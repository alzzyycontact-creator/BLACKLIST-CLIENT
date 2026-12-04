/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

public final class r<T> {
    private Object P;
    private long S;
    private int F;
    private T A;
    private boolean B;

    public void B(Object object, long l5, int n2, T t2) {
        if (this.V(object, l5, n2)) {
            return;
        }
        this.P = object;
        this.S = l5;
        this.F = n2;
        this.A = t2;
        this.B = false;
    }

    public boolean V(Object object, long l5, int n2) {
        return this.A != null && this.P == object && this.S == l5 && this.F == n2;
    }

    public void P(Object object, long l5, int n2, boolean bl) {
        if (!bl || !this.V(object, l5, n2)) {
            this.J();
        }
    }

    public T X() {
        return this.B ? null : (T)this.A;
    }

    public boolean W() {
        return this.B;
    }

    public void m(T t2) {
        if (this.A != null && t2 == this.A) {
            this.B = true;
        }
    }

    public void J() {
        this.P = null;
        this.A = null;
        this.B = false;
    }
}

