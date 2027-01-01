package com.blacklist.gui.menu;

/** Accent-derived home button colors. No cached theme state or Minecraft dependencies. */
public record HomeButtonPalette(int fill, int rim, int lowerRim, int label) {
    public static HomeButtonPalette fromAccent(int accent, boolean primary, boolean highlighted) {
        accent |= 0xFF000000;
        int label = highlighted ? 0xFFFFFFFF : 0xFFF0F2F5;
        double strength = primary ? (highlighted ? .58 : .46) : (highlighted ? .24 : .13);
        int fill = blend(0xFF101319, accent, strength);
        // Bright yellow/green/white accents must not wash out the navigation labels.
        for (int i = 0; i < 30 && contrast(fill, label) < 4.5; i++) {
            fill = blend(fill, 0xFF000000, .06);
        }
        int rim = primary ? blend(accent, 0xFFFFFFFF, highlighted ? .32 : .18)
                : blend(0xFF101319, accent, highlighted ? .64 : .42);
        return new HomeButtonPalette(fill, rim, blend(0xFF101319, accent, .30), label);
    }

    private static int blend(int a, int b, double amount) {
        int result = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            result |= (int) Math.round(((a >>> shift) & 255) * (1 - amount)
                    + ((b >>> shift) & 255) * amount) << shift;
        }
        return result;
    }

    static double contrast(int a, int b) {
        double x = luminance(a), y = luminance(b);
        return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
    }

    private static double luminance(int color) {
        return .2126 * linear((color >>> 16) & 255) + .7152 * linear((color >>> 8) & 255)
                + .0722 * linear(color & 255);
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= .04045 ? value / 12.92 : Math.pow((value + .055) / 1.055, 2.4);
    }
}
