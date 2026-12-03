/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.GlyphGuiElementRenderState
 *  net.minecraft.client.font.TextDrawable
 *  net.minecraft.client.gl.GpuSampler
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.render.UiFontSampling;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.GlyphGuiElementRenderState;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.gl.GpuSampler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={GlyphGuiElementRenderState.class})
public abstract class SmoothGuiTextMixin {
    @Shadow
    @Final
    private TextDrawable renderable;

    @Inject(method={"textureSetup()Lnet/minecraft/client/texture/TextureSetup;"}, at={@At(value="HEAD")}, cancellable=true)
    private void smoothBlacklistGuiText(CallbackInfoReturnable<TextureSetup> callbackInfoReturnable) {
        GpuTextureView gpuTextureView = this.renderable.textureView();
        GpuTexture gpuTexture = gpuTextureView.texture();
        if (gpuTexture.getFormat() == TextureFormat.RED8 && UiFontSampling.smoothTexture(gpuTexture)) {
            callbackInfoReturnable.setReturnValue((Object)TextureSetup.withLightmap((GpuTextureView)gpuTextureView, (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR)));
        }
    }
}

