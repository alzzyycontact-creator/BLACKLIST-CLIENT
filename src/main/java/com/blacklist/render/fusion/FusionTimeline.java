package com.blacklist.render.fusion;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;

/** Pure, bounded transient history; time is supplied by Blacklist's pause-aware visual clock. */
public final class FusionTimeline {
    public record Mark(double x, double y, double z, double born) { }
    private final ArrayDeque<Mark> cubes = new ArrayDeque<>();
    private final ArrayDeque<Mark> rings = new ArrayDeque<>();
    private final Collection<Mark> cubeView = Collections.unmodifiableCollection(cubes);
    private final Collection<Mark> ringView = Collections.unmodifiableCollection(rings);
    private Mark previous;
    private boolean grounded;

    public void tick(double x, double y, double z, double now, boolean onGround,
            boolean trail, boolean jump, int maximumCubes, double lifetime) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Double.isFinite(now)) { clear(); return; }
        if (previous != null) {
            double dx = x - previous.x(), dy = y - previous.y(), dz = z - previous.z();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance > 64 * 64 || now < previous.born()) clear();
            else {
                if (trail && distance >= .0256) cubes.addLast(new Mark(x, y + .15, z, now));
                if (jump && grounded && !onGround) rings.addLast(new Mark(x, y + .02, z, now));
            }
        }
        if (!trail) cubes.clear();
        if (!jump) rings.clear();
        trim(cubes, Math.max(0, Math.min(96, maximumCubes)), now, Math.max(.1, lifetime));
        trim(rings, 8, now, 1.85);
        previous = new Mark(x, y, z, now);
        grounded = onGround;
    }

    private static void trim(ArrayDeque<Mark> marks, int max, double now, double life) {
        while (!marks.isEmpty() && (marks.size() > max || now - marks.peekFirst().born() >= life)) marks.removeFirst();
    }
    public Collection<Mark> cubes() { return cubeView; }
    public Collection<Mark> rings() { return ringView; }
    public void clear() { cubes.clear(); rings.clear(); previous = null; grounded = false; }
    public static int snap(double coordinate, int cell) { return (int)Math.floor(coordinate / Math.max(1, cell)) * Math.max(1, cell); }
    public static double fade(double age, double life) {
        if (!Double.isFinite(age) || !Double.isFinite(life) || life <= 0) return 0;
        double t = Math.max(0, Math.min(1, age / life));
        return (1 - t) * (1 - t);
    }
}
