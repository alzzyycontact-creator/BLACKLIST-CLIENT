/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

public final class wv {
    private wv() {
    }

    public static int n(String string, int n2, float f2) {
        double[] dArray = new double[]{(double)(n2 >> 16 & 0xFF) / 255.0, (double)(n2 >> 8 & 0xFF) / 255.0, (double)(n2 & 0xFF) / 255.0};
        double d2 = (double)f2 * 100.0;
        double[] dArray2 = switch (string) {
            case "Water" -> wv.s(dArray, 0.2);
            case "Caustic" -> wv.s(dArray, 0.25);
            case "Nebula" -> wv.s(dArray, 0.5 * d2 + 0.1);
            case "Aurora" -> wv.H(wv.t(0.0186, 0.028, 0.059), dArray, 0.044 * d2);
            case "Starfall" -> wv.y(wv.H(wv.t(0.0109, 0.0163, 0.0388), dArray, 0.0157 * d2));
            case "BlackHole" -> wv.t(0.006, 0.006, 0.01);
            case "Plasma" -> wv.s(dArray, 0.65 * d2);
            case "Voronoi" -> wv.s(dArray, 0.3 * d2);
            case "Core Caustic" -> wv.N(wv.P(dArray));
            case "Core Nebula" -> wv.n(wv.P(dArray));
            case "Sunset" -> wv.b(wv.P(dArray));
            case "Thunderstorm" -> wv.Z(wv.P(dArray));
            case "Christmas" -> wv.E(wv.P(dArray));
            case "Volcano" -> wv.c();
            case "Sandstorm" -> wv.p(wv.P(dArray));
            default -> wv.s(dArray, 0.2);
        };
        return 0xFF000000 | wv.S(dArray2[0]) << 16 | wv.S(dArray2[1]) << 8 | wv.S(dArray2[2]);
    }

    private static double[] N(double[] dArray) {
        double[] dArray2 = wv.g(dArray, wv.t(1.0, 1.0, 1.0), 0.55);
        return wv.o(wv.H(wv.s(dArray, 0.46275), dArray2, 0.018), 0.55);
    }

    private static double[] n(double[] dArray) {
        double[] dArray2 = wv.H(wv.s(dArray, 0.16), wv.t(0.004, 0.003, 0.014), 1.0);
        double[] dArray3 = wv.g(dArray2, wv.s(dArray, 0.55), 0.55);
        double[] dArray4 = wv.g(dArray, wv.t(1.0, 0.54, 0.2), 0.42);
        double[] dArray5 = wv.g(dArray, wv.t(0.16, 0.52, 1.0), 0.45);
        dArray3 = wv.H(dArray3, wv.g(dArray5, dArray4, 0.5), 0.42);
        dArray3 = wv.H(dArray3, wv.g(wv.s(dArray2, 2.0), dArray4, 0.55), 0.35);
        return wv.o(dArray3, 0.45);
    }

    private static double[] Z(double[] dArray) {
        double[] dArray2 = wv.t(0.064, 0.071, 0.088);
        dArray2 = wv.g(dArray2, wv.K(dArray2, wv.H(wv.t(0.55, 0.55, 0.55), dArray, 0.9)), 0.34);
        return wv.t(1.0 - Math.exp(-dArray2[0] * 1.15), 1.0 - Math.exp(-dArray2[1] * 1.15), 1.0 - Math.exp(-dArray2[2] * 1.15));
    }

    private static double[] E(double[] dArray) {
        double[] dArray2 = wv.t(0.2, 0.15, 0.3);
        dArray2 = wv.g(dArray2, wv.K(dArray2, wv.H(wv.t(0.6, 0.6, 0.6), dArray, 0.8)), 0.14);
        return wv.t(1.0 - Math.exp(-dArray2[0] * 1.25), 1.0 - Math.exp(-dArray2[1] * 1.25), 1.0 - Math.exp(-dArray2[2] * 1.25));
    }

    private static double[] c() {
        double[] dArray = wv.H(wv.s(wv.t(0.2, 0.062, 0.03), 0.44000000000000006), wv.t(1.0, 0.33, 0.06), 0.008);
        return wv.t(1.0 - Math.exp(-dArray[0] * 1.2), 1.0 - Math.exp(-dArray[1] * 1.2), 1.0 - Math.exp(-dArray[2] * 1.2));
    }

