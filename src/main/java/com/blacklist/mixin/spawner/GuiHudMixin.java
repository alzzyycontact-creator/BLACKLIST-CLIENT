/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.gui.hud.InGameHud
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={InGameHud.class})
public abstract class GuiHudMixin {
    @WrapOperation(method={"renderHotbar"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;getStack(I)Lnet/minecraft/item/ItemStack;")})
    private ItemStack G(PlayerInventory playerInventory, int n, Operation<ItemStack> operation) {
        int n2 = SpawnerHooks.visualInventory() ? SpawnerHooks.actualSlot(n) : n;
        return n2 < 0 ? ItemStack.EMPTY : SpawnerHooks.previewStack(n2, (ItemStack)operation.call(new Object[]{playerInventory, n2}));
    }

    @WrapOperation(method={"renderHotbar"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;getSelectedSlot()I")})
    private int H(PlayerInventory playerInventory, Operation<Integer> operation) {
        return SpawnerHooks.visualSelected((Integer)operation.call(new Object[]{playerInventory}));
    }
}

