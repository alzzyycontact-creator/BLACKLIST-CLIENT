/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.PlayerSkinTextureDownloader
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package com.blacklist.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={PlayerSkinTextureDownloader.class})
public interface SkinTextureProcessInvoker {
    @Invoker(value="remapTexture")
    public static NativeImage blacklistProcessSkin(NativeImage nativeImage, String string) {
        throw new AssertionError((Object)"Mixin invoker");
    }
}

