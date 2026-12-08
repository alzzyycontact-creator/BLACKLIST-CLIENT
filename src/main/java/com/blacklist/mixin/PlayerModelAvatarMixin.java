/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.component.DataComponentTypes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.PlayerModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityRenderer.class})
public class PlayerModelAvatarMixin {
    @Inject(method={"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklistPlayerModelBody(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel == null || playerLikeEntity != MinecraftClient.getInstance().player) {
            return;
        }
        playerModel.mark(null);
        if (!playerModel.replacesBody()) {
            return;
        }
        playerEntityRenderState.invisible = true;
        playerEntityRenderState.invisibleToPlayer = true;
        playerEntityRenderState.equippedLegsStack = playerEntityRenderState.equippedFeetStack = ItemStack.EMPTY;
        playerEntityRenderState.equippedHeadStack = playerEntityRenderState.equippedFeetStack;
        if (!playerEntityRenderState.equippedChestStack.contains(DataComponentTypes.GLIDER)) {
            playerEntityRenderState.equippedChestStack = ItemStack.EMPTY;
        }
        playerEntityRenderState.rightShoulderParrotVariant = null;
        playerEntityRenderState.leftShoulderParrotVariant = null;
        playerModel.mark((LivingEntityRenderState)playerEntityRenderState);
    }
}

