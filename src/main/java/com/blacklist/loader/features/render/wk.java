/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;

public final class wk {
    public static boolean R(BlockPos blockPos, ToIntFunction<BlockPos> toIntFunction, Function<BlockPos, BlockState> function) {
        int n2 = toIntFunction.applyAsInt(blockPos);
        if (n2 < 3 || n2 > 5 || wk.A(function.apply(blockPos))) {
            return false;
        }
        boolean bl = false;
        for (Direction direction : Direction.values()) {
            BlockPos blockPos2 = blockPos.method_10093(direction);
            int n3 = toIntFunction.applyAsInt(blockPos2);
            if (n3 < 0 || n3 > n2 || wk.A(function.apply(blockPos2))) {
                return false;
            }
            bl |= n3 == n2 - 1;
        }
        return bl;
    }

    private static boolean A(BlockState blockState) {
        return blockState.getLuminance() > 0 || blockState.isOf(Blocks.field_10092) || blockState.isOf(Blocks.field_22423);
    }

    private wk() {
    }
}

