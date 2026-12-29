/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.ModuleRowStyle;

public final class Theme {
    public static final int DEFAULT_ACCENT = 0xFF9B5CFF;
    public static final int DEFAULT_SECONDARY = 0xFF5CC8FF;
    public static int accent = DEFAULT_ACCENT;
    public static int secondary = DEFAULT_SECONDARY;
    public static int BACKGROUND = -434562791;
    public static int PANEL = -920509918;
    public static int HOVER = -534173399;
    public static int TEXT = -1381654;
    public static int MUTED = -6250336;
    public static int BORDER = -13882324;
    public static int RECESS = -1341058799;
    public static int QUIET = -8947849;
    public static int INPUT = -921036262;
    public static int ELEVATED = -98426334;
    public static int SOLID = -15132391;
    public static final int HIGHLIGHT = -1381654;
    public static final int SUCCESS = -7873104;
    public static final int WARNING = -996986;
    public static final int ERROR = -24915;
    public static int RADIUS_SMALL = 2;
    public static int RADIUS_CONTROL = 3;
    public static int RADIUS_CARD = 3;
    public static int RADIUS_PANEL = 5;
    public static int RADIUS_WINDOW = 7;
    public static int RADIUS_MODULE = 5;
    public static int SUNKEN = 0;
    public static int SHADOW = 0;
    public static final int MOTION_PRESS = 100;
    public static final int MOTION_HOVER = 160;
    public static final int MOTION_SELECT = 180;
    public static final int MOTION_SCROLL = 150;
    public static final int MOTION_EXIT = 160;
    public static final int MOTION_POPUP = 160;
    public static final int MOTION_PANEL = 200;
    public static final int MOTION_WINDOW = 280;
    public static final int MOTION_INSPECTOR = 270;
    public static final int SPACING = 4;
    public static final int CONTROL_HEIGHT = 26;
    public static final int ROW_HEIGHT = 38;
    public static int SELECTED = -533976020;
    public static int NAVIGATION = -233038818;
    public static int INSPECTOR = 0x40222222;
    public static int SELECTION_EDGE = -8947844;
    public static int EDGE = 569043690;
    public static int EDGE_LOW = 0x9EAEAEA;
    public static final int CONTENT_INSET = 8;
    public static final int TEXT_INSET = 12;
    public static final int ACTION_GAP = 8;
    public static final int STAR_SIZE = 11;
    public static final int STAR_WIDTH = 22;
    public static final int STAR_HEIGHT = 22;
    public static final int NAVIGATION_PITCH = 20;
    public static final int FOOTER_HEIGHT = 44;
    public static final int INSPECTOR_HEADER = 44;
    public static final int DARK_GLASS = -15658731;
    public static final int DARK_BASE = -16250869;
    public static final int DARK_RIM = 0x17FFFFFF;
    public static final int DARK_RIM_LOW = 0xAFFFFFF;
    private static boolean d;
    private static boolean A;
    private static long c;
    private static double h;
    private static Look D;

    public static Scope workspace(boolean bl, double d) {
        return Theme.workspace(bl, d, false);
    }

    public static int windowFill() {
        return ColorUtil.fade(SOLID, h);
    }

    public static boolean workspaceStyle() {
        return A;
    }

    public static int onColor(int n, int n2) {
        int n3;
        int n4;
        int n5;
        int n6 = Theme.controlAccent(n) | 0xFF000000;
        int n7 = n6 >>> 16 & 0xFF;
        int n8 = Math.max(n7, Math.max(n5 = n6 >>> 8 & 0xFF, n4 = n6 & 0xFF));
        if (n8 - (n3 = Math.min(n7, Math.min(n5, n4))) < 40) {
            return TEXT | 0xFF000000;
        }
        return ModuleRowStyle.readableAccent(n6, n2 | 0xFF000000);
    }

    public static int focusAccent(int n, int n2) {
        return ModuleRowStyle.readableAccent(Theme.controlAccent(n), n2 | 0xFF000000);
    }

    public static int controlAccent(int n) {
        return d ? Theme.gradient(0.5 + 0.5 * Math.sin((double)c / 800.0 + (double)n * 0.008)) : accent;
    }

    public static Look look() {
        return D;
    }

    public static Scope workspace(boolean bl, double d, boolean bl2) {
        return Theme.workspace(bl, d, bl2, Look.DEFAULT);
    }

