package com.blacklist.render.vamp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/**
 * Fireflies hovering above the ground around you: a tiny hot core inside a soft halo that blinks on and off
 * like the real insects, drifting slowly on smooth curved paths.
 */
final class FirefliesModule extends VisualModule {
    private static final double CELL = 3.0;

    FirefliesModule() {
        super("Fireflies", "Blinking fireflies drifting over the ground around you.");
        num("Radius", 18, 6, 40, 1);
        num("Amount", 0.45, 0.05, 1.0, 0.05);
        num("Size", 0.065, 0.02, 0.15, 0.005);
        num("Glow", 1.0, 0.0, 2.0, 0.05);
        num("Height", 2.2, 0.5, 6, 0.1);
        num("Wander Speed", 1.0, 0.1, 3, 0.1);
        bool("Blink", true);
        num("Blink Speed", 1.0, 0.2, 3, 0.1);
        req("Blink Speed", "Blink");
        bool("Trail", true);
        num("Trail Length", 14, 2, 40, 1);
        req("Trail Length", "Trail");
        bool("Night Only", false);
        color(190, 255, 90);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        double night = b("Night Only") ? nightFactor(level) : 1.0;
        if (night < 0.02) return;
        double R = v("Radius"), dens = v("Amount"), size = v("Size"), glow = v("Glow"), H = v("Height");
        double sp = v("Wander Speed");
        boolean blink = b("Blink"), trail = b("Trail");
        double bs = v("Blink Speed");
        int x0 = (int) Math.floor((Gfx.cx - R) / CELL), x1 = (int) Math.floor((Gfx.cx + R) / CELL);
        int z0 = (int) Math.floor((Gfx.cz - R) / CELL), z1 = (int) Math.floor((Gfx.cz + R) / CELL);
        for (int ix = x0; ix <= x1; ix++) {
            for (int iz = z0; iz <= z1; iz++) {
                long seed = ix * 73856093L ^ iz * 83492791L;
                if (Fx.rand(seed, 0) > dens) continue;
                double ax = (ix + 0.2 + 0.6 * Fx.rand(seed, 1)) * CELL;
                double az = (iz + 0.2 + 0.6 * Fx.rand(seed, 2)) * CELL;
                double ground = level.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(ax), (int) Math.floor(az));
                double ay = ground + 0.35 + Fx.rand(seed, 3) * H;
                double hx = ax - Gfx.cx, hz = az - Gfx.cz, hy = ay - Gfx.cy;
                double dist = Math.sqrt(hx * hx + hy * hy + hz * hz);
                if (dist > R) continue;
                double edge = 1 - Math.pow(dist / R, 3);
                double light = blink ? flash(t * bs, seed) : 0.75 + 0.25 * Math.sin(t * 1.3 + Fx.rand(seed, 4) * 6.28);
                double a = light * edge * night;
                if (trail) {
                    int len = (int) v("Trail Length");
                    for (int k = len; k >= 1; k--) {
                        double f = k / (double) (len + 1);
                        double[] q = wander(ax, ay, az, seed, t - k * 0.05, sp);
                        Fx.firefly(q[0], q[1], q[2], size * (1 - 0.75 * f), rgb(Fx.rand(seed, 5) * 0.25), 0, a * 0.3 * Math.pow(1 - f, 1.5));
                    }
                }
                double[] q = wander(ax, ay, az, seed, t, sp);
                Fx.firefly(q[0], q[1], q[2], size, rgb(Fx.rand(seed, 5) * 0.25), glow, a);
            }
        }
    }

    /** Slow smooth drift around an anchor: three sines per axis with per-firefly frequencies. */
    static double[] wander(double ax, double ay, double az, long seed, double t, double sp) {
        double s = 0.35 * sp;
        double f1 = 0.6 + Fx.rand(seed, 11), f2 = 0.5 + Fx.rand(seed, 12), f3 = 0.4 + Fx.rand(seed, 13);
        double p1 = Fx.rand(seed, 14) * 6.28, p2 = Fx.rand(seed, 15) * 6.28, p3 = Fx.rand(seed, 16) * 6.28;
        double x = ax + 0.9 * Math.sin(t * s * f1 + p1) + 0.35 * Math.sin(t * s * 2.3 * f2 + p3);
        double y = ay + 0.35 * Math.sin(t * s * 1.4 * f3 + p2) + 0.12 * Math.sin(t * s * 3.1 + p1);
        double z = az + 0.9 * Math.cos(t * s * f2 + p2) + 0.35 * Math.cos(t * s * 1.9 * f3 + p1);
        return new double[]{x, y, z};
    }

    /** Firefly flash: dim most of the time, a smooth bright pulse every few seconds (each firefly on its own beat). */
    static double flash(double t, long seed) {
        double period = 2.2 + Fx.rand(seed, 21) * 2.6;
        double u = (t / period + Fx.rand(seed, 22)) % 1.0;
        double on = 0.45;
        double pulse = u < on ? Math.pow(Math.sin(Math.PI * u / on), 2) : 0;
        return 0.3 + 0.7 * pulse;
    }

    private static double nightFactor(ClientWorld level) {
        double tod = ((level.getTimeOfDay() % 24000L) + 24000L) % 24000L;
        // 0 by day, 1 at night, with soft dusk and dawn
        double dusk = clamp((tod - 12000) / 1500.0), dawn = clamp((23500 - tod) / 1500.0);
        return Math.min(dusk, dawn);
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}

