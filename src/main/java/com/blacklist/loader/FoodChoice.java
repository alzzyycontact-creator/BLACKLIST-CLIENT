package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface FoodChoice
extends AutoCloseable {
    public void eat(ClientPlayerEntity var1);

    public void release();

    @Override
    default public void close() {
        this.release();
    }
}

