package com.blacklist.loader;

import net.minecraft.entity.Entity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface PickMargin
extends AutoCloseable {
    public float margin(Entity var1, ClientPlayerEntity var2, ClientWorld var3, boolean var4, boolean var5, float var6);

    @Override
    default public void close() {
    }
}

