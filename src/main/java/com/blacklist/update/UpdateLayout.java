/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.update;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.menu.CinematicLayout;

public final class UpdateLayout {
    private UpdateLayout() {
    }

    public static Notice notice(int n, int n2) {
        CinematicLayout cinematicLayout = CinematicLayout.calculate(n, n2);
        int n3 = cinematicLayout.navigation(0).x() - 24;
        if (n3 >= 180 && n2 >= 300) {
            int n4 = Math.min(208, n3);
            int n5 = n2 - 84;
            return new Notice(new MainMenuLayout.Box(12, n5, n4, 72), new MainMenuLayout.Box(20, n5 + 44, n4 - 80, 22), new MainMenuLayout.Box(12 + n4 - 64, n5 + 44, 56, 22), false);
        }
        int n6 = Math.max(1, Math.min(144, (n - 40) / 2));
        MainMenuLayout.Box box = new MainMenuLayout.Box(n - 12 - n6, 10, n6, 22);
        return new Notice(box, box, new MainMenuLayout.Box(0, 0, 0, 0), true);
    }

    public static Dialog dialog(int n, int n2) {
        int n3 = Math.max(1, Math.min(440, n - 24));
        int n4 = Math.max(1, Math.min(358, n2 - 16));
        int n5 = (n - n3) / 2;
        int n6 = (n2 - n4) / 2;
        return new Dialog(n5, n6, n3, n4, n6 + 56, n6 + n4 - 92, n6 + n4 - 82);
    }

    public record Notice(MainMenuLayout.Box surface, MainMenuLayout.Box open, MainMenuLayout.Box later, boolean compact) {
    }

    public record Dialog(int x, int y, int width, int height, int textTop, int textBottom, int actionsY) {
        public int textHeight() {
            return Math.max(1, this.textBottom - this.textTop);
        }
    }
}

