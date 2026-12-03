/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

public record WallpaperCrop(float u, float v, int width, int height) {
    public static WallpaperCrop cover(int n, int n2) {
        return WallpaperCrop.cover(n, n2, 1.0, 0.0, 0.0);
    }

    public static WallpaperCrop cover(int n, int n2, double d, double d2, double d3) {
        return WallpaperCrop.cover(n, n2, 1672, 941, d, d2, d3);
    }

    public static WallpaperCrop cover(int n, int n2, int n3, int n4, double d, double d2, double d3) {
        if (n3 <= 0 || n4 <= 0) {
            throw new IllegalArgumentException("Invalid artwork dimensions");
        }
        double d4 = Math.max((double)Math.max(1, n) / (double)n3, (double)Math.max(1, n2) / (double)n4);
        double d5 = d4 * Math.clamp(Double.isFinite(d) ? d : 1.0, 1.0, 1.1);
        int n5 = Math.min(n3, Math.max(1, (int)Math.round((double)n / d5)));
        int n6 = Math.min(n4, Math.max(1, (int)Math.round((double)n2 / d5)));
        double d6 = Math.min((double)(n3 - n5) / 2.0, Math.max(0.0, ((double)n / d4 - (double)n5) / 2.0));
        double d7 = Math.min((double)(n4 - n6) / 2.0, Math.max(0.0, ((double)n2 / d4 - (double)n6) / 2.0));
        double d8 = Double.isFinite(d2) ? Math.clamp(d2, -1.0, 1.0) : 0.0;
        double d9 = Double.isFinite(d3) ? Math.clamp(d3, -1.0, 1.0) : 0.0;
        return new WallpaperCrop((float)((double)(n3 - n5) / 2.0 - d8 * d6), (float)((double)(n4 - n6) / 2.0 - d9 * d7), n5, n6);
    }
}

