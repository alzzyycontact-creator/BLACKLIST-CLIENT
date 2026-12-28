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

/** Warm glowing sky lanterns drifting upward, flickering and swaying, with soft halos. */
final class LanternsModule extends VisualModule {
    LanternsModule() {
        super("Lanterns", "Glowing sky lanterns drifting upward.");
        num("Amount", 22, 3, 80, 1);
        num("Area", 24, 8, 60, 1);
        num("Rise Speed", 1.0, 0.2, 3, 0.1);
        num("Size", 0.35, 0.15, 1.0, 0.01);
        num("Glow", 1.0, 0, 2, 0.1);
        color(255, 170, 70);
    }

    private static double wrap(double v, double size) {
        return v - size * Math.floor(v / size);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        int n = (int) v("Amount");
        double A = v("Area"), rise = v("Rise Speed"), size = v("Size"), glow = v("Glow");
        final double H = 46;
        for (int i = 0; i < n; i++) {
            long seed = i * 4099L + 9;
            double x0 = Gfx.cx + wrap(Fx.rand(seed, 0) * 2 * A - Gfx.cx, 2 * A) - A;
            double z0 = Gfx.cz + wrap(Fx.rand(seed, 1) * 2 * A - Gfx.cz, 2 * A) - A;
            double speed = rise * (0.8 + 0.4 * Fx.rand(seed, 2));
            double u = wrap(Fx.rand(seed, 3) * H + t * speed - (Gfx.cy - 6), H);      // 0..H above the start height
            double y = Gfx.cy - 6 + u;
            double env = Math.sin(Math.PI * u / H);                                   // fade in near the ground and out up high
            double d = Math.hypot(x0 - Gfx.cx, z0 - Gfx.cz) / A;
            double fade = (1 - d * d) * Math.pow(env, 0.6);
            if (fade < 0.03) continue;
            double ph = Fx.rand(seed, 4) * 6.28;
            double x = x0 + Math.sin(t * 0.4 + ph) * 1.5, z = z0 + Math.cos(t * 0.35 + ph) * 1.5;
            double flick = 0.85 + 0.15 * Math.sin(t * 7 + ph * 3) * Math.sin(t * 3.1 + ph);
            int rgb = rgb(Fx.rand(seed, 5) * 0.3);
            double s = size * (0.8 + 0.4 * Fx.rand(seed, 6));
            body(x, y, z, s, t * 0.3 + ph, rgb, fade * flick);
            Vec3d[] ax = Fx.axes(x, y, z);
            Fx.glow(x, y, z, ax[0], ax[1], s * 4.5, rgb, Math.min(1, 0.7 * glow) * fade * flick);
        }
    }

    /** Paper-lantern body: bright at the bottom (the flame), dimmer towards the top. */
    private void body(double x, double y, double z, double s, double rot, int rgb, double a) {
        double w = s * 0.6, h = s * 0.9;
        double c = Math.cos(rot), sn = Math.sin(rot);
        double[][] corner = new double[4][];
        double[][] o = {{-w, -w}, {w, -w}, {w, w}, {-w, w}};
        for (int k = 0; k < 4; k++) corner[k] = new double[]{x + o[k][0] * c - o[k][1] * sn, z + o[k][0] * sn + o[k][1] * c};
        int bottom = Gfx.argb(Gfx.mix(rgb, 0xFFFFFF, 0.55), a * 0.95), topC = Gfx.argb(rgb, a * 0.6);
        for (int k = 0; k < 4; k++) {
            double[] p = corner[k], q = corner[(k + 1) % 4];
            Gfx.quad(p[0], y - h, p[1], bottom, q[0], y - h, q[1], bottom, q[0] * 0.8 + x * 0.2, y + h, q[1] * 0.8 + z * 0.2, topC, p[0] * 0.8 + x * 0.2, y + h, p[1] * 0.8 + z * 0.2, topC);
        }
        // glowing underside and a dim lid
        Gfx.quad(corner[0][0], y - h, corner[0][1], bottom, corner[1][0], y - h, corner[1][1], bottom,
                corner[2][0], y - h, corner[2][1], bottom, corner[3][0], y - h, corner[3][1], bottom);
        int lid = Gfx.argb(rgb, a * 0.45);
        Gfx.quad(corner[0][0] * 0.8 + x * 0.2, y + h, corner[0][1] * 0.8 + z * 0.2, lid, corner[1][0] * 0.8 + x * 0.2, y + h, corner[1][1] * 0.8 + z * 0.2, lid,
                corner[2][0] * 0.8 + x * 0.2, y + h, corner[2][1] * 0.8 + z * 0.2, lid, corner[3][0] * 0.8 + x * 0.2, y + h, corner[3][1] * 0.8 + z * 0.2, lid);
    }
}
