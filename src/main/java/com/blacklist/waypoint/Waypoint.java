/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.waypoint;

import com.blacklist.waypoint.WaypointCoords;
import java.util.Locale;

public record Waypoint(String id, String name, int x, int y, int z, String dimension, int color, boolean visible) {
    public static final int MAX_NAME = 32;
    public static final int HORIZONTAL_LIMIT = 30000000;
    public static final int VERTICAL_LIMIT = 4096;
    public static final String OVERWORLD = "minecraft:overworld";

    public Waypoint {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Waypoint without an id");
        }
        if (name == null || name.isBlank() || name.length() > 32 || !name.equals(Waypoint.cleanName(name))) {
            throw new IllegalArgumentException("Invalid waypoint name");
        }
        if (Math.abs(x) > 30000000 || Math.abs(z) > 30000000 || Math.abs(y) > 4096) {
            throw new IllegalArgumentException("Waypoint outside the world");
        }
        if (dimension == null || dimension.isBlank()) {
            throw new IllegalArgumentException("Waypoint without a dimension");
        }
        color |= 0xFF000000;
    }

    public Waypoint withVisible(boolean bl) {
        return new Waypoint(this.id, this.name, this.x, this.y, this.z, this.dimension, this.color, bl);
    }

    public Waypoint edited(String string, WaypointCoords.Position position, int n) {
        return new Waypoint(this.id, string, position.x(), position.y(), position.z(), this.dimension, n, this.visible);
    }

    public WaypointCoords.Position position() {
        return new WaypointCoords.Position(this.x, this.y, this.z);
    }

    public static String cleanName(String string) {
        if (string == null) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        string.codePoints().filter(n -> !Character.isISOControl(n) && n != 167).forEach(n -> {
            if (stringBuilder.length() + Character.charCount(n) <= 32) {
                stringBuilder.appendCodePoint(n);
            }
        });
        return stringBuilder.toString().strip();
    }

    public static String dimensionLabel(String string) {
        return switch (string) {
            case OVERWORLD -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "The End";
            default -> {
                String var3_3 = string.substring(string.indexOf(58) + 1).replace('_', ' ');
                if (var3_3.isEmpty()) {
                    yield string;
                }
                yield var3_3.substring(0, 1).toUpperCase(Locale.ROOT) + var3_3.substring(1);
            }
        };
    }
}

