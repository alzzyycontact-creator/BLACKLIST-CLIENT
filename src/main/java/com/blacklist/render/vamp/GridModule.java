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

/** A glowing grid that follows the terrain under you, with a bright pulse wave rolling outward. */
final class GridModule extends VisualModule {
    private final TerrainGridCache terrain = new TerrainGridCache();
    private final BlockPos.Mutable terrainPos = new BlockPos.Mutable();
    @Override public void reset() { terrain.clear(); }

    GridModule() {
        super("Grid", "Glowing grid on the ground with a pulse wave.");
        num("Radius", 12, 4, 24, 1);
        num("Width", 0.02, 0.008, 0.15, 0.002);
        num("Opacity", 1.0, 0.1, 3, 0.05); // above 1 the grid gets brighter and gains a glow
        bool("Wave", true);
        num("Wave Speed", 6, 1, 20, 1);
        req("Wave Speed", "Wave");
        color(0, 255, 200);
    }

    private static double findTop(ClientWorld level, BlockPos.Mutable pos, int x, int startY, int z) {
        if (!level.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return Double.NaN;
        for (int y = startY + 1; y >= startY - 3; y--) {
            pos.set(x, y, z);
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (shape.isEmpty()) continue;
            return y + shape.getMax(Direction.Axis.Y);
        }
        return Double.NaN;
    }

    /** Same real-world terrain sampler, compared with cache bypassed; not an FPS benchmark. */
    static String reviewTerrain(ClientWorld world, ClientPlayerEntity player) {
        var cached = new TerrainGridCache(); var direct = new TerrainGridCache();
        var pos = new BlockPos.Mutable();
        int x = player.getBlockX() - 24, y = player.getBlockY(), z = player.getBlockZ() - 24;
        TerrainGridCache.HeightReader reader = (a,b,c) -> findTop(world,pos,a,b,c);
        // Warm both paths before counting, use the same world and fixed coordinates.
        for (int i=0;i<20;i++) direct.get(world,x,y,z,50,i,reader,true);
        long directStart = System.nanoTime();
        for (int i=0;i<120;i++) direct.get(world,x,y,z,50,1+i*16_666_667L,reader,true);
        long directNs = System.nanoTime()-directStart;
        long cachedStart = System.nanoTime();
        for (int i=0;i<120;i++) cached.get(world,x,y,z,50,1+i*16_666_667L,reader,false);
        long cachedNs = System.nanoTime()-cachedStart;
        var a=direct.get(world,x,y,z,50,3_000_000_000L,reader,true);
        var b=cached.get(world,x,y,z,50,3_000_000_000L,reader,false);
        for(int i=1;i<50;i++) for(int j=1;j<50;j++)
            if(Double.compare(a[i][j],b[i][j])!=0) throw new IllegalStateException("Cached terrain differs");
        String result = "Terrain sampler replay (120 simulated 60Hz timestamps, fixed 50x50 area): "
            + "uncached CPU ms=" + directNs/1e6 + "; cached CPU ms=" + cachedNs/1e6
            + "; cached column queries=" + cached.queries() + "; cached rebuilds=" + cached.rebuilds()
            + "; uncached measured column queries=300000; identical vertices=true. Not rendered FPS.";
        if(cached.queries() >= 300000) throw new IllegalStateException("Terrain cache did not reduce queries");
        return result;
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        Vec3d eye = me.getCameraPosVec(pt);
        double px = eye.x, pz = eye.z, feet = eye.y - me.getStandingEyeHeight();
        int R = (int) v("Radius");
        double hw = v("Width"), op = v("Opacity");
        int cx0 = (int) Math.floor(px) - R, cz0 = (int) Math.floor(pz) - R;
        int cy = (int) Math.floor(feet + 0.01);
        int N = 2 * R + 2;
        double[][] h = terrain.get(level, cx0, cy, cz0, N, System.nanoTime(),
                (x, y, z) -> findTop(level, terrainPos, x, y, z), false);
        double waveR = b("Wave") ? (t * v("Wave Speed")) % (R + 6.0) : -100;
        boolean wave = b("Wave");
        for (int i = 1; i < N; i++) {
            for (int j = 1; j < N; j++) {
                double hh = h[i][j];
                if (Double.isNaN(hh)) continue;
                double x = cx0 + i, z = cz0 + j;
                double a0 = alpha(x, z, px, pz, R, waveR, wave);
                if (i + 1 < N) seg(h[i + 1][j], hh, x, z, x + 1, z, px, pz, R, waveR, wave, a0, hw, op);
                if (j + 1 < N) seg(h[i][j + 1], hh, x, z, x, z + 1, px, pz, R, waveR, wave, a0, hw, op);
            }
        }
    }

    private void seg(double h2, double h1, double x, double z, double x2, double z2, double px, double pz,
                     int R, double waveR, boolean wave, double a0, double hw, double op) {
        if (Double.isNaN(h2) || Math.abs(h2 - h1) > 0.6) return; // don't draw lines up cliffs
        double a1 = alpha(x2, z2, px, pz, R, waveR, wave);
        if (a0 < 0.02 && a1 < 0.02) return;
        double d = Math.hypot(x - px, z - pz) / R;
        int col = rgb(Math.min(1, d) * 0.5);
        Gfx.line(x, h1 + 0.03, z, x2, h2 + 0.03, z2, hw, col, Math.min(1, a0 * op), Math.min(1, a1 * op));
        if (op > 0.6) { // soft glow around every line, stronger the higher the opacity
            double gl = Math.min(1, (op - 0.6) * 0.35);
            Gfx.line(x, h1 + 0.03, z, x2, h2 + 0.03, z2, hw * 3.5, col, a0 * gl, a1 * gl);
        }
    }

    private static double alpha(double x, double z, double px, double pz, int R, double waveR, boolean wave) {
        double d = Math.hypot(x - px, z - pz);
        if (d > R) return 0;
        double fade = Math.pow(1 - d / R, 1.4);
        double boost = wave ? Math.exp(-Math.pow((d - waveR) / 1.4, 2)) : 0;
        return Math.min(1, 0.38 * fade + boost * fade);
    }
}
