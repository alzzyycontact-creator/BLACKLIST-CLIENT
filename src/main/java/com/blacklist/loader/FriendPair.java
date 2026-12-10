/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface FriendPair
extends AutoCloseable {
    public void spawn(ClientPlayerEntity var1, Choice var2);

    public void tick(ClientPlayerEntity var1, ClientWorld var2, Choice var3);

    public void rename(int var1, ClientPlayerEntity var2, Choice var3);

    public boolean isFriend(String var1);

    public boolean owns(Object var1);

    public String status(Choice var1);

    public void remove();

    @Override
    default public void close() {
        this.remove();
    }

    public static interface Choice {
        public String name(int var1);

        public String skin();

        public String behavior();

        public double spacing();

        public boolean copySneak();

        public boolean copyEmotes();
    }
}

