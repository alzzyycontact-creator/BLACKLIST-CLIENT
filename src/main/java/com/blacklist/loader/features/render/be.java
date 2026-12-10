/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KnifeKind
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.features.render.g5;
import com.blacklist.loader.features.render.i;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

public final class be {
    private static final String r = "/assets/blacklist-client/knives/";
    static final String[] U = new String[]{"galaxy_clouds", "galaxy_glow", "galaxy_stars"};
    private static final EnumMap<KnifeKind, i> L = new EnumMap(KnifeKind.class);
    private static boolean v;
    private static boolean f;
    private static i V;
    private static boolean emeraldLoaded;

    static Identifier emeraldTexture() { return Identifier.of("blacklist-client", "dynamic/knife_emerald"); }
    static boolean emeraldAvailable() { return emeraldLoaded; }

    public static Identifier e(KnifeKind knifeKind) {
        return Identifier.of("blacklist-client", "dynamic/knife_" + knifeKind.asset);
    }

    public static Identifier A(int n2) {
        return Identifier.of("blacklist-client", "dynamic/knife_" + U[n2]);
    }

    public static i z(KnifeKind knifeKind) {
        return v ? L.get(knifeKind) : null;
    }

    public static i s(KnifeKind knifeKind, boolean bl) {
        return v && knifeKind == KnifeKind.WATCH && bl ? V : be.z(knifeKind);
    }

    static void P() {
        if (f) {
            return;
        }
        BlacklistLog.info((String)"SwordModels", (String)"No resource reload loaded the sword models yet; loading them on first use", (Object[])new Object[0]);
        be.reload();
    }

