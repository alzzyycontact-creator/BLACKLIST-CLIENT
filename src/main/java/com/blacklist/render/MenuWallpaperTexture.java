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
 *  net.minecraft.client.texture.AbstractTexture
 */
package com.blacklist.render;

import com.blacklist.render.MipmappedTexture;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.AbstractTexture;

public final class MenuWallpaperTexture
extends AbstractTexture {
    public static final int MAX_SIDE = 4096;
    private final int e;
    private final int F;

    public MenuWallpaperTexture(String string, List<NativeImage> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("No wallpaper levels");
        }
        NativeImage nativeImage = list.getFirst();
        this.e = nativeImage.getWidth();
        this.F = nativeImage.getHeight();
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.glTexture = gpuDevice.createTexture(() -> string, 5, TextureFormat.RGBA8, this.e, this.F, 1, list.size());
        this.glTextureView = gpuDevice.createTextureView(this.glTexture);
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        for (int i = 0; i < list.size(); ++i) {
            commandEncoder.writeToTexture(this.glTexture, list.get(i), i, 0, 0, 0, list.get(i).getWidth(), list.get(i).getHeight(), 0, 0);
        }
        this.sampler = RenderSystem.getSamplerCache().get(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, true);
    }

    public int width() {
        return this.e;
    }

    public int height() {
        return this.F;
    }

    public static List<NativeImage> levels(NativeImage nativeImage) {
        ArrayList<NativeImage> arrayList = new ArrayList<NativeImage>();
        NativeImage nativeImage2 = nativeImage;
        try {
            int n;
            int n2 = Math.max(nativeImage.getWidth(), nativeImage.getHeight());
            if (n2 > 4096) {
                double d = 4096.0 / (double)n2;
                n = Math.max(1, (int)Math.round((double)nativeImage.getWidth() * d));
                int n3 = Math.max(1, (int)Math.round((double)nativeImage.getHeight() * d));
                NativeImage nativeImage3 = new NativeImage(n, n3, false);
                arrayList.add(nativeImage3);
                nativeImage.resizeSubRectTo(0, 0, nativeImage.getWidth(), nativeImage.getHeight(), nativeImage3);
                nativeImage.close();
            } else {
                arrayList.add(nativeImage);
            }
            nativeImage2 = null;
            NativeImage nativeImage4 = arrayList.getFirst();
            int n4 = MenuWallpaperTexture.levels(nativeImage4.getWidth(), nativeImage4.getHeight());
            for (n = 1; n < n4; ++n) {
                arrayList.add(MipmappedTexture.half(arrayList.getLast()));
            }
            return arrayList;
        }
        catch (RuntimeException runtimeException) {
            if (nativeImage2 != null) {
                nativeImage2.close();
            }
            MenuWallpaperTexture.close(arrayList);
            throw runtimeException;
        }
    }

    public static int levels(int n, int n2) {
        return 32 - Integer.numberOfLeadingZeros(Math.max(1, Math.min(n, n2)));
    }

    public static void close(List<NativeImage> list) {
        for (NativeImage nativeImage : list) {
            nativeImage.close();
        }
        list.clear();
    }
}

