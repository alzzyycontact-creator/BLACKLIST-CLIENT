/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.EntityRenderManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.KillFX;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EntityRenderManager.class})
public final class KillFxCorpseMixin {
    @Inject(method={"getAndUpdateRenderState"}, at={@At(value="RETURN")})
    private void blacklistTagCorpse(Entity entity, float f, CallbackInfoReturnable<EntityRenderState> callbackInfoReturnable) {
        KillFX killFX = KillFX.getInstance();
        if (killFX != null && killFX.hasFinishers()) {
            killFX.tag(entity, (EntityRenderState)callbackInfoReturnable.getReturnValue());
        }
    }

    @Inject(method={"render(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/render/state/CameraRenderState;DDDLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistReplaceCorpse(EntityRenderState entityRenderState, CameraRenderState cameraRenderState, double d, double d2, double d3, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, CallbackInfo callbackInfo) {
        KillFX killFX = KillFX.getInstance();
        if (killFX != null && killFX.hasFinishers() && killFX.replaces(entityRenderState)) {
            callbackInfo.cancel();
        }
    }
}

