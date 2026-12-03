/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.fog.AtmosphericFogModifier
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.fog.FogData
 *  net.minecraft.client.render.RenderTickCounter
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.DistanceFog;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.streamproof.StreamProofRuntime;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AtmosphericFogModifier.class})
public class FogRendererMixin {
    @Inject(method={"applyStartEndModifier"}, at={@At(value="RETURN")})
    private void onApplyFogDistances(FogData fogData, Camera camera, ClientWorld clientWorld, float f, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        CustomSky customSky = CustomSky.getInstance();
        if (CustomSky.active()) {
            float f2 = customSky.getFogDistance();
            fogData.environmentalStart *= f2;
            fogData.environmentalEnd *= f2;
            fogData.renderDistanceStart *= f2;
            fogData.renderDistanceEnd *= f2;
            fogData.skyEnd *= f2;
            fogData.cloudEnd *= f2;
        }
        if (DistanceFog.clearsSky()) {
            fogData.skyEnd = Math.max(fogData.skyEnd, 512.0f);
        }
    }

    @Inject(method={"getFogColor"}, at={@At(value="RETURN")}, cancellable=true)
    private void onGetFogColor(ClientWorld clientWorld, Camera camera, int n, float f, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        CustomSky customSky = CustomSky.getInstance();
        SkyShader skyShader = SkyShader.getInstance();
        if (CustomSky.active()) {
            if (!customSky.matchFog()) {
                return;
            }
            callbackInfoReturnable.setReturnValue((Object)customSky.palette().horizon());
        } else if (skyShader != null && skyShader.activeForCurrentDimension()) {
            callbackInfoReturnable.setReturnValue((Object)skyShader.fogColor());
        }
    }
}

