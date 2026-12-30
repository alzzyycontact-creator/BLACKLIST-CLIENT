package com.blacklist.mixin;

import com.blacklist.module.modules.combat.Backtrack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerInteractionManager.class})
public abstract class BacktrackAttackMixin {
    @Inject(method={"attackEntity"}, at={@At(value="TAIL")})
    private void trackAttackedEntity(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (playerEntity == MinecraftClient.getInstance().player) {
            Backtrack.attacked(entity);
        }
    }
}

