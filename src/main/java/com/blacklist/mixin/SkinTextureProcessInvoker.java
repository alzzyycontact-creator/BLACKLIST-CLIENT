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

