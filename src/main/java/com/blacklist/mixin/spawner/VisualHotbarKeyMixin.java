/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={MinecraftClient.class})
public abstract class VisualHotbarKeyMixin {
    @WrapOperation(method={"handleInputEvents"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/KeyBinding;wasPressed()Z")})
    private boolean g(KeyBinding keyBinding, Operation<Boolean> operation) {
        boolean bl = (Boolean)operation.call(new Object[]{keyBinding});
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!bl || !SpawnerHooks.visualInventory()) {
            return bl;
        }
        boolean bl2 = SpawnerHooks.reservedSlot(minecraftClient.player.getInventory().getSelectedSlot());
        if (keyBinding == minecraftClient.options.dropKey && bl2) {
            return false;
        }
        if (keyBinding == minecraftClient.options.swapHandsKey && (bl2 || SpawnerHooks.reservedSlot(40) || SpawnerHooks.transactionBusy())) {
            return false;
        }
        return bl;
    }

    @WrapOperation(method={"handleInputEvents"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V")})
    private void W(PlayerInventory playerInventory, int n, Operation<Void> operation) {
        if (SpawnerHooks.visualInventory()) {
            SpawnerHooks.selectVisual(n);
        } else {
            operation.call(new Object[]{playerInventory, n});
        }
    }
}

