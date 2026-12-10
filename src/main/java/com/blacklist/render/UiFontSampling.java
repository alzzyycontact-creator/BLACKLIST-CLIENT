/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.textures.GpuTexture
 */
package com.blacklist.render;

import com.blacklist.render.FontManager;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

public final class UiFontSampling {
    private static final Set<GpuTexture> i = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
    private static final Set<String> b = Arrays.stream(FontManager.Weight.values()).filter(weight -> weight != FontManager.Weight.HUD).map(weight -> weight.name().toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());

    private UiFontSampling() {
    }

    public static boolean register(GpuTexture gpuTexture, String string, boolean bl) {
        if (!UiFontSampling.smoothAtlas(string, bl)) {
            return false;
        }
        i.add(gpuTexture);
        return true;
    }

    public static boolean smoothTexture(GpuTexture gpuTexture) {
        return i.contains(gpuTexture);
    }

    public static boolean smoothAtlas(String string, boolean bl) {
        if (bl || string == null || !string.startsWith("blacklist-client:")) {
            return false;
        }
        int n = string.indexOf(47);
        return n > 0 && b.contains(string.substring("blacklist-client:".length(), n));
    }
}

