/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;

public interface TrainingDummy
extends AutoCloseable {
    public void spawn(ClientPlayerEntity var1, Choice var2);

    public void tick(ClientPlayerEntity var1, Choice var2);

    public void rename(Choice var1);

    public void equip(Choice var1);

    public void attacked(Entity var1, ClientPlayerEntity var2);

    public String status();

    public void remove();

    @Override
    default public void close() {
        this.remove();
    }

    public static interface Choice {
        public String name();

        public String skin();

        public String skinPlayer();

        public String mainHand();

        public String offHand();

        public String armor();

        public boolean glint();

        public String facing();

        public boolean sneak();
    }
}

