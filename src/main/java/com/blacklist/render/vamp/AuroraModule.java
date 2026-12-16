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

/** Flowing aurora curtains across the sky, optionally with twinkling stars. */
final class AuroraModule extends VisualModule {
    private static final double RAD = 150;
    private double cx, cy, cz;

    AuroraModule() {
        super("Aurora", "Flowing aurora curtains in the sky.");
        num("Bands", 3, 1, 5, 1);
        num("Intensity", 1.0, 0.1, 1.0, 0.05);
        num("Speed", 1.0, 0.1, 3.0, 0.1);
        num("Scale", 1.1, 0.5, 3.0, 0.05);
        num("Elevation", 12, 0, 40, 1);
        bool("Stars", true);
        color(121, 230, 255);
    }

    private double[] P(double az, double el) {
        double ce = Math.cos(el);
        return new double[]{cx + RAD * ce * Math.cos(az), cy + RAD * Math.sin(el), cz + RAD * ce * Math.sin(az)};
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        cx = Gfx.cx; cy = Gfx.cy; cz = Gfx.cz;
        double inten = v("Intensity"), sp = v("Speed"), scale = v("Scale"), elev = v("Elevation");
        int bands = (int) v("Bands");
        int c1 = rgb(0), c2 = Gfx.mix(c1, 0xFF7AE6, 0.75);
        final int seg = 96, vs = 6;
        for (int k = 0; k < bands; k++) {
            double base = Math.toRadians(elev + k * 9), span = Math.toRadians(26) * scale;
            double[][] el = new double[seg + 1][vs + 1], al = new double[seg + 1][vs + 1];
            int[] col = new int[seg + 1];
            for (int s = 0; s <= seg; s++) {
                double az = Math.PI * 2 * s / seg;
                double wave = 0.85 + 0.15 * Math.sin(az * 4 + t * sp * 0.5 + k);
                double bright = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(az * 5 + t * sp * 0.6 + k * 2));
                col[s] = Gfx.mix(c1, c2, 0.5 + 0.5 * Math.sin(az * 2 + k + t * 0.2 * sp));
                for (int v = 0; v <= vs; v++) {
                    double f = v / (double) vs;
                    el[s][v] = base + span * f * wave + 0.04 * Math.sin(az * 7 + t * sp * 0.7 + k * 3);
                    al[s][v] = inten * 0.4 * Math.pow(1 - f, 1.5) * bright * Math.min(1, f * 8 + 0.2);
                }
            }
            for (int s = 0; s < seg; s++) {
                double a0 = Math.PI * 2 * s / seg, a1 = Math.PI * 2 * (s + 1) / seg;
                for (int v = 0; v < vs; v++) {
                    double[] p00 = P(a0, el[s][v]), p10 = P(a1, el[s + 1][v]), p11 = P(a1, el[s + 1][v + 1]), p01 = P(a0, el[s][v + 1]);
                    Gfx.quad(p00[0], p00[1], p00[2], Gfx.argb(col[s], al[s][v]),
                            p10[0], p10[1], p10[2], Gfx.argb(col[s + 1], al[s + 1][v]),
                            p11[0], p11[1], p11[2], Gfx.argb(col[s + 1], al[s + 1][v + 1]),
                            p01[0], p01[1], p01[2], Gfx.argb(col[s], al[s][v + 1]));
                }
            }
        }
        if (b("Stars")) {
            for (int i = 0; i < 260; i++) {
                double az = Fx.rand(i, 0) * Math.PI * 2, e = Math.asin(0.05 + 0.95 * Fx.rand(i, 1));
                double size = 0.4 + Math.pow(Fx.rand(i, 2), 3) * 0.9;
                double tw = 0.4 + 0.6 * (0.5 + 0.5 * Math.sin(t * (1 + Fx.rand(i, 3) * 2.5) + Fx.rand(i, 4) * 6.28));
                double[] pp = P(az, e);
                Vec3d[] ax = Fx.axes(pp[0], pp[1], pp[2]);
                Fx.disc(pp[0], pp[1], pp[2], ax[0], ax[1], size, 0xFFFFFF, inten * tw * 0.9, 6);
            }
        }
    }
}
