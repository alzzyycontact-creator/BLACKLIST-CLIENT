/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;

public final class r6 {
    private final int X;
    private final int m;
    private final int v;
    private final int o;
    private final int B;
    private final int r;
    public static final r6 G = new r6(0, 0, 0, 0, 0, 0);

    public r6(int n2, int n3, int n4, int n5, int n6, int n7) {
        this.X = n2;
        this.m = n3;
        this.v = n4;
        this.o = n5;
        this.B = n6;
        this.r = n7;
    }

    public int D() {
        return 6 * Math.min(this.X, 16) + 2 * (Math.min(this.m, 6) + Math.min(this.v, 6) + Math.min(this.o, 5) + Math.min(this.B, 6) + Math.min(this.r, 5));
    }

    public r6 j(r6 r62) {
        return new r6(Math.min(16, this.X + r62.X), Math.min(6, this.m + r62.m), Math.min(6, this.v + r62.v), Math.min(5, this.o + r62.o), Math.min(6, this.B + r62.B), Math.min(5, this.r + r62.r));
    }

    public String B() {
        ArrayList<CallSite> arrayList = new ArrayList<CallSite>();
        if (this.X > 0) {
            arrayList.add((CallSite)((Object)(this.X + " low-light clues")));
        }
        if (this.m > 0) {
            arrayList.add((CallSite)((Object)(this.m + " kelp")));
        }
        if (this.v > 0) {
            arrayList.add((CallSite)((Object)(this.v + " bamboo")));
        }
        if (this.o > 0) {
            arrayList.add((CallSite)((Object)(this.o + " mature berries")));
        }
        if (this.B > 0) {
            arrayList.add((CallSite)((Object)(this.B + " vines")));
        }
        if (this.r > 0) {
            arrayList.add((CallSite)((Object)(this.r + " dripstone")));
        }
        return "Score " + this.D() + " \u00b7 " + String.join((CharSequence)", ", arrayList);
    }




    public int T() {
        return this.X;
    }

    public int y() {
        return this.m;
    }

    public int b() {
        return this.v;
    }

    public int Y() {
        return this.o;
    }

    public int t() {
        return this.B;
    }

    public int J() {
        return this.r;
    }
}

