/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

public record ConfigGrid(int columns, int cardWidth, int height) {
    public static final int CARD_HEIGHT = 48;
    public static final int GAP = 8;

    public static ConfigGrid calculate(int n, int n2) {
        int n3 = Math.clamp((long)((n + 8) / 200), 1, 3);
        int n4 = Math.max(1, (n - 8 * (n3 - 1)) / n3);
        int n5 = (n2 + n3 - 1) / n3;
        return new ConfigGrid(n3, n4, Math.max(0, n5 * 56 - 8));
    }

    public int x(int n) {
        return n % this.columns * (this.cardWidth + 8);
    }

    public int y(int n) {
        return n / this.columns * 56;
    }
}

