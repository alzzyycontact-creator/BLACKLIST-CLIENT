package com.blacklist.gui;

import java.util.ArrayList;
import java.util.List;

/** Shared bounded geometry for Nocturne's cross and the unpaged Wyvern-style panels. */
public final class ImportedMenuGeometry {
    private ImportedMenuGeometry() { }
    public record Cell(int x, int y, int width, int height) { }

    public static List<Cell> panels(int width, int height, int count) {
        if (count <= 0 || width < 1 || height < 1) return List.of();
        int gap = width < 400 ? 3 : 8;
        int columns = Math.min(count, Math.max(1, (width + gap) / ((width < 400 ? 88 : 118) + gap)));
        int rows = (count + columns - 1) / columns;
        columns = (count + rows - 1) / rows;
        int w = Math.max(1, (width - (columns - 1) * gap) / columns);
        int h = Math.max(1, (height - (rows - 1) * gap) / rows);
        List<Cell> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) result.add(new Cell((i % columns) * (w + gap), (i / columns) * (h + gap), w, h));
        return List.copyOf(result);
    }

    /** Rounded category cards: every real category is reachable from the home screen. */
    public static List<Cell> categoryOrbit(int width, int height, int count) {
        if (count <= 0 || width < 1 || height < 1) return List.of();
        int gap = Math.min(12, Math.min(width, height) / 16);
        int columns = Math.min(count, Math.max(1, (int)Math.ceil(Math.sqrt(count * (double)width / Math.max(1, height) * .65))));
        int rows = (count + columns - 1) / columns;
        int w = Math.min(150, Math.max(1, (width - (columns - 1) * gap) / columns));
        int h = Math.min(100, Math.max(1, (height - (rows - 1) * gap) / rows));
        int y0 = (height - rows * h - (rows - 1) * gap) / 2;
        List<Cell> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int row = i / columns;
            int inRow = Math.min(columns, count - row * columns);
            int x0 = (width - inRow * w - (inRow - 1) * gap) / 2;
            result.add(new Cell(x0 + (i % columns) * (w + gap), y0 + row * (h + gap), w, h));
        }
        return List.copyOf(result);
    }

    public static List<Cell> cross(int width, int height) {
        if (width < 2 || height < 2) return List.of();
        int size = Math.min(width, height);
        int gap = Math.min(10, size / 20);
        int tile = (size - gap) / 2;
        int x = (width - size) / 2, y = (height - size) / 2;
        return List.of(new Cell(x, y, tile, tile), new Cell(x + tile + gap, y, tile, tile),
                new Cell(x, y + tile + gap, tile, tile), new Cell(x + tile + gap, y + tile + gap, tile, tile));
    }
}
