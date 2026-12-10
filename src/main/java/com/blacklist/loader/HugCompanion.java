/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface HugCompanion
extends AutoCloseable {
    public void spawn(ClientPlayerEntity var1, Choice var2);

    public void tick(ClientPlayerEntity var1, ClientWorld var2, Choice var3);

    public void rename(ClientPlayerEntity var1, Choice var2);

    public void resize(Choice var1);

    public void hugEveryChanged(Choice var1);

    public boolean isGirlfriend(String var1);

    public boolean owns(Object var1);

    public String status();

    public void extract(PlayerLikeEntity var1, PlayerEntityRenderState var2, float var3, Choice var4);

    public void remove();

    @Override
    default public void close() {
        this.remove();
    }

    public static interface Choice {
        public String name();

        public String skin();

        public double height();

        public double hugEvery();

        public double hugLength();

        public int hugKey();

        public boolean hugBack();

        public boolean hearts();

        public boolean messages();

        public boolean copyEmotes();
    }
}

