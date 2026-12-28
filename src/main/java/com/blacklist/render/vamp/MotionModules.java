package com.blacklist.render.vamp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

/** A glowing trail left behind players as they move: a light curtain, a line or a sparkle path. */
final class TrailsModule extends VisualModule {
    private final Map<Integer, ArrayDeque<double[]>> history = new HashMap<>();

    @Override public void reset() { history.clear(); }

    TrailsModule() {
        super("Trails", "A glowing trail behind you as you move.");
        bool("Self", true);
        bool("Others", false);
        mode("Style", 0, "Ribbon", "Line", "Sparkle");
        num("Length", 1.4, 0.3, 5.0, 0.1);
        num("Height", 1.6, 0.2, 2.4, 0.05);
        reqIs("Height", "Style", 0);
        num("Width", 0.05, 0.01, 0.12, 0.005);
        mode("Pattern", 1, "None", "Shattered", "Scales", "Hex Shield", "Circuit", "Galaxy", "Hologram", "Molten");
        reqIs("Pattern", "Style", 0);
        num("Pattern Scale", 3, 1, 6, 1);
        reqIs("Pattern Scale", "Style", 0);
        num("Opacity", 0.8, 0.1, 1.0, 0.05);
        num("Glow", 1.0, 0.0, 2.0, 0.05);
        color(140, 120, 255);
    }

    @Override
    public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me) {
        double now = com.blacklist.render.VisualClock.time();
        double keep = v("Length") + 0.3;
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (AbstractClientPlayerEntity p : level.getPlayers()) {
            boolean isMe = p == me;
            if (isMe ? !b("Self") : (!b("Others") || p.squaredDistanceTo(me) > 64 * 64)) continue;
            seen.add(p.getId());
            ArrayDeque<double[]> h = history.computeIfAbsent(p.getId(), k -> new ArrayDeque<>());
            double[] last = h.peekLast();
            double x = p.getX(), y = p.getY(), z = p.getZ();
            if (last != null) {
                double d2 = (x - last[0]) * (x - last[0]) + (y - last[1]) * (y - last[1]) + (z - last[2]) * (z - last[2]);
                if (d2 > 64) h.clear(); // teleported: start a new trail
            }
            h.addLast(new double[]{x, y, z, now});
            while (!h.isEmpty() && now - h.peekFirst()[3] > keep) h.removeFirst();
        }
        history.keySet().retainAll(seen);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        double L = v("Length"), H = v("Height"), hw = v("Width"), op = v("Opacity"), glow = v("Glow");
        int style = m("Style");
        boolean firstPerson = mc.options.getPerspective().isFirstPerson();
        Modules.eachPlayer(level, me, pt, b("Self"), b("Others"), (p, fx, fy, fz) -> {
            ArrayDeque<double[]> h = history.get(p.getId());
            if (h == null || h.isEmpty()) return;
            List<double[]> pts = new ArrayList<>(h);
            pts.add(new double[]{fx, fy, fz, t}); // current (smooth) position
            int pattern = m("Pattern");
            double tile = 0.8 + v("Pattern Scale") * 0.55; // blocks covered by one texture
            double cells = 4.0;
            double run = 0;                               // distance along the trail from the player
            for (int i = pts.size() - 1; i > 0; i--) {
                double[] a = pts.get(i), b = pts.get(i - 1);
                double seg = Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[2] - b[2]) * (a[2] - b[2]) + (a[1] - b[1]) * (a[1] - b[1]));
                double run0 = run;
                run += seg;
                double ageA = t - a[3], ageB = t - b[3];
                if (ageB > L) break;
                double fa = fade(ageA / L), fb = fade(ageB / L);
                // keep your own trail out of your face in first person
                if (p == me && firstPerson) {
                    double near = Math.min(1, Math.max(0, (ageA - 0.15) / 0.25));
                    fa *= near;
                    fb *= Math.min(1, Math.max(0, (ageB - 0.15) / 0.25));
                }
                int ca = rgb(ageA / L * 0.3), cb = rgb(ageB / L * 0.3);
                switch (style) {
                    case 1 -> {
                        double y0 = a[1] + 0.9, y1 = b[1] + 0.9;
                        Gfx.line(a[0], y0, a[2], b[0], y1, b[2], hw, Gfx.mix(ca, 0xFFFFFF, 0.4), op * fa, op * fb);
                        if (glow > 0) Gfx.line(a[0], y0, a[2], b[0], y1, b[2], hw * 7, ca, 0.3 * glow * op * fa, 0.3 * glow * op * fb);
                    }
                    case 2 -> {
                        if (i % 2 == 0) {
                            double tw = 0.6 + 0.4 * Math.sin(t * 9 + i * 1.7);
                            double ox = Math.sin(i * 2.3) * 0.25, oy = 0.3 + (0.5 + 0.5 * Math.sin(i * 1.3)) * 1.2, oz = Math.cos(i * 1.9) * 0.25;
                            Fx.firefly(a[0] + ox, a[1] + oy, a[2] + oz, hw * 0.9, ca, glow, op * fa * tw);
                        }
                    }
                    default -> {
                        // a curtain of light: bright at the feet, fading upward
                        double ya = a[1] + 0.03, yb = b[1] + 0.03;
                        if (pattern > 0) {
                            // the Chams pattern running along the curtain (kept inside one texture repeat per segment)
                            float u0 = (float) ((run0 / tile) % 1.0), u1 = u0 + (float) (seg / tile);
                            if (u1 > 1f) {
                                u0 -= u1 - 1f;
                                u1 = 1f;
                            }
                            float vTop = (float) Math.max(0, 1 - H / tile);
                            net.minecraft.util.Identifier fillTex = PatternTex.get(pattern, cells, false), lineTex = PatternTex.get(pattern, cells, true);
                            Gfx.quadTex(fillTex, a[0], ya, a[2], u0, 1f, Gfx.argb(ca, op * 0.9 * fa), b[0], yb, b[2], u1, 1f, Gfx.argb(cb, op * 0.9 * fb),
                                    b[0], yb + H, b[2], u1, vTop, Gfx.argb(cb, 0), a[0], ya + H, a[2], u0, vTop, Gfx.argb(ca, 0));
                            int la = Gfx.mix(ca, 0xFFFFFF, 0.55), lb = Gfx.mix(cb, 0xFFFFFF, 0.55);
                            Gfx.quadTex(lineTex, a[0], ya, a[2], u0, 1f, Gfx.argb(la, op * fa), b[0], yb, b[2], u1, 1f, Gfx.argb(lb, op * fb),
                                    b[0], yb + H, b[2], u1, vTop, Gfx.argb(lb, op * 0.1 * fb), a[0], ya + H, a[2], u0, vTop, Gfx.argb(la, op * 0.1 * fa));
                        } else {
                            Gfx.quad(a[0], ya, a[2], Gfx.argb(ca, op * 0.85 * fa), b[0], yb, b[2], Gfx.argb(cb, op * 0.85 * fb),
                                     b[0], yb + H, b[2], Gfx.argb(cb, 0), a[0], ya + H, a[2], Gfx.argb(ca, 0));
                        }
                        Gfx.line(a[0], ya, a[2], b[0], yb, b[2], hw, Gfx.mix(ca, 0xFFFFFF, 0.5), op * fa, op * fb);
                        if (glow > 0) Gfx.line(a[0], ya, a[2], b[0], yb, b[2], hw * 5, ca, 0.2 * glow * op * fa, 0.2 * glow * op * fb);
                    }
                }
            }
        });
    }

    private static double fade(double u) {
        u = Math.max(0, Math.min(1, u));
        return Math.pow(1 - u, 1.15);
    }
}

