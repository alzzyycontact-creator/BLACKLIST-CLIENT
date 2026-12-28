package com.blacklist.render.vamp;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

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
 * A PNG baked into a grid of vertex alphas, drawn as smooth coloured quads through Gfx.
 * (White-on-transparent images like the reticle and the firefly head work best.)
 */
public final class Sprite {
    private final int n;
    private final float[][] a; // (n+1) x (n+1) alpha at each lattice point

    private Sprite(int n, float[][] a) {
        this.n = n;
        this.a = a;
    }

    public static Sprite load(String resource, int n) {
        try (InputStream in = Sprite.class.getResourceAsStream(resource)) {
            if (in != null) {
                BufferedImage img = ImageIO.read(in);
                if (img != null) return bake(img, n);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return fallbackDisc(n);
    }

    private static Sprite bake(BufferedImage img, int n) {
        int w = img.getWidth(), h = img.getHeight();
        boolean hasAlpha = img.getColorModel().hasAlpha();
        float[][] a = new float[n + 1][n + 1];
        for (int j = 0; j <= n; j++) {
            for (int i = 0; i <= n; i++) {
                int x0 = (int) Math.max(0, Math.floor((i - 0.5) * w / n)), x1 = (int) Math.min(w - 1, Math.ceil((i + 0.5) * w / n));
                int y0 = (int) Math.max(0, Math.floor((j - 0.5) * h / n)), y1 = (int) Math.min(h - 1, Math.ceil((j + 0.5) * h / n));
                int stepX = Math.max(1, (x1 - x0) / 6), stepY = Math.max(1, (y1 - y0) / 6);
                double sum = 0;
                int cnt = 0;
                for (int y = y0; y <= y1; y += stepY) {
                    for (int x = x0; x <= x1; x += stepX) {
                        int argb = img.getRGB(x, y);
                        double v;
                        if (hasAlpha) v = (argb >>> 24) / 255.0;
                        else v = (((argb >> 16) & 255) + ((argb >> 8) & 255) + (argb & 255)) / (3 * 255.0);
                        sum += v;
                        cnt++;
                    }
                }
                a[j][i] = cnt == 0 ? 0 : (float) (sum / cnt);
            }
        }
        return new Sprite(n, a);
    }

    private static Sprite fallbackDisc(int n) {
        float[][] a = new float[n + 1][n + 1];
        for (int j = 0; j <= n; j++) {
            for (int i = 0; i <= n; i++) {
                double dx = i * 2.0 / n - 1, dy = j * 2.0 / n - 1;
                a[j][i] = (float) Math.max(0, 1 - Math.sqrt(dx * dx + dy * dy));
            }
        }
        return new Sprite(n, a);
    }

    /**
     * Draws the sprite centred on (cx,cy,cz). r and u are the (unit) right/up axes of the plane,
     * half = half size in blocks, rot = rotation in radians inside that plane.
     */
    public void draw(double cx, double cy, double cz, Vec3d r, Vec3d u, double half, double rot, int rgb, double alpha) {
        if (alpha < 0.01) return;
        double c = Math.cos(rot), s = Math.sin(rot);
        double rx = r.x * c + u.x * s, ry = r.y * c + u.y * s, rz = r.z * c + u.z * s;
        double ux = -r.x * s + u.x * c, uy = -r.y * s + u.y * c, uz = -r.z * s + u.z * c;
        for (int j = 0; j < n; j++) {
            double v0 = (1 - 2.0 * j / n) * half, v1 = (1 - 2.0 * (j + 1) / n) * half;
            for (int i = 0; i < n; i++) {
                float a00 = a[j][i], a10 = a[j][i + 1], a11 = a[j + 1][i + 1], a01 = a[j + 1][i];
                if (Math.max(Math.max(a00, a10), Math.max(a11, a01)) * alpha < 0.01) continue;
                double h0 = (2.0 * i / n - 1) * half, h1 = (2.0 * (i + 1) / n - 1) * half;
                Gfx.quad(
                        cx + rx * h0 + ux * v0, cy + ry * h0 + uy * v0, cz + rz * h0 + uz * v0, Gfx.argb(rgb, a00 * alpha),
                        cx + rx * h1 + ux * v0, cy + ry * h1 + uy * v0, cz + rz * h1 + uz * v0, Gfx.argb(rgb, a10 * alpha),
                        cx + rx * h1 + ux * v1, cy + ry * h1 + uy * v1, cz + rz * h1 + uz * v1, Gfx.argb(rgb, a11 * alpha),
                        cx + rx * h0 + ux * v1, cy + ry * h0 + uy * v1, cz + rz * h0 + uz * v1, Gfx.argb(rgb, a01 * alpha));
            }
        }
    }
}
