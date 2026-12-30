package com.blacklist.mixin;

import com.blacklist.module.modules.combat.ShieldBreaker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerInteractionManager.class}, priority=900)
public abstract class ShieldBreakerAttackMixin {
    @Inject(method={"attackEntity"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V")}, require=1, allow=1)
    private void blacklistShieldBreakerAxe(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (playerEntity == MinecraftClient.getInstance().player && playerEntity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
            ShieldBreaker.beforeAttack(clientPlayerEntity, entity);
        }
    }
}

