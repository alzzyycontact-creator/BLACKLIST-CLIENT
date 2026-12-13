package com.blacklist.module.modules.finding;




import com.blacklist.basefinding.CaveTunnelDetector;
import com.blacklist.basefinding.CaveMesher;
import com.blacklist.basefinding.SeedCaves;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.SdfText;
import com.blacklist.basefinding.HudBox;
import com.blacklist.basefinding.Finds;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;





import com.blacklist.basefinding.Projector;

import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class CaveAnalyzer extends BaseModule implements HudElement {
   private static final List<Direction> TUNNEL_AXES = List.of(Direction.EAST, Direction.SOUTH);
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 4.0, 1.0, 8.0, 1.0));
   private final BaseSetting.Num minY = this.setting(new BaseSetting.Num("Min Y", -64.0, -64.0, 320.0, 1.0));
   private final BaseSetting.Num maxY = this.setting(new BaseSetting.Num("Max Y", -1.0, -64.0, -1.0, 1.0));
   private final BaseSetting.Num minTunnelLength = this.setting(new BaseSetting.Num("Min tunnel length", 6.0, 4.0, 32.0, 1.0));
   private final BaseSetting.Num maxMarkers = this.setting(new BaseSetting.Num("Maximum markers", 64.0, 4.0, 128.0, 4.0));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Evidence labels", true));
   private final BaseSetting.Num caveCardCount = this.setting(new BaseSetting.Num("Cave cards", 3.0, 0.0, 8.0, 1.0));
   private final BaseSetting.Bool tunnelArrows = this.setting(new BaseSetting.Bool("Tunnel arrows", true));
   private final BaseSetting.Num labelRange = this.setting(new BaseSetting.Num("Card range", 48.0, 16.0, 160.0, 8.0));
   private final BaseSetting.Num tunnelCards = this.setting(new BaseSetting.Num("Tunnel cards", 3.0, 0.0, 12.0, 1.0));
   private final BaseSetting.Bool statusHud = this.setting(new BaseSetting.Bool("Scan status HUD", true));
   private final BaseSetting.Num hudX = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num hudY = this.setting(new BaseSetting.Num("HUD Y", 205.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.78F).wheel());
   public static final String DEFAULT_SEED = "6608149111735331168";
   public static volatile String sharedSeed;
   private final BaseSetting.Text seed = this.setting(new BaseSetting.Text("World seed", v -> {}).persistValue());
   private final BaseSetting.Bool seedCaves = this.setting(new BaseSetting.Bool("Seed caves", true));
   private final BaseSetting.Num seedRange = this.setting(new BaseSetting.Num("Seed range (chunks)", 4.0, 1.0, 10.0, 1.0));
   private final BaseSetting.Num seedMaxY = this.setting(new BaseSetting.Num("Seed max Y", 40.0, -60.0, 200.0, 4.0));
   private final BaseSetting.Bool hiddenOnly = this.setting(new BaseSetting.Bool("Only hidden caves", false));
   private final BaseSetting.Num seedOpacity = this.setting(new BaseSetting.Num("Seed cave opacity", 22.0, 5.0, 160.0, 5.0));
   private final BaseSetting.Hue seedColor = this.setting(new BaseSetting.Hue("Seed cave color", 0.6F).wheel());
   private final BaseSetting.Bool filledCaves = this.setting(new BaseSetting.Bool("Filled caves", true));
   private final BaseSetting.Bool hideCurrent = this.setting(new BaseSetting.Bool("Hide the cave you are in", true));
   private final BaseSetting.Bool showLava = this.setting(new BaseSetting.Bool("Show lava", true));
   private final BaseSetting.Num lavaRange = this.setting(new BaseSetting.Num("Lava range (chunks)", 3.0, 1.0, 6.0, 1.0));
   private final BaseSetting.Num lavaOpacity = this.setting(new BaseSetting.Num("Lava opacity", 40.0, 10.0, 200.0, 5.0));
   private final BaseSetting.Bool showGravel = this.setting(new BaseSetting.Bool("Show gravel", true));
   private final BaseSetting.Num gravelOpacity = this.setting(new BaseSetting.Num("Gravel opacity", 35.0, 10.0, 200.0, 5.0));
   private final Map<Long, int[]> gravelFaces = new HashMap<>();
   private int gravelCount;
   private final Map<Long, int[]> lavaFaces = new HashMap<>();
   private final ArrayDeque<ChunkPos> lavaQueue = new ArrayDeque<>();
   private int lavaTimer;
   private int lavaCount;
   private final Map<Long, BitSet> seedCells = new ConcurrentHashMap<>();
   private final Map<Long, float[]> seedSmooth = new ConcurrentHashMap<>();
   private ChunkPos lastScanCenter;
   private final Set<Long> seedPending = ConcurrentHashMap.newKeySet();
   private ExecutorService seedWorker;
   private volatile SeedCaves seedModel;
   private volatile String seedStatus = "";
   private String seedKey = "";
   private final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
   private final ArrayList<CaveAnalyzer.Hit> building = new ArrayList<>();
   private List<CaveAnalyzer.Hit> hits = List.of();
   private World world;
   private CaveTunnelDetector.Blocks blocks;
   private ChunkPos active;
   private int y;
   private int x;
   private int z;
   private int timer;
   private int totalChunks;
   private int completedChunks;
   private final double[] screen = new double[2];
   private static final int[][] PATH_DIRS = new int[][]{{1, 0}, {0, 1}, {1, 1}, {1, -1}};
   private final BaseSetting.Bool narrowTunnels = this.setting(new BaseSetting.Bool("Narrow and diagonal tunnels", true));
   private final List<long[]> filled = new ArrayList<>();
   private int filledTick;
   private final Set<Long> currentCave = new HashSet<>();
   private long currentFrom = Long.MIN_VALUE;
   private int currentTick;
   private List<CaveAnalyzer.CaveCard> caveCards = List.of();
   private int cardTick;

   public CaveAnalyzer() {
      super("Cave Analyzer", "Analyzes caves for signs of a hidden base", Category.RENDER);
   }

   @Override
   public List<HudElement> hudElements() {
      return this.statusHud.value() ? List.of(this) : List.of();
   }

   @Override
   public BaseSetting.Num hudX() {
      return this.hudX;
   }

   @Override
   public BaseSetting.Num hudY() {
      return this.hudY;
   }

   @Override
   public int hudW() {
      return 250;
   }

   @Override
   public int hudH() {
      return HudBox.height(1);
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   @Override
   public void onEnable() {
      this.clear();
      this.seed.maxLen = 32;
      if (this.seed.value() == null || this.seed.value().isBlank()) {
         this.seed.value() = "6608149111735331168";
      }
   }

   @Override
   public void onDisable() {
      this.clear();
      this.world = null;
      this.blocks = null;
      this.stopSeed();
   }

   private void stopSeed() {
      if (this.seedWorker != null) {
         this.seedWorker.shutdownNow();
      }

      this.seedWorker = null;
      this.seedModel = null;
      this.seedKey = "";
      this.seedStatus = "";
      this.seedCells.clear();
      this.seedSmooth.clear();
      this.seedPending.clear();
   }

   private void tickSeed() {
      if (this.seed.value() != null && !this.seed.value().isBlank()) {
         sharedSeed = this.seed.value();
      }

      Long parsed = SeedCaves.parseSeed(this.seed.value() != null && !this.seed.value().isBlank() ? this.seed.value() : "6608149111735331168");
      boolean overworld = mc.world != null && mc.world.getRegistryKey() == World.OVERWORLD;
      if (this.seedCaves.value() && parsed != null && overworld) {
         String key = parsed + "|" + this.seedMaxY.intValue() + "|" + this.hiddenOnly.value() + "|true|" + System.identityHashCode(mc.world);
         if (!key.equals(this.seedKey)) {
            this.stopSeed();
            this.seedKey = key;
            this.seedWorker = Executors.newSingleThreadExecutor(rx -> {
               Thread t = new Thread(rx, "Pameska-SeedCaves");
               t.setDaemon(true);
               t.setPriority(1);
               return t;
            });
            this.seedStatus = "building terrain noise...";
            long s = parsed;
            this.seedWorker.submit(() -> {
               try {
                  this.seedModel = SeedCaves.create(s);
                  this.seedStatus = "";
               } catch (Throwable var4x) {
                  this.seedStatus = "seed caves failed: " + var4x.getClass().getSimpleName();
               }
            });
         }

         if (this.seedModel != null && this.seedWorker != null) {
            ChunkPos cp = mc.player.getChunkPos();
            int r = this.seedRange.intValue();
            this.seedCells.keySet().removeIf(l -> Math.abs(ChunkPos.getPackedX(l) - cp.x) > r + 2 || Math.abs(ChunkPos.getPackedZ(l) - cp.z) > r + 2);
            this.seedSmooth.keySet().retainAll(this.seedCells.keySet());
            if (this.seedPending.size() <= 8) {
               ArrayList<ChunkPos> want = new ArrayList<>();

               for (int dx = -r; dx <= r; dx++) {
                  for (int dz = -r; dz <= r; dz++) {
                     long id = ChunkPos.toLong(cp.x + dx, cp.z + dz);
                     if (!this.seedCells.containsKey(id) && !this.seedPending.contains(id)) {
                        want.add(new ChunkPos(cp.x + dx, cp.z + dz));
                     }
                  }
               }

               want.sort(Comparator.comparingLong(px -> (long)(px.x - cp.x) * (px.x - cp.x) + (long)(px.z - cp.z) * (px.z - cp.z)));
               int minY = mc.world.getBottomY();
               int maxY = this.seedMaxY.intValue();
               boolean hidden = this.hiddenOnly.value();
               SeedCaves model = this.seedModel;
               World lvl = mc.world;

               for (int i = 0; i < Math.min(16, want.size()); i++) {
                  ChunkPos p = want.get(i);
                  long id = p.toLong();
                  this.seedPending.add(id);
                  this.seedWorker.submit(() -> {
                     try {
                        BitSet cells = model.chunk(p.x, p.z, minY, maxY, 6);
                        if (hidden) {
                           WorldChunk patt0$temp = lvl.getChunkManager().getWorldChunk(p.x, p.z, false);
                           if (patt0$temp instanceof WorldChunk) {
                              WorldChunk chunk = patt0$temp;

                              for (int bit = cells.nextSetBit(0); bit >= 0; bit = cells.nextSetBit(bit + 1)) {
                                 int cx = bit & 3;
                                 int cz = bit >> 2 & 3;
                                 int cy = bit >> 4;
                                 BlockPos c = new BlockPos((p.x << 4) + cx * 4 + 2, minY + cy * 4 + 2, (p.z << 4) + cz * 4 + 2);
                                 if (chunk.getBlockState(c).isAir()) {
                                    cells.clear(bit);
                                 }
                              }
                           }
                        }

                        if (!cells.isEmpty()) {
                           this.seedSmooth.put(id, CaveMesher.build(model, p.x, p.z, minY, maxY, 2, 6000));
                        }

                        this.seedCells.put(id, cells);
                     } catch (Throwable var19x) {
                     } finally {
                        this.seedPending.remove(id);
                     }
                  });
               }
            }
         }
      } else {
         if (!this.seedKey.isEmpty()) {
            this.stopSeed();
         }

         if (this.seedCaves.value() && parsed == null) {
            this.seedStatus = "enter a world seed";
         } else if (this.seedCaves.value() && !overworld) {
            this.seedStatus = "Overworld only";
         }
      }
   }

   private double across(BlockPos p, int qx, int qz) {
      if (mc.world != null && (qx != 0 || qz != 0)) {
         int plus = 0;
         int minus = 0;

         for (int i = 1; i <= 3 && this.openCol(p.add(qx * i, 0, qz * i)); i++) {
            plus++;
         }

         for (int i = 1; i <= 3 && this.openCol(p.add(-qx * i, 0, -qz * i)); i++) {
            minus++;
         }

         return (plus - minus) / 2.0;
      } else {
         return 0.0;
      }
   }

   private boolean openCol(BlockPos p) {
      BlockState a = mc.world.getBlockState(p);
      BlockState b = mc.world.getBlockState(p.up());
      return a.getCollisionShape(mc.world, p).isEmpty() && b.getCollisionShape(mc.world, p.up()).isEmpty() && a.getFluidState().isEmpty();
   }

   private static double fade(double d, double reach) {
      double t = Math.max(0.0, Math.min(1.0, 1.0 - d / reach));
      return t * t * (3.0 - 2.0 * t) * 0.85 + 0.15 * (d < reach * 0.35 ? 1 : 0);
   }

   private static int mix(int a, int b, double k) {
      int r = (int)((a >> 16 & 0xFF) * (1.0 - k) + (b >> 16 & 0xFF) * k);
      int g = (int)((a >> 8 & 0xFF) * (1.0 - k) + (b >> 8 & 0xFF) * k);
      int bl = (int)((a & 0xFF) * (1.0 - k) + (b & 0xFF) * k);
      return r << 16 | g << 8 | bl;
   }

   private void updateFilled() {
      this.filled.clear();
      if (this.filledCaves.value() && !this.hiddenOnly.value() && mc.world != null && !this.seedCells.isEmpty()) {
         int minY = mc.world.getBottomY();
         int C = 4;
         Map<Long, Integer> perChunk = new HashMap<>();
         Map<Long, long[]> firstOf = new HashMap<>();

         for (Entry<Long, BitSet> e : this.seedCells.entrySet()) {
            int chx = ChunkPos.getPackedX(e.getKey());
            int chz = ChunkPos.getPackedZ(e.getKey());
            WorldChunk b = mc.world.getChunkManager().getWorldChunk(chx, chz, false);
            if (b instanceof WorldChunk) {
               WorldChunk chunk = b;
               BitSet bx = e.getValue();

               for (int bit = bx.nextSetBit(0); bit >= 0; bit = bx.nextSetBit(bit + 1)) {
                  int cx = bit & 3;
                  int cz = bit >> 2 & 3;
                  int cy = bit >> 4;
                  if (cx != 0
                     && cx != 3
                     && cz != 0
                     && cz != 3
                     && cy != 0
                     && bx.get(bit - 1)
                     && bx.get(bit + 1)
                     && bx.get(bit - 4)
                     && bx.get(bit + 4)
                     && bx.get(bit - 16)
                     && bx.get(bit + 16)) {
                     int x = (chx << 4) + cx * C;
                     int y = minY + cy * C;
                     int z = (chz << 4) + cz * C;
                     boolean solid = true;

                     for (int[] o : new int[][]{{1, 1, 1}, {2, 2, 2}, {1, 2, 3}, {3, 1, 2}}) {
                        BlockPos q = new BlockPos(x + o[0], y + o[1], z + o[2]);
                        BlockState s = chunk.getBlockState(q);
                        if (s.isAir() || !s.getFluidState().isEmpty() || !s.isFullCube(mc.world, q)) {
                           solid = false;
                           break;
                        }
                     }

                     if (solid) {
                        this.filled.add(new long[]{x, y, z});
                        perChunk.merge(e.getKey(), 1, Integer::sum);
                        firstOf.putIfAbsent(e.getKey(), new long[]{x + 2, y + 2, z + 2});
                     }
                  }
               }
            }
         }

         List<Finds.Find> out = new ArrayList<>();
         perChunk.forEach((k, n) -> {
            if (n >= 2) {
               long[] p = firstOf.get(k);
               out.add(new Finds.Find("Filled cave", "Filled cave x" + n, (int)p[0], (int)p[1], (int)p[2], n.intValue()));
            }
         });
         Finds.set("Filled cave", out);
      } else {
         Finds.set("Filled cave", List.of());
      }
   }

   private void drawFilled() {
      if (this.filledCaves.value() && !this.filled.isEmpty() && mc.player != null) {
         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();
         double reach = (this.seedRange.intValue() + 1) * 16.0;
         int C = 4;

         for (long[] c : this.filled) {
            double dx = c[0] + 2L - px;
            double dy = c[1] + 2L - py;
            double dz = c[2] + 2L - pz;
            int a = (int)Math.round(90.0 * fade(Math.sqrt(dx * dx + dy * dy + dz * dz), reach));
            if (a >= 6) {
               WorldGfx.box(c[0], c[1], c[2], c[0] + C, c[1] + C, c[2] + C, Math.min(255, a * 2) << 24 | 16739179, a / 3 << 24 | 16739179, 1, false);
            }
         }
      }
   }

   private void drawSmoothCaves() {
      Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
      double cx = cam.x;
      double cy = cam.y;
      double cz = cam.z;
      double reach = (this.seedRange.intValue() + 1) * 16.0;
      int blue = this.seedColor.rgb();
      int base = this.seedOpacity.intValue();
      double lx = 0.3;
      double ly = 0.85;
      double lz = 0.43;

      for (float[] m : this.seedSmooth.values()) {
         for (int o = 0; o + 16 <= m.length; o += 16) {
            double mx = (m[o] + m[o + 6]) * 0.5;
            double my = (m[o + 1] + m[o + 7]) * 0.5;
            double mz = (m[o + 2] + m[o + 8]) * 0.5;
            double dx = mx - cx;
            double dy = my - cy;
            double dz = mz - cz;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (!(d > reach)) {
               double fd = fade(d, reach);
               if (!(fd < 0.02)) {
                  double nx = m[o + 12];
                  double ny = m[o + 13];
                  double nz = m[o + 14];
                  if (!this.inCurrent(mx - nx * 1.5, my - ny * 1.5, mz - nz * 1.5)) {
                     double facing = Math.abs((nx * dx + ny * dy + nz * dz) / Math.max(1.0E-6, d));
                     double rim = 1.0 - facing;
                     rim *= rim;
                     double light = 0.62 + 0.38 * Math.abs(nx * lx + ny * ly + nz * lz);
                     double k = Math.max(0.0, Math.min(1.0, m[o + 15] * 0.55 + (cy - my) / 60.0 + 0.1));
                     int rgb = mix(15133424, blue, k);
                     int r = (int)Math.min(255.0, (rgb >> 16 & 0xFF) * light + rim * 60.0);
                     int g = (int)Math.min(255.0, (rgb >> 8 & 0xFF) * light + rim * 60.0);
                     int b = (int)Math.min(255.0, (rgb & 0xFF) * light + rim * 60.0);
                     int a = (int)Math.min(220.0, base * (0.45 + 2.2 * rim) * fd);
                     if (a >= 3) {
                        int c = a << 24 | r << 16 | g << 8 | b;
                        WorldGfx.quadArgb(
                           m[o], m[o + 1], m[o + 2], c, m[o + 3], m[o + 4], m[o + 5], c, m[o + 6], m[o + 7], m[o + 8], c, m[o + 9], m[o + 10], m[o + 11], c
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static long cellKey(int gx, int gy, int gz) {
      return BlockPos.asLong(gx, gy, gz);
   }

   private boolean seedCell(int gx, int gy, int gz) {
      BitSet b = this.seedCells.get(ChunkPos.toLong(gx >> 2, gz >> 2));
      return b != null && gy >= 0 && b.get((gy * 4 + (gz & 3)) * 4 + (gx & 3));
   }

   private boolean inCurrent(double x, double y, double z) {
      return !this.currentCave.isEmpty() && mc.world != null
         ? this.currentCave.contains(cellKey((int)Math.floor(x) >> 2, (int)Math.floor(y) - mc.world.getBottomY() >> 2, (int)Math.floor(z) >> 2))
         : false;
   }

   private void updateCurrentCave() {
      if (this.hideCurrent.value() && mc.player != null && mc.world != null && !this.seedCells.isEmpty()) {
         int minY = mc.world.getBottomY();
         BlockPos p = mc.player.getBlockPos().up();
         int gx = p.getX() >> 2;
         int gy = p.getY() - minY >> 2;
         int gz = p.getZ() >> 2;
         long here = cellKey(gx, gy, gz);
         if (here != this.currentFrom) {
            this.currentFrom = here;
            if (!this.currentCave.contains(here)) {
               this.currentCave.clear();
               if (mc.world.getBlockState(p).isAir()) {
                  long start = Long.MIN_VALUE;

                  for (int r = 0; r <= 1 && start == Long.MIN_VALUE; r++) {
                     for (int dx = -r; dx <= r && start == Long.MIN_VALUE; dx++) {
                        for (int dy = -r; dy <= r && start == Long.MIN_VALUE; dy++) {
                           for (int dz = -r; dz <= r; dz++) {
                              if (this.seedCell(gx + dx, gy + dy, gz + dz)) {
                                 start = cellKey(gx + dx, gy + dy, gz + dz);
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (start != Long.MIN_VALUE) {
                     ArrayDeque<Long> q = new ArrayDeque<>();
                     q.add(start);
                     this.currentCave.add(start);

                     while (!q.isEmpty() && this.currentCave.size() < 20000) {
                        long c = q.poll();
                        int x = BlockPos.unpackLongX(c);
                        int y = BlockPos.unpackLongY(c);
                        int z = BlockPos.unpackLongZ(c);

                        for (int[] o : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                           long k = cellKey(x + o[0], y + o[1], z + o[2]);
                           if (!this.currentCave.contains(k) && this.seedCell(x + o[0], y + o[1], z + o[2])) {
                              this.currentCave.add(k);
                              q.add(k);
                           }
                        }
                     }

                     List<Long> ring = new ArrayList<>();

                     for (long c : this.currentCave) {
                        int x = BlockPos.unpackLongX(c);
                        int y = BlockPos.unpackLongY(c);
                        int z = BlockPos.unpackLongZ(c);

                        for (int dx = -1; dx <= 1; dx++) {
                           for (int dy = -1; dy <= 1; dy++) {
                              for (int dzx = -1; dzx <= 1; dzx++) {
                                 ring.add(cellKey(x + dx, y + dy, z + dzx));
                              }
                           }
                        }
                     }

                     this.currentCave.addAll(ring);
                  }
               }
            }
         }
      } else {
         this.currentCave.clear();
         this.currentFrom = Long.MIN_VALUE;
      }
   }

   private void drawSeedCaves() {
      if (++this.currentTick % 5 == 0) {
         this.updateCurrentCave();
      }

      if (!this.seedSmooth.isEmpty() && mc.player != null) {
         this.drawSmoothCaves();
      }
   }

   private static boolean lava(BlockState s) {
      return s.getFluidState().isIn(FluidTags.LAVA);
   }

   private void tickLava() {
      if (!this.showGravel.value() && !this.gravelFaces.isEmpty()) {
         this.gravelFaces.clear();
         this.gravelCount = 0;
      }

      if (!this.showLava.value() && !this.showGravel.value()) {
         if (!this.lavaFaces.isEmpty()) {
            this.lavaFaces.clear();
            this.lavaQueue.clear();
            this.lavaCount = 0;
         }
      } else {
         if (!this.showLava.value() && !this.lavaFaces.isEmpty()) {
            this.lavaFaces.clear();
            this.lavaCount = 0;
         }

         ChunkPos cp = mc.player.getChunkPos();
         int r = this.lavaRange.intValue();
         if (this.lavaQueue.isEmpty() && ++this.lavaTimer >= 60) {
            this.lavaTimer = 0;
            this.lavaFaces.keySet().removeIf(l -> Math.abs(ChunkPos.getPackedX(l) - cp.x) > r || Math.abs(ChunkPos.getPackedZ(l) - cp.z) > r);
            this.gravelFaces.keySet().removeIf(l -> Math.abs(ChunkPos.getPackedX(l) - cp.x) > r || Math.abs(ChunkPos.getPackedZ(l) - cp.z) > r);
            ArrayList<ChunkPos> list = new ArrayList<>();

            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  list.add(new ChunkPos(cp.x + dx, cp.z + dz));
               }
            }

            list.sort(Comparator.comparingInt(p -> Math.abs(p.x - cp.x) + Math.abs(p.z - cp.z)));
            this.lavaQueue.addAll(list);
         }

         long deadline = System.nanoTime() + 600000L;

         while (!this.lavaQueue.isEmpty() && System.nanoTime() < deadline) {
            this.scanLava(this.lavaQueue.pollFirst());
         }

         int c = 0;

         for (int[] f : this.lavaFaces.values()) {
            c += f.length / 4;
         }

         this.lavaCount = c;
         int g = 0;

         for (int[] f : this.gravelFaces.values()) {
            g += f.length / 4;
         }

         this.gravelCount = g;
      }
   }

   private static boolean gravel(BlockState s) {
      return s.getBlock() == Blocks.GRAVEL || s.getBlock() == Blocks.SUSPICIOUS_GRAVEL;
   }

   private void scanLava(ChunkPos p) {
      if (this.showGravel.value()) {
         this.scanGravel(p);
      }

      if (this.showLava.value()) {
         WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(p.x, p.z, false);
         if (chunk == null) {
            this.lavaFaces.remove(p.toLong());
         } else {
            ChunkSection[] sections = chunk.getSectionArray();
            int minY = mc.world.getBottomY();
            int bx = p.x << 4;
            int bz = p.z << 4;
            int[] out = new int[64];
            int len = 0;
            Mutable q = new Mutable();

            for (int i = 0; i < sections.length; i++) {
               ChunkSection sec = sections[i];
               if (sec != null && !sec.isEmpty() && sec.hasAny(CaveAnalyzer::lava)) {
                  int sy = minY + i * 16;

                  for (int y = 0; y < 16; y++) {
                     for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                           if (lava(sec.getBlockState(x, y, z))) {
                              int wx = bx + x;
                              int wy = sy + y;
                              int wz = bz + z;
                              int mask = 0;
                              if (!lava(mc.world.getBlockState(q.set(wx, wy - 1, wz)))) {
                                 mask |= 1;
                              }

                              if (!lava(mc.world.getBlockState(q.set(wx, wy + 1, wz)))) {
                                 mask |= 2;
                              }

                              if (!lava(mc.world.getBlockState(q.set(wx, wy, wz - 1)))) {
                                 mask |= 4;
                              }

                              if (!lava(mc.world.getBlockState(q.set(wx, wy, wz + 1)))) {
                                 mask |= 8;
                              }

                              if (!lava(mc.world.getBlockState(q.set(wx - 1, wy, wz)))) {
                                 mask |= 16;
                              }

                              if (!lava(mc.world.getBlockState(q.set(wx + 1, wy, wz)))) {
                                 mask |= 32;
                              }

                              if (mask != 0) {
                                 if (len + 4 > out.length) {
                                    if (out.length >= 16384) {
                                       break;
                                    }

                                    out = Arrays.copyOf(out, out.length * 2);
                                 }

                                 out[len++] = wx;
                                 out[len++] = wy;
                                 out[len++] = wz;
                                 out[len++] = mask;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (len == 0) {
               this.lavaFaces.remove(p.toLong());
            } else {
               this.lavaFaces.put(p.toLong(), Arrays.copyOf(out, len));
            }
         }
      }
   }

   private void scanGravel(ChunkPos p) {
      WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(p.x, p.z, false);
      if (chunk == null) {
         this.gravelFaces.remove(p.toLong());
      } else {
         ChunkSection[] sections = chunk.getSectionArray();
         int minY = mc.world.getBottomY();
         int bx = p.x << 4;
         int bz = p.z << 4;
         int top = Math.min(mc.world.getTopYInclusive(), this.seedMaxY.intValue() + 16);
         int[] out = new int[64];
         int len = 0;
         Mutable q = new Mutable();

         for (int i = 0; i < sections.length; i++) {
            ChunkSection sec = sections[i];
            int sy = minY + i * 16;
            if (sy > top) {
               break;
            }

            if (sec != null && !sec.isEmpty() && sec.hasAny(CaveAnalyzer::gravel)) {
               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     for (int x = 0; x < 16; x++) {
                        if (gravel(sec.getBlockState(x, y, z))) {
                           int wx = bx + x;
                           int wy = sy + y;
                           int wz = bz + z;
                           int mask = 0;
                           BlockState below = mc.world.getBlockState(q.set(wx, wy - 1, wz));
                           if (!gravel(below)) {
                              mask |= 1;
                           }

                           if (below.isAir()) {
                              mask |= 64;
                           }

                           if (!gravel(mc.world.getBlockState(q.set(wx, wy + 1, wz)))) {
                              mask |= 2;
                           }

                           if (!gravel(mc.world.getBlockState(q.set(wx, wy, wz - 1)))) {
                              mask |= 4;
                           }

                           if (!gravel(mc.world.getBlockState(q.set(wx, wy, wz + 1)))) {
                              mask |= 8;
                           }

                           if (!gravel(mc.world.getBlockState(q.set(wx - 1, wy, wz)))) {
                              mask |= 16;
                           }

                           if (!gravel(mc.world.getBlockState(q.set(wx + 1, wy, wz)))) {
                              mask |= 32;
                           }

                           if ((mask & 63) != 0) {
                              if (len + 4 > out.length) {
                                 if (out.length >= 16384) {
                                    break;
                                 }

                                 out = Arrays.copyOf(out, out.length * 2);
                              }

                              out[len++] = wx;
                              out[len++] = wy;
                              out[len++] = wz;
                              out[len++] = mask;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (len == 0) {
            this.gravelFaces.remove(p.toLong());
         } else {
            this.gravelFaces.put(p.toLong(), Arrays.copyOf(out, len));
         }
      }
   }

   private void drawGravel() {
      if (this.showGravel.value() && !this.gravelFaces.isEmpty() && mc.player != null) {
         int alpha = this.gravelOpacity.intValue();
         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();
         double reach = (this.lavaRange.intValue() + 1) * 16.0;

         for (int[] f : this.gravelFaces.values()) {
            for (int i = 0; i < f.length; i += 4) {
               double dx = f[i] - px;
               double dy = f[i + 1] - py;
               double dz = f[i + 2] - pz;
               boolean falls = (f[i + 3] & 64) != 0;
               int a = (int)Math.round(alpha * (falls ? 1.6 : 1.0) * fade(Math.sqrt(dx * dx + dy * dy + dz * dz), reach));
               if (a >= 3) {
                  WorldGfx.ghostBlock(
                     f[i], f[i + 1], f[i + 2], f[i] + 1, f[i + 1] + 1, f[i + 2] + 1, falls ? 15254138 : 12168862, Math.min(255, a), f[i + 3] & 63
                  );
               }
            }
         }
      }
   }

   private void drawLava() {
      if (this.showLava.value() && !this.lavaFaces.isEmpty()) {
         int alpha = this.lavaOpacity.intValue();
         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();
         double reach = (this.lavaRange.intValue() + 1) * 16.0;

         for (int[] f : this.lavaFaces.values()) {
            for (int i = 0; i < f.length; i += 4) {
               double dx = f[i] - px;
               double dy = f[i + 1] - py;
               double dz = f[i + 2] - pz;
               int a = (int)Math.round(alpha * fade(Math.sqrt(dx * dx + dy * dy + dz * dz), reach));
               if (a >= 3) {
                  WorldGfx.ghostBlock(f[i], f[i + 1], f[i + 2], f[i] + 1, f[i + 1] + 1, f[i + 2] + 1, 14705724, a, f[i + 3]);
               }
            }
         }
      }
   }

   private void clear() {
      this.filled.clear();
      this.gravelFaces.clear();
      this.gravelCount = 0;
      this.lavaFaces.clear();
      this.lavaQueue.clear();
      this.lavaCount = 0;
      this.lastScanCenter = null;
      this.queue.clear();
      this.building.clear();
      this.hits = List.of();
      this.active = null;
      this.totalChunks = 0;
      this.completedChunks = 0;
      this.timer = 1000;
   }

   @Override
   public void onTick() {
      if (this.world != mc.world) {
         this.clear();
         this.world = mc.world;
         this.blocks = this.world == null ? null : new CaveTunnelDetector.Blocks() {
            @Override
            public boolean open(int x, int y, int z) {
               BlockPos pos = new BlockPos(x, y, z);
               if (!CaveAnalyzer.this.world.isChunkLoaded(pos)) {
                  return false;
               } else {
                  BlockState state = CaveAnalyzer.this.world.getBlockState(pos);
                  return state.getFluidState().isEmpty() && state.getCollisionShape(CaveAnalyzer.this.world, pos).isEmpty();
               }
            }

            @Override
            public boolean solid(int x, int y, int z) {
               BlockPos pos = new BlockPos(x, y, z);
               if (!CaveAnalyzer.this.world.isChunkLoaded(pos)) {
                  return false;
               } else {
                  BlockState state = CaveAnalyzer.this.world.getBlockState(pos);
                  return !state.isAir() && state.getFluidState().isEmpty() && state.isOpaqueFullCube();
               }
            }
         };
      }

      if (mc.world != null && mc.player != null) {
         this.tickSeed();
         this.tickLava();
         if (++this.filledTick >= 40) {
            this.filledTick = 0;
            this.updateFilled();
         }

         if (mc.world.getTime() % 40L == 0L) {
            List<Finds.Find> out = new ArrayList<>();

            for (CaveAnalyzer.Hit h : this.hits) {
               if (!h.room && h.pos.getY() < 0) {
                  out.add(
                     new Finds.Find(
                        "Drill tunnel", (h.path() ? "Narrow tunnel " : "Tunnel ") + h.length + "m", h.end.getX(), h.end.getY(), h.end.getZ(), h.length
                     )
                  );
               }
            }

            Finds.set("Drill tunnel", out);
         }

         if (this.active == null && this.queue.isEmpty()) {
            ChunkPos here = mc.player.getChunkPos();
            if (++this.timer < 200 && here.equals(this.lastScanCenter)) {
               return;
            }

            this.lastScanCenter = here;
            this.timer = 0;
            this.building.clear();
            ChunkPos cp = mc.player.getChunkPos();
            int r = this.range.intValue();
            ArrayList<ChunkPos> chunks = new ArrayList<>();

            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  chunks.add(new ChunkPos(cp.x + dx, cp.z + dz));
               }
            }

            chunks.sort(Comparator.comparingLong(p -> (long)(p.x - cp.x) * (p.x - cp.x) + (long)(p.z - cp.z) * (p.z - cp.z)));
            this.queue.addAll(chunks);
            this.totalChunks = chunks.size();
            this.completedChunks = 0;
         }

         int work = 0;
         long deadline = System.nanoTime() + 1000000L;

         while (work < 128 && this.building.size() < this.maxMarkers.intValue() && (work <= 0 || System.nanoTime() < deadline)) {
            if (this.active == null) {
               this.active = this.queue.pollFirst();
               if (this.active == null) {
                  this.completedChunks = this.totalChunks;
                  this.hits = List.copyOf(this.building);
                  return;
               }

               this.y = Math.max(mc.world.getBottomY() + 1, Math.min(-1, Math.min(this.minY.intValue(), this.maxY.intValue())));
               this.x = 0;
               this.z = 0;
            }

            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(this.active.x, this.active.z, false);
            if (chunk == null) {
               this.completedChunks++;
               this.active = null;
            } else {
               int upper = Math.min(-1, Math.min(mc.world.getTopYInclusive() - 3, Math.max(this.minY.intValue(), this.maxY.intValue())));
               if (this.y > upper) {
                  this.completedChunks++;
                  this.active = null;
               } else {
                  if (this.x >= 1 && this.x <= 11 && this.z >= 1 && this.z <= 11 && room(chunk, this.x, this.y, this.z)) {
                     BlockPos pos = new BlockPos(this.active.x * 16 + this.x, this.y, this.active.z * 16 + this.z);
                     this.addHit(new CaveAnalyzer.Hit(pos, 4, null, false, true));
                  }

                  BlockPos sample = new BlockPos(this.active.x * 16 + this.x, this.y, this.active.z * 16 + this.z);

                  for (Direction axis : TUNNEL_AXES) {
                     Direction side = axis.rotateYClockwise();

                     for (int across = -1; across <= 1; across++) {
                        BlockPos center = sample.offset(side, across);
                        CaveTunnelDetector.Run run = CaveTunnelDetector.detect(
                           center.getX(),
                           center.getY(),
                           center.getZ(),
                           axis == Direction.EAST ? CaveTunnelDetector.Axis.X : CaveTunnelDetector.Axis.Z,
                           this.blocks,
                           this.minTunnelLength.intValue(),
                           512
                        );
                        if (run != null) {
                           BlockPos start = new BlockPos(run.x(), run.y(), run.z());
                           BlockPos end = start.offset(axis, run.length() - 1);
                           Direction heading = mc.player.getBlockPos().getSquaredDistance(start) <= mc.player.getBlockPos().getSquaredDistance(end)
                              ? axis
                              : axis.getOpposite();
                           this.addHit(new CaveAnalyzer.Hit(start, run.length(), heading, run.closedStart() != run.closedEnd(), false));
                        }
                     }
                  }

                  if (this.narrowTunnels.value() && (this.x & 3) == 0 && (this.z & 3) == 0) {
                     for (int[] d : PATH_DIRS) {
                        CaveTunnelDetector.Path path = CaveTunnelDetector.narrow(
                           sample.getX(), sample.getY(), sample.getZ(), d[0], d[1], this.blocks, Math.max(10, this.minTunnelLength.intValue()), 96
                        );
                        if (path != null) {
                           BlockPos a = new BlockPos(path.x(), path.y(), path.z());
                           BlockPos b = new BlockPos(path.ex(), path.ey(), path.ez());
                           boolean flip = mc.player.getBlockPos().getSquaredDistance(b) < mc.player.getBlockPos().getSquaredDistance(a);
                           BlockPos s = flip ? b : a;
                           BlockPos e = flip ? a : b;
                           int sx = flip ? -path.dx() : path.dx();
                           int sz = flip ? -path.dz() : path.dz();
                           boolean dead = flip ? path.closedStart() : path.closedEnd();
                           this.addHit(
                              new CaveAnalyzer.Hit(
                                 s, path.length(), Direction.EAST, dead != (flip ? path.closedEnd() : path.closedStart()) && dead, false, sx, sz, e
                              )
                           );
                        }
                     }
                  }

                  work++;
                  this.z += 2;
                  if (this.z >= 16) {
                     this.z = 0;
                     this.x += 2;
                  }

                  if (this.x >= 16) {
                     this.x = 0;
                     this.y++;
                  }
               }
            }
         }

         if (this.building.size() >= this.maxMarkers.intValue()) {
            this.queue.clear();
            this.completedChunks = this.totalChunks;
            this.active = null;
            this.hits = List.copyOf(this.building);
         }
      }
   }

   private static boolean solid(WorldChunk c, BlockPos p) {
      BlockState s = c.getBlockState(p);
      return !s.isAir() && s.getFluidState().isEmpty() && s.isOpaqueFullCube();
   }

   private boolean mergeTunnel(CaveAnalyzer.Hit hit) {
      if (!hit.room && !hit.path()) {
         Axis ax = hit.heading.getAxis();

         for (int i = 0; i < this.building.size(); i++) {
            CaveAnalyzer.Hit o = this.building.get(i);
            if (!o.room && !o.path() && o.heading.getAxis() == ax && Math.abs(o.pos.getY() - hit.pos.getY()) <= 1) {
               boolean xAxis = ax == Axis.X;
               int lateralA = xAxis ? hit.pos.getZ() : hit.pos.getX();
               int lateralB = xAxis ? o.pos.getZ() : o.pos.getX();
               if (Math.abs(lateralA - lateralB) <= 1) {
                  int a1 = xAxis ? hit.pos.getX() : hit.pos.getZ();
                  int a2 = a1 + hit.length - 1;
                  int b1 = xAxis ? o.pos.getX() : o.pos.getZ();
                  int b2 = b1 + o.length - 1;
                  int gap = Math.max(a1, b1) - Math.min(a2, b2) - 1;
                  if (gap <= 12) {
                     CaveAnalyzer.Hit longer = hit.length >= o.length ? hit : o;
                     int lo = Math.min(a1, b1);
                     int hi = Math.max(a2, b2);
                     BlockPos start = xAxis ? new BlockPos(lo, longer.pos.getY(), longer.pos.getZ()) : new BlockPos(longer.pos.getX(), longer.pos.getY(), lo);
                     BlockPos end = start.offset(xAxis ? Direction.EAST : Direction.SOUTH, hi - lo);
                     Direction pos = xAxis ? Direction.EAST : Direction.SOUTH;
                     Direction heading = mc.player != null
                           && mc.player.getBlockPos().getSquaredDistance(start) > mc.player.getBlockPos().getSquaredDistance(end)
                        ? pos.getOpposite()
                        : pos;
                     this.building.set(i, new CaveAnalyzer.Hit(start, hi - lo + 1, heading, hit.deadEnd && o.deadEnd, false));
                     this.hits = List.copyOf(this.building);
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void addHit(CaveAnalyzer.Hit hit) {
      if (!this.mergeTunnel(hit)) {
         boolean near = this.building.stream().anyMatch(existing -> sameFinding(existing, hit));
         if (!near) {
            if (!hit.room || this.building.stream().filter(existing -> existing.room).count() < Math.max(1, this.maxMarkers.intValue() / 4)) {
               if (this.building.size() >= this.maxMarkers.intValue()) {
                  if (hit.room) {
                     return;
                  }

                  int roomIndex = -1;

                  for (int i = this.building.size() - 1; i >= 0; i--) {
                     if (this.building.get(i).room) {
                        roomIndex = i;
                        break;
                     }
                  }

                  if (roomIndex < 0) {
                     return;
                  }

                  this.building.remove(roomIndex);
               }

               this.building.add(hit);
               this.hits = List.copyOf(this.building);
            }
         }
      }
   }

   private static boolean sameFinding(CaveAnalyzer.Hit first, CaveAnalyzer.Hit second) {
      if (first.path() || second.path()) {
         if (first.path() != second.path()) {
            CaveAnalyzer.Hit p = first.path() ? first : second;
            CaveAnalyzer.Hit o = first.path() ? second : first;
            return !o.room
               && o.pos.getY() == p.pos.getY()
               && Math.abs(p.stepX) + Math.abs(p.stepZ) == 1
               && p.pos.getSquaredDistance(o.pos) < (o.length + 4) * (o.length + 4);
         } else {
            return first.pos.getSquaredDistance(second.pos) < 25.0
               || first.end.getSquaredDistance(second.end) < 25.0
               || first.pos.getSquaredDistance(second.end) < 25.0
               || first.end.getSquaredDistance(second.pos) < 25.0;
         }
      } else if (!first.room && !second.room) {
         if (first.pos.getY() != second.pos.getY() || first.heading.getAxis() != second.heading.getAxis()) {
            return false;
         } else if (first.heading.getAxis() == Axis.X) {
            if (Math.abs(first.pos.getZ() - second.pos.getZ()) > 1) {
               return false;
            } else {
               int firstEnd = first.pos.getX() + first.length;
               int secondEnd = second.pos.getX() + second.length;
               return first.pos.getX() <= secondEnd + 2 && second.pos.getX() <= firstEnd + 2;
            }
         } else if (Math.abs(first.pos.getX() - second.pos.getX()) > 1) {
            return false;
         } else {
            int firstEnd = first.pos.getZ() + first.length;
            int secondEnd = second.pos.getZ() + second.length;
            return first.pos.getZ() <= secondEnd + 2 && second.pos.getZ() <= firstEnd + 2;
         }
      } else {
         return first.room == second.room && first.pos.getSquaredDistance(second.pos) < 64.0;
      }
   }

   private static boolean room(WorldChunk c, int x, int y, int z) {
      int bx = c.getPos().getStartX();
      int bz = c.getPos().getStartZ();
      BlockPos origin = new BlockPos(bx + x, y, bz + z);
      if (c.getBlockState(origin).isAir() && solid(c, origin.down())) {
         int height = 0;

         for (int h = 3; h <= 8; h++) {
            if (solid(c, origin.up(h))) {
               height = h;
               break;
            }
         }

         if (height == 0) {
            return false;
         } else {
            for (int dx = 0; dx < 4; dx++) {
               for (int dz = 0; dz < 4; dz++) {
                  BlockPos p = origin.add(dx, 0, dz);
                  if (!solid(c, p.down()) || !solid(c, p.up(height))) {
                     return false;
                  }

                  for (int hx = 0; hx < height; hx++) {
                     if (!c.getBlockState(p.up(hx)).isAir()) {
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

   private void updateCaveCards() {
      if (mc.player != null && mc.world != null && this.caveCardCount.intValue() != 0 && !this.seedCells.isEmpty()) {
         int minY = mc.world.getBottomY();
         int C = 4;
         Set<Long> cells = new HashSet<>();

         for (Entry<Long, BitSet> e : this.seedCells.entrySet()) {
            int chx = ChunkPos.getPackedX(e.getKey());
            int chz = ChunkPos.getPackedZ(e.getKey());
            BitSet b = e.getValue();

            for (int bit = b.nextSetBit(0); bit >= 0; bit = b.nextSetBit(bit + 1)) {
               int cx = bit & 3;
               int cz = bit >> 2 & 3;
               int cy = bit >> 4;
               cells.add(BlockPos.asLong(chx * 4 + cx, cy, chz * 4 + cz));
            }
         }

         List<CaveAnalyzer.CaveCard> out = new ArrayList<>();
         Set<Long> seen = new HashSet<>();
         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();

         for (long start : cells) {
            if (seen.add(start)) {
               ArrayDeque<Long> q = new ArrayDeque<>();
               q.add(start);
               int n = 0;
               int x0 = Integer.MAX_VALUE;
               int y0 = Integer.MAX_VALUE;
               int z0 = Integer.MAX_VALUE;
               int x1 = Integer.MIN_VALUE;
               int y1 = Integer.MIN_VALUE;
               int z1 = Integer.MIN_VALUE;
               double best = Double.MAX_VALUE;
               double bx = 0.0;
               double by = 0.0;
               double bz = 0.0;

               while (!q.isEmpty()) {
                  long c = q.poll();
                  n++;
                  int gx = BlockPos.unpackLongX(c);
                  int gy = BlockPos.unpackLongY(c);
                  int gz = BlockPos.unpackLongZ(c);
                  x0 = Math.min(x0, gx);
                  y0 = Math.min(y0, gy);
                  z0 = Math.min(z0, gz);
                  x1 = Math.max(x1, gx);
                  y1 = Math.max(y1, gy);
                  z1 = Math.max(z1, gz);
                  double wx = gx * C + 2;
                  double wy = minY + gy * C + 2;
                  double wz = gz * C + 2;
                  double d = (wx - px) * (wx - px) + (wy - py) * (wy - py) + (wz - pz) * (wz - pz);
                  if (d < best) {
                     best = d;
                     bx = wx;
                     by = wy;
                     bz = wz;
                  }

                  for (int[] o : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                     long k = BlockPos.asLong(gx + o[0], gy + o[1], gz + o[2]);
                     if (cells.contains(k) && seen.add(k)) {
                        q.add(k);
                     }
                  }
               }

               if (n >= 4) {
                  out.add(new CaveAnalyzer.CaveCard(bx, by, bz, (x1 - x0 + 1) * C, (y1 - y0 + 1) * C, (z1 - z0 + 1) * C, n, Math.sqrt(best)));
               }
            }
         }

         out.sort(Comparator.comparingDouble(CaveAnalyzer.CaveCard::dist));
         this.caveCards = out.size() > this.caveCardCount.intValue() ? List.copyOf(out.subList(0, this.caveCardCount.intValue())) : List.copyOf(out);
      } else {
         this.caveCards = List.of();
      }
   }

   private static String sizeClass(int cells) {
      int volume = cells * 64;
      return volume < 2000 ? "SMALL CAVE" : (volume < 12000 ? "MEDIUM CAVE" : "LARGE CAVE");
   }

   private static void card(DrawContext g, int cx, int cy, String badge, float frac, String title, String sub, int accent) {
      float ts = 10.0F;
      float ss = 7.5F;
      int textW = (int)Math.ceil(Math.max(SdfText.width(SdfText.Face.BOLD, title, ts), SdfText.width(SdfText.Face.SANS, sub, ss)));
      int w = 44 + textW + 12;
      int h = 34;
      int x = Math.max(4, Math.min(g.getScaledWindowWidth() - w - 4, cx - w / 2));
      int y = Math.max(4, Math.min(g.getScaledWindowHeight() - h - 4, cy - h / 2));
      Look.rrect(g, x, y, x + w, y + h, -1206709993);
      int rx = x + 19;
      int ry = y + 17;
      int r = 11;
      int seg = 36;

      for (int i = 0; i < seg; i++) {
         double a0 = (-Math.PI / 2) + i * 2 * Math.PI / seg;
         double a1 = (-Math.PI / 2) + (i + 1) * 2 * Math.PI / seg;
         boolean lit = (i + 0.5) / seg <= frac;
         Gfx.line(g, rx + Math.cos(a0) * r, ry + Math.sin(a0) * r, rx + Math.cos(a1) * r, ry + Math.sin(a1) * r, 2, lit ? accent : 1358954495);
      }

      float bs = badge.length() > 2 ? 7.5F : 9.0F;
      SdfText.draw(g, SdfText.Face.BOLD, badge, rx - SdfText.width(SdfText.Face.BOLD, badge, bs) / 2.0F, ry - bs / 2.0F - 1.0F, bs, -724488);
      SdfText.draw(g, SdfText.Face.BOLD, title, x + 38, y + 5, ts, accent);
      SdfText.draw(g, SdfText.Face.SANS, sub, x + 38, y + 19, ss, -5659981);
   }

   @Override
   public void onWorld() {
      this.drawSeedCaves();
      this.drawFilled();
      this.drawGravel();
      this.drawLava();
      int rgb = this.color.rgb();

      for (CaveAnalyzer.Hit h : this.hits) {
         if (h.path() && h.pos.getY() < 0 && mc.world != null && mc.world.getChunkManager().getWorldChunk(h.pos.getX() >> 4, h.pos.getZ() >> 4, false) != null) {
            int qx = -h.stepZ;
            int qz = h.stepX;
            double so = this.across(h.pos, qx, qz);
            double eo = this.across(h.end, qx, qz);
            double sx = h.pos.getX() + 0.5 + qx * so;
            double sy = h.pos.getY() + 0.08;
            double sz = h.pos.getZ() + 0.5 + qz * so;
            double ex = h.end.getX() + 0.5 + qx * eo;
            double ey = h.end.getY() + 0.08;
            double ez = h.end.getZ() + 0.5 + qz * eo;
            int orange = -1325418916;
            WorldGfx.line(sx, sy, sz, ex, ey, ez, orange, 1, false);
            double len = Math.sqrt((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy) + (ez - sz) * (ez - sz));
            if (!(len < 1.0)) {
               double fx = (ex - sx) / len;
               double fy = (ey - sy) / len;
               double fz = (ez - sz) / len;
               double hl = Math.hypot(fx, fz);
               double lx = -fz / hl;
               double lz = fx / hl;

               for (double i = 2.0; i < len - 1.0; i += 4.0) {
                  double px = sx + fx * i;
                  double py = sy + fy * i;
                  double pz = sz + fz * i;
                  WorldGfx.line(px, py, pz, px - fx * 0.35 + lx * 0.3, py - fy * 0.35, pz - fz * 0.35 + lz * 0.3, orange, 1, false);
                  WorldGfx.line(px, py, pz, px - fx * 0.35 - lx * 0.3, py - fy * 0.35, pz - fz * 0.35 - lz * 0.3, orange, 1, false);
               }
            }
         }
      }

      if (this.tunnelArrows.value()) {
         for (CaveAnalyzer.Hit hx : this.hits) {
            if (!hx.room
               && !hx.path()
               && hx.pos.getY() < 0
               && mc.world != null
               && mc.world.getChunkManager().getWorldChunk(hx.pos.getX() >> 4, hx.pos.getZ() >> 4, false) != null) {
               Direction axis = hx.heading.getAxis() == Axis.X ? Direction.EAST : Direction.SOUTH;
               int qx = -axis.getOffsetZ();
               int qz = axis.getOffsetX();
               double off = this.across(hx.pos.offset(axis, hx.length / 2), qx, qz);
               double sx = hx.pos.getX() + 0.5 + qx * off;
               double sz = hx.pos.getZ() + 0.5 + qz * off;
               double y = hx.pos.getY() + 0.08;
               double ex = sx + axis.getOffsetX() * (hx.length - 1);
               double ez = sz + axis.getOffsetZ() * (hx.length - 1);
               int orange = -1325418916;
               WorldGfx.line(sx, y, sz, ex, y, ez, orange, 1, false);
               double fx = hx.heading.getOffsetX();
               double fz = hx.heading.getOffsetZ();
               double lx = -fz;
               double lz = fx;

               for (int i = 2; i < hx.length - 1; i += 4) {
                  double px = sx + axis.getOffsetX() * i;
                  double pz = sz + axis.getOffsetZ() * i;
                  WorldGfx.line(px, y, pz, px - fx * 0.35 + lx * 0.3, y, pz - fz * 0.35 + lz * 0.3, orange, 1, false);
                  WorldGfx.line(px, y, pz, px - fx * 0.35 - lx * 0.3, y, pz - fz * 0.35 - lz * 0.3, orange, 1, false);
               }
            }
         }
      }

      for (CaveAnalyzer.Hit hxx : this.hits) {
         if (!hxx.path()) {
            if (this.tunnelArrows.value() && !hxx.room) {
               BlockPos p = hxx.pos;
               if (p.getY() < 0) {
                  if (hxx.heading.getAxis() == Axis.X) {
                     p.getX();
                  } else {
                     int var10000 = p.getX() - 1;
                  }

                  if (hxx.heading.getAxis() == Axis.Z) {
                     p.getZ();
                  } else {
                     int var62 = p.getZ() - 1;
                  }

                  if (hxx.heading.getAxis() == Axis.X) {
                     int var63 = p.getX() + hxx.length;
                  } else {
                     int var64 = p.getX() + 2;
                  }

                  if (hxx.heading.getAxis() == Axis.Z) {
                     int var65 = p.getZ() + hxx.length;
                  } else {
                     int var66 = p.getZ() + 2;
                  }
               }
            } else {
               BlockPos p = hxx.pos;
               int minX = hxx.room ? p.getX() : (hxx.heading.getAxis() == Axis.X ? p.getX() : p.getX() - 1);
               int minZ = hxx.room ? p.getZ() : (hxx.heading.getAxis() == Axis.Z ? p.getZ() : p.getZ() - 1);
               int maxX = hxx.room ? p.getX() + 4 : (hxx.heading.getAxis() == Axis.X ? p.getX() + hxx.length : p.getX() + 2);
               int maxZ = hxx.room ? p.getZ() + 4 : (hxx.heading.getAxis() == Axis.Z ? p.getZ() + hxx.length : p.getZ() + 2);
               if (p.getY() < 0 && mc.world != null && mc.world.getChunkManager().getWorldChunk(p.getX() >> 4, p.getZ() >> 4, false) != null) {
                  WorldGfx.box(minX, p.getY(), minZ, maxX, p.getY() + (hxx.room ? 2 : 3), maxZ, 0xFF000000 | rgb, 570425344 | rgb, 1, false);
               }
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (this.statusHud.value() && mc.player != null && !mc.options.hudHidden) {
         int left = HudElement.clampX(this.hudX, this.hudW());
         int top = HudElement.clampY(this.hudY, this.hudH());
         HudBox.frame(g, left, top, this.hudW(), this.hudH(), "Cave Analyzer");
         long tunnels = this.building.stream().filter(hit -> !hit.room).count();
         String state = this.active == null && this.queue.isEmpty()
            ? "Ready · " + tunnels + " tunnels"
            : "Scan "
               + Math.min(this.totalChunks, this.completedChunks + (this.active == null ? 0 : 1))
               + "/"
               + this.totalChunks
               + " · "
               + tunnels
               + " tunnels";
         if (this.showLava.value() && this.lavaCount > 0) {
            state = state + " · lava";
         }

         if (this.showGravel.value() && this.gravelCount > 0) {
            state = state + " · gravel";
         }

         if (!this.seedStatus.isEmpty()) {
            state = state + " · " + this.seedStatus;
         } else if (this.seedModel != null) {
            state = state + " · seed caves " + this.seedCells.size() + " chunks";
         }

         if (!this.filled.isEmpty()) {
            state = state + " · " + this.filled.size() + " filled";
         }

         HudBox.row(g, left, top, 0, mc.textRenderer.trimToWidth(state, this.hudW() - 14), -920584);
      }

      if (this.labels.value() && mc.player != null) {
         if (++this.cardTick % 40 == 1) {
            this.updateCaveCards();
         }

         double lr = this.labelRange.value();
         Set<CaveAnalyzer.Hit> shown = Collections.newSetFromMap(new IdentityHashMap<>());
         this.hits
            .stream()
            .filter(hx -> !hx.room && mc.player.squaredDistanceTo(hx.pos.getX(), hx.pos.getY(), hx.pos.getZ()) <= lr * lr)
            .sorted(Comparator.comparingDouble(hx -> mc.player.squaredDistanceTo(hx.pos.getX(), hx.pos.getY(), hx.pos.getZ())))
            .limit(this.tunnelCards.intValue())
            .forEach(shown::add);
         int rank = 0;

         for (CaveAnalyzer.CaveCard c : this.caveCards) {
            rank++;
            if (Projector.project(c.x(), c.y(), c.z(), this.screen)) {
               card(
                  g,
                  (int)this.screen[0],
                  (int)this.screen[1],
                  String.valueOf(rank),
                  (float)Math.min(1.0, c.cells() * 64 / 12000.0),
                  sizeClass(c.cells()),
                  Math.round(c.dist()) + "M   " + c.sx() + " x " + c.sz() + " x " + c.sy() + "   Y " + Math.round(c.y()),
                  -5649430
               );
            }
         }

         for (CaveAnalyzer.Hit h : this.hits) {
            if (h.path()
               && shown.contains(h)
               && h.pos.getY() < 0
               && mc.world != null
               && mc.world.getChunkManager().getWorldChunk(h.pos.getX() >> 4, h.pos.getZ() >> 4, false) != null) {
               double mx = (h.pos.getX() + h.end.getX()) / 2.0 + 0.5;
               double my = (h.pos.getY() + h.end.getY()) / 2.0;
               double mz = (h.pos.getZ() + h.end.getZ()) / 2.0 + 0.5;
               if (Projector.project(mx, my + 2.5, mz, this.screen)) {
                  long dist = Math.round(Math.sqrt(mc.player.squaredDistanceTo(mx, my + 1.0, mz)));
                  int rise = h.end.getY() - h.pos.getY();
                  String kind = (h.stepX != 0 && h.stepZ != 0 ? "DIAGONAL " : "") + (rise > 2 ? "UPWARD " : (rise < -2 ? "DOWNWARD " : "")) + "TUNNEL";
                  card(
                     g,
                     (int)this.screen[0],
                     (int)this.screen[1],
                     String.valueOf(h.length),
                     Math.min(1.0F, h.length / 64.0F),
                     kind,
                     dist
                        + "M   "
                        + h.length
                        + " M LONG   HEADING "
                        + h.dir()
                        + "   Y "
                        + h.pos.getY()
                        + (rise != 0 ? " TO " + h.end.getY() : "")
                        + "   "
                        + (h.deadEnd ? "DEAD END" : "OPENS UP"),
                     -870805
                  );
               }
            }
         }

         for (CaveAnalyzer.Hit hx : this.hits) {
            if (!hx.room
               && !hx.path()
               && shown.contains(hx)
               && hx.pos.getY() < 0
               && mc.world != null
               && mc.world.getChunkManager().getWorldChunk(hx.pos.getX() >> 4, hx.pos.getZ() >> 4, false) != null) {
               double centerX = hx.heading.getAxis() == Axis.X ? hx.pos.getX() + hx.length / 2.0 : hx.pos.getX() + 0.5;
               double centerZ = hx.heading.getAxis() == Axis.Z ? hx.pos.getZ() + hx.length / 2.0 : hx.pos.getZ() + 0.5;
               if (Projector.project(centerX, hx.pos.getY() + 2.5, centerZ, this.screen)) {
                  long dist = Math.round(Math.sqrt(mc.player.squaredDistanceTo(centerX, hx.pos.getY() + 1.5, centerZ)));
                  card(
                     g,
                     (int)this.screen[0],
                     (int)this.screen[1],
                     String.valueOf(hx.length),
                     Math.min(1.0F, hx.length / 64.0F),
                     "DRILL TUNNEL",
                     dist
                        + "M   "
                        + hx.length
                        + " M LONG   HEADING "
                        + hx.heading.getId().substring(0, 1).toUpperCase(Locale.ROOT)
                        + "   Y "
                        + hx.pos.getY()
                        + "   "
                        + (hx.deadEnd ? "DEAD END" : "OPENS UP"),
                     -870805
                  );
               }
            }
         }

         for (CaveAnalyzer.Hit hxx : this.hits) {
            if (hxx.room
               && hxx.pos.getY() < 0
               && mc.world != null
               && mc.world.getChunkManager().getWorldChunk(hxx.pos.getX() >> 4, hxx.pos.getZ() >> 4, false) != null) {
               double centerX = hxx.room ? hxx.pos.getX() + 2 : (hxx.heading.getAxis() == Axis.X ? hxx.pos.getX() + hxx.length / 2.0 : hxx.pos.getX() + 0.5);
               double centerZ = hxx.room ? hxx.pos.getZ() + 2 : (hxx.heading.getAxis() == Axis.Z ? hxx.pos.getZ() + hxx.length / 2.0 : hxx.pos.getZ() + 0.5);
               if (Projector.project(centerX, hxx.pos.getY() + 2.5, centerZ, this.screen)) {
                  String text = hxx.room
                     ? "Possible room / flat floor and ceiling"
                     : "Drill tunnel "
                        + hxx.length
                        + " long "
                        + Math.round(Math.sqrt(mc.player.squaredDistanceTo(centerX, hxx.pos.getY() + 1.5, centerZ)))
                        + "m Heading "
                        + hxx.heading.getId().substring(0, 1).toUpperCase(Locale.ROOT)
                        + " Y "
                        + hxx.pos.getY()
                        + (hxx.deadEnd ? " dead end" : "");
                  Look.tagClamped(g, mc.textRenderer, text, (int)this.screen[0], (int)this.screen[1], 0xFF000000 | this.color.rgb());
               }
            }
         }
      }
   }

   private record CaveCard(double x, double y, double z, int sx, int sy, int sz, int cells, double dist) {
   }

   private record Hit(BlockPos pos, int length, Direction heading, boolean deadEnd, boolean room, int stepX, int stepZ, BlockPos end) {
      Hit(BlockPos pos, int length, Direction heading, boolean deadEnd, boolean room) {
         this(pos, length, heading, deadEnd, room, 0, 0, pos);
      }

      boolean path() {
         return this.stepX != 0 || this.stepZ != 0;
      }

      String dir() {
         return (this.stepZ < 0 ? "N" : (this.stepZ > 0 ? "S" : "")) + (this.stepX > 0 ? "E" : (this.stepX < 0 ? "W" : ""));
      }
   }
}
