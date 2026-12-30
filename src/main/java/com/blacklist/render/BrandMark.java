package com.blacklist.render;

import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;


/** Line paths traced from the supplied BL mark, in the coordinate system of its 512px asset. */
public final class BrandMark {
    private BrandMark() {}

    public record Point(double x, double y) {}
    public record Segment(Point from, Point to) {}

    // The outline of B, its two counters, and the outline of L. Keeping the
    // distinct paths avoids accidentally connecting letters or closing counters.
    public static final List<List<Point>> PATHS = List.of(
        path(72,161, 278,161, 303,196, 282,226, 259,248, 282,281, 262,322, 214,351, 8,351, 31,324, 96,195, 72,161),
        path(158,201, 233,201, 239,209, 226,230, 216,236, 141,236, 158,201),
        path(126,271, 205,271, 214,281, 204,299, 195,306, 108,306, 126,271),
        path(301,161, 399,161, 334,303, 507,303, 461,351, 253,351, 289,313, 299,282, 289,264, 319,196, 301,161)
    );

    /** Six principal strokes used to arrange the victim's six model pieces. */
    public static final List<Segment> BODY_STROKES = List.of(
        segment(85,161, 270,161), segment(95,199, 18,347),
        segment(29,350, 211,350), segment(130,257, 260,257),
        segment(349,168, 280,344), segment(282,350, 455,350)
    );

    private static List<Point> path(double... coordinates) {
        java.util.ArrayList<Point> points = new java.util.ArrayList<>();
        for (int i = 0; i < coordinates.length; i += 2) points.add(point(coordinates[i], coordinates[i + 1]));
        return List.copyOf(points);
    }
    private static Segment segment(double x1, double y1, double x2, double y2) {
        return new Segment(point(x1, y1), point(x2, y2));
    }
    private static Point point(double x, double y) { return new Point((x - 256) / 256, (y - 256) / 256); }
    public static final Identifier ID = Identifier.of("blacklist-client", "textures/gui/brand-mark.png");
    public static final int WIDTH = 506, HEIGHT = 196;

    public static void draw(DrawContext ctx, int x, int y, int width, int color) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, ID, x, y, 0, 0,
                width, Math.max(1, Math.round(width * HEIGHT / (float)WIDTH)), WIDTH, HEIGHT, WIDTH, HEIGHT, color);
    }

    /** One procedural backdrop shared by the home screen. No photo or theme carousel. */
    public static void backdrop(DrawContext ctx, int width, int height) {
        ctx.fill(0, 0, width, height, 0xFF0B0B13);
        ctx.fillGradient(width / 3, 0, width, height, 0xFF211431, 0xFF0B0B13);
        for (int x = 30; x < width; x += 60) ctx.fill(x, 0, x + 1, height, 0x151E1A2F);
    }
}
