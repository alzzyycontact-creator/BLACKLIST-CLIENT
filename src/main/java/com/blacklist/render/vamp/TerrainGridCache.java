package com.blacklist.render.vamp;

/** Render-thread cache for a terrain-following grid. Never retains a world after clear(). */
public final class TerrainGridCache {
    @FunctionalInterface public interface HeightReader { double height(int x, int y, int z); }
    private Object world;
    private int x, y, z, size;
    private long refreshed;
    private double[][] vertices;
    private final double[] columns = new double[50 * 50];
    private long rebuilds, queries;

    public double[][] get(Object world, int x, int y, int z, int size, long now, HeightReader reader, boolean uncached) {
        if (size < 2 || size > 50) throw new IllegalArgumentException("Grid size must be 2..50");
        if (!uncached && vertices != null && this.world == world && this.x == x && this.y == y
                && this.z == z && this.size == size && now >= refreshed && now - refreshed < 100_000_000L) return vertices;
        this.world = world; this.x = x; this.y = y; this.z = z; this.size = size; refreshed = now;
        if (vertices == null || vertices.length != size) vertices = new double[size][size];
        for (int i = 0; i < size; i++) for (int j = 0; j < size; j++) {
            columns[i * size + j] = reader.height(x + i, y, z + j); queries++;
        }
        for (int i = 1; i < size; i++) for (int j = 1; j < size; j++) {
            double max = Double.NaN;
            for (int dx = -1; dx <= 0; dx++) for (int dz = -1; dz <= 0; dz++) {
                double value = columns[(i + dx) * size + j + dz];
                if (!Double.isNaN(value) && (Double.isNaN(max) || value > max)) max = value;
            }
            vertices[i][j] = max;
        }
        rebuilds++;
        return vertices;
    }
    public long queries() { return queries; }
    public long rebuilds() { return rebuilds; }
    public void clear() { world = null; vertices = null; refreshed = 0; }
}
