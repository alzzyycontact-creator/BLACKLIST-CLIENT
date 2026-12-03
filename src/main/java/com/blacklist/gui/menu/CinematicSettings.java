/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import java.util.Locale;

public final class CinematicSettings {
    private CinematicSettings() {
    }

    public static String title(Enum<?> enum_) {
        String string = enum_.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }

    public static String timeLabel(double d) {
        return d < 0.25 ? "Morning" : (d < 0.5 ? "Midday" : (d < 0.75 ? "Sunset" : "Night"));
    }

    public static enum Quality {

        HIGH(160),
        MEDIUM(100),
        LOW(48),
        STATIC(0);
        public final int particles;

        private Quality(int n2) {
            this.particles = n2;
        }

    }

    public static enum Season {

        SPRING,
        SUMMER,
        AUTUMN,
        WINTER;

    }
}

