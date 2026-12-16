package com.blacklist.render.vamp;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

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

/** A burst of clean, crisp stars where you hit something. */
final class HitParticlesModule extends VisualModule {
    private static class Star {
        double ox, oy, oz, vx, vy, vz, spin, phase, size, life;
        final long born = System.currentTimeMillis();
        double colorPhase;
    }

    private final List<Star> stars = new ArrayList<>();
    private final Random rnd = new Random();
    private boolean wasDown = false;

    @Override public void reset() { stars.clear();wasDown=false; }

    HitParticlesModule() {
        super("Hit Particles", "Clean stars burst out where you hit.");
        mode("Style", 0, "4 Point", "5 Point", "Sparkle");
        num("Count", 10, 1, 30, 1);
        num("Size", 0.22, 0.06, 0.8, 0.02);
        num("Speed", 1.0, 0.2, 3, 0.1);
        num("Lifetime", 0.9, 0.3, 2.5, 0.1);
        num("Gravity", 0.5, 0, 2, 0.1);
        bool("Spin", true);
        bool("Glow", true);
        color(255, 215, 80);
    }

    @Override
    public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p) {
        // every attack click on a living target = one burst (no waiting for damage / invulnerability)
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasDown && mc.targetedEntity instanceof LivingEntity le && le != p) {
            Vec3d at = mc.crosshairTarget != null ? mc.crosshairTarget.getPos()
                    : new Vec3d(le.getX(), le.getY(), le.getZ()).add(0, le.getHeight() * 0.6, 0);
            burst(at);
        }
        wasDown = down;
    }

    private void burst(Vec3d at) {
        int n = (int) v("Count");
        double sp = v("Speed");
        for (int i = 0; i < n; i++) {
            Star s = new Star();
            s.ox = at.x; s.oy = at.y; s.oz = at.z;
            double az = rnd.nextDouble() * Math.PI * 2;
            double el = (rnd.nextDouble() * 1.2 - 0.25) * Math.PI / 2;
            double speed = (1.2 + rnd.nextDouble() * 2.4) * sp;
            s.vx = Math.cos(az) * Math.cos(el) * speed;
            s.vy = Math.sin(el) * speed + 0.8 * sp;
            s.vz = Math.sin(az) * Math.cos(el) * speed;
            s.spin = (rnd.nextDouble() - 0.5) * 8;
            s.phase = rnd.nextDouble() * Math.PI * 2;
            s.size = v("Size") * (0.6 + rnd.nextDouble() * 0.8);
            s.life = v("Lifetime") * (0.7 + rnd.nextDouble() * 0.6);
            s.colorPhase = rnd.nextDouble() * 0.3;
            stars.add(s);
        }
        while (stars.size() > 400) stars.remove(0);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
        if (stars.isEmpty()) return;
        long now = System.currentTimeMillis();
        double g = v("Gravity"), spinOn = b("Spin") ? 1 : 0;
        int style = m("Style");
        int points = style == 1 ? 5 : 4;
        double inner = style == 0 ? 0.42 : style == 1 ? 0.42 : 0.17;
        Iterator<Star> it = stars.iterator();
        while (it.hasNext()) {
            Star s = it.next();
            double age = (now - s.born) / 1000.0;
            if (age >= s.life) { it.remove(); continue; }
            double f = age / s.life;
            double drag = 1 - 0.55 * f;
            double x = s.ox + s.vx * age * drag, z = s.oz + s.vz * age * drag;
            double y = s.oy + s.vy * age * drag - 0.5 * g * 3.0 * age * age;
            double pop = Math.min(1, age / (s.life * 0.12));          // quick grow-in
            double size = s.size * (0.4 + 0.6 * pop) * (1 - 0.65 * f);  // shrinks as it fades
            double alpha = Math.pow(1 - f, 1.1) * Math.min(1, pop * 1.5);
            Vec3d[] ax = Fx.axes(x, y, z);
            double rot = s.phase + spinOn * s.spin * age;
            int rgb = rgb(s.colorPhase);
            if (b("Glow")) Fx.disc(x, y, z, ax[0], ax[1], size * 2.4, rgb, alpha * 0.28, 12);
            star(x, y, z, ax[0], ax[1], rot, size, size * inner, points, rgb, alpha);
            star(x, y, z, ax[0], ax[1], rot, size * 0.5, size * 0.5 * inner, points, 0xFFFFFF, alpha * 0.9);
        }
    }

    /** Solid, crisp star: triangle fan from the centre to alternating outer / inner points. */
    static void star(double cx, double cy, double cz, Vec3d r, Vec3d u, double rot,
                             double outer, double inner, int points, int rgb, double alpha) {
        if (alpha < 0.01 || outer < 0.005) return;
        int c = Gfx.argb(rgb, alpha);
        int n = points * 2;
        for (int i = 0; i < n; i++) {
            double a0 = rot + i * Math.PI / points, a1 = rot + (i + 1) * Math.PI / points;
            double r0 = (i % 2 == 0) ? outer : inner, r1 = ((i + 1) % 2 == 0) ? outer : inner;
            double x0 = Math.cos(a0) * r0, y0 = Math.sin(a0) * r0, x1 = Math.cos(a1) * r1, y1 = Math.sin(a1) * r1;
            Gfx.quad(cx, cy, cz, c,
                    cx + r.x * x0 + u.x * y0, cy + r.y * x0 + u.y * y0, cz + r.z * x0 + u.z * y0, c,
                    cx + r.x * x1 + u.x * y1, cy + r.y * x1 + u.y * y1, cz + r.z * x1 + u.z * y1, c,
                    cx, cy, cz, c);
        }
    }
}
