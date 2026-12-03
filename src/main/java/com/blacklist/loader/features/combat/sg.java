/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.Random;

public final class sg {
    private final int[] v = new int[512];

    public sg() {
        this(System.currentTimeMillis());
    }

    public sg(long l5) {
        int n2;
        Random random = new Random(l5);
        int[] nArray = new int[256];
        for (n2 = 0; n2 < 256; ++n2) {
            nArray[n2] = n2;
        }
        for (n2 = 0; n2 < 256; ++n2) {
            int n3 = random.nextInt(256 - n2) + n2;
            int n4 = nArray[n2];
            nArray[n2] = nArray[n3];
            nArray[n3] = n4;
        }
        for (n2 = 0; n2 < 256; ++n2) {
            int n5 = nArray[n2];
            this.v[n2 + 256] = n5;
            this.v[n2] = n5;
        }
    }

    public double L(double d2, double d3, double d4) {
        int n2 = (int)Math.floor(d2) & 0xFF;
        int n3 = (int)Math.floor(d3) & 0xFF;
        int n4 = (int)Math.floor(d4) & 0xFF;
        d2 -= Math.floor(d2);
        d3 -= Math.floor(d3);
        d4 -= Math.floor(d4);
        double d5 = sg.C(d2);
        double d6 = sg.C(d3);
        double d7 = sg.C(d4);
        int n5 = this.v[n2] + n3;
        int n6 = this.v[n5] + n4;
        int n7 = this.v[n5 + 1] + n4;
        int n8 = this.v[n2 + 1] + n3;
        int n9 = this.v[n8] + n4;
        int n10 = this.v[n8 + 1] + n4;
        return sg.k(d7, sg.k(d6, sg.k(d5, sg.U(this.v[n6], d2, d3, d4), sg.U(this.v[n9], d2 - 1.0, d3, d4)), sg.k(d5, sg.U(this.v[n7], d2, d3 - 1.0, d4), sg.U(this.v[n10], d2 - 1.0, d3 - 1.0, d4))), sg.k(d6, sg.k(d5, sg.U(this.v[n6 + 1], d2, d3, d4 - 1.0), sg.U(this.v[n9 + 1], d2 - 1.0, d3, d4 - 1.0)), sg.k(d5, sg.U(this.v[n7 + 1], d2, d3 - 1.0, d4 - 1.0), sg.U(this.v[n10 + 1], d2 - 1.0, d3 - 1.0, d4 - 1.0))));
    }

    private static double C(double d2) {
        return d2 * d2 * d2 * (d2 * (d2 * 6.0 - 15.0) + 10.0);
    }

    private static double k(double d2, double d3, double d4) {
        return d3 + d2 * (d4 - d3);
    }

    private static double U(int n2, double d2, double d3, double d4) {
        double d5;
        int n3 = n2 & 0xF;
        double d6 = d5 = n3 < 8 ? d2 : d3;
        double d7 = n3 < 4 ? d3 : (n3 != 12 && n3 != 14 ? d4 : d2);
        return ((n3 & 1) == 0 ? d5 : -d5) + ((n3 & 2) == 0 ? d7 : -d7);
    }
}

