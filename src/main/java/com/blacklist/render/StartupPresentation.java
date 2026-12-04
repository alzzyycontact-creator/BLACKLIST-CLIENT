/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.gui.MainMenuLayout;

public final class StartupPresentation {
    public static final String TITLE = "Blacklist Client";
    public static final int ATLAS_WIDTH = 512;
    public static final int ROW_HEIGHT = 96;
    public static final int GLOW_SIZE = 256;
    public static final int GLOW_Y = ("Blacklist Client".length() + 1) * 96;
    public static final int ATLAS_HEIGHT = GLOW_Y + 256;

    private StartupPresentation() {
    }

    public static Layout layout(int n, int n2) {
        int n3 = Math.max(12, Math.min(Math.min(104, n2 / 5), n / 3));
        int n4 = Math.max(1, Math.min(256, n - 32));
        int n5 = Math.max(1, n4 * 96 / 512);
        int n6 = Math.max(8, n3 / 6);
        int n7 = (n2 - n3 - n6 - n5) / 2;
        int n8 = Math.min(Math.min(n, n2), n3 * 2);
        MainMenuLayout.Box box = new MainMenuLayout.Box((n - n3) / 2, n7, n3, n3);
        return new Layout(box, new MainMenuLayout.Box((n - n4) / 2, n7 + n3 + n6, n4, n5), new MainMenuLayout.Box((n - n8) / 2, n7 + (n3 - n8) / 2, n8, n8));
    }

    public record Layout(MainMenuLayout.Box logo, MainMenuLayout.Box title, MainMenuLayout.Box glow) {
    }
}

