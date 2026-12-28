package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.SpatialIndex;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Finds;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;



import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;

import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public class StashFinder extends BaseModule {
   private final BaseSetting.Num minChests = this.setting(new BaseSetting.Num("Min chests", 3.0, 2.0, 20.0, 1.0));
   private final BaseSetting.Num radius = this.setting(new BaseSetting.Num("Radius", 12.0, 4.0, 32.0, 1.0));
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 6.0, 2.0, 12.0, 1.0));
   private final BaseSetting.Bool barrels = this.setting(new BaseSetting.Bool("Barrels / shulkers", true));
   private final BaseSetting.Bool ignoreDungeons = this.setting(new BaseSetting.Bool("Ignore dungeons", true));
   private final BaseSetting.Bool highlight = this.setting(new BaseSetting.Bool("Highlight", true));
   private final BaseSetting.Num highlightRange = this.setting(new BaseSetting.Num("Highlight range", 200.0, 50.0, 1000.0, 50.0));
   private final BaseSetting.Num maxBoxes = this.setting(new BaseSetting.Num("Max boxes", 300.0, 25.0, 1500.0, 25.0));
   private final BaseSetting.Num thickness = this.setting(new BaseSetting.Num("Thickness", 1.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Bool glow = this.setting(new BaseSetting.Bool("Glow", true));
   private final BaseSetting.Bool fill = this.setting(new BaseSetting.Bool("Fill", true));
   private final BaseSetting.Num fillOpacity = this.setting(new BaseSetting.Num("Fill opacity", 40.0, 10.0, 200.0, 10.0));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.08F).wheel());
   private final BaseSetting.Bool merge = this.setting(new BaseSetting.Bool("One box per stash", false));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final List<Finds.Find> stashFinds = new ArrayList<>();
   private final Set<BlockPos> reported = new HashSet<>();
   private final List<StashFinder.Stash> groups = new ArrayList<>();
   private final double[] o = new double[2];
   private World lastWorld;
   private int timer;
   private int sortTimer;
   private final ArrayDeque<ChunkPos> scanQueue = new ArrayDeque<>();
   private final List<BlockPos> stores = new ArrayList<>();
   private final List<BlockPos> spawners = new ArrayList<>();
   private boolean scanning;

   public StashFinder() {
      super("Stash Finder bf", "Finds stashes of stored items", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.reported.clear();
      this.scanning = false;
      this.timer = 1000;
   }

   @Override
   public void onDisable() {
      this.scanQueue.clear();
      this.stores.clear();
      this.spawners.clear();
      this.scanning = false;
      this.lastWorld = null;
      this.reported.clear();
      this.groups.clear();
      this.stashFinds.clear();
      Finds.set("Stash", this.stashFinds);
   }

   @Override
   public void onTick() {
      if (mc.world != null && getMc().player != null) {
         if (mc.world != this.lastWorld) {
            this.lastWorld = mc.world;
            this.scanning = false;
            this.timer = 1000;
            this.reported.clear();
            this.groups.clear();
            this.stashFinds.clear();
            Finds.set("Stash", this.stashFinds);
         }

         if (++this.sortTimer >= 10 && this.groups.size() > 1) {
            this.sortTimer = 0;
            this.groups.sort(Comparator.comparingDouble(stx -> getMc().player.squaredDistanceTo(stx.cx(), stx.cy(), stx.cz())));
         }

         if (!this.scanning) {
            if (++this.timer < 40) {
               return;
            }

            this.timer = 0;
            this.stores.clear();
            this.spawners.clear();
            this.scanQueue.clear();
            ChunkPos cp = getMc().player.getChunkPos();
            int rad = this.range.intValue();
            List<ChunkPos> ordered = new ArrayList<>();

            for (int dx = -rad; dx <= rad; dx++) {
               for (int dz = -rad; dz <= rad; dz++) {
                  ordered.add(new ChunkPos(cp.x + dx, cp.z + dz));
               }
            }

            ordered.sort(Comparator.comparingLong(cx -> (long)(cx.x - cp.x) * (cx.x - cp.x) + (long)(cx.z - cp.z) * (cx.z - cp.z)));
            this.scanQueue.addAll(ordered);
            this.scanning = true;
         }

         label123:
         for (int n = 0; n < 8 && !this.scanQueue.isEmpty(); n++) {
            if (ScanBudget.exhausted()) {
               return;
            }

            ChunkPos cp = this.scanQueue.removeFirst();
            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cp.x, cp.z, false);
            if (chunk != null) {
               for (BlockEntity be : chunk.getBlockEntities().values()) {
                  BlockPos pos = be.getPos();
                  if (!(be instanceof MobSpawnerBlockEntity) && !(be instanceof TrialSpawnerBlockEntity) && !(be instanceof VaultBlockEntity)) {
                     boolean store = be instanceof ChestBlockEntity
                        || this.barrels.value() && (be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity);
                     if (store) {
                        BlockState st = be.getCachedState();
                        if (!st.contains(ChestBlock.CHEST_TYPE) || st.get(ChestBlock.CHEST_TYPE) != ChestType.RIGHT) {
                           this.stores.add(pos);
                           if (this.stores.size() >= 3000) {
                              this.scanQueue.clear();
                              break label123;
                           }
                        }
                     }
                  } else if (this.spawners.size() < 3000) {
                     this.spawners.add(pos);
                  }
               }
            }
         }

         if (this.scanQueue.isEmpty()) {
            this.scanning = false;
            this.groups.clear();
            this.stashFinds.clear();
            this.reported.retainAll(new HashSet<>(this.stores));
            SpatialIndex<BlockPos> index = new SpatialIndex<>(this.radius.value(), Vec3i::getX, Vec3i::getY, Vec3i::getZ);
            this.stores.forEach(index::add);
            this.stores.sort(Comparator.comparingDouble(p -> getMc().player.squaredDistanceTo(Vec3d.ofCenter(p))));
            Set<BlockPos> used = new HashSet<>();

            for (BlockPos c : this.stores) {
               if (!used.contains(c)) {
                  List<BlockPos> group = index.near(c);
                  group.removeIf(used::contains);
                  if (group.size() >= this.minChests.intValue() && (!this.ignoreDungeons.value() || !this.nearSpawner(group, this.spawners))) {
                     used.addAll(group);
                     boolean seen = group.stream().anyMatch(this.reported::contains);
                     this.reported.addAll(group);
                     this.groups.add(StashFinder.Stash.of(List.copyOf(group)));
                     this.announce(group, !seen);
                  }
               }
            }

            Finds.set("Stash", this.stashFinds);
         }
      }
   }

   @Override
   public void onWorld() {
      if (this.highlight.value() && !this.groups.isEmpty()) {
         Vec3d c = Projector.camPos;
         double max2 = this.highlightRange.value() * this.highlightRange.value();
         int t = this.thickness.intValue();
         int limit = this.maxBoxes.intValue();
         int drawn = 0;
         int rgb = this.color.rgb();
         int line = 0xFF000000 | rgb;
         int fillC = this.fill.value() ? this.fillOpacity.intValue() << 24 | rgb : 0;
         boolean glowOn = this.glow.value();
         boolean one = this.merge.value();

         for (StashFinder.Stash st : this.groups) {
            if (drawn >= limit) {
               break;
            }

            double dx = st.cx() - c.x;
            double dy = st.cy() - c.y;
            double dz = st.cz() - c.z;
            if (!(dx * dx + dy * dy + dz * dz > max2)) {
               if (one) {
                  drawn++;
                  WorldGfx.box(st.x1(), st.y1(), st.z1(), st.x2() + 1, st.y2() + 1, st.z2() + 1, line, fillC, t, glowOn);
               } else {
                  for (BlockPos p : st.blocks()) {
                     if (drawn >= limit) {
                        break;
                     }

                     if (!(Projector.depth(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) < -1.0)) {
                        drawn++;
                        WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, line, fillC, t, glowOn && drawn <= 40);
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (this.highlight.value() && this.labels.value() && !this.groups.isEmpty()) {
         double max2 = this.highlightRange.value() * this.highlightRange.value();
         int accent = 0xFF000000 | this.color.rgb();
         int shown = 0;

         for (StashFinder.Stash st : this.groups) {
            if (shown >= 12) {
               break;
            }

            double dx = st.cx() - Projector.camPos.x;
            double dy = st.cy() - Projector.camPos.y;
            double dz = st.cz() - Projector.camPos.z;
            double d2 = dx * dx + dy * dy + dz * dz;
            if (!(d2 > max2) && Projector.project(st.cx(), st.y1() + 2.3, st.cz(), this.o)) {
               shown++;
               Look.tagClamped(
                  g, mc.textRenderer, "STASH x" + st.blocks().size() + "  " + Math.round(Math.sqrt(d2)) + "m", (int)this.o[0], (int)this.o[1] - 7, accent
               );
            }
         }
      }
   }

   private boolean nearSpawner(List<BlockPos> group, List<BlockPos> spawners) {
      double r2 = (this.radius.value() / 2.0 + 6.0) * (this.radius.value() / 2.0 + 6.0);

      for (BlockPos s : spawners) {
         for (BlockPos g : group) {
            if (s.getSquaredDistance(g) <= r2) {
               return true;
            }
         }
      }

      return false;
   }

   private void announce(List<BlockPos> group, boolean notify) {
      double sx = 0.0;
      double sy = 0.0;
      double sz = 0.0;

      for (BlockPos p : group) {
         sx += p.getX();
         sy += p.getY();
         sz += p.getZ();
      }

      this.stashFinds
         .add(new Finds.Find("Stash", "Stash x" + group.size(), (int)(sx / group.size()), (int)(sy / group.size()), (int)(sz / group.size()), group.size()));
      Finds.set("Stash", this.stashFinds);
      if (notify) {
         getMc().player
            .sendMessage(
               Text.literal("[Stash Finder] ")
                  .formatted(Formatting.GOLD)
                  .append(Text.literal(group.size() + " storage blocks within " + this.radius.intValue() + " blocks:").formatted(Formatting.YELLOW)),
               false
            );
         int shown = 0;

         for (BlockPos p : group) {
            if (shown++ >= 10) {
               break;
            }

            getMc().player.sendMessage(Text.literal("  " + p.getX() + " " + p.getY() + " " + p.getZ()).formatted(Formatting.WHITE), false);
         }

         if (group.size() > 10) {
            getMc().player.sendMessage(Text.literal("  ... and " + (group.size() - 10) + " more").formatted(Formatting.GRAY), false);
         }
      }
   }

   private record Stash(List<BlockPos> blocks, double cx, double cy, double cz, int x1, int y1, int z1, int x2, int y2, int z2) {
      static StashFinder.Stash of(List<BlockPos> g) {
         int x1 = Integer.MAX_VALUE;
         int y1 = Integer.MAX_VALUE;
         int z1 = Integer.MAX_VALUE;
         int x2 = Integer.MIN_VALUE;
         int y2 = Integer.MIN_VALUE;
         int z2 = Integer.MIN_VALUE;

         for (BlockPos p : g) {
            x1 = Math.min(x1, p.getX());
            y1 = Math.min(y1, p.getY());
            z1 = Math.min(z1, p.getZ());
            x2 = Math.max(x2, p.getX());
            y2 = Math.max(y2, p.getY());
            z2 = Math.max(z2, p.getZ());
         }

         return new StashFinder.Stash(g, (x1 + x2 + 1) / 2.0, (y1 + y2 + 1) / 2.0, (z1 + z2 + 1) / 2.0, x1, y1, z1, x2, y2, z2);
      }
   }
}
