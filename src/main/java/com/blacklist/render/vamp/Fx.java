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

/** Shared drawing helpers built on Gfx. */
public final class Fx {
    public static final Vec3d VIEW_RIGHT = new Vec3d(1, 0, 0);
    public static final Vec3d VIEW_UP = new Vec3d(0, 1, 0);

    private Fx() {}

    /** Deterministic hash random in [0,1). */
    public static double rand(long seed, int k) {
        long z = seed + (k + 1) * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * (1.0 / (1L << 53));
    }

    /** Camera-facing right/up unit vectors for a point in the world (world render pass only). */
    public static Vec3d[] axes(double px, double py, double pz) {
        Vec3d d = new Vec3d(px - Gfx.cx, py - Gfx.cy, pz - Gfx.cz);
        if (d.length() < 1e-4) d = new Vec3d(0, 0, 1);
        d = d.normalize();
        Vec3d r = d.crossProduct(new Vec3d(0, 1, 0));
        if (r.length() < 1e-3) r = new Vec3d(1, 0, 0);
        r = r.normalize();
        return new Vec3d[]{r, r.crossProduct(d).normalize()};
    }

    /** Radial gradient disc: alpha aCenter in the middle, 0 at the edge. */
    public static void disc(double cx, double cy, double cz, Vec3d r, Vec3d u, double rad, int rgb, double aCenter, int seg) {
        if (aCenter < 0.004) return;
        int cc = Gfx.argb(rgb, aCenter), ce = Gfx.argb(rgb, 0);
        for (int j = 0; j < seg; j++) {
            double a0 = Math.PI * 2 * j / seg, a1 = Math.PI * 2 * (j + 1) / seg;
            double c0 = Math.cos(a0) * rad, s0 = Math.sin(a0) * rad, c1 = Math.cos(a1) * rad, s1 = Math.sin(a1) * rad;
            Gfx.quad(cx, cy, cz, cc,
                    cx + r.x * c0 + u.x * s0, cy + r.y * c0 + u.y * s0, cz + r.z * c0 + u.z * s0, ce,
                    cx + r.x * c1 + u.x * s1, cy + r.y * c1 + u.y * s1, cz + r.z * c1 + u.z * s1, ce,
                    cx, cy, cz, cc);
        }
    }

    /** Soft round glow: three layered gradient discs. */
    public static void glow(double cx, double cy, double cz, Vec3d r, Vec3d u, double rad, int rgb, double a) {
        disc(cx, cy, cz, r, u, rad, rgb, a * 0.22, 20);
        disc(cx, cy, cz, r, u, rad * 0.62, rgb, a * 0.30, 20);
        disc(cx, cy, cz, r, u, rad * 0.30, Gfx.mix(rgb, 0xFFFFFF, 0.5), a * 0.40, 16);
    }

    /**
     * A glowing point of light (firefly, spark): white-hot centre, coloured body, soft halo.
     * size = core radius in blocks, glow = halo strength (0 = core only), a = overall brightness.
     */
    public static void firefly(double x, double y, double z, double size, int rgb, double glow, double a) {
        if (a < 0.01 || size <= 0) return;
        Vec3d[] ax = axes(x, y, z);
        if (glow > 0) {
            disc(x, y, z, ax[0], ax[1], size * 8.0, rgb, Math.min(1, 0.13 * glow * a), 18);
            disc(x, y, z, ax[0], ax[1], size * 3.2, rgb, Math.min(1, 0.38 * glow * a), 16);
        }
        disc(x, y, z, ax[0], ax[1], size * 1.25, Gfx.mix(rgb, 0xFFFFFF, 0.45), Math.min(1, 0.9 * a), 14);
        disc(x, y, z, ax[0], ax[1], size * 0.55, 0xFFFFFF, Math.min(1, a), 10);
    }

    /** Tall halo: transparent in the middle, brightest near 60% of the radius, fading out at the edge. */
    public static void ellipse(double cx, double cy, double cz, Vec3d hx, Vec3d vy, double rx, double ry, int rgb, double aMid) {
        final int seg = 28;
        final double mid = 0.6;
        int cm = Gfx.argb(rgb, aMid), c0 = Gfx.argb(rgb, aMid * 0.25), ce = Gfx.argb(rgb, 0);
        for (int j = 0; j < seg; j++) {
            double a0 = Math.PI * 2 * j / seg, a1 = Math.PI * 2 * (j + 1) / seg;
            double ca0 = Math.cos(a0), sa0 = Math.sin(a0), ca1 = Math.cos(a1), sa1 = Math.sin(a1);
            double[] m0 = pt(cx, cy, cz, hx, vy, ca0 * rx * mid, sa0 * ry * mid), m1 = pt(cx, cy, cz, hx, vy, ca1 * rx * mid, sa1 * ry * mid);
            double[] e0 = pt(cx, cy, cz, hx, vy, ca0 * rx, sa0 * ry), e1 = pt(cx, cy, cz, hx, vy, ca1 * rx, sa1 * ry);
            Gfx.quad(cx, cy, cz, c0, m0[0], m0[1], m0[2], cm, m1[0], m1[1], m1[2], cm, cx, cy, cz, c0);
            Gfx.quad(m0[0], m0[1], m0[2], cm, e0[0], e0[1], e0[2], ce, e1[0], e1[1], e1[2], ce, m1[0], m1[1], m1[2], cm);
        }
    }

    /** Thin glowing elliptical outline (thick = fraction of the radius). */
    public static void ellipseRing(double cx, double cy, double cz, Vec3d hx, Vec3d vy, double rx, double ry, int rgb, double a, double thick) {
        final int seg = 40;
        int cm = Gfx.argb(rgb, a), ce = Gfx.argb(rgb, 0);
        double in = 1 - thick, midf = 1 - thick * 0.5;
        for (int j = 0; j < seg; j++) {
            double a0 = Math.PI * 2 * j / seg, a1 = Math.PI * 2 * (j + 1) / seg;
            double ca0 = Math.cos(a0), sa0 = Math.sin(a0), ca1 = Math.cos(a1), sa1 = Math.sin(a1);
            double[] i0 = pt(cx, cy, cz, hx, vy, ca0 * rx * in, sa0 * ry * in), i1 = pt(cx, cy, cz, hx, vy, ca1 * rx * in, sa1 * ry * in);
            double[] m0 = pt(cx, cy, cz, hx, vy, ca0 * rx * midf, sa0 * ry * midf), m1 = pt(cx, cy, cz, hx, vy, ca1 * rx * midf, sa1 * ry * midf);
            double[] o0 = pt(cx, cy, cz, hx, vy, ca0 * rx, sa0 * ry), o1 = pt(cx, cy, cz, hx, vy, ca1 * rx, sa1 * ry);
            Gfx.quad(i0[0], i0[1], i0[2], ce, m0[0], m0[1], m0[2], cm, m1[0], m1[1], m1[2], cm, i1[0], i1[1], i1[2], ce);
            Gfx.quad(m0[0], m0[1], m0[2], cm, o0[0], o0[1], o0[2], ce, o1[0], o1[1], o1[2], ce, m1[0], m1[1], m1[2], cm);
        }
    }

    private static double[] pt(double cx, double cy, double cz, Vec3d h, Vec3d v, double x, double y) {
        return new double[]{cx + h.x * x + v.x * y, cy + h.y * x + v.y * y, cz + h.z * x + v.z * y};
    }
}
