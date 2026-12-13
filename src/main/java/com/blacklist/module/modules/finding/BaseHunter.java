package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.HudBox;
import com.blacklist.basefinding.Notifications;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.BaseSetting;



import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;
import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.AxolotlEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class BaseHunter extends BaseModule implements HudElement {
   private static BaseHunter instance;
   private final BaseSetting.Num minPercent = this.setting(new BaseSetting.Num("Min %", 45.0, 10.0, 95.0, 5.0));
   private final BaseSetting.Bool mRevisit = this.setting(new BaseSetting.Bool("Revisit changes", true));
   private final BaseSetting.Num awaySeconds = this.setting(new BaseSetting.Num("Away seconds", 60.0, 10.0, 900.0, 5.0));
   private final BaseSetting.Bool mLoaded = this.setting(new BaseSetting.Bool("Loaded chunks", true));
   private final BaseSetting.Num instantMs = this.setting(new BaseSetting.Num("Instant ms", 3.0, 1.0, 30.0, 1.0));
   private final BaseSetting.Num instantRun = this.setting(new BaseSetting.Num("Instant run", 20.0, 4.0, 120.0, 1.0));
   private final BaseSetting.Bool mQuiet = this.setting(new BaseSetting.Bool("Unattended changes", true));
   private final BaseSetting.Num quietMin = this.setting(new BaseSetting.Num("Min changes", 20.0, 4.0, 300.0, 1.0));
   private final BaseSetting.Num ignoreNear = this.setting(new BaseSetting.Num("Ignore near me", 32.0, 0.0, 128.0, 4.0));
   private final BaseSetting.Bool mParticles = this.setting(new BaseSetting.Bool("Particles", true));
   private final BaseSetting.Num particleMaxY = this.setting(new BaseSetting.Num("Particles below Y", -24.0, -64.0, 320.0, 1.0));
   private final BaseSetting.Num particleMin = this.setting(new BaseSetting.Num("Min particle score", 25.0, 5.0, 200.0, 1.0));
   private final BaseSetting.Bool mPackets = this.setting(new BaseSetting.Bool("Sounds and container events", true));
   private final BaseSetting.Bool mMobs = this.setting(new BaseSetting.Bool("Mob-age evidence", true));
   private final BaseSetting.Bool areas = this.setting(new BaseSetting.Bool("Search areas", true));
   private final BaseSetting.Bool areaMarkers = this.setting(new BaseSetting.Bool("Area markers", true));
   private final BaseSetting.Num spawnIgnore = this.setting(new BaseSetting.Num("Ignore near spawn", 1000.0, 0.0, 10000.0, 100.0));
   private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
   private final BaseSetting.Bool chunkMarks = this.setting(new BaseSetting.Bool("Chunk highlight", true));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.78F).wheel());
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 340.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num scale = this.setting(new BaseSetting.Num("HUD Scale", 1.0, 0.5, 2.0, 0.05));
   private static final int S_REVISIT = 0;
   private static final int S_LOADED = 1;
   private static final int S_QUIET = 2;
   private static final int S_PARTICLES = 3;
   private static final int S_MOBS = 4;
   private static final int S_STORAGE = 5;
   private static final int SIGNALS = 6;
   private static final String[] SHORT = new String[]{"regrown", "kept loaded", "changes", "particles", "mob-age", "storage"};
   private final Map<Long, BaseHunter.Lead> leads = new HashMap<>();
   private final ArrayDeque<Long> pending = new ArrayDeque<>();
   private final Set<Long> scanned = new HashSet<>();
   private final Map<Long, BaseHunter.Snapshot> left = new HashMap<>();
   private final Map<Long, Long> recent = new LinkedHashMap<>();
   private final Map<Long, Integer> heat = new HashMap<>();
   private int heardParticles;
   private int heardEvents;
   private final double[] screen = new double[2];
   private Object world;
   private static final Map<Long, Long> leftAt = new ConcurrentHashMap<>();
   private static final ConcurrentLinkedQueue<Long> loadedHits = new ConcurrentLinkedQueue<>();
   private static volatile long teleportAt;
   private static long prevArrival;
   private static int streak;
   private static final ArrayDeque<Long> gaps = new ArrayDeque<>();
   private int mobTick;
   private final Map<Long, Long> storageChecked = new HashMap<>();
   private static final String[] KIND = new String[]{"Regrowth", "Kept-loaded", "Unattended change", "Particle", "Historical mob-age", "Player storage"};
   private static final int SURE = 75;
   private static final long TOAST_MS = 3500L;
   private final Set<Long> toasted = new HashSet<>();
   private BaseHunter.Area toast;
   private int toastNo;
   private long toastAt;
   private static final int JACKPOT = 90;
   private static final long BURST_MS = 4000L;
   private final Map<Long, Long> jackpotSince = new HashMap<>();
   private static final int W = 280;
   private static final int H = 100;

   public BaseHunter() {
      super("Player Activity", "Flags chunks by the activity evidence a player left behind", Category.RENDER);
      instance = this;
      this.setting(new BaseSetting.Button("Clear", this::clear));
   }

   private void clear() {
      this.heat.clear();
      this.storageChecked.clear();
      this.heardParticles = 0;
      this.heardEvents = 0;
      this.toasted.clear();
      this.toast = null;
      this.leads.clear();
      this.pending.clear();
      this.scanned.clear();
      this.left.clear();
      this.recent.clear();
      loadedHits.clear();
      synchronized (gaps) {
         gaps.clear();
         streak = 0;
         prevArrival = 0L;
      }
   }

   @Override
   public void onEnable() {
      this.clear();
      this.world = mc.world;
   }

   @Override
   public void onDisable() {
      this.clear();
      this.world = null;
   }

   private void ensureWorld() {
      if (this.world != mc.world) {
         this.clear();
         this.world = mc.world;
      }
   }

   private static BaseHunter active() {
      return instance != null && instance.isEnabled() && mc.isOnThread() && mc.world != null && getMc().player != null ? instance : null;
   }

   public static void arrived(int cx, int cz) {
      BaseHunter h = instance;
      if (h != null && h.isEnabled() && h.mLoaded.value()) {
         long key = ChunkPos.toLong(cx, cz);
         long now = System.currentTimeMillis();
         synchronized (gaps) {
            if (now - teleportAt < 6000L) {
               streak = 0;
               prevArrival = now;
            } else {
               Long l = leftAt.get(key);
               if (l != null && now - l < 600000L) {
                  prevArrival = now;
               } else {
                  if (prevArrival > 0L) {
                     long gap = now - prevArrival;
                     gaps.addLast(gap);

                     while (gaps.size() > 200) {
                        gaps.pollFirst();
                     }

                     if (gap <= cutoff(h)) {
                        if (++streak >= Math.max(40, h.instantRun.intValue())) {
                           loadedHits.add(key);
                        }
                     } else {
                        streak = 0;
                     }
                  }

                  prevArrival = now;
               }
            }
         }
      }
   }

   private static long cutoff(BaseHunter h) {
      long fixed = h.instantMs.intValue();
      if (gaps.size() < 40) {
         return fixed;
      } else {
         long[] s = new long[gaps.size()];
         int i = 0;

         for (long g : gaps) {
            s[i++] = g;
         }

         Arrays.sort(s);
         return Math.max(1L, Math.min(s[s.length / 2] / 4L, fixed * 4L));
      }
   }

   public static void teleported() {
      teleportAt = System.currentTimeMillis();
   }

   public static void loaded(int cx, int cz) {
      BaseHunter a = active();
      if (a != null && a.mRevisit.value()) {
         a.ensureWorld();
         long key = ChunkPos.toLong(cx, cz);
         a.pending.remove(key);
         a.pending.addLast(key);

         while (a.pending.size() > 1024) {
            a.pending.pollFirst();
         }
      }
   }

   public static void unloading(int cx, int cz) {
      BaseHunter a = active();
      if (a != null) {
         long key = ChunkPos.toLong(cx, cz);
         leftAt.put(key, System.currentTimeMillis());
         if (leftAt.size() > 30000) {
            leftAt.clear();
         }

         BaseHunter.Lead l = a.leads.get(key);
         if (l != null && l.percent == 0) {
            a.leads.remove(key);
         }

         if (a.mRevisit.value()) {
            WorldChunk lc = mc.world.getChunkManager().getWorldChunk(cx, cz, false);
            if (lc != null) {
               if (a.left.size() > 20000) {
                  a.left.clear();
               }

               a.left.put(key, a.snapshot(lc));
            }
         }
      }
   }

   public static void update(BlockPos pos, BlockState state) {
      BaseHunter a = active();
      if (a != null && a.mQuiet.value() && !natural(state)) {
         a.ensureWorld();
         double near = a.ignoreNear.value();
         double px = pos.getX() + 0.5;
         double py = pos.getY() + 0.5;
         double pz = pos.getZ() + 0.5;
         if (!(getMc().player.squaredDistanceTo(px, py, pz) < near * near)) {
            for (PlayerEntity p : mc.world.getPlayers()) {
               if (p != getMc().player && p.squaredDistanceTo(px, py, pz) < 4096.0) {
                  return;
               }
            }

            long fp = pos.asLong() ^ (long)Block.getRawIdFromState(state) << 40;
            if (!a.seenRecently(fp)) {
               BaseHunter.Lead l = a.lead(pos.getX() >> 4, pos.getZ() >> 4);
               l.quiet = Math.min(1000, l.quiet + 1);
               l.y(pos.getY());
               if (l.quiet >= (a.donut() ? Math.max(4, a.quietMin.intValue() / 2) : a.quietMin.intValue())) {
                  a.set(l, pos.getX() >> 4, pos.getZ() >> 4, 2, Math.min(0.7, 0.3 + 0.01 * l.quiet), l.quiet + " changes, nobody in sight");
               }
            }
         }
      }
   }

   public static void particle(double px, double py, double pz, ParticleType<?> type, int count) {
      BaseHunter a = active();
      if (a != null && a.mParticles.value()) {
         a.heardParticles++;
         Identifier id = Registries.PARTICLE_TYPE.getId(type);
         String path = id == null ? "" : id.getPath();
         int w;
         if (path.contains("witch")) {
            w = 4;
         } else if (path.contains("flame") || path.contains("enchant") || path.contains("spit") || path.contains("damage_indicator")) {
            w = 3;
         } else if (!path.contains("smoke")
            && !path.contains("portal")
            && !path.contains("happy_villager")
            && !path.contains("heart")
            && !path.contains("campfire")
            && !path.contains("squid_ink")
            && !path.contains("fishing")
            && !path.contains("sweep")) {
            w = 1;
         } else {
            w = 2;
         }

         a.leak(px, py, pz, w, "particles");
      }
   }

   public static void levelEvent(int type, BlockPos pos, boolean global) {
      BaseHunter a = active();
      if (a != null && a.mParticles.value() && !global) {
         a.heardEvents++;

         int w = switch (type) {
            case 1000, 1001, 1002 -> 6;
            case 1035, 1049, 1050, 2010 -> 8;
            case 1505, 2005 -> 2;
            case 2000 -> 8;
            default -> 0;
         };
         if (w > 0) {
            a.leak(
               pos.getX() + 0.5,
               pos.getY() + 0.5,
               pos.getZ() + 0.5,
               w,
               type >= 1000 && type <= 2000 && type != 1035 && type != 1505 ? "dispensers" : "particles"
            );
         }
      }
   }

   public static void sound(String path, double px, double py, double pz) {
      BaseHunter a = active();
      if (a != null && a.mPackets.value() && path != null) {
         int w;
         if (path.contains("ender_chest.open") || path.contains("shulker_box.open")) {
            w = 10;
         } else if (path.contains("chest.open")
            || path.contains("barrel.open")
            || path.contains("anvil.use")
            || path.contains("smithing_table")
            || path.contains("enchantment_table")
            || path.contains("grindstone")
            || path.contains("brewing_stand")) {
            w = 6;
         } else if (!path.contains("door.")
            && !path.contains("trapdoor")
            && !path.contains("fence_gate")
            && !path.contains("lever")
            && !path.contains("button.click")) {
            if (!path.startsWith("block.") || !path.endsWith(".place") && !path.endsWith(".break")) {
               return;
            }

            w = 2;
         } else {
            w = 3;
         }

         if (!a.someoneVisible(px, py, pz)) {
            a.leak(px, py, pz, w, "player sounds");
         }
      }
   }

   public static void blockEvent(BlockPos pos, Block block, int type, int param) {
      BaseHunter a = active();
      if (a != null && a.mPackets.value() && pos != null && block != null) {
         double px = pos.getX() + 0.5;
         double py = pos.getY() + 0.5;
         double pz = pos.getZ() + 0.5;
         int w;
         if (type != 1 || param <= 0 || !(block instanceof ChestBlock) && !(block instanceof EnderChestBlock) && !(block instanceof ShulkerBoxBlock)) {
            if (!(block instanceof PistonBlock)) {
               return;
            }

            w = 1;
         } else {
            w = 12;
         }

         if (w <= 1 || !a.someoneVisible(px, py, pz)) {
            a.leak(px, py, pz, w, w > 1 ? "containers opened unseen" : "piston events");
         }
      }
   }

   private boolean structureChunk(int cx, int cz) {
      WorldChunk c = mc.world.getChunkManager().getWorldChunk(cx, cz, false);
      if (c == null) {
         return false;
      } else {
         for (BlockEntity be : c.getBlockEntities().values()) {
            if (storageWeight(be) < 0) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean someoneVisible(double px, double py, double pz) {
      if (mc.world != null && getMc().player != null) {
         for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != getMc().player && p.squaredDistanceTo(px, py, pz) < 2304.0) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private void leak(double px, double py, double pz, int weight, String what) {
      this.ensureWorld();
      if (!(py > this.particleMaxY.value())) {
         double near = 24.0;
         if (!(getMc().player.squaredDistanceTo(px, py, pz) < near * near)) {
            int cx = (int)Math.floor(px) >> 4;
            int cz = (int)Math.floor(pz) >> 4;
            long key = ChunkPos.toLong(cx, cz);
            if (!this.structureChunk(cx, cz)) {
               int h = this.heat.merge(key, weight, Integer::sum);
               if (this.heat.size() > 4096) {
                  this.heat.clear();
               }

               int min = this.donut() ? Math.max(5, this.particleMin.intValue() / 2) : this.particleMin.intValue();
               if (h >= min) {
                  BaseHunter.Lead l = this.lead(cx, cz);
                  l.y((int)Math.floor(py));
                  if (l.ySamples > 64) {
                     l.sumY = l.sumY / l.ySamples * 32L;
                     l.ySamples = 32;
                  }

                  this.set(l, cx, cz, 3, Math.min(0.85, 0.6 + 0.15 * (h - min) / min), h + " " + what + " under Y" + this.particleMaxY.intValue());
               }
            }
         }
      }
   }

   private void scanMobs() {
      if (this.mMobs.value() && mc.world != null && getMc().player != null) {
         new HashMap();
         Map<Long, Map<EntityType<?>, Integer>> byType = new HashMap<>();

         for (Entity e : mc.world.getEntities()) {
            if (e != getMc().player && !(e.distanceTo(getMc().player) < this.ignoreNear.value())) {
               int ey = e.getBlockPos().getY();
               if (ey < -20 && deepEvidence(e) != null) {
                  int dcx = e.getBlockPos().getX() >> 4;
                  int dcz = e.getBlockPos().getZ() >> 4;
                  BaseHunter.Lead dl = this.lead(dcx, dcz);
                  dl.y(ey);
                  this.set(dl, dcx, dcz, 4, 0.7, deepEvidence(e) + " at Y " + ey);
               }

               if (e instanceof MobEntity mob) {
                  int cx = e.getBlockPos().getX() >> 4;
                  int cz = e.getBlockPos().getZ() >> 4;
                  double p = 0.0;
                  String why = null;
                  if (mob.hasCustomName()) {
                     p = 0.75;
                     why = "name-tagged " + e.getType().getName().getString();
                  } else if (mob.isLeashed()) {
                     p = 0.65;
                     why = "leashed " + e.getType().getName().getString();
                  } else if (mob instanceof TameableEntity ta && ta.isTamed()) {
                     p = 0.6;
                     why = "tamed " + e.getType().getName().getString();
                  } else if (mob instanceof AbstractHorseEntity h && (h.hasSaddleEquipped() || h.isTame())) {
                     p = 0.6;
                     why = "tamed / saddled " + e.getType().getName().getString();
                  } else if (mob instanceof VillagerEntity v && v.getVillagerData().level() >= 2) {
                     p = 0.6;
                     why = "traded villager (level " + v.getVillagerData().level() + ")";
                  }

                  if (why != null) {
                     BaseHunter.Lead l = this.lead(cx, cz);
                     l.y(e.getBlockPos().getY());
                     this.set(l, cx, cz, 4, p, why);
                  }

                  if (mob instanceof AnimalEntity) {
                     byType.computeIfAbsent(ChunkPos.toLong(cx, cz), k -> new HashMap<>()).merge(e.getType(), 1, Integer::sum);
                  }
               }
            }
         }

         byType.forEach((key, m) -> m.forEach((type, n) -> {
            if (n >= 12) {
               int cxx = ChunkPos.getPackedX(key);
               int czx = ChunkPos.getPackedZ(key);
               this.set(this.lead(cxx, czx), cxx, czx, 4, Math.min(0.8, 0.55 + (n - 12) * 0.01), n + " " + type.getName().getString() + " penned in one chunk");
            }
         }));
      }
   }

   private static String deepEvidence(Entity e) {
      if (e instanceof ArmorStandEntity || e instanceof ItemFrameEntity || e instanceof PaintingEntity) {
         return e.getType().getName().getString();
      } else if (e instanceof VillagerEntity) {
         return "villager";
      } else {
         return e instanceof AnimalEntity && !(e instanceof AxolotlEntity) ? e.getType().getName().getString() : null;
      }
   }

   private void checkStorage() {
      if (mc.world != null) {
         long now = System.currentTimeMillis();
         int budget = 24;

         for (Entry<Long, BaseHunter.Lead> e : new ArrayList<>(this.leads.entrySet())) {
            if (budget <= 0) {
               break;
            }

            long key = e.getKey();
            Long last = this.storageChecked.get(key);
            if (last == null || now - last >= 30000L) {
               int cx = ChunkPos.getPackedX(key);
               int cz = ChunkPos.getPackedZ(key);
               WorldChunk c = mc.world.getChunkManager().getWorldChunk(cx, cz, false);
               if (c != null) {
                  budget--;
                  this.storageChecked.put(key, now);
                  int score = 0;
                  int ySum = 0;
                  int n = 0;
                  boolean strong = false;
                  boolean structure = false;
                  Map<Class<?>, Integer> per = new HashMap<>();

                  for (BlockEntity be : c.getBlockEntities().values()) {
                     int w = storageWeight(be);
                     if (w < 0) {
                        structure = true;
                     } else if (w != 0) {
                        int k = per.merge(be.getClass(), 1, Integer::sum);
                        if (k <= 8) {
                           score += w;
                           ySum += be.getPos().getY();
                           n++;
                           if (w >= 4) {
                              strong = true;
                           }
                        }
                     }
                  }

                  if (structure && !strong) {
                     score /= 4;
                  }

                  if (score >= 8) {
                     BaseHunter.Lead l = e.getValue();
                     l.y(ySum / n);
                     this.set(l, cx, cz, 5, Math.min(0.85, 0.35 + score * 0.02), n + " player blocks (score " + score + ")");
                  }
               }
            }
         }

         if (this.storageChecked.size() > 8192) {
            this.storageChecked.clear();
         }
      }
   }

   private static int storageWeight(BlockEntity be) {
      if (be instanceof MobSpawnerBlockEntity || be instanceof TrialSpawnerBlockEntity || be instanceof VaultBlockEntity) {
         return -1;
      } else if (be instanceof ShulkerBoxBlockEntity) {
         return 8;
      } else if (be instanceof BeaconBlockEntity) {
         return 8;
      } else if (be instanceof EnderChestBlockEntity) {
         return 6;
      } else if (be instanceof EnchantingTableBlockEntity) {
         return 5;
      } else if (be instanceof SignBlockEntity) {
         return 4;
      } else if (be instanceof HopperBlockEntity) {
         return 3;
      } else if (be instanceof BedBlockEntity) {
         return 3;
      } else if (be instanceof BarrelBlockEntity) {
         return 2;
      } else if (be instanceof BrewingStandBlockEntity) {
         return 2;
      } else if (be instanceof ChestBlockEntity) {
         return 1;
      } else {
         return be instanceof AbstractFurnaceBlockEntity ? 1 : 0;
      }
   }

   private List<BaseHunter.Area> areas(List<Entry<Long, BaseHunter.Lead>> list) {
      List<BaseHunter.Area> out = new ArrayList<>();
      Set<Long> keys = new HashSet<>();

      for (Entry<Long, BaseHunter.Lead> e : list) {
         keys.add(e.getKey());
      }

      Set<Long> done = new HashSet<>();

      for (Entry<Long, BaseHunter.Lead> e : list) {
         if (done.add(e.getKey())) {
            ArrayDeque<Long> q = new ArrayDeque<>();
            q.add(e.getKey());
            List<Long> group = new ArrayList<>();

            while (!q.isEmpty()) {
               long k = q.poll();
               group.add(k);

               for (int dx = -2; dx <= 2; dx++) {
                  for (int dz = -2; dz <= 2; dz++) {
                     long o = ChunkPos.toLong(ChunkPos.getPackedX(k) + dx, ChunkPos.getPackedZ(k) + dz);
                     if (keys.contains(o) && done.add(o)) {
                        q.add(o);
                     }
                  }
               }
            }

            int x0 = Integer.MAX_VALUE;
            int x1 = Integer.MIN_VALUE;
            int z0 = Integer.MAX_VALUE;
            int z1 = Integer.MIN_VALUE;
            int best = 0;
            int ySum = 0;
            long last = 0L;
            double[] kinds = new double[6];
            long ySumReal = 0L;
            int yN = 0;
            int yLo = Integer.MAX_VALUE;
            int yHi = Integer.MIN_VALUE;

            for (long k : group) {
               int cx = ChunkPos.getPackedX(k);
               int cz = ChunkPos.getPackedZ(k);
               x0 = Math.min(x0, cx);
               x1 = Math.max(x1, cx);
               z0 = Math.min(z0, cz);
               z1 = Math.max(z1, cz);
               BaseHunter.Lead l = this.leads.get(k);
               best = Math.max(best, l.percent);
               last = Math.max(last, l.lastClue);
               ySum += l.markerY(cx, cz);

               for (int s = 0; s < 6; s++) {
                  kinds[s] = Math.max(kinds[s], l.p[s]);
               }

               if (l.ySamples > 0) {
                  ySumReal += l.sumY;
                  yN += l.ySamples;
                  yLo = Math.min(yLo, l.yMin);
                  yHi = Math.max(yHi, l.yMax);
               }
            }

            int top = 0;

            for (int s = 1; s < 6; s++) {
               if (kinds[s] > kinds[top]) {
                  top = s;
               }
            }

            boolean seen = false;
            if (mc.world != null) {
               for (AbstractClientPlayerEntity pl : mc.world.getPlayers()) {
                  if (pl != getMc().player) {
                     int pcx = pl.getBlockPos().getX() >> 4;
                     int pcz = pl.getBlockPos().getZ() >> 4;
                     if (pcx >= x0 - 1 && pcx <= x1 + 1 && pcz >= z0 - 1 && pcz <= z1 + 1) {
                        seen = true;
                        break;
                     }
                  }
               }
            }

            out.add(
               new BaseHunter.Area(
                  group.size(),
                  (x0 + x1 + 1) / 2.0 * 16.0,
                  (z0 + z1 + 1) / 2.0 * 16.0,
                  ySum / group.size(),
                  Math.max(x1 - x0, z1 - z0) + 1,
                  last,
                  KIND[top],
                  seen,
                  best,
                  yN == 0
                     ? "Y unknown"
                     : (
                        yHi - yLo <= 4
                           ? "Y ~" + Math.round((double)ySumReal / yN)
                           : "Y " + yLo + " to " + yHi + " (~" + Math.round((double)ySumReal / yN) + ")"
                     ),
                  group
               )
            );
         }
      }

      out.sort((a, b) -> Integer.compare(b.best(), a.best()));
      return out;
   }

   private static String ago(long t) {
      if (t <= 0L) {
         return "unknown";
      } else {
         long s = Math.max(0L, (System.currentTimeMillis() - t) / 1000L);
         return s < 60L ? s + "s ago" : (s < 3600L ? s / 60L + "m ago" : s / 3600L + "h ago");
      }
   }

   private void drawAreas(DrawContext g, List<BaseHunter.Area> list) {
      int i = 0;

      for (BaseHunter.Area a : list) {
         i++;
         if (a.best() >= 75 && !a.keys().stream().anyMatch(this.toasted::contains)) {
            this.toasted.addAll(a.keys());
            this.toast = a;
            this.toastNo = i;
            this.toastAt = System.currentTimeMillis();
            break;
         }
      }

      if (this.toast != null) {
         long age = System.currentTimeMillis() - this.toastAt;
         if (age > 3500L) {
            this.toast = null;
         } else {
            float fade = (float)Math.min(1.0, Math.min(age / 250.0, (3500L - age) / 500.0));
            int al = Math.max(8, (int)(255.0F * fade)) << 24;
            BaseHunter.Area ax = this.toast;
            String t1 = "Search area #" + this.toastNo + "  " + ax.best() + "%";
            String t2 = ax.n()
               + " candidate chunk"
               + (ax.n() == 1 ? "" : "s")
               + " · estimated extent "
               + ax.extent()
               + " chunk"
               + (ax.extent() == 1 ? "" : "s")
               + " · latest clue "
               + ago(ax.last())
               + " · "
               + ax.yText();
            String t3 = ax.kind()
               + " evidence · player position "
               + (ax.playerSeen() ? "confirmed" : "unconfirmed")
               + " · "
               + (int)ax.cx()
               + ", "
               + (int)ax.cz();
            int cx = g.getScaledWindowWidth() / 2;
            int top = 34;
            int w = Math.max(mc.textRenderer.getWidth(t2), mc.textRenderer.getWidth(t3)) + 16;
            g.fill(cx - w / 2, top - 4, cx + w / 2, top + 34, (int)(150.0F * fade) << 24);
            g.drawCenteredTextWithShadow(mc.textRenderer, t1, cx, top, al | this.color.rgb());
            g.drawCenteredTextWithShadow(mc.textRenderer, t2, cx, top + 11, al | 15790320);
            g.drawCenteredTextWithShadow(mc.textRenderer, t3, cx, top + 22, al | (ax.playerSeen() ? 4906624 : 13619151));
         }
      }
   }

   @Override
   public void onTick() {
      if (++this.mobTick >= 40) {
         this.mobTick = 0;
         this.scanMobs();
         this.checkStorage();
      }

      if (mc.world != null && getMc().player != null) {
         this.ensureWorld();

         Long hit;
         while ((hit = loadedHits.poll()) != null) {
            BaseHunter.Lead l = this.lead(ChunkPos.getPackedX(hit), ChunkPos.getPackedZ(hit));
            this.set(
               l, ChunkPos.getPackedX(hit), ChunkPos.getPackedZ(hit), 1, Math.min(0.4, Math.max(0.3, l.p[1] + 0.05)), "came back instantly, already loaded"
            );
         }

         while (!this.pending.isEmpty() && !ScanBudget.exhausted()) {
            long key = this.pending.pollFirst();
            BaseHunter.Snapshot old = this.left.remove(key);
            if (this.scanned.size() > 20000) {
               this.scanned.clear();
            }

            this.scanned.add(key);
            if (old != null) {
               WorldChunk lc = mc.world.getChunkManager().getWorldChunk(ChunkPos.getPackedX(key), ChunkPos.getPackedZ(key), false);
               if (lc != null) {
                  this.revisit(ChunkPos.getPackedX(key), ChunkPos.getPackedZ(key), old, this.snapshot(lc));
               }
            }
         }

         if (getMc().player.age % 200 == 0) {
            this.heat.replaceAll((k, v) -> v / 2);
            this.heat.values().removeIf(v -> v <= 0);
         }
      }
   }

   private BaseHunter.Snapshot snapshot(WorldChunk chunk) {
      Map<Integer, Integer> growing = new HashMap<>();

      for (ChunkSection sec : chunk.getSectionArray()) {
         if (sec != null && !sec.isEmpty() && sec.hasRandomTicks()) {
            sec.getBlockStateContainer().count((st, n) -> {
               if (!st.isAir() && st.hasRandomTicks() && !unstable(st)) {
                  growing.merge(Block.getRawIdFromState(st), n, Integer::sum);
               }
            });
         }
      }

      return new BaseHunter.Snapshot(growing, System.currentTimeMillis());
   }

   private static boolean unstable(BlockState st) {
      Block b = st.getBlock();
      if (b != Blocks.REDSTONE_ORE && b != Blocks.DEEPSLATE_REDSTONE_ORE) {
         String p = Registries.BLOCK.getId(b).getPath();
         return p.contains("amethyst") || p.contains("dripstone");
      } else {
         return true;
      }
   }

   private void revisit(int cx, int cz, BaseHunter.Snapshot old, BaseHunter.Snapshot now) {
      long gap = (now.when() - old.when()) / 1000L;
      if (gap >= this.awaySeconds.intValue()) {
         int changed = 0;

         for (Entry<Integer, Integer> e : old.growing().entrySet()) {
            changed += Math.abs(e.getValue() - now.growing().getOrDefault(e.getKey(), 0));
         }

         for (Entry<Integer, Integer> e : now.growing().entrySet()) {
            if (!old.growing().containsKey(e.getKey())) {
               changed += e.getValue();
            }
         }

         changed /= 2;
         if (changed >= 8) {
            this.set(this.lead(cx, cz), cx, cz, 0, Math.min(0.85, 0.45 + 0.02 * changed), changed + " blocks grew in the " + gap + "s you were away");
         }
      }
   }

   private BaseHunter.Lead lead(int cx, int cz) {
      long key = ChunkPos.toLong(cx, cz);
      BaseHunter.Lead l = this.leads.get(key);
      if (l == null) {
         if (this.leads.size() > 4096) {
            this.leads.values().removeIf(v -> v.percent < this.minPercent.intValue());
         }

         this.leads.put(key, l = new BaseHunter.Lead());
      }

      return l;
   }

   private boolean donut() {
      return true;
   }

   private double donutAdjust(BaseHunter.Lead l, int cx, int cz, double p) {
      if (!this.donut()) {
         return p;
      } else {
         double bx = (cx << 4) + 8;
         double bz = (cz << 4) + 8;
         double r = this.spawnIgnore.value();
         if (r > 0.0 && bx * bx + bz * bz < r * r) {
            return 0.0;
         } else {
            if (l.ySamples > 0) {
               double y = (double)l.sumY / l.ySamples;
               if (y >= -58.0 && y <= -25.0) {
                  p = Math.min(0.9, p * 1.2);
               } else if (y < 0.0) {
                  p = Math.min(0.95, p * 1.1);
               } else if (y > 40.0) {
                  p *= 0.5;
               }
            }

            return p;
         }
      }
   }

   private void set(BaseHunter.Lead l, int cx, int cz, int signal, double p, String why) {
      p = this.donutAdjust(l, cx, cz, p);
      if (!(p <= 0.0) && !(p < l.p[signal])) {
         l.p[signal] = p;
         l.why[signal] = why;
         l.lastClue = System.currentTimeMillis();
         l.percent = score(l);
         if (!l.announced && l.percent >= this.minPercent.intValue()) {
            l.announced = true;
            if (this.notify.value()) {
               Notifications.info("Activity " + l.percent + "%", (cx << 4) + 8 + ", " + l.markerY(cx, cz) + ", " + ((cz << 4) + 8) + "  " + why, true);
            }
         }
      }
   }

   private static int score(BaseHunter.Lead l) {
      double miss = 1.0;
      int kinds = 0;

      for (int s = 0; s < 6; s++) {
         miss *= 1.0 - l.p[s];
         if (l.p[s] > 0.0 && s != 1) {
            kinds++;
         }
      }

      double p = 1.0 - miss;
      boolean proof = l.p[0] >= 0.65 || l.p[3] >= 0.65 || l.p[4] >= 0.65 || l.p[5] >= 0.65;
      if (kinds < 2 && !proof) {
         p = Math.min(p, 0.3);
      }

      return (int)Math.round(Math.min(0.99, p) * 100.0);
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

   private List<Entry<Long, BaseHunter.Lead>> list() {
      int min = this.minPercent.intValue();
      List<Entry<Long, BaseHunter.Lead>> out = new ArrayList<>();

      for (Entry<Long, BaseHunter.Lead> e : this.leads.entrySet()) {
         if (e.getValue().percent >= min) {
            out.add(e);
         }
      }

      out.sort((a, b) -> Integer.compare(b.getValue().percent, a.getValue().percent));
      return out;
   }

   private void drawAreaMarkers() {
      List<BaseHunter.Area> list = this.areas(this.list());
      if (!list.isEmpty()) {
         long now = System.currentTimeMillis();
         double pulse = 0.75 + 0.25 * Math.sin(now / 400.0);

         for (int i = 0; i < Math.min(3, list.size()); i++) {
            BaseHunter.Area a = list.get(i);
            double r = Math.max(12.0, a.extent() * 8.0);
            double y = a.y() + 0.1;
            if (a.best() >= 90) {
               this.jackpot(a, r, y, now);
            } else {
               double breathe = 1.0 + 0.04 * Math.sin(now / 520.0 + i);
               WorldGfx.line(a.cx(), y, a.cz(), a.cx(), y + 120.0, a.cz(), (int)(200.0 * pulse) << 24 | 16755021, 3, true);
               WorldGfx.ring(a.cx(), y, a.cz(), 0.0, r * 0.33, 587180365, 48);
               WorldGfx.ring(a.cx(), y, a.cz(), r * 0.33 * breathe - 0.35, r * 0.33 * breathe, -1593854618, 48);
               WorldGfx.ring(a.cx(), y, a.cz(), r * 0.33, r, 352299341, 64);
               WorldGfx.ring(a.cx(), y, a.cz(), r - 0.5, r, -1325419162, 64);
               WorldGfx.ring(a.cx(), y, a.cz(), 1.2, 1.6, -520101200, 24);
               sweep(a.cx(), y + 0.02, a.cz(), r, now / 1400.0, 16758118, 110);
            }
         }
      }
   }

   private void jackpot(BaseHunter.Area a, double r, double y, long now) {
      long id = a.keys().isEmpty() ? 0L : a.keys().get(0);
      long since = this.jackpotSince.computeIfAbsent(id, kx -> now);
      if (this.jackpotSince.size() > 64) {
         this.jackpotSince.clear();
      }

      double age = (now - since) / 1000.0;
      double t = now / 1000.0;
      double cx = a.cx();
      double cz = a.cz();
      int c1 = mix(16763213, 16732120, 0.5 + 0.5 * Math.sin(t * 1.6));
      int c2 = mix(16732120, 9403391, 0.5 + 0.5 * Math.sin(t * 1.1 + 1.0));
      if (now - since < 4000L) {
         for (int w = 0; w < 3; w++) {
            double f = (age - w * 0.35) / 1.6;
            if (!(f < 0.0) && !(f > 1.0)) {
               double rr = r * (0.2 + 2.6 * f);
               int al = (int)(220.0 * (1.0 - f));
               WorldGfx.ring(cx, y + 0.05, cz, rr - 0.9 * (1.0 - f) - 0.2, rr, al << 24 | c1, 96);
            }
         }

         double flash = Math.max(0.0, 1.0 - age / 1.2);
         if (flash > 0.0) {
            WorldGfx.ring(cx, y + 0.03, cz, 0.0, r * 0.6 * (1.0 + age), (int)(120.0 * flash) << 24 | 16773570, 64);
         }
      }

      double breathe = 0.7 + 0.3 * Math.sin(t * 3.2);
      WorldGfx.line(cx, y, cz, cx, y + 160.0, cz, (int)(230.0 * breathe) << 24 | c1, 5, true);
      WorldGfx.line(cx, y, cz, cx, y + 160.0, cz, -1 & ((int)(140.0 * breathe) << 24 | 16774880), 2, true);

      for (int s = 0; s < 18; s++) {
         double phase = (t * 0.35 + s / 18.0) % 1.0;
         double ang = t * 2.4 + s * 2.399;
         double rad = 1.2 + 1.8 * (1.0 - phase);
         WorldGfx.glowDot(cx + Math.cos(ang) * rad, y + phase * 60.0, cz + Math.sin(ang) * rad, (int)(230.0 * (1.0 - phase)) << 24 | (s % 2 == 0 ? c1 : c2));
      }

      WorldGfx.ring(cx, y, cz, 0.0, r * 0.33, 805306368 | c1, 48);
      dashed(cx, y + 0.02, cz, r * 0.33, 18, t * 0.9, -536870912 | c1);
      dashed(cx, y + 0.02, cz, r * 0.66, 28, -t * 0.6, -1073741824 | c2);
      WorldGfx.ring(cx, y, cz, r * 0.33, r, 402653184 | c2, 64);
      WorldGfx.ring(cx, y, cz, r - 0.6, r, -805306368 | c1, 96);
      WorldGfx.ring(cx, y, cz, 1.2, 1.8, -251661886, 24);
      sweep(cx, y + 0.03, cz, r, t * 1.3, c1, 160);

      for (int k = 0; k < 4; k++) {
         double ang = t * 0.8 + k * Math.PI / 2.0;
         double ox = cx + Math.cos(ang) * r * 0.66;
         double oz = cz + Math.sin(ang) * r * 0.66;
         WorldGfx.line(ox, y, oz, ox, y + 24.0 + 6.0 * Math.sin(t * 2.0 + k), oz, -1342177280 | c2, 2, true);
         WorldGfx.glowDot(ox, y + 0.3, oz, -268435456 | c2);
      }
   }

   private static void dashed(double cx, double y, double cz, double r, int n, double rot, int argb) {
      double step = (Math.PI * 2) / n;

      for (int i = 0; i < n; i++) {
         double a0 = rot + i * step;
         double a1 = a0 + step * 0.55;
         WorldGfx.line(cx + Math.cos(a0) * r, y, cz + Math.sin(a0) * r, cx + Math.cos(a1) * r, y, cz + Math.sin(a1) * r, argb, 2, true);
      }
   }

   private static void sweep(double cx, double y, double cz, double r, double ang, int rgb, int alpha) {
      for (int k = 0; k < 10; k++) {
         double a = ang - k * 0.07;
         int al = (int)(alpha * (1.0 - k / 10.0));
         WorldGfx.line(cx, y, cz, cx + Math.cos(a) * r, y, cz + Math.sin(a) * r, al << 24 | rgb, k == 0 ? 2 : 1, k == 0);
      }
   }

   private static int mix(int a, int b, double f) {
      f = Math.max(0.0, Math.min(1.0, f));
      int r = (int)((a >> 16 & 0xFF) * (1.0 - f) + (b >> 16 & 0xFF) * f);
      int g = (int)((a >> 8 & 0xFF) * (1.0 - f) + (b >> 8 & 0xFF) * f);
      int bl = (int)((a & 0xFF) * (1.0 - f) + (b & 0xFF) * f);
      return r << 16 | g << 8 | bl;
   }

   @Override
   public void onWorld() {
      if (getMc().player != null && this.areas.value() && this.areaMarkers.value()) {
         this.drawAreaMarkers();
      }

      if (getMc().player != null && this.chunkMarks.value()) {
         int rgb = this.color.rgb();

         for (Entry<Long, BaseHunter.Lead> e : this.list()) {
            ChunkPos cp = new ChunkPos(e.getKey());
            BaseHunter.Lead l = e.getValue();
            double yy = l.markerY(cp.x, cp.z) + 0.05;
            int a = Math.min(255, 60 + l.percent * 2);
            WorldGfx.square(cp.getStartX(), cp.getStartZ(), cp.getStartX() + 16, cp.getStartZ() + 16, yy, a << 24 | rgb, 805306368 | rgb, 2);
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (getMc().player != null && !mc.options.hudHidden) {
         List<Entry<Long, BaseHunter.Lead>> list = this.list();
         if (this.areas.value()) {
            this.drawAreas(g, this.areas(list));
         } else if (this.labels.value()) {
            this.labels(g, list);
         }

         g.getMatrices().pushMatrix();
         g.getMatrices().translate(this.drawX(), this.drawY());
         g.getMatrices().scale((float)this.scale.value(), (float)this.scale.value());

         try {
            this.panel(g, list);
         } finally {
            g.getMatrices().popMatrix();
         }
      }
   }

   private void labels(DrawContext g, List<Entry<Long, BaseHunter.Lead>> list) {
      List<int[]> drawn = new ArrayList<>();

      for (Entry<Long, BaseHunter.Lead> e : list) {
         if (drawn.size() >= 4) {
            break;
         }

         ChunkPos cp = new ChunkPos(e.getKey());
         BaseHunter.Lead l = e.getValue();
         int my = l.markerY(cp.x, cp.z);
         if (Projector.project(cp.getStartX() + 8, my + 1.5, cp.getStartZ() + 8, this.screen)) {
            int sx = (int)this.screen[0];
            int sy = (int)this.screen[1];
            if (sx >= 0 && sy >= 0 && sx <= Projector.width() && sy <= Projector.height()) {
               double d = Math.sqrt(getMc().player.squaredDistanceTo(cp.getStartX() + 8, my, cp.getStartZ() + 8));
               String text = l.percent + "%  " + Math.round(d) + "m";
               int w = Look.tagWidth(text);
               boolean overlaps = false;
               Iterator var16 = drawn.iterator();

               while (true) {
                  if (var16.hasNext()) {
                     int[] r = (int[])var16.next();
                     if (Math.abs(r[0] - sx) >= (r[2] + w) / 2 + 4 || Math.abs(r[1] - sy) >= 16) {
                        continue;
                     }

                     overlaps = true;
                  }

                  if (!overlaps) {
                     Look.tag(g, mc.textRenderer, text, sx, sy, l.percent >= 75 ? -43928 : 0xFF000000 | this.color.rgb());
                     drawn.add(new int[]{sx, sy, w});
                  }
                  break;
               }
            }
         }
      }
   }

   private static String compass(double dx, double dz) {
      String[] d = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
      double a = Math.toDegrees(Math.atan2(-dx, dz));
      return d[Math.floorMod(Math.round(a / 45.0), 8)];
   }

   private void panel(DrawContext g, List<Entry<Long, BaseHunter.Lead>> list) {
      HudBox.frame(g, 0, 0, 280, 100, "Player Activity", list.size() + (list.size() == 1 ? " spot" : " spots"));
      String spin = new String[]{"   ", ".  ", ".. ", "..."}[(int)(System.currentTimeMillis() / 350L % 4L)];
      String state = this.scanned.size() + " chunks";
      if (this.mParticles.value()) {
         state = state + "  ·  heard " + this.heardEvents + " ev / " + this.heardParticles + " pt";
      }

      HudBox.row(g, 0, 0, 0, "Watching" + spin, -11870592, state, -920584);
      int row = 0;

      for (Entry<Long, BaseHunter.Lead> e : list) {
         if (row >= 5) {
            break;
         }

         ChunkPos cp = new ChunkPos(e.getKey());
         BaseHunter.Lead l = e.getValue();
         int ry = 36 + row * 12;
         g.drawText(mc.textRenderer, l.percent + "%", 8, ry, l.percent >= 75 ? -43928 : -14249, false);
         double dx = cp.getStartX() + 8 - getMc().player.getX();
         double dz = cp.getStartZ() + 8 - getMc().player.getZ();
         String where = cp.getStartX() + 8 + ", " + (cp.getStartZ() + 8) + "  " + Math.round(Math.sqrt(dx * dx + dz * dz)) + "m " + compass(dx, dz);
         g.drawText(mc.textRenderer, where, 36, ry, -920584, false);
         g.drawText(mc.textRenderer, SHORT[l.strongest()], 168, ry, -7432797, false);
         row++;
      }

      if (list.isEmpty()) {
         g.drawText(mc.textRenderer, "No activity yet, keep moving", 8, 36, -7432797, false);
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
      return (int)Math.round(280.0 * this.scale.value());
   }

   @Override
   public int hudH() {
      return (int)Math.round(100.0 * this.scale.value());
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   private record Area(int n, double cx, double cz, int y, int extent, long last, String kind, boolean playerSeen, int best, String yText, List<Long> keys) {
   }

   private static final class Lead {
      final double[] p = new double[6];
      final String[] why = new String[6];
      long sumY;
      int ySamples;
      int yMin = Integer.MAX_VALUE;
      int yMax = Integer.MIN_VALUE;
      int quiet;
      int percent;
      boolean announced;
      long lastClue;

      void y(int v) {
         this.sumY += v;
         this.ySamples++;
         this.yMin = Math.min(this.yMin, v);
         this.yMax = Math.max(this.yMax, v);
      }

      int markerY(int cx, int cz) {
         if (this.ySamples > 0) {
            return (int)(this.sumY / this.ySamples);
         } else {
            WorldChunk lc = BaseHunter.mc.world == null ? null : BaseHunter.mc.world.getChunkManager().getWorldChunk(cx, cz, false);
            return lc == null ? 64 : lc.sampleHeightmap(Type.WORLD_SURFACE, (cx << 4) + 8, (cz << 4) + 8) + 1;
         }
      }

      int strongest() {
         int best = 0;

         for (int i = 1; i < 6; i++) {
            if (this.p[i] > this.p[best]) {
               best = i;
            }
         }

         return best;
      }
   }

   private record Snapshot(Map<Integer, Integer> growing, long when) {
   }
}
