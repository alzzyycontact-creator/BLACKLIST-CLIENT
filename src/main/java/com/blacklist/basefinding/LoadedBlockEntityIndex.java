package com.blacklist.basefinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class LoadedBlockEntityIndex {
   private static final int MAX = 4096;
   private static final ArrayDeque<Long> queue = new ArrayDeque<>();
   private static final ArrayList<LoadedBlockEntityIndex.Entry> building = new ArrayList<>();
   private static volatile List<LoadedBlockEntityIndex.Entry> snapshot = List.of();
   private static World owner;
   private static long lastTick = Long.MIN_VALUE;
   private static long nextScan;
   private static boolean scanning;

   private LoadedBlockEntityIndex() {
   }

   public static void tick() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.isOnThread() && mc.world != null && mc.player != null) {
         long gameTick = mc.world.getTime();
         if (lastTick != gameTick) {
            lastTick = gameTick;
            if (owner != mc.world) {
               owner = mc.world;
               queue.clear();
               building.clear();
               snapshot = List.of();
               scanning = false;
               nextScan = 0L;
            }

            if (!scanning && gameTick >= nextScan) {
               begin(mc);
            }

            if (scanning) {
               for (int n = 0; n < 6 && !queue.isEmpty() && !ScanBudget.exhausted(); n++) {
                  long packed = queue.removeFirst();
                  int cx = (int)packed;
                  int cz = (int)(packed >> 32);
                  WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx, cz, false);
                  if (chunk != null) {
                     for (BlockEntity be : chunk.getBlockEntities().values()) {
                        if (building.size() >= 4096) {
                           queue.clear();
                           break;
                        }

                        Identifier key = Registries.BLOCK_ENTITY_TYPE.getId(be.getType());
                        if (key != null) {
                           building.add(new LoadedBlockEntityIndex.Entry(be.getPos().toImmutable(), key.getPath(), be.getType()));
                        }
                     }
                  }
               }

               if (queue.isEmpty()) {
                  snapshot = List.copyOf(building);
                  building.clear();
                  scanning = false;
                  nextScan = gameTick + 30L;
               }
            }
         }
      }
   }

   private static void begin(MinecraftClient mc) {
      queue.clear();
      building.clear();
      int r = Math.min(8, Math.max(2, (Integer)mc.options.getViewDistance().getValue()));
      ChunkPos center = mc.player.getChunkPos();

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            queue.addLast((long)(center.z + dz) << 32 | center.x + dx & 4294967295L);
         }
      }

      scanning = true;
   }

   public static List<LoadedBlockEntityIndex.Entry> snapshot() {
      return snapshot;
   }

   public record Entry(BlockPos pos, String id, BlockEntityType<?> type) {
   }
}
