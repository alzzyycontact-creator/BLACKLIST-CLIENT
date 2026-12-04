/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.font.GlyphAtlasTexture
 *  net.minecraft.client.font.TextRenderLayerSet
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.UiFontSampling;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.function.Supplier;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.font.GlyphAtlasTexture;
import net.minecraft.client.font.TextRenderLayerSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GlyphAtlasTexture.class})
public abstract class SmoothFontTextureMixin
extends AbstractTexture {
    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    private void smoothBlacklistUi(Supplier<String> supplier, TextRenderLayerSet textRenderLayerSet, boolean bl, CallbackInfo callbackInfo) {
        String string = supplier.get();
        if (UiFontSampling.register(this.glTexture, string, bl)) {
            this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            BlacklistLog.debug("Font", "Linear UI glyph sampling selected for {}", string);
        }
    }
}

