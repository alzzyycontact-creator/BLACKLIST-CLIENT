/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.ChunkData
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.ChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class FakeSpawnerChunkPacketMixin {
    @Shadow
    private ClientWorld world;

    @Inject(method={"loadChunk"}, at={@At(value="TAIL")})
    private void fakeSpawner$chunkLoaded(int n, int n2, ChunkData chunkData, CallbackInfo callbackInfo) {
        if (this.world == null || !SpawnerHooks.active()) {
            return;
        }
        WorldChunk worldChunk = this.world.method_8497(n, n2);
        SpawnerHooks.chunkLoaded(worldChunk, worldChunk.getBlockEntities().keySet());
    }
}

