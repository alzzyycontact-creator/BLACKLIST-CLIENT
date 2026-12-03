/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  it.unimi.dsi.fastutil.longs.LongSet
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.world.chunk.ChunkStatus
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.ChunkSectionPos
 *  net.minecraft.client.render.Camera
 *  net.minecraft.world.HeightLimitView
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.render.BuiltChunkStorage
 *  net.minecraft.client.render.chunk.ChunkBuilder$BuiltChunk
 *  net.minecraft.client.render.ChunkRenderingDataPreparer
 *  net.minecraft.client.render.ChunkRenderingDataPreparer$ChunkInfo
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.control.FreecamVisibility;
import com.blacklist.mixin.FreecamGraphNodeInvoker;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.client.render.Camera;
import net.minecraft.world.HeightLimitView;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.BuiltChunkStorage;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ChunkRenderingDataPreparer.class})
public abstract class FreecamOcclusionMixin {
    @Shadow
    private BuiltChunkStorage builtChunkStorage;
    @Unique
    private boolean N;
    @Unique
    private volatile LongOpenHashSet Y;
    @Unique
    private volatile BlockPos u;

    @Shadow
    public abstract void scheduleTerrainUpdate();

    @Inject(method={"updateSectionOcclusionGraph"}, at={@At(value="HEAD")})
    private void blacklistFreecamGraphChanges(CallbackInfo callbackInfo) {
        boolean bl = CameraState.free();
        if (bl != this.N) {
            this.scheduleTerrainUpdate();
        }
        this.N = bl;
    }

    @Inject(method={"updateTerrain"}, at={@At(value="HEAD")})
    private void blacklistFreecamLoadedSnapshot(boolean bl, Camera camera, Vec3d vec3d, LongOpenHashSet longOpenHashSet, CallbackInfo callbackInfo) {
        LongOpenHashSet longOpenHashSet2 = null;
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (this.N && clientWorld != null) {
            longOpenHashSet2 = new LongOpenHashSet();
            AtomicReferenceArray atomicReferenceArray = clientWorld.method_2935().chunks.chunks;
            for (int i = 0; i < atomicReferenceArray.length(); ++i) {
                WorldChunk worldChunk = (WorldChunk)atomicReferenceArray.get(i);
                if (worldChunk == null) continue;
                ChunkPos chunkPos = worldChunk.getPos();
                if (clientWorld.method_2935().method_2857(chunkPos.x, chunkPos.z, ChunkStatus.field_12803, false) != worldChunk) continue;
                longOpenHashSet2.add(chunkPos.toLong());
            }
        }
        this.u = camera.getBlockPos().toImmutable();
        this.Y = longOpenHashSet2;
    }

    @Inject(method={"scheduleLater"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistFreecamVisibilityRoots(Camera camera, Queue<ChunkRenderingDataPreparer.ChunkInfo> queue, CallbackInfo callbackInfo) {
        LongOpenHashSet longOpenHashSet = this.Y;
        if (longOpenHashSet == null || this.builtChunkStorage == null || this.u == null) {
            return;
        }
        HeightLimitView heightLimitView = this.builtChunkStorage.getWorld();
        FreecamVisibility.visitRoots((LongSet)longOpenHashSet, this.u, this.builtChunkStorage.getViewDistance(), heightLimitView.getBottomSectionCoord(), heightLimitView.getTopSectionCoord(), l -> {
            ChunkBuilder.BuiltChunk builtChunk = this.builtChunkStorage.getRenderedChunk(ChunkSectionPos.from((long)l).getMinPos());
            if (builtChunk != null) {
                queue.add(FreecamGraphNodeInvoker.blacklistCreateNode(builtChunk, null, 0));
            }
        });
        callbackInfo.cancel();
    }

    @Inject(method={"addNeighbors"}, at={@At(value="TAIL")})
    private void blacklistFreecamChunkReady(CallbackInfo callbackInfo) {
        if (this.N) {
            this.scheduleTerrainUpdate();
        }
    }

    @Inject(method={"setStorage"}, at={@At(value="TAIL")})
    private void blacklistFreecamReset(BuiltChunkStorage builtChunkStorage, CallbackInfo callbackInfo) {
        this.Y = null;
        this.u = null;
        this.N = false;
    }
}

