/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Items
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.registry.tag.FluidTags
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.material;

import com.blacklist.material.DropletRenderer;
import com.blacklist.material.RealisticWater;
import com.blacklist.material.TerrainMaterials;
import com.blacklist.render.BlacklistLog;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.item.Items;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;

public final class VolumetricWater {
    public static final int CAPACITY = 4096;
    private static final int l = 16384;
    private static final int q = 48;
    private static final int u = 8192;
    private static final double D = 0.1;
    private static final double G = 0.064;
    private static final double T = 0.18;
    private static final double[] n = new double[4096];
    private static final double[] f = new double[4096];
    private static final double[] i = new double[4096];
    private static final double[] y = new double[4096];
    private static final double[] H = new double[4096];
    private static final double[] j = new double[4096];
    private static final double[] c = new double[4096];
    private static final double[] k = new double[4096];
    private static final double[] r = new double[4096];
    private static final double[] I = new double[4096];
    private static final double[] R = new double[4096];
    private static final double[] h = new double[4096];
    private static final double[] K = new double[4096];
    private static final double[] O = new double[4096];
    private static final double[] v = new double[4096];
    private static final int[] U = new int[16384];
    private static final int[] e = new int[4096];
    private static final int[] F = new int[4096];
    private static final int[] z = new int[4096];
    private static final int[] Y = new int[4096];
    private static final Set<Long> L = ConcurrentHashMap.newKeySet();
    private static final Map<Long, List<Box>> w = new HashMap<Long, List<Box>>();
    private static final Map<Long, Long> o = new HashMap<Long, Long>();
    private static ClientWorld P;
    private static int d;
    private static long Q;
    private static boolean B;

    private static boolean o() {
        RealisticWater realisticWater = RealisticWater.getInstance();
        return realisticWater != null && realisticWater.isRuntimeActive() && (Boolean)realisticWater.volumetric.getValue() != false && !TerrainMaterials.isFailed();
    }

    public static int size() {
        return d;
    }

    public static boolean hidden(BlockPos blockPos) {
        return VolumetricWater.o() && L.contains(blockPos.asLong());
    }

    public static double radius() {
        return 0.064;
    }

    public static double x(int n, float f) {
        return y[n] + (VolumetricWater.n[n] - y[n]) * (double)f;
    }

    public static double y(int n, float f) {
        return H[n] + (VolumetricWater.f[n] - H[n]) * (double)f;
    }

    public static double z(int n, float f) {
        return j[n] + (i[n] - j[n]) * (double)f;
    }

    public static void blockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (!VolumetricWater.o()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null || minecraftClient.player.squaredDistanceTo((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5) > 49.0) {
            return;
        }
        VolumetricWater.O(minecraftClient.world);
        boolean bl = blockState.getFluidState().isIn(FluidTags.field_15517);
        boolean bl2 = blockState2.getFluidState().isIn(FluidTags.field_15517);
        if (!blockState.isAir() && !bl && blockState2.isAir()) {
            if (o.size() < 128) {
                o.put(blockPos.asLong(), Q + 20L);
            }
            for (Direction direction : Direction.values()) {
                if (!minecraftClient.world.getFluidState(blockPos.method_10093(direction)).isIn(FluidTags.field_15517)) continue;
                VolumetricWater.l(blockPos);
                break;
            }
        }
        if (bl2 && (!bl || blockState2.getFluidState().isStill() && !blockState.getFluidState().isStill())) {
            boolean bl3;
            BlockHitResult blockHitResult;
            Direction direction2;
            boolean bl4 = false;
            for (Direction direction2 : Direction.values()) {
                if (!L.contains(blockPos.method_10093(direction2).asLong())) continue;
                bl4 = true;
                break;
            }
            boolean bl5 = minecraftClient.player.getMainHandStack().isOf(Items.field_8705) || minecraftClient.player.getOffHandStack().isOf(Items.field_8705) || minecraftClient.player.getMainHandStack().isOf(Items.field_8550) || minecraftClient.player.getOffHandStack().isOf(Items.field_8550);
            direction2 = minecraftClient.crosshairTarget;
            int n = direction2 instanceof BlockHitResult && (blockPos.equals((Object)(blockHitResult = (BlockHitResult)direction2).getBlockPos()) || blockPos.equals((Object)blockHitResult.getBlockPos().method_10093(blockHitResult.getSide()))) ? 1 : 0;
            boolean bl6 = bl3 = blockState2.getFluidState().isStill() && minecraftClient.options.useKey.isPressed() && bl5 && n != 0;
            if (bl3) {
                VolumetricWater.o(blockPos, true);
            } else if (o.containsKey(blockPos.asLong())) {
                VolumetricWater.l(blockPos);
            } else if (bl4) {
                VolumetricWater.Z(blockPos);
            }
        }
        if (!bl2) {
            L.remove(blockPos.asLong());
        }
    }

