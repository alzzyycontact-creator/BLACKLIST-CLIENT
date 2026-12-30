package com.blacklist.loader;

import net.minecraft.block.BlockState;

public interface SlowdownRules
extends AutoCloseable {
    public boolean skipsStuck(BlockState var1);

    public boolean skipsBlockSpeed(BlockState var1, BlockState var2);

    @Override
    default public void close() {
    }
}

