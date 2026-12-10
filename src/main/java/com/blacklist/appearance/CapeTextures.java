/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.PlayerSkinTextureDownloader
 *  net.minecraft.util.AssetInfo$TextureAsset
 *  net.minecraft.util.Util
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.appearance;

import com.blacklist.appearance.CapeCatalog;
import com.blacklist.render.BlacklistLog;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

public final class CapeTextures {
    private static final long C = 30000000000L;
    private static final Map<String, CompletableFuture<AssetInfo.TextureAsset>> J = new HashMap<String, CompletableFuture<AssetInfo.TextureAsset>>();
    private static final Map<String, Long> c = new HashMap<String, Long>();
    private static PlayerSkinTextureDownloader v;

    public static CompletableFuture<AssetInfo.TextureAsset> request(CapeCatalog.Cape cape) {
        if (cape.bundled()) {
            // Bundled capes each have their own file. The original Blacklist cape and the
            // eight BL cloth capes used to resolve to the same fixed path, so every
            // bundled choice rendered the identical red BL cape.
            String file = cape.textureName() != null ? cape.textureName() : "blacklist.png";
            Identifier texture = Identifier.of("blacklist-client", "capes/" + file);
            return CompletableFuture.completedFuture(new AssetInfo.TextureAssetInfo(texture, texture));
        }
        CompletableFuture<AssetInfo.TextureAsset> completableFuture = J.get(cape.hash());
        if (!(completableFuture == null || completableFuture.isCompletedExceptionally() && CapeTextures.f(cape))) {
            return completableFuture;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (v == null) {
            v = new PlayerSkinTextureDownloader(minecraftClient.getNetworkProxy(), minecraftClient.getTextureManager(), (Executor)minecraftClient);
        }
        Identifier identifier = Identifier.of((String)"blacklist-client", (String)("capes/" + cape.hash()));
        Path path = minecraftClient.runDirectory.toPath().resolve("config/blacklist-client/capes").resolve(cape.hash() + ".png");
        BlacklistLog.debug("Capes", "Loading {} from cache or {}", cape.label(), cape.url());
        CompletableFuture<AssetInfo.TextureAsset> completionStage = v.downloadAndRegisterTexture(identifier, path, cape.url(), false).whenCompleteAsync((textureAsset, throwable) -> {
            if (throwable != null) {
                CapeTextures.B(cape, path, throwable);
            }
        }, (Executor)minecraftClient);
        J.put(cape.hash(), (CompletableFuture<AssetInfo.TextureAsset>)completionStage);
        c.remove(cape.hash());
        return completionStage;
    }

    public static AssetInfo.TextureAsset ready(CapeCatalog.Cape cape) {
        CompletableFuture<AssetInfo.TextureAsset> completableFuture = CapeTextures.request(cape);
        return completableFuture.isDone() && !completableFuture.isCompletedExceptionally() ? completableFuture.join() : null;
    }

    private static boolean f(CapeCatalog.Cape cape) {
        Long l = c.get(cape.hash());
        return l == null || System.nanoTime() - l >= 30000000000L;
    }

    private static void B(CapeCatalog.Cape cape, Path path, Throwable throwable) {
        c.put(cape.hash(), System.nanoTime());
        CompletableFuture.runAsync(() -> {
            try {
                Files.deleteIfExists(path);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }, Util.getDownloadWorkerExecutor().named("blacklistCapeCache"));
        BlacklistLog.once("Capes", "Download or decode failed for " + cape.label() + "; retrying", throwable);
    }

    private CapeTextures() {
    }
}

