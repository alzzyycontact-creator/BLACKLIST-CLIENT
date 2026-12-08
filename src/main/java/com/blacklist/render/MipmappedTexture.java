/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.ReloadableTexture
 *  net.minecraft.client.texture.TextureContents
 *  net.minecraft.util.Identifier
 *  net.minecraft.resource.ResourceManager
 */
package com.blacklist.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import java.io.IOException;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.util.Identifier;
import net.minecraft.resource.ResourceManager;

public class MipmappedTexture
extends ReloadableTexture {
    private final boolean d;

    public MipmappedTexture(Identifier identifier) {
        this(identifier, true);
    }

    protected MipmappedTexture(Identifier identifier, boolean bl) {
        super(identifier);
        this.d = bl;
    }

    public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
        return TextureContents.load((ResourceManager)resourceManager, (Identifier)this.getId());
    }

    public void reload(TextureContents textureContents) {
        super.reload(textureContents);
        if (!this.d) {
            return;
        }
        AddressMode addressMode = textureContents.clamp() ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT;
        FilterMode filterMode = textureContents.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
        this.sampler = RenderSystem.getSamplerCache().get(addressMode, addressMode, filterMode, filterMode, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void load(NativeImage nativeImage) {
        if (!this.d) {
            super.load(nativeImage);
            return;
        }
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.close();
        int n = MipmappedTexture.levels(nativeImage.getWidth(), nativeImage.getHeight());
        Identifier identifier = this.getId();
        this.glTexture = gpuDevice.createTexture(() -> String.valueOf(identifier) + " (mipmapped)", 5, TextureFormat.RGBA8, nativeImage.getWidth(), nativeImage.getHeight(), 1, n);
        this.glTextureView = gpuDevice.createTextureView(this.glTexture);
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        commandEncoder.writeToTexture(this.glTexture, nativeImage, 0, 0, 0, 0, nativeImage.getWidth(), nativeImage.getHeight(), 0, 0);
        NativeImage nativeImage2 = nativeImage;
        try {
            for (int i = 1; i < n; ++i) {
                NativeImage nativeImage3 = MipmappedTexture.half(nativeImage2);
                if (nativeImage2 != nativeImage) {
                    nativeImage2.close();
                }
                nativeImage2 = nativeImage3;
                commandEncoder.writeToTexture(this.glTexture, nativeImage2, i, 0, 0, 0, nativeImage2.getWidth(), nativeImage2.getHeight(), 0, 0);
            }
        }
        finally {
            if (nativeImage2 != nativeImage) {
                nativeImage2.close();
            }
        }
    }

    public static int levels(int n, int n2) {
        return 32 - Integer.numberOfLeadingZeros(Math.max(1, Math.max(n, n2)));
    }

    static NativeImage half(NativeImage nativeImage) {
        int n = Math.max(1, nativeImage.getWidth() / 2);
        int n2 = Math.max(1, nativeImage.getHeight() / 2);
        NativeImage nativeImage2 = new NativeImage(n, n2, false);
        int n3 = nativeImage.getWidth() - 1;
        int n4 = nativeImage.getHeight() - 1;
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n; ++j) {
                int n5;
                int n6;
                long l = 0L;
                long[] lArray = new long[3];
                long[] lArray2 = new long[3];
                for (n6 = 0; n6 < 2; ++n6) {
                    for (n5 = 0; n5 < 2; ++n5) {
                        int n7 = nativeImage.getColorArgb(Math.min(n3, j * 2 + n5), Math.min(n4, i * 2 + n6));
                        int n8 = n7 >>> 24;
                        l += (long)n8;
                        int n9 = 0;
                        while (n9 < 3) {
                            int n10 = n7 >> 16 - 8 * n9 & 0xFF;
                            int n11 = n9;
                            lArray[n11] = lArray[n11] + (long)n10 * (long)n8;
                            int n12 = n9++;
                            lArray2[n12] = lArray2[n12] + (long)n10;
                        }
                    }
                }
                n6 = (int)((l + 2L) / 4L) << 24;
                for (n5 = 0; n5 < 3; ++n5) {
                    n6 |= (int)(l == 0L ? (lArray2[n5] + 2L) / 4L : (lArray[n5] + l / 2L) / l) << 16 - 8 * n5;
                }
                nativeImage2.setColorArgb(j, i, n6);
            }
        }
        return nativeImage2;
    }
}

