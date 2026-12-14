package com.blacklist.basefinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.light.ChunkLightingView;
import net.minecraft.world.chunk.light.LightingProvider;

@Environment(EnvType.CLIENT)
public final class LightSnapshot {
   private static final int MAX_HITS = 250000;
   private static final int MAX_WORK_PER_TICK = 32768;
   private static final long MAX_NANOS_PER_TICK = 900000L;
   private final ArrayDeque<ChunkPos> chunks;
   private final int totalChunks;
   private final Map<BlockPos, Integer> hits = new HashMap<>();
   private final int minLight;
   private ChunkPos activeChunk;
   private int sectionY = Integer.MIN_VALUE;
   private int sectionIndex;
   private int processedChunks;
   private int loadedSectionY = Integer.MIN_VALUE;
   private ChunkNibbleArray activeLayer;

   public LightSnapshot(ChunkPos center, int radius, int minLight) {
      this.minLight = minLight;
      List<ChunkPos> ordered = new ArrayList<>();

      for (int x = -radius; x <= radius; x++) {
         for (int z = -radius; z <= radius; z++) {
            ordered.add(new ChunkPos(center.x + x, center.z + z));
         }
      }

      ordered.sort(Comparator.comparingInt(p -> (p.x - center.x) * (p.x - center.x) + (p.z - center.z) * (p.z - center.z)));
      this.chunks = new ArrayDeque<>(ordered);
      this.totalChunks = ordered.size();
   }

   public Map<BlockPos, Integer> hits() {
      return this.hits;
   }

   public int processedChunks() {
      return this.processedChunks;
   }

   public int totalChunks() {
      return this.totalChunks;
   }

   public boolean collect(ClientWorld level) {
      long start = System.nanoTime();
      int work = 0;
      Mutable cursor = new Mutable();
      LightingProvider engine = level.getChunkManager().getLightingProvider();
      ChunkLightingView blockLight = engine.get(LightType.BLOCK);
      ChunkLightingView skyLight = engine.get(LightType.SKY);

      while (work < 32768 && (!this.chunks.isEmpty() || this.activeChunk != null) && ((work & 0xFF) != 0 || System.nanoTime() - start < 900000L)) {
         if (this.activeChunk == null) {
            this.activeChunk = this.chunks.removeFirst();
            this.processedChunks++;
            work++;
            this.sectionY = level.getBottomY() >> 4;
            this.sectionIndex = 0;
            this.loadedSectionY = Integer.MIN_VALUE;
            if (!level.getChunkManager().isChunkLoaded(this.activeChunk.x, this.activeChunk.z)) {
               this.activeChunk = null;
               continue;
            }
         }

         if (this.sectionY >= 0) {
            this.activeChunk = null;
         } else {
            if (this.loadedSectionY != this.sectionY) {
               this.activeLayer = blockLight.getLightSection(ChunkSectionPos.from(this.activeChunk.x, this.sectionY, this.activeChunk.z));
               this.loadedSectionY = this.sectionY;
               this.sectionIndex = 0;
               if (this.activeLayer == null || this.activeLayer.isUninitialized()) {
                  this.sectionY++;
                  this.loadedSectionY = Integer.MIN_VALUE;
                  work++;
                  continue;
               }
            }

            ChunkNibbleArray block = this.activeLayer;
            int x = this.sectionIndex & 15;
            int z = this.sectionIndex >> 4 & 15;
            int y = this.sectionIndex >> 8;
            int light = block.get(x, y, z);
            if (light >= this.minLight) {
               cursor.set((this.activeChunk.x << 4) + x, (this.sectionY << 4) + y, (this.activeChunk.z << 4) + z);
               if (light > skyLight.getLightLevel(cursor)) {
                  this.hits.put(cursor.toImmutable(), light);
                  if (this.hits.size() >= 250000) {
                     this.chunks.clear();
                     this.activeChunk = null;
                     return true;
                  }
               }
            }

            this.sectionIndex++;
            work++;
            if (this.sectionIndex >= 4096) {
               this.sectionY++;
               this.sectionIndex = 0;
               this.loadedSectionY = Integer.MIN_VALUE;
            }
         }
      }

      return this.chunks.isEmpty() && this.activeChunk == null;
   }
}
