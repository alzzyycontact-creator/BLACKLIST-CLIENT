/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.CashMesh
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.CashMesh;

public final class b2 {
    public static final int N = 7;
    public static final int M = 9;
    public static final int c = 504;
    public static final double Z = 0.20625;
    public static final double A = -1.0;
    public static final double r = 8.5;
    public static final double w = 0.0;
    static final double v = 0.0125;
    public static final double R = 0.2375;
    public static final double o = -0.38;
    static final double Q = 0.006;
    static final double i = 0.0375;
    private static final double k = 0.035;
    private static final double J = 0.9;
    private static final double O = 2.0;

    private b2() {
    }

    public static float[] y(boolean bl, double d2, double d3, double d4, double d5, double d6, double d7) {
        double d8 = bl ? 1.0 : -1.0;
        double[] dArray = b2.B(d2, d8 * d3, d8 * d4);
        double d9 = -1.0 * d8 / 16.0;
        double d10 = 0.53125;
        double d11 = 0.0;
        double d12 = Math.PI * 4 * d7;
        double d13 = Math.clamp(d5, 0.0, 1.0);
        double d14 = 0.39999999999999997;
        double d15 = 0.0375 * (1.0 + 0.15 * Math.sin(d12 + 1.3));
        float[] fArray = new float[4536];
        double[] dArray2 = new double[60];
        double[] dArray3 = new double[5];
        double[] dArray4 = new double[5];
        int n2 = 0;
        for (int i2 = 0; i2 < 7; ++i2) {
            int n3;
            double d16;
            double d17 = -0.38 + d5 * (double)i2 / 6.0 + 0.035 * d13 * Math.sin(d12 - (double)i2 * 0.9);
            double d18 = Math.cos(d17);
            double d19 = Math.sin(d17);
            double d20 = -d8 * d19;
            double d21 = 0.0;
            double d22 = d16 = -d18;
            double d23 = 0.0;
            double d24 = -d20;
            for (n3 = 0; n3 < 5; ++n3) {
                double d25 = Math.max(0.0, b2.l(n3) / d14);
                dArray3[n3] = 0.2375 - (double)i2 * 0.006 - d15 * d25 * d25;
                dArray4[n3] = b2.l(n3) > 0.0 ? -2.0 * d15 * d25 / d14 : 0.0;
            }
            CashMesh.bent((double[])dArray2, (double)0.20625, (double[])dArray3);
            for (n3 = 0; n3 < 18; ++n3) {
                double d26;
                double d27;
                double d28;
                double d29;
                double d30;
                double d31;
                double d32;
                double d33;
                double d34;
                int n4;
                int n5;
                int n6;
                boolean bl2 = CashMesh.edge((int)n3);
                double d35 = 0.0;
                double d36 = 0.0;
                double d37 = 0.0;
                if (bl2) {
                    n6 = CashMesh.vertex((int)n3, (int)0) * 3;
                    n5 = CashMesh.vertex((int)n3, (int)1) * 3;
                    n4 = CashMesh.vertex((int)n3, (int)2) * 3;
                    d34 = dArray2[n5] - dArray2[n6];
                    d33 = dArray2[n5 + 1] - dArray2[n6 + 1];
                    d32 = dArray2[n5 + 2] - dArray2[n6 + 2];
                    d31 = dArray2[n4] - dArray2[n6];
                    d30 = dArray2[n4 + 1] - dArray2[n6 + 1];
                    d29 = dArray2[n4 + 2] - dArray2[n6 + 2];
                    d28 = d33 * d29 - d32 * d30;
                    d27 = d32 * d31 - d34 * d29;
                    d26 = d34 * d30 - d33 * d31;
                    d35 = d20 * d28 + d22 * d27;
                    d36 = d21 * d28 + d23 * d27 + d26;
                    d37 = d16 * d28 + d24 * d27;
                }
                for (n6 = 0; n6 < 4; ++n6) {
                    double d38;
                    double d39;
                    double d40;
                    double d41;
                    n5 = CashMesh.vertex((int)n3, (int)n6);
                    n4 = n5 / 4;
                    d34 = dArray2[n5 * 3] + 0.20625 - 0.0125;
                    d33 = dArray2[n5 * 3 + 1];
                    d32 = dArray2[n5 * 3 + 2];
                    d31 = d20 * d34 + d22 * d33;
                    d30 = d21 * d34 + d23 * d33 + d32;
                    d29 = d16 * d34 + d24 * d33;
                    fArray[n2] = (float)(d9 + (dArray[0] * d31 + dArray[1] * d30 + dArray[2] * d29) * d6);
                    fArray[n2 + 1] = (float)(d10 + (dArray[3] * d31 + dArray[4] * d30 + dArray[5] * d29) * d6);
                    fArray[n2 + 2] = (float)(d11 + (dArray[6] * d31 + dArray[7] * d30 + dArray[8] * d29) * d6);
                    fArray[n2 + 3] = (float)CashMesh.u((int)n3, (int)n6);
                    fArray[n2 + 4] = (float)CashMesh.v((int)n3, (int)n6);
                    d28 = d35;
                    d27 = d36;
                    d26 = d37;
                    if (!bl2) {
                        d41 = n3 % 4 == 0 ? 1.0 : -1.0;
                        d28 = -d41 * dArray4[n4] * d20;
                        d27 = d41 * (1.0 - dArray4[n4] * d21);
                        d26 = -d41 * dArray4[n4] * d16;
                    }
                    if ((d40 = Math.sqrt((d41 = dArray[0] * d28 + dArray[1] * d27 + dArray[2] * d26) * d41 + (d39 = dArray[3] * d28 + dArray[4] * d27 + dArray[5] * d26) * d39 + (d38 = dArray[6] * d28 + dArray[7] * d27 + dArray[8] * d26) * d38)) < 1.0E-12) {
                        d41 = 0.0;
                        d39 = 1.0;
                        d38 = 0.0;
                        d40 = 1.0;
                    }
                    fArray[n2 + 5] = (float)(d41 / d40);
                    fArray[n2 + 6] = (float)(d39 / d40);
                    fArray[n2 + 7] = (float)(d38 / d40);
                    double d42 = Math.clamp(d34 / d14, 0.0, 1.0);
                    fArray[n2 + 8] = (float)((bl2 ? 0.9 : 0.8 + 0.2 * d42) * (1.0 - 0.03 * (double)i2));
                    n2 += 9;
                }
            }
        }
        return fArray;
    }

    private static double l(int n2) {
        return ((double)n2 * 0.5 - 1.0) * 0.20625 + 0.20625 - 0.0125;
    }

    static double[] B(double d2, double d3, double d4) {
        double d5 = Math.cos(d2);
        double d6 = Math.sin(d2);
        double d7 = Math.cos(d3);
        double d8 = Math.sin(d3);
        double d9 = Math.cos(d4);
        double d10 = Math.sin(d4);
        return new double[]{d9 * d7, d9 * d8 * d6 - d10 * d5, d9 * d8 * d5 + d10 * d6, d10 * d7, d10 * d8 * d6 + d9 * d5, d10 * d8 * d5 - d9 * d6, -d8, d7 * d6, d7 * d5};
    }
}