/** Glowing footprints left where players walk, slowly fading away. */
final class FootstepsModule extends VisualModule {
    private record Print(double x, double y, double z, double yaw, double time) {}

    private static final int MAX_FOREVER = 4000;
    private ClientWorld lastWorld;
    private final List<Print> prints = new ArrayList<>();
    private final Map<Integer, double[]> lastStep = new HashMap<>(); // x, z, side

    @Override public void reset() { prints.clear();lastStep.clear();lastWorld=null; }

    FootstepsModule() {
        super("Footsteps", "Glowing footprints where you walk.");
        bool("Self", true);
        bool("Others", true);
        mode("Style", 0, "Shoe", "Paw", "Dot");
        bool("Landing Ring", true);
        bool("Infinite Lifetime", false);
        num("Lifetime", 6, 1, 20, 0.5);
        reqIs("Lifetime", "Infinite Lifetime", 0);
        num("Size", 1.4, 0.5, 2.5, 0.05);
        num("Stride", 0.75, 0.4, 1.5, 0.05);
        num("Opacity", 0.8, 0.1, 1.0, 0.05);
        num("Glow", 1.0, 0.0, 2.0, 0.05);
        color(120, 220, 255);
    }

    @Override
    public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me) {
        if (level != lastWorld) { // new world or dimension: old prints don't belong here
            lastWorld = level;
            prints.clear();
            lastStep.clear();
        }
        double now = com.blacklist.render.VisualClock.time();
        double stride = v("Stride");
        for (AbstractClientPlayerEntity p : level.getPlayers()) {
            boolean isMe = p == me;
            if (isMe ? !b("Self") : (!b("Others") || p.squaredDistanceTo(me) > 48 * 48 || p.isInvisible())) continue;
            double[] last = lastStep.get(p.getId());
            double x = p.getX(), z = p.getZ();
            if (last == null) {
                lastStep.put(p.getId(), new double[]{x, z, 1});
                continue;
            }
            double dx = x - last[0], dz = z - last[1], d = Math.hypot(dx, dz);
            if (d > 8) {
                last[0] = x;
                last[1] = z;
                continue;
            }
            if (!p.isOnGround() || d < stride * 0.5) continue; // one print per foot, two per stride
            double yaw = Math.atan2(dz, dx);
            double side = last[2];
            double nx = -Math.sin(yaw), nz = Math.cos(yaw);
            prints.add(new Print(x + nx * side * 0.14, p.getY() + 0.015, z + nz * side * 0.14, yaw, now));
            last[0] = x;
            last[1] = z;
            last[2] = -side;
        }
        boolean forever = b("Infinite Lifetime");
        double life = v("Lifetime");
        if (!forever) prints.removeIf(pr -> now - pr.time() > life);
        // with infinite lifetime the oldest prints are only dropped once there are very many of them
        int cap = forever ? MAX_FOREVER : 400;
        if (prints.size() > cap) prints.subList(0, prints.size() - cap).clear();
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        boolean forever = b("Infinite Lifetime");
        double life = v("Lifetime"), S = v("Size"), op = v("Opacity"), glow = v("Glow");
        int style = m("Style");
        for (Print pr : prints) {
            double age = t - pr.time();
            if (age < 0 || (!forever && age > life)) continue;
            if (forever && Math.abs(pr.x() - me.getX()) + Math.abs(pr.z() - me.getZ()) > 96) continue; // far-away prints stay, but aren't drawn
            double a = forever ? op : op * Math.pow(1 - age / life, 1.2);
            int col = rgb(forever ? 0.0 : age / life * 0.3);
            // forward and right along the ground
            Vec3d fw = new Vec3d(Math.cos(pr.yaw()), 0, Math.sin(pr.yaw()));
            Vec3d ri = new Vec3d(-Math.sin(pr.yaw()), 0, Math.cos(pr.yaw()));
            double x = pr.x(), y = pr.y(), z = pr.z();
            if (b("Landing Ring") && age < 0.35) { // a quick ring when the foot lands
                double k = age / 0.35;
                Fx.ellipseRing(x, y + 0.002, z, ri, fw, 0.12 + 0.35 * k * S, 0.12 + 0.35 * k * S, col, a * (1 - k) * 0.8, 0.3);
            }
            switch (style) {
                case 1 -> { // paw: a pad and four toes
                    oval(x, y, z, fw, ri, -0.02 * S, 0, 0.075 * S, 0.085 * S, col, a, glow);
                    for (int k = 0; k < 4; k++) {
                        double ang = Math.toRadians(-45 + k * 30);
                        oval(x, y, z, fw, ri, 0.08 * S * Math.cos(ang) + 0.05 * S, 0.1 * S * Math.sin(ang), 0.03 * S, 0.026 * S, col, a, glow * 0.6);
                    }
                }
                case 2 -> oval(x, y, z, fw, ri, 0, 0, 0.07 * S, 0.07 * S, col, a, glow);
                default -> { // shoe: sole and heel
                    oval(x, y, z, fw, ri, 0.055 * S, 0, 0.12 * S, 0.055 * S, col, a, glow);
                    oval(x, y, z, fw, ri, -0.11 * S, 0, 0.055 * S, 0.048 * S, col, a, glow);
                }
            }
        }
    }

    /** Soft glowing oval lying on the ground; (off, side) moves it along forward / right. */
    private static void oval(double x, double y, double z, Vec3d fw, Vec3d ri, double off, double side,
                             double len, double wid, int col, double a, double glow) {
        double cx = x + fw.x * off + ri.x * side, cz = z + fw.z * off + ri.z * side;
        Vec3d u = new Vec3d(fw.x * len, 0, fw.z * len), r = new Vec3d(ri.x * wid, 0, ri.z * wid);
        if (glow > 0) {
            Fx.disc(cx, y, cz, r.multiply(2.4), u.multiply(1.6), 1.0, col, 0.18 * glow * a, 18);
        }
        Fx.disc(cx, y + 0.001, cz, r, u, 1.0, Gfx.mix(col, 0xFFFFFF, 0.25), Math.min(1, a * 1.3), 16);
        Fx.disc(cx, y + 0.002, cz, r.multiply(0.6), u.multiply(0.7), 1.0, 0xFFFFFF, a * 0.5, 12);
    }
}
