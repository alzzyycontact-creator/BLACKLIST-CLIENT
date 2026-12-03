/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package com.blacklist.loader;

import net.minecraft.item.ItemStack;

public interface UseInterval
extends AutoCloseable {
    public int interval(ItemStack var1, ItemStack var2, boolean var3, boolean var4, boolean var5, double var6);

    @Override
    default public void close() {
    }
}

