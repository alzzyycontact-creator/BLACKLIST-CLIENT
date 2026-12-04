/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyReturnValue
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets={"net/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk"})
public class GuiChunkAnimationMixin {
    @Shadow
    private long field_64231;

    @ModifyReturnValue(method={"method_76298"}, at={@At(value="RETURN")})
    private float c(float f, long l) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        if (guiAnimation == null || !guiAnimation.isEnabled() || ((Boolean)guiAnimation.chunkUpdate.getValue()).booleanValue() || !guiAnimation.chunks()) {
            return f;
        }
        return (float)guiAnimation.chunkProgress((double)(l - this.field_64231) / (double)guiAnimation.durationMillis());
    }
}

