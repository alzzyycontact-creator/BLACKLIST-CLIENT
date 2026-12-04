/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;

public interface TotemGuard
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public boolean holdsInput(ClientPlayerEntity var1);

    public boolean busy(boolean var1);

    public void serverSlot(int var1, int var2, int var3);

    public void serverInventory(int var1);

    public void serverResync(int var1, int var2);

    public void entityEvent(Entity var1, byte var2);

    public void timeSync();

    public void swapSent();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public ModeSetting mode();

        public NumberSetting healthThreshold();

        public BooleanSetting absorption();

        public ModeSetting swapMode();

        public ModeSetting style();

        public NumberSetting clickDelay();

        public NumberSetting clickDelayMax();

        public BooleanSetting offhandKey();

        public BooleanSetting openInventory();

        public NumberSetting delay();

        public NumberSetting randomDelay();

        public BooleanSetting refill();

        public NumberSetting reserves();

        public BooleanSetting inventoryScreen();
    }
}

