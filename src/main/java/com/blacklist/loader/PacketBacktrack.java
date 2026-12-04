/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.channel.ChannelFutureListener
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Box
 *  net.minecraft.network.ClientConnection
 *  net.minecraft.network.packet.Packet
 */
package com.blacklist.loader;

import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;

public interface PacketBacktrack
extends AutoCloseable {
    public void enable(Settings var1);

    public void disable(Settings var1);

    public void tick(Settings var1);

    public boolean receive(Settings var1, Packet<?> var2, Runnable var3);

    public boolean holdOutgoing(Settings var1, ClientConnection var2, Packet<?> var3, ChannelFutureListener var4, boolean var5);

    public void attacked(Settings var1, Entity var2);

    public int routing(Settings var1);

    public boolean holding();

    public boolean replaying();

    public boolean releasingPongs();

    public Entity target();

    public int held();

    public Box serverBox(Settings var1);

    @Override
    public void close();

    public record Settings(Backtrack owner, ModeSetting version, NumberSetting rangeMin, NumberSetting rangeMax, NumberSetting delayMin, NumberSetting delayMax, NumberSetting nextMin, NumberSetting nextMax, NumberSetting trackingBuffer, NumberSetting chance, BooleanSetting pauseHurt, NumberSetting hurtTime, ModeSetting targetMode, NumberSetting attackWindow, BooleanSetting releaseReach, NumberSetting releaseDistance, NumberSetting newRangeMin, NumberSetting newRangeMax, NumberSetting newDelay, BooleanSetting onlyAttack) {
    }
}

