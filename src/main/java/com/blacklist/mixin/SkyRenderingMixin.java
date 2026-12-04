/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.SkyRenderState
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.SkyRendering
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.streamproof.StreamProofRuntime;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SkyRendering.class})
public class SkyRenderingMixin {
    @Inject(method={"renderTopSky"}, at={@At(value="HEAD")}, cancellable=true)
    private void renderCustomSky(CallbackInfo callbackInfo) {
        if (this.X()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderEndSky"}, at={@At(value="HEAD")}, cancellable=true)
    private void renderCustomEndSky(CallbackInfo callbackInfo) {
        if (this.X()) {
            callbackInfo.cancel();
        }
    }

    @Unique
    private boolean X() {
        boolean bl;
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer framebuffer2 = StreamProofRuntime.skyTarget(framebuffer);
        boolean bl2 = bl = framebuffer2 != framebuffer;
        if (CustomSky.active()) {
            return CustomSky.getInstance().render(framebuffer2) && !bl;
        }
        SkyShader skyShader = SkyShader.getInstance();
        return skyShader != null && skyShader.activeForCurrentDimension() && skyShader.render(framebuffer2) && !bl;
    }

    @Unique
    private static boolean y() {
        SkyShader skyShader = SkyShader.getInstance();
        return skyShader != null && skyShader.suppressVanillaSky();
    }

    @Inject(method={"renderCelestialBodies"}, at={@At(value="HEAD")}, cancellable=true)
    private void hidePresetCelestials(CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (SkyRenderingMixin.y()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"updateRenderState"}, at={@At(value="RETURN")})
    private void extractCustomSky(ClientWorld clientWorld, float f, Camera camera, SkyRenderState skyRenderState, CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (!CustomSky.active()) {
            return;
        }
        skyRenderState.starBrightness = CustomSky.getInstance().proceduralStars() ? 0.0f : CustomSky.getInstance().stars() * skyRenderState.rainGradient;
    }

    @Inject(method={"renderSun"}, at={@At(value="HEAD")}, cancellable=true)
    private void hideSun(CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (CustomSky.active() && !CustomSky.getInstance().sun()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderMoon"}, at={@At(value="HEAD")}, cancellable=true)
    private void hideMoon(CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (CustomSky.active() && !CustomSky.getInstance().moon()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderSkyDark"}, at={@At(value="HEAD")}, cancellable=true)
    private void hideDarkDisc(CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (CustomSky.active() || SkyRenderingMixin.y()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderGlowingSky"}, at={@At(value="HEAD")}, cancellable=true)
    private void hideVanillaSunset(CallbackInfo callbackInfo) {
        if (StreamProofRuntime.routesSky()) {
            return;
        }
        if (CustomSky.active() || SkyRenderingMixin.y()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"close"}, at={@At(value="HEAD")})
    private void closeCustomSky(CallbackInfo callbackInfo) {
        CustomSky.closeSky();
    }
}