    public static void reload() {
        AutoCloseable autoCloseable;
        int inputStream;
        f = true;
        v = false;
        L.clear();
        V = null;
        emeraldLoaded = false;
        rc.clearEmeraldUvCache();
        KnifeKind[] knifeKindArray = KnifeKind.values();
        int n2 = knifeKindArray.length;
        for (inputStream = 0; inputStream < n2; ++inputStream) {
            KnifeKind knifeKind2 = knifeKindArray[inputStream];
            try {
                L.put(knifeKind2, i.G(be.class.getResourceAsStream(r + knifeKind2.asset + ".bin")));
                continue;
            }
            catch (IOException iOException) {
                BlacklistLog.error((String)"SwordModels", (String)("Cannot load " + knifeKind2.asset + "; retaining vanilla sword"), (Throwable)iOException);
            }
        }
        try {
            V = i.G(be.class.getResourceAsStream("/assets/blacklist-client/knives/dress_watch_slim.bin")).v(L.get(KnifeKind.WATCH), "case");
        }
        catch (IOException iOException) {
            L.remove(KnifeKind.WATCH);
            BlacklistLog.error((String)"SwordModels", (String)"Cannot load slim watch; retaining vanilla sword", (Throwable)iOException);
        }
        try {
            for (int i2 = 0; i2 < U.length; ++i2) {
                String string = U[i2];
                try (InputStream inputStream2 = be.class.getResourceAsStream(r + string + ".png");){
                    if (inputStream2 == null) {
                        throw new IOException("Missing " + string + " texture");
                    }
                    NativeImage nativeImage = NativeImage.read(inputStream2);
                    try {
                        autoCloseable = new NativeImageBackedTexture(() -> "Blacklist knife " + string, nativeImage);
                    }
                    catch (RuntimeException runtimeException) {
                        nativeImage.close();
                        throw runtimeException;
                    }
                    try {
                        MinecraftClient.getInstance().getTextureManager().registerTexture(be.A(i2), (AbstractTexture)autoCloseable);
                        continue;
                    }
                    catch (RuntimeException runtimeException) {
                        ((NativeImageBackedTexture)autoCloseable).close();
                        throw runtimeException;
                    }
                }
            }
            BlacklistLog.debug((String)"SwordModels", (String)"Galaxy blade layers loaded: {}", (Object[])new Object[]{String.join((CharSequence)", ", U)});
        }
        catch (IOException | RuntimeException exception) {
            L.keySet().removeIf(knifeKind -> !knifeKind.nativeSwing());
            BlacklistLog.error((String)"SwordModels", (String)"Cannot load the galaxy blade finish; using vanilla swords for coated knives", (Throwable)exception);
        }
        // This original, small texture is optional: a load failure falls back to
        // the existing finish instead of taking the whole knife renderer down.
        try (InputStream emerald = be.class.getResourceAsStream(r + "emerald.png")) {
            if (emerald == null) throw new IOException("Missing emerald texture");
            NativeImage image = NativeImage.read(emerald);
            NativeImageBackedTexture texture;
            try {
                texture = new NativeImageBackedTexture(() -> "Blacklist emerald blade", image);
            } catch (RuntimeException failure) {
                image.close();
                throw failure;
            }
            try {
                MinecraftClient.getInstance().getTextureManager().registerTexture(emeraldTexture(), texture);
                emeraldLoaded = true;
            } catch (RuntimeException failure) {
                texture.close();
                throw failure;
            }
        } catch (IOException | RuntimeException failure) {
            BlacklistLog.error("SwordModels", "Cannot load emerald texture; using Galaxy instead", failure);
        }
        for (KnifeKind knifeKind3 : KnifeKind.values()) {
            try {
                autoCloseable = be.class.getResourceAsStream(r + knifeKind3.asset + ".png");
                try {
                    NativeImageBackedTexture nativeImageBackedTexture;
                    if (autoCloseable == null) {
                        throw new IOException("Missing knife texture");
                    }
                    NativeImage nativeImage2 = NativeImage.read((InputStream)autoCloseable);
                    try {
                        i i2 = L.get(knifeKind3);
                        if (i2 != null && !knifeKind3.nativeSwing()) {
                            L.put(knifeKind3, i2.k(nativeImage2.getWidth(), nativeImage2.getHeight(), nativeImage2::getColorArgb));
                        }
                        nativeImageBackedTexture = new NativeImageBackedTexture(() -> "Blacklist " + knifeKind3.asset, nativeImage2);
                    }
                    catch (RuntimeException runtimeException) {
                        nativeImage2.close();
                        throw runtimeException;
                    }
                    try {
                        MinecraftClient.getInstance().getTextureManager().registerTexture(be.e(knifeKind3), nativeImageBackedTexture);
                    }
                    catch (RuntimeException runtimeException) {
                        nativeImageBackedTexture.close();
                        throw runtimeException;
                    }
                }
                finally {
                    if (autoCloseable != null) {
                        ((InputStream)autoCloseable).close();
                    }
                }
            }
            catch (IOException | RuntimeException exception) {
                L.remove(knifeKind3);
                BlacklistLog.error((String)"SwordModels", (String)("Cannot load " + knifeKind3.asset + " texture; using vanilla sword"), (Throwable)exception);
            }
        }
        v = true;
        if (!L.containsKey(KnifeKind.WATCH)) {
            V = null;
        }
        for (Map.Entry entry : L.entrySet()) {
            if (((KnifeKind)entry.getKey()).nativeSwing()) continue;
            inputStream = ((i)entry.getValue()).Z().stream().mapToInt(l5 -> l5.T().length / 8).sum();
            BlacklistLog.debug((String)"SwordModels", (String)"{}: {} vertices, native palm fit Y={} Z={}, cached bevel shading", (Object[])new Object[]{((KnifeKind)entry.getKey()).label, inputStream, Float.valueOf(g5.F((KnifeKind)entry.getKey())), Float.valueOf(g5.a((KnifeKind)entry.getKey()))});
        }
        BlacklistLog.info((String)"SwordModels", (String)"Loaded {} sword models and textures", (Object[])new Object[]{L.size()});
    }

    private be() {
    }
}

