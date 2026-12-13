package com.blacklist.basefinding;


import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class SpawnerSurvey {
   private static final LinkedHashMap<Long, String> entries = new LinkedHashMap<>();
   private static List<SpawnerSurvey.Sighting> snapshot = List.of();
   private static World owner;
   private static int cursor;
   private static int entityCursor;
   private static int ticks;

   private SpawnerSurvey() {
   }

   public static List<SpawnerSurvey.Sighting> snapshot() {
      return snapshot;
   }

   public static void clear() {
      entries.clear();
      snapshot = List.of();
      owner = null;
      ticks = 0;
      entityCursor = 0;
      cursor = 0;
   }

   public static void tick() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (SpawnerUtilities.active() && mc.world != null && mc.player != null) {
         if (owner != mc.world) {
            clear();
            owner = mc.world;
         }

         ChunkPos center = mc.player.getChunkPos();

         for (int chunkCount = 0; chunkCount < 2 && !ScanBudget.exhausted(); chunkCount++) {
            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(center.x + cursor % 7 - 3, center.z + cursor / 7 - 3, false);
            if (chunk == null) {
               cursor = (cursor + 1) % 49;
               entityCursor = 0;
            } else {
               int visited = 0;
               int processed = 0;
               boolean yielded = false;

               for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                  if (visited++ >= entityCursor) {
                     BlockPos pos = blockEntity.getPos();
                     if (blockEntity instanceof MobSpawnerBlockEntity spawner && chunk.getBlockState(pos).isOf(Blocks.SPAWNER)) {
                        Entity display = spawner.getLogic().getRenderedEntity(mc.world, pos);
                        String mob = display == null ? "Unknown mob" : display.getType().getName().getString();
                        entries.put(pos.asLong(), mob);

                        while (entries.size() > 256) {
                           entries.remove(entries.keySet().iterator().next());
                        }
                     }

                     processed++;
                     if (processed >= 128 || processed % 16 == 0 && ScanBudget.exhausted()) {
                        entityCursor = visited;
                        yielded = true;
                        break;
                     }
                  }
               }

               if (yielded) {
                  break;
               }

               entityCursor = 0;
               cursor = (cursor + 1) % 49;
            }
         }

         if (ticks++ % 20 == 0) {
            entries.keySet()
               .removeIf(
                  key -> {
                     BlockPos posx = BlockPos.fromLong(key);
                     WorldChunk chunkx = mc.world.getChunkManager().getWorldChunk(posx.getX() >> 4, posx.getZ() >> 4, false);
                     return chunkx == null
                        || !chunkx.getBlockState(posx).isOf(Blocks.SPAWNER)
                        || mc.player.squaredDistanceTo(posx.getX(), posx.getY(), posx.getZ()) > 36864.0;
                  }
               );
            snapshot = entries.entrySet().stream().map(e -> new SpawnerSurvey.Sighting(e.getKey(), e.getValue())).toList();
         }
      } else {
         clear();
      }
   }

   public record Sighting(long position, String mob) {
   }
}