    private static double[] p(double[] dArray) {
        double[] dArray2 = wv.o(wv.s(wv.t(0.66, 0.4, 0.18), 0.85), dArray);
        return wv.t(1.0 - Math.exp(-dArray2[0] * 1.25), 1.0 - Math.exp(-dArray2[1] * 1.25), 1.0 - Math.exp(-dArray2[2] * 1.25));
    }

    private static double[] o(double[] dArray, double[] dArray2) {
        double d2 = Math.max(dArray2[0], Math.max(dArray2[1], dArray2[2]));
        double d3 = (d2 - Math.min(dArray2[0], Math.min(dArray2[1], dArray2[2]))) / Math.max(d2, 1.0E-4);
        double[] dArray3 = wv.s(dArray2, 1.0 / Math.max(wv.e(dArray2), 0.2));
        double d4 = wv.e(dArray);
        double d5 = Math.clamp((d4 - 0.9) / 0.9, 0.0, 1.0);
        double d6 = 0.85 * d3 * (1.0 - d5 * d5 * (3.0 - 2.0 * d5));
        return wv.g(dArray, wv.s(dArray3, d4), d6);
    }

    private static double e(double[] dArray) {
        return dArray[0] * 0.2126 + dArray[1] * 0.7152 + dArray[2] * 0.0722;
    }

    private static double[] b(double[] dArray) {
        double[] dArray2 = wv.K(wv.t(1.0, 0.62, 0.25), wv.H(wv.t(0.835, 0.835, 0.835), dArray, 0.264));
        dArray2 = wv.H(dArray2, wv.t(1.0, 0.65, 0.25), 0.075);
        dArray2 = wv.H(dArray2, wv.t(1.0, 0.85, 0.4), 0.068);
        dArray2 = wv.H(dArray2, wv.t(1.0, 0.9, 0.7), 0.0175);
        dArray2 = wv.H(dArray2, wv.t(1.0, 0.65, 0.3), 0.014);
        dArray2 = wv.H(dArray2, wv.t(1.0, 0.72, 0.38), 0.077);
        double[] dArray3 = wv.g(wv.t(0.45, 0.05, 0.1), wv.t(1.0, 0.62, 0.25), 0.6);
        dArray2 = wv.g(dArray2, wv.H(wv.s(dArray2, 0.85), dArray3, 0.25), 0.55);
        return wv.o(dArray2, 0.45);
    }

    private static double[] o(double[] dArray, double d2) {
        double[] dArray2 = new double[3];
        for (int i2 = 0; i2 < 3; ++i2) {
            dArray2[i2] = Math.pow(Math.max(0.0, dArray[i2] / (1.0 + dArray[i2] * d2)), 0.92);
        }
        return dArray2;
    }

    private static double[] P(double[] dArray) {
        return wv.t(Math.max(dArray[0], 0.05), Math.max(dArray[1], 0.05), Math.max(dArray[2], 0.05));
    }

    private static double[] y(double[] dArray) {
        return wv.t(Math.tanh(dArray[0]), Math.tanh(dArray[1]), Math.tanh(dArray[2]));
    }

    private static double[] t(double d2, double d3, double d4) {
        return new double[]{d2, d3, d4};
    }

    private static double[] s(double[] dArray, double d2) {
        return wv.t(dArray[0] * d2, dArray[1] * d2, dArray[2] * d2);
    }

    private static double[] K(double[] dArray, double[] dArray2) {
        return wv.t(dArray[0] * dArray2[0], dArray[1] * dArray2[1], dArray[2] * dArray2[2]);
    }

    private static double[] H(double[] dArray, double[] dArray2, double d2) {
        return wv.t(dArray[0] + dArray2[0] * d2, dArray[1] + dArray2[1] * d2, dArray[2] + dArray2[2] * d2);
    }

    private static double[] g(double[] dArray, double[] dArray2, double d2) {
        return wv.t(dArray[0] + (dArray2[0] - dArray[0]) * d2, dArray[1] + (dArray2[1] - dArray[1]) * d2, dArray[2] + (dArray2[2] - dArray[2]) * d2);
    }

    private static int S(double d2) {
        return (int)Math.round(Math.clamp(d2, 0.0, 1.0) * 255.0);
    }
}

