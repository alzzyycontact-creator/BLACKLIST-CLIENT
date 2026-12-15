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

    /** Vamp's centre-and-category navigation expanded to all BlackList categories.
     * An elliptical ring leaves space for our logo. Small windows use a bounded grid.
     */
    public static List<Cell> categoryOrbit(int width, int height, int count) {
        if (count <= 0 || width < 1 || height < 1) return List.of();
        if (width >= 470 && height >= 230 && count >= 5 && count <= 16) {
            int w = Math.min(136, width / 5), h = Math.min(82, height / 4);
            for (int attempt = 0; attempt < 18; attempt++, w -= 3, h -= 2) {
                double rx = (width - w - 4) / 2.0, ry = (height - h - 4) / 2.0;
                List<Cell> ring = new ArrayList<>(count);
                boolean valid = true;
                for (int i = 0; i < count; i++) {
                    double angle = -Math.PI / 2 + i * Math.PI * 2 / count;
                    Cell cell = new Cell((int)Math.round(width / 2.0 + Math.cos(angle) * rx - w / 2.0),
                            (int)Math.round(height / 2.0 + Math.sin(angle) * ry - h / 2.0), w, h);
                    for (Cell other : ring) {
                        if (cell.x < other.x + other.width + 5 && cell.x + cell.width + 5 > other.x
                                && cell.y < other.y + other.height + 5 && cell.y + cell.height + 5 > other.y) valid = false;
                    }
                    ring.add(cell);
                }
                if (valid && w >= 68 && h >= 40) return List.copyOf(ring);
            }
        }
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

    public static boolean hasOrbitCentre(int width, int height, List<Cell> cells) {
        if (width < 470 || height < 230 || cells.size() < 5) return false;
        int half = 30;
        for (Cell cell : cells) {
            if (cell.x < width / 2 + half && cell.x + cell.width > width / 2 - half
                    && cell.y < height / 2 + half && cell.y + cell.height > height / 2 - half) return false;
        }
        return true;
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
