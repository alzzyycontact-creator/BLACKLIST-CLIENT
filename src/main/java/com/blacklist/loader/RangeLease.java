/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.attribute.EntityAttributeInstance
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.server.MinecraftServer
 */
package com.blacklist.loader;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public interface RangeLease
extends AutoCloseable {
    public void apply(ClientPlayerEntity var1, ClientWorld var2, double var3, double var5, boolean var7, MinecraftServer var8);

    public void release();

    public void serverAttribute(EntityAttributeInstance var1);

    @Override
    default public void close() {
        this.release();
    }
}

