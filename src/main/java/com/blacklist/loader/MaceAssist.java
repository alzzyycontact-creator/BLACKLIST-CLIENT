/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.control.SilentAim;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public interface MaceAssist
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public void beforeInput();

    public void beforeAttack(ClientPlayerEntity var1, Entity var2);

    public boolean claimsStunSlam(ClientPlayerEntity var1, Entity var2);

    public void afterAttack(ClientPlayerEntity var1, Entity var2);

    public double ringRange(ClientPlayerEntity var1);

    public double ringRadius(double var1, double var3, double var5);

    public LivingEntity aimTarget();

    public void releaseAim();

    public void noteSmash();

    public boolean smashReady(ClientPlayerEntity var1, LivingEntity var2);

    public boolean holdsSmash(ClientPlayerEntity var1, LivingEntity var2);

    public boolean sprintHeld(MinecraftClient var1);

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public BooleanSetting autoSwap();

        public ModeSetting pick();

        public BooleanSetting breachSwap();

        public BooleanSetting swapBack();

        public BooleanSetting smashAssist();

        public ModeSetting smashTiming();

        public NumberSetting minFall();

        public BooleanSetting mobs();

        public BooleanSetting silentAim();

        public NumberSetting aimRange();

        public NumberSetting turnSpeed();

        public ModeSetting rotation();

        public BooleanSetting leadTurn();

        public ModeSetting stunSlam();

        public ModeSetting rangeRing();

        public NumberSetting returnSpeed();

        public SilentAim returnTurn();

        public void status(String var1);
    }
}

