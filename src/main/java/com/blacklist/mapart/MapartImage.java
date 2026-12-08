/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.mapart;

import java.util.Locale;

public final class MapartImage {
    public static final int SIZE = 128;

    private MapartImage() {
    }

    public static boolean supported(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        return string2.endsWith(".png") || string2.endsWith(".jpg") || string2.endsWith(".jpeg") || string2.endsWith(".bmp") || string2.endsWith(".gif") || string2.endsWith(".tga");
    }

    public static enum Fit {

        FILL("Fill"),
        FIT("Fit"),
        STRETCH("Stretch");
        public final String label;

        private Fit(String string2) {
            this.label = string2;
        }

        public static Fit of(String string) {
            for (Fit fit : Fit.values()) {
                if (!fit.label.equals(string)) continue;
                return fit;
            }
            return FILL;
        }

    }
}

