/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;

public record CinematicLayout(int width, int height, int rowHeight, int menuWidth, int menuY, int logoSize, int wordmarkWidth) {
    public static final int WORDMARK_WIDTH = 57;
    public static final int PLAY_ROWS = 3;
    public static final int ACTIONS = 6;

    public static CinematicLayout calculate(int n, int n2) {
        return CinematicLayout.calculate(n, n2, 57);
    }

    public static CinematicLayout calculate(int n, int n2, int n3) {
        int n4 = CinematicLayout.utilityHeight(n2);
        int n5 = n2 < 220 ? 16 : (n2 < 300 ? 22 : (n2 < 360 ? 46 : 72));
        int n6 = CinematicLayout.utilityHeight(n2);
        int n7 = CinematicLayout.gap(n2);
        int n8 = CinematicLayout.groupGap(n2);
        int n9 = n5 + CinematicLayout.brandGap(n2);
        int n10 = n9 + n4 * 3 + n7 * 2 + n8 + n6 * 2 + n7 + CinematicLayout.quitGap(n2) + CinematicLayout.quitHeight(n2);
        int n11 = Math.max(6, (n2 - n10) / 2 - 4);
        return new CinematicLayout(n, n2, n4, Math.min(Math.max(120, (int)(n * .205)), n - 40), n11 + n9, n5, Math.max(1, n3));
    }

    private static int gap(int n) {
        return n < 220 ? 2 : 4;
    }

    private static int groupGap(int n) {
        return n < 220 ? 5 : (n < 300 ? 8 : 12);
    }

    private static int utilityHeight(int n) {
        return n < 220 ? 18 : (n < 240 ? 20 : (n < 300 ? 22 : 28));
    }

    private static int quitGap(int n) {
        return n < 220 ? 4 : (n < 300 ? 8 : 12);
    }

    private static int quitHeight(int n) {
        return n < 220 ? 18 : 26;
    }

    private static int brandGap(int n) {
        return n < 220 ? 8 : (n < 300 ? 12 : 24);
    }

    public float brandScale() {
        return this.height < 220 ? 1.0f : (this.height < 300 ? 1.25f : 1.75f);
    }

    public int lockupGap() {
        return Math.round((float)this.logoSize * 0.26f);
    }

    private int navigationLeft() {
        return Math.max(16, Math.min(64, this.width / 12));
    }

    public MainMenuLayout.Box navigation(int n) {
        int n2 = navigationLeft();
        // The wordmark keeps its anchor; buttons start closer below it, as in the reference.
        int top = this.menuY - (this.height >= 360 ? 20 : this.height >= 300 ? 10 : 0);
        int n3 = top + this.rowHeight * 3 + CinematicLayout.gap(this.height) * 2 + Math.min(4, CinematicLayout.groupGap(this.height));
        return switch (n) {
            case 0, 1, 2 -> new MainMenuLayout.Box(n2, top + n * (this.rowHeight + CinematicLayout.gap(this.height)), this.menuWidth, this.rowHeight);
            case 3, 4 -> new MainMenuLayout.Box(n2, n3 + (n - 3) * (CinematicLayout.utilityHeight(this.height) + CinematicLayout.gap(this.height)), this.menuWidth, CinematicLayout.utilityHeight(this.height));
            case 5 -> new MainMenuLayout.Box(n2, n3 + CinematicLayout.utilityHeight(this.height) * 2 + CinematicLayout.gap(this.height) + CinematicLayout.quitGap(this.height), Math.min(this.menuWidth, 140), CinematicLayout.quitHeight(this.height));
            default -> throw new IllegalArgumentException("Unknown root menu action");
        };
    }

    public MainMenuLayout.Box logo() {
        int n = (int)Math.ceil((float)this.wordmarkWidth * this.brandScale());
        return new MainMenuLayout.Box(navigationLeft(), this.menuY - CinematicLayout.brandGap(this.height) - this.logoSize, this.logoSize, this.logoSize);
    }

    public MainMenuLayout.Box title() {
        MainMenuLayout.Box box = this.logo();
        int n = (int)Math.ceil((float)this.wordmarkWidth * this.brandScale());
        int n2 = this.height < 260 ? 24 : 32;
        return new MainMenuLayout.Box(box.x() + this.logoSize + Math.max(7, this.lockupGap() / 2), box.y() + (this.logoSize - n2) / 2, n, n2);
    }

    public MainMenuLayout.Box account() {
        return new MainMenuLayout.Box(12, 10, Math.min(140, (this.width - 32) / 2), 22);
    }
}