    public static Scope workspace(boolean bl, double d, boolean bl2, Look look) {
        int[] nArray = Theme.T();
        boolean bl3 = Theme.d;
        boolean bl4 = A;
        long l = c;
        double d2 = h;
        Look look2 = D;
        D = look;
        Theme.d = bl2;
        A = true;
        c = System.currentTimeMillis();
        h = d;
        if (bl) {
            BACKGROUND = -592136;
            PANEL = -1;
            HOVER = -921100;
            TEXT = -15263974;
            MUTED = -10592664;
            BORDER = -2302750;
            RECESS = -1447443;
            QUIET = -7697772;
            INPUT = -1;
            ELEVATED = -1;
            SOLID = -1;
            SELECTED = -1052685;
            NAVIGATION = -1184272;
            INSPECTOR = -855307;
            SELECTION_EDGE = -6710880;
            EDGE = 0x17000000;
            EDGE_LOW = 0x1F000000;
            SUNKEN = -1250065;
            SHADOW = 706485284;
        } else {
            int n = Theme.tinted(-16250869, 0.09);
            int n2 = Theme.tinted(-15658731, 0.11);
            int n3 = Theme.tinted(-14408663, 0.2);
            TEXT = -657929;
            MUTED = -7434600;
            QUIET = -10329493;
            BACKGROUND = n2;
            BORDER = n3;
            PANEL = ColorUtil.mix(n2, ColorUtil.mix(n, TEXT, 0.035), 0.62);
            HOVER = ColorUtil.mix(n2, ColorUtil.mix(n, TEXT, 0.06), 0.62);
            RECESS = n;
            INPUT = ColorUtil.mix(n, TEXT, 0.04);
            ELEVATED = ColorUtil.mix(n2, TEXT, 0.025);
            SOLID = n2;
            SELECTED = ColorUtil.mix(n2, TEXT, 0.05);
            NAVIGATION = n;
            INSPECTOR = ColorUtil.alpha(n2, 0.25);
            SELECTION_EDGE = -6908257;
            EDGE = 0x17FFFFFF;
            EDGE_LOW = 0xAFFFFFF;
            SUNKEN = ColorUtil.alpha(n, 0.45);
            SHADOW = 0x73000000;
        }
        SUNKEN = ColorUtil.fade(SUNKEN, 0.5 + 0.3 * Math.clamp(d, 0.0, 1.0));
        BACKGROUND = ColorUtil.fade(BACKGROUND, d);
        NAVIGATION = ColorUtil.fade(NAVIGATION, d);
        double d3 = Math.clamp(look.rounding(), 0.0, 2.0);
        RADIUS_SMALL = Theme.W(4, d3);
        RADIUS_CONTROL = Theme.W(6, d3);
        RADIUS_CARD = Theme.W(10, d3);
        RADIUS_PANEL = Theme.W(9, d3);
        RADIUS_WINDOW = Theme.W(18, d3);
        RADIUS_MODULE = Theme.W(10, d3);
        return new Scope(nArray, bl3, bl4, l, d2, look2);
    }

    public static double accentPresence() {
        return 0.4 + 0.6 * Theme.accentChroma();
    }

    public static double accentChroma() {
        int n = accent >>> 16 & 0xFF;
        int n2 = accent >>> 8 & 0xFF;
        int n3 = accent & 0xFF;
        int n4 = Math.max(n, Math.max(n2, n3));
        int n5 = Math.min(n, Math.min(n2, n3));
        return n4 == 0 ? 0.0 : (double)(n4 - n5) / (double)n4;
    }

    static int tinted(int n, double d) {
        int n2 = accent >>> 16 & 0xFF;
        int n3 = accent >>> 8 & 0xFF;
        int n4 = accent & 0xFF;
        double d2 = 0.2126 * (double)n2 + 0.7152 * (double)n3 + 0.0722 * (double)n4;
        int[] nArray = new int[]{n >>> 16 & 0xFF, n >>> 8 & 0xFF, n & 0xFF};
        int[] nArray2 = new int[]{n2, n3, n4};
        int n5 = n & 0xFF000000;
        for (int i = 0; i < 3; ++i) {
            n5 |= Math.clamp(Math.round((double)nArray[i] + ((double)nArray2[i] - d2) * d), 0, 255) << 16 - 8 * i;
        }
        return n5;
    }

    private static int[] T() {
        return new int[]{BACKGROUND, PANEL, HOVER, TEXT, MUTED, BORDER, RECESS, QUIET, INPUT, ELEVATED, SOLID, SELECTED, NAVIGATION, INSPECTOR, SELECTION_EDGE, EDGE, EDGE_LOW, SUNKEN, SHADOW, RADIUS_SMALL, RADIUS_CONTROL, RADIUS_CARD, RADIUS_PANEL, RADIUS_WINDOW, RADIUS_MODULE};
    }

    private static int W(int n, double d) {
        return (int)Math.round((double)n * d);
    }

    public static double workspaceOpacity() {
        return h;
    }

    public static int accentSoft(int n, double d) {
        return ColorUtil.alpha(Theme.controlAccent(n), Math.clamp(d, 0.0, 1.0) * 0.2);
    }

    public static int gradient(double d) {
        return ColorUtil.mix(accent, secondary, d);
    }

    static {
        h = 1.0;
        D = Look.DEFAULT;
    }

    public record Scope(int[] previous, boolean animatedAccent, boolean style, long millis, double opacity, Look look) implements AutoCloseable
    {
        @Override
        public void close() {
            BACKGROUND = this.previous[0];
            PANEL = this.previous[1];
            HOVER = this.previous[2];
            TEXT = this.previous[3];
            MUTED = this.previous[4];
            BORDER = this.previous[5];
            RECESS = this.previous[6];
            QUIET = this.previous[7];
            INPUT = this.previous[8];
            ELEVATED = this.previous[9];
            SOLID = this.previous[10];
            SELECTED = this.previous[11];
            NAVIGATION = this.previous[12];
            INSPECTOR = this.previous[13];
            SELECTION_EDGE = this.previous[14];
            EDGE = this.previous[15];
            EDGE_LOW = this.previous[16];
            SUNKEN = this.previous[17];
            SHADOW = this.previous[18];
            RADIUS_SMALL = this.previous[19];
            RADIUS_CONTROL = this.previous[20];
            RADIUS_CARD = this.previous[21];
            RADIUS_PANEL = this.previous[22];
            RADIUS_WINDOW = this.previous[23];
            RADIUS_MODULE = this.previous[24];
            d = this.animatedAccent;
            A = this.style;
            c = this.millis;
            h = this.opacity;
            D = this.look;
        }
    }

    public record Look(String card, String enabled, String switches, String slider, double rounding, boolean accentGlow, boolean ripple, boolean hoverLift) {
        public static final Look DEFAULT = new Look("Filled", "Glow", "Pill", "Pill", 1.0, true, true, true);
    }
}

