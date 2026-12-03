/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.fog.FogModifier
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.render.Camera
 *  net.minecraft.block.enums.CameraSubmersionType
 *  net.minecraft.client.render.fog.StatusEffectFogModifier
 *  net.minecraft.client.render.fog.FogRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.Removals;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FogRenderer.class})
public class RemovalsFogMixin {
    @Inject(method={"getCameraSubmersionType"}, at={@At(value="RETURN")}, cancellable=true)
    private void fluid(Camera camera, CallbackInfoReturnable<CameraSubmersionType> callbackInfoReturnable) {
        if (callbackInfoReturnable.getReturnValue() == CameraSubmersionType.field_27886 && Removals.removes("water") || callbackInfoReturnable.getReturnValue() == CameraSubmersionType.field_27885 && Removals.removes("lava")) {
            callbackInfoReturnable.setReturnValue((Object)CameraSubmersionType.field_60563);
        }
    }

    @Redirect(method={"getFogColor", "applyFog"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z")}, require=2, allow=2)
    private boolean status(FogModifier fogModifier, CameraSubmersionType cameraSubmersionType, Entity entity) {
        return (!(fogModifier instanceof StatusEffectFogModifier) || !Removals.removesStatusFog()) && fogModifier.shouldApply(cameraSubmersionType, entity);
    }
}

