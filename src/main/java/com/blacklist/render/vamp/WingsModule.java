package com.blacklist.render.vamp;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

/**
 * Wings on the player's back, in three styles:
 *  Angel  - a tall raised wing of six rows of round-tipped feathers, crisp rims and soft shadowing between rows
 *  Demon  - a raised bat wing: curved finger bones, deep scalloped membrane, veins and glowing trailing edges
 *  Energy - rays of light along the feather lines with pulses travelling outward
 * The wings beat with a smooth sweep + lift motion and fold back as "Spread" goes down.
 */
final class WingsModule extends VisualModule {
    /** One feather in wing space: root (x outward, y up), angle in degrees from "outward", length, width, layer. */
    private record Feather(double rx, double ry, double ang, double len, double wid, int layer) {}

    // the wing's arm in wing space (shoulder at 0,0); must be set before FEATHERS is built
    private static final double[] SHOULDER = {0, 0}, ELBOW = {0.42, 0.30}, WRIST = {0.86, 0.43}, TIP = {1.24, 0.31};

    private static final List<Feather> FEATHERS = buildFeathers();

    // angel wing arm: rises from the shoulder to a high wrist, then the hand reaches outward
    private static final double[] A_SH = {0, 0}, A_EL = {0.3, 0.34}, A_WR = {0.68, 0.6}, A_TIP = {1.06, 0.5};
    private static final List<Feather> ANGEL = buildAngel();

    // demon wing arm and fingers (angle in degrees from the wrist, length, bend)
    private static final double[] D_SH = {0, 0}, D_EL = {0.27, 0.38}, D_WR = {0.6, 0.74};
    private static final double[][] D_FINGERS = {{22, 0.98, 0.05}, {-12, 1.1, 0.07}, {-44, 1.06, 0.08}, {-74, 0.96, 0.07}, {-100, 0.86, 0.05}};
    private static final double[] D_BODY = {0.06, -0.62};

    WingsModule() {
        super("Wings", "Angel, demon or energy wings on your back.");
        bool("Self", true);
        bool("Others", true);
        mode("Style", 0, "Angel", "Demon", "Energy");
        num("Size", 1.0, 0.4, 2.0, 0.05);
        num("Spread", 0.75, 0.0, 1.0, 0.05);
        num("Flap Speed", 1.0, 0.0, 3.0, 0.1);
        num("Flap Amount", 0.5, 0.0, 1.0, 0.05);
        num("Opacity", 0.95, 0.2, 1.0, 0.05);
        num("Glow", 0.8, 0.0, 2.0, 0.05);
        bool("Shimmer", true);
        color(200, 220, 255);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        boolean firstPerson = mc.options.getPerspective().isFirstPerson();
        Modules.eachPlayer(level, me, pt, b("Self"), b("Others"), (p, fx, fy, fz) -> {
            if (!Modules.preview && !ExpandedVisuals.allowWings(p,me)) return;
            if (p == me && firstPerson && !Modules.preview) return; // they would be right behind the camera
            double yaw = Math.toRadians(Modules.bodyYaw(p, pt));
            double crouch = p.isInSneakingPose() ? -0.3 : 0;
            drawPair(fx, fy + crouch, fz, yaw, t + p.getId() * 0.37);
        });
    }

    void previewPair(double t) { drawPair(0,0,0,0,t); }

    private void drawPair(double fx, double fy, double fz, double yaw, double t) {
        double S = 1.0 * v("Size");
        double spread = v("Spread"), amount = v("Flap Amount");
        double beat = Math.sin(t * v("Flap Speed") * 2.6);
        // sweep back (0 = straight out to the side) and lift (positive raises the wing)
        double sweep = (1.05 - 0.85 * spread) + 0.28 * amount * beat;
        double lift = 0.12 + 0.38 * amount * beat;

        // body frame: forward (where the player faces), right, up
        double fwx = -Math.sin(yaw), fwz = Math.cos(yaw);
        double rix = -Math.cos(yaw), riz = -Math.sin(yaw);
        double bx = fx - fwx * 0.13, by = fy + 1.34, bz = fz - fwz * 0.13; // just behind the back (the body is 0.125 deep each way)

        for (int side = -1; side <= 1; side += 2) {
            // outward direction swept backward, then lifted toward up
            double ox = rix * side * Math.cos(sweep) - fwx * Math.sin(sweep);
            double oz = riz * side * Math.cos(sweep) - fwz * Math.sin(sweep);
            double cl = Math.cos(lift), sl = Math.sin(lift);
            Frame f = new Frame(
                bx + rix * side * 0.1, by, bz + riz * side * 0.1,
                ox * cl, sl, oz * cl,          // wing x axis
                -ox * sl, cl, -oz * sl,        // wing y axis
                S
            );
            switch (m("Style")) {
                case 1 -> demon(f, t);
                case 2 -> energy(f, t);
                default -> angel(f, t);
            }
        }
    }

