/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.Locale;

public final class h {
    public static final long r = 500L;
    public static final long k = 1000L;
    public static final long O = 200L;
    public static final double T = 0.05;
    private String G;
    private String s;
    private long P = -4611686018427387904L;
    private int e;
    private double E = Double.NaN;
    private long c = -4611686018427387904L;
    private long b = -4611686018427387904L;
    private int F;

    public static boolean r() {
        return Boolean.getBoolean("blacklist.debug");
    }

    public String U(String string, String string2, long l5) {
        if (string == null) {
            return null;
        }
        if (!string.equals(this.s)) {
            this.s = string;
            ++this.e;
        }
        if (string.equals(this.G) || l5 - this.P < 500L) {
            return null;
        }
        int n2 = this.e;
        this.G = string;
        this.P = l5;
        this.e = 0;
        return "Decision: " + string + (String)(string2 == null || string2.isEmpty() ? "" : "; " + string2) + (String)(n2 > 1 ? " (" + (n2 - 1) + " other changes since the last decision line)" : "");
    }

    public String n(double d2, double d3, long l5) {
        boolean bl;
        if (!Double.isFinite(d2)) {
            return null;
        }
        boolean bl2 = bl = !Double.isFinite(this.E);
        if (!bl && (Math.abs(d2 - this.E) < 0.05 || l5 - this.c < 1000L)) {
            return null;
        }
        this.E = d2;
        this.c = l5;
        return String.format(Locale.ROOT, "Effective reach %.2f of %.2f%s", d2, d3, d2 < d3 - 0.001 ? " (shortened by Dynamic Safe Reach)" : "");
    }

    public String O(String string, long l5) {
        if (l5 - this.b < 200L) {
            ++this.F;
            return null;
        }
        int n2 = this.F;
        this.b = l5;
        this.F = 0;
        return "Attack sent (client side; server damage not confirmed): " + string + (String)(n2 > 0 ? " (+" + n2 + " more since the last attack line)" : "");
    }

    public void S() {
        this.E = Double.NaN;
    }

    public void reset() {
        this.s = null;
        this.G = null;
        this.b = -4611686018427387904L;
        this.c = -4611686018427387904L;
        this.P = -4611686018427387904L;
        this.F = 0;
        this.e = 0;
        this.E = Double.NaN;
    }
}

