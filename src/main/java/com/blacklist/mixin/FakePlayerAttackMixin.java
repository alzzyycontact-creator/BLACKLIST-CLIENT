package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakePlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerInteractionManager.class})
public abstract class FakePlayerAttackMixin {
    @Inject(method={"attackEntity"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendPacket(Lnet/minecraft/network/packet/Packet;)V")}, require=1, allow=1)
    private void blacklistHitFakePlayer(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (playerEntity == MinecraftClient.getInstance().player) {
            FakePlayer.onAttack(entity);
        }
    }
}

