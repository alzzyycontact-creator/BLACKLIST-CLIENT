package com.blacklist.basefinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CancellationException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class LightDebugScanner implements AutoCloseable {
   private final SessionWorker<Map<Integer, int[]>> worker = new SessionWorker<>("Pameska-Light-Debug");
   private ClientWorld world;
   private LightSnapshot collecting;
   private long lastScan;
   private int radius = -1;
   private int minLight = -1;
   private boolean denoise;
   private Map<Integer, int[]> data = Map.of();

   public Map<Integer, int[]> snapshot() {
      return this.data;
   }

   public String status() {
      if (this.collecting != null) {
         return "Scan " + this.collecting.processedChunks() + "/" + this.collecting.totalChunks() + " · " + this.collecting.hits().size() + " blocks";
      } else if (this.worker.busy()) {
         return "Building light regions...";
      } else {
         int regions = this.data.values().stream().mapToInt(a -> a.length / 5).sum();
         if (regions > 0) {
            return "Ready · " + regions + " light regions";
         } else {
            return this.lastScan == 0L ? "Waiting for first scan..." : "No cave light found";
         }
      }
   }

   public void clear() {
      this.worker.close();
      this.world = null;
      this.collecting = null;
      this.data = Map.of();
      this.lastScan = 0L;
   }

   @Override
   public void close() {
      this.clear();
   }

   public void tick(MinecraftClient mc, boolean enabled, int scanRadius, int minLevel, boolean filterNoise) {
      if (enabled && mc.world != null && mc.player != null) {
         scanRadius = Math.clamp((long)scanRadius, 1, 12);
         minLevel = Math.clamp((long)minLevel, 1, 15);
         if (this.world != mc.world || this.radius != scanRadius || this.minLight != minLevel || this.denoise != filterNoise) {
            this.clear();
            this.world = mc.world;
            this.radius = scanRadius;
            this.minLight = minLevel;
            this.denoise = filterNoise;
         }

         this.worker.poll(result -> this.data = result);
         if (!this.worker.busy()) {
            long now = System.currentTimeMillis();
            if (this.collecting == null) {
               if (now - this.lastScan < 4000L) {
                  return;
               }

               this.collecting = new LightSnapshot(mc.player.getChunkPos(), this.radius, this.minLight);
            }

            if (this.collecting.collect(mc.world)) {
               Map<BlockPos, Integer> hits = this.collecting.hits();
               boolean filter = this.denoise;
               int minimum = this.minLight;
               BlockPos c = mc.player.getBlockPos();
               int cx = c.getX();
               int cy = c.getY();
               int cz = c.getZ();
               this.collecting = null;
               this.lastScan = now;
               this.worker.submit(() -> buildBoxes(hits, filter, minimum, cx, cy, cz));
            }
         }
      } else {
         if (this.world != null || this.collecting != null || this.worker.busy() || !this.data.isEmpty()) {
            this.clear();
         }
      }
   }

   public static int fillColor(int base, int light) {
      float t = Math.clamp(light / 15.0F, 0.0F, 1.0F);
      int r = lerp(base >>> 16 & 0xFF, 255, t);
      int g = lerp(base >>> 8 & 0xFF, 255, t);
      int b = lerp(base & 0xFF, 255, t);
      return Math.round((base >>> 24) * (0.5F + 0.5F * t)) << 24 | r << 16 | g << 8 | b;
   }

   public static int strokeColor(int fill) {
      return 0xFF000000 | Math.round((fill >>> 16 & 0xFF) * 0.45F) << 16 | Math.round((fill >>> 8 & 0xFF) * 0.45F) << 8 | Math.round((fill & 0xFF) * 0.45F);
   }

   private static int lerp(int a, int b, float t) {
      return Math.round(a + (b - a) * t);
   }

   static Map<Integer, int[]> buildBoxes(Map<BlockPos, Integer> hits, boolean denoise, int minLight, int cx, int cy, int cz) {
      Set<BlockPos> skip = new HashSet<>();
      if (denoise) {
         for (Entry<BlockPos, Integer> entry : hits.entrySet()) {
            if (Thread.currentThread().isInterrupted()) {
               throw new CancellationException();
            }

            BlockPos source = entry.getKey();
            int light = entry.getValue();
            if (light >= minLight + 1 && light <= minLight + 2 && !skip.contains(source)) {
               boolean stronger = false;

               for (int x = -1; x <= 1 && !stronger; x++) {
                  for (int y = -1; y <= 1 && !stronger; y++) {
                     for (int z = -1; z <= 1; z++) {
                        if (hits.getOrDefault(source.add(x, y, z), 0) > light) {
                           stronger = true;
                           break;
                        }
                     }
                  }
               }

               if (!stronger) {
                  ArrayDeque<BlockPos> queue = new ArrayDeque<>();
                  queue.add(source);
                  skip.add(source);

                  while (!queue.isEmpty()) {
                     if (Thread.currentThread().isInterrupted()) {
                        throw new CancellationException();
                     }

                     BlockPos pos = queue.removeFirst();

                     for (Direction dir : Direction.values()) {
                        BlockPos next = pos.offset(dir);
                        int value = hits.getOrDefault(next, 0);
                        if (value >= minLight && value <= light && skip.add(next)) {
                           queue.addLast(next);
                        }
                     }
                  }
               }
            }
         }
      }

      Set<Long> visible = new HashSet<>();

      for (BlockPos pos : hits.keySet()) {
         if (!skip.contains(pos)) {
            visible.add(pos.asLong());
         }
      }

      List<int[]> cells = new ArrayList<>();

      for (Entry<BlockPos, Integer> entry : hits.entrySet()) {
         if (Thread.currentThread().isInterrupted()) {
            throw new CancellationException();
         }

         BlockPos p = entry.getKey();
         if (!skip.contains(p)) {
            int x = p.getX();
            int y = p.getY();
            int zx = p.getZ();
            int mask = 0;
            if (!visible.contains(BlockPos.asLong(x, y - 1, zx))) {
               mask |= 1;
            }

            if (!visible.contains(BlockPos.asLong(x, y + 1, zx))) {
               mask |= 2;
            }

            if (!visible.contains(BlockPos.asLong(x, y, zx - 1))) {
               mask |= 4;
            }

            if (!visible.contains(BlockPos.asLong(x, y, zx + 1))) {
               mask |= 8;
            }

            if (!visible.contains(BlockPos.asLong(x - 1, y, zx))) {
               mask |= 16;
            }

            if (!visible.contains(BlockPos.asLong(x + 1, y, zx))) {
               mask |= 32;
            }

            if (mask != 0) {
               cells.add(new int[]{x, y, zx, entry.getValue(), mask});
            }
         }
      }

      cells.sort(
         (a, b) -> a[3] != b[3]
            ? Integer.compare(a[3], b[3])
            : (a[1] != b[1] ? Integer.compare(a[1], b[1]) : (a[2] != b[2] ? Integer.compare(a[2], b[2]) : Integer.compare(a[0], b[0])))
      );
      Map<Integer, List<int[]>> runs = new HashMap<>();
      int i = 0;

      while (i < cells.size()) {
         int[] c = cells.get(i);
         int side = c[4] & 15;
         int j = i + 1;

         for (int maskx = c[4] & 31; j < cells.size(); j++) {
            int[] n = cells.get(j);
            int[] prev = cells.get(j - 1);
            if (n[3] != c[3] || n[1] != c[1] || n[2] != c[2] || n[0] != prev[0] + 1 || (n[4] & 15) != side) {
               break;
            }
         }

         int var43 = side | c[4] & 16 | cells.get(j - 1)[4] & 32;
         runs.computeIfAbsent(c[3], kx -> new ArrayList<>()).add(new int[]{c[0], c[1], c[2], j - i, var43});
         i = j;
      }

      Map<Integer, int[]> built = new HashMap<>();
      int total = 0;

      for (Entry<Integer, List<int[]>> e : runs.entrySet()) {
         List<int[]> list = e.getValue();
         list.sort(Comparator.comparingLong(r -> (long)(r[0] - cx) * (r[0] - cx) + (long)(r[1] - cy) * (r[1] - cy) + (long)(r[2] - cz) * (r[2] - cz)));
         int n = Math.min(list.size(), Math.max(0, 40000 - total));
         int[] out = new int[n * 5];

         for (int k = 0; k < n; k++) {
            System.arraycopy(list.get(k), 0, out, k * 5, 5);
         }

         total += n;
         built.put(e.getKey(), out);
      }

      return Map.copyOf(built);
   }
}
