package com.blacklist.module.modules.finding;



import com.blacklist.basefinding.HudEditScreen;
import com.blacklist.basefinding.HudPanel;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.ActivityClues;
import com.blacklist.basefinding.Ui;
import com.blacklist.basefinding.SdfText;
import com.blacklist.basefinding.Finds;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.module.Category;


import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;





import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;


import com.blacklist.basefinding.WorldGfx;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix3x2fStack;

public class SusChunkFinder extends BaseModule {
   private static final int M_COBWEB = 1;
   private static final int M_RAIL = 2;
   private static final int M_STRUCT = 4;
   private static final int M_WOOD = 8;
   private static final int M_FENCE = 16;
   private static final int M_PLAYER = 32;
   private static final int M_SHIPWOOD = 64;
   private static final int M_TRIALCORE = 128;
   private static final int M_TUFF = 256;
   private static final int M_COPPERFX = 512;
   private static final int M_DWOOD = 1024;
   private static final int M_DFENCE = 2048;
   private static final Set<String> MACHINE_IDS = Set.of(
      "hopper",
      "dropper",
      "dispenser",
      "observer",
      "piston",
      "sticky_piston",
      "repeater",
      "comparator",
      "tnt",
      "daylight_detector",
      "beacon",
      "enchanting_table",
      "redstone_lamp",
      "note_block",
      "jukebox",
      "crafter"
   );
   private static final Set<String> REDSTONE_IDS = Set.of(
      "redstone_wire",
      "lever",
      "tripwire_hook",
      "target",
      "slime_block",
      "honey_block",
      "lightning_rod",
      "sculk_sensor",
      "calibrated_sculk_sensor",
      "redstone_torch",
      "redstone_wall_torch",
      "powered_rail",
      "activator_rail"
   );
   private static final Set<String> DECOR_IDS = Set.of(
      "flower_pot",
      "bookshelf",
      "chiseled_bookshelf",
      "lectern",
      "brewing_stand",
      "cauldron",
      "water_cauldron",
      "lava_cauldron",
      "grindstone",
      "lodestone",
      "respawn_anchor",
      "conduit",
      "bricks",
      "smooth_stone",
      "quartz_block",
      "chiseled_quartz_block",
      "quartz_pillar",
      "smooth_quartz",
      "polished_andesite",
      "polished_diorite",
      "polished_granite",
      "decorated_pot",
      "beehive",
      "jack_o_lantern",
      "carved_pumpkin",
      "cake",
      "end_crystal"
   );
   private static final Set<String> FARM_IDS = Set.of("farmland", "wheat", "carrots", "potatoes", "beetroots", "nether_wart", "composter");
   private static final Set<String> PLACED_IDS = Set.of(
      "crafting_table",
      "furnace",
      "blast_furnace",
      "smoker",
      "smithing_table",
      "fletching_table",
      "cartography_table",
      "loom",
      "stonecutter",
      "anvil",
      "chipped_anvil",
      "damaged_anvil",
      "ladder",
      "scaffolding",
      "glass",
      "tinted_glass",
      "glass_pane",
      "obsidian",
      "iron_block",
      "gold_block",
      "diamond_block",
      "emerald_block",
      "netherite_block",
      "lapis_block",
      "redstone_block"
   );
   private static final Set<String> STRUCT_IDS = Set.of(
      "end_portal_frame",
      "bell",
      "reinforced_deepslate",
      "sculk_shrieker",
      "trial_spawner",
      "vault",
      "nether_brick_fence",
      "gilded_blackstone",
      "purpur_block",
      "prismarine_bricks",
      "chiseled_sandstone",
      "crying_obsidian"
   );
   private static final SoundEvent ALERT = SoundEvent.of(Identifier.of("pameska", "alert"));
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 6.0, 2.0, 12.0, 1.0));
   private final BaseSetting.Num scanSpeed = this.setting(new BaseSetting.Num("Scan speed (chunks/tick)", 3.0, 1.0, 40.0, 1.0));
   private final BaseSetting.Num passDelay = this.setting(new BaseSetting.Num("Rescan delay (ticks)", 40.0, 0.0, 40.0, 5.0));
   private final BaseSetting.Bool skipScanned = this.setting(new BaseSetting.Bool("Skip scanned chunks", true));
   private final BaseSetting.Button rescanAll = this.setting(new BaseSetting.Button("Rescan all chunks", () -> {
      this.scanned.clear();
      this.timer = 1000;
   }));
   private final BaseSetting.Bool progress = this.setting(new BaseSetting.Bool("Scan progress", true));
   private final BaseSetting.Num minPercent = this.setting(new BaseSetting.Num("Min % to highlight", 30.0, 10.0, 90.0, 5.0));
   private final BaseSetting.Num maxHighlights = this.setting(new BaseSetting.Num("Max highlights", 60.0, 5.0, 200.0, 5.0));
   private final BaseSetting.Num maxDistance = this.setting(new BaseSetting.Num("Max distance", 800.0, 100.0, 3000.0, 100.0));
   private final BaseSetting.Bool flatFloor = this.setting(new BaseSetting.Bool("Flat at world bottom", true));
   private final BaseSetting.Bool atBase = this.setting(new BaseSetting.Bool("Marker at base height", true));
   private final BaseSetting.Bool indicator = this.setting(new BaseSetting.Bool("Corner indicator", true));
   private final BaseSetting.Num baseAt = this.setting(new BaseSetting.Num("Base indicator at %", 50.0, 20.0, 95.0, 5.0));
   private final BaseSetting.Bool hoverInfo = this.setting(new BaseSetting.Bool("Hover info", true));
   private final BaseSetting.Bool chatAlert = this.setting(new BaseSetting.Bool("Chat alert", true));
   private final BaseSetting.Bool soundAlert = this.setting(new BaseSetting.Bool("Alert sound", false));
   private final BaseSetting.Num alertAt = this.setting(new BaseSetting.Num("Alert at %", 60.0, 20.0, 95.0, 5.0));
   private final BaseSetting.Bool flagPlayers = this.setting(new BaseSetting.Bool("Flag live players", true));
   private final BaseSetting.Bool ignoreFriends = this.setting(new BaseSetting.Bool("Ignore friends", true));
   private final BaseSetting.Bool playerChat = this.setting(new BaseSetting.Bool("Player chat alert", true));
   private final BaseSetting.Bool playerSound = this.setting(new BaseSetting.Bool("Player alert sound", true));
   private final BaseSetting.Num playerKeep = this.setting(new BaseSetting.Num("Player flag time (s)", 120.0, 10.0, 600.0, 10.0));
   private final BaseSetting.Bool ignoreStructures = this.setting(new BaseSetting.Bool("Ignore structures", true));
   private final BaseSetting.Bool regionMap = this.setting(new BaseSetting.Bool("Region map", true));
   private final BaseSetting.Num mapRadius = this.setting(new BaseSetting.Num("Map radius (chunks)", 12.0, 4.0, 24.0, 2.0));
   private final BaseSetting.Num mapCell = this.setting(new BaseSetting.Num("Map cell size", 4.0, 2.0, 8.0, 1.0));
   private final BaseSetting.Bool tracerBest = this.setting(new BaseSetting.Bool("Tracer to best", false));
   private final BaseSetting.Bool machines = this.setting(new BaseSetting.Bool("Sig: machines", true));
   private final BaseSetting.Bool storage = this.setting(new BaseSetting.Bool("Sig: storage", true));
   private final BaseSetting.Bool farming = this.setting(new BaseSetting.Bool("Sig: farming", true));
   private final BaseSetting.Bool placed = this.setting(new BaseSetting.Bool("Sig: built blocks", true));
   private final BaseSetting.Bool light = this.setting(new BaseSetting.Bool("Sig: torches", true));
   private final BaseSetting.Bool entities = this.setting(new BaseSetting.Bool("Sig: frames/mobs", true));
   private final BaseSetting.Bool growth = this.setting(new BaseSetting.Bool("Sig: old growth", true));
   private final BaseSetting.Bool redstone = this.setting(new BaseSetting.Bool("Sig: redstone", true));
   private final BaseSetting.Bool portals = this.setting(new BaseSetting.Bool("Sig: portals", true));
   private final BaseSetting.Bool decor = this.setting(new BaseSetting.Bool("Sig: crafted/decor", true));
   private final BaseSetting.Bool pets = this.setting(new BaseSetting.Bool("Sig: pets/leashed", true));
   private final BaseSetting.Num wMachines = this.setting(new BaseSetting.Num("Weight: machines %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wStorage = this.setting(new BaseSetting.Num("Weight: storage %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wFarming = this.setting(new BaseSetting.Num("Weight: farming %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wPlaced = this.setting(new BaseSetting.Num("Weight: built blocks %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wLight = this.setting(new BaseSetting.Num("Weight: torches %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wEntities = this.setting(new BaseSetting.Num("Weight: frames/mobs %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wGrowth = this.setting(new BaseSetting.Num("Weight: old growth %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wRedstone = this.setting(new BaseSetting.Num("Weight: redstone %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wPortals = this.setting(new BaseSetting.Num("Weight: portals %", 100.0, 0.0, 200.0, 10.0));
   private final BaseSetting.Num wDecor = this.setting(new BaseSetting.Num("Weight: crafted/decor %", 100.0, 0.0, 200.0, 10.0));
   private static final int LIVE = -13051393;
   private static final double LIVE_RELIABILITY = 0.6;
   private static final int FILL_NEAREST = 24;
   private final Map<Block, SusChunkFinder.Sig> classes = new HashMap<>();
   private final Map<Block, Integer> markers = new HashMap<>();
   private final Map<Long, SusChunkFinder.Info> infos = new HashMap<>();
   private Map<Long, SusChunkFinder.Info> fresh = new HashMap<>();
   private volatile List<SusChunkFinder.Info> display = List.of();
   private final Set<Long> alerted = new HashSet<>();
   private final Set<Long> mineChunks = new HashSet<>();
   private final Set<Long> trialChunks = new HashSet<>();
   private final List<long[]> queue = new ArrayList<>();
   private final Map<Long, WeakReference<WorldChunk>> scanned = new HashMap<>();
   private static SusChunkFinder instance;
   private final Map<Long, Long> scannedAt = new HashMap<>();
   private long scanTick;
   private WorldChunk activeChunk;
   private SusChunkFinder.Info activeInfo;
   private int sectionCursor;
   private int queuePos;
   private int timer;
   private World lastWorld;
   private final double[] o = new double[2];
   private final double[] bx = new double[6];
   private final Map<Long, SusChunkFinder.Spot> liveSpots = new HashMap<>();
   private final Map<UUID, Long> seenAt = new HashMap<>();
   private final HudPanel pProgress = new HudPanel(this, "Sus scan");
   private final HudPanel pMap = new HudPanel(this, "Sus region map");
   private final HudPanel pIndicator = new HudPanel(this, "Sus indicator");
   private long stamp = Long.MIN_VALUE;
   private long passStart;
   private long lastPassMs;
   private int skipped;
   private static final String[] COMPASS = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
   private static final double AIM_PX = 16.0;
   private List<SusChunkFinder.Vis> curVis = List.of();
   private SusChunkFinder.Vis curHover;
   private float tipT;
   private SusChunkFinder.Vis tipVis;
   private long tipNanos;
   private boolean tooltipErrorShown;

   private static boolean isTrial(int m) {
      return (m & 128) != 0 || (m & 256) != 0 && (m & 512) != 0;
   }

   private static boolean isMine(int m) {
      boolean web = (m & 1) != 0;
      boolean rail = (m & 2) != 0;
      boolean wood = (m & 8) != 0;
      boolean fence = (m & 16) != 0;
      boolean deepWood = (m & 1024) != 0;
      boolean deepFence = (m & 2048) != 0;
      return web && (rail || wood || fence) || rail && wood && fence || deepWood && deepFence || rail && (deepWood || deepFence);
   }

   public static void invalidate(BlockPos pos) {
      if (instance != null && instance.isEnabled()) {
         instance.scanned.remove(ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4));
         if (instance.activeChunk != null && instance.activeChunk.getPos().equals(new ChunkPos(pos))) {
            instance.activeChunk = null;
            instance.activeInfo = null;
         }
      }
   }

   @Override
   public List<HudElement> hudElements() {
      List<HudElement> l = new ArrayList<>();
      if (this.progress.value()) {
         l.add(this.pProgress);
      }

      if (this.regionMap.value()) {
         l.add(this.pMap);
      }

      if (this.indicator.value()) {
         l.add(this.pIndicator);
      }

      return l;
   }

   public SusChunkFinder() {
      super("Sus Chunk Finder", "Scores chunks by how much a player has built in them", Category.RENDER);
      instance = this;

      for (Block b : Registries.BLOCK) {
         String p = Registries.BLOCK.getId(b).getPath();
         SusChunkFinder.Sig s = classify(p);
         if (s != null) {
            this.classes.put(b, s);
         }

         int bits = 0;
         if (s == SusChunkFinder.Sig.MACHINE
            || s == SusChunkFinder.Sig.FARM
            || s == SusChunkFinder.Sig.LIGHT
            || s == SusChunkFinder.Sig.REDSTONE
            || s == SusChunkFinder.Sig.PORTAL) {
            bits |= 32;
         }

         if (s == SusChunkFinder.Sig.PLACED) {
            bits |= !p.endsWith("_planks") && !p.endsWith("_trapdoor") && !p.endsWith("_fence") ? 32 : 64;
         }

         if (p.equals("cobweb")) {
            bits |= 1;
         }

         if (p.endsWith("rail")) {
            bits |= 2;
         }

         if (STRUCT_IDS.contains(p)) {
            bits |= 4;
         }

         if (p.equals("trial_spawner") || p.equals("vault") || p.equals("heavy_core")) {
            bits |= 128;
         }

         if (p.contains("tuff_brick") || p.startsWith("polished_tuff") || p.startsWith("chiseled_tuff")) {
            bits |= 256;
         }

         if (p.contains("copper_bulb")
            || p.contains("copper_grate")
            || p.contains("copper_door")
            || p.contains("copper_trapdoor")
            || p.contains("chiseled_copper")) {
            bits |= 512;
         }

         if (p.equals("oak_planks") || p.equals("dark_oak_planks")) {
            bits |= 8;
         }

         if (p.equals("oak_fence") || p.equals("dark_oak_fence")) {
            bits |= 16;
         }

         if (bits != 0) {
            this.markers.put(b, bits);
         }
      }

      this.classes.put(Blocks.AMETHYST_CLUSTER, SusChunkFinder.Sig.GROWTH);
   }

   private static SusChunkFinder.Sig classify(String p) {
      if (MACHINE_IDS.contains(p)) {
         return SusChunkFinder.Sig.MACHINE;
      } else if (REDSTONE_IDS.contains(p) || p.endsWith("_button") || p.endsWith("_pressure_plate")) {
         return SusChunkFinder.Sig.REDSTONE;
      } else if (p.equals("nether_portal")) {
         return SusChunkFinder.Sig.PORTAL;
      } else if (DECOR_IDS.contains(p)
         || p.startsWith("stripped_")
         || p.endsWith("_candle")
         || p.equals("candle")
         || p.endsWith("_skull")
         || p.endsWith("_head")
         || p.endsWith("_carpet")) {
         return SusChunkFinder.Sig.DECOR;
      } else if (FARM_IDS.contains(p)) {
         return SusChunkFinder.Sig.FARM;
      } else if (PLACED_IDS.contains(p)
         || p.endsWith("planks")
         || p.endsWith("_bed")
         || p.endsWith("_wool")
         || p.endsWith("_concrete")
         || p.endsWith("glazed_terracotta")
         || p.endsWith("_door")
         || p.endsWith("_trapdoor")
         || p.endsWith("_sign")
         || p.endsWith("_fence_gate")
         || p.endsWith("_fence") && !p.startsWith("nether_brick")
         || p.endsWith("_stained_glass")
         || p.endsWith("_stained_glass_pane")
         || p.endsWith("_banner")) {
         return SusChunkFinder.Sig.PLACED;
      } else {
         return !p.endsWith("torch")
               && !p.endsWith("lantern")
               && !p.equals("glowstone")
               && !p.equals("shroomlight")
               && !p.equals("end_rod")
               && !p.equals("campfire")
               && !p.equals("soul_campfire")
            ? null
            : SusChunkFinder.Sig.LIGHT;
      }
   }

   private double weight(SusChunkFinder.Sig s) {
      return switch (s) {
         case MACHINE -> this.wMachines.value();
         case STORAGE -> this.wStorage.value();
         case FARM -> this.wFarming.value();
         case PLACED -> this.wPlaced.value();
         case LIGHT -> this.wLight.value();
         case ENTITY -> this.wEntities.value();
         case GROWTH -> this.wGrowth.value();
         case REDSTONE -> this.wRedstone.value();
         case PORTAL -> this.wPortals.value();
         case DECOR -> this.wDecor.value();
      } / 100.0;
   }

   private boolean on(SusChunkFinder.Sig s) {
      return switch (s) {
         case MACHINE -> this.machines.value();
         case STORAGE -> this.storage.value();
         case FARM -> this.farming.value();
         case PLACED -> this.placed.value();
         case LIGHT -> this.light.value();
         case ENTITY -> this.entities.value();
         case GROWTH -> this.growth.value();
         case REDSTONE -> this.redstone.value();
         case PORTAL -> this.portals.value();
         case DECOR -> this.decor.value();
      };
   }

   @Override
   public void onEnable() {
      this.timer = 1000;
   }

   @Override
   public void onDisable() {
      this.activeChunk = null;
      this.activeInfo = null;
      this.scannedAt.clear();
      this.lastWorld = null;
      Finds.set("Base", List.of());
      this.infos.clear();
      this.fresh = new HashMap<>();
      this.display = List.of();
      this.alerted.clear();
      this.mineChunks.clear();
      this.trialChunks.clear();
      this.scanned.clear();
      this.queue.clear();
      this.queuePos = 0;
      this.liveSpots.clear();
      this.seenAt.clear();
   }

   @Override
   public void onTick() {
      this.scanTick++;
      if (mc.world != null && mc.player != null) {
         if (mc.world != this.lastWorld) {
            this.lastWorld = mc.world;
            this.activeChunk = null;
            this.activeInfo = null;
            this.scannedAt.clear();
            this.infos.clear();
            this.fresh = new HashMap<>();
            this.display = List.of();
            this.alerted.clear();
            this.mineChunks.clear();
            this.trialChunks.clear();
            this.scanned.clear();
            this.queue.clear();
            this.queuePos = 0;
            this.liveSpots.clear();
            this.seenAt.clear();
            this.timer = 1000;
         }

         long st = this.settingsStamp();
         if (st != this.stamp) {
            this.stamp = st;
            this.rebuildDisplay();
            if (this.queuePos >= this.queue.size()) {
               this.timer = 1000;
            }
         }

         this.tickLive();
         if (this.queuePos >= this.queue.size()) {
            if (++this.timer < this.passDelay.intValue()) {
               return;
            }

            this.timer = 0;
            this.beginPass();
            if (this.queue.isEmpty()) {
               return;
            }
         }

         int speed = this.scanSpeed.intValue();

         for (int n = 0; n < speed && this.queuePos < this.queue.size() && !ScanBudget.exhausted(); n++) {
            long[] c = this.queue.get(this.queuePos);
            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk((int)c[0], (int)c[1], false);
            if (chunk != null) {
               SusChunkFinder.Info i = this.scanChunk(chunk);
               if (i == null) {
                  break;
               }

               this.fresh.put(i.key(), i);
               this.scanned.put(i.key(), new WeakReference<>(chunk));
               this.scannedAt.put(i.key(), this.scanTick);
            } else {
               this.skipped++;
            }

            this.queuePos++;
         }

         if (this.queuePos >= this.queue.size()) {
            this.finishPass();
         }
      }
   }

   private long settingsStamp() {
      long h = 17L;

      // The stamp only has to change when a setting does; the client's own setting type
      // hashes that for us, so this walks those rather than unwrapping each wrapper.
      for (com.blacklist.module.setting.Setting<?> setting : this.getSettings()) {
         Object value = setting.getValue();
         long v = value instanceof Number number ? Double.doubleToLongBits(number.doubleValue())
                 : value instanceof Boolean flag ? (flag ? 1L : 0L)
                 : value == null ? 0L : value.hashCode();
         h = h * 31L + v;
      }

      return h;
   }

   private void beginPass() {
      this.queue.clear();
      this.queuePos = 0;
      this.fresh = new HashMap<>();
      this.passStart = System.nanoTime();
      this.skipped = 0;
      ChunkPos cp = mc.player.getChunkPos();
      int rad = this.range.intValue();
      ClientChunkManager cm = mc.world.getChunkManager();
      Predicate<Long> outside = k -> Math.abs(ChunkPos.getPackedX(k) - cp.x) > rad + 2 || Math.abs(ChunkPos.getPackedZ(k) - cp.z) > rad + 2;
      this.infos.keySet().removeIf(outside);
      this.alerted.removeIf(outside);
      this.mineChunks.removeIf(outside);
      this.trialChunks.removeIf(outside);
      this.scanned.keySet().removeIf(outside);
      this.scannedAt.keySet().removeIf(k -> !this.scanned.containsKey(k));
      if (this.skipScanned.value()) {
         this.scanned.keySet().removeIf(k -> cm.getWorldChunk(ChunkPos.getPackedX(k), ChunkPos.getPackedZ(k), false) == null);
      } else {
         this.scanned.clear();
      }

      for (int dx = -rad; dx <= rad; dx++) {
         for (int dz = -rad; dz <= rad; dz++) {
            int x = cp.x + dx;
            int z = cp.z + dz;
            if (this.skipScanned.value()) {
               WorldChunk loaded = cm.getWorldChunk(x, z, false);
               WeakReference<WorldChunk> seen = this.scanned.get(ChunkPos.toLong(x, z));
               if (loaded != null && seen != null && seen.get() == loaded && this.scanTick - this.scannedAt.getOrDefault(ChunkPos.toLong(x, z), 0L) < 600L) {
                  continue;
               }
            }

            this.queue.add(new long[]{x, z});
         }
      }

      this.queue
         .sort(
            (a, b) -> Long.compare((a[0] - cp.x) * (a[0] - cp.x) + (a[1] - cp.z) * (a[1] - cp.z), (b[0] - cp.x) * (b[0] - cp.x) + (b[1] - cp.z) * (b[1] - cp.z))
         );
   }

   private boolean interesting(BlockState s) {
      Block b = s.getBlock();
      return this.classes.containsKey(b) || this.markers.containsKey(b) || b == Blocks.KELP || ActivityClues.kind(s) != null;
   }

   private SusChunkFinder.Info scanChunk(WorldChunk chunk) {
      if (this.activeChunk != chunk) {
         this.activeChunk = chunk;
         this.activeInfo = new SusChunkFinder.Info(chunk.getPos().x, chunk.getPos().z);
         this.sectionCursor = 0;
      }

      SusChunkFinder.Info info = this.activeInfo;
      int baseX = chunk.getPos().getStartX();
      int baseZ = chunk.getPos().getStartZ();
      ChunkSection[] sections = chunk.getSectionArray();

      while (this.sectionCursor < sections.length) {
         if (ScanBudget.exhausted()) {
            return null;
         }

         int i = this.sectionCursor++;
         ChunkSection sec = sections[i];
         if (sec != null && !sec.isEmpty() && sec.hasAny(this::interesting)) {
            int baseY = chunk.getBottomSectionCoord() + i << 4;

            for (int x = 0; x < 16; x++) {
               for (int y = 0; y < 16; y++) {
                  for (int z = 0; z < 16; z++) {
                     BlockState st = sec.getBlockState(x, y, z);
                     if (!st.isAir()) {
                        info.donutActivity.add(st);
                        Block b = st.getBlock();
                        Integer mk = this.markers.get(b);
                        if (mk != null) {
                           info.markers = info.markers | mk;
                           if (baseY + y < 50) {
                              if ((mk & 8) != 0) {
                                 info.markers |= 1024;
                              }

                              if ((mk & 16) != 0) {
                                 info.markers |= 2048;
                              }
                           }
                        }

                        SusChunkFinder.Sig sg = this.classes.get(b);
                        if (b == Blocks.KELP && st.contains(Properties.AGE_25) && (Integer)st.get(Properties.AGE_25) >= 25) {
                           sg = SusChunkFinder.Sig.GROWTH;
                        }

                        if (sg != null) {
                           int wy = baseY + y;
                           double c = 1.0;
                           if (sg != SusChunkFinder.Sig.LIGHT || wy < 55) {
                              if (sg == SusChunkFinder.Sig.FARM && wy < 45) {
                                 c = 2.0;
                              }

                              info.add(sg, c, baseX + x + 0.5, wy + 0.5, baseZ + z + 0.5);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      int beeActivity = info.donutActivity.score();
      if (beeActivity > 0) {
         info.add(SusChunkFinder.Sig.FARM, beeActivity, baseX + 8, mc.world.getBottomY() + 1, baseZ + 8);
         info.rows.add(new String[]{"+" + beeActivity, info.donutActivity.evidence() + " · " + info.donutActivity.context()});
      }

      int stores = 0;
      int spawners = 0;
      List<BlockEntity> storeList = new ArrayList<>();

      for (BlockEntity be : chunk.getBlockEntities().values()) {
         if (be instanceof MobSpawnerBlockEntity) {
            spawners++;
         } else {
            boolean store = be instanceof ChestBlockEntity
               || be instanceof BarrelBlockEntity
               || be instanceof ShulkerBoxBlockEntity
               || be instanceof EnderChestBlockEntity;
            if (store) {
               BlockState st = be.getCachedState();
               if (!st.contains(ChestBlock.CHEST_TYPE) || st.get(ChestBlock.CHEST_TYPE) != ChestType.RIGHT) {
                  stores++;
                  storeList.add(be);
               }
            }
         }
      }

      if (spawners <= 0 || stores > 2) {
         for (BlockEntity bex : storeList) {
            info.add(SusChunkFinder.Sig.STORAGE, 1.0, bex.getPos().getX() + 0.5, bex.getPos().getY() + 0.5, bex.getPos().getZ() + 0.5);
         }
      }

      if ((info.markers & 32) == 0 && ((info.markers & 64) != 0 || stores > 0) && info.counts[SusChunkFinder.Sig.STORAGE.ordinal()] <= 2.0) {
         RegistryEntry<Biome> biome = mc.world.getBiome(new BlockPos(baseX + 8, 62, baseZ + 8));
         info.shipRaw = biome.isIn(BiomeTags.IS_OCEAN) || biome.isIn(BiomeTags.IS_BEACH);
      }

      this.activeChunk = null;
      this.activeInfo = null;
      return info;
   }

   private void finishPass() {
      this.lastPassMs = (System.nanoTime() - this.passStart) / 1000000L;

      for (Entity e : mc.world.getEntities()) {
         double w = 0.0;
         if (!(e instanceof ItemFrameEntity) && !(e instanceof ArmorStandEntity) && !(e instanceof PaintingEntity)) {
            if (this.pets.value()
               && (
                  e instanceof TameableEntity t && t.isTamed() || e instanceof AbstractHorseEntity h && h.isTame() || e instanceof MobEntity m && m.isLeashed()
               )) {
               w = 2.0;
            } else if (e instanceof LivingEntity && !(e instanceof PlayerEntity)) {
               if (e.hasCustomName()) {
                  w = 1.5;
               } else if (e instanceof AnimalEntity || e instanceof VillagerEntity) {
                  w = 0.5;
               }
            }
         } else {
            w = 1.5;
         }

         if (w != 0.0) {
            SusChunkFinder.Info i = this.fresh.get(ChunkPos.toLong(e.getBlockX() >> 4, e.getBlockZ() >> 4));
            if (i != null) {
               i.add(SusChunkFinder.Sig.ENTITY, w, e.getX(), e.getY(), e.getZ());
            }
         }
      }

      Set<Long> newStructure = new HashSet<>();

      for (SusChunkFinder.Info i : this.fresh.values()) {
         if (isMine(i.markers)) {
            if (this.mineChunks.add(i.key())) {
               newStructure.add(i.key());
            }
         } else {
            this.mineChunks.remove(i.key());
         }

         if (isTrial(i.markers)) {
            if (this.trialChunks.add(i.key())) {
               newStructure.add(i.key());
            }
         } else {
            this.trialChunks.remove(i.key());
         }
      }

      for (SusChunkFinder.Info i : this.fresh.values()) {
         this.rate(i);
         if (i.own >= 0.12) {
            this.infos.put(i.key(), i);
         } else {
            this.infos.remove(i.key());
         }
      }

      if (!newStructure.isEmpty()) {
         List<SusChunkFinder.Info> redo = new ArrayList<>();

         for (SusChunkFinder.Info o : this.infos.values()) {
            if (!this.fresh.containsKey(o.key())) {
               for (long k : newStructure) {
                  if (Math.abs(o.cx - (int)k) <= 2 && Math.abs(o.cz - (int)(k >>> 32)) <= 2) {
                     redo.add(o);
                     break;
                  }
               }
            }
         }

         for (SusChunkFinder.Info ox : redo) {
            this.rate(ox);
            if (ox.own >= 0.12) {
               this.infos.put(ox.key(), ox);
            } else {
               this.infos.remove(ox.key());
            }
         }
      }

      this.fresh = new HashMap<>();
      this.rebuildDisplay();
      List<SusChunkFinder.Info> sorted = this.display;
      int sent = 0;

      for (SusChunkFinder.Info ix : sorted) {
         int pct = (int)Math.round(ix.pct * 100.0);
         if (pct < this.alertAt.intValue() || !this.chatAlert.value() && !this.soundAlert.value()) {
            break;
         }

         if (ix.live == null && !this.alerted.contains(ix.key())) {
            if (sent >= 3) {
               break;
            }

            this.alerted.add(ix.key());
            sent++;
            if (this.chatAlert.value()) {
               mc.player
                  .sendMessage(
                     Text.literal("[Sus Chunk] ")
                        .formatted(Formatting.GOLD)
                        .append(
                           Text.literal(
                                 "Base score "
                                    + pct
                                    + "/100 near "
                                    + (int)ix.midX()
                                    + ", "
                                    + (int)ix.midZ()
                                    + (ix.reasons.isEmpty() ? "" : " (" + ix.reasons + ")")
                              )
                              .formatted(Formatting.YELLOW)
                        ),
                     false
                  );
            }

            if (this.soundAlert.value()) {
               mc.player.playSound(ALERT, 1.0F, 1.0F);
            }
         }
      }
   }

   private void tickLive() {
      if (!this.flagPlayers.value()) {
         if (!this.liveSpots.isEmpty()) {
            this.liveSpots.clear();
            this.seenAt.clear();
            this.rebuildDisplay();
         }
      } else {
         long now = System.currentTimeMillis();
         long keep = (long)this.playerKeep.value() * 1000L;
         boolean changed = false;

         for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player && !p.isSpectator() && (!this.ignoreFriends.value() || !Friends.is(p))) {
               String name = p.getName().getString();
               long key = ChunkPos.toLong(p.getBlockX() >> 4, p.getBlockZ() >> 4);
               SusChunkFinder.Spot sp = this.liveSpots.get(key);
               if (sp == null) {
                  this.liveSpots.put(key, new SusChunkFinder.Spot(name, p.getX(), p.getY(), p.getZ(), now));
                  changed = true;
               } else {
                  sp.name = name;
                  sp.x = p.getX();
                  sp.y = p.getY();
                  sp.z = p.getZ();
                  sp.last = now;
               }

               Long prev = this.seenAt.get(p.getUuid());
               if (prev == null || now - prev > keep) {
                  this.notifyPlayer(name, p.getX(), p.getY(), p.getZ());
               }

               this.seenAt.put(p.getUuid(), now);
            }
         }

         Iterator<SusChunkFinder.Spot> it = this.liveSpots.values().iterator();

         while (it.hasNext()) {
            if (now - it.next().last > keep) {
               it.remove();
               changed = true;
            }
         }

         this.seenAt.values().removeIf(t -> now - t > keep);
         if (changed) {
            this.rebuildDisplay();
         }
      }
   }

   private void notifyPlayer(String name, double x, double y, double z) {
      double dx = x - mc.player.getX();
      double dz = z - mc.player.getZ();
      long dist = Math.round(Math.sqrt(dx * dx + dz * dz));
      if (this.playerChat.value()) {
         mc.player
            .sendMessage(
               Text.literal("[Sus Chunk] ")
                  .formatted(Formatting.AQUA)
                  .append(
                     Text.literal(
                           "LIVE PLAYER "
                              + name
                              + " at "
                              + (int)x
                              + ", "
                              + (int)z
                              + " (chunk "
                              + ((int)Math.floor(x) >> 4)
                              + ", "
                              + ((int)Math.floor(z) >> 4)
                              + ", "
                              + dist
                              + "m away)"
                        )
                        .formatted(Formatting.WHITE)
                  ),
               false
            );
      }

      if (this.playerSound.value()) {
         mc.player.playSound(ALERT, 1.0F, 1.0F);
      }
   }

   private void rebuildDisplay() {
      Map<Long, SusChunkFinder.Info> all = new HashMap<>(this.infos);

      for (Entry<Long, SusChunkFinder.Spot> e : this.liveSpots.entrySet()) {
         all.computeIfAbsent(e.getKey(), k -> {
            SusChunkFinder.Info ix = new SusChunkFinder.Info(ChunkPos.getPackedX(k), ChunkPos.getPackedZ(k));
            ix.hx = e.getValue().x;
            ix.hy = e.getValue().y;
            ix.hz = e.getValue().z;
            ix.hw = 1.0;
            return ix;
         });
      }

      for (SusChunkFinder.Info i : all.values()) {
         this.rate(i);
      }

      for (SusChunkFinder.Info i : all.values()) {
         double none = 1.0 - i.own;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (dx != 0 || dz != 0) {
                  SusChunkFinder.Info n = all.get(ChunkPos.toLong(i.cx + dx, i.cz + dz));
                  if (n != null) {
                     none *= 1.0 - 0.35 * n.own;
                  }
               }
            }
         }

         i.pct = Math.min(0.99, 1.0 - none);
      }

      List<SusChunkFinder.Info> sorted = new ArrayList<>(all.values());
      sorted.sort((a, b) -> Double.compare(b.pct, a.pct));
      this.display = sorted;
      this.publish(sorted);
   }

   private void publish(List<SusChunkFinder.Info> sorted) {
      List<Finds.Find> out = new ArrayList<>();
      double py = mc.player != null ? mc.player.getY() : 64.0;

      for (SusChunkFinder.Info i : sorted) {
         int pct = (int)Math.round(i.pct * 100.0);
         if (i.live != null || pct >= this.minPercent.intValue()) {
            if (out.size() >= 100) {
               break;
            }

            String label = (i.live != null ? "Player " + i.live.name : pct + "% base") + (i.reasons.isEmpty() ? "" : " (" + i.reasons + ")");
            out.add(new Finds.Find("Base", label, (int)i.midX(), (int)i.midY(py), (int)i.midZ(), pct));
         }
      }

      Finds.set("Base", out);
   }

   private void rate(SusChunkFinder.Info i) {
      boolean mine = isMine(i.markers);

      for (int dx = -2; dx <= 2 && !mine; dx++) {
         for (int dz = -2; dz <= 2 && !mine; dz++) {
            if (this.mineChunks.contains(ChunkPos.toLong(i.cx + dx, i.cz + dz))) {
               mine = true;
            }
         }
      }

      boolean trial = isTrial(i.markers);

      for (int dx = -2; dx <= 2 && !trial; dx++) {
         for (int dzx = -2; dzx <= 2 && !trial; dzx++) {
            if (this.trialChunks.contains(ChunkPos.toLong(i.cx + dx, i.cz + dzx))) {
               trial = true;
            }
         }
      }

      i.trial = this.ignoreStructures.value() && trial;
      i.mine = this.ignoreStructures.value() && mine;
      i.ship = this.ignoreStructures.value() && i.shipRaw;
      i.structure = this.ignoreStructures.value() && (mine || trial || i.ship || (i.markers & 4) != 0);
      double none = 1.0;
      SusChunkFinder.Sig[] all = SusChunkFinder.Sig.values();
      double[] contrib = new double[all.length];

      for (SusChunkFinder.Sig s : all) {
         if (this.on(s)) {
            boolean zero = i.trial && s != SusChunkFinder.Sig.FARM && s != SusChunkFinder.Sig.PORTAL && s != SusChunkFinder.Sig.GROWTH
               || i.mine && (s == SusChunkFinder.Sig.PLACED || s == SusChunkFinder.Sig.LIGHT || s == SusChunkFinder.Sig.DECOR)
               || i.ship && (s == SusChunkFinder.Sig.PLACED || s == SusChunkFinder.Sig.STORAGE || s == SusChunkFinder.Sig.DECOR);
            double scale = zero ? 0.0 : (i.structure ? s.structScale : 1.0);
            double c = i.counts[s.ordinal()] * scale;
            double p = Math.min(0.99, s.reliability * this.weight(s) * (1.0 - Math.exp(-c / s.k)));
            contrib[s.ordinal()] = p;
            none *= 1.0 - p;
         }
      }

      i.live = this.liveSpots.get(i.key());
      if (i.live != null) {
         none *= 0.4;
      }

      i.own = 1.0 - none;
      i.rows.clear();
      StringBuilder sb = new StringBuilder();
      boolean[] used = new boolean[all.length];
      int shown = 0;
      i.signals = 0;

      for (int n = 0; n < all.length; n++) {
         int best = -1;

         for (int k = 0; k < all.length; k++) {
            if (!used[k] && contrib[k] >= 0.04 && (best < 0 || contrib[k] > contrib[best])) {
               best = k;
            }
         }

         if (best < 0) {
            break;
         }

         used[best] = true;
         i.signals++;
         long cnt = Math.round(i.counts[best]);
         i.rows.add(new String[]{"+" + Math.round(contrib[best] * 100.0), all[best].label + " " + cnt});
         if (contrib[best] >= 0.08 && shown++ < 3) {
            if (sb.length() > 0) {
               sb.append(" | ");
            }

            sb.append(all[best].label).append(' ').append(cnt);
         }
      }

      if (i.live != null) {
         i.rows.add(0, new String[]{"+" + Math.round(60.0), "live player  " + i.live.name});
         sb.insert(0, "player " + i.live.name + (sb.length() > 0 ? " | " : ""));
      }

      if (i.structure) {
         String t = i.trial ? "trail chamber" : (i.mine ? "near mineshaft" : (i.ship ? "shipwreck?" : "near structure?"));
         i.rows.add(new String[]{"-", t + " (discounted)"});
         sb.append(sb.length() > 0 ? " | " : "").append(t);
      }

      i.reasons = sb.toString();
   }

   private double markerY(SusChunkFinder.Info i, double py) {
      if (this.atBase.value() && i.hw > 0.0) {
         return i.midY(py);
      } else {
         return this.flatFloor.value() ? mc.world.getBottomY() + 0.05 : Math.floor(py) + 0.02;
      }
   }

   private static String compass(double dx, double dz) {
      double a = Math.toDegrees(Math.atan2(dx, -dz));
      return COMPASS[(int)Math.round((a % 360.0 + 360.0) % 360.0 / 45.0) % 8];
   }

   private static int colorOf(SusChunkFinder.Info i, int pct) {
      return i.live != null ? -13051393 : (Look.accentOverride ? Look.ACCENT : tierColor(pct));
   }

   @Override
   public void onWorld() {
      this.curVis = List.of();
      this.curHover = null;
      List<SusChunkFinder.Info> list = this.display;
      if (!list.isEmpty()) {
         Vec3d c = Projector.camPos;
         double maxD = this.maxDistance.value();
         double max2 = maxD * maxD;
         int min = this.minPercent.intValue();
         int limit = this.maxHighlights.intValue();
         double py = mc.player.getY();
         List<SusChunkFinder.Vis> vis = new ArrayList<>();

         for (SusChunkFinder.Info i : list) {
            int pct = (int)Math.round(i.pct * 100.0);
            if (i.live != null || pct >= min) {
               double dx = i.midX() - c.x;
               double dy = i.midY(py) - c.y;
               double dz = i.midZ() - c.z;
               double d2 = dx * dx + dy * dy + dz * dz;
               if (!(d2 > max2)) {
                  vis.add(new SusChunkFinder.Vis(i, pct, Math.sqrt(d2)));
               }
            }
         }

         if (!vis.isEmpty()) {
            vis.sort((a, b) -> Double.compare(a.dist, b.dist));
            if (vis.size() > limit) {
               List<SusChunkFinder.Vis> keep = new ArrayList<>();
               List<SusChunkFinder.Vis> rest = new ArrayList<>();

               for (SusChunkFinder.Vis v : vis) {
                  (v.info.live != null ? keep : rest).add(v);
               }

               rest.sort((a, b) -> Double.compare(b.pct, a.pct));

               for (int k = 0; k < rest.size() && keep.size() < limit; k++) {
                  keep.add(rest.get(k));
               }

               keep.sort((a, b) -> Double.compare(a.dist, b.dist));
               vis = keep;
            }

            SusChunkFinder.Vis hover = null;
            if (this.hoverInfo.value() && mc.currentScreen == null) {
               double bestKey = Double.MAX_VALUE;
               double scx = Projector.width() / 2.0;
               double scy = Projector.height() / 2.0;
               double bottom = mc.world.getBottomY();
               double top = bottom + mc.world.getHeight();
               double[] sp = new double[2];

               for (SusChunkFinder.Vis v : vis) {
                  double key = Double.MAX_VALUE;
                  if (Projector.project(v.info.midX(), this.markerY(v.info, py), v.info.midZ(), sp)) {
                     double pd = Math.hypot(sp[0] - scx, sp[1] - scy);
                     if (pd <= 16.0) {
                        key = pd;
                     }
                  }

                  if (key == Double.MAX_VALUE) {
                     v.info.box(this.bx, py);
                     double t = Projector.rayBox(this.bx[0], this.bx[1], this.bx[2], this.bx[3], this.bx[4], this.bx[5], maxD);
                     if (t >= 0.0) {
                        key = 1000.0 + (t == 0.0 ? 1000000.0 + v.dist : t);
                     }
                  }

                  if (key == Double.MAX_VALUE) {
                     double x0 = v.info.cx * 16.0;
                     double z0 = v.info.cz * 16.0;
                     double t = Projector.rayBox(x0, bottom, z0, x0 + 16.0, top, z0 + 16.0, maxD);
                     if (t >= 0.0) {
                        key = 1.0E8 + (t == 0.0 ? 1000000.0 + v.dist : t);
                     }
                  }

                  if (key < bestKey) {
                     bestKey = key;
                     hover = v;
                  }
               }
            }

            this.curVis = vis;
            this.curHover = hover;

            for (int k = vis.size() - 1; k >= 0; k--) {
               SusChunkFinder.Vis v = vis.get(k);
               boolean hot = v == hover;
               int col = colorOf(v.info, v.pct);
               double y = this.markerY(v.info, py);
               double x0 = v.info.cx * 16.0;
               double z0 = v.info.cz * 16.0;
               WorldGfx.glowSquare(x0, z0, x0 + 16.0, z0 + 16.0, y, Look.withAlpha(col, hot ? 255 : 192), 0, hot ? 2 : 1);
               WorldGfx.glowDot(v.info.midX(), y, v.info.midZ(), Look.withAlpha(col, 255));
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      this.hudBody(g);
      this.tickTooltip(g, mc.textRenderer, this.curHover);
   }

   private void hudBody(DrawContext g) {
      boolean editing = HudEditScreen.editing();
      if (this.progress.value() && mc.world != null) {
         this.drawProgress(g);
      }

      List<SusChunkFinder.Info> list = this.display;
      if (list.isEmpty()) {
         if (editing && mc.player != null) {
            if (this.regionMap.value()) {
               this.drawMap(g, list);
            }

            if (this.indicator.value()) {
               this.drawIndicator(g, mc.textRenderer, List.of());
            }
         }
      } else {
         if (this.regionMap.value()) {
            this.drawMap(g, list);
         }

         List<SusChunkFinder.Vis> vis = this.curVis;
         if (vis.isEmpty()) {
            if (editing && this.indicator.value()) {
               this.drawIndicator(g, mc.textRenderer, vis);
            }
         } else {
            double py = mc.player.getY();
            TextRenderer tr = mc.textRenderer;

            for (SusChunkFinder.Vis v : vis) {
               if (v.info.live != null) {
                  Projector.projectOrPoint(v.info.live.x, v.info.live.y + 2.3, v.info.live.z, this.o);
                  Look.tagClamped(g, tr, "LIVE " + v.info.live.name + "  " + (int)v.dist + "m", (int)this.o[0], (int)this.o[1] - 14, -13051393);
               }
            }

            if (this.tracerBest.value()) {
               SusChunkFinder.Vis best = null;

               for (SusChunkFinder.Vis vx : vis) {
                  if (best == null || vx.pct > best.pct) {
                     best = vx;
                  }
               }

               if (best != null) {
                  this.tracer(g, best.info.midX(), best.info.midY(py), best.info.midZ(), best.pct);
               }
            }

            if (this.indicator.value()) {
               this.drawIndicator(g, tr, vis);
            }
         }
      }
   }

   private void tickTooltip(DrawContext g, TextRenderer tr, SusChunkFinder.Vis hover) {
      long now = System.nanoTime();
      float dt = this.tipNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - this.tipNanos) / 1.0E9F);
      this.tipNanos = now;
      if (hover != null) {
         if ((this.tipVis == null || this.tipVis.info != hover.info) && (this.tipVis == null || this.tipT <= 0.02F)) {
            this.tipT = 0.0F;
         }

         this.tipVis = hover;
         this.tipT = Math.min(1.0F, this.tipT + dt / 0.16F);
      } else if (this.tipVis != null) {
         this.tipT = Math.max(0.0F, this.tipT - dt / 0.11F);
         if (this.tipT <= 0.0F) {
            this.tipVis = null;
         }
      }

      if (this.tipVis != null && !(this.tipT <= 0.0F)) {
         float t = this.tipT;
         float e = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);

         try {
            this.drawTooltip(g, tr, this.tipVis, e);
         } catch (RuntimeException var10) {
            if (!this.tooltipErrorShown) {
               this.tooltipErrorShown = true;
               mc.player.sendMessage(Text.literal("[Sus Chunk] hover info failed: " + var10), false);
            }
         }
      }
   }

   private static int fade(int argb, float k) {
      return Look.withAlpha(argb, Math.round((argb >>> 24 & 0xFF) * k));
   }

   private void drawProgress(DrawContext g) {
      TextRenderer tr = mc.textRenderer;
      boolean scanning = this.queuePos < this.queue.size();
      double frac = this.queue.isEmpty() ? 1.0 : Math.min(1.0, (double)this.queuePos / this.queue.size());
      String s = "Sus scan "
         + (scanning ? this.queuePos + "/" + this.queue.size() : "idle")
         + (this.skipped > 0 ? "  " + this.skipped + " unloaded" : "")
         + (this.lastPassMs > 0L ? "  last " + String.format("%.1f", this.lastPassMs / 1000.0) + "s" : "");
      int col = this.lastPassMs > 8000L ? -43928 : (this.lastPassMs > 4000L ? -14249 : -11870592);
      int w = SdfText.w(s) + 16;
      this.pProgress.place(4, 18, w, 17);
      int x = this.pProgress.x();
      int y = this.pProgress.y();
      Look.panel(g, x, y, x + w, y + 17, col);
      SdfText.ui(g, s, x + 8, y + 3, -920584, false);
      Look.bar(g, x + 8, y + 13, w - 16, 2, frac, col);
   }

   private void drawIndicator(DrawContext g, TextRenderer tr, List<SusChunkFinder.Vis> vis) {
      SusChunkFinder.Vis player = null;
      SusChunkFinder.Vis base = null;

      for (SusChunkFinder.Vis v : vis) {
         if (v.info.live != null) {
            if (player == null || v.dist < player.dist) {
               player = v;
            }
         } else if (v.pct >= this.baseAt.intValue() && (base == null || v.pct > base.pct)) {
            base = v;
         }
      }

      int rows = (player != null ? 1 : 0) + (base != null ? 1 : 0);
      boolean demo = rows == 0 && HudEditScreen.editing();
      if (rows != 0 || demo) {
         if (demo) {
            rows = 1;
         }

         int w = 130;
         int h = 24;
         this.pIndicator.place(Projector.width() - w - 8, Projector.height() - 34 - rows * (h + 4), w, rows * (h + 4) - 4);
         int x = this.pIndicator.x();
         int y = this.pIndicator.y();
         if (demo) {
            Look.panel(g, x, y, x + w, y + h, -7432797);
            g.drawItem(new ItemStack(Items.CHEST), x + 4, y + 4);
            SdfText.ui(g, "Base  80%", x + 26, y + 4, -7432797, false);
            SdfText.ui(g, "N 120m", x + 26, y + 13, -7432797, false);
         } else {
            if (player != null) {
               int c = colorOf(player.info, player.pct);
               Look.panel(g, x, y, x + w, y + h, c);
               g.drawItem(new ItemStack(Items.PLAYER_HEAD), x + 4, y + 4);
               SdfText.ui(g, "Player", x + 26, y + 4, c, false);
               SdfText.ui(g, player.info.live.name + "  " + (int)player.dist + "m", x + 26, y + 13, -7432797, false);
               y += h + 4;
            }

            if (base != null) {
               int c = colorOf(base.info, base.pct);
               Look.panel(g, x, y, x + w, y + h, c);
               g.drawItem(new ItemStack(Items.CHEST), x + 4, y + 4);
               SdfText.ui(g, "Base  " + base.pct + "%", x + 26, y + 4, c, false);
               SdfText.ui(
                  g,
                  compass(base.info.midX() - Projector.camPos.x, base.info.midZ() - Projector.camPos.z) + " " + (int)base.dist + "m",
                  x + 26,
                  y + 13,
                  -7432797,
                  false
               );
            }
         }
      }
   }

   private void drawTooltip(DrawContext g, TextRenderer tr, SusChunkFinder.Vis v, float k) {
      SusChunkFinder.Info i = v.info;
      SdfText.Face B = SdfText.Face.BOLD;
      float TS = 11.0F;
      int WHITE = -1;
      String title = i.live != null ? "Live player: " + i.live.name : (v.pct >= 75 ? "Very likely base" : (v.pct >= 50 ? "Likely base" : "Possible base"));
      String badge = v.pct + "%";
      double dx = i.midX() - Projector.camPos.x;
      double dz = i.midZ() - Projector.camPos.z;
      String where = compass(dx, dz) + " " + (int)v.dist + "m";
      int padL = 13;
      int padR = 13;
      int ptsW = 0;

      for (String[] r : i.rows) {
         ptsW = Math.max(ptsW, (int)Math.ceil(SdfText.width(B, r[0], 10.0F)));
      }

      int w = (int)Math.ceil(SdfText.width(B, title, 11.0F) + SdfText.width(B, badge, 11.0F)) + padL + padR + 24;
      w = Math.max(w, SdfText.w(where) + padL + padR);

      for (String[] r : i.rows) {
         w = Math.max(w, padL + ptsW + 7 + SdfText.w(r[1]) + padR);
      }

      w = Math.max(w, 150);
      int rowH = 11;
      int h = 42 + (i.rows.isEmpty() ? 0 : i.rows.size() * rowH + 2) + 5;
      double[] cp = new double[2];
      double markY = this.markerY(i, mc.player.getY());
      double scrW = Projector.width();
      double scrH = Projector.height();
      boolean onScreen = Projector.project(i.midX(), markY, i.midZ(), cp)
         && Double.isFinite(cp[0])
         && Double.isFinite(cp[1])
         && cp[0] > 0.0
         && cp[0] < scrW
         && cp[1] > 0.0
         && cp[1] < scrH;
      if (!onScreen) {
         cp[0] = scrW / 2.0;
         cp[1] = scrH / 2.0 + h / 2.0 + 14.0;
      }

      int x = (int)cp[0] - w / 2;
      int y = (int)cp[1] - h / 2;
      x = MathHelper.clamp(x, 4, Math.max(4, Projector.width() - w - 4));
      y = MathHelper.clamp(y, 4, Math.max(4, Projector.height() - h - 4));
      float sc = 0.78F + 0.22F * k;
      float ox = (float)MathHelper.clamp(cp[0], x, x + w);
      float oy = (float)MathHelper.clamp(cp[1], y, y + h);
      Matrix3x2fStack pose = g.getMatrices();
      pose.pushMatrix();
      pose.translate(ox, oy);
      pose.scale(sc, sc);
      pose.translate(-ox, -oy);

      try {
         Ui.panel(g, x, y, x + w, y + h, Ui.radius, fade(Look.BG, k), fade(Look.EDGE, k), 0, false);
         Ui.corners(g, x + 5, y + 6, x + 7, y + h - 6, 1, fade(-1, k), true, true, true, true);
         int tx = x + padL;
         int right = x + w - padR;
         SdfText.draw(g, B, title, tx, y + 7, 11.0F, fade(-1, k));
         SdfText.draw(g, B, badge, right - SdfText.width(B, badge, 11.0F), y + 7, 11.0F, fade(-1, k));
         SdfText.ui(g, where, tx, y + 20, fade(-7432797, k), false);
         int bw = right - tx;
         int bf = (int)Math.round(bw * MathHelper.clamp(v.pct / 100.0, 0.0, 1.0) * k);
         Ui.corners(g, tx, y + 33, right, y + 36, 1, fade(1090519039, k), true, true, true, true);
         if (bf > 0) {
            Ui.corners(g, tx, y + 33, tx + bf, y + 36, 1, fade(-1, k), true, true, true, true);
         }

         int ry = y + 43;

         for (String[] r : i.rows) {
            boolean plus = r[0].startsWith("+");
            SdfText.draw(g, B, r[0], tx, ry, 10.0F, fade(plus ? -1 : -7432797, k));
            SdfText.ui(g, r[1], tx + ptsW + 7, ry, fade(plus ? -920584 : -7432797, k), false);
            ry += rowH;
         }
      } finally {
         pose.popMatrix();
      }
   }

   private static int tierColor(int pct) {
      return pct >= 75 ? -43928 : (pct >= 50 ? -24765 : (pct >= 25 ? -14249 : -8616556));
   }

   private void tracer(DrawContext g, double x, double y, double z, int pct) {
      double[] p = new double[2];
      Projector.projectOrPoint(x, y, z, p);
      Gfx.line(g, Projector.width() / 2.0, Projector.height() / 2.0, p[0], p[1], 1, Look.withAlpha(tierColor(pct), 180));
   }

   private void drawMap(DrawContext g, List<SusChunkFinder.Info> list) {
      int r = this.mapRadius.intValue();
      int cell = this.mapCell.intValue();
      int size = (r * 2 + 1) * cell;
      this.pMap.place(Projector.width() - size - 17, Math.max(30, (Projector.height() - size) / 2) - 15, size + 10, size + 20);
      int x0 = this.pMap.x() + 5;
      int y0 = this.pMap.y() + 15;
      Look.plate(g, x0 - 5, y0 - 5, x0 + size + 5, y0 + size + 5);
      Ui.corners(g, x0, y0, x0 + size, y0 + size, 3, 1073741824, true, true, true, true);
      int pcx = mc.player.getChunkPos().x;
      int pcz = mc.player.getChunkPos().z;

      for (SusChunkFinder.Info i : list) {
         int dx = i.cx - pcx;
         int dz = i.cz - pcz;
         if (Math.abs(dx) <= r && Math.abs(dz) <= r) {
            int pct = (int)Math.round(i.pct * 100.0);
            int px = x0 + (dx + r) * cell;
            int py = y0 + (dz + r) * cell;
            Ui.corners(g, px, py, px + cell - 1, py + cell - 1, Math.min(2, (cell - 1) / 2), Look.withAlpha(colorOf(i, pct), 230), true, true, true, true);
         }
      }

      int me = r * cell;
      Ui.corners(g, x0 + me - 1, y0 + me - 1, x0 + me + cell, y0 + me + cell, (cell + 2) / 2, -16777216, true, true, true, true);
      Ui.corners(g, x0 + me, y0 + me, x0 + me + cell - 1, y0 + me + cell - 1, Math.max(1, (cell - 1) / 2), -1, true, true, true, true);
      SdfText.ui(g, "N", x0 + size / 2 - 2, y0 - 15, -920584, true);
   }

   private static final class Info {
      final int cx;
      final int cz;
      final double[] counts = new double[SusChunkFinder.Sig.values().length];
      int markers;
      double hx;
      double hy;
      double hz;
      double hw;
      double minY = Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;
      double own;
      double pct;
      String reasons = "";
      final List<String[]> rows = new ArrayList<>();
      final ActivityClues.Summary donutActivity = new ActivityClues.Summary();
      int signals;
      SusChunkFinder.Spot live;
      boolean structure;
      boolean mine;
      boolean shipRaw;
      boolean ship;
      boolean trial;

      Info(int cx, int cz) {
         this.cx = cx;
         this.cz = cz;
      }

      void add(SusChunkFinder.Sig s, double n, double x, double y, double z) {
         this.counts[s.ordinal()] += n;

         double base = switch (s) {
            case MACHINE, STORAGE, REDSTONE -> 3.0;
            case FARM -> 2.0;
            default -> 1.0;
            case GROWTH -> 0.2;
            case PORTAL -> 0.5;
         };
         double w = base * n;
         this.hx += x * w;
         this.hy += y * w;
         this.hz += z * w;
         this.hw += w;
         if (s != SusChunkFinder.Sig.GROWTH) {
            this.minY = Math.min(this.minY, y);
            this.maxY = Math.max(this.maxY, y);
         }
      }

      double midX() {
         return this.hw > 0.0 ? this.hx / this.hw : this.cx * 16 + 8;
      }

      double midZ() {
         return this.hw > 0.0 ? this.hz / this.hw : this.cz * 16 + 8;
      }

      double midY(double fallback) {
         return this.hw > 0.0 ? this.hy / this.hw : fallback;
      }

      long key() {
         return ChunkPos.toLong(this.cx, this.cz);
      }

      void box(double[] out, double fallbackY) {
         double lo = this.minY <= this.maxY ? this.minY : fallbackY - 2.0;
         double hi = this.minY <= this.maxY ? this.maxY : fallbackY + 3.0;
         lo--;
         hi += 2.0;
         if (hi - lo < 6.0) {
            double m = (lo + hi) / 2.0;
            lo = m - 3.0;
            hi = m + 3.0;
         }

         out[0] = this.cx * 16.0;
         out[1] = lo;
         out[2] = this.cz * 16.0;
         out[3] = this.cx * 16.0 + 16.0;
         out[4] = hi;
         out[5] = this.cz * 16.0 + 16.0;
      }
   }

   private static enum Sig {
      MACHINE("machines", 0.85, 3.0, 0.4),
      STORAGE("storage", 0.7, 4.0, 0.3),
      FARM("farming", 0.55, 8.0, 0.3),
      PLACED("built blocks", 0.55, 14.0, 0.2),
      LIGHT("torches", 0.5, 8.0, 0.2),
      ENTITY("frames/mobs", 0.55, 5.0, 0.5),
      GROWTH("old growth", 0.2, 12.0, 1.0),
      REDSTONE("redstone", 0.75, 6.0, 0.4),
      PORTAL("portals", 0.55, 6.0, 0.3),
      DECOR("crafted/decor", 0.5, 10.0, 0.3);

      final String label;
      final double reliability;
      final double k;
      final double structScale;

      private Sig(String label, double reliability, double k, double structScale) {
         this.label = label;
         this.reliability = reliability;
         this.k = k;
         this.structScale = structScale;
      }
   }

   private static final class Spot {
      String name;
      double x;
      double y;
      double z;
      long last;

      Spot(String name, double x, double y, double z, long last) {
         this.getName() = name;
         this.x = x;
         this.y = y;
         this.z = z;
         this.last = last;
      }
   }

   private record Vis(SusChunkFinder.Info info, int pct, double dist) {
   }
}
