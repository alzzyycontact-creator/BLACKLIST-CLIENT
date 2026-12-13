package com.blacklist.module.modules.finding;



import com.blacklist.basefinding.CommandManager;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.basefinding.Finds;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;




import com.blacklist.basefinding.Projector;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.ChunkPos;

public class TrailTracker extends BaseModule {
   private final BaseSetting.Num minChunks = this.setting(new BaseSetting.Num("Min chunks in trail", 8.0, 4.0, 60.0, 1.0));
   private final BaseSetting.Num minLength = this.setting(new BaseSetting.Num("Min length (chunks)", 8.0, 4.0, 80.0, 1.0));
   private final BaseSetting.Num shape = this.setting(new BaseSetting.Num("Thinness (length / width)", 2.5, 1.5, 8.0, 0.5));
   private final BaseSetting.Num gap = this.setting(new BaseSetting.Num("Gap allowed (chunks)", 2.0, 1.0, 4.0, 1.0));
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Max range (chunks)", 80.0, 20.0, 300.0, 10.0));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.12F).wheel());
   private final BaseSetting.Num thickness = this.setting(new BaseSetting.Num("Thickness", 2.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Bool followHeight = this.setting(new BaseSetting.Bool("Draw at my height", true));
   private final BaseSetting.Num maxTrails = this.setting(new BaseSetting.Num("Max trails", 6.0, 1.0, 20.0, 1.0));
   private volatile List<TrailTracker.Trail> trails = List.of();
   private int timer = 1000;
   private final double[] a = new double[4];

   public TrailTracker() {
      super("Trail Tracker bf", "Draws the path a player has walked", Category.RENDER);
      this.setting(new BaseSetting.Button("Baritone: trail head", this::gotoHead));
   }

   @Override
   public void onEnable() {
      this.timer = 1000;
   }

   @Override
   public void onDisable() {
      this.trails = List.of();
      Finds.set("Trail", List.of());
   }

   private void gotoHead() {
      if (getMc().player != null) {
         TrailTracker.Trail best = null;
         double bd = Double.MAX_VALUE;

         for (TrailTracker.Trail t : this.trails) {
            double d = Math.hypot(t.bx() - getMc().player.getX(), t.bz() - getMc().player.getZ());
            if (d < bd) {
               bd = d;
               best = t;
            }
         }

         if (best == null) {
            if (getMc().player != null) {
               CommandManager.say("No trails found yet (is New Chunks on?)");
            }
         } else {
            // The original handed the walk to a pathfinder the client does not ship. A
            // plain command is what the player would type anyway, and it stays in their
            // history so the destination is not lost.
            CommandManager.say("/tp " + (int) best.bx() + " " + (int) best.bz());
         }
      }
   }

   @Override
   public void onTick() {
      if (mc.world != null && getMc().player != null) {
         if (++this.timer >= 60) {
            this.timer = 0;
            NewChunks nc = NewChunks.get();
            if (nc != null && nc.isEnabled()) {
               ChunkPos pc = getMc().player.getChunkPos();
               int rad = this.range.intValue();
               Set<Long> pool = new HashSet<>();

               for (long c : new ArrayList<>(nc.chunkSet())) {
                  if (Math.abs(ChunkPos.getPackedX(c) - pc.x) <= rad && Math.abs(ChunkPos.getPackedZ(c) - pc.z) <= rad) {
                     pool.add(c);
                  }

                  if (pool.size() >= 6000) {
                     break;
                  }
               }

               // Our new-chunks record keeps positions but not the time each was found, so
               // trails are ordered by walk rather than by age.
               Map<Long, Long> times = new HashMap<>();
               List<TrailTracker.Trail> out = new ArrayList<>();
               Set<Long> seen = new HashSet<>();
               int g = this.gap.intValue();

               for (long start : pool) {
                  if (seen.add(start)) {
                     List<Long> comp = new ArrayList<>();
                     ArrayDeque<Long> q = new ArrayDeque<>();
                     q.add(start);

                     while (!q.isEmpty()) {
                        long c = q.poll();
                        comp.add(c);
                        int cx = ChunkPos.getPackedX(c);
                        int cz = ChunkPos.getPackedZ(c);

                        for (int dx = -g; dx <= g; dx++) {
                           for (int dz = -g; dz <= g; dz++) {
                              if (dx != 0 || dz != 0) {
                                 long k = ChunkPos.toLong(cx + dx, cz + dz);
                                 if (pool.contains(k) && seen.add(k)) {
                                    q.add(k);
                                 }
                              }
                           }
                        }
                     }

                     if (comp.size() >= this.minChunks.intValue()) {
                        TrailTracker.Trail t = this.fit(comp, times);
                        if (t != null) {
                           out.add(t);
                        }
                     }
                  }
               }

               out.sort((x, y) -> Integer.compare(y.chunksLong(), x.chunksLong()));
               if (out.size() > this.maxTrails.intValue()) {
                  out = new ArrayList<>(out.subList(0, this.maxTrails.intValue()));
               }

               this.trails = out;
               List<Finds.Find> pub = new ArrayList<>();

               for (TrailTracker.Trail t : out) {
                  pub.add(
                     new Finds.Find(
                        "Trail",
                        "Trail head, " + t.chunksLong() + " chunks long" + (t.timed() ? "" : " (direction guessed)"),
                        (int)t.bx(),
                        (int)getMc().player.getY(),
                        (int)t.bz(),
                        t.chunksLong()
                     )
                  );
               }

               Finds.set("Trail", pub);
            } else {
               this.trails = List.of();
               Finds.set("Trail", List.of());
            }
         }
      }
   }

   private TrailTracker.Trail fit(List<Long> comp, Map<Long, Long> times) {
      int n = comp.size();
      double mx = 0.0;
      double mz = 0.0;

      for (long c : comp) {
         mx += ChunkPos.getPackedX(c);
         mz += ChunkPos.getPackedZ(c);
      }

      mx /= n;
      mz /= n;
      double cxx = 0.0;
      double cxz = 0.0;
      double czz = 0.0;

      for (long c : comp) {
         double dx = ChunkPos.getPackedX(c) - mx;
         double dz = ChunkPos.getPackedZ(c) - mz;
         cxx += dx * dx;
         cxz += dx * dz;
         czz += dz * dz;
      }

      double ang = 0.5 * Math.atan2(2.0 * cxz, cxx - czz);
      double ux = Math.cos(ang);
      double uz = Math.sin(ang);
      double tMin = Double.MAX_VALUE;
      double tMax = -Double.MAX_VALUE;
      double sMin = Double.MAX_VALUE;
      double sMax = -Double.MAX_VALUE;
      double[] ts = new double[n];

      for (int i = 0; i < n; i++) {
         long c = comp.get(i);
         double dx = ChunkPos.getPackedX(c) - mx;
         double dz = ChunkPos.getPackedZ(c) - mz;
         double t = dx * ux + dz * uz;
         double s = -dx * uz + dz * ux;
         ts[i] = t;
         tMin = Math.min(tMin, t);
         tMax = Math.max(tMax, t);
         sMin = Math.min(sMin, s);
         sMax = Math.max(sMax, s);
      }

      double length = tMax - tMin + 1.0;
      double width = sMax - sMin + 1.0;
      if (!(length < this.minLength.intValue()) && !(length / Math.max(1.0, width) < this.shape.value())) {
         double span = tMax - tMin;
         double lowSum = 0.0;
         double highSum = 0.0;
         int lowN = 0;
         int highN = 0;

         for (int i = 0; i < n; i++) {
            Long when = times.get(comp.get(i));
            if (when != null) {
               if (ts[i] <= tMin + span * 0.3) {
                  lowSum += when.longValue();
                  lowN++;
               } else if (ts[i] >= tMax - span * 0.3) {
                  highSum += when.longValue();
                  highN++;
               }
            }
         }

         boolean timed = lowN > 0 && highN > 0 && Math.abs(lowSum / lowN - highSum / highN) > 5000.0;
         double ex1x = (mx + tMin * ux) * 16.0 + 8.0;
         double ex1z = (mz + tMin * uz) * 16.0 + 8.0;
         double ex2x = (mx + tMax * ux) * 16.0 + 8.0;
         double ex2z = (mz + tMax * uz) * 16.0 + 8.0;
         boolean headHigh;
         if (timed) {
            headHigh = highSum / highN > lowSum / lowN;
         } else {
            double d1 = Math.hypot(ex1x - getMc().player.getX(), ex1z - getMc().player.getZ());
            double d2 = Math.hypot(ex2x - getMc().player.getX(), ex2z - getMc().player.getZ());
            headHigh = d2 >= d1;
         }

         return headHigh
            ? new TrailTracker.Trail(ex1x, ex1z, ex2x, ex2z, n, (int)Math.round(length), timed)
            : new TrailTracker.Trail(ex2x, ex2z, ex1x, ex1z, n, (int)Math.round(length), timed);
      } else {
         return null;
      }
   }

   private void line(DrawContext g, double x1, double y, double z1, double x2, double z2, int t, int argb) {
      if (Projector.segment(x1, y, z1, x2, y, z2, this.a)) {
         Gfx.line(g, this.a[0], this.a[1], this.a[2], this.a[3], t, argb);
      }
   }

   @Override
   public void onHud(DrawContext g) {
      List<TrailTracker.Trail> list = this.trails;
      if (!list.isEmpty() && getMc().player != null) {
         int rgb = this.color.rgb();
         int line = Look.withAlpha(rgb, 224);
         int t = this.thickness.intValue();
         double y = this.followHeight.value() ? Math.floor(getMc().player.getY()) + 0.05 : mc.world.getBottomY() + 0.05;
         double[] o = new double[2];

         for (TrailTracker.Trail tr : list) {
            this.line(g, tr.ax(), y, tr.az(), tr.bx(), tr.bz(), t, line);
            double dx = tr.bx() - tr.ax();
            double dz = tr.bz() - tr.az();
            double len = Math.hypot(dx, dz);
            if (len > 1.0) {
               dx /= len;
               dz /= len;
               double back = 18.0;
               double side = 9.0;
               this.line(g, tr.bx(), y, tr.bz(), tr.bx() - dx * back - dz * side, tr.bz() - dz * back + dx * side, t, line);
               this.line(g, tr.bx(), y, tr.bz(), tr.bx() - dx * back + dz * side, tr.bz() - dz * back - dx * side, t, line);
            }

            if (this.labels.value() && Projector.project(tr.bx(), y + 2.0, tr.bz(), o)) {
               double d = Math.hypot(tr.bx() - getMc().player.getX(), tr.bz() - getMc().player.getZ());
               Look.tagClamped(g, mc.textRenderer, "TRAIL HEAD  " + (int)d + "m  " + tr.chunksLong() + " chunks", (int)o[0], (int)o[1] - 7, 0xFF000000 | rgb);
            }
         }
      }
   }

   private record Trail(double ax, double az, double bx, double bz, int count, int chunksLong, boolean timed) {
   }
}
