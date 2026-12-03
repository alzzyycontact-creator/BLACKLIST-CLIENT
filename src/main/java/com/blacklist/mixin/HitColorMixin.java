/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.render.entity.LivingEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.HitFX;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntityRenderer.class})
public class HitColorMixin {
    @Inject(method={"getMixColor"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistTint(LivingEntityRenderState livingEntityRenderState, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        HitFX hitFX = HitFX.getInstance();
        if (livingEntityRenderState.hurt && hitFX != null && hitFX.tintEnabled()) {
            callbackInfoReturnable.setReturnValue((Object)hitFX.hitColor());
        }
    }
}

