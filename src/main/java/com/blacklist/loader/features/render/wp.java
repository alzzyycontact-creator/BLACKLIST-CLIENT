/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Box;

public final class wp {
    private final int v;
    private final int z;
    private final int S;
    private final int s;
    private final int x;
    private final int a;
    private final String c;
    private final Box L;
    private final int P;
    public static final wp l = new wp(0, 0, 0, 0, 0, 0, "");

    public wp(int n2, int n3, int n4, int n5, int n6, int n7, String string, Box box) {
        this(n2, n3, n4, n5, n6, n7, string, box, 0);
    }

    public wp(int n2, int n3, int n4, int n5, int n6, int n7, String string) {
        this(n2, n3, n4, n5, n6, n7, string, null);
    }

    public wp(int n2, int n3, int n4, int n5, int n6, int n7, String string, Box box, int n8) {
        this.v = n2;
        this.z = n3;
        this.S = n4;
        this.s = n5;
        this.x = n6;
        this.a = n7;
        this.c = string;
        this.L = box;
        this.P = n8;
    }

    public boolean P(String string, int n2, int n3) {
        return this.K(string, n2, n3, 1);
    }

    public boolean K(String string, int n2, int n3, int n4) {
        if (this.x > this.P || this.P >= n4) {
            return true;
        }
        if (string.equals("Conservative")) {
            return false;
        }
        if (this.v >= n2 && this.z >= n3) {
            return true;
        }
        return string.equals("Broad") && this.v >= Math.max(2, n2 / 2) && (this.z > 0 || this.S >= 16 || this.s >= 4);
    }

    public int Q() {
        return Math.min(this.x, 8) * 32 + Math.min(this.v, 32) * 3 + Math.min(this.z, 16) * 2 + Math.min(this.S, 32) / 4 + Math.min(this.s, 8);
    }

    public String n() {
        String string = this.v + " storage, " + this.z + " utility";
        if (this.P > 0) {
            string = string + ", " + this.P + " ender chests";
        }
        if (this.S > 0) {
            string = string + ", " + this.S + " crafted";
        }
        if (this.s > 0) {
            string = string + ", " + this.s + " terrain clues";
        }
        return string;
    }

    public String R() {
        return (String)(this.x > 0 ? this.c + " \u00b7 " : "Possible build \u00b7 ") + this.n() + " \u00b7 Y:" + this.a;
    }




    public int x() {
        return this.v;
    }

    public int l() {
        return this.z;
    }

    public int K() {
        return this.S;
    }

    public int r() {
        return this.s;
    }

    public int T() {
        return this.x;
    }

    public int k() {
        return this.a;
    }

    public String J() {
        return this.c;
    }

    public Box e() {
        return this.L;
    }

    public int Z() {
        return this.P;
    }
}

