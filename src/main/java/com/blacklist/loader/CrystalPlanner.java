/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.loader;

import com.blacklist.control.CameraReturn;
import com.blacklist.module.Module;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public interface CrystalPlanner
extends AutoCloseable {
    public void tick(Host var1);

    public void prepare(Host var1);

    public boolean holdsView(Host var1, ClientPlayerEntity var2, ClientWorld var3);

    public CameraReturn returnTurn();

    public void entityEvent(Host var1, EntityStatusS2CPacket var2);

    public void damage(EntityDamageS2CPacket var1, long var2);

    public void dTapChanged(Host var1);

    public void launchHitChanged(Host var1);

    public void killPauseOff();

    public void rotationChanged(Host var1);

    public void reset(Host var1);

    public void forget();

    @Override
    default public void close() {
        this.forget();
    }

    public static interface Host {
        public Module module();

        public boolean ready();

        public boolean weaknessBlocksAttack();

        public double range();

        public double targetRange();

        public int breakDelay();

        public int placeDelay();

        public double minDamage();

        public double facePlaceHealth();

        public int predictTicks();

        public double maxSelf();

        public boolean antiSelf();

        public boolean players();

        public boolean mobs();

        public boolean autoSwitch();

        public boolean place();

        public boolean placeObsidian();

        public String obsidianMode();

        public double obsidianGain();

        public int obsidianDelay();

        public boolean breakCrystals();

        public boolean dTap();

        public boolean chainCrystals();

        public boolean liftCrystals();

        public boolean launchHit();

        public boolean pingCompensation();

        public int windowOffset();

        public boolean visible();

        public double turnSpeed();

        public int aimHold();

        public double placeRange();

        public double breakRange();

        public double scanInterval();

        public double responseTimeout();

        public double killPause();

        public void highlight(BlockPos var1);

        public void engage(LivingEntity var1);

        public void status(String var1);
    }
}

