/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.server.MinecraftServer
 */
package com.blacklist.loader;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.network.packet.Packet;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public interface FallReports
extends AutoCloseable {
    public boolean report(ClientPlayerEntity var1, boolean var2, BooleanSupplier var3);

    public boolean holdGlideStart(Packet<?> var1);

    public void afterPositionSent(ClientPlayerEntity var1);

    public void corrected(ClientPlayerEntity var1);

    public boolean correctedFall();

    public void restart();

    public void tick(MinecraftServer var1, UUID var2);

    @Override
    default public void close() {
        this.restart();
    }
}

