/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={PlayerInventory.class})
public class PlayerInventoryMixin {
    @Unique
    private boolean O;

    @ModifyVariable(method={"setSelectedSlot"}, at={@At(value="HEAD")}, argsOnly=true)
    private int blacklistRig$visualCardSelection(int n) {
        return ((PlayerInventory)(Object)this).player == MinecraftClient.getInstance().player ? RigHooks.selectSlot(n) : n;
    }

    @Inject(method={"dropSelectedItem"}, at={@At(value="HEAD")})
    private void blacklistRig$preferDroppedIdentity(boolean bl, CallbackInfoReturnable<ItemStack> callbackInfoReturnable) {
        if (((PlayerInventory)(Object)this).player == MinecraftClient.getInstance().player) {
            RigHooks.preferHeld();
        }
    }

    @Inject(method={"dropSelectedItem"}, at={@At(value="RETURN")})
    private void blacklistRig$releaseDroppedCard(boolean bl, CallbackInfoReturnable<ItemStack> callbackInfoReturnable) {
        PlayerInventory playerInventory = (PlayerInventory)(Object)this;
        if (playerInventory.player == MinecraftClient.getInstance().player && !((ItemStack)callbackInfoReturnable.getReturnValue()).isEmpty()) {
            RigHooks.manualCardDrop(playerInventory.getSelectedSlot());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"setSelectedSlot"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$protectRigRodSlot(int n, CallbackInfo callbackInfo) {
        if (this.O) {
            return;
        }
        int n2 = RigHooks.rodRedirect(n);
        if (n2 < 0) {
            return;
        }
        callbackInfo.cancel();
        this.O = true;
        try {
            ((PlayerInventory)(Object)this).setSelectedSlot(n2);
        }
        finally {
            this.O = false;
        }
    }
}

