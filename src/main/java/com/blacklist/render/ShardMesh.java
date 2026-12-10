/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

public final class ShardMesh {
    public static final int VERTICES = 6;
    private static final double[] A = new double[]{0.0, 1.15, 0.0, 0.0, -0.8, 0.0, -0.5, 0.0, 0.0, 0.0, 0.0, -0.32, 0.6, 0.1, 0.0, 0.0, 0.0, 0.4};
    private static final int[][] g = new int[][]{{0, 3, 2}, {0, 4, 3}, {0, 5, 4}, {0, 2, 5}, {1, 2, 3}, {1, 3, 4}, {1, 4, 5}, {1, 5, 2}};

    public static int faces() {
        return g.length;
    }

    public static int vertex(int n, int n2) {
        return g[n][n2 == 3 ? 2 : n2];
    }

    public static double supportHeight(double d, double d2, double d3) {
        double d4 = Math.cos(d2);
        double d5 = Math.sin(d2);
        double d6 = Math.cos(d3);
        double d7 = Math.sin(d3);
        double d8 = 0.0;
        for (int i = 0; i < A.length; i += 3) {
            d8 = Math.min(d8, (A[i] * d7 + A[i + 1] * d6) * d4 - A[i + 2] * d5);
        }
        return -d8 * d;
    }

    public static void coordinates(double[] dArray, double d, double d2, double d3, double d4) {
        double d5 = Math.cos(d2);
        double d6 = Math.sin(d2);
        double d7 = Math.cos(d3);
        double d8 = Math.sin(d3);
        double d9 = Math.cos(d4);
        double d10 = Math.sin(d4);
        for (int i = 0; i < A.length; i += 3) {
            double d11 = A[i] * d9 - A[i + 1] * d10;
            double d12 = A[i] * d10 + A[i + 1] * d9;
            double d13 = d12 * d8 + A[i + 2] * d7;
            d12 = d12 * d7 - A[i + 2] * d8;
            dArray[i] = (d11 * d5 + d13 * d6) * d;
            dArray[i + 1] = d12 * d;
            dArray[i + 2] = (-d11 * d6 + d13 * d5) * d;
        }
    }

    public static int color(double[] dArray, int n, int n2) {
        int n3 = g[n][0] * 3;
        int n4 = g[n][1] * 3;
        int n5 = g[n][2] * 3;
        double d = dArray[n4] - dArray[n3];
        double d2 = dArray[n4 + 1] - dArray[n3 + 1];
        double d3 = dArray[n4 + 2] - dArray[n3 + 2];
        double d4 = dArray[n5] - dArray[n3];
        double d5 = dArray[n5 + 1] - dArray[n3 + 1];
        double d6 = dArray[n5 + 2] - dArray[n3 + 2];
        double d7 = d2 * d6 - d3 * d5;
        double d8 = d3 * d4 - d * d6;
        double d9 = d * d5 - d2 * d4;
        double d10 = 0.68 + 0.32 * Math.max(0.0, (d7 * 0.3 + d8 * 0.8 + d9 * 0.52) / Math.max(1.0E-12, Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9)));
        int n6 = n2 & 0xFF000000;
        for (int i = 0; i <= 16; i += 8) {
            n6 |= (int)((double)(n2 >>> i & 0xFF) * d10) << i;
        }
        return n6;
    }

    private ShardMesh() {
    }
}

