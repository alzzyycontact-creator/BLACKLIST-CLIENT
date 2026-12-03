/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.channel.ChannelFutureListener
 *  net.minecraft.network.ClientConnection
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface MovementDelay
extends AutoCloseable {
    public void enable(Host var1);

    public void disable(Host var1);

    public void tick(Host var1);

    public boolean intercept(Host var1, ClientConnection var2, Packet<?> var3, ChannelFutureListener var4, boolean var5);

    public void corrected(Host var1, ClientPlayerEntity var2);

    public String status();

    @Override
    public void close();

    public static interface Host {
        public MinecraftClient client();

        public int delay();

        public boolean compatibility();

        public boolean resendMatches(ClientPlayerEntity var1, ClientWorld var2, ClientPlayNetworkHandler var3);

        public boolean resendPending();

        public void requestResend(ClientPlayerEntity var1, ClientWorld var2, ClientPlayNetworkHandler var3);

        public void clearResendFor(ClientPlayerEntity var1);
    }
}

