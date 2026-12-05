package com.blacklist.finding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bounded, short-lived evidence from sound packets; not proof of a farm. */
public final class SoundClusters {
    public static final long WINDOW_MS = 30_000;
    private static final int LIMIT = 1024;
    private final ArrayDeque<Sample> samples = new ArrayDeque<>();
    public record Sample(String id, double x, double y, double z, long time) {}
    public record Candidate(double x, double y, double z, int count, int kinds, long durationMs) {}
    private record Cell(int x, int y, int z) {}
    public void clear() { samples.clear(); }
    public void add(String id, double x, double y, double z, long time) {
        if (kind(id) == 0 || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return;
        expire(time);
        if (samples.size() == LIMIT) samples.removeFirst();
        samples.addLast(new Sample(id, x, y, z, time));
    }
    public void expire(long time) { samples.removeIf(s -> time < s.time() || time - s.time() > WINDOW_MS); }
    public List<Sample> recent(long time) { expire(time); return List.copyOf(samples); }
    public List<Candidate> candidates(long time) {
        expire(time);
        Map<Cell, List<Sample>> cells = new LinkedHashMap<>();
        for (Sample s : samples) {
            Cell cell = new Cell((int)Math.floor(s.x() / 16), (int)Math.floor(s.y() / 16), (int)Math.floor(s.z() / 16));
            cells.computeIfAbsent(cell, ignored -> new ArrayList<>()).add(s);
        }
        ArrayList<Candidate> result = new ArrayList<>();
        for (List<Sample> group : cells.values()) {
            int kinds = 0; double x = 0, y = 0, z = 0;
            long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
            for (Sample s : group) { kinds |= kind(s.id()); x += s.x(); y += s.y(); z += s.z(); min = Math.min(min, s.time()); max = Math.max(max, s.time()); }
            int variety = Integer.bitCount(kinds), count = group.size();
            if (max - min >= 3000 && (count >= 12 || count >= 6 && variety >= 2))
                result.add(new Candidate(x / count, y / count, z / count, count, variety, max - min));
        }
        return List.copyOf(result);
    }
    private static int kind(String id) {
        if (id == null) return 0;
        if (id.contains("piston")) return 1;
        if (id.contains("water") || id.contains("splash") || id.contains("bubble")) return 2;
        if (id.contains("item.pickup") || id.contains("item.plop")) return 4;
        return 0;
    }
}
