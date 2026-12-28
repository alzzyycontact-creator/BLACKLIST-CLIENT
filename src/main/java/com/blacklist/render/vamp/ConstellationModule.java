package com.blacklist.render.vamp;

import java.util.ArrayList;
import java.util.List;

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

/** Slowly drifting glowing stars that connect to their neighbours with fine lines, like a star map. */
final class ConstellationModule extends VisualModule {
    ConstellationModule() {
        super("Constellation", "Drifting stars linked by fine glowing lines.");
        num("Radius", 16, 6, 40, 1);
        num("Amount", 10, 1, 20, 1);
        num("Link Range", 6, 2, 12, 0.5);
        num("Size", 0.12, 0.05, 0.4, 0.01);
        num("Line Width", 0.008, 0.003, 0.03, 0.001);
        num("Drift", 1.0, 0, 3, 0.1);
        color(140, 190, 255);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        final double cell = 5.0;
        double R = v("Radius"), prob = v("Amount") / 20.0, link = v("Link Range"), size = v("Size");
        double hw = v("Line Width"), drift = v("Drift");
        int x0 = (int) Math.floor((Gfx.cx - R) / cell), x1 = (int) Math.floor((Gfx.cx + R) / cell);
        int y0 = (int) Math.floor((Gfx.cy - 6) / cell), y1 = (int) Math.floor((Gfx.cy + R * 0.5) / cell);
        int z0 = (int) Math.floor((Gfx.cz - R) / cell), z1 = (int) Math.floor((Gfx.cz + R) / cell);
        List<double[]> nodes = new ArrayList<>(); // x, y, z, edge fade, hue, seed-based twinkle phase
        int nodeLimit = com.blacklist.render.effect.EffectBudgets.detailLimit(160);
        scan:
        for (int ix = x0; ix <= x1; ix++) {
            for (int iy = y0; iy <= y1; iy++) {
                for (int iz = z0; iz <= z1; iz++) {
                    long seed = ix * 73856093L ^ iy * 19349663L ^ iz * 83492791L;
                    if (Fx.rand(seed, 0) > prob) continue;
                    double ph = Fx.rand(seed, 1) * Math.PI * 2;
                    double x = (ix + Fx.rand(seed, 2)) * cell + Math.sin(t * 0.25 * drift + ph) * 1.1;
                    double y = (iy + Fx.rand(seed, 3)) * cell + Math.sin(t * 0.2 * drift + ph * 1.3) * 0.8;
                    double z = (iz + Fx.rand(seed, 4)) * cell + Math.cos(t * 0.22 * drift + ph) * 1.1;
                    double dx = x - Gfx.cx, dy = y - Gfx.cy, dz = z - Gfx.cz;
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d > R || d < 1.5) continue;
                    nodes.add(new double[]{x, y, z, 1 - Math.pow(d / R, 2), Fx.rand(seed, 5), ph});
                    if (nodes.size() >= nodeLimit) break scan;
                }
            }
        }
        int n = nodes.size();
        for (int i = 0; i < n; i++) {
            double[] a = nodes.get(i);
            for (int j = i + 1; j < n; j++) {
                double[] b = nodes.get(j);
                double dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
                double distanceSquared = dx * dx + dy * dy + dz * dz;
                if (distanceSquared > link * link) continue;
                double d = Math.sqrt(distanceSquared);
                double al = Math.pow(1 - d / link, 1.3) * Math.min(a[3], b[3]) * 0.8;
                if (al < 0.02) continue;
                Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], hw, rgb((a[4] + b[4]) * 0.25), al, al);
            }
        }
        for (double[] a : nodes) {
            double tw = 0.7 + 0.3 * Math.sin(t * 2 + a[5]);
            Vec3d[] ax = Fx.axes(a[0], a[1], a[2]);
            int rgb = rgb(a[4] * 0.5);
            Fx.disc(a[0], a[1], a[2], ax[0], ax[1], size * 3.2, rgb, a[3] * 0.3 * tw, 12);
            HitParticlesModule.star(a[0], a[1], a[2], ax[0], ax[1], a[5] + t * 0.3, size, size * 0.2, 4, Gfx.mix(rgb, 0xFFFFFF, 0.6), a[3] * tw);
        }
    }
}
