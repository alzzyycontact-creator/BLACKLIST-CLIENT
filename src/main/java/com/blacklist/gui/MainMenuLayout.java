/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

public record MainMenuLayout(int width, int height, int dockX, int dockY, int cell, int columns, int cardY, int cardWidth, int clockY, float clockScale) {
    public static MainMenuLayout calculate(int n, int n2) {
        int n3 = n < 280 ? 26 : 30;
        int n4 = Math.min(7, Math.max(1, (n - 24) / n3));
        int n5 = (7 + n4 - 1) / n4;
        int n6 = n2 - 22 - n5 * n3;
        int n7 = Math.min(170, Math.max(76, (n - 32) / 2));
        boolean bl = n >= n4 * n3 + 2 * n7 + 48;
        int n8 = bl ? n6 : n6 - 42;
        int n9 = Math.max(24, Math.min((int)((double)n2 * 0.35), n8 - 80));
        float f = (float)Math.clamp(Math.min((double)n / 110.0, (double)n2 / 68.0), 1.7, 4.0);
        return new MainMenuLayout(n, n2, (n - n4 * n3) / 2, n6, n3, n4, n8, n7, n9, f);
    }

    public Box dock(int n) {
        return new Box(this.dockX + n % this.columns * this.cell, this.dockY + n / this.columns * this.cell, this.cell, this.cell);
    }

    public Box backgroundCard() {
        return new Box(12, this.cardY, this.cardWidth, 34);
    }

    public Box identityCard() {
        return new Box(this.width - 12 - this.cardWidth, this.cardY, this.cardWidth, 34);
    }

    public record Box(int x, int y, int width, int height) {
        public boolean intersects(Box box) {
            return this.x < box.x + box.width && this.x + this.width > box.x && this.y < box.y + box.height && this.y + this.height > box.y;
        }
    }
}

