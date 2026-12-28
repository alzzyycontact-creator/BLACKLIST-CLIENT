package com.blacklist.render.vamp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/**
 * Glowing lines that travel through the air like fireflies, but only ever turn at perfect
 * right angles (90 / 180 degrees) on a half-block grid, like traces on a circuit board.
 */
final class CyberModule extends VisualModule {
    // 0:+x 1:-x 2:+z 3:-z 4:+y 5:-y   (opposite of d is d ^ 1)
    private static final double[][] DIRS = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}};

    CyberModule() {
        super("Cyber", "Glowing lines that only turn at perfect right angles.");
        num("Radius", 16, 4, 40, 1);
        num("Amount", 8, 1, 20, 1);
        num("Speed", 3.0, 0.5, 10, 0.5);   // blocks per second
        num("Length", 6, 2, 16, 0.5);      // trail length in blocks
        num("Width", 0.03, 0.01, 0.12, 0.005);
        bool("Vertical", true);            // OFF = lines stay flat (only turn left/right)
        color(0, 255, 200);
    }

    private static double rand(long seed, int k) {
        long z = seed + (k + 1) * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * (1.0 / (1L << 53));
    }

    private static int pickDir(long seed, int k, int prev, boolean vertical) {
        int nd = vertical ? 6 : 4;
        for (int a = 0; a < 8; a++) {
            int d = (int) (rand(seed, 200 + k * 11 + a) * nd);
            if (prev >= 0 && d == (prev ^ 1)) continue;                                   // never turn back on itself
            if (prev >= 0 && (d >> 1) == (prev >> 1) && rand(seed, 400 + k * 11 + a) < 0.7) continue; // prefer real turns
            return d;
        }
        return prev < 0 ? 0 : prev;
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        final double cell = 6.0;
        double R = v("Radius"), prob = v("Amount") / 20.0, speed = v("Speed"), len = v("Length"), hw = v("Width");
        boolean vertical = b("Vertical");
        int x0 = (int) Math.floor((Gfx.cx - R) / cell), x1 = (int) Math.floor((Gfx.cx + R) / cell);
        int y0 = (int) Math.floor((Gfx.cy - 4) / cell), y1 = (int) Math.floor((Gfx.cy + R * 0.6) / cell);
        int z0 = (int) Math.floor((Gfx.cz - R) / cell), z1 = (int) Math.floor((Gfx.cz + R) / cell);
        final int max = 48;
        double[] px = new double[max], py = new double[max], pz = new double[max], ps = new double[max];
        for (int ix = x0; ix <= x1; ix++) {
            for (int iy = y0; iy <= y1; iy++) {
                for (int iz = z0; iz <= z1; iz++) {
                    long seed = ix * 73856093L ^ iy * 19349663L ^ iz * 83492791L;
                    if (rand(seed, 0) > prob) continue;
                    double life = 6 + rand(seed, 7) * 5;
                    double off = rand(seed, 8) * life;
                    double cyc = Math.floor((t + off) / life);
                    double u = (t + off) / life - cyc;
                    double env = Math.pow(Math.sin(u * Math.PI), 1.2);
                    if (env < 0.03) continue;
                    long s2 = seed + (long) cyc * 1000003L;
                    // start point snapped to the half-block grid
                    double hx = Math.round((ix + rand(s2, 1)) * cell * 2) / 2.0;
                    double hy = Math.round((iy + rand(s2, 2)) * cell * 2) / 2.0;
                    double hz = Math.round((iz + rand(s2, 3)) * cell * 2) / 2.0;
                    double dx = hx - Gfx.cx, dy = hy - Gfx.cy, dz = hz - Gfx.cz;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > R) continue;
                    double edge = 1 - Math.pow(dist / R, 2);
                    int rgb = rgb(rand(s2, 12) * 0.4);

                    // build the right-angle path
                    double sHead = u * life * speed;
                    int n = 1, prev = -1;
                    px[0] = hx; py[0] = hy; pz[0] = hz; ps[0] = 0;
                    for (int k = 0; n < max && ps[n - 1] < sHead; k++) {
                        int d = pickDir(s2, k, prev, vertical);
                        double seg = 1 + Math.floor(rand(s2, 100 + k) * 4); // 1..4 blocks
                        px[n] = px[n - 1] + DIRS[d][0] * seg;
                        py[n] = py[n - 1] + DIRS[d][1] * seg;
                        pz[n] = pz[n - 1] + DIRS[d][2] * seg;
                        ps[n] = ps[n - 1] + seg;
                        prev = d;
                        n++;
                    }
                    double sTail = Math.max(0, sHead - len);
                    double alpha = 0.95 * env * edge;
                    for (int i = 0; i < n - 1; i++) {
                        double s0 = ps[i], s1 = ps[i + 1];
                        if (s1 <= sTail || s0 >= sHead) continue;
                        double a0 = Math.max(s0, sTail), a1 = Math.min(s1, sHead);
                        double f0 = (a0 - s0) / (s1 - s0), f1 = (a1 - s0) / (s1 - s0);
                        double ax = px[i] + (px[i + 1] - px[i]) * f0, ay = py[i] + (py[i + 1] - py[i]) * f0, az = pz[i] + (pz[i + 1] - pz[i]) * f0;
                        double bx = px[i] + (px[i + 1] - px[i]) * f1, by = py[i] + (py[i + 1] - py[i]) * f1, bz = pz[i] + (pz[i + 1] - pz[i]) * f1;
                        // brightest at the moving end, fading along the tail
                        double al0 = alpha * Math.pow(Math.max(0, 1 - (sHead - a0) / len), 1.6);
                        double al1 = alpha * Math.pow(Math.max(0, 1 - (sHead - a1) / len), 1.6);
                        Gfx.line(ax, ay, az, bx, by, bz, hw, rgb, al0, al1);
                        Gfx.line(ax, ay, az, bx, by, bz, hw * 3.4, rgb, al0 * 0.2, al1 * 0.2);
                    }
                }
            }
        }
    }
}
