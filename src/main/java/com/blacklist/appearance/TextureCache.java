/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.NativeImageBackedTexture
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.appearance;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Base64;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

public final class TextureCache {
    public static NativeImage decode(String string, boolean bl) throws IOException {
        if (string.isEmpty()) {
            return null;
        }
        if (string.length() > 175000) {
            throw new IOException("PNG exceeds 128 KiB");
        }
        byte[] byArray = Base64.getDecoder().decode(string);
        TextureCache.validate(byArray, bl);
        return NativeImage.read((InputStream)new ByteArrayInputStream(byArray));
    }

    public static void validate(byte[] byArray, boolean bl) throws IOException {
        if (byArray.length < 33 || byArray.length > 131072) {
            throw new IOException("PNG must be at most 128 KiB");
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
        if (byteBuffer.getLong() != -8552249625308161526L || byteBuffer.getInt() != 13 || byteBuffer.getInt() != 1229472850) {
            throw new IOException("Expected PNG");
        }
        int n = byteBuffer.getInt();
        int n2 = byteBuffer.getInt();
        if (bl ? n != 64 || n2 != 64 : n < 64 || n > 512 || n2 * 2 != n || (n & n - 1) != 0) {
            throw new IOException(bl ? "Skin must be 64x64 PNG" : "Cape must be 64x32, 128x64, 256x128 or 512x256 PNG");
        }
    }

    public static Identifier register(String string, NativeImage nativeImage) {
        if (nativeImage == null) {
            return null;
        }
        Identifier identifier = Identifier.of((String)"blacklist-client", (String)("appearance/" + string));
        MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, (AbstractTexture)new NativeImageBackedTexture(() -> ((Identifier)identifier).toString(), nativeImage));
        return identifier;
    }

    public static void release(Identifier identifier) {
        if (identifier != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(identifier);
        }
    }
}

