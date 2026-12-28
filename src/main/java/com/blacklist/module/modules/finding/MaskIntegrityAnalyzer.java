package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.HudBox;
import com.blacklist.basefinding.Notifications;
import com.blacklist.basefinding.Look;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.BaseSetting;



import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public final class MaskIntegrityAnalyzer extends BaseModule implements HudElement {
   private static MaskIntegrityAnalyzer instance;
   private final BaseSetting.Num maxY = this.setting(new BaseSetting.Num("Max Y", 40.0, -64.0, 320.0, 1.0));
   private final BaseSetting.Num ignoreNear = this.setting(new BaseSetting.Num("Ignore near me", 24.0, 0.0, 96.0, 4.0));
   private final BaseSetting.Num minPercent = this.setting(new BaseSetting.Num("Min %", 40.0, 10.0, 95.0, 5.0));
   private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
   private final BaseSetting.Bool boxes = this.setting(new BaseSetting.Bool("Hidden storage boxes", true));
   private final BaseSetting.Bool chunkMarks = this.setting(new BaseSetting.Bool("Chunk highlight", true));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Bool map = this.setting(new BaseSetting.Bool("Chunk map", true));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.08F).wheel());
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 270.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num scale = this.setting(new BaseSetting.Num("HUD Scale", 1.0, 0.5, 2.0, 0.05));
   private final Map<Long, MaskIntegrityAnalyzer.Chunk> chunks = new HashMap<>();
   private final Map<Long, Long> recent = new LinkedHashMap<>();
   private final double[] screen = new double[2];
   private Object world;
   private final Set<Long> scanned = new HashSet<>();
   private static final int W = 270;
   private static final int H = 87;

   public MaskIntegrityAnalyzer() {
      super("Mask Integrity Analyzer", "Checks whether a base mask has been broken", Category.RENDER);
      instance = this;
      this.setting(new BaseSetting.Button("Clear", this::clear));
   }

   private void clear() {
      this.chunks.clear();
      this.recent.clear();
      this.scanned.clear();
   }

   @Override
   public void onDisable() {
      this.clear();
      this.world = null;
   }

   @Override
   public void onTick() {
      this.ensureWorld();
   }

   private void ensureWorld() {
      if (this.world != mc.world) {
         this.clear();
         this.world = mc.world;
      }
   }

   private static MaskIntegrityAnalyzer active() {
      return instance != null && instance.isEnabled() && mc.isOnThread() && mc.world != null && getMc().player != null ? instance : null;
   }

   public static boolean observing() {
      return active() != null;
   }

   public static void chunk(int x, int z) {
      MaskIntegrityAnalyzer a = active();
      if (a != null) {
         a.ensureWorld();
         if (a.scanned.size() > 20000) {
            a.scanned.clear();
         }

         a.scanned.add(ChunkPos.toLong(x, z));
      }
   }

   public static void unload(int x, int z) {
      MaskIntegrityAnalyzer a = active();
      if (a != null) {
         long key = ChunkPos.toLong(x, z);
         MaskIntegrityAnalyzer.Chunk c = a.chunks.get(key);
         if (c != null && c.percent == 0 && c.hidden.isEmpty()) {
            a.chunks.remove(key);
         }
      }
   }

   public static void update(BlockPos pos, BlockState state) {
      MaskIntegrityAnalyzer a = active();
      if (a != null) {
         a.ensureWorld();
         if (pos.getY() <= a.maxY.intValue() && !natural(state)) {
            double near = a.ignoreNear.value();
            if (!(getMc().player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < near * near)) {
               long fp = pos.asLong() ^ (long)Block.getRawIdFromState(state) << 40;
               if (!a.seenRecently(fp)) {
                  MaskIntegrityAnalyzer.Chunk c = a.chunkAt(pos);
                  c.activity = Math.min(500, c.activity + 1);
                  c.sumY = c.sumY + pos.getY();
                  c.ySamples++;
                  a.rescore(ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4), c);
               }
            }
         }
      }
   }

   public static void metadata(BlockPos pos, BlockEntityType<?> type) {
      MaskIntegrityAnalyzer a = active();
      if (a != null && type != null && storage(type)) {
         a.ensureWorld();
         if (pos.getY() <= a.maxY.intValue()) {
            WorldChunk lc = mc.world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4, false);
            if (lc != null) {
               MaskIntegrityAnalyzer.Chunk c = a.chunkAt(pos);
               boolean added = c.storage.add(pos.asLong());
               BlockState shown = lc.getBlockState(pos);
               if (!type.supports(shown) && (shown.isOpaqueFullCube() || shown.isAir()) && c.hidden.add(pos.asLong())) {
                  added = true;
               }

               if (added) {
                  c.sumY = c.sumY + pos.getY();
                  c.ySamples++;
                  a.rescore(ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4), c);
               }
            }
         }
      }
   }

   private boolean seenRecently(long fp) {
      long now = System.currentTimeMillis();
      Long prev = this.recent.get(fp);
      if (prev != null && now - prev < 1500L) {
         return true;
      } else {
         this.recent.remove(fp);
         this.recent.put(fp, now);

         while (this.recent.size() > 4096) {
            this.recent.remove(this.recent.keySet().iterator().next());
         }

         return false;
      }
   }

   private MaskIntegrityAnalyzer.Chunk chunkAt(BlockPos pos) {
      long key = ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4);
      MaskIntegrityAnalyzer.Chunk c = this.chunks.get(key);
      if (c == null) {
         if (this.chunks.size() > 2048) {
            this.chunks.values().removeIf(v -> v.percent == 0 && v.hidden.isEmpty());
         }

         this.chunks.put(key, c = new MaskIntegrityAnalyzer.Chunk());
      }

      return c;
   }

   private static boolean natural(BlockState s) {
      if (!s.getFluidState().isEmpty()) {
         return true;
      } else {
         Block b = s.getBlock();
         return s.isIn(BlockTags.LEAVES)
            || s.isIn(BlockTags.SNOW)
            || s.isIn(BlockTags.ICE)
            || s.isIn(BlockTags.FIRE)
            || b instanceof PlantBlock
            || b instanceof CropBlock
            || b instanceof FireBlock;
      }
   }

   private static boolean storage(BlockEntityType<?> t) {
      return t == BlockEntityType.CHEST
         || t == BlockEntityType.TRAPPED_CHEST
         || t == BlockEntityType.BARREL
         || t == BlockEntityType.SHULKER_BOX
         || t == BlockEntityType.ENDER_CHEST
         || t == BlockEntityType.HOPPER
         || t == BlockEntityType.FURNACE
         || t == BlockEntityType.BLAST_FURNACE
         || t == BlockEntityType.SMOKER
         || t == BlockEntityType.DISPENSER
         || t == BlockEntityType.DROPPER
         || t == BlockEntityType.CRAFTER;
   }

   private void rescore(long key, MaskIntegrityAnalyzer.Chunk c) {
      double hidden = 1.0 - Math.pow(0.45, c.hidden.size());
      double store = 1.0 - Math.pow(0.86, Math.min(30, c.storage.size()));
      double act = 1.0 - Math.pow(0.95, Math.min(200, c.activity));
      double p = 1.0 - (1.0 - hidden) * (1.0 - store * 0.8) * (1.0 - act * 0.6);
      c.percent = (int)Math.round(Math.min(0.99, p) * 100.0);
      if (!c.announced && c.percent >= this.minPercent.intValue()) {
         c.announced = true;
         if (this.notify.value()) {
            ChunkPos cp = new ChunkPos(key);
            Notifications.info(
               "Possible base " + c.percent + "%", cp.getStartX() + 8 + ", " + c.markerY() + ", " + (cp.getStartZ() + 8) + "  " + reason(c), true
            );
         }
      }
   }

   private static String reason(MaskIntegrityAnalyzer.Chunk c) {
      List<String> parts = new ArrayList<>();
      if (!c.hidden.isEmpty()) {
         parts.add(c.hidden.size() + " hidden storage");
      }

      if (!c.storage.isEmpty()) {
         parts.add(c.storage.size() + " storage");
      }

      if (c.activity > 0) {
         parts.add(c.activity + " changes");
      }

      return String.join(", ", parts);
   }

   private List<Entry<Long, MaskIntegrityAnalyzer.Chunk>> suspects() {
      int min = this.minPercent.intValue();
      List<Entry<Long, MaskIntegrityAnalyzer.Chunk>> out = new ArrayList<>();

      for (Entry<Long, MaskIntegrityAnalyzer.Chunk> e : this.chunks.entrySet()) {
         if (e.getValue().percent >= min) {
            out.add(e);
         }
      }

      out.sort((a, b) -> Integer.compare(b.getValue().percent, a.getValue().percent));
      return out;
   }

   @Override
   public void onWorld() {
      if (getMc().player != null) {
         int rgb = this.color.rgb();

         for (Entry<Long, MaskIntegrityAnalyzer.Chunk> e : this.chunks.entrySet()) {
            MaskIntegrityAnalyzer.Chunk c = e.getValue();
            if (this.boxes.value()) {
               for (long l : c.hidden) {
                  BlockPos p = BlockPos.fromLong(l);
                  WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, 0xFF000000 | rgb, 1342177280 | rgb, 2, true);
               }
            }

            if (this.chunkMarks.value() && c.percent >= this.minPercent.intValue()) {
               ChunkPos cp = new ChunkPos(e.getKey());
               double yy = c.markerY() + 0.05;
               int a = 60 + c.percent * 2;
               WorldGfx.square(cp.getStartX(), cp.getStartZ(), cp.getStartX() + 16, cp.getStartZ() + 16, yy, Math.min(255, a) << 24 | rgb, 805306368 | rgb, 2);
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (getMc().player != null && !mc.options.hudHidden) {
         List<Entry<Long, MaskIntegrityAnalyzer.Chunk>> list = this.suspects();
         if (this.labels.value()) {
            List<int[]> drawn = new ArrayList<>();

            for (Entry<Long, MaskIntegrityAnalyzer.Chunk> e : list) {
               if (drawn.size() >= 4) {
                  break;
               }

               ChunkPos cp = new ChunkPos(e.getKey());
               MaskIntegrityAnalyzer.Chunk c = e.getValue();
               if (Projector.project(cp.getStartX() + 8, c.markerY() + 1.5, cp.getStartZ() + 8, this.screen)) {
                  int sx = (int)this.screen[0];
                  int sy = (int)this.screen[1];
                  if (sx >= 0 && sy >= 0 && sx <= Projector.width() && sy <= Projector.height()) {
                     double d = Math.sqrt(getMc().player.squaredDistanceTo(cp.getStartX() + 8, c.markerY(), cp.getStartZ() + 8));
                     String text = c.percent + "%  " + Math.round(d) + "m";
                     int w = Look.tagWidth(text);
                     boolean overlaps = false;

                     for (int[] r : drawn) {
                        if (Math.abs(r[0] - sx) < (r[2] + w) / 2 + 4 && Math.abs(r[1] - sy) < 16) {
                           overlaps = true;
                           break;
                        }
                     }

                     if (!overlaps) {
                        Look.tag(g, mc.textRenderer, text, sx, sy, 0xFF000000 | this.color.rgb());
                        drawn.add(new int[]{sx, sy, w});
                     }
                  }
               }
            }
         }

         int sx = this.drawX();
         int sy = this.drawY();
         g.getMatrices().pushMatrix();
         g.getMatrices().translate(sx, sy);
         g.getMatrices().scale((float)this.scale.value(), (float)this.scale.value());

         try {
            this.panel(g, list, 0, 0, 270, 87);
         } finally {
            g.getMatrices().popMatrix();
         }
      }
   }

   private static String compass(double dx, double dz) {
      String[] d = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
      double a = Math.toDegrees(Math.atan2(-dx, dz));
      return d[Math.floorMod(Math.round(a / 45.0), 8)];
   }

   private void panel(DrawContext g, List<Entry<Long, MaskIntegrityAnalyzer.Chunk>> list, int px, int py, int w, int h) {
      HudBox.frame(g, px, py, w, h, "Mask Integrity", list.size() + (list.size() == 1 ? " base" : " bases"));
      String spin = new String[]{"   ", ".  ", ".. ", "..."}[(int)(System.currentTimeMillis() / 350L % 4L)];
      String lead = "";
      if (!list.isEmpty()) {
         ChunkPos cp = new ChunkPos(list.get(0).getKey());
         double dx = cp.getStartX() + 8 - getMc().player.getX();
         double dz = cp.getStartZ() + 8 - getMc().player.getZ();
         lead = "  ·  best " + Math.round(Math.sqrt(dx * dx + dz * dz)) + "m " + compass(dx, dz);
      }

      HudBox.row(g, px, py, 0, "Searching" + spin, -11870592, this.scanned.size() + " chunks" + lead, -920584);
      int textX = px;
      if (this.map.value()) {
         ChunkPos center = getMc().player.getChunkPos();
         int min = this.minPercent.intValue();

         for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
               MaskIntegrityAnalyzer.Chunk c = this.chunks.get(ChunkPos.toLong(center.x + dx, center.z + dz));
               int col = c != null && c.percent != 0 ? (c.percent >= min ? -43928 : (c.percent >= min / 2 ? -14249 : -10580874)) : -13750984;
               int xx = px + 8 + (dx + 2) * 9;
               int yy = py + 22 + 12 + 2 + (dz + 2) * 9;
               g.fill(xx, yy, xx + 8, yy + 8, col);
               if (dx == 0 && dz == 0) {
                  g.fill(xx + 3, yy + 3, xx + 5, yy + 5, -1);
               }
            }
         }

         textX = px + 50;
      }

      int row = 0;

      for (Entry<Long, MaskIntegrityAnalyzer.Chunk> e : list) {
         if (row >= 4) {
            break;
         }

         ChunkPos cp = new ChunkPos(e.getKey());
         MaskIntegrityAnalyzer.Chunk c = e.getValue();
         g.drawText(mc.textRenderer, c.percent + "%", textX + 8, py + 22 + 12 + 2 + row * 12, c.percent >= 75 ? -43928 : -14249, false);
         double ddx = cp.getStartX() + 8 - getMc().player.getX();
         double ddz = cp.getStartZ() + 8 - getMc().player.getZ();
         String where = cp.getStartX() + 8 + ", " + (cp.getStartZ() + 8) + "  " + Math.round(Math.sqrt(ddx * ddx + ddz * ddz)) + "m " + compass(ddx, ddz);
         g.drawText(mc.textRenderer, where, textX + 8 + 28, py + 22 + 12 + 2 + row * 12, -920584, false);
         row++;
      }

      if (list.isEmpty()) {
         g.drawText(mc.textRenderer, "No base yet, keep moving", textX + 8, py + 22 + 12 + 2, -7432797, false);
      }
   }

   @Override
   public BaseSetting.Num hudX() {
      return this.x;
   }

   @Override
   public BaseSetting.Num hudY() {
      return this.y;
   }

   @Override
   public BaseSetting.Num hudScale() {
      return this.scale;
   }

   @Override
   public boolean selfScaled() {
      return true;
   }

   @Override
   public int hudW() {
      return (int)Math.round(270.0 * this.scale.value());
   }

   @Override
   public int hudH() {
      return (int)Math.round(87.0 * this.scale.value());
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   private static final class Chunk {
      final Set<Long> hidden = new HashSet<>();
      final Set<Long> storage = new HashSet<>();
      int activity;
      long sumY;
      int ySamples;
      boolean announced;
      int percent;

      int markerY() {
         return this.ySamples == 0 ? 0 : (int)(this.sumY / this.ySamples);
      }
   }
}
