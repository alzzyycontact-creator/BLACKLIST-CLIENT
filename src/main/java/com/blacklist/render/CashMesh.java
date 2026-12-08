/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;

public final class CashMesh {
    public static final int COLUMNS = 5;
    public static final int VERTICES = 20;
    public static final int QUADS = 18;
    public static final double HALF_HEIGHT = 0.421875;
    private static final int[][] A = new int[18][4];

    private CashMesh() {
    }

    public static int vertex(int n, int n2) {
        return A[n][n2];
    }

    public static boolean edge(int n) {
        return n >= 16 || n % 4 >= 2;
    }

    public static double u(int n, int n2) {
        if (CashMesh.edge(n)) {
            return 0.0014204545454545455;
        }
        int n3 = CashMesh.vertex(n, n2) / 4;
        return n % 4 == 0 ? (8.5 + (double)n3 * 511.0 / 4.0) / 1056.0 : (536.5 + (double)(4 - n3) * 511.0 / 4.0) / 1056.0;
    }

    public static double v(int n, int n2) {
        if (CashMesh.edge(n)) {
            return 0.005859375;
        }
        return (CashMesh.vertex(n, n2) % 2 == 1 ? 20.5 : 235.5) / 256.0;
    }

    public static int color(double[] dArray, int n, int n2) {
        int n3 = CashMesh.vertex(n, 0) * 3;
        int n4 = CashMesh.vertex(n, 1) * 3;
        int n5 = CashMesh.vertex(n, 2) * 3;
        double d = dArray[n4] - dArray[n3];
        double d2 = dArray[n4 + 1] - dArray[n3 + 1];
        double d3 = dArray[n4 + 2] - dArray[n3 + 2];
        double d4 = dArray[n5] - dArray[n3];
        double d5 = dArray[n5 + 1] - dArray[n3 + 1];
        double d6 = dArray[n5 + 2] - dArray[n3 + 2];
        double d7 = d2 * d6 - d3 * d5;
        double d8 = d3 * d4 - d * d6;
        double d9 = d * d5 - d2 * d4;
        double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
        double d11 = Math.max(0.0, (-d7 * 0.3 + d8 * 0.8 + d9 * 0.5) / (d10 * Math.sqrt(0.98)));
        int n6 = ColorUtil.mix(n2, n2 & 0xFF000000, 1.0 - (CashMesh.edge(n) ? 0.6 + 0.2 * d11 : 0.72 + 0.28 * d11));
        return n2 & 0xFF000000 | n6 & 0xFFFFFF;
    }

    public static void bent(double[] dArray, double d, double[] dArray2) {
        for (int i = 0; i < 5; ++i) {
            double d2 = ((double)i * 0.5 - 1.0) * d;
            for (int j = 0; j < 4; ++j) {
                int n = (i * 4 + j) * 3;
                dArray[n] = d2;
                dArray[n + 1] = (double)(j % 2 == 0 ? -1 : 1) * d * 0.421875;
                dArray[n + 2] = dArray2[i] + (double)(j < 2 ? 1 : -1) * d * 0.004;
            }
        }
    }

    public static void coordinates(double[] dArray, double d, double d2, double d3, double d4, double d5) {
        double d6 = Math.cos(d2);
        double d7 = Math.sin(d2);
        double d8 = Math.cos(d3);
        double d9 = Math.sin(d3);
        double d10 = Math.cos(d4);
        double d11 = Math.sin(d4);
        for (int i = 0; i < 5; ++i) {
            double d12 = ((double)i * 0.5 - 1.0) * d;
            double d13 = Math.sin((double)i * Math.PI / 4.0 + d5) * d * 0.1;
            for (int j = 0; j < 4; ++j) {
                double d14 = (double)(j % 2 == 0 ? -1 : 1) * d * 0.421875;
                double d15 = d13 + (double)(j < 2 ? 1 : -1) * d * 0.004;
                double d16 = d10 * d12 - d11 * d14;
                double d17 = d11 * d12 + d10 * d14;
                double d18 = d8 * d17 - d9 * d15;
                double d19 = d9 * d17 + d8 * d15;
                int n = (i * 4 + j) * 3;
                dArray[n] = d6 * d16 + d7 * d19;
                dArray[n + 1] = d18;
                dArray[n + 2] = -d7 * d16 + d6 * d19;
            }
        }
    }

    static {
        for (int i = 0; i < 4; ++i) {
            int n = i * 4;
            int n2 = n + 4;
            CashMesh.A[i * 4] = new int[]{n, n2, n2 + 1, n + 1};
            CashMesh.A[i * 4 + 1] = new int[]{n + 3, n2 + 3, n2 + 2, n + 2};
            CashMesh.A[i * 4 + 2] = new int[]{n + 1, n2 + 1, n2 + 3, n + 3};
            CashMesh.A[i * 4 + 3] = new int[]{n + 2, n2 + 2, n2, n};
        }
        CashMesh.A[16] = new int[]{0, 1, 3, 2};
        CashMesh.A[17] = new int[]{18, 19, 17, 16};
    }
}

