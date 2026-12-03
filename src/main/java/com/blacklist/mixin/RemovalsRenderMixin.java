/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.effect.StatusEffect
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.render.GameRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.CustomFOV;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.modules.render.Zoom;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={GameRenderer.class})
public class RemovalsRenderMixin {
    @Inject(method={"tiltViewWhenHurt"}, at={@At(value="HEAD")}, cancellable=true)
    private void hurt(MatrixStack matrixStack, float f, CallbackInfo callbackInfo) {
        if (Removals.removes("hurtCam")) {
            callbackInfo.cancel();
        }
    }

    @Redirect(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/util/math/MathHelper;lerp(FFF)F")}, require=1, allow=1)
    private float warp(float f, float f2, float f3) {
        return Removals.removesNauseaWarp() ? 0.0f : MathHelper.lerp((float)f, (float)f2, (float)f3);
    }

    @Redirect(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F")}, require=1, allow=1)
    private float nausea(ClientPlayerEntity clientPlayerEntity, RegistryEntry<StatusEffect> registryEntry, float f) {
        return registryEntry.equals((Object)StatusEffects.field_5916) && Removals.removesNauseaWarp() ? 0.0f : clientPlayerEntity.getEffectFadeFactor(registryEntry, f);
    }

    @Inject(method={"getFov"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistFov(Camera camera, float f, boolean bl, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        GameRenderer gameRenderer = (GameRenderer)this;
        if (gameRenderer.isRenderingPanorama()) {
            return;
        }
        if (Removals.removes("fov")) {
            callbackInfoReturnable.setReturnValue((Object)Float.valueOf(CustomFOV.fieldOfView(bl ? ((Integer)MinecraftClient.getInstance().options.getFov().getValue()).floatValue() : 70.0f)));
            return;
        }
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        if (guiAnimation != null && bl) {
            callbackInfoReturnable.setReturnValue((Object)Float.valueOf(guiAnimation.smoothFov(((Float)callbackInfoReturnable.getReturnValue()).floatValue())));
        }
        float f2 = CustomFOV.fieldOfView(((Float)callbackInfoReturnable.getReturnValue()).floatValue());
        callbackInfoReturnable.setReturnValue((Object)Float.valueOf(Zoom.fieldOfView(f2, gameRenderer.isRenderingPanorama())));
    }
}

