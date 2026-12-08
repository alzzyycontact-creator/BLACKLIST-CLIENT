/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public interface RodThrow
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public void beforeInput();

    public void manualSelection();

    public boolean holdingRod();

    public void yieldForAttack();

    public double trackingRange();

    public Vec3d auraAim(LivingEntity var1);

    public void modeChanged();

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public ModeSetting mode();

        public NumberSetting range();

        public NumberSetting delay();

        public NumberSetting timeout();
    }
}

