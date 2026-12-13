package com.blacklist.basefinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class SeedPockets {
   private static final int REACH = 4;
   private final Map<Long, SeedPockets.Data> data = new ConcurrentHashMap<>();
   private final Set<Long> pending = ConcurrentHashMap.newKeySet();
   private final Set<Long> filled = new HashSet<>();
   private final Set<Long> dug = new HashSet<>();
   private ExecutorService worker;
   private volatile SeedCaves model;
   private volatile String status = "";
   private String key = "";

   public String status() {
      return this.status;
   }

   public boolean ready() {
      return this.model != null;
   }

   public int chunks() {
      return this.data.size();
   }

   public Set<Long> filled() {
      return this.filled;
   }

   public Set<Long> dug() {
      return this.dug;
   }

   public void stop() {
      if (this.worker != null) {
         this.worker.shutdownNow();
      }

      this.worker = null;
      this.model = null;
      this.key = "";
      this.status = "";
      this.data.clear();
      this.pending.clear();
      this.filled.clear();
      this.dug.clear();
   }

   public void tick(World level, BlockPos player, long seed, int bandMin, int bandMax, int range) {
      if (level.getRegistryKey() != World.OVERWORLD) {
         if (!this.key.isEmpty()) {
            this.stop();
         }

         this.status = "Overworld only";
      } else {
         String k = seed + "|" + bandMin + "|" + bandMax + "|" + System.identityHashCode(level);
         if (!k.equals(this.key)) {
            this.stop();
            this.key = k;
            this.worker = Executors.newSingleThreadExecutor(r -> {
               Thread t = new Thread(r, "Pameska-SeedPockets");
               t.setDaemon(true);
               t.setPriority(1);
               return t;
            });
            this.status = "building terrain noise...";
            this.worker.submit(() -> {
               try {
                  this.model = SeedCaves.create(seed);
                  this.status = "";
               } catch (Throwable var4) {
                  this.status = "seed failed: " + var4.getClass().getSimpleName();
               }
            });
         }

         if (this.model != null && this.worker != null) {
            ChunkPos cp = new ChunkPos(player);
            this.data.keySet().removeIf(l -> Math.abs(ChunkPos.getPackedX(l) - cp.x) > range + 2 || Math.abs(ChunkPos.getPackedZ(l) - cp.z) > range + 2);
            if (this.pending.size() <= 8) {
               List<ChunkPos> want = new ArrayList<>();

               for (int dx = -range; dx <= range; dx++) {
                  for (int dz = -range; dz <= range; dz++) {
                     long id = ChunkPos.toLong(cp.x + dx, cp.z + dz);
                     if (!this.data.containsKey(id) && !this.pending.contains(id)) {
                        want.add(new ChunkPos(cp.x + dx, cp.z + dz));
                     }
                  }
               }

               want.sort(Comparator.comparingLong(px -> (long)(px.x - cp.x) * (px.x - cp.x) + (long)(px.z - cp.z) * (px.z - cp.z)));
               SeedCaves m = this.model;

               for (int i = 0; i < Math.min(12, want.size()); i++) {
                  ChunkPos p = want.get(i);
                  long id = p.toLong();
                  this.pending.add(id);
                  this.worker.submit(() -> {
                     try {
                        BitSet cells = m.chunk(p.x, p.z, bandMin, bandMax, 6);
                        short caves = 0;
                        BitSet strong = new BitSet();

                        for (int bit = cells.nextSetBit(0); bit >= 0; bit = cells.nextSetBit(bit + 1)) {
                           int cx = bit & 3;
                           int cz = bit >> 2 & 3;
                           int cy = bit >> 4;
                           caves |= (short)(1 << cz * 4 + cx);
                           int x = (p.x << 4) + cx * 4 + 2;
                           int y = bandMin + cy * 4 + 2;
                           int z = (p.z << 4) + cz * 4 + 2;
                           if (m.density(x, y, z) < -0.12) {
                              strong.set(bit);
                           }
                        }

                        BitSet solid = new BitSet();
                        int layers = Math.max(0, (bandMax - bandMin) / 4 + 1);

                        for (int cx = 0; cx < 4; cx++) {
                           for (int cz = 0; cz < 4; cz++) {
                              int x = (p.x << 4) + cx * 4 + 2;
                              int z = (p.z << 4) + cz * 4 + 2;
                              int top = Math.min(bandMax, m.surfaceY(x, z) - 6);

                              for (int cy = 0; cy < layers; cy++) {
                                 int bitx = (cy * 4 + cz) * 4 + cx;
                                 int y = bandMin + cy * 4;
                                 if (y + 4 > top) {
                                    break;
                                 }

                                 if (!cells.get(bitx) && m.density(x, y + 2, z) > 0.2) {
                                    solid.set(bitx);
                                 }
                              }
                           }
                        }

                        this.data.put(id, new SeedPockets.Data(caves, strong, solid, bandMin));
                     } catch (Throwable var23) {
                     } finally {
                        this.pending.remove(id);
                     }
                  });
               }
            }
         }
      }
   }

   public Boolean caveAtBlock(int x, int z) {
      return this.cave(x >> 2, z >> 2);
   }

   private Boolean cave(int gx, int gz) {
      SeedPockets.Data d = this.data.get(ChunkPos.toLong(gx >> 2, gz >> 2));
      return d == null ? null : (d.caves >> (gz & 3) * 4 + (gx & 3) & 1) != 0;
   }

   public void updateFilled(World level, BlockPos player) {
      this.filled.clear();
      this.dug.clear();
      ChunkPos me = new ChunkPos(player);

      for (Entry<Long, SeedPockets.Data> e : this.data.entrySet()) {
         int chx = ChunkPos.getPackedX(e.getKey());
         int chz = ChunkPos.getPackedZ(e.getKey());
         WorldChunk chunk = level.getChunkManager().getWorldChunk(chx, chz, false);
         if (chunk != null) {
            SeedPockets.Data d = e.getValue();
            if (Math.abs(chx - me.x) <= 5 && Math.abs(chz - me.z) <= 5) {
               for (int bit = d.solid.nextSetBit(0); bit >= 0; bit = d.solid.nextSetBit(bit + 1)) {
                  int cx = bit & 3;
                  int cz = bit >> 2 & 3;
                  int cy = bit >> 4;
                  int bx = (chx << 4) + cx * 4;
                  int by = d.minY + cy * 4;
                  int bz = (chz << 4) + cz * 4;
                  int[][] probes = new int[][]{{2, 2}, {0, 2}, {3, 2}, {2, 0}, {2, 3}};

                  for (int[] pr : probes) {
                     BlockPos pos = null;

                     for (int dy = 1; dy <= 2 && pos == null; dy++) {
                        BlockPos q = new BlockPos(bx + pr[0], by + dy, bz + pr[1]);
                        if (chunk.getBlockState(q).isAir() && narrow(level, q)) {
                           pos = q;
                        }
                     }

                     if (pos != null) {
                        this.dug.add(pos.asLong());
                        break;
                     }
                  }
               }
            }

            for (int bit = d.strong.nextSetBit(0); bit >= 0; bit = d.strong.nextSetBit(bit + 1)) {
               int cx = bit & 3;
               int cz = bit >> 2 & 3;
               int cy = bit >> 4;
               BlockPos pos = new BlockPos((chx << 4) + cx * 4 + 2, d.minY + cy * 4 + 2, (chz << 4) + cz * 4 + 2);
               BlockState s = chunk.getBlockState(pos);
               if (!s.isAir() && s.getFluidState().isEmpty() && s.isFullCube(level, pos)) {
                  this.filled.add(pos.asLong());
               }
            }
         }
      }
   }

   private static boolean narrow(World level, BlockPos p) {
      int air = 0;

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (level.getBlockState(p.add(dx, 0, dz)).isAir()) {
               air++;
            }
         }
      }

      if (air <= 12 && !level.getBlockState(p.up(3)).isAir()) {
         int best = 0;

         for (int[] d : new int[][]{{1, 0}, {0, 1}, {1, 1}, {1, -1}}) {
            best = Math.max(best, run(level, p, d[0], d[1]) + run(level, p, -d[0], -d[1]));
         }

         if (best < 6) {
            return false;
         } else {
            for (int dx = -3; dx <= 3; dx++) {
               for (int dy = -1; dy <= 3; dy++) {
                  for (int dzx = -3; dzx <= 3; dzx++) {
                     Block b = level.getBlockState(p.add(dx, dy, dzx)).getBlock();
                     if (b == Blocks.COBWEB
                        || b == Blocks.RAIL
                        || b == Blocks.OAK_FENCE
                        || b == Blocks.DARK_OAK_FENCE
                        || b == Blocks.OAK_PLANKS
                        || b == Blocks.DARK_OAK_PLANKS) {
                        return false;
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static int run(World level, BlockPos p, int dx, int dz) {
      int n = 0;

      for (int i = 1; i <= 12; i++) {
         BlockPos q = p.add(dx * i, 0, dz * i);
         if (!level.isChunkLoaded(q)
            || !level.getBlockState(q).isAir()
               && (
                  dx == 0
                     || dz == 0
                     || !level.getBlockState(q.up()).isAir()
                     || !level.getBlockState(q.add(-dx, 0, 0)).isAir() && !level.getBlockState(q.add(0, 0, -dz)).isAir()
               )) {
            break;
         }

         n++;
      }

      return n;
   }

   public SeedPockets.Skirt skirt(int x, int z) {
      int gx0 = x >> 2;
      int gz0 = z >> 2;
      int[] start = null;

      for (int r = 0; r <= 5 && start == null; r++) {
         for (int dx = -r; dx <= r && start == null; dx++) {
            for (int dz = -r; dz <= r; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == r && Boolean.TRUE.equals(this.cave(gx0 + dx, gz0 + dz))) {
                  start = new int[]{gx0 + dx, gz0 + dz};
                  break;
               }
            }
         }
      }

      if (start == null) {
         return null;
      } else {
         Set<Long> cluster = new HashSet<>();
         ArrayDeque<int[]> queue = new ArrayDeque<>();
         queue.add(start);
         cluster.add(BlockPos.asLong(start[0], 0, start[1]));
         long key = Long.MAX_VALUE;

         while (!queue.isEmpty() && cluster.size() < 600) {
            int[] c = queue.poll();
            key = Math.min(key, BlockPos.asLong(c[0], 0, c[1]));
            int[][] n4 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

            for (int[] d : n4) {
               int nx = c[0] + d[0];
               int nz = c[1] + d[1];
               long k = BlockPos.asLong(nx, 0, nz);
               if (!cluster.contains(k) && Boolean.TRUE.equals(this.cave(nx, nz))) {
                  cluster.add(k);
                  queue.add(new int[]{nx, nz});
               }
            }
         }

         Set<Long> rim = new LinkedHashSet<>();
         double sx = 0.0;
         double sz = 0.0;

         for (long k : cluster) {
            int cx = BlockPos.unpackLongX(k);
            int cz = BlockPos.unpackLongZ(k);
            sx += cx;
            sz += cz;

            for (int dx = -2; dx <= 2; dx++) {
               for (int dzx = -2; dzx <= 2; dzx++) {
                  if (Math.max(Math.abs(dx), Math.abs(dzx)) == 2) {
                     int nx = cx + dx;
                     int nz = cz + dzx;
                     if (Boolean.FALSE.equals(this.cave(nx, nz))) {
                        boolean touches = false;

                        for (int ax = -1; ax <= 1 && !touches; ax++) {
                           for (int az = -1; az <= 1; az++) {
                              if (cluster.contains(BlockPos.asLong(nx + ax, 0, nz + az))) {
                                 touches = true;
                                 break;
                              }
                           }
                        }

                        if (!touches) {
                           rim.add(BlockPos.asLong(nx, 0, nz));
                        }
                     }
                  }
               }
            }
         }

         if (rim.isEmpty()) {
            return null;
         } else {
            double mx = sx / cluster.size();
            double mz = sz / cluster.size();
            List<int[]> points = new ArrayList<>();

            for (long k : rim) {
               points.add(new int[]{(BlockPos.unpackLongX(k) << 2) + 2, (BlockPos.unpackLongZ(k) << 2) + 2});
            }

            points.sort(Comparator.comparingDouble(px -> Math.atan2((px[1] >> 2) - mz, (px[0] >> 2) - mx)));
            List<int[]> thin = new ArrayList<>();

            for (int[] p : points) {
               if (thin.isEmpty() || Math.abs(p[0] - thin.get(thin.size() - 1)[0]) + Math.abs(p[1] - thin.get(thin.size() - 1)[1]) >= 6) {
                  thin.add(p);
               }
            }

            return new SeedPockets.Skirt(key, thin.size() > 48 ? thin.subList(0, 48) : thin);
         }
      }
   }

   public List<SeedPockets.Pocket> pockets(BlockPos center, int rangeBlocks) {
      List<SeedPockets.Pocket> out = new ArrayList<>();
      int c0x = center.getX() >> 2;
      int c0z = center.getZ() >> 2;
      int r = rangeBlocks >> 2;
      int[][] dirs = new int[][]{{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

      for (int gx = c0x - r; gx <= c0x + r; gx++) {
         for (int gz = c0z - r; gz <= c0z + r; gz++) {
            Boolean self = this.cave(gx, gz);
            if (self != null && !self) {
               boolean[] hit = new boolean[4];
               int sides = 0;

               for (int d = 0; d < 4; d++) {
                  for (int s = 1; s <= 4; s++) {
                     Boolean c = this.cave(gx + dirs[d][0] * s, gz + dirs[d][1] * s);
                     if (c == null) {
                        break;
                     }

                     if (c) {
                        hit[d] = true;
                        sides++;
                        break;
                     }
                  }
               }

               boolean between = sides >= 3 || hit[0] && hit[2] || hit[1] && hit[3];
               if (between) {
                  int x = (gx << 2) + 2;
                  int z = (gz << 2) + 2;
                  int near = 0;

                  for (long f : this.filled) {
                     int fx = BlockPos.unpackLongX(f);
                     int fz = BlockPos.unpackLongZ(f);
                     if (Math.abs(fx - x) <= 16 && Math.abs(fz - z) <= 16) {
                        near++;
                     }
                  }

                  for (long fx : this.dug) {
                     int fxx = BlockPos.unpackLongX(fx);
                     int fz = BlockPos.unpackLongZ(fx);
                     if (Math.abs(fxx - x) <= 16 && Math.abs(fz - z) <= 16) {
                        near++;
                     }
                  }

                  out.add(new SeedPockets.Pocket(x, z, sides, near));
               }
            }
         }
      }

      return out;
   }

   private record Data(short caves, BitSet strong, BitSet solid, int minY) {
   }

   public record Pocket(int x, int z, int sides, int filledNear) {
   }

   public record Skirt(long caveKey, List<int[]> points) {
   }
}
