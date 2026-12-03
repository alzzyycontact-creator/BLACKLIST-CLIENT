/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.CloudRenderMode
 *  net.minecraft.client.render.WorldRenderer
 *  net.minecraft.client.render.FrameGraphBuilder
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.render.streamproof.StreamProofRuntime;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.FrameGraphBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={WorldRenderer.class})
public class CloudRendererMixin {
    @Inject(method={"renderClouds"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRenderClouds(FrameGraphBuilder frameGraphBuilder, CloudRenderMode cloudRenderMode, Vec3d vec3d, long l, float f, int n, float f2, CallbackInfo callbackInfo) {
        if (CustomSky.active() && !CustomSky.getInstance().clouds() && !StreamProofRuntime.routesSky()) {
            callbackInfo.cancel();
        }
    }
}