    private static void Z(BlockPos blockPos) {
        MinecraftClient minecraftClient;
        if (L.size() < 4096 && L.add(blockPos.asLong()) && (minecraftClient = MinecraftClient.getInstance()) != null && minecraftClient.world != null) {
            minecraftClient.worldRenderer.scheduleChunkRenders3x3x3(blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4);
        }
    }

    private static void l(BlockPos blockPos) {
        VolumetricWater.o(blockPos, false);
    }

    private static void o(BlockPos blockPos, boolean bl) {
        if (!bl && L.contains(blockPos.asLong())) {
            return;
        }
        if (d + 1000 > 4096) {
            if (!B) {
                BlacklistLog.info("TerrainMaterials", "Volumetric water capacity reached ({} droplets); further pours retain native water", 4096);
                B = true;
            }
            return;
        }
        for (int i = 0; i < 10; ++i) {
            for (int j = 0; j < 10; ++j) {
                for (int k = 0; k < 10; ++k) {
                    int var5_5 = ++d;
                    double d = (double)((k * 7 + i * 13 + j * 17) % 11 - 5) * 5.0E-4;
                    VolumetricWater.n[var5_5] = VolumetricWater.y[var5_5] = (double)blockPos.getX() + ((double)k + 0.5) * 0.1 + d;
                    VolumetricWater.f[var5_5] = VolumetricWater.H[var5_5] = (double)blockPos.getY() + ((double)i + 0.5) * 0.1 - d;
                    VolumetricWater.i[var5_5] = VolumetricWater.j[var5_5] = (double)blockPos.getZ() + ((double)j + 0.5) * 0.1;
                    VolumetricWater.r[var5_5] = 0.0;
                    VolumetricWater.k[var5_5] = 0.0;
                    VolumetricWater.c[var5_5] = 0.0;
                }
            }
        }
        VolumetricWater.Z(blockPos);
        BlacklistLog.debug("TerrainMaterials", "Volumetric pour accepted at {}; droplets={}", blockPos, d);
    }

    public static void tick(MinecraftClient minecraftClient) {
        if (!VolumetricWater.o()) {
            if (d > 0 || !L.isEmpty()) {
                VolumetricWater.clear();
            }
            return;
        }
        if (minecraftClient.world == null || minecraftClient.player == null || minecraftClient.isPaused()) {
            return;
        }
        VolumetricWater.O(minecraftClient.world);
        ++Q;
        o.entrySet().removeIf(entry -> (Long)entry.getValue() < Q);
        if (d == 0) {
            return;
        }
        System.arraycopy(n, 0, y, 0, d);
        System.arraycopy(f, 0, H, 0, d);
        System.arraycopy(i, 0, j, 0, d);
        w.clear();
        for (int i = 0; i < 2; ++i) {
            VolumetricWater.m(minecraftClient, 0.025);
        }
    }

    private static void O(ClientWorld clientWorld) {
        if (P != clientWorld) {
            VolumetricWater.clear();
            P = clientWorld;
        }
    }

