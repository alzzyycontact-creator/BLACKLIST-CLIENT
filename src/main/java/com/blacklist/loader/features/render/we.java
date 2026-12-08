package com.blacklist.loader.features.render;

import com.blacklist.render.BrandMark;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

/** Blacklist logo outline and the six strokes used by the KillFX body rig. */
public final class we {
    public static final List<gz.r> i = outline();
    public static final List<gz.r> BODY = BrandMark.BODY_STROKES.stream().map(we::line).toList();

    private static List<gz.r> outline() {
        ArrayList<gz.r> lines = new ArrayList<>();
        for (List<BrandMark.Point> path : BrandMark.PATHS) {
            for (int n = 1; n < path.size(); n++) lines.add(line(new BrandMark.Segment(path.get(n - 1), path.get(n))));
        }
        return List.copyOf(lines);
    }
    private static gz.r line(BrandMark.Segment line) {
        return new gz.r(point(line.from()), point(line.to()), 0.5);
    }
    private static Vec3d point(BrandMark.Point p) { return new Vec3d(p.x(), 0.0, p.y()); }
    public static double g(double origin, double coordinate, double scale) { return origin + coordinate * scale; }
    private we() {}
}
