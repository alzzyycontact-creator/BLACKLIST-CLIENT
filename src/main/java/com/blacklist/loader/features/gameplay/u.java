/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SlowdownRules
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.SlowdownRules;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

public final class u
implements SlowdownRules {
    public static final SlowdownRules Y = new u();

    public boolean skipsStuck(BlockState blockState) {
        return blockState.isOf(Blocks.field_10343);
    }

    public boolean skipsBlockSpeed(BlockState blockState, BlockState blockState2) {
        return u.s(blockState) || blockState.getBlock().getVelocityMultiplier() == 1.0f && u.s(blockState2);
    }

    private static boolean s(BlockState blockState) {
        return blockState.isOf(Blocks.field_10114);
    }
}

