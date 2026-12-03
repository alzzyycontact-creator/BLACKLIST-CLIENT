/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

final class g {
    private int g = -1;
    private int X = -1;
    private int x = 1;
    private boolean w;

    g() {
    }

    boolean L(int n2) {
        return !this.w && n2 >= this.x && (this.g < 0 || this.S());
    }

    void T(int n2, int n3) {
        this.g = n2;
        this.x = n3 + 1;
    }

    void m(int n2) {
        this.X = Math.max(this.X, n2);
    }

    void e() {
        this.w = true;
    }

    boolean u() {
        return this.g >= 0;
    }

    boolean S() {
        return this.u() && (this.w || this.X >= this.g);
    }

    String t() {
        return "sequence=" + this.g + " acknowledged=" + this.X;
    }
}

