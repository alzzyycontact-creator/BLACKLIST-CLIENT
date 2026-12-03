/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.BlockRenderLayer
 *  net.minecraft.world.BlockView
 *  net.minecraft.block.CropBlock
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.BlockPos$Mutable
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.block.BlockState
 *  net.minecraft.state.property.Properties
 *  net.minecraft.block.enums.DoubleBlockHalf
 *  net.minecraft.state.property.Property
 *  net.minecraft.registry.tag.BlockTags
 *  net.minecraft.registry.tag.FluidTags
 *  net.minecraft.fluid.FlowableFluid
 *  net.minecraft.fluid.FluidState
 *  net.minecraft.client.render.BlockRenderLayers
 *  net.minecraft.client.render.model.BakedQuad
 *  net.minecraft.registry.Registries
 */
package com.blacklist.material;

import com.blacklist.material.RealisticWater;
import com.blacklist.material.SnowGround;
import com.blacklist.material.TerrainMaterials;
import com.blacklist.material.VolumetricWater;
import com.blacklist.material.WavingFoliage;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.world.BlockView;
import net.minecraft.block.CropBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.state.property.Property;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.client.render.BlockRenderLayers;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.registry.Registries;

public final class TerrainVertexTags {
    private static final int q = 1;
    private static final int K = 2;
    private static final int o = 3;
    private static final int G = 4;
    private static final Set<String> r = Set.of("short_grass", "tall_grass", "short_dry_grass", "tall_dry_grass", "fern", "large_fern", "dead_bush", "sweet_berry_bush", "azalea", "flowering_azalea", "pink_petals", "leaf_litter", "wildflowers", "bush", "firefly_bush", "cactus_flower", "torchflower_crop", "pitcher_crop", "pitcher_plant");
    private static final ThreadLocal<BlockTag> x = new ThreadLocal();
    private static final ThreadLocal<Integer> L = new ThreadLocal();
    private static final ThreadLocal<SnowTag> B = new ThreadLocal();
    private static volatile boolean Z;
    private static volatile int v;
    public static final int SNOW_CODE = 252;
    public static final int SNOW_BASE_CODE = 251;
    public static final int SNOW_PINNED_CODE = 249;
    private static volatile boolean y;
    private static volatile boolean H;
    private static volatile boolean X;
    private static volatile boolean W;
    private static volatile boolean f;

    public static void refresh() {
        SnowGround snowGround = SnowGround.getInstance();
        Z = SnowGround.terrainActive();
        v = snowGround != null && snowGround.detail() >= 2 ? 3 : 2;
        WavingFoliage wavingFoliage = WavingFoliage.getInstance();
        y = wavingFoliage != null && wavingFoliage.isRuntimeActive();
        H = y && (Boolean)wavingFoliage.leaves.getValue() != false;
        X = H && (Boolean)wavingFoliage.trees.getValue() != false;
        W = y && (Boolean)wavingFoliage.plants.getValue() != false;
        RealisticWater realisticWater = RealisticWater.getInstance();
        f = realisticWater != null && realisticWater.isRuntimeActive();
    }

    public static boolean beginBlock(BlockState blockState, float f, BlockView blockView, BlockPos blockPos) {
        return TerrainVertexTags.beginBlock(blockState, 0.0f, f, 0.0f, blockView, blockPos);
    }

