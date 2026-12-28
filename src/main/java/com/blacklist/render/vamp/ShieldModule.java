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

/** An energy bubble around a player: glassy fresnel rim, glowing grid lines and a pulse that sweeps over it. */
final class ShieldModule extends VisualModule {
    ShieldModule() {
        super("Shield", "Energy bubble around you.");
        bool("Self", true);
        bool("Others", true);
        num("Radius", 1.5, 0.9, 3.5, 0.05);
        num("Opacity", 0.8, 0.1, 1, 0.05);
        num("Spin", 0.4, 0, 2, 0.05);
        bool("Lines", true);
        bool("Pulse", true);
        bool("First Person", false); // show your own shield from the inside
        color(80, 200, 255);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        boolean first = mc.options.getPerspective().isFirstPerson();
        Modules.eachPlayer(level, me, pt, b("Self") && (!first || b("First Person")), b("Others"),
                (p, fx, fy, fz) -> sphere(fx, fy + 0.9, fz, t));
    }

    private void sphere(double cx, double cy, double cz, double t) {
        final int LAT = 12, LON = 24;
        double R = v("Radius"), op = v("Opacity"), rot = t * v("Spin");
        boolean lines = b("Lines"), pulse = b("Pulse");
        double waveLat = -Math.PI / 2 + Math.PI * ((t * 0.35) % 1.0);
        double[][][] pos = new double[LAT + 1][LON + 1][];
        double[][] al = new double[LAT + 1][LON + 1];
        int[][] col = new int[LAT + 1][LON + 1];
        for (int i = 0; i <= LAT; i++) {
            double lat = -Math.PI / 2 + Math.PI * i / LAT;
            for (int j = 0; j <= LON; j++) {
                double lon = Math.PI * 2 * j / LON + rot;
                double nx = Math.cos(lat) * Math.cos(lon), ny = Math.sin(lat), nz = Math.cos(lat) * Math.sin(lon);
                double x = cx + nx * R, y = cy + ny * R, z = cz + nz * R;
                pos[i][j] = new double[]{x, y, z};
                // fresnel: opaque at the silhouette, glassy in the middle
                double vx = Gfx.cx - x, vy = Gfx.cy - y, vz = Gfx.cz - z;
                double vl = Math.max(1e-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
                double dot = Math.abs((nx * vx + ny * vy + nz * vz) / vl);
                double fres = Math.pow(1 - dot, 2.2);
                double a = 0.08 + 0.8 * fres;
                if (pulse) a += 0.45 * Math.exp(-Math.pow((lat - waveLat) / 0.2, 2));
                al[i][j] = Math.min(1, a) * op;
                col[i][j] = rgb(((j % LON) / (double) LON) * 0.4);
            }
        }
        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                double[] a = pos[i][j], b = pos[i][j + 1], c = pos[i + 1][j + 1], d = pos[i + 1][j];
                Gfx.quad(a[0], a[1], a[2], Gfx.argb(col[i][j], al[i][j] * 0.55),
                        b[0], b[1], b[2], Gfx.argb(col[i][j + 1], al[i][j + 1] * 0.55),
                        c[0], c[1], c[2], Gfx.argb(col[i + 1][j + 1], al[i + 1][j + 1] * 0.55),
                        d[0], d[1], d[2], Gfx.argb(col[i + 1][j], al[i + 1][j] * 0.55));
                if (lines) {
                    int edge = Gfx.mix(col[i][j], 0xFFFFFF, 0.5);
                    if (j % 2 == 0) Gfx.line(a[0], a[1], a[2], d[0], d[1], d[2], 0.01, edge, al[i][j] * 0.9, al[i + 1][j] * 0.9);
                    if (i > 0 && i < LAT) Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], 0.01, edge, al[i][j] * 0.9, al[i][j + 1] * 0.9);
                }
            }
        }
    }
}
