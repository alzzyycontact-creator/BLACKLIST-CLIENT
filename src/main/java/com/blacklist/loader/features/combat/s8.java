/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PlacementPick
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.PlacementPick;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;

public final class s8
implements PlacementPick {
    public static final PlacementPick l = new s8();

    public boolean placing(ClientPlayerEntity clientPlayerEntity) {
        return s8.f(clientPlayerEntity.getMainHandStack()) || s8.f(clientPlayerEntity.getOffHandStack());
    }

    private static boolean f(ItemStack itemStack) {
        return !itemStack.isEmpty() && (itemStack.getItem() instanceof BlockItem || itemStack.isOf(Items.END_CRYSTAL) || itemStack.isOf(Items.WATER_BUCKET) || itemStack.isOf(Items.LAVA_BUCKET));
    }
}

