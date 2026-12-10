/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.item.ItemStack
 */
package com.blacklist.loader;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public interface ArmorSwap
extends AutoCloseable {
    public void tick(Host var1);

    public void reset();

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public boolean canEquip(ItemStack var1, EquipmentSlot var2);

        public int protection(ItemStack var1, EquipmentSlot var2);
    }
}

