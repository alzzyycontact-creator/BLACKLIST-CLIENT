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
 */
public record CinematicLayout(int width, int height, int rowHeight, int menuWidth, int menuY, int logoSize, int wordmarkWidth) {
    public static final int WORDMARK_WIDTH = 57;
    public static final int PLAY_ROWS = 3;
    public static final int ACTIONS = 6;

    private static final int PANEL_X = 16;
    private static final int PAD_TOP = 14;
    private static final int GAP_AFTER_LOGO = 8;
    private static final int PLAYER_H = 18;
    private static final int GAP_AFTER_PLAYER = 6;
    private static final int CHIP_H = 24;
    private static final int GAP_AFTER_CHIPS = 10;
    private static final int ROW_GAP = 6;
    private static final int FOOTER_H = 34;

    public static CinematicLayout calculate(int n, int n2) {
        return CinematicLayout.calculate(n, n2, 57);
    }

    public static CinematicLayout calculate(int n, int n2, int n3) {
        int logo = n2 < 300 ? 24 : 30;
        int rowH = n2 < 260 ? 26 : 32;
        int panelW = Math.min(Math.max(120, n - 32), Math.max(200, Math.min(308, (int) (n * .235))));
        int innerW = Math.max(120, panelW - 24);
        int headerH = CinematicLayout.headerHeight(logo);
        int totalH = headerH + 6 * rowH + 5 * ROW_GAP + FOOTER_H;
        int panelY = Math.max(8, (n2 - totalH) / 2);
        return new CinematicLayout(n, n2, rowH, innerW, panelY + headerH, logo, Math.max(1, n3));
    }

    private static int headerHeight(int logoSize) {
        return PAD_TOP + logoSize + GAP_AFTER_LOGO + PLAYER_H + GAP_AFTER_PLAYER + CHIP_H + GAP_AFTER_CHIPS;
    }

    private int headerOffset() {
        return CinematicLayout.headerHeight(this.logoSize);
    }

    public int panelY() {
        return this.menuY - this.headerOffset();
    }

    public MainMenuLayout.Box panel() {
        int h = this.headerOffset() + 6 * this.rowHeight + 5 * ROW_GAP + FOOTER_H;
        return new MainMenuLayout.Box(PANEL_X, this.panelY(), this.menuWidth + 24, h);
    }

    public MainMenuLayout.Box playerRow() {
        return new MainMenuLayout.Box(this.navigationLeft(), this.panelY() + PAD_TOP + this.logoSize + GAP_AFTER_LOGO, this.menuWidth, PLAYER_H);
    }

    public MainMenuLayout.Box chip(int index) {
        int chipW = (this.menuWidth - 12) / 3;
        int y = this.playerRow().y() + PLAYER_H + GAP_AFTER_PLAYER;
        return new MainMenuLayout.Box(this.navigationLeft() + index * (chipW + 6), y, chipW, CHIP_H);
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
        return new MainMenuLayout.Box(this.navigationLeft(), this.menuY + n * (this.rowHeight + ROW_GAP), this.menuWidth, this.rowHeight);
    }

    public MainMenuLayout.Box logo() {
        return new MainMenuLayout.Box(this.navigationLeft(), this.panelY() + PAD_TOP, this.logoSize, this.logoSize);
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
