package com.blacklist.render.vamp;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;


/**
 * The Chams patterns baked into textures for world visuals (Block Overlay, Trails).
 * Each pattern gives two grey textures: "fill" (the shaded cells, opaque) and "line" (white, alpha = pattern line),
 * which are tinted with the visual's colours, so colour changes cost nothing.
 */
public final class PatternTex {
    static final int SIZE = 256;
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private static int generation=-1;
    private static void checkGeneration() {
        int now=com.blacklist.render.PostEffects.resourceGeneration;
        if(generation==now)return;
        var textures=MinecraftClient.getInstance().getTextureManager();
        for(Identifier id:CACHE.values())textures.destroyTexture(id);
        CACHE.clear();generation=now;
    }

    private PatternTex() {
    }

    /** Pattern index from its name (0 = none). */
    static int index(String name) {
        return Math.max(0, PatternMath.NAMES.indexOf(name));
    }

    /** Texture id of the fill (line = false) or line (line = true) layer; cells per texture = cells. */
    public static Identifier get(int pattern, double cells, boolean line) {
        checkGeneration();
        int c = (int) Math.round(cells * 2);
        String key = pattern + "_" + c + (line ? "_l" : "_f");
        Identifier id = CACHE.get(key);
        if (id == null) {
            id = Identifier.of("blacklist-client", "visuals/pattern_" + key);
            NativeImage img = new NativeImage(SIZE, SIZE, false);
            double scale = (c / 2.0) / SIZE;
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    double[] v = PatternMath.sample(pattern, x * scale, y * scale);
                    double l = Math.max(0, Math.min(1, v[0])), cell = Math.max(0, Math.min(1, v[1]));
                    int argb;
                    if (line) {
                        argb = ((int) Math.round(l * 255) << 24) | 0xFFFFFF;
                    } else {
                        int g = (int) Math.round(255 * (0.45 + 0.55 * cell));
                        argb = 0xFF000000 | (g << 16) | (g << 8) | g;
                    }
                    img.setColorArgb(x, y, argb);
                }
            }
            String label = "BlackList visual pattern " + key;
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> label, img));
            CACHE.put(key, id);
        }
        return id;
    }
}
