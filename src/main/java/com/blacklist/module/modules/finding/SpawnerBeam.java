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
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class SpawnerBeam extends BaseModule {
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Beam Color", 0.74F).wheel());
   private final BaseSetting.Bool rainbow = this.setting(new BaseSetting.Bool("Rainbow", false));
   private final BaseSetting.Num height = this.setting(new BaseSetting.Num("Beam Height", 120.0, 10.0, 320.0, 5.0));
   private final BaseSetting.Num width = this.setting(new BaseSetting.Num("Beam Width", 4.0, 1.0, 10.0, 1.0));
   private final BaseSetting.Bool pulse = this.setting(new BaseSetting.Bool("Pulse", true));
   private final BaseSetting.Bool outline = this.setting(new BaseSetting.Bool("Outline", true));
   private final BaseSetting.Bool throughWalls = this.setting(new BaseSetting.Bool("Through Walls", true));
   private final BaseSetting.Bool tracers = this.setting(new BaseSetting.Bool("Tracers", false));
   private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
   private final Map<BlockPos, Long> spawners = new HashMap<>();
   private final Set<Long> seen = new HashSet<>();
   private final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
   private int perTick = 16;
   private int ticks;
   private int pendingAlerts;
   private BlockPos pendingPos;
   private World lastLevel;

   public SpawnerBeam() {
      super("Spawner Beam", "Draws a beam over spawners", Category.RENDER);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   @Override
   public void onDisable() {
      this.spawners.clear();
      this.seen.clear();
      this.queue.clear();
   }

   private void reset() {
      this.spawners.clear();
      this.seen.clear();
      this.queue.clear();
      this.ticks = 0;
      this.pendingAlerts = 0;
      this.pendingPos = null;
      this.lastLevel = mc.world;

      for (WorldChunk chunk : KozyEsp.loadedChunks()) {
         this.scan(chunk, false);
         this.seen.add(chunk.getPos().toLong());
      }
   }

   private void scan(WorldChunk chunk, boolean alert) {
      for (BlockEntity be : chunk.getBlockEntities().values()) {
         if (be instanceof MobSpawnerBlockEntity) {
            this.found(be.getPos().toImmutable(), alert);
         }
      }
   }

   private void found(BlockPos pos, boolean alert) {
      if (this.spawners.putIfAbsent(pos, System.currentTimeMillis()) == null && alert && this.notify.value()) {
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
         KozyEsp.info(this.getName(), this.pendingAlerts == 1 ? "Spawner found at " + at : this.pendingAlerts + " spawners found, closest at " + at);
         this.pendingAlerts = 0;
         this.pendingPos = null;
      }
   }

   @Override
   public void onTick() {
      if (getMc().player != null && mc.world != null) {
         if (mc.world != this.lastLevel) {
            this.reset();
         } else {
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

            if (this.queue.isEmpty() && this.ticks % 100 == 0) {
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
               this.spawners
                  .keySet()
                  .removeIf(
                     p -> Math.abs((p.getX() >> 4) - center.x) <= range && Math.abs((p.getZ() >> 4) - center.z) <= range
                        ? mc.world.isChunkLoaded(p.getX() >> 4, p.getZ() >> 4) && !mc.world.getBlockState(p).isOf(Blocks.SPAWNER)
                        : true
                  );
               this.seen.removeIf(l -> !mc.world.getChunkManager().isChunkLoaded(ChunkPos.getPackedX(l), ChunkPos.getPackedZ(l)));
            }
         }
      }
   }

   private int baseColor(BlockPos p, double phase) {
      if (this.rainbow.value()) {
         float hue = (float)((phase / (Math.PI * 2) + System.currentTimeMillis() / 1000.0 * 0.12) % 1.0);
         return MathHelper.hsvToRgb(hue, 0.75F, 1.0F) & 16777215;
      } else {
         return this.color.rgb();
      }
   }

   @Override
   public void onWorld() {
      if (!this.spawners.isEmpty()) {
         long now = System.currentTimeMillis();
         WorldGfx.setDepthTest(!this.throughWalls.value());

         for (Entry<BlockPos, Long> e : this.spawners.entrySet()) {
            BlockPos p = e.getKey();
            double appear = KozyEsp.appear(e.getValue(), 900.0);
            double phase = (p.getX() * 0.37 + p.getZ() * 0.61) % (Math.PI * 2);
            double wave = this.pulse.value() ? 0.5 + 0.5 * Math.sin(now / 1000.0 * Math.PI * 2.0 / 2.4 + phase) : 0.5;
            int rgb = this.baseColor(p, phase);
            int a = (int)(255.0 * appear);
            double bottom = p.getY() + 1;
            double radius = this.width.value() / 20.0 * (0.9 + 0.1 * wave);
            KozyEsp.beam(p.getX() + 0.5, p.getZ() + 0.5, bottom, bottom + this.height.value() * appear, radius, a << 24 | rgb, 0.75 + 0.25 * wave);
            if (this.outline.value()) {
               WorldGfx.box(
                  p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, a << 24 | rgb, (int)(0.14 * a) << 24 | rgb, wave > 0.5 ? 2 : 1, true
               );
            }
         }

         WorldGfx.setDepthTest(false);
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (this.tracers.value() && !this.spawners.isEmpty()) {
         for (BlockPos p : this.spawners.keySet()) {
            double phase = (p.getX() * 0.37 + p.getZ() * 0.61) % (Math.PI * 2);
            KozyEsp.tracer(g, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, -872415232 | this.baseColor(p, phase));
         }
      }
   }
}
