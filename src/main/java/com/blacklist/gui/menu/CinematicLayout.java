/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;

/**
 * Panel-style home layout: a floating left panel holds the brand lockup,
 * the player row, quick chips (Mods / Cosmetics / Changelog), the six
 * navigation buttons and the engine footer. Record components keep their
 * historical meaning for the entrance/preview code: {@code menuWidth} is
 * the inner (content) width, {@code menuY} is the first navigation row.
 * Metrics shrink in tiers so the panel fits short windows.
 */
public record CinematicLayout(int width, int height, int rowHeight, int menuWidth, int menuY, int logoSize, int wordmarkWidth) {
    public static final int WORDMARK_WIDTH = 57;
    public static final int PLAY_ROWS = 3;
    public static final int ACTIONS = 6;

    private static final int PANEL_X = 16;

    private record Metrics(int logo, int rowH, int chipH, int playerH, int padTop,
                           int gapAfterLogo, int gapAfterPlayer, int gapAfterChips,
                           int rowGap, int footerH) {
        int header() {
            return padTop + logo + gapAfterLogo + playerH + gapAfterPlayer + chipH + gapAfterChips;
        }

        int total() {
            return header() + 6 * rowH + 5 * rowGap + footerH;
        }
    }

    private static Metrics metrics(int h) {
        if (h < 240) return new Metrics(16, 14, 16, 14, 8, 4, 3, 5, 2, 12);
        if (h < 340) return new Metrics(20, 16, 18, 15, 8, 5, 4, 6, 3, 14);
        if (h < 420) return new Metrics(28, 28, 22, 17, 12, 7, 6, 9, 5, 28);
        return new Metrics(30, 32, 24, 18, 14, 8, 6, 10, 6, 34);
    }

    public static CinematicLayout calculate(int n, int n2) {
        return CinematicLayout.calculate(n, n2, 57);
    }

    public static CinematicLayout calculate(int n, int n2, int n3) {
        Metrics m = CinematicLayout.metrics(n2);
        int panelW = Math.min(Math.max(120, n - 32), Math.max(200, Math.min(308, (int) (n * .235))));
        int innerW = Math.max(120, panelW - 24);
        int panelY = Math.min(Math.max(8, (n2 - m.total()) / 2), Math.max(8, n2 - 46 - m.total()));
        return new CinematicLayout(n, n2, m.rowH(), innerW, panelY + m.header(), m.logo(), Math.max(1, n3));
    }

    private Metrics metrics() {
        return CinematicLayout.metrics(this.height);
    }

    public int panelY() {
        return this.menuY - this.metrics().header();
    }

    public MainMenuLayout.Box panel() {
        return new MainMenuLayout.Box(PANEL_X, this.panelY(), this.menuWidth + 24, this.metrics().total());
    }

    public MainMenuLayout.Box playerRow() {
        Metrics m = this.metrics();
        return new MainMenuLayout.Box(this.navigationLeft(), this.panelY() + m.padTop() + m.logo() + m.gapAfterLogo(), this.menuWidth, m.playerH());
    }

    public MainMenuLayout.Box chip(int index) {
        Metrics m = this.metrics();
        int chipW = (this.menuWidth - 12) / 3;
        int y = this.playerRow().y() + m.playerH() + m.gapAfterPlayer();
        return new MainMenuLayout.Box(this.navigationLeft() + index * (chipW + 6), y, chipW, m.chipH());
    }

    public float brandScale() {
        return this.height < 220 ? 1.0f : (this.height < 300 ? 1.25f : 1.75f);
    }

    public int lockupGap() {
        return Math.round((float) this.logoSize * 0.26f);
    }

    private int navigationLeft() {
        return PANEL_X + 12;
    }

    public MainMenuLayout.Box navigation(int n) {
        if (n < 0 || n >= ACTIONS) throw new IllegalArgumentException("Unknown root menu action");
        return new MainMenuLayout.Box(this.navigationLeft(), this.menuY + n * (this.rowHeight + this.metrics().rowGap()), this.menuWidth, this.rowHeight);
    }

    public MainMenuLayout.Box logo() {
        return new MainMenuLayout.Box(this.navigationLeft(), this.panelY() + this.metrics().padTop(), this.logoSize, this.logoSize);
    }

    public MainMenuLayout.Box title() {
        MainMenuLayout.Box box = this.logo();
        int n = (int) Math.ceil((float) this.wordmarkWidth * this.brandScale());
        int n2 = this.height < 260 ? 24 : 32;
        return new MainMenuLayout.Box(box.x() + this.logoSize + Math.max(7, this.lockupGap() / 2), box.y() + (this.logoSize - n2) / 2, n, n2);
    }

    public MainMenuLayout.Box account() {
        return this.playerRow();
    }
}
