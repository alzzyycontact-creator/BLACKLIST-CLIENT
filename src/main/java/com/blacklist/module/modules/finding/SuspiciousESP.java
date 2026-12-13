package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;

import com.blacklist.basefinding.WorldGfx;
import com.blacklist.basefinding.KozyEsp;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.TwistingVinesBlock;
import net.minecraft.block.TwistingVinesPlantBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.WeepingVinesBlock;
import net.minecraft.block.WeepingVinesPlantBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class SuspiciousESP extends BaseModule {
   private final BaseSetting.Bool wanderingTraders = this.setting(new BaseSetting.Bool("Wandering Traders", true));
   private final BaseSetting.Bool villagers = this.setting(new BaseSetting.Bool("Villagers", true));
   private final BaseSetting.Bool llamas = this.setting(new BaseSetting.Bool("Llamas", true));
   private final BaseSetting.Bool pillagers = this.setting(new BaseSetting.Bool("Pillagers", true));
   private final BaseSetting.Bool deepslate = this.setting(new BaseSetting.Bool("Deepslate", true));
   private final BaseSetting.Bool rotatedDeepslate = this.setting(new BaseSetting.Bool("Rotated Deepslate", true));
   private final BaseSetting.Num deepslateMinY = this.setting(new BaseSetting.Num("Deepslate Min Y", 16.0, -64.0, 320.0, 1.0));
   private final BaseSetting.Num deepslateMaxY = this.setting(new BaseSetting.Num("Deepslate Max Y", 128.0, -64.0, 320.0, 1.0));
   private final BaseSetting.Bool vines = this.setting(new BaseSetting.Bool("Vines", true));
   private final BaseSetting.Bool amethyst = this.setting(new BaseSetting.Bool("Amethyst Clusters", true));
   private final BaseSetting.Bool kelp = this.setting(new BaseSetting.Bool("Kelp Chunks", true));
   private final BaseSetting.Num kelpThreshold = this.setting(new BaseSetting.Num("Kelp Threshold", 10.0, 1.0, 50.0, 1.0));
   private final BaseSetting.Num shape = this.setting(new BaseSetting.Num("Shape Mode", 2.0, 0.0, 2.0, 1.0).labelled("Lines", "Sides", "Both"));
   private final BaseSetting.Num fillAlpha = this.setting(new BaseSetting.Num("Fill Opacity", 35.0, 0.0, 100.0, 5.0));
   private final BaseSetting.Bool tracers = this.setting(new BaseSetting.Bool("Tracers", false));
   private final BaseSetting.Hue traderColor = this.setting(new BaseSetting.Hue("Trader Color", 0.0F).wheel());
   private final BaseSetting.Hue villagerColor = this.setting(new BaseSetting.Hue("Villager Color", 0.33F).wheel());
   private final BaseSetting.Hue llamaColor = this.setting(new BaseSetting.Hue("Llama Color", 0.0F).wheel(0.0F, 0.68F));
   private final BaseSetting.Hue deepslateColor = this.setting(new BaseSetting.Hue("Deepslate Color", 0.53F).wheel());
   private final BaseSetting.Hue rotatedColor = this.setting(new BaseSetting.Hue("Rotated Color", 0.83F).wheel());
   private final BaseSetting.Hue vineColor = this.setting(new BaseSetting.Hue("Vine Color", 0.33F).wheel());
   private final BaseSetting.Hue amethystColor = this.setting(new BaseSetting.Hue("Amethyst Color", 0.78F).wheel());
   private final BaseSetting.Hue kelpColor = this.setting(new BaseSetting.Hue("Kelp Color", 0.5F).wheel());
   private final Map<ChunkPos, Map<BlockPos, SuspiciousESP.BlockType>> blocks = new ConcurrentHashMap<>();
   private final Set<ChunkPos> kelpChunks = ConcurrentHashMap.newKeySet();
   private final Set<Long> seen = ConcurrentHashMap.newKeySet();
   private ExecutorService executor;
   private int ticks;
   private String lastConfig = "";
   private World lastLevel;

   public SuspiciousESP() {
      super("Suspicious ESP bf", "Flags suspicious blocks and containers", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.restart();
   }

   @Override
   public void onDisable() {
      if (this.executor != null) {
         this.executor.shutdownNow();
      }

      this.executor = null;
      this.blocks.clear();
      this.kelpChunks.clear();
      this.seen.clear();
   }

   private String config() {
      return this.deepslate.value()
         + "|"
         + this.rotatedDeepslate.value()
         + "|"
         + this.deepslateMinY.intValue()
         + "|"
         + this.deepslateMaxY.intValue()
         + "|"
         + this.vines.value()
         + "|"
         + this.amethyst.value()
         + "|"
         + this.kelp.value()
         + "|"
         + this.kelpThreshold.intValue();
   }

   private void restart() {
      if (this.executor != null) {
         this.executor.shutdownNow();
      }

      this.executor = Executors.newSingleThreadExecutor(r -> {
         Thread t = new Thread(r, "Pameska-SuspiciousESP");
         t.setDaemon(true);
         return t;
      });
      this.blocks.clear();
      this.kelpChunks.clear();
      this.seen.clear();
      this.lastConfig = this.config();
      this.lastLevel = mc.world;
      this.ticks = 0;
   }

   private void submit(WorldChunk chunk) {
      ExecutorService ex = this.executor;
      if (ex != null && !ex.isShutdown()) {
         ex.submit(() -> {
            try {
               this.scanChunk(chunk);
            } catch (Throwable var3) {
            }
         });
      }
   }

   @Override
   public void onTick() {
      if (getMc().player != null && mc.world != null) {
         if (mc.world != this.lastLevel || !this.config().equals(this.lastConfig)) {
            this.restart();
         }

         this.ticks++;
         if (this.ticks % 5 == 1) {
            for (WorldChunk chunk : KozyEsp.loadedChunks()) {
               if (this.seen.add(chunk.getPos().toLong())) {
                  this.submit(chunk);
               }
            }
         }

         if (this.ticks % 200 == 0) {
            for (WorldChunk chunkx : KozyEsp.loadedChunks()) {
               this.submit(chunkx);
            }
         }

         if (this.ticks % 100 == 0) {
            ChunkPos here = getMc().player.getChunkPos();
            int keep = mc.options.getClampedViewDistance() + 2;
            this.blocks
               .keySet()
               .removeIf(p -> (Math.abs(p.x - here.x) > keep || Math.abs(p.z - here.z) > keep) && !mc.world.getChunkManager().isChunkLoaded(p.x, p.z));
            this.kelpChunks
               .removeIf(p -> (Math.abs(p.x - here.x) > keep || Math.abs(p.z - here.z) > keep) && !mc.world.getChunkManager().isChunkLoaded(p.x, p.z));
            this.seen.removeIf(l -> !mc.world.getChunkManager().isChunkLoaded(ChunkPos.getPackedX(l), ChunkPos.getPackedZ(l)));
         }
      }
   }

   private void scanChunk(WorldChunk chunk) {
      if (mc.world != null) {
         ChunkPos cp = chunk.getPos();
         ChunkSection[] sections = chunk.getSectionArray();
         int bottomSection = chunk.getBottomSectionCoord();
         Map<BlockPos, SuspiciousESP.BlockType> found = new HashMap<>();
         int grownKelp = 0;

         for (int i = 0; i < sections.length; i++) {
            ChunkSection section = sections[i];
            if (section != null && !section.isEmpty() && section.hasAny(s -> isRelevant(s.getBlock()))) {
               int sectionY = bottomSection + i << 4;

               for (int x = 0; x < 16; x++) {
                  for (int y = 0; y < 16; y++) {
                     for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        int by = sectionY + y;
                        SuspiciousESP.BlockType type = this.classify(state, by);
                        if (type != null) {
                           found.put(new BlockPos(cp.getStartX() + x, by, cp.getStartZ() + z), type);
                        }

                        if (this.kelp.value() && state.isOf(Blocks.KELP) && (Integer)state.get(KelpBlock.AGE) == 25) {
                           grownKelp++;
                        }
                     }
                  }
               }
            }
         }

         if (found.isEmpty()) {
            this.blocks.remove(cp);
         } else {
            this.blocks.put(cp, new ConcurrentHashMap<>(found));
         }

         if (this.kelp.value() && grownKelp >= this.kelpThreshold.intValue()) {
            this.kelpChunks.add(cp);
         } else {
            this.kelpChunks.remove(cp);
         }
      }
   }

   private static boolean isRelevant(Block b) {
      return b == Blocks.KELP || b == Blocks.AMETHYST_CLUSTER || isVine(b) || isDeepslateType(b);
   }

   private SuspiciousESP.BlockType classify(BlockState state, int y) {
      Block b = state.getBlock();
      if (this.amethyst.value() && b == Blocks.AMETHYST_CLUSTER) {
         return SuspiciousESP.BlockType.AMETHYST;
      } else if (this.vines.value() && isVine(b)) {
         return SuspiciousESP.BlockType.VINE;
      } else if (y >= this.deepslateMinY.intValue() && y <= this.deepslateMaxY.intValue()) {
         if (this.rotatedDeepslate.value() && isDeepslateType(b) && state.contains(Properties.AXIS) && state.get(Properties.AXIS) != Axis.Y) {
            return SuspiciousESP.BlockType.ROTATED_DEEPSLATE;
         } else {
            return this.deepslate.value() && b == Blocks.DEEPSLATE ? SuspiciousESP.BlockType.DEEPSLATE : null;
         }
      } else {
         return null;
      }
   }

   private static boolean isDeepslateType(Block b) {
      return b == Blocks.DEEPSLATE
         || b == Blocks.POLISHED_DEEPSLATE
         || b == Blocks.DEEPSLATE_BRICKS
         || b == Blocks.DEEPSLATE_TILES
         || b == Blocks.CHISELED_DEEPSLATE;
   }

   private static boolean isVine(Block b) {
      return b instanceof VineBlock
         || b instanceof TwistingVinesBlock
         || b instanceof TwistingVinesPlantBlock
         || b instanceof WeepingVinesBlock
         || b instanceof WeepingVinesPlantBlock;
   }

   private int blockRgb(SuspiciousESP.BlockType t) {
      return switch (t) {
         case DEEPSLATE -> this.deepslateColor.rgb();
         case ROTATED_DEEPSLATE -> this.rotatedColor.rgb();
         case VINE -> this.vineColor.rgb();
         case AMETHYST -> this.amethystColor.rgb();
      };
   }

   private int entityRgb(Entity e) {
      if (this.wanderingTraders.value() && e instanceof WanderingTraderEntity) {
         return this.traderColor.rgb();
      } else if (this.pillagers.value() && e instanceof PillagerEntity) {
         return this.traderColor.rgb();
      } else if (!this.villagers.value() || !(e instanceof VillagerEntity) && !(e instanceof ZombieVillagerEntity)) {
         return this.llamas.value() && e instanceof LlamaEntity ? this.llamaColor.rgb() : -1;
      } else {
         return this.villagerColor.rgb();
      }
   }

   private void box(double x1, double y1, double z1, double x2, double y2, double z2, int rgb) {
      int mode = this.shape.intValue();
      int line = mode == 1 ? 0 : -436207616 | rgb;
      int fill = mode == 0 ? 0 : (int)(this.fillAlpha.value() * 2.55) << 24 | rgb;
      WorldGfx.box(x1, y1, z1, x2, y2, z2, line, fill, 1, false);
   }

   private boolean inView(int cx, int cz) {
      int px = getMc().player.getBlockX() >> 4;
      int pz = getMc().player.getBlockZ() >> 4;
      int view = mc.options.getClampedViewDistance();
      return Math.abs(cx - px) <= view && Math.abs(cz - pz) <= view;
   }

   @Override
   public void onWorld() {
      if (mc.world != null && getMc().player != null) {
         for (Entry<ChunkPos, Map<BlockPos, SuspiciousESP.BlockType>> chunk : this.blocks.entrySet()) {
            if (this.inView(chunk.getKey().x, chunk.getKey().z)) {
               for (Entry<BlockPos, SuspiciousESP.BlockType> e : chunk.getValue().entrySet()) {
                  BlockPos p = e.getKey();
                  this.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, this.blockRgb(e.getValue()));
               }
            }
         }

         if (this.kelp.value()) {
            for (ChunkPos p : this.kelpChunks) {
               if (this.inView(p.x, p.z)) {
                  this.box(p.getStartX(), 63.0, p.getStartZ(), p.getStartX() + 16, 63.1, p.getStartZ() + 16, this.kelpColor.rgb());
               }
            }
         }

         for (Entity e : mc.world.getEntities()) {
            int rgb = this.entityRgb(e);
            if (rgb >= 0) {
               Box b = e.getBoundingBox();
               this.box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, rgb);
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (this.tracers.value() && mc.world != null && getMc().player != null) {
         for (Entry<ChunkPos, Map<BlockPos, SuspiciousESP.BlockType>> chunk : this.blocks.entrySet()) {
            if (this.inView(chunk.getKey().x, chunk.getKey().z)) {
               for (Entry<BlockPos, SuspiciousESP.BlockType> e : chunk.getValue().entrySet()) {
                  BlockPos p = e.getKey();
                  KozyEsp.tracer(g, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, -872415232 | this.blockRgb(e.getValue()));
               }
            }
         }

         for (Entity e : mc.world.getEntities()) {
            int rgb = this.entityRgb(e);
            if (rgb >= 0) {
               Vec3d c = e.getBoundingBox().getCenter();
               KozyEsp.tracer(g, c.x, c.y, c.z, -872415232 | rgb);
            }
         }
      }
   }

   private static enum BlockType {
      DEEPSLATE,
      ROTATED_DEEPSLATE,
      VINE,
      AMETHYST;
   }
}
