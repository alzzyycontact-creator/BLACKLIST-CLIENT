/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public interface MouseAssist
extends AutoCloseable {
    public Nudge frame(ClientPlayerEntity var1, double var2, double var4, double var6, long var8, double var10, double var12, double var14, boolean var16);

    public String status();

    public void hit(PlayerEntity var1, long var2);

    public void bind(boolean var1, Object var2);

    public void expireHit(Object var1, long var2);

    public void reset();

    public String nearestRejection(ClientPlayerEntity var1, double var2, double var4);

    @Override
    default public void close() {
        this.reset();
    }

    public record Nudge(double yaw, double pitch) {
        public static final Nudge STILL = new Nudge(0.0, 0.0);
    }
}

