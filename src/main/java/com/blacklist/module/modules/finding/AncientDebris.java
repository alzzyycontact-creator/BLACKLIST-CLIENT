package com.blacklist.module.modules.finding;


import com.blacklist.basefinding.CommandManager;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.basefinding.Finds;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;




import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;
import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class AncientDebris extends BaseModule {
   private static final int CHUNKS_PER_TICK = 8;
   private static final int MAX_SCAN = 4000;
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 8.0, 1.0, 12.0, 1.0));
   private final BaseSetting.Bool netherOnly = this.setting(new BaseSetting.Bool("Nether only", true));
   private final BaseSetting.Bool rough = this.setting(new BaseSetting.Bool("Rough area", true));
   private final BaseSetting.Num areaSize = this.setting(new BaseSetting.Num("Area size", 8.0, 4.0, 16.0, 1.0));
   private final BaseSetting.Num areaHeight = this.setting(new BaseSetting.Num("Area height", 8.0, 2.0, 64.0, 2.0));
   private final BaseSetting.Num minY = this.setting(new BaseSetting.Num("Min Y", 0.0, -64.0, 128.0, 1.0));
   private final BaseSetting.Num maxY = this.setting(new BaseSetting.Num("Max Y", 127.0, -64.0, 128.0, 1.0));
   private final BaseSetting.Bool exposedOnly = this.setting(new BaseSetting.Bool("Only exposed", false));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.07F).wheel());
   private final BaseSetting.Num thickness = this.setting(new BaseSetting.Num("Thickness", 2.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Bool glow = this.setting(new BaseSetting.Bool("Glow", true));
   private final BaseSetting.Bool fill = this.setting(new BaseSetting.Bool("Fill", true));
   private final BaseSetting.Num fillOpacity = this.setting(new BaseSetting.Num("Fill opacity", 60.0, 10.0, 200.0, 10.0));
   private final BaseSetting.Bool tracers = this.setting(new BaseSetting.Bool("Tracers", true));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Num maxShown = this.setting(new BaseSetting.Num("Max shown", 12.0, 1.0, 100.0, 1.0));
   private final BaseSetting.Bool chatAlert = this.setting(new BaseSetting.Bool("Chat alert", true));
   private final List<long[]> queue = new ArrayList<>();
   private int queuePos;
   private int timer = 1000;
   private boolean dirty = true;
   private List<BlockPos> building = new ArrayList<>();
   private volatile List<BlockPos> found = List.of();
   private volatile List<AncientDebris.Area> areas = List.of();
   private final Set<Long> announced = new HashSet<>();
   private World lastWorld;
   private WorldChunk activeChunk;
   private int sectionCursor;
   private final double[] pt = new double[2];

   public AncientDebris() {
      super("Ancient Debris bf", "Finds ancient debris underground", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.dirty = true;
      this.announced.clear();
   }

   @Override
   public void onDisable() {
      Finds.set("Debris", List.of());
      this.found = List.of();
      this.areas = List.of();
      this.queue.clear();
      this.queuePos = 0;
      this.announced.clear();
   }

   private boolean inDimension() {
      return !this.netherOnly.value() || mc.world.getRegistryKey() == World.NETHER;
   }

   @Override
   public void onTick() {
      if (mc.world != null && getMc().player != null) {
         if (this.lastWorld != mc.world) {
            this.lastWorld = mc.world;
            this.activeChunk = null;
            this.found = List.of();
            this.areas = List.of();
            Finds.set("Debris", List.of());
            this.announced.clear();
            this.dirty = true;
         }

         if (!this.inDimension()) {
            if (!this.found.isEmpty()) {
               this.found = List.of();
               this.areas = List.of();
               Finds.set("Debris", List.of());
            }
         } else {
            if (this.dirty) {
               this.activeChunk = null;
               this.queue.clear();
               this.queuePos = 0;
               this.timer = 1000;
               this.dirty = false;
            }

            if (this.queuePos >= this.queue.size()) {
               if (++this.timer < 30) {
                  return;
               }

               this.timer = 0;
               this.beginPass();
               if (this.queue.isEmpty()) {
                  return;
               }
            }

            for (int n = 0; n < 8 && this.queuePos < this.queue.size() && !ScanBudget.exhausted(); n++) {
               long[] c = this.queue.get(this.queuePos);
               WorldChunk chunk = mc.world.getChunkManager().getWorldChunk((int)c[0], (int)c[1], false);
               if (chunk != null && !this.scanChunk(chunk)) {
                  break;
               }

               this.queuePos++;
               if (this.building.size() >= 4000) {
                  this.queuePos = this.queue.size();
                  break;
               }
            }

            if (this.queuePos >= this.queue.size()) {
               this.finishPass();
            }
         }
      }
   }

   private void beginPass() {
      this.queue.clear();
      this.queuePos = 0;
      this.building = new ArrayList<>();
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

   private static boolean isDebris(BlockState s) {
      return s.getBlock() == Blocks.ANCIENT_DEBRIS;
   }

   private boolean scanChunk(WorldChunk chunk) {
      if (this.activeChunk != chunk) {
         this.activeChunk = chunk;
         this.sectionCursor = 0;
      }

      ChunkSection[] sections = chunk.getSectionArray();
      int lo = Math.min(this.minY.intValue(), this.maxY.intValue());
      int hi = Math.max(this.minY.intValue(), this.maxY.intValue());

      while (this.sectionCursor < sections.length) {
         if (ScanBudget.exhausted()) {
            return false;
         }

         int i = this.sectionCursor++;
         ChunkSection sec = sections[i];
         if (sec != null && !sec.isEmpty() && sec.hasAny(AncientDebris::isDebris)) {
            int baseY = chunk.getBottomSectionCoord() + i << 4;
            if (baseY + 15 >= lo && baseY <= hi) {
               int baseX = chunk.getPos().getStartX();
               int baseZ = chunk.getPos().getStartZ();

               for (int x = 0; x < 16; x++) {
                  for (int y = 0; y < 16; y++) {
                     int wy = baseY + y;
                     if (wy >= lo && wy <= hi) {
                        for (int z = 0; z < 16; z++) {
                           if (isDebris(sec.getBlockState(x, y, z))) {
                              BlockPos p = new BlockPos(baseX + x, wy, baseZ + z);
                              if (!this.exposedOnly.value() || this.exposed(p)) {
                                 this.building.add(p);
                                 if (this.building.size() >= 4000) {
                                    this.activeChunk = null;
                                    return true;
                                 }
                              }
                           }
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

   private boolean exposed(BlockPos p) {
      for (Direction d : Direction.values()) {
         BlockPos n = p.offset(d);
         BlockState s = mc.world.getBlockState(n);
         if (s.isAir() || !s.getFluidState().isEmpty() || s.getCollisionShape(mc.world, n).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private void finishPass() {
      List<BlockPos> out = this.building;
      this.building = new ArrayList<>();
      Vec3d p = new Vec3d(getMc().player.getX(), getMc().player.getY(), getMc().player.getZ());
      out.sort((a, bx) -> Double.compare(d2(a, p), d2(bx, p)));
      this.found = out;
      List<AncientDebris.Area> ar = this.rough.value() ? this.cluster(out) : List.of();
      this.areas = ar;
      List<Finds.Find> pub = new ArrayList<>();
      if (this.rough.value()) {
         for (int i = 0; i < ar.size() && i < 100; i++) {
            AncientDebris.Area a = ar.get(i);
            pub.add(
               new Finds.Find(
                  "Debris",
                  "Debris area, " + a.members().size() + " block" + (a.members().size() == 1 ? "" : "s"),
                  (int)Math.round(a.cx()),
                  (int)Math.round(a.cy()),
                  (int)Math.round(a.cz()),
                  a.members().size()
               )
            );
         }
      } else {
         for (int i = 0; i < out.size() && i < 200; i++) {
            BlockPos b = out.get(i);
            pub.add(new Finds.Find("Debris", "Ancient debris", b.getX(), b.getY(), b.getZ(), 1.0));
         }
      }

      Finds.set("Debris", pub);
      if (this.chatAlert.value()) {
         int fresh = 0;
         BlockPos first = null;
         if (!this.rough.value()) {
            for (BlockPos b : out) {
               if (this.announced.add(b.asLong())) {
                  fresh++;
                  if (first == null) {
                     first = b;
                  }
               }
            }
         } else {
            for (AncientDebris.Area a : ar) {
               boolean isNew = false;

               for (BlockPos bx : a.members()) {
                  if (this.announced.add(bx.asLong())) {
                     isNew = true;
                  }
               }

               if (isNew) {
                  fresh++;
                  if (first == null) {
                     first = BlockPos.ofFloored(a.cx(), a.cy(), a.cz());
                  }
               }
            }
         }

         if (fresh > 0 && first != null) {
            CommandManager.say(
               "Ancient debris: "
                  + fresh
                  + (this.rough.value() ? " new area" + (fresh == 1 ? "" : "s") : " new")
                  + ", nearest "
                  + (this.rough.value() ? "around " : "")
                  + first.getX()
                  + " "
                  + first.getY()
                  + " "
                  + first.getZ()
            );
         }
      }
   }

   private List<AncientDebris.Area> cluster(List<BlockPos> sorted) {
      double hx = this.areaSize.value() / 2.0;
      double hy = this.areaHeight.value() / 2.0;
      int sx = this.areaSize.intValue();
      int sy = this.areaHeight.intValue();
      boolean[] used = new boolean[sorted.size()];
      List<AncientDebris.Area> out = new ArrayList<>();

      for (int i = 0; i < sorted.size(); i++) {
         if (!used[i]) {
            BlockPos seed = sorted.get(i);
            List<BlockPos> members = new ArrayList<>();
            double sumX = 0.0;
            double sumY = 0.0;
            double sumZ = 0.0;

            for (int j = i; j < sorted.size(); j++) {
               if (!used[j]) {
                  BlockPos b = sorted.get(j);
                  if (!(Math.abs(b.getX() - seed.getX()) > hx) && !(Math.abs(b.getZ() - seed.getZ()) > hx) && !(Math.abs(b.getY() - seed.getY()) > hy)) {
                     used[j] = true;
                     members.add(b);
                     sumX += b.getX() + 0.5;
                     sumY += b.getY() + 0.5;
                     sumZ += b.getZ() + 0.5;
                  }
               }
            }

            int n = members.size();
            double cx = sumX / n;
            double cy = sumY / n;
            double cz = sumZ / n;
            int x1 = (int)Math.floor(cx - sx / 2.0);
            int y1 = (int)Math.floor(cy - sy / 2.0);
            int z1 = (int)Math.floor(cz - sx / 2.0);
            out.add(new AncientDebris.Area(x1, y1, z1, x1 + sx, y1 + sy, z1 + sx, cx, cy, cz, members));
         }
      }

      return out;
   }

   private static double d2(BlockPos b, Vec3d p) {
      double dx = b.getX() + 0.5 - p.x;
      double dy = b.getY() + 0.5 - p.y;
      double dz = b.getZ() + 0.5 - p.z;
      return dx * dx + dy * dy + dz * dz;
   }

   public BlockPos nearest() {
      if (getMc().player != null && mc.world != null) {
         Vec3d p = new Vec3d(getMc().player.getX(), getMc().player.getY(), getMc().player.getZ());
         if (this.rough.value()) {
            AncientDebris.Area best = null;
            double bd = Double.MAX_VALUE;

            for (AncientDebris.Area a : this.areas) {
               if (this.stillThere(a)) {
                  double dx = a.cx() - p.x;
                  double dy = a.cy() - p.y;
                  double dz = a.cz() - p.z;
                  double d = dx * dx + dy * dy + dz * dz;
                  if (d < bd) {
                     bd = d;
                     best = a;
                  }
               }
            }

            return best == null ? null : BlockPos.ofFloored(best.cx(), best.cy(), best.cz());
         } else {
            BlockPos best = null;
            double bd = Double.MAX_VALUE;

            for (BlockPos b : this.found) {
               if (isDebris(mc.world.getBlockState(b))) {
                  double d = d2(b, p);
                  if (d < bd) {
                     bd = d;
                     best = b;
                  }
               }
            }

            return best;
         }
      } else {
         return null;
      }
   }

   private boolean stillThere(AncientDebris.Area a) {
      for (BlockPos b : a.members()) {
         if (isDebris(mc.world.getBlockState(b))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onWorld() {
      if (mc.world != null) {
         int rgb = this.color.rgb();
         int line = 0xFF000000 | rgb;
         int shade = this.fill.value() ? this.fillOpacity.intValue() << 24 | rgb : 0;
         int t = this.thickness.intValue();
         int drawn = 0;
         int limit = this.maxShown.intValue();
         if (this.rough.value()) {
            for (AncientDebris.Area a : this.areas) {
               if (drawn >= limit) {
                  break;
               }

               if (this.stillThere(a)) {
                  drawn++;
                  WorldGfx.box(a.x1(), a.y1(), a.z1(), a.x1(), a.y1(), a.z2(), line, shade, t, this.glow.value());
               }
            }
         } else {
            for (BlockPos p : this.found) {
               if (drawn >= limit) {
                  break;
               }

               if (isDebris(mc.world.getBlockState(p))) {
                  drawn++;
                  WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, line, shade, t, this.glow.value());
               }
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (mc.world != null && (this.tracers.value() || this.labels.value())) {
         int line = 0xFF000000 | this.color.rgb();
         Vec3d c = Projector.camPos;
         int drawn = 0;
         int limit = this.maxShown.intValue();
         if (this.rough.value()) {
            for (AncientDebris.Area a : this.areas) {
               if (drawn >= limit) {
                  break;
               }

               if (this.stillThere(a)) {
                  drawn++;
                  if (this.tracers.value()) {
                     Projector.projectOrPoint(a.cx(), a.cy(), a.cz(), this.pt);
                     Gfx.line(g, Projector.width() / 2.0, Projector.height() / 2.0, this.pt[0], this.pt[1], 1, Look.withAlpha(line, 180));
                  }

                  if (this.labels.value() && Projector.project(a.cx(), a.y1() + 0.8, a.cz(), this.pt)) {
                     double dx = a.cx() - c.x;
                     double dy = a.cy() - c.y;
                     double dz = a.cz() - c.z;
                     int n = a.members().size();
                     String text = "Debris area ~" + n + "  " + Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + "m";
                     Look.tag(g, mc.textRenderer, text, (int)this.pt[0], (int)this.pt[1] - 7, line);
                  }
               }
            }
         } else {
            for (BlockPos p : this.found) {
               if (drawn >= limit) {
                  break;
               }

               if (isDebris(mc.world.getBlockState(p))) {
                  drawn++;
                  double cx = p.getX() + 0.5;
                  double cy = p.getY() + 0.5;
                  double cz = p.getZ() + 0.5;
                  if (this.tracers.value()) {
                     Projector.projectOrPoint(cx, cy, cz, this.pt);
                     Gfx.line(g, Projector.width() / 2.0, Projector.height() / 2.0, this.pt[0], this.pt[1], 1, Look.withAlpha(line, 180));
                  }

                  if (this.labels.value() && Projector.project(cx, p.getY() + 1.6, cz, this.pt)) {
                     double dx = cx - c.x;
                     double dy = cy - c.y;
                     double dz = cz - c.z;
                     String text = "Debris  Y" + p.getY() + "  " + Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + "m";
                     Look.tag(g, mc.textRenderer, text, (int)this.pt[0], (int)this.pt[1] - 7, line);
                  }
               }
            }
         }
      }
   }

   private record Area(int x1, int y1, int z1, int x2, int y2, int z2, double cx, double cy, double cz, List<BlockPos> members) {
   }
}
