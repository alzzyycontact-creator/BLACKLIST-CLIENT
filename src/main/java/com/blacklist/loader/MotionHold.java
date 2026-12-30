package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface MotionHold
extends AutoCloseable {
    public boolean holds(ClientPlayerEntity var1);

    @Override
    default public void close() {
    }
}

