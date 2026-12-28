package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;

import com.blacklist.basefinding.WorldGfx;
import com.blacklist.basefinding.KozyEsp;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class BedrockVoidESP extends BaseModule {
   private final BaseSetting.Bool onlyVoid = this.setting(new BaseSetting.Bool("Only Void", true));
   private final BaseSetting.Bool netherRoof = this.setting(new BaseSetting.Bool("Nether Roof", false));
   private final BaseSetting.Num shape = this.setting(new BaseSetting.Num("Shape Mode", 2.0, 0.0, 2.0, 1.0).labelled("Lines", "Sides", "Both"));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.76F).wheel());
   private final BaseSetting.Num fillAlpha = this.setting(new BaseSetting.Num("Fill Opacity", 55.0, 0.0, 100.0, 5.0));
   private final BaseSetting.Bool beam = this.setting(new BaseSetting.Bool("Beam", true));
   private final BaseSetting.Num beamHeight = this.setting(new BaseSetting.Num("Beam Height", 80.0, 10.0, 320.0, 5.0));
   private final BaseSetting.Bool throughWalls = this.setting(new BaseSetting.Bool("Through Walls", true));
   private final BaseSetting.Bool tracers = this.setting(new BaseSetting.Bool("Tracers", false));
   private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
   private final Map<BlockPos, Long> holes = new HashMap<>();
   private final Set<Long> seen = new HashSet<>();
   private final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
   private int perTick = 16;
   private int ticks;
   private int pendingAlerts;
   private BlockPos pendingPos;
   private String lastConfig = "";
   private World lastLevel;

   public BedrockVoidESP() {
      super("Bedrock Void ESP bf", "Void and bedrock holes you can fall through", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   @Override
   public void onDisable() {
      this.holes.clear();
      this.seen.clear();
      this.queue.clear();
   }

   private void reset() {
      this.holes.clear();
      this.seen.clear();
      this.queue.clear();
      this.ticks = 0;
      this.pendingAlerts = 0;
      this.pendingPos = null;
      this.lastLevel = mc.world;
      this.lastConfig = this.onlyVoid.value() + "|" + this.netherRoof.value();

      for (WorldChunk chunk : KozyEsp.loadedChunks()) {
         this.scan(chunk, false);
         this.seen.add(chunk.getPos().toLong());
      }
   }

   private boolean scannable() {
      return mc.world != null && mc.world.getRegistryKey() != World.END;
   }

   private int floorY() {
      return mc.world.getBottomY();
   }

   private int roofY() {
      return mc.world.getDimension().logicalHeight() - 1;
   }

   private boolean roofActive() {
      return this.netherRoof.value() && mc.world.getRegistryKey() == World.NETHER;
   }

   private boolean watched(int y) {
      return this.scannable() && (y == this.floorY() || this.roofActive() && y == this.roofY());
   }

   private boolean isHole(BlockState state) {
      return state.isOf(Blocks.BEDROCK) ? false : !this.onlyVoid.value() || state.isAir() || state.isReplaceable();
   }

   private void scan(WorldChunk chunk, boolean alert) {
      if (this.scannable()) {
         this.scanLayer(chunk, this.floorY(), alert);
         if (this.roofActive()) {
            this.scanLayer(chunk, this.roofY(), alert);
         }
      }
   }

   private void scanLayer(WorldChunk chunk, int y, boolean alert) {
      int index = chunk.getSectionIndex(y);
      if (index >= 0 && index < chunk.getSectionArray().length) {
         ChunkSection section = chunk.getSectionArray()[index];
         ChunkPos cp = chunk.getPos();
         Mutable pos = new Mutable();
         boolean empty = section == null || section.isEmpty();

         for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
               pos.set(cp.getStartX() + x, y, cp.getStartZ() + z);
               if (!empty && this.isHole(chunk.getBlockState(pos))) {
                  this.found(pos.toImmutable(), alert);
               } else {
                  this.holes.remove(pos);
               }
            }
         }
      }
   }

   private void found(BlockPos pos, boolean alert) {
      if (this.holes.putIfAbsent(pos, System.currentTimeMillis()) == null && alert && this.notify.value()) {
         this.pendingAlerts++;
         if (this.pendingPos == null
            || getMc().player != null && getMc().player.squaredDistanceTo(pos.toCenterPos()) < getMc().player.squaredDistanceTo(this.pendingPos.toCenterPos())) {
            this.pendingPos = pos;
         }
      }
   }

   private void flushAlerts() {
      if (this.pendingAlerts != 0 && this.pendingPos != null) {
         String at = this.pendingPos.getX() + ", " + this.pendingPos.getY() + ", " + this.pendingPos.getZ();
         KozyEsp.info(this.getName(), this.pendingAlerts == 1 ? "Bedrock hole found at " + at : this.pendingAlerts + " bedrock holes found, closest at " + at);
         this.pendingAlerts = 0;
         this.pendingPos = null;
      }
   }

   @Override
   public void onTick() {
      if (getMc().player != null && mc.world != null) {
         String config = this.onlyVoid.value() + "|" + this.netherRoof.value();
         if (mc.world == this.lastLevel && config.equals(this.lastConfig)) {
            if (this.ticks % 60 == 0) {
               this.flushAlerts();
            }

            this.ticks++;
            if (this.ticks % 5 == 0) {
               for (WorldChunk chunk : KozyEsp.loadedChunks()) {
                  if (this.seen.add(chunk.getPos().toLong())) {
                     this.scan(chunk, true);
                  }
               }
            }

            if (this.queue.isEmpty() && this.ticks % 200 == 0) {
               for (WorldChunk chunkx : KozyEsp.loadedChunks()) {
                  this.queue.add(chunkx.getPos());
               }

               this.perTick = Math.max(16, (this.queue.size() + 37) / 38);
            }

            for (int i = 0; i < this.perTick && !this.queue.isEmpty(); i++) {
               ChunkPos p = this.queue.poll();
               if (mc.world.getChunkManager().isChunkLoaded(p.x, p.z)) {
                  this.scan(mc.world.getChunk(p.x, p.z), true);
               }
            }

            if (this.ticks % 40 == 0) {
               ChunkPos center = getMc().player.getChunkPos();
               int range = mc.options.getClampedViewDistance() + 2;
               this.holes
                  .keySet()
                  .removeIf(p -> Math.abs((p.getX() >> 4) - center.x) > range || Math.abs((p.getZ() >> 4) - center.z) > range || !this.watched(p.getY()));
               this.seen.removeIf(l -> !mc.world.getChunkManager().isChunkLoaded(ChunkPos.getPackedX(l), ChunkPos.getPackedZ(l)));
            }
         } else {
            this.reset();
         }
      }
   }

   @Override
   public void onWorld() {
      if (!this.holes.isEmpty() && mc.world != null) {
         long now = System.currentTimeMillis();
         int rgb = this.color.rgb();
         int mode = this.shape.intValue();
         WorldGfx.setDepthTest(!this.throughWalls.value());
         Set<Long> beamed = new HashSet<>();

         for (Entry<BlockPos, Long> e : this.holes.entrySet()) {
            BlockPos p = e.getKey();
            double appear = KozyEsp.appear(e.getValue(), 700.0);
            int line = mode == 1 ? 0 : (int)(255.0 * appear) << 24 | rgb;
            int fill = mode == 0 ? 0 : (int)(this.fillAlpha.value() * 2.55 * appear) << 24 | rgb;
            WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, line, fill, 1, false);
            if (this.beam.value() && beamed.add((long)(p.getX() >> 3) << 32 ^ p.getZ() >> 3 & 4294967295L ^ (long)p.getY() << 58)) {
               double phase = (p.getX() * 0.37 + p.getZ() * 0.61) % (Math.PI * 2);
               double wave = 0.5 + 0.5 * Math.sin(now / 1000.0 * Math.PI * 2.0 / 2.4 + phase);
               double bottom = p.getY() + 1;
               KozyEsp.beam(
                  p.getX() + 0.5,
                  p.getZ() + 0.5,
                  bottom,
                  bottom + this.beamHeight.value() * appear,
                  0.2 * (0.9 + 0.1 * wave),
                  (int)(255.0 * appear) << 24 | rgb,
                  0.75 + 0.25 * wave
               );
            }
         }

         WorldGfx.setDepthTest(false);
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (this.tracers.value() && !this.holes.isEmpty()) {
         int argb = -872415232 | this.color.rgb();

         for (BlockPos p : this.holes.keySet()) {
            KozyEsp.tracer(g, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, argb);
         }
      }
   }
}
