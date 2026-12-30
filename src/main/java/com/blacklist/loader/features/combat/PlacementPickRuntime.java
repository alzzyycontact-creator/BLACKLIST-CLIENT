package com.blacklist.loader.features.combat;

import com.blacklist.loader.PlacementPick;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;

public final class PlacementPickRuntime
implements PlacementPick {
    public static final PlacementPick l = new PlacementPickRuntime();

    public boolean placing(ClientPlayerEntity clientPlayerEntity) {
        return PlacementPickRuntime.f(clientPlayerEntity.getMainHandStack()) || PlacementPickRuntime.f(clientPlayerEntity.getOffHandStack());
    }

    private static boolean f(ItemStack itemStack) {
        return !itemStack.isEmpty() && (itemStack.getItem() instanceof BlockItem || itemStack.isOf(Items.END_CRYSTAL) || itemStack.isOf(Items.WATER_BUCKET) || itemStack.isOf(Items.LAVA_BUCKET));
    }
}

