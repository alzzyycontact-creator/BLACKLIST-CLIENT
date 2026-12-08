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
import com.blacklist.module.modules.bot.MacePvPBot;
import com.blacklist.loader.LoaderWorkspace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerInteractionManager.class})
public abstract class MaceAttackMixin {
    @Inject(method={"attackEntity"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V")}, require=1, allow=1)
    private void blacklistSelectMace(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        Mace mace = Mace.getInstance();
        MacePvPBot bot = activeBot();
        if (playerEntity == MinecraftClient.getInstance().player && playerEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
            if (bot != null && !CombatPortSupport.actedThisTick(clientPlayerEntity)) {
                bot.beforeAttack(clientPlayerEntity, entity);
            } else if (mace != null && mace.isRuntimeActive() && !CombatPortSupport.actedThisTick(clientPlayerEntity)) {
                mace.beforeAttack(clientPlayerEntity, entity);
            }
        }
    }

    @Inject(method={"attackEntity"}, at={@At(value="TAIL")}, require=1, allow=1)
    private void blacklistStunSlamSmash(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        Mace mace = Mace.getInstance();
        MacePvPBot bot = activeBot();
        if (playerEntity == MinecraftClient.getInstance().player && playerEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
            if (bot != null) {
                bot.afterAttack(clientPlayerEntity, entity);
            } else if (mace != null && mace.isRuntimeActive()) {
                mace.afterAttack(clientPlayerEntity, entity);
            }
        }
    }

    private static MacePvPBot activeBot() {
        LoaderWorkspace workspace = LoaderWorkspace.get();
        if (workspace == null) return null;
        MacePvPBot bot = workspace.getModule(MacePvPBot.class);
        return bot != null && bot.isRuntimeActive() ? bot : null;
    }
}

