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
 * Layered translucent shells around the player (same look as before), but made smooth:
 * 40 very thin layers that slowly flow outward and fade in/out, so no layer ever sits
 * at a fixed distance and no hard contour lines show up.
 */
final class MistModule extends VisualModule {
    MistModule() {
        super("Mist", "Coloured fog around you that thickens with distance.");
        num("Distance", 24, 8, 64, 1);
        num("Power", 50, 1, 100, 1);
        num("Coverage", 1.0, 0, 1, 0.05); // 1 = fog all the way to the sky, 0 = only a low band
        num("Flow", 1.0, 0, 4, 0.1);      // how fast the layers drift (0 = still)
        color(190, 200, 235);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        // Reduce geometry before expensive trig/vertex work, not after building it.
        final int layers = Math.max(8, com.blacklist.render.effect.EffectBudgets.detailLimit(40));
        final int seg = Math.max(12, com.blacklist.render.effect.EffectBudgets.detailLimit(40));
        double dist = v("Distance"), power = v("Power") / 100.0, cov = v("Coverage");
        double flow = t * 0.03 * v("Flow");
        Vec3d eye = p.getCameraPosVec(pt);
        double ex = eye.x, ey = eye.y, ez = eye.z;
        int rings = cov >= 0.95 ? 6 : 18;
        double[] sinA = new double[seg + 1], cosA = new double[seg + 1];
        for (int j = 0; j <= seg; j++) {
            sinA[j] = Math.sin(Math.PI * 2 * j / seg);
            cosA[j] = Math.cos(Math.PI * 2 * j / seg);
        }
        double[] w = new double[rings + 1], rr = new double[rings + 1], yy = new double[rings + 1];
        for (int i = 0; i <= rings; i++) {
            double e = -Math.PI / 2 + Math.PI * i / rings;
            w[i] = cov + (1 - cov) * Math.exp(-Math.pow(e / 0.35, 2));
            rr[i] = Math.cos(e);
            yy[i] = Math.sin(e);
        }
        double base = power * 0.045 * 40.0 / layers; // retain approximate optical density
        for (int l = 0; l < layers; l++) {
            double u = (l / (double) layers + flow) % 1.0;
            double env = Math.pow(Math.sin(u * Math.PI), 1.2) * (0.5 + 0.5 * u);
            if (env < 0.01) continue;
            double rad = 2.0 + (dist - 2.0) * u;
            int rgb = rgb(u * 0.25);
            for (int i = 0; i < rings; i++) {
                int c0 = Gfx.argb(rgb, base * env * w[i]), c1 = Gfx.argb(rgb, base * env * w[i + 1]);
                double r0 = rad * rr[i], r1 = rad * rr[i + 1];
                double y0 = ey + rad * yy[i], y1 = ey + rad * yy[i + 1];
                for (int j = 0; j < seg; j++) {
                    Gfx.quad(
                            ex + r0 * cosA[j], y0, ez + r0 * sinA[j], c0,
                            ex + r0 * cosA[j + 1], y0, ez + r0 * sinA[j + 1], c0,
                            ex + r1 * cosA[j + 1], y1, ez + r1 * sinA[j + 1], c1,
                            ex + r1 * cosA[j], y1, ez + r1 * sinA[j], c1);
                }
            }
        }
    }
}
