/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.waypoint;

import java.util.Locale;
import java.util.regex.Pattern;

public final class WaypointCoords {
    public static final String FORMAT_HELP = "Enter coordinates as X Y Z or X Z";
    private static final Pattern I = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)");

    private WaypointCoords() {
    }

    public static Position parse(String string, Position position) {
        String string2;
        String string3 = string2 = string == null ? "" : string.strip().replaceAll("^[(\\[]+|[)\\]]+$", "").strip();
        if (string2.isEmpty()) {
            return position;
        }
        String[] stringArray = string2.split("[\\s,]+");
        if (stringArray.length != 2 && stringArray.length != 3) {
            throw new IllegalArgumentException(FORMAT_HELP);
        }
        int n = WaypointCoords.E(stringArray[0], position.x(), 30000000);
        int n2 = stringArray.length == 3 ? WaypointCoords.E(stringArray[1], position.y(), 4096) : position.y();
        int n3 = WaypointCoords.E(stringArray[stringArray.length - 1], position.z(), 30000000);
        return new Position(n, n2, n3);
    }

    private static int E(String string, int n, int n2) {
        String string2;
        boolean bl = string.startsWith("~");
        String string3 = string2 = bl ? string.substring(1) : string;
        if (bl && string2.isEmpty()) {
            return n;
        }
        if (!I.matcher(string2).matches()) {
            throw new IllegalArgumentException(FORMAT_HELP);
        }
        double d = Double.parseDouble(string2) + (double)(bl ? n : 0);
        if (Math.abs(d) > (double)n2) {
            throw new IllegalArgumentException("Those coordinates are outside the world");
        }
        return (int)Math.floor(d);
    }

    public static String format(Position position) {
        return position.x() + " " + position.y() + " " + position.z();
    }

    public static String distance(double d) {
        if (d < 999.5) {
            return Math.round(d) + "m";
        }
        return String.format(Locale.ROOT, "%.1fkm", d / 1000.0);
    }

    public record Position(int x, int y, int z) {
    }
}

