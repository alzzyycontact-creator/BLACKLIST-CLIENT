package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.basefinding.Finds;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;




import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;
import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class GeodeEsp extends BaseModule {
   private static final int MAX_BLOCKS = 40000;
   private static final int CHUNKS_PER_TICK = 6;
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 6.0, 1.0, 10.0, 1.0));
   private final BaseSetting.Num minGrown = this.setting(new BaseSetting.Num("Min grown clusters", 8.0, 1.0, 60.0, 1.0));
   private final BaseSetting.Bool wholeBox = this.setting(new BaseSetting.Bool("Box whole geode", true));
   private final BaseSetting.Num padding = this.setting(new BaseSetting.Num("Shell padding", 2.0, 0.0, 4.0, 1.0));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.76F).wheel());
   private final BaseSetting.Num thickness = this.setting(new BaseSetting.Num("Thickness", 2.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Bool glow = this.setting(new BaseSetting.Bool("Glow", true));
   private final BaseSetting.Bool fill = this.setting(new BaseSetting.Bool("Fill", true));
   private final BaseSetting.Num fillOpacity = this.setting(new BaseSetting.Num("Fill opacity", 40.0, 10.0, 200.0, 10.0));
   private final BaseSetting.Bool crystals = this.setting(new BaseSetting.Bool("Outline grown crystals", true));
   private final BaseSetting.Bool tracers = this.setting(new BaseSetting.Bool("Tracers", true));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Num maxGeodes = this.setting(new BaseSetting.Num("Max geodes", 10.0, 1.0, 40.0, 1.0));
   private final List<long[]> queue = new ArrayList<>();
   private int queuePos;
   private int timer = 1000;
   private boolean dirty = true;
   private Set<Long> building = new HashSet<>();
   private final List<BlockPos> buildClusters = new ArrayList<>();
   private final List<BlockPos> buildBuds = new ArrayList<>();
   private final List<BlockPos> buildBudding = new ArrayList<>();
   private volatile List<GeodeEsp.Geode> geodes = List.of();
   private final double[] pt = new double[2];
   private World scanWorld;
   private WorldChunk activeChunk;
   private int sectionCursor;

   public GeodeEsp() {
      super("Geode ESP bf", "Draws geodes found in the loaded chunks", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.dirty = true;
   }

   @Override
   public void onDisable() {
      Finds.set("Geode", List.of());
      this.geodes = List.of();
      this.queue.clear();
      this.queuePos = 0;
   }

   private static boolean isGeodeBlock(Block b) {
      return b == Blocks.AMETHYST_BLOCK
         || b == Blocks.BUDDING_AMETHYST
         || b == Blocks.AMETHYST_CLUSTER
         || b == Blocks.LARGE_AMETHYST_BUD
         || b == Blocks.MEDIUM_AMETHYST_BUD
         || b == Blocks.SMALL_AMETHYST_BUD;
   }

   @Override
   public void onTick() {
      if (this.scanWorld != mc.world) {
         this.scanWorld = mc.world;
         this.onDisable();
         this.activeChunk = null;
         this.dirty = true;
      }

      if (mc.world != null && getMc().player != null) {
         if (this.dirty) {
            this.activeChunk = null;
            this.queue.clear();
            this.queuePos = 0;
            this.timer = 1000;
            this.dirty = false;
         }

         if (this.queuePos >= this.queue.size()) {
            if (++this.timer < 40) {
               return;
            }

            this.timer = 0;
            this.beginPass();
            if (this.queue.isEmpty()) {
               return;
            }
         }

         for (int n = 0; n < 6 && this.queuePos < this.queue.size() && !ScanBudget.exhausted(); n++) {
            long[] c = this.queue.get(this.queuePos);
            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk((int)c[0], (int)c[1], false);
            if (chunk != null && !this.scanChunk(chunk)) {
               break;
            }

            this.queuePos++;
            if (this.building.size() >= 40000) {
               this.queuePos = this.queue.size();
               break;
            }
         }

         if (this.queuePos >= this.queue.size()) {
            this.finishPass();
         }
      }
   }

   private void beginPass() {
      this.queue.clear();
      this.queuePos = 0;
      this.building = new HashSet<>();
      this.buildClusters.clear();
      this.buildBuds.clear();
      this.buildBudding.clear();
      ChunkPos cp = getMc().player.getChunkPos();
      int rad = this.range.intValue();

      for (int dx = -rad; dx <= rad; dx++) {
         for (int dz = -rad; dz <= rad; dz++) {
            this.queue.add(new long[]{cp.x + dx, cp.z + dz});
         }
      }

      this.queue
         .sort(
            (a, b) -> Long.compare((a[0] - cp.x) * (a[0] - cp.x) + (a[1] - cp.z) * (a[1] - cp.z), (b[0] - cp.x) * (b[0] - cp.x) + (b[1] - cp.z) * (b[1] - cp.z))
         );
   }

   private boolean scanChunk(WorldChunk chunk) {
      if (this.activeChunk != chunk) {
         this.activeChunk = chunk;
         this.sectionCursor = 0;
      }

      ChunkSection[] sections = chunk.getSectionArray();

      while (this.sectionCursor < sections.length) {
         if (ScanBudget.exhausted()) {
            return false;
         }

         int i = this.sectionCursor++;
         ChunkSection sec = sections[i];
         if (sec != null && !sec.isEmpty() && sec.hasAny(s -> isGeodeBlock(s.getBlock()))) {
            int baseY = chunk.getBottomSectionCoord() + i << 4;
            int baseX = chunk.getPos().getStartX();
            int baseZ = chunk.getPos().getStartZ();

            for (int x = 0; x < 16; x++) {
               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     Block b = sec.getBlockState(x, y, z).getBlock();
                     if (isGeodeBlock(b)) {
                        BlockPos p = new BlockPos(baseX + x, baseY + y, baseZ + z);
                        if (this.building.size() >= 40000) {
                           this.activeChunk = null;
                           return true;
                        }

                        this.building.add(p.asLong());
                        if (b == Blocks.AMETHYST_CLUSTER) {
                           this.buildClusters.add(p);
                        } else if (b == Blocks.BUDDING_AMETHYST) {
                           this.buildBudding.add(p);
                        } else if (b != Blocks.AMETHYST_BLOCK) {
                           this.buildBuds.add(p);
                        }
                     }
                  }
               }
            }
         }
      }

      this.activeChunk = null;
      return true;
   }

   private void finishPass() {
      Set<Long> all = this.building;
      Set<Long> grown = new HashSet<>();
      Set<Long> budding = new HashSet<>();
      Set<Long> buds = new HashSet<>();

      for (BlockPos p : this.buildClusters) {
         grown.add(p.asLong());
      }

      for (BlockPos p : this.buildBudding) {
         budding.add(p.asLong());
      }

      for (BlockPos p : this.buildBuds) {
         buds.add(p.asLong());
      }

      Set<Long> seen = new HashSet<>();
      List<GeodeEsp.Geode> out = new ArrayList<>();
      int pad = this.padding.intValue();

      for (long start : all) {
         if (seen.add(start)) {
            ArrayDeque<BlockPos> q = new ArrayDeque<>();
            BlockPos s0 = BlockPos.fromLong(start);
            q.add(s0);
            int x1 = s0.getX();
            int y1 = s0.getY();
            int z1 = s0.getZ();
            int x2 = x1;
            int y2 = y1;
            int z2 = z1;
            int n = 0;
            int g = 0;
            int bu = 0;
            int bd = 0;
            List<BlockPos> cl = new ArrayList<>();

            while (!q.isEmpty()) {
               BlockPos c = q.poll();
               n++;
               long ck = c.asLong();
               if (grown.contains(ck)) {
                  g++;
                  cl.add(c);
               } else if (budding.contains(ck)) {
                  bd++;
               } else if (buds.contains(ck)) {
                  bu++;
               }

               x1 = Math.min(x1, c.getX());
               x2 = Math.max(x2, c.getX());
               y1 = Math.min(y1, c.getY());
               y2 = Math.max(y2, c.getY());
               z1 = Math.min(z1, c.getZ());
               z2 = Math.max(z2, c.getZ());

               for (int dx = -2; dx <= 2; dx++) {
                  for (int dy = -2; dy <= 2; dy++) {
                     for (int dz = -2; dz <= 2; dz++) {
                        if (dx != 0 || dy != 0 || dz != 0) {
                           BlockPos nb = c.add(dx, dy, dz);
                           long k = nb.asLong();
                           if (all.contains(k) && seen.add(k)) {
                              q.add(nb);
                           }
                        }
                     }
                  }
               }
            }

            if (g >= this.minGrown.intValue()) {
               out.add(new GeodeEsp.Geode(x1 - pad, y1 - pad, z1 - pad, x2 + pad, y2 + pad, z2 + pad, g, bu, bd, cl));
            }
         }
      }

      Vec3d p = new Vec3d(getMc().player.getX(), getMc().player.getY(), getMc().player.getZ());
      out.sort((a, b) -> Double.compare(d2(a, p), d2(b, p)));
      this.geodes = out;
      List<Finds.Find> pub = new ArrayList<>();

      for (GeodeEsp.Geode g : out) {
         pub.add(new Finds.Find("Geode", "Old geode, " + g.grown() + " grown clusters", (int)g.cx(), (int)g.cy(), (int)g.cz(), g.grown()));
      }

      Finds.set("Geode", pub);
      this.building = new HashSet<>();
   }

   private static double d2(GeodeEsp.Geode g, Vec3d p) {
      double dx = g.cx() - p.x;
      double dy = g.cy() - p.y;
      double dz = g.cz() - p.z;
      return dx * dx + dy * dy + dz * dz;
   }

   @Override
   public void onWorld() {
      List<GeodeEsp.Geode> list = this.geodes;
      if (!list.isEmpty()) {
         int rgb = this.color.rgb();
         int line = 0xFF000000 | rgb;
         int shade = this.fill.value() ? this.fillOpacity.intValue() << 24 | rgb : 0;
         int t = this.thickness.intValue();
         int drawn = 0;
         int limit = this.maxGeodes.intValue();
         double maxD = this.range.value() * 16.0 + 24.0;
         double max2 = maxD * maxD;
         Vec3d c = Projector.camPos;

         for (GeodeEsp.Geode g : list) {
            if (drawn >= limit) {
               break;
            }

            double dx = g.cx() - c.x;
            double dy = g.cy() - c.y;
            double dz = g.cz() - c.z;
            if (!(dx * dx + dy * dy + dz * dz > max2)) {
               drawn++;
               if (this.wholeBox.value()) {
                  WorldGfx.box(g.x1(), g.y1(), g.z1(), g.x2() + 1, g.y2() + 1, g.z2() + 1, line, shade, t, this.glow.value());
               }

               if (this.crystals.value()) {
                  for (BlockPos p : g.clusters()) {
                     WorldGfx.box(
                        p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, line, shade, t, this.glow.value() && !this.wholeBox.value()
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      List<GeodeEsp.Geode> list = this.geodes;
      if (!list.isEmpty() && (this.tracers.value() || this.labels.value())) {
         int rgb = this.color.rgb();
         int line = 0xFF000000 | rgb;
         Vec3d c = Projector.camPos;
         int drawn = 0;
         int limit = this.maxGeodes.intValue();
         double maxD = this.range.value() * 16.0 + 24.0;
         double max2 = maxD * maxD;

         for (GeodeEsp.Geode ge : list) {
            if (drawn >= limit) {
               break;
            }

            double dx = ge.cx() - c.x;
            double dy = ge.cy() - c.y;
            double dz = ge.cz() - c.z;
            double d2 = dx * dx + dy * dy + dz * dz;
            if (!(d2 > max2)) {
               drawn++;
               if (this.tracers.value()) {
                  Projector.projectOrPoint(ge.cx(), ge.cy(), ge.cz(), this.pt);
                  Gfx.line(g, Projector.width() / 2.0, Projector.height() / 2.0, this.pt[0], this.pt[1], 1, Look.withAlpha(line, 180));
               }

               if (this.labels.value() && Projector.project(ge.cx(), ge.y1() + 1.8, ge.cz(), this.pt)) {
                  String text = "Old geode  " + Math.round(Math.sqrt(d2)) + "m  " + ge.grown() + " grown";
                  Look.tag(g, mc.textRenderer, text, (int)this.pt[0], (int)this.pt[1] - 7, line);
               }
            }
         }
      }
   }

   private record Geode(int x1, int y1, int z1, int x2, int y2, int z2, int grown, int buds, int budding, List<BlockPos> clusters) {
      double cx() {
         return (this.x1 + this.x2 + 1) / 2.0;
      }

      double cy() {
         return (this.y1 + this.y2 + 1) / 2.0;
      }

      double cz() {
         return (this.z1 + this.z2 + 1) / 2.0;
      }
   }
}