    private static void m(MinecraftClient minecraftClient, double d) {
        int n;
        for (n = 0; n < VolumetricWater.d; ++n) {
            VolumetricWater.I[n] = VolumetricWater.n[n];
            VolumetricWater.R[n] = f[n];
            VolumetricWater.h[n] = i[n];
            if (!P.isChunkLoaded(BlockPos.ofFloored((double)VolumetricWater.n[n], (double)f[n], (double)i[n]))) {
                VolumetricWater.r[n] = 0.0;
                VolumetricWater.k[n] = 0.0;
                VolumetricWater.c[n] = 0.0;
                continue;
            }
            VolumetricWater.k[n] = Math.max(-6.0, k[n] - 9.8 * d);
            double d2 = VolumetricWater.n[n];
            double d3 = f[n];
            double d4 = i[n];
            int n2 = n;
            VolumetricWater.n[n2] = VolumetricWater.n[n2] + c[n] * d;
            int n3 = n;
            f[n3] = f[n3] + k[n] * d;
            int n4 = n;
            i[n4] = i[n4] + r[n] * d;
            VolumetricWater.l(n, d2, d3, d4);
        }
        for (n = 0; n < 2; ++n) {
            int n5;
            VolumetricWater.U();
            Arrays.fill(K, 0, VolumetricWater.d, 0.0);
            Arrays.fill(O, 0, VolumetricWater.d, 0.0);
            Arrays.fill(v, 0, VolumetricWater.d, 0.0);
            block2: for (n5 = 0; n5 < VolumetricWater.d; ++n5) {
                int n6 = 0;
                for (int i = -1; i <= 1; ++i) {
                    for (int j = -1; j <= 1; ++j) {
                        for (int k = -1; k <= 1; ++k) {
                            int n7 = F[n5] + k;
                            int n8 = z[n5] + j;
                            int n9 = Y[n5] + i;
                            int n10 = U[VolumetricWater.q(n7, n8, n9)];
                            while (n10 >= 0) {
                                double d5;
                                double d6;
                                double d7;
                                double d8;
                                if (n10 != n5 && F[n10] == n7 && z[n10] == n8 && Y[n10] == n9 && !((d8 = (d7 = VolumetricWater.n[n5] - VolumetricWater.n[n10]) * d7 + (d6 = f[n5] - f[n10]) * d6 + (d5 = VolumetricWater.i[n5] - VolumetricWater.i[n10]) * d5) <= 1.0E-10) && !(d8 > 0.0289)) {
                                    if (++n6 > 48) continue block2;
                                    double d9 = Math.sqrt(d8);
                                    double d10 = d9 < 0.1 ? (0.1 - d9) * 0.22 : -(d9 - 0.1) * 0.014 * (1.0 - d9 / 0.17);
                                    double d11 = d10 / d9;
                                    int n11 = n5;
                                    K[n11] = K[n11] + d7 * d11;
                                    int n12 = n5;
                                    O[n12] = O[n12] + d6 * d11;
                                    int n13 = n5;
                                    v[n13] = v[n13] + d5 * d11;
                                }
                                n10 = e[n10];
                            }
                        }
                    }
                }
            }
            for (n5 = 0; n5 < VolumetricWater.d; ++n5) {
                double d12 = VolumetricWater.n[n5];
                double d13 = f[n5];
                double d14 = i[n5];
                int n14 = n5;
                VolumetricWater.n[n14] = VolumetricWater.n[n14] + Math.clamp(K[n5], -0.015, 0.015);
                int n15 = n5;
                f[n15] = f[n15] + Math.clamp(O[n5], -0.015, 0.015);
                int n16 = n5;
                i[n16] = i[n16] + Math.clamp(v[n5], -0.015, 0.015);
                VolumetricWater.l(n5, d12, d13, d14);
            }
        }
        Box box = minecraftClient.player.getBoundingBox().expand(0.064);
        Vec3d vec3d = minecraftClient.player.getVelocity();
        for (int i = 0; i < VolumetricWater.d; ++i) {
            VolumetricWater.c[i] = (VolumetricWater.n[i] - I[i]) / d;
            VolumetricWater.k[i] = (f[i] - R[i]) / d;
            VolumetricWater.r[i] = (VolumetricWater.i[i] - h[i]) / d;
            if (box.contains(VolumetricWater.n[i], f[i], VolumetricWater.i[i])) {
                int n17 = i;
                c[n17] = c[n17] + vec3d.x * 3.0;
                int n18 = i;
                r[n18] = r[n18] + vec3d.z * 3.0;
                int n19 = i;
                k[n19] = k[n19] + Math.max(0.0, vec3d.y) * 2.0;
            }
            VolumetricWater.c[i] = Math.clamp(c[i] * 0.99, -6.0, 6.0);
            VolumetricWater.k[i] = Math.clamp(k[i] * 0.99, -6.0, 6.0);
            VolumetricWater.r[i] = Math.clamp(r[i] * 0.99, -6.0, 6.0);
            if (Double.isFinite(VolumetricWater.n[i] + f[i] + VolumetricWater.i[i]) && !(f[i] < (double)(P.getBottomY() - 8))) continue;
            VolumetricWater.U(i--);
        }
    }

    private static void U() {
        Arrays.fill(U, -1);
        int n = 0;
        while (n < d) {
            VolumetricWater.F[n] = (int)Math.floor(VolumetricWater.n[n] / 0.18);
            VolumetricWater.z[n] = (int)Math.floor(f[n] / 0.18);
            VolumetricWater.Y[n] = (int)Math.floor(i[n] / 0.18);
            int n2 = VolumetricWater.q(F[n], z[n], Y[n]);
            VolumetricWater.e[n] = U[n2];
            VolumetricWater.U[n2] = n++;
        }
    }

    private static int q(int n, int n2, int n3) {
        return (n * 73856093 ^ n2 * 19349663 ^ n3 * 83492791) & 0x3FFF;
    }

