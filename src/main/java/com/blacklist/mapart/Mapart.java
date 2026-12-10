/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.mapart;

import com.blacklist.mapart.MapartImage;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;

public record Mapart(int mapId, String image, String fit, boolean visible) {
    public static final int MAX_PATH = 1024;

    public Mapart {
        if (mapId < 0) {
            throw new IllegalArgumentException("Map IDs are 0 or more");
        }
        if (image == null || image.isBlank() || image.length() > 1024 || image.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Choose an image file");
        }
        fit = MapartImage.Fit.of((String)fit).label;
    }

    public Mapart withVisible(boolean bl) {
        return new Mapart(this.mapId, this.image, this.fit, bl);
    }

    public String fileName() {
        try {
            Path path = Path.of(this.image, new String[0]).getFileName();
            return path == null ? this.image : path.toString();
        }
        catch (InvalidPathException invalidPathException) {
            return this.image;
        }
    }

    public static int parseId(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.strip().toLowerCase(Locale.ROOT);
        if (string2.startsWith("#")) {
            string2 = string2.substring(1);
        }
        if (string2.startsWith("map_")) {
            string2 = string2.substring(4);
        }
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Type a map ID, or hold or look at the map");
        }
        try {
            int n = Integer.parseInt(string2);
            if (n < 0) {
                throw new NumberFormatException();
            }
            return n;
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalArgumentException("Map IDs are whole numbers such as 42");
        }
    }
}

