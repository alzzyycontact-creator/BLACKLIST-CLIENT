package com.blacklist.gui;

/** Geometry for the selected A design. All values are logical GUI pixels. */
public final class SelectedGuiLayout {
    private SelectedGuiLayout() { }

    public record Frame(int x, int y, int width, int height, int rail,
                        int contentX, int contentY, int contentWidth, int contentHeight) { }
    public record Drawer(int listWidth, int x, int width) { }

    public static Frame frame(int viewportWidth, int viewportHeight) {
        int vw = Math.max(240, viewportWidth), vh = Math.max(160, viewportHeight);
        int w = Math.min(1000, vw - Math.max(16, vw / 10));
        int h = Math.min(620, vh - Math.max(16, vh / 8));
        int x = (vw - w) / 2, y = (vh - h) / 2;
        int rail = w < 380 ? 70 : 100;
        return new Frame(x, y, w, h, rail, x + rail + 12, y + 74,
                w - rail - 24, Math.max(24, h - 88));
    }

    public static Drawer drawer(Frame f, double progress) {
        double p = Math.clamp(progress, 0, 1);
        int width = f.contentWidth() < 320 ? f.contentWidth() : Math.max(260, f.contentWidth() * 66 / 100);
        width = Math.min(width, f.contentWidth());
        int list = Math.max(0, (int)Math.round(f.contentWidth() - (width + 10) * p));
        int x = (int)Math.round(f.contentX() + f.contentWidth() + 12 - (width + 12) * p);
        return new Drawer(list, x, width);
    }
}