    public static boolean beginBlock(BlockState blockState, float f, float f2, float f3, BlockView blockView, BlockPos blockPos) {
        boolean bl;
        float f4;
        VoxelShape voxelShape;
        if (!Z && !y) {
            return false;
        }
        x.remove();
        B.remove();
        if (Z && TerrainMaterials.snowTagsAvailable() && blockState.getFluidState().isEmpty() && !(voxelShape = blockState.getCollisionShape(blockView, blockPos)).isEmpty()) {
            f4 = (float)voxelShape.getMax(Direction.Axis.field_11052);
            bl = blockView.getBlockState(blockPos.up()).isSideSolidFullSquare(blockView, blockPos.up(), Direction.field_11033);
            ArrayList<Box> arrayList = new ArrayList<Box>();
            if (!bl) {
                for (int i = 0; i <= 1; ++i) {
                    for (int j = -1; j <= 1; ++j) {
                        for (int k = -1; k <= 1; ++k) {
                            BlockPos blockPos2;
                            BlockState blockState2;
                            if (j == 0 && i == 0 && k == 0 || (blockState2 = blockView.getBlockState(blockPos2 = blockPos.method_10069(j, i, k))).isAir()) continue;
                            for (Box box : blockState2.getCollisionShape(blockView, blockPos2).getBoundingBoxes()) {
                                if ((double)i + box.minY > (double)(f4 + 0.55f) || (double)i + box.maxY <= (double)f4 + 0.001) continue;
                                arrayList.add(box.offset((double)j, (double)i, (double)k));
                            }
                        }
                    }
                }
            }
            B.set(new SnowTag(f, f2, f3, bl ? Float.POSITIVE_INFINITY : f2 + f4, BlockRenderLayers.getBlockLayer((BlockState)blockState) == BlockRenderLayer.field_60923, List.copyOf(arrayList)));
        }
        if (!y || TerrainMaterials.isFailed()) {
            return true;
        }
        int n = TerrainVertexTags.u(blockState);
        if ((n == 1 || n == 2) && !H || n == 3 && !W || n == 4 && !X || n == 0) {
            return true;
        }
        float f5 = f4 = X && (n == 4 || n == 1) ? TerrainVertexTags.r(blockState, n, blockView, blockPos) : -1.0f;
        if (n == 4 && f4 < 0.0f) {
            return true;
        }
        bl = blockState.contains((Property)Properties.DOUBLE_BLOCK_HALF) && blockState.get((Property)Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.field_12609;
        x.set(new BlockTag(n, f2, f4, bl));
        return true;
    }

    public static void endBlock() {
        x.remove();
        B.remove();
    }

    static boolean snowTagging() {
        return Z && TerrainMaterials.snowTagsAvailable();
    }

    public static void beginSodiumBlock(BlockState blockState, BlockPos blockPos, BlockView blockView, BlockPos blockPos2) {
        if (!Z) {
            return;
        }
        if (blockView == null || BlockRenderLayers.getBlockLayer((BlockState)blockState) == BlockRenderLayer.field_60926) {
            TerrainVertexTags.endBlock();
            return;
        }
        TerrainVertexTags.beginBlock(blockState, blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockView, blockPos2);
    }

    public static void endSodiumBlock() {
        if (Z) {
            TerrainVertexTags.endBlock();
        }
    }

    static boolean snowQuad() {
        return Z && B.get() != null;
    }

    public static boolean snowMeshing() {
        SnowTag snowTag = B.get();
        return Z && snowTag != null && Float.isFinite(snowTag.top) && x.get() == null;
    }

    public static int snowSubdivisions(BakedQuad bakedQuad, int[] nArray) {
        SnowTag snowTag = B.get();
        if (!(Z && snowTag != null && Float.isFinite(snowTag.top) && snowTag.solid && x.get() == null && bakedQuad.face() != Direction.field_11033)) {
            return 0;
        }
        int n = 0;
        int n2 = 0;
        for (int i = 0; i < 4; ++i) {
            if (Math.abs(bakedQuad.getPosition(i).y() + snowTag.y - snowTag.top) < 0.001f) {
                ++n;
            }
            n2 = Math.max(n2, nArray[i] >>> 16 & 0xFFFF);
        }
        return n >= 2 && n2 >= 224 ? v : 0;
    }

    public static int foliageColor(int n, float f) {
        return TerrainVertexTags.foliageColor(n, Float.NaN, f, Float.NaN);
    }

    public static int foliageColor(int n, float f, float f2, float f3) {
        int n2;
        if (!Z && !y) {
            return n;
        }
        BlockTag blockTag = x.get();
        if (blockTag == null) {
            SnowTag snowTag = B.get();
            if (snowTag == null) {
                return n;
            }
            int n3 = 251;
            if (f2 >= snowTag.top - 0.001f) {
                n3 = 252;
                float f4 = f - snowTag.x;
                float f5 = f3 - snowTag.z;
                for (Box box : snowTag.blockers) {
                    if (!((double)f4 >= box.minX - 0.001) || !((double)f4 <= box.maxX + 0.001) || !((double)f5 >= box.minZ - 0.001) || !((double)f5 <= box.maxZ + 0.001)) continue;
                    n3 = 249;
                    break;
                }
            }
            return n & 0xFFFFFF | n3 << 24;
        }
        float f6 = Math.clamp(f2 - blockTag.blockY, 0.0f, 1.0f);
        if (blockTag.height >= 0.0f) {
            float f7 = blockTag.height + f6;
            n2 = blockTag.kind == 4 ? 100 + Math.clamp((long)Math.round(f7 * 2.0f), 0, 49) : 2 + Math.clamp((long)Math.round(f7 * 4.0f), 0, 97);
        } else if (blockTag.kind == 1) {
            n2 = 254;
        } else if (blockTag.kind == 2) {
            n2 = 253;
        } else {
            float f8;
            float f9 = f8 = blockTag.upper ? 1.0f + f6 * 0.8f : f6;
            if (f8 < 0.001f) {
                return n;
            }
            n2 = 150 + Math.clamp((long)Math.round(f8 * 50.0f), 0, 90);
        }
        return n & 0xFFFFFF | n2 << 24;
    }

    public static boolean beginFluid(BlockView blockView, BlockPos blockPos, FluidState fluidState) {
        int n;
        if (!f) {
            return false;
        }
        L.remove();
        if (TerrainMaterials.isFailed() || !fluidState.isIn(FluidTags.field_15517)) {
            return true;
        }
        if (VolumetricWater.hidden(blockPos)) {
            n = 150;
        } else if (!fluidState.isStill() && fluidState.contains((Property)FlowableFluid.FALLING) && ((Boolean)fluidState.get((Property)FlowableFluid.FALLING)).booleanValue()) {
            n = 160;
        } else {
            Vec3d vec3d = fluidState.getVelocity(blockView, blockPos);
            n = vec3d.x == 0.0 && vec3d.z == 0.0 ? 224 : 192 + ((int)Math.round(Math.atan2(vec3d.z, vec3d.x) * 32.0 / (Math.PI * 2)) & 0x1F);
        }
        L.set(n);
        return true;
    }

    public static int fluidColor(int n) {
        if (!f) {
            return n;
        }
        Integer n2 = L.get();
        return n2 == null ? n : n & 0xFFFFFF | n2 << 24;
    }

    public static void endFluid() {
        L.remove();
    }

    private static int u(BlockState blockState) {
        String string = Registries.BLOCK.getId((Object)blockState.getBlock()).getPath();
        if (string.endsWith("_leaves")) {
            return 1;
        }
        if (string.equals("vine")) {
            return 2;
        }
        if ((string.endsWith("_log") || string.endsWith("_stem")) && !string.startsWith("stripped_")) {
            return 4;
        }
        if (r.contains(string) || string.endsWith("_sapling") || blockState.isIn(BlockTags.field_20339) || blockState.isIn(BlockTags.field_20341) || blockState.getBlock() instanceof CropBlock) {
            return 3;
        }
        return 0;
    }

    private static boolean q(BlockState blockState) {
        return TerrainVertexTags.u(blockState) == 1 && (!blockState.contains((Property)Properties.PERSISTENT) || (Boolean)blockState.get((Property)Properties.PERSISTENT) == false);
    }

    private static float r(BlockState blockState, int n, BlockView blockView, BlockPos blockPos) {
        int n2;
        int n3;
        if (n == 1 && !TerrainVertexTags.q(blockState)) {
            return -1.0f;
        }
        BlockPos.Mutable mutable = blockPos.mutableCopy();
        if (n == 1) {
            boolean bl = false;
            for (n3 = 0; n3 < 24; ++n3) {
                mutable.move(0, -1, 0);
                BlockState blockState2 = blockView.getBlockState((BlockPos)mutable);
                if (TerrainVertexTags.u(blockState2) == 4) {
                    ++n3;
                    bl = true;
                    break;
                }
                if (blockState2.isAir() || TerrainVertexTags.u(blockState2) == 1) continue;
                return -1.0f;
            }
            if (!bl) {
                return -1.0f;
            }
        } else {
            int n4;
            BlockPos.Mutable mutable2 = blockPos.mutableCopy();
            for (n4 = 0; n4 < 24 && TerrainVertexTags.u(blockView.getBlockState(mutable2.up())) == 4; ++n4) {
                mutable2.move(0, 1, 0);
            }
            n4 = 0;
            for (Direction direction : Direction.values()) {
                if (direction == Direction.field_11033 || !TerrainVertexTags.q(blockView.getBlockState(mutable2.method_10093(direction)))) continue;
                n4 = 1;
                break;
            }
            if (n4 == 0) {
                return -1.0f;
            }
        }
        for (n2 = 0; n2 < 24 && TerrainVertexTags.u(blockView.getBlockState(mutable.method_10074())) == 4; ++n2) {
            mutable.move(0, -1, 0);
        }
        return n3 + n2;
    }

    private TerrainVertexTags() {
    }

    static {
        v = 3;
    }

    private record SnowTag(float x, float y, float z, float top, boolean solid, List<Box> blockers) {
    }

    private record BlockTag(int kind, float blockY, float height, boolean upper) {
    }
}