/** A cloud of fireflies that hovers around players and follows them. */
final class FireflySwarmModule extends VisualModule {
    FireflySwarmModule() {
        super("Firefly Swarm", "A cloud of blinking fireflies hovering around you.");
        bool("Self", true);
        bool("Others", true);
        num("Count", 12, 1, 40, 1);
        num("Radius", 1.4, 0.5, 4, 0.1);
        num("Height", 2.0, 0.5, 4, 0.1);
        num("Size", 0.055, 0.02, 0.12, 0.005);
        num("Glow", 1.0, 0.0, 2.0, 0.05);
        num("Speed", 1.0, 0.2, 3, 0.1);
        bool("Blink", true);
        bool("Trail", true);
        num("Trail Length", 14, 2, 40, 1);
        req("Trail Length", "Trail");
        color(190, 255, 90);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        int n = (int) v("Count");
        double R = v("Radius"), H = v("Height"), size = v("Size"), glow = v("Glow"), sp = v("Speed");
        boolean blink = b("Blink"), trail = b("Trail");
        Modules.eachPlayer(level, me, pt, b("Self"), b("Others"), (p, fx, fy, fz) -> {
            long base = p.getId() * 31L;
            for (int i = 0; i < n; i++) {
                long seed = base + i * 7919L + 13;
                double light = blink ? FirefliesModule.flash(t, seed) : 0.8;
                if (trail) {
                    int len = (int) v("Trail Length");
                    for (int k = len; k >= 1; k--) {
                        double f = k / (double) (len + 1);
                        double[] q = around(fx, fy, fz, R, H, seed, t - k * 0.04, sp);
                        Fx.firefly(q[0], q[1], q[2], size * (1 - 0.75 * f), rgb(i / (double) n * 0.3), 0, light * 0.3 * Math.pow(1 - f, 1.5));
                    }
                }
                double[] q = around(fx, fy, fz, R, H, seed, t, sp);
                Fx.firefly(q[0], q[1], q[2], size, rgb(i / (double) n * 0.3), glow, light);
            }
        });
    }

    /** Loose orbit around the player with gentle in/out and up/down motion. */
    private static double[] around(double fx, double fy, double fz, double R, double H, long seed, double t, double sp) {
        double w = (0.25 + 0.35 * Fx.rand(seed, 1)) * sp * (Fx.rand(seed, 2) < 0.5 ? -1 : 1);
        double a = Fx.rand(seed, 0) * 6.28 + w * t;
        double r = R * (0.55 + 0.45 * Fx.rand(seed, 3)) * (1 + 0.22 * Math.sin(t * 0.7 * sp + Fx.rand(seed, 4) * 6.28));
        double y = fy + 0.25 + H * (0.15 + 0.7 * (0.5 + 0.5 * Math.sin(t * 0.45 * sp + Fx.rand(seed, 5) * 6.28)));
        return new double[]{fx + Math.cos(a) * r, y + 0.12 * Math.sin(t * 2.1 + Fx.rand(seed, 6) * 6.28), fz + Math.sin(a) * r};
    }
}
