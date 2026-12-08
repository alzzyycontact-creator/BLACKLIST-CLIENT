/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.CloudRenderMode
 *  net.minecraft.client.render.CloudRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.streamproof.StreamProofRuntime;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={CloudRenderer.class})
public class BlacklistCloudRendererMixin {
    @Inject(method={"renderClouds"}, at={@At(value="HEAD")}, cancellable=true)
    private void clouds(int n, CloudRenderMode cloudRenderMode, float f, Vec3d vec3d, long l, float f2, CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        SkyShader skyShader = SkyShader.getInstance();
        if (skyShader != null && skyShader.suppressVanillaSky()) {
            callbackInfo.cancel();
        }
    }
}

