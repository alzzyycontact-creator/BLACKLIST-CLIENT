/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.loader;

import java.util.List;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public interface KillMessages
extends AutoCloseable {
    public void damage(EntityDamageS2CPacket var1);

    public void entityEvent(EntityStatusS2CPacket var1, Choice var2);

    public void tick(Choice var1);

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }

    public static interface Choice {
        public List<String> templates();

        public boolean random();

        public double delay();

        public double cooldown();
    }
}

