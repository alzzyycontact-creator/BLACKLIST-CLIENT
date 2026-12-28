/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CombatPortSupport;
import com.blacklist.module.modules.combat.Mace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks the mace module into the attack call.
 *
 * <p>The bot that used to share these hooks is gone with the rest of the Noble set, so
 * only the player's own mace module is consulted now.
 */
@Mixin(value={ClientPlayerInteractionManager.class})
public abstract class MaceAttackMixin {
    @Inject(method={"attackEntity"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V")}, require=1, allow=1)
    private void blacklistSelectMace(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        Mace mace = Mace.getInstance();
        if (playerEntity == MinecraftClient.getInstance().player && playerEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
            if (mace != null && mace.isRuntimeActive() && !CombatPortSupport.actedThisTick(clientPlayerEntity)) {
                mace.beforeAttack(clientPlayerEntity, entity);
            }
        }
    }

    @Inject(method={"attackEntity"}, at={@At(value="TAIL")}, require=1, allow=1)
    private void blacklistStunSlamSmash(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        Mace mace = Mace.getInstance();
        if (playerEntity == MinecraftClient.getInstance().player && playerEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
            if (mace != null && mace.isRuntimeActive()) {
                mace.afterAttack(clientPlayerEntity, entity);
            }
        }
    }
}
