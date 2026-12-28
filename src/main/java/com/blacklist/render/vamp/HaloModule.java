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

/** A glowing angel halo floating above the head, gently bobbing and tilting, with orbiting sparkles. */
final class HaloModule extends VisualModule {
    HaloModule() {
        super("Halo", "Glowing halo floating above your head.");
        bool("Self", true);
        bool("Others", true);
        num("Size", 1.0, 0.5, 2, 0.05);
        num("Height", 0.42, 0.1, 1.0, 0.02);
        num("Width", 0.07, 0.02, 0.2, 0.01);
        num("Opacity", 0.9, 0.1, 1, 0.05);
        bool("Bob", true);
        bool("Sparkles", true);
        color(255, 225, 120);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        boolean first = mc.options.getPerspective().isFirstPerson();
        Modules.eachPlayer(level, me, pt, b("Self") && !first, b("Others"), (p, fx, fy, fz) -> {
            double cy = fy + p.getStandingEyeHeight() + v("Height") + (b("Bob") ? 0.04 * Math.sin(t * 2.0 + p.getId()) : 0);
            ring(fx, cy, fz, t);
        });
    }

    void preview(double t) { ring(0,1.62+v("Height"),0,t); }

    private void ring(double cx, double cy, double cz, double t) {
        final int seg = 56;
        double R = 0.34 * v("Size"), w = v("Width"), op = v("Opacity");
        double tau = 0.1 * Math.sin(t * 1.3);
        double st = Math.sin(tau), ct = Math.cos(tau);
        for (int i = 0; i < seg; i++) {
            double f0 = i / (double) seg, f1 = (i + 1) / (double) seg;
            double a0 = f0 * Math.PI * 2, a1 = f1 * Math.PI * 2;
            double br0 = 0.65 + 0.35 * Math.cos(Math.PI * 2 * (f0 - t * 0.25));
            double br1 = 0.65 + 0.35 * Math.cos(Math.PI * 2 * (f1 - t * 0.25));
            int c0 = rgb(f0 * 0.3), c1 = rgb(f1 * 0.3);
            // soft inner halo, bright core strip, soft outer halo
            double[] r = {R - w * 3, R - w, R, R + w, R + w * 3};
            double[] al = {0, 0.28, 1.0, 0.28, 0};
            for (int k = 0; k < 4; k++) {
                double[] pa0 = pos(cx, cy, cz, a0, r[k], st, ct), pa1 = pos(cx, cy, cz, a1, r[k], st, ct);
                double[] pb0 = pos(cx, cy, cz, a0, r[k + 1], st, ct), pb1 = pos(cx, cy, cz, a1, r[k + 1], st, ct);
                Gfx.quad(pa0[0], pa0[1], pa0[2], Gfx.argb(c0, op * br0 * al[k]),
                        pa1[0], pa1[1], pa1[2], Gfx.argb(c1, op * br1 * al[k]),
                        pb1[0], pb1[1], pb1[2], Gfx.argb(c1, op * br1 * al[k + 1]),
                        pb0[0], pb0[1], pb0[2], Gfx.argb(c0, op * br0 * al[k + 1]));
            }
            double[] q0 = pos(cx, cy, cz, a0, R, st, ct), q1 = pos(cx, cy, cz, a1, R, st, ct);
            Gfx.line(q0[0], q0[1], q0[2], q1[0], q1[1], q1[2], 0.012, Gfx.mix(c0, 0xFFFFFF, 0.65), op * br0, op * br1);
        }
        if (b("Sparkles")) {
            for (int k = 0; k < 3; k++) {
                double a = t * 0.8 + k * Math.PI * 2 / 3;
                double[] q = pos(cx, cy, cz, a, R, st, ct);
                double tw = 0.5 + 0.5 * Math.sin(t * 4 + k * 2);
                Vec3d[] ax = Fx.axes(q[0], q[1], q[2]);
                double sz = 0.06 * v("Size") * (0.6 + 0.6 * tw);
                Fx.disc(q[0], q[1], q[2], ax[0], ax[1], sz * 3, rgb(0.1), op * 0.35 * tw, 10);
                HitParticlesModule.star(q[0], q[1], q[2], ax[0], ax[1], t * 0.7, sz, sz * 0.2, 4, 0xFFFFFF, op * tw);
            }
        }
    }

    private static double[] pos(double cx, double cy, double cz, double a, double r, double st, double ct) {
        return new double[]{cx + Math.cos(a) * r, cy + Math.sin(a) * r * st, cz + Math.sin(a) * r * ct};
    }
}
