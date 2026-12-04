/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;

public record AtmosphereLayout(int left, int top, int width, int height, int cardY, int cardWidth, int cardHeight, int statusY, int footerY) {
    public static AtmosphereLayout calculate(int n, int n2) {
        int n3 = Math.min(560, n - 24);
        int n4 = Math.min(292, n2 - 24);
        int n5 = (n - n3) / 2;
        int n6 = (n2 - n4) / 2;
        int n7 = n6 + (n4 >= 220 ? 64 : 44);
        int n8 = n6 + n4 - 36;
        int n9 = n8 - 28;
        int n10 = (n3 - 48) / 3;
        return new AtmosphereLayout(n5, n6, n3, n4, n7, n10, n9 - 12 - n7, n9, n8);
    }

    public MainMenuLayout.Box card(int n) {
        return new MainMenuLayout.Box(this.left + 16 + n * (this.cardWidth + 8), this.cardY, this.cardWidth, this.cardHeight);
    }

    public MainMenuLayout.Box motion() {
        return new MainMenuLayout.Box(this.left + 16, this.footerY, Math.min(112, this.width - 160), 24);
    }

    public MainMenuLayout.Box back() {
        return new MainMenuLayout.Box(this.left + this.width - 140, this.footerY, 58, 24);
    }

    public MainMenuLayout.Box apply() {
        return new MainMenuLayout.Box(this.left + this.width - 74, this.footerY, 58, 24);
    }
}

