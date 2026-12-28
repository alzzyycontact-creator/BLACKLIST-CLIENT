package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.FoundListScreen;
import com.blacklist.basefinding.Diagnostics;
import com.blacklist.basefinding.AtomicFiles;
import com.blacklist.basefinding.StorageSightings;
import com.blacklist.basefinding.Finds;
import com.blacklist.basefinding.CommandManager;
import com.blacklist.basefinding.Look;
import com.google.gson.GsonBuilder;


import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;





import com.blacklist.basefinding.Projector;
import com.blacklist.basefinding.ScanBudget;

import com.blacklist.basefinding.WorldGfx;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class StorageMemory extends BaseModule {
   private static StorageMemory instance;
   private final StorageSightings sightings = new StorageSightings(4096);
   private final BaseSetting.Num maxRemembered = this.setting(new BaseSetting.Num("Max remembered", 2048.0, 256.0, 4096.0, 256.0));
   private final BaseSetting.Num keep = this.setting(new BaseSetting.Num("Keep for (min)", 30.0, 1.0, 120.0, 1.0));
   private final BaseSetting.Num distance = this.setting(new BaseSetting.Num("Render distance", 512.0, 32.0, 2048.0, 32.0));
   private final BaseSetting.Num boxes = this.setting(new BaseSetting.Num("Max boxes", 100.0, 10.0, 300.0, 10.0));
   private final BaseSetting.Bool labels = this.setting(new BaseSetting.Bool("Labels", true));
   private final BaseSetting.Bool overlay = this.setting(new BaseSetting.Bool("Render remembered storage", true));
   private final BaseSetting.Bool showChests = this.setting(new BaseSetting.Bool("Show chests", true));
   private final BaseSetting.Bool showHoppers = this.setting(new BaseSetting.Bool("Show hoppers", true));
   private final BaseSetting.Num labelCount = this.setting(new BaseSetting.Num("Label count", 16.0, 1.0, 40.0, 1.0));
   private final BaseSetting.Num lineWidth = this.setting(new BaseSetting.Num("Line width", 1.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Bool filled = this.setting(new BaseSetting.Bool("Filled markers", false));
   private final BaseSetting.Num fillOpacity = this.setting(new BaseSetting.Num("Marker fill opacity", 30.0, 5.0, 120.0, 5.0));
   private final BaseSetting.Bool metadata = this.setting(new BaseSetting.Bool("Observe packet metadata", true));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.12F).wheel());
   private World owner;
   private int tick;
   private int scanCursor;
   private int entityCursor;
   private static final Map<Block, String> BLOCK_NAMES = new IdentityHashMap<>();
   private static final Map<BlockEntityType<?>, String> TYPE_NAMES = new IdentityHashMap<>();
   private List<StorageSightings.Sighting> display = List.of();
   private final double[] screen = new double[2];

   public StorageMemory() {
      super("Storage Memory", "Remembers storage you have seen before", Category.RENDER);
      instance = this;
      this.setting(new BaseSetting.Button("Clear remembered storage", this::clear));
      this.setting(new BaseSetting.Button("Export observations", this::export));
      this.setting(new BaseSetting.Button("Open remembered list", () -> this.getMc().setScreen(new FoundListScreen(this.getMc().currentScreen))));
   }

   private static long now() {
      return System.nanoTime() / 1000000L;
   }

   private void world() {
      if (this.owner != mc.world) {
         this.owner = mc.world;
         this.clear();
      }
   }

   public void clear() {
      this.sightings.clear();
      this.display = List.of();
      this.tick = 0;
      this.scanCursor = 0;
      this.entityCursor = 0;
      Finds.set("Seen storage", List.of());
   }

   @Override
   public void onEnable() {
      this.world();
      this.tick = 0;
   }

   @Override
   public void onDisable() {
      this.clear();
      this.owner = null;
   }

   public static void disconnected() {
      if (instance != null) {
         instance.clear();
         instance.owner = null;
      }
   }

   public static boolean observingMetadata() {
      return instance != null && instance.isEnabled() && instance.metadata.value();
   }

   public static int rememberedCount() {
      return instance == null ? 0 : instance.sightings.size();
   }

   private boolean shown(String block) {
      return !this.showHoppers.value() && block.equals("minecraft:hopper")
         ? false
         : this.showChests.value() || !block.endsWith(":chest") && !block.endsWith("_chest");
   }

   private static boolean storage(Block block) {
      return block instanceof ChestBlock
         || block instanceof BarrelBlock
         || block instanceof ShulkerBoxBlock
         || block instanceof EnderChestBlock
         || block instanceof HopperBlock
         || block instanceof DispenserBlock;
   }

   public static void received(BlockPos position, BlockState state) {
      if (instance != null && instance.isEnabled() && mc.isOnThread() && mc.world != null && mc.player != null) {
         instance.world();
         if (storage(state.getBlock())) {
            instance.observe(position, state);
         }
      }
   }

   private void observe(BlockPos position, BlockState state) {
      String block = BLOCK_NAMES.computeIfAbsent(
         state.getBlock(), b -> b instanceof ShulkerBoxBlock ? "minecraft:shulker_box" : Registries.BLOCK.getId(b).toString()
      );
      this.sightings.setCapacity(this.maxRemembered.intValue());
      double d = Math.sqrt(mc.player.squaredDistanceTo(position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5));
      if (this.sightings.observe(position.asLong(), block, now(), d)) {
         Diagnostics.event("storage-first-observed");
      }
   }

   public static void receivedMetadata(BlockPos position, BlockEntityType<?> type) {
      if (observingMetadata() && mc.isOnThread() && mc.world != null && mc.player != null) {
         instance.world();
         if (type == BlockEntityType.CHEST
            || type == BlockEntityType.TRAPPED_CHEST
            || type == BlockEntityType.BARREL
            || type == BlockEntityType.ENDER_CHEST
            || type == BlockEntityType.SHULKER_BOX
            || type == BlockEntityType.HOPPER
            || type == BlockEntityType.DISPENSER
            || type == BlockEntityType.DROPPER) {
            String key = TYPE_NAMES.computeIfAbsent(type, t -> {
               Identifier id = BlockEntityType.getId(t);
               return id == null ? null : id.toString();
            });
            if (key != null) {
               WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(position.getX() >> 4, position.getZ() >> 4, false);
               boolean mismatch = chunk != null && !type.supports(chunk.getBlockState(position));
               double d = Math.sqrt(mc.player.squaredDistanceTo(position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5));
               int evidence = 2 | (mismatch ? 4 : 0);
               instance.sightings.setCapacity(instance.maxRemembered.intValue());
               if (instance.sightings.observe(position.asLong(), key, now(), d, evidence)) {
                  Diagnostics.event(mismatch ? "storage-metadata-state-mismatch" : "storage-metadata-observed");
               }
            }
         }
      }
   }

   @Override
   public void onTick() {
      this.world();
      if (mc.world != null && mc.player != null) {
         this.sightings.setCapacity(this.maxRemembered.intValue());
         if (this.tick++ % 10 == 0) {
            long deadline = System.nanoTime() + 1000000L;
            ChunkPos center = mc.player.getChunkPos();

            for (int n = 0; n < 3; n++) {
               int slot = this.scanCursor;
               int dx = slot % 3 - 1;
               int dz = slot / 3 - 1;
               WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(center.x + dx, center.z + dz, false);
               if (chunk == null) {
                  this.scanCursor = (this.scanCursor + 1) % 9;
                  this.entityCursor = 0;
               } else {
                  int visited = 0;
                  int processed = 0;
                  boolean yielded = false;

                  for (BlockEntity entity : chunk.getBlockEntities().values()) {
                     if (visited++ >= this.entityCursor) {
                        BlockPos pos = entity.getPos();
                        BlockState state = chunk.getBlockState(pos);
                        if (storage(state.getBlock())) {
                           this.observe(pos, state);
                        }

                        processed++;
                        if (processed >= 128 || processed % 16 == 0 && (System.nanoTime() >= deadline || ScanBudget.exhausted())) {
                           this.entityCursor = visited;
                           yielded = true;
                           break;
                        }
                     }
                  }

                  if (yielded) {
                     break;
                  }

                  this.entityCursor = 0;
                  this.scanCursor = (this.scanCursor + 1) % 9;
                  if (System.nanoTime() >= deadline || ScanBudget.exhausted()) {
                     break;
                  }
               }
            }

            List<StorageSightings.Sighting> all = this.sightings
               .nearest(now(), this.keep.intValue() * 60000L, Math.max(256, this.boxes.intValue()), this::shown, this::squaredDistance);
            this.display = List.copyOf(all.subList(0, Math.min(this.boxes.intValue(), all.size())));
            List<Finds.Find> finds = new ArrayList<>();

            for (StorageSightings.Sighting s : all.subList(0, Math.min(256, all.size()))) {
               BlockPos p = BlockPos.fromLong(s.position());
               finds.add(new Finds.Find("Seen storage", "Last seen " + shortName(s.block()), p.getX(), p.getY(), p.getZ(), 0.0));
            }

            Finds.set("Seen storage", finds);
         }
      }
   }

   private double squaredDistance(long packed) {
      return mc.player.squaredDistanceTo(BlockPos.unpackLongX(packed) + 0.5, BlockPos.unpackLongY(packed) + 0.5, BlockPos.unpackLongZ(packed) + 0.5);
   }

   private static String shortName(String id) {
      return id.substring(id.indexOf(58) + 1).replace('_', ' ');
   }

   @Override
   public void onWorld() {
      if (this.owner != mc.world) {
         this.world();
      } else if (this.overlay.value()) {
         int line = this.color.argb(190);

         for (StorageSightings.Sighting s : this.display) {
            if (!(this.squaredDistance(s.position()) > this.distance.value() * this.distance.value())) {
               BlockPos p = BlockPos.fromLong(s.position());
               WorldGfx.box(
                  p.getX(),
                  p.getY(),
                  p.getZ(),
                  p.getX() + 1,
                  p.getY() + 1,
                  p.getZ() + 1,
                  line,
                  this.filled.value() ? this.color.argb(this.fillOpacity.intValue()) : 0,
                  this.lineWidth.intValue(),
                  false
               );
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext graphics) {
      if (this.owner != mc.world) {
         this.world();
      } else if (this.overlay.value() && this.labels.value()) {
         int drawn = 0;

         for (StorageSightings.Sighting s : this.display) {
            double d2 = this.squaredDistance(s.position());
            if (!(d2 > this.distance.value() * this.distance.value())) {
               BlockPos p = BlockPos.fromLong(s.position());
               if (Projector.project(p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, this.screen)) {
                  if (drawn++ >= this.labelCount.intValue()) {
                     break;
                  }

                  long age = Math.max(0L, now() - s.lastSeenMs()) / 1000L;
                  String prefix = (s.evidence() & 1) == 0 ? "METADATA " : "LAST SEEN ";
                  Look.tag(
                     graphics,
                     mc.textRenderer,
                     prefix + shortName(s.block()) + " " + Math.round(Math.sqrt(d2)) + "m / " + age + "s",
                     (int)this.screen[0],
                     (int)this.screen[1],
                     this.color.argb(255)
                  );
               }
            }
         }
      }
   }

   public static void command(String[] args) {
      if (instance != null) {
         instance.world();
         String action = args.length == 0 ? "status" : args[0].toLowerCase(Locale.ROOT);
         switch (action) {
            case "on":
               instance.setEnabled(true);
               CommandManager.say("Storage Memory enabled: remembers received storage only.");
               break;
            case "off":
               instance.setEnabled(false);
               CommandManager.say("Storage Memory disabled and cleared.");
               break;
            case "clear":
               instance.clear();
               CommandManager.say("Storage history cleared.");
               break;
            case "status":
               CommandManager.say(
                  "Storage Memory: "
                     + (instance.isEnabled() ? "ON" : "OFF")
                     + ", "
                     + instance.sightings.snapshot(now(), instance.keep.intValue() * 60000L).size()
                     + " remembered positions; never-seen hidden storage is unknown."
               );
               break;
            case "export":
               instance.export();
               break;
            default:
               CommandManager.say("Usage: .storage on|off|status|clear|export");
         }
      }
   }

   private void export() {
      long time = now();
      List<Map<String, Object>> rows = new ArrayList<>();

      for (StorageSightings.Sighting s : this.sightings.snapshot(time, this.keep.intValue() * 60000L)) {
         BlockPos p = BlockPos.fromLong(s.position());
         rows.add(
            Map.of(
               "x",
               p.getX(),
               "y",
               p.getY(),
               "z",
               p.getZ(),
               "block",
               s.block(),
               "ageMs",
               Math.max(0L, time - s.lastSeenMs()),
               "firstObservedDistance",
               s.firstObservedDistance(),
               "samples",
               s.observations(),
               "evidenceBits",
               s.evidence(),
               "source",
               "received-client-data"
            )
         );
      }

      String json = new GsonBuilder()
         .setPrettyPrinting()
         .create()
         .toJson(
            Map.of(
               "schema",
               1,
               "kind",
               "storage-observation-history",
               "entries",
               rows,
               "evidenceLegend",
               Map.<String, String>of("1", "client-world-state", "2", "packet-metadata", "4", "metadata-type-did-not-match-client-state"),
               "warning",
               "Historical observations only. No proof of current storage, true server state, anti-ESP bypass, or exact reveal radius."
            )
         );
      Path path = FabricLoader.getInstance().getConfigDir().resolve("pameska/reports/storage-" + UUID.randomUUID() + ".json");
      CompletableFuture.runAsync(() -> {
         try {
            AtomicFiles.write(path, json);
            mc.execute(() -> CommandManager.say("Storage history saved: " + path));
         } catch (IOException var3x) {
            mc.execute(() -> CommandManager.say("Storage export failed: " + var3x.getMessage()));
         }
      });
   }
}
