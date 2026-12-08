/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.render.entity.EntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.ControlServices;
import com.blacklist.appearance.DisplayNames;
import com.blacklist.module.modules.render.Nametags;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityRenderer.class})
public class NametagMixin {
    @Inject(method={"updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklistLabel(Entity entity, EntityRenderState entityRenderState, float f, CallbackInfo callbackInfo) {
        Nametags nametags;
        if (entity instanceof PlayerEntity && entityRenderState.displayName != null) {
            entityRenderState.displayName = DisplayNames.player(entity.getUuid(), ((PlayerEntity)entity).getGameProfile().name(), entityRenderState.displayName);
        }
        if ((nametags = ControlServices.module(Nametags.class)) != null && nametags.isEnabled() && nametags.replacesLabel(entity)) {
            entityRenderState.displayName = null;
            if (entityRenderState instanceof PlayerEntityRenderState) {
                PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)entityRenderState;
                playerEntityRenderState.playerName = null;
            }
        }
    }
}

