/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.client.render.GameRenderer
 *  net.minecraft.client.render.RenderTickCounter
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.render.DistanceFogRenderer;
import com.blacklist.render.FrameBuffers;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GameRenderer.class})
public class VisualFrameMixin {
    @Inject(method={"render"}, at={@At(value="HEAD")})
    private void blacklistFrame(RenderTickCounter renderTickCounter, boolean bl, CallbackInfo callbackInfo) {
        StreamProofRuntime.beginFrame();
        VisualClock.frame(renderTickCounter.getTickProgress(false));
        PostEffects.beginExtraction();
        RenderProfiler.beginFrame();
        StreamProofRuntime.beginRender();
        FrameBuffers.beginFrame();
        PostEffects.beginFrame();
        CustomSky.beginFrame();
        SkyShader skyShader = SkyShader.getInstance();
        if (skyShader != null) {
            skyShader.beginFrame();
        }
    }

    @ModifyArg(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/RawProjectionMatrix;set(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;")})
    private Matrix4f blacklistWorldProjection(Matrix4f matrix4f) {
        DistanceFogRenderer.projection(matrix4f);
        return matrix4f;
    }

    @Inject(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")})
    private void blacklistBeforeGui(CallbackInfo callbackInfo) {
        MotionBlur.renderFrame();
        WorldColor.renderFrame();
        PostEffects.beforeGui();
    }

    @ModifyExpressionValue(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/GameRenderer;getFov(Lnet/minecraft/client/render/Camera;FZ)F", ordinal=0)})
    private float W(float f) {
        RenderFrameContext.fov(f);
        return f;
    }

    @ModifyExpressionValue(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/GameRenderer;getFov(Lnet/minecraft/client/render/Camera;FZ)F", ordinal=1)})
    private float l(float f) {
        RenderFrameContext.hudFov(f);
        return f;
    }

    @Inject(method={"renderWorld"}, at={@At(value="INVOKE", target="Lcom/mojang/blaze3d/systems/CommandEncoder;clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V")})
    private void blacklistBeforeHand(CallbackInfo callbackInfo) {
        StreamProofRuntime.beforeHandDepthClear();
    }

    @Inject(method={"render"}, at={@At(value="INVOKE", shift=At.Shift.AFTER, target="Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")})
    private void blacklistAfterGui(CallbackInfo callbackInfo) {
        StreamProofRuntime.afterGui();
        com.blacklist.gui.ReviewFrameRecorder.capture();
        String screenshot = Boolean.getBoolean("blacklist.smoke.mainMenu") ? com.blacklist.gui.MainMenu.takeSmokeScreenshotRequest() : null;
        String worldScreenshot = Boolean.getBoolean("blacklist.smoke.world") ? com.blacklist.loader.WorldSmoke.takeScreenshotRequest() : null;
        if (worldScreenshot != null) screenshot = worldScreenshot;
        if (Boolean.getBoolean("blacklist.smoke.review")) {
            String reviewScreenshot = com.blacklist.gui.GuiReviewSmoke.takeScreenshotRequest();
            if (reviewScreenshot != null) screenshot = reviewScreenshot;
        }
        if (screenshot != null) {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            net.minecraft.client.util.ScreenshotRecorder.saveScreenshot(client.runDirectory,
                    screenshot, client.getFramebuffer(), 1, text -> {});
        }
    }
}

