package com.blacklist.basefinding;

import net.minecraft.client.gui.DrawContext;

/**
 * Screen-space drawing the ported finders call into.
 *
 * <p>Same name and shape as the original so the ported modules did not have to change; the
 * inside is written against this client's draw context. Everything here lands on the HUD
 * pass, which is why the coordinates are doubled-precision screen points rather than blocks.
 */
public final class Gfx {
    private Gfx() {
    }

    /** A hollow rectangle of the given thickness. */
    public static void outline(DrawContext context, int x1, int y1, int x2, int y2, int thickness,
            int colour) {
        if (x2 < x1) {
            int swap = x1;
            x1 = x2;
            x2 = swap;
        }
        if (y2 < y1) {
            int swap = y1;
            y1 = y2;
            y2 = swap;
        }
        context.fill(x1, y1, x2, y1 + thickness, colour);
        context.fill(x1, y2 - thickness, x2, y2, colour);
        context.fill(x1, y1, x1 + thickness, y2, colour);
        context.fill(x2 - thickness, y1, x2, y2, colour);
    }

    /**
     * A rectangle given as {@code {x1, y1, x2, y2}}.
     *
     * <p>The array form is kept because several callers build the four edges separately and
     * pass them as one value.
     */
    public static void box(DrawContext context, double[] rect, int thickness, int line, int fill) {
        if (fill >>> 24 != 0) {
            context.fill((int) rect[0], (int) rect[1], (int) rect[2], (int) rect[3], fill);
        }
        if (line >>> 24 != 0) {
            outline(context, (int) rect[0], (int) rect[1], (int) rect[2], (int) rect[3],
                    thickness, line);
        }
    }

    /**
     * A filled polygon from two coordinate arrays.
     *
     * <p>Filled as horizontal spans between the polygon's edges at each row: a scanline fill.
     * That is what the original did, and it is the cheapest way to fill a shape through this
     * client's rectangle-only drawing call.
     */
    public static void fillPolygon(DrawContext context, double[] xs, double[] ys, int n,
            int colour) {
        if (n < 3) {
            return;
        }
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            minY = Math.min(minY, ys[i]);
            maxY = Math.max(maxY, ys[i]);
        }
        int from = (int) Math.floor(minY);
        int to = (int) Math.ceil(maxY);
        double[] crossings = new double[n];
        for (int y = from; y < to; y++) {
            double centre = y + 0.5;
            int found = 0;
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                double ay = ys[i];
                double by = ys[j];
                if (ay <= centre && by > centre || by <= centre && ay > centre) {
                    double t = (centre - ay) / (by - ay);
                    crossings[found++] = xs[i] + t * (xs[j] - xs[i]);
                }
            }
            if (found < 2) {
                continue;
            }
            java.util.Arrays.sort(crossings, 0, found);
            for (int k = 0; k + 1 < found; k += 2) {
                int xa = (int) Math.floor(crossings[k]);
                int xb = (int) Math.ceil(crossings[k + 1]);
                if (xb > xa) {
                    context.fill(xa, y, xb, y + 1, colour);
                }
            }
        }
    }

    /** Called once per frame by the original; kept so the call sites stay valid. */
    public static void beginFrame() {
    }

    /** A line of the given thickness between two screen points. */
    public static void line(DrawContext context, double x1, double y1, double x2, double y2,
            int thickness, int colour) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        int steps = (int) Math.min(1024.0, Math.max(Math.abs(dx), Math.abs(dy)));
        if (steps < 1) {
            return;
        }
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            int px = (int) (x1 + dx * t);
            int py = (int) (y1 + dy * t);
            context.fill(px, py, px + thickness, py + thickness, colour);
        }
    }

    /** A projected cube: the eight corners projected, then the visible edges drawn. */
    public static void cube(DrawContext context, double x1, double y1, double z1, double x2,
            double y2, double z2, int thickness, int line, int fill) {
        cube(context, x1, y1, z1, x2, y2, z2, thickness, line, fill, false);
    }

    /**
     * A projected cube with an optional glow.
     *
     * <p>The glow is drawn as a wider, fainter copy of the edges underneath the sharp one
     * rather than as a blur, because this client's drawing calls have no blur.
     */
    public static void cube(DrawContext context, double x1, double y1, double z1, double x2,
            double y2, double z2, int thickness, int line, int fill, boolean glow) {
        double[][] corners = {
            {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}, {x1, y1, z2},
            {x1, y2, z1}, {x2, y2, z1}, {x2, y2, z2}, {x1, y2, z2},
        };
        double[] point = new double[2];
        double[][] screen = new double[8][2];
        int visible = 0;
        for (int i = 0; i < 8; i++) {
            if (Projector.project(corners[i][0], corners[i][1], corners[i][2], point)) {
                screen[i][0] = point[0];
                screen[i][1] = point[1];
                visible++;
            } else {
                screen[i][0] = Double.NaN;
            }
        }
        if (visible == 0) {
            return;
        }
        // Four bottom, four top, four vertical.
        int[][] edges = {
            {0, 1}, {1, 2}, {2, 3}, {3, 0},
            {4, 5}, {5, 6}, {6, 7}, {7, 4},
            {0, 4}, {1, 5}, {2, 6}, {3, 7},
        };
        if (glow) {
            int faint = (Math.min(255, line >>> 24) / 3) << 24 | (line & 0x00FFFFFF);
            for (int[] edge : edges) {
                if (Double.isNaN(screen[edge[0]][0]) || Double.isNaN(screen[edge[1]][0])) {
                    continue;
                }
                line(context, screen[edge[0]][0], screen[edge[0]][1], screen[edge[1]][0],
                        screen[edge[1]][1], thickness + 2, faint);
            }
        }
        if (line >>> 24 != 0) {
            for (int[] edge : edges) {
                if (Double.isNaN(screen[edge[0]][0]) || Double.isNaN(screen[edge[1]][0])) {
                    continue;
                }
                line(context, screen[edge[0]][0], screen[edge[0]][1], screen[edge[1]][0],
                        screen[edge[1]][1], thickness, line);
            }
        }
        if (fill >>> 24 != 0) {
            // Both faces: a cube seen from one side still needs the far face shaded, or the
            // middle looks hollow when the near face is the one being looked at.
            fillQuad(context, screen, 0, 1, 2, 3, fill);
            fillQuad(context, screen, 4, 5, 6, 7, fill);
        }
    }

    private static void fillQuad(DrawContext context, double[][] screen, int a, int b, int c,
            int d, int colour) {
        if (Double.isNaN(screen[a][0]) || Double.isNaN(screen[b][0])
                || Double.isNaN(screen[c][0]) || Double.isNaN(screen[d][0])) {
            return;
        }
        fillPolygon(context,
                new double[] {screen[a][0], screen[b][0], screen[c][0], screen[d][0]},
                new double[] {screen[a][1], screen[b][1], screen[c][1], screen[d][1]},
                4, colour);
    }
}
