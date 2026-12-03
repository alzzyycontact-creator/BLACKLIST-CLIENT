/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.UseInterval
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.UseInterval;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ProjectileItem;

public final class x
implements UseInterval {
    public static final UseInterval G = new x();
    private static final int P = 4;

    public int interval(ItemStack itemStack, ItemStack itemStack2, boolean bl, boolean bl2, boolean bl3, double d2) {
        if (!x.k(itemStack, bl, bl2, bl3) && !x.k(itemStack2, bl, bl2, bl3)) {
            return -1;
        }
        return x.s((int)d2);
    }

    public static int s(int n2) {
        return Math.clamp((long)n2, 1, 4);
    }

    public static boolean k(ItemStack itemStack, boolean bl, boolean bl2, boolean bl3) {
        if (itemStack == null || itemStack.isEmpty()) {
            return false;
        }
        Item item = itemStack.getItem();
        if (item instanceof BlockItem) {
            return bl;
        }
        if (item instanceof ProjectileItem || item instanceof EnderPearlItem) {
            return bl2;
        }
        return bl3;
    }
}