    /** Maps wing-space (x outward, y up) to world space. */
    private record Frame(double ox, double oy, double oz, double xx, double xy, double xz, double yx, double yy, double yz, double s) {
        double[] at(double x, double y) {
            return new double[]{ox + (xx * x + yx * y) * s, oy + (xy * x + yy * y) * s, oz + (xz * x + yz * y) * s};
        }
    }

    // ------------------------------------------------------------------ angel

    private void angel(Frame f, double t) {
        double op = v("Opacity"), glow = v("Glow");
        boolean shimmer = b("Shimmer");
        int theme = rgb(0);
        // a soft aura behind the whole wing
        if (glow > 0) {
            double[] c = f.at(0.55, 0.05);
            Fx.firefly(c[0], c[1], c[2], 0.55 * f.s(), theme, glow * 0.7, 0.16 * glow);
        }
        for (int layer = 0; layer <= 5; layer++) {
            for (Feather fe : ANGEL) {
                if (fe.layer() != layer) continue;
                double along = fe.rx() / A_TIP[0];
                double sh = shimmer ? Math.pow(Math.max(0, Math.sin(t * 1.8 - along * 3.2 - fe.ry() * 1.5)), 6) : 0;
                // flight feathers carry the most colour at their tips, coverts stay whiter
                double tint = layer <= 2 ? 0.55 : 0.3 - layer * 0.03;
                int tip = Gfx.mix(Gfx.mix(0xFFFFFF, theme, tint), 0xFFFFFF, 0.5 * sh);
                int root = Gfx.mix(0xFFFFFF, theme, 0.12);
                roundFeather(f, fe, root, tip, op, layer);
            }
        }
        // leading edge
        double[][] pts = {A_SH, A_EL, A_WR, A_TIP};
        for (int i = 0; i < 3; i++) {
            double[] a = f.at(pts[i][0], pts[i][1] + 0.02), b = f.at(pts[i + 1][0], pts[i + 1][1] + 0.02);
            Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], 0.022 * f.s() * (1.2 - i * 0.3), 0xFFFFFF, op * 0.9, op * (i == 2 ? 0.3 : 0.9));
        }
    }

    /**
     * An angel feather: narrow root, broad body, round tip. Shaded darker toward the root (where the row above
     * covers it), with a thin bright rim along its outer edge and a shaft down the middle.
     */
    private static void roundFeather(Frame f, Feather fe, int rootCol, int tipCol, double alpha, int layer) {
        double a = Math.toRadians(fe.ang());
        double dx = Math.cos(a), dy = Math.sin(a), nx = -dy, ny = dx;
        double L = fe.len(), W = fe.wid();
        double[] st = {0.0, 0.12, 0.35, 0.6, 0.8, 0.92, 1.0};
        double[] wd = {0.18, 0.36, 0.5, 0.5, 0.42, 0.28, 0.0};
        double depth = 0.62 + layer * 0.05;
        double[][] left = new double[st.length][], right = new double[st.length][];
        int[] cols = new int[st.length];
        for (int k = 0; k < st.length; k++) {
            double cx = fe.rx() + dx * L * st[k], cy = fe.ry() + dy * L * st[k];
            left[k] = f.at(cx + nx * W * wd[k], cy + ny * W * wd[k]);
            right[k] = f.at(cx - nx * W * wd[k], cy - ny * W * wd[k]);
            double shade = depth + (1 - depth) * Math.min(1, st[k] * 1.6);
            cols[k] = Gfx.argb(Gfx.mix(0x000000, Gfx.mix(rootCol, tipCol, st[k]), shade), alpha);
        }
        for (int k = 0; k < st.length - 1; k++) {
            Gfx.quad(left[k][0], left[k][1], left[k][2], cols[k], left[k + 1][0], left[k + 1][1], left[k + 1][2], cols[k + 1],
                    right[k + 1][0], right[k + 1][1], right[k + 1][2], cols[k + 1], right[k][0], right[k][1], right[k][2], cols[k]);
        }
        double rim = 0.0045 * f.s();
        for (int k = 1; k < st.length - 1; k++) {
            Gfx.line(left[k][0], left[k][1], left[k][2], left[k + 1][0], left[k + 1][1], left[k + 1][2], rim, 0xFFFFFF, alpha * 0.55, alpha * 0.55);
        }
        double[] s0 = f.at(fe.rx(), fe.ry()), s1 = f.at(fe.rx() + dx * L * 0.85, fe.ry() + dy * L * 0.85);
        Gfx.line(s0[0], s0[1], s0[2], s1[0], s1[1], s1[2], 0.004 * f.s(), Gfx.mix(rootCol, 0xFFFFFF, 0.6), alpha * 0.6, 0);
    }

    private static List<Feather> buildAngel() {
        List<Feather> out = new ArrayList<>();
        // layer 0 primaries: from the wrist out to the tip, fanning from down to down-outward
        for (int i = 0; i < 11; i++) {
            double s = i / 10.0;
            double len = 0.92 + 0.22 * Math.sin(Math.PI * Math.min(1, s * 1.15));
            out.add(new Feather(lerp(A_WR[0], A_TIP[0], s), lerp(A_WR[1], A_TIP[1], s), lerp(-84, -28, s), len, 0.19, 0));
        }
        // layer 1 secondaries: along the forearm, hanging straight down
        for (int i = 0; i < 10; i++) {
            double s = i / 9.0;
            out.add(new Feather(lerp(A_EL[0], A_WR[0], s), lerp(A_EL[1], A_WR[1], s), lerp(-97, -86, s), lerp(0.98, 1.0, s), 0.19, 1));
        }
        // layer 2 tertials: close to the body, angled slightly inward
        for (int i = 0; i < 6; i++) {
            double s = i / 5.0;
            out.add(new Feather(lerp(0.03, A_EL[0], s), lerp(0.02, A_EL[1], s), lerp(-112, -98, s), lerp(0.74, 0.92, s), 0.18, 2));
        }
        // layers 3-5: greater, median and lesser coverts, each row shorter and closer to the leading edge
        double[][] rows = {{0.5, 0.15, -0.07, 16}, {0.32, 0.12, -0.03, 15}, {0.18, 0.09, 0.0, 13}};
        for (int r = 0; r < rows.length; r++) {
            int n = (int)rows[r][3];
            for (int i = 0; i < n; i++) {
                double s = i / (n - 1.0) * (0.95 - r * 0.06);
                double[] p = angelAlong(s);
                out.add(new Feather(p[0], p[1] + rows[r][2], lerp(-100, -40, s), rows[r][0] * lerp(0.9, 1.1, s), rows[r][1], 3 + r));
            }
        }
        return out;
    }

    private static double[] angelAlong(double s) {
        double[][] pts = {A_SH, A_EL, A_WR, A_TIP};
        double u = Math.max(0, Math.min(0.9999, s)) * 3;
        int i = (int) u;
        double k = u - i;
        return new double[]{lerp(pts[i][0], pts[i + 1][0], k), lerp(pts[i][1], pts[i + 1][1], k)};
    }

    /** A tapered feather: wide soft root, slight belly, pointed tip; light at the root, fading to the tip. */
    private static void feather(Frame f, Feather fe, int rootCol, int tipCol, double alpha) {
        double a = Math.toRadians(fe.ang());
        double dx = Math.cos(a), dy = Math.sin(a), nx = -dy, ny = dx;
        double L = fe.len(), W = fe.wid();
        double mx = fe.rx() + dx * L * 0.62, my = fe.ry() + dy * L * 0.62;
        double tx = fe.rx() + dx * L, ty = fe.ry() + dy * L;
        double[] r1 = f.at(fe.rx() + nx * W * 0.4, fe.ry() + ny * W * 0.4), r2 = f.at(fe.rx() - nx * W * 0.4, fe.ry() - ny * W * 0.4);
        double[] m1 = f.at(mx + nx * W * 0.55, my + ny * W * 0.55), m2 = f.at(mx - nx * W * 0.55, my - ny * W * 0.55);
        double[] t1 = f.at(tx + nx * W * 0.06, ty + ny * W * 0.06), t2 = f.at(tx - nx * W * 0.06, ty - ny * W * 0.06);
        int cr = Gfx.argb(rootCol, alpha * 0.95), cm = Gfx.argb(Gfx.mix(rootCol, tipCol, 0.55), alpha * 0.85), ct = Gfx.argb(tipCol, alpha * 0.45);
        Gfx.quad(r1[0], r1[1], r1[2], cr, m1[0], m1[1], m1[2], cm, m2[0], m2[1], m2[2], cm, r2[0], r2[1], r2[2], cr);
        Gfx.quad(m1[0], m1[1], m1[2], cm, t1[0], t1[1], t1[2], ct, t2[0], t2[1], t2[2], ct, m2[0], m2[1], m2[2], cm);
        // shaft: a thin brighter line down the middle
        double[] s0 = f.at(fe.rx(), fe.ry()), s1 = f.at(mx + dx * L * 0.2, my + dy * L * 0.2);
        Gfx.line(s0[0], s0[1], s0[2], s1[0], s1[1], s1[2], 0.006 * f.s(), Gfx.mix(rootCol, 0xFFFFFF, 0.5), alpha * 0.5, 0);
    }

    private static void arm(Frame f, int col, double hw, double alpha) {
        double[][] pts = {SHOULDER, ELBOW, WRIST, TIP};
        for (int i = 0; i < 3; i++) {
            double[] a = f.at(pts[i][0], pts[i][1]), b = f.at(pts[i + 1][0], pts[i + 1][1]);
            double w = hw * f.s() * (1.4 - i * 0.35);
            Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], w, col, alpha, alpha * (i == 2 ? 0.2 : 1));
        }
    }

    private static List<Feather> buildFeathers() {
        List<Feather> out = new ArrayList<>();
        // primaries: from the wrist out to the tip, fanning from down-outward to outward
        for (int i = 0; i < 10; i++) {
            double s = i / 9.0;
            double rx = lerp(WRIST[0], TIP[0], s), ry = lerp(WRIST[1], TIP[1], s);
            double ang = lerp(-62, -12, s);
            double len = 0.78 + 0.32 * Math.sin(Math.PI * Math.min(1, s * 1.25));
            out.add(new Feather(rx, ry, ang, len, 0.15, 0));
        }
        // secondaries: along the forearm, hanging down
        for (int i = 0; i < 9; i++) {
            double s = i / 8.0;
            out.add(new Feather(lerp(ELBOW[0], WRIST[0], s), lerp(ELBOW[1], WRIST[1], s), lerp(-88, -68, s), 0.74, 0.15, 0));
        }
        // tertials: near the body, slightly inward
        for (int i = 0; i < 5; i++) {
            double s = i / 4.0;
            out.add(new Feather(lerp(0.04, ELBOW[0], s), lerp(0.02, ELBOW[1], s), lerp(-104, -90, s), lerp(0.6, 0.7, s), 0.15, 0));
        }
        // greater coverts: shorter row on top of the flight feathers
        for (int i = 0; i < 14; i++) {
            double s = i / 13.0;
            double[] p = along(s);
            out.add(new Feather(p[0], p[1] - 0.04, lerp(-92, -28, s), lerp(0.36, 0.42, s), 0.12, 1));
        }
        // lesser coverts: small feathers right under the leading edge
        for (int i = 0; i < 12; i++) {
            double s = i / 11.0 * 0.85;
            double[] p = along(s);
            out.add(new Feather(p[0], p[1] - 0.01, lerp(-80, -40, s), 0.2, 0.1, 2));
        }
        return out;
    }

    /** Point along the arm (0 = shoulder, 1 = tip). */
    private static double[] along(double s) {
        double[][] pts = {SHOULDER, ELBOW, WRIST, TIP};
        double u = Math.max(0, Math.min(0.9999, s)) * 3;
        int i = (int) u;
        double k = u - i;
        return new double[]{lerp(pts[i][0], pts[i + 1][0], k), lerp(pts[i][1], pts[i + 1][1], k)};
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    // ------------------------------------------------------------------ demon

    private void demon(Frame f, double t) {
        double op = v("Opacity"), glow = v("Glow");
        int theme = rgb(0);
        int dark = Gfx.mix(theme, 0x000000, 0.78);
        int mid = Gfx.mix(theme, 0x000000, 0.45);
        int edge = Gfx.mix(theme, 0xFFFFFF, 0.15);
        int bone = Gfx.mix(theme, 0x000000, 0.25);

        // fingers: bent polylines from the wrist
        int n = D_FINGERS.length;
        double[][][] fingers = new double[n][][];
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(D_FINGERS[i][0]), len = D_FINGERS[i][1], bend = D_FINGERS[i][2];
            double dx = Math.cos(a), dy = Math.sin(a);
            double[] m = {D_WR[0] + dx * len * 0.5 + dy * bend, D_WR[1] + dy * len * 0.5 - dx * bend};
            double[] tip = {D_WR[0] + dx * len, D_WR[1] + dy * len};
            fingers[i] = new double[][]{D_WR, m, tip};
        }

        // membrane panels between neighbouring fingers, with a deep scalloped trailing edge
        for (int i = 0; i < n; i++) {
            double[] a = fingers[i][2];
            double[] b = i + 1 < n ? fingers[i + 1][2] : D_BODY;
            membrane(f, D_WR, fingers[i][1], a, b, i + 1 < n ? fingers[i + 1][1] : D_EL, dark, mid, edge, op, glow, 0.3);
        }
        // inner panel from the arm down to the body
        membrane(f, D_EL, D_SH, D_SH, D_BODY, D_EL, dark, mid, edge, op, glow, 0.0);
        fan(f, D_EL, new double[][]{D_WR, fingers[n - 1][2], D_BODY}, dark, mid, op);

        // bones: arm, fingers and a claw at the thumb
        double[][] arm = {D_SH, D_EL, D_WR};
        for (int i = 0; i < 2; i++) {
            double[] p = f.at(arm[i][0], arm[i][1]), q = f.at(arm[i + 1][0], arm[i + 1][1]);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.04 * f.s() * (1.0 - i * 0.2), bone, op, op);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.012 * f.s(), edge, op * 0.6, op * 0.6);
        }
        for (double[][] fg : fingers) {
            for (int k = 0; k < 2; k++) {
                double[] p = f.at(fg[k][0], fg[k][1]), q = f.at(fg[k + 1][0], fg[k + 1][1]);
                double w = 0.024 * f.s() * (1.0 - k * 0.45);
                Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], w, bone, op, op);
                Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], w * 0.35, edge, op * 0.55, op * 0.3);
            }
        }
        double[] w0 = f.at(D_WR[0], D_WR[1]), w1 = f.at(D_WR[0] + 0.02, D_WR[1] + 0.16), w2 = f.at(D_WR[0] + 0.09, D_WR[1] + 0.2);
        Gfx.line(w0[0], w0[1], w0[2], w1[0], w1[1], w1[2], 0.022 * f.s(), bone, op, op);
        Gfx.line(w1[0], w1[1], w1[2], w2[0], w2[1], w2[2], 0.014 * f.s(), edge, op, op * 0.2);
        if (glow > 0) {
            Fx.firefly(w0[0], w0[1], w0[2], 0.05 * f.s(), theme, glow, 0.5 * op);
        }
    }

    /**
     * Membrane between the finger ending at a (via its bend am) and the next finger ending at b (via bm), fanned
     * from the wrist w. The trailing edge from a to b curves deeply in toward the wrist.
     */
    private static void membrane(Frame f, double[] w, double[] am, double[] a, double[] b, double[] bm,
                                 int dark, int mid, int edge, double op, double glow, double depth) {
        final int seg = 10;
        double[][] curve = new double[seg + 1][];
        for (int k = 0; k <= seg; k++) {
            double u = k / (double) seg;
            double bow = Math.sin(Math.PI * u) * (depth > 0 ? depth : 0.18);
            double x = lerp(a[0], b[0], u), y = lerp(a[1], b[1], u);
            curve[k] = new double[]{lerp(x, w[0], bow), lerp(y, w[1], bow)};
        }
        double[] W = f.at(w[0], w[1]);
        int cw = Gfx.argb(dark, op * 0.96);
        for (int k = 0; k < seg; k++) {
            double[] p = f.at(curve[k][0], curve[k][1]), q = f.at(curve[k + 1][0], curve[k + 1][1]);
            int cp = Gfx.argb(mid, op * 0.9), cq = Gfx.argb(mid, op * 0.9);
            Gfx.quad(W[0], W[1], W[2], cw, p[0], p[1], p[2], cp, q[0], q[1], q[2], cq, W[0], W[1], W[2], cw);
        }
        // also cover the area between the bent fingers and the straight fan
        fan(f, w, new double[][]{am, a}, dark, mid, op);
        fan(f, w, new double[][]{b, bm}, dark, mid, op);
        // veins and the glowing trailing edge
        for (int k = 3; k < seg; k += 4) {
            double[] p = f.at(lerp(w[0], curve[k][0], 0.15), lerp(w[1], curve[k][1], 0.15)), q = f.at(curve[k][0], curve[k][1]);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.005 * f.s(), edge, op * 0.0, op * 0.35);
        }
        for (int k = 0; k < seg; k++) {
            double[] p = f.at(curve[k][0], curve[k][1]), q = f.at(curve[k + 1][0], curve[k + 1][1]);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.009 * f.s(), edge, op * 0.85, op * 0.85);
            if (glow > 0) {
                Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.05 * f.s(), edge, 0.1 * glow, 0.1 * glow);
            }
        }
    }

    /** Filled fan from c through the points. */
    private static void fan(Frame f, double[] c, double[][] pts, int dark, int mid, double op) {
        double[] C = f.at(c[0], c[1]);
        int cc = Gfx.argb(dark, op * 0.96);
        for (int k = 0; k + 1 < pts.length; k++) {
            double[] p = f.at(pts[k][0], pts[k][1]), q = f.at(pts[k + 1][0], pts[k + 1][1]);
            Gfx.quad(C[0], C[1], C[2], cc, p[0], p[1], p[2], Gfx.argb(mid, op * 0.9), q[0], q[1], q[2], Gfx.argb(mid, op * 0.9), C[0], C[1], C[2], cc);
        }
    }

    // ------------------------------------------------------------------ energy

    private void energy(Frame f, double t) {
        double op = v("Opacity"), glow = v("Glow");
        double speed = Math.max(0.2, v("Flap Speed"));
        arm(f, Gfx.mix(rgb(0), 0xFFFFFF, 0.5), 0.02, op);
        int i = 0;
        for (Feather fe : FEATHERS) {
            if (fe.layer() != 0) continue;
            int col = rgb(fe.rx() * 0.2);
            double a = Math.toRadians(fe.ang());
            double[] r = f.at(fe.rx(), fe.ry());
            double[] tip = f.at(fe.rx() + Math.cos(a) * fe.len(), fe.ry() + Math.sin(a) * fe.len());
            Gfx.line(r[0], r[1], r[2], tip[0], tip[1], tip[2], 0.012 * f.s(), Gfx.mix(col, 0xFFFFFF, 0.4), op, 0);
            if (glow > 0) {
                Gfx.line(r[0], r[1], r[2], tip[0], tip[1], tip[2], 0.06 * f.s(), col, 0.15 * glow, 0);
            }
            // a pulse of light running out along the ray
            double u = ((t * 0.6 * speed + i * 0.137) % 1.0 + 1.0) % 1.0;
            double px = r[0] + (tip[0] - r[0]) * u, py = r[1] + (tip[1] - r[1]) * u, pz = r[2] + (tip[2] - r[2]) * u;
            Fx.firefly(px, py, pz, 0.018 * f.s(), col, glow * 0.6, op * Math.sin(Math.PI * u));
            i++;
        }
    }
}
