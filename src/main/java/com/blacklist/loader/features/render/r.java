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
        return blockState.isOf(Blocks.field_9993) || blockState.isOf(Blocks.field_10463) || blockState.isOf(Blocks.field_10211) || blockState.isOf(Blocks.field_16999) || blockState.isOf(Blocks.field_10597) || blockState.isOf(Blocks.field_28048);
    }

    public static f M(BlockState blockState, BlockPos blockPos2, Function<BlockPos, BlockState> function) {
        if (blockState.isOf(Blocks.field_9993) || blockState.isOf(Blocks.field_10463)) {
            if (r.b(function.apply(blockPos2.up()))) {
                return null;
            }
            int n2 = r.N(blockPos2, Direction.field_11033, function, Blocks.field_9993, Blocks.field_10463);
            return n2 >= 14 || blockState.isOf(Blocks.field_9993) && blockState.get(Properties.AGE_25) == 25 && n2 >= 8 ? f.Q : null;
        }
        if (blockState.isOf(Blocks.field_10211)) {
            if (function.apply(blockPos2.method_10074()).isOf(Blocks.field_10211)) {
                return null;
            }
            return r.N(blockPos2, Direction.field_11036, function, Blocks.field_10211) >= 12 ? f.a : null;
        }
        if (blockState.isOf(Blocks.field_16999)) {
            return blockState.get(Properties.AGE_3) == 3 ? f.H : null;
        }
        if (blockState.isOf(Blocks.field_10597)) {
            if (function.apply(blockPos2.up()).isOf(Blocks.field_10597)) {
                return null;
            }
            return r.N(blockPos2, Direction.field_11033, function, Blocks.field_10597) >= 7 ? f.e : null;
        }
        if (blockState.isOf(Blocks.field_28048) && blockState.get(Properties.VERTICAL_DIRECTION) == Direction.field_11033) {
            BlockState blockState2 = function.apply(blockPos2.up());
            if (blockState2.isOf(Blocks.field_28048) && blockState2.get(Properties.VERTICAL_DIRECTION) == Direction.field_11033) {
                return null;
            }
            return r.N(blockPos2, Direction.field_11033, blockPos -> {
                BlockState blockState = (BlockState)function.apply((BlockPos)blockPos);
                return blockState.isOf(Blocks.field_28048) && blockState.get(Properties.VERTICAL_DIRECTION) != Direction.field_11033 ? Blocks.field_10124.getDefaultState() : blockState;
            }, Blocks.field_28048) >= 5 ? f.P : null;
        }
        return null;
    }

    private static boolean b(BlockState blockState) {
        return blockState.isOf(Blocks.field_9993) || blockState.isOf(Blocks.field_10463);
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
        if (n2 != 5 || !blockState.isAir() && !blockState.isOf(Blocks.field_27161)) {
            return false;
        }
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    BlockState blockState2;
                    if (i2 == 0 && i3 == 0 && i4 == 0 || !(blockState2 = function.apply(blockPos.method_10069(i2, i3, i4))).isOf(Blocks.field_27159) && !blockState2.isOf(Blocks.field_27160)) continue;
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