    private static void l(int n, double d, double d2, double d3) {
        int n2 = (int)Math.floor(VolumetricWater.n[n]);
        int n3 = (int)Math.floor(f[n]);
        int n4 = (int)Math.floor(i[n]);
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                for (int k = -1; k <= 1; ++k) {
                    BlockPos blockPos = new BlockPos(n2 + k, n3 + j, n4 + i);
                    List list = w.get(blockPos.asLong());
                    if (list == null) {
                        if (w.size() >= 8192 || !P.isChunkLoaded(blockPos)) {
                            VolumetricWater.n[n] = d;
                            VolumetricWater.f[n] = d2;
                            VolumetricWater.i[n] = d3;
                            VolumetricWater.r[n] = 0.0;
                            VolumetricWater.k[n] = 0.0;
                            VolumetricWater.c[n] = 0.0;
                            return;
                        }
                        list = P.getBlockState(blockPos).getCollisionShape((BlockView)P, blockPos).getBoundingBoxes();
                        w.put(blockPos.asLong(), list);
                    }
                    for (Box box : list) {
                        double d4 = 0.0352;
                        double d5 = box.minX + (double)blockPos.getX() - d4;
                        double d6 = box.maxX + (double)blockPos.getX() + d4;
                        double d7 = box.minY + (double)blockPos.getY() - d4;
                        double d8 = box.maxY + (double)blockPos.getY() + d4;
                        double d9 = box.minZ + (double)blockPos.getZ() - d4;
                        double d10 = box.maxZ + (double)blockPos.getZ() + d4;
                        if (VolumetricWater.n[n] <= d5 || VolumetricWater.n[n] >= d6 || f[n] <= d7 || f[n] >= d8 || VolumetricWater.i[n] <= d9 || VolumetricWater.i[n] >= d10) continue;
                        int n5 = 0;
                        double d11 = d6 - VolumetricWater.n[n];
                        double d12 = VolumetricWater.n[n] - d5;
                        if (d11 < d12) {
                            d12 = d11;
                            n5 = 1;
                        }
                        if ((d11 = f[n] - d7) < d12) {
                            d12 = d11;
                            n5 = 2;
                        }
                        if ((d11 = d8 - f[n]) < d12) {
                            d12 = d11;
                            n5 = 3;
                        }
                        if ((d11 = VolumetricWater.i[n] - d9) < d12) {
                            d12 = d11;
                            n5 = 4;
                        }
                        if ((d11 = d10 - VolumetricWater.i[n]) < d12) {
                            n5 = 5;
                        }
                        switch (n5) {
                            case 0: {
                                VolumetricWater.n[n] = d5 - 1.0E-4;
                                VolumetricWater.c[n] = Math.min(0.0, c[n]) * 0.15;
                                break;
                            }
                            case 1: {
                                VolumetricWater.n[n] = d6 + 1.0E-4;
                                VolumetricWater.c[n] = Math.max(0.0, c[n]) * 0.15;
                                break;
                            }
                            case 2: {
                                VolumetricWater.f[n] = d7 - 1.0E-4;
                                VolumetricWater.k[n] = Math.min(0.0, VolumetricWater.k[n]) * 0.08;
                                break;
                            }
                            case 3: {
                                VolumetricWater.f[n] = d8 + 1.0E-4;
                                VolumetricWater.k[n] = Math.max(0.0, VolumetricWater.k[n]) * 0.08;
                                int n6 = n;
                                c[n6] = c[n6] * 0.97;
                                int n7 = n;
                                r[n7] = r[n7] * 0.97;
                                break;
                            }
                            case 4: {
                                VolumetricWater.i[n] = d9 - 1.0E-4;
                                VolumetricWater.r[n] = Math.min(0.0, r[n]) * 0.15;
                                break;
                            }
                            case 5: {
                                VolumetricWater.i[n] = d10 + 1.0E-4;
                                VolumetricWater.r[n] = Math.max(0.0, r[n]) * 0.15;
                            }
                        }
                    }
                }
            }
        }
    }

    private static void U(int n) {
        int n2 = --d;
        VolumetricWater.n[n] = VolumetricWater.n[n2];
        VolumetricWater.f[n] = f[n2];
        VolumetricWater.i[n] = i[n2];
        VolumetricWater.y[n] = y[n2];
        VolumetricWater.H[n] = H[n2];
        VolumetricWater.j[n] = j[n2];
        VolumetricWater.c[n] = c[n2];
        VolumetricWater.k[n] = k[n2];
        VolumetricWater.r[n] = r[n2];
    }

    public static void clear() {
        boolean bl = !L.isEmpty();
        d = 0;
        Q = 0L;
        B = false;
        L.clear();
        w.clear();
        o.clear();
        P = null;
        if (bl) {
            TerrainMaterials.refreshTags();
        }
        DropletRenderer.close();
    }

    private VolumetricWater() {
    }
}

