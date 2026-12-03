/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.util.Identifier
 */
package com.blacklist.appearance;

import com.google.gson.JsonObject;
import com.blacklist.appearance.AppearanceState;
import com.blacklist.appearance.TextureCache;
import java.util.UUID;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

public final class LocalAppearance {
    public static Entry own;

    public static Entry get(UUID uUID, UUID uUID2) {
        return uUID2.equals(uUID) ? own : null;
    }

    public static Entry create(String string, AppearanceState appearanceState, NativeImage nativeImage, NativeImage nativeImage2) {
        return new Entry(TextureCache.register(string + "/skin", nativeImage), TextureCache.register(string + "/cape", nativeImage2), appearanceState.slim(), appearanceState.hideCape(), appearanceState.name(), appearanceState.cosmetics());
    }

    public static void clear() {
        if (own != null) {
            own.close();
        }
        own = null;
    }

    private LocalAppearance() {
    }

    public record Entry(Identifier skin, Identifier cape, boolean slim, boolean hideCape, String name, JsonObject cosmetics) {
        void close() {
            TextureCache.release(this.skin);
            TextureCache.release(this.cape);
        }
    }
}

