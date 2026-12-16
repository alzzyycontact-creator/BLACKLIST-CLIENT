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

/** A glowing, translucent cone hat floating on the head, with a gradient (the rim is off). */
final class ChinaHatModule extends VisualModule {
    ChinaHatModule() {
        super("China Hat", "Glowing cone hat on your head.");
        bool("Self", true);
        bool("Others", true);
        num("Size", 0.6, 0.3, 1.2, 0.05);
        num("Height", 0.35, 0.1, 0.9, 0.05);
        num("Opacity", 0.8, 0.1, 1, 0.05);
        num("Spin", 1.0, 0, 4, 0.1);
        num("Offset", 0.0, -0.3, 0.4, 0.02);
        color(255, 80, 160);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        boolean first = mc.options.getPerspective().isFirstPerson();
        Modules.eachPlayer(level, me, pt, b("Self") && !first, b("Others"), (p, fx, fy, fz) -> {
            double top = fy + p.getStandingEyeHeight() + 0.2 + v("Offset");
            hat(fx, top, fz, t);
        });
    }

    void preview(double t) { hat(0,1.82+v("Offset"),0,t); }

    private void hat(double cx, double top, double cz, double t) {
        final int seg = 56;
        double R = v("Size"), H = v("Height"), op = v("Opacity"), spin = v("Spin");
        boolean rim = false;
        double apexY = top + H;
        for (int i = 0; i < seg; i++) {
            double f0 = i / (double) seg, f1 = (i + 1) / (double) seg;
            double a0 = f0 * Math.PI * 2, a1 = f1 * Math.PI * 2;
            // two bright bands rotate around the cone
            double b0 = 0.72 + 0.28 * Math.cos(Math.PI * 2 * (f0 * 2 - t * 0.3 * spin));
            double b1 = 0.72 + 0.28 * Math.cos(Math.PI * 2 * (f1 * 2 - t * 0.3 * spin));
            int c0 = rgb((f0 + t * 0.08 * spin) % 1.0), c1 = rgb((f1 + t * 0.08 * spin) % 1.0);
            double x0 = cx + Math.cos(a0) * R, z0 = cz + Math.sin(a0) * R;
            double x1 = cx + Math.cos(a1) * R, z1 = cz + Math.sin(a1) * R;
            int apex = Gfx.argb(Gfx.mix(c0, 0xFFFFFF, 0.65), op * 0.95);
            Gfx.quad(cx, apexY, cz, apex,
                    x0, top, z0, Gfx.argb(c0, op * 0.6 * b0),
                    x1, top, z1, Gfx.argb(c1, op * 0.6 * b1),
                    cx, apexY, cz, apex);
            if (rim) {
                // bright rim line and a soft outer glow ring
                double ox0 = cx + Math.cos(a0) * R * 1.16, oz0 = cz + Math.sin(a0) * R * 1.16;
                double ox1 = cx + Math.cos(a1) * R * 1.16, oz1 = cz + Math.sin(a1) * R * 1.16;
                Gfx.quad(x0, top, z0, Gfx.argb(c0, op * 0.85 * b0), ox0, top, oz0, Gfx.argb(c0, 0),
                        ox1, top, oz1, Gfx.argb(c1, 0), x1, top, z1, Gfx.argb(c1, op * 0.85 * b1));
                Gfx.line(x0, top, z0, x1, top, z1, 0.018, Gfx.mix(c0, 0xFFFFFF, 0.5), op * 0.95, op * 0.95);
            }
        }
    }
}
