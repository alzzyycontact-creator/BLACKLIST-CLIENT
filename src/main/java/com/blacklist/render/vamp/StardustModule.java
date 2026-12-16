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

/** Clean little stars that twinkle in and out of existence around you. */
final class StardustModule extends VisualModule {
    StardustModule() {
        super("Stardust", "Clean twinkling stars floating around you.");
        mode("Style", 2, "4 Point", "5 Point", "Sparkle");
        num("Radius", 14, 4, 40, 1);
        num("Amount", 10, 1, 20, 1);
        num("Size", 0.16, 0.05, 0.6, 0.01);
        num("Twinkle", 1.0, 0.2, 3, 0.1);
        bool("Glow", true);
        color(255, 225, 140);
    }

    private static double rand(long seed, int k) {
        long z = seed + (k + 1) * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * (1.0 / (1L << 53));
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        final double cell = 3.5;
        double R = v("Radius"), prob = v("Amount") / 20.0, size = v("Size"), tw = v("Twinkle");
        int style = m("Style");
        int points = style == 1 ? 5 : 4;
        double inner = style == 2 ? 0.17 : 0.42;
        int x0 = (int) Math.floor((Gfx.cx - R) / cell), x1 = (int) Math.floor((Gfx.cx + R) / cell);
        int y0 = (int) Math.floor((Gfx.cy - 5) / cell), y1 = (int) Math.floor((Gfx.cy + R * 0.5) / cell);
        int z0 = (int) Math.floor((Gfx.cz - R) / cell), z1 = (int) Math.floor((Gfx.cz + R) / cell);
        for (int ix = x0; ix <= x1; ix++) {
            for (int iy = y0; iy <= y1; iy++) {
                for (int iz = z0; iz <= z1; iz++) {
                    long seed = ix * 73856093L ^ iy * 19349663L ^ iz * 83492791L;
                    if (rand(seed, 0) > prob) continue;
                    double ph = rand(seed, 1) * Math.PI * 2;
                    double flash = Math.pow(0.5 + 0.5 * Math.sin(t * (0.8 + rand(seed, 2) * 1.4) * tw + ph), 2.4);
                    if (flash < 0.04) continue;
                    double x = (ix + rand(seed, 3)) * cell + Math.sin(t * 0.3 + ph) * 0.4;
                    double y = (iy + rand(seed, 4)) * cell + Math.sin(t * 0.5 + ph * 1.3) * 0.35;
                    double z = (iz + rand(seed, 5)) * cell + Math.cos(t * 0.35 + ph) * 0.4;
                    double dx = x - Gfx.cx, dy = y - Gfx.cy, dz = z - Gfx.cz;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > R || dist < 1.2) continue;
                    double edge = 1 - Math.pow(dist / R, 2);
                    double sz = size * (0.6 + rand(seed, 6) * 0.8) * (0.55 + 0.45 * flash);
                    double rot = ph + t * 0.5 * (rand(seed, 7) - 0.5) * 2;
                    int rgb = rgb(rand(seed, 8) * 0.3);
                    double a = flash * edge;
                    Vec3d[] ax = Fx.axes(x, y, z);
                    if (b("Glow")) Fx.disc(x, y, z, ax[0], ax[1], sz * 2.6, rgb, a * 0.3, 12);
                    HitParticlesModule.star(x, y, z, ax[0], ax[1], rot, sz, sz * inner, points, rgb, a);
                    HitParticlesModule.star(x, y, z, ax[0], ax[1], rot, sz * 0.5, sz * 0.5 * inner, points, 0xFFFFFF, a * 0.9);
                }
            }
        }
    }
}
