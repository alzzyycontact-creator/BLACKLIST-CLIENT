/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.LightData
 */
package com.blacklist.finding;

import com.blacklist.finding.ServerLightCache;
import com.blacklist.render.BlacklistLog;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;

public final class FindingLight {
    private static final ServerLightCache r = new ServerLightCache();
    private static ClientWorld z;
    private static boolean u;

    public static void initialize() {
        if (u) {
            return;
        }
        u = true;
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((minecraftClient, clientWorld) -> FindingLight.cache(clientWorld));
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            if (clientWorld == z) {
                r.unload(worldChunk.getPos().toLong());
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((clientPlayNetworkHandler, minecraftClient) -> {
            r.clear();
            z = null;
        });
    }

    public static ServerLightCache cache(ClientWorld clientWorld) {
        if (clientWorld != z) {
            r.clear();
            z = clientWorld;
        }
        return r;
    }

    public static void capture(ClientWorld clientWorld, int n, int n2, LightData lightData) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (clientWorld == null || minecraftClient.world != clientWorld || minecraftClient.player == null || !minecraftClient.isOnThread()) {
            return;
        }
        try {
            ChunkPos chunkPos = minecraftClient.player.getChunkPos();
            ServerLightCache serverLightCache = FindingLight.cache(clientWorld);
            serverLightCache.prune(l -> {
                ChunkPos chunkPos2 = new ChunkPos(l);
                return Math.abs((long)chunkPos2.x - (long)chunkPos.x) <= 12L && Math.abs((long)chunkPos2.z - (long)chunkPos.z) <= 12L && clientWorld.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) != null;
            });
            if (Math.abs((long)n - (long)chunkPos.x) > 12L || Math.abs((long)n2 - (long)chunkPos.z) > 12L || clientWorld.getChunkManager().getWorldChunk(n, n2) == null) {
                return;
            }
            serverLightCache.ingest(n, n2, (clientWorld.getBottomY() >> 4) - 1, lightData.getInitedBlock(), lightData.getUninitedBlock(), lightData.getBlockNibbles());
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("BaseFinding", "Received light capture failed; ordinary block scans remain available", runtimeException);
        }
    }

    private FindingLight() {
    }
}

