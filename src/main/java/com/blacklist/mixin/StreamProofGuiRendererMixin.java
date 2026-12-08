/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.minecraft.client.gui.render.GuiRenderer
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.GameRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.render.streamproof.StreamProofRuntime;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiRenderer.class})
public abstract class StreamProofGuiRendererMixin {
    @WrapOperation(method={"renderPreparedDraws"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/MinecraftClient;getFramebuffer()Lnet/minecraft/client/gl/Framebuffer;")})
    private Framebuffer a(MinecraftClient minecraftClient, Operation<Framebuffer> operation) {
        Framebuffer framebuffer = StreamProofRuntime.interfaceDrawTarget(this);
        return framebuffer != null ? framebuffer : (Framebuffer)operation.call(new Object[]{minecraftClient});
    }

    @Inject(method={"render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"}, at={@At(value="HEAD")})
    private void blacklist$guiFog(GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
        StreamProofRuntime.guiFog(this, gpuBufferSlice);
    }

    @WrapOperation(method={"renderPreparedDraws"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/GameRenderer;renderBlur()V")})
    private void x(GameRenderer gameRenderer, Operation<Void> operation) {
        if (!StreamProofRuntime.replaceMenuBlur(this)) {
            operation.call(new Object[]{gameRenderer});
        }
    }
}

