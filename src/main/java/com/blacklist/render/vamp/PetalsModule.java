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

/** Cherry petals, autumn leaves or green leaves tumbling and swaying down to the ground around you. */
final class PetalsModule extends VisualModule {
    private static final int[] AUTUMN = {0xE8742A, 0xC0392B, 0xE0A82E, 0x8C4A1A};
    private static final int[] LEAVES = {0x4C9A2A, 0x7BC043, 0x2F6B1E, 0x9ACD32};

    PetalsModule() {
        super("Petals", "Petals and leaves tumbling down around you.");
        mode("Style", 0, "Sakura", "Autumn", "Leaves", "Custom");
        num("Amount", 140, 20, 600, 10);
        num("Area", 22, 6, 60, 1);
        num("Fall Speed", 1.2, 0.3, 4, 0.1);
        num("Size", 0.13, 0.05, 0.4, 0.01);
        num("Wind", 0.6, 0, 2, 0.1);
        num("Spin", 1.0, 0, 3, 0.1);
        color(255, 170, 200); // Custom style
    }

    private static double wrap(double v, double size) {
        return v - size * Math.floor(v / size);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        int n = (int) v("Amount");
        double A = v("Area"), fall = v("Fall Speed"), size = v("Size"), wind = v("Wind"), spin = v("Spin");
        int style = m("Style");
        BlockPos.Mutable pos = new BlockPos.Mutable();
        final double H = 16;
        for (int i = 0; i < n; i++) {
            long seed = i * 2017L + 5;
            double x0 = Gfx.cx + wrap(Fx.rand(seed, 0) * 2 * A - Gfx.cx, 2 * A) - A;
            double z0 = Gfx.cz + wrap(Fx.rand(seed, 1) * 2 * A - Gfx.cz, 2 * A) - A;
            double d = Math.hypot(x0 - Gfx.cx, z0 - Gfx.cz) / A;
            double fade = 1 - d * d;
            if (fade < 0.03) continue;
            double g = Modules.groundY(level, pos, (int) Math.floor(x0), (int) Math.floor(z0));
            if (Double.isNaN(g)) continue;
            double spd = fall * (0.7 + 0.6 * Fx.rand(seed, 2));
            double T = H / spd;
            double phase = (t / T + Fx.rand(seed, 3)) % 1.0;
            double y = g + H * (1 - phase);
            if (y - g < 0.05) continue;
            double ph = Fx.rand(seed, 4) * 6.28;
            double x = x0 + Math.sin(t * 0.7 + ph) * wind * 1.2 + t * 0.0, z = z0 + Math.cos(t * 0.6 + ph * 1.3) * wind * 1.2;
            int base;
            double sw = Fx.rand(seed, 5);
            switch (style) {
                case 0 -> base = Gfx.mix(0xFFB7D5, 0xFF8FB8, sw * 0.6);
                case 1 -> base = AUTUMN[(int) (sw * AUTUMN.length) % AUTUMN.length];
                case 2 -> base = LEAVES[(int) (sw * LEAVES.length) % LEAVES.length];
                default -> base = rgb(sw * 0.3);
            }
            // tumbling orientation
            double a1 = t * spin * (1 + Fx.rand(seed, 6)) + ph, a2 = t * spin * 0.7 + Fx.rand(seed, 7) * 6.28;
            double nx = Math.sin(a2) * Math.cos(a1), ny = Math.cos(a2), nz = Math.sin(a2) * Math.sin(a1);
            double e1x = ny * 0 - nz * 1, e1y = 0, e1z = nx * 1 - 0; // normal x up
            double el = Math.sqrt(e1x * e1x + e1z * e1z);
            if (el < 1e-3) { e1x = 1; e1z = 0; el = 1; }
            e1x /= el; e1z /= el;
            double e2x = ny * e1z - nz * e1y, e2y = nz * e1x - nx * e1z, e2z = nx * e1y - ny * e1x;
            double s = size * (0.7 + 0.6 * Fx.rand(seed, 8));
            // petal = four triangles from a lighter centre to a kite-shaped outline
            double[][] o = {{0, 1.0}, {0.55, 0}, {0, -0.6}, {-0.55, 0}};
            int cc = Gfx.argb(Gfx.mix(base, 0xFFFFFF, 0.45), 0.95 * fade), ce = Gfx.argb(base, 0.9 * fade);
            for (int k = 0; k < 4; k++) {
                double[] a = o[k], b = o[(k + 1) % 4];
                Gfx.quad(x, y, z, cc,
                        x + (e1x * a[0] + e2x * a[1]) * s, y + (e1y * a[0] + e2y * a[1]) * s, z + (e1z * a[0] + e2z * a[1]) * s, ce,
                        x + (e1x * b[0] + e2x * b[1]) * s, y + (e1y * b[0] + e2y * b[1]) * s, z + (e1z * b[0] + e2z * b[1]) * s, ce,
                        x, y, z, cc);
            }
        }
    }
}
