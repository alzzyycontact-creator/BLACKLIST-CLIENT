/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;

public final class r {
    public static boolean v(BlockState blockState) {
        return blockState.isOf(Blocks.KELP) || blockState.isOf(Blocks.KELP_PLANT) || blockState.isOf(Blocks.BAMBOO) || blockState.isOf(Blocks.SWEET_BERRY_BUSH) || blockState.isOf(Blocks.VINE) || blockState.isOf(Blocks.POINTED_DRIPSTONE);
    }

    public static f M(BlockState blockState, BlockPos blockPos2, Function<BlockPos, BlockState> function) {
        if (blockState.isOf(Blocks.KELP) || blockState.isOf(Blocks.KELP_PLANT)) {
            if (r.b(function.apply(blockPos2.up()))) {
                return null;
            }
            int n2 = r.N(blockPos2, Direction.DOWN, function, Blocks.KELP, Blocks.KELP_PLANT);
            return n2 >= 14 || blockState.isOf(Blocks.KELP) && blockState.get(Properties.AGE_25) == 25 && n2 >= 8 ? f.Q : null;
        }
        if (blockState.isOf(Blocks.BAMBOO)) {
            if (function.apply(blockPos2.down()).isOf(Blocks.BAMBOO)) {
                return null;
            }
            return r.N(blockPos2, Direction.UP, function, Blocks.BAMBOO) >= 12 ? f.a : null;
        }
        if (blockState.isOf(Blocks.SWEET_BERRY_BUSH)) {
            return blockState.get(Properties.AGE_3) == 3 ? f.H : null;
        }
        if (blockState.isOf(Blocks.VINE)) {
            if (function.apply(blockPos2.up()).isOf(Blocks.VINE)) {
                return null;
            }
            return r.N(blockPos2, Direction.DOWN, function, Blocks.VINE) >= 7 ? f.e : null;
        }
        if (blockState.isOf(Blocks.POINTED_DRIPSTONE) && blockState.get(Properties.VERTICAL_DIRECTION) == Direction.DOWN) {
            BlockState blockState2 = function.apply(blockPos2.up());
            if (blockState2.isOf(Blocks.POINTED_DRIPSTONE) && blockState2.get(Properties.VERTICAL_DIRECTION) == Direction.DOWN) {
                return null;
            }
            return r.N(blockPos2, Direction.DOWN, blockPos -> {
                BlockState blockState2d = (BlockState)function.apply((BlockPos)blockPos);
                return blockState2d.isOf(Blocks.POINTED_DRIPSTONE) && blockState2d.get(Properties.VERTICAL_DIRECTION) != Direction.DOWN ? Blocks.AIR.getDefaultState() : blockState2d;
            }, Blocks.POINTED_DRIPSTONE) >= 5 ? f.P : null;
        }
        return null;
    }

    private static boolean b(BlockState blockState) {
        return blockState.isOf(Blocks.KELP) || blockState.isOf(Blocks.KELP_PLANT);
    }

    public static int N(BlockPos blockPos, Direction direction, Function<BlockPos, BlockState> function, Block ... BlockArray) {
        int n2;
        BlockPos.Mutable mutable = blockPos.mutableCopy();
        for (n2 = 1; n2 < 40; ++n2) {
            mutable.move(direction);
            BlockState blockState = function.apply(mutable);
            boolean bl = false;
            for (Block block : BlockArray) {
                if (!blockState.isOf(block)) continue;
                bl = true;
                break;
            }
            if (!bl) break;
        }
        return n2;
    }

    public static boolean z(BlockState blockState, int n2, BlockPos blockPos, Function<BlockPos, BlockState> function) {
        if (n2 != 5 || !blockState.isAir() && !blockState.isOf(Blocks.AMETHYST_CLUSTER)) {
            return false;
        }
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    BlockState blockState2;
                    if (i2 == 0 && i3 == 0 && i4 == 0 || !(blockState2 = function.apply(blockPos.add(i2, i3, i4))).isOf(Blocks.AMETHYST_BLOCK) && !blockState2.isOf(Blocks.BUDDING_AMETHYST)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private r() {
    }

    public static enum f {

        Q,
        a,
        H,
        e,
        P;

    }
}

