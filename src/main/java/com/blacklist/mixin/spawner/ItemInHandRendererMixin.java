/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.render.item.HeldItemRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HeldItemRenderer.class})
public abstract class ItemInHandRendererMixin {
    @Shadow
    private ItemStack mainHand;
    @Shadow
    private ItemStack offHand;

    @Inject(method={"resetEquipProgress"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$keepPlacementModel(Hand hand, CallbackInfo callbackInfo) {
        if (!SpawnerHooks.keepsPlacementHand(hand)) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (hand == Hand.field_5808) {
            this.mainHand = clientPlayerEntity.getMainHandStack();
        } else {
            this.offHand = clientPlayerEntity.getOffHandStack();
        }
        callbackInfo.cancel();
    }

    @Inject(method={"updateHeldItems"}, at={@At(value="HEAD")})
    private void fakeSpawner$keepAcknowledgedPlacementModel(CallbackInfo callbackInfo) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (SpawnerHooks.keepsPlacementHand(Hand.field_5808)) {
            this.mainHand = clientPlayerEntity.getMainHandStack();
        }
        if (SpawnerHooks.keepsPlacementHand(Hand.field_5810)) {
            this.offHand = clientPlayerEntity.getOffHandStack();
        }
    }
}

