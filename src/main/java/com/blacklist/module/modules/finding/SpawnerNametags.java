package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's SpawnerNametags.
 *
 * <p>The caption is built the way its kernel builds it: the mob name, then the distance
 * in whole metres. Knowing what a spawner produces is what decides whether a base is
 * worth walking to, and the distance saves measuring it by eye.
 */
public final class SpawnerNametags
extends Module {
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final BooleanSetting showDistance = this.addSetting(new BooleanSetting(
            "Show Distance", "Append the distance in metres", true));
    private final NumberSetting maxLabels = this.addSetting(new NumberSetting(
            "Max Labels", "Nearest labels drawn", 24.0, 1.0, 128.0, 1.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockEntity> spawners = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int cursor;

    public SpawnerNametags() {
        super("SpawnerNametags", "Label every spawner with the mob it makes and how far away it is",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.spawners.clear();
        this.scanned.clear();
        this.cursor = 0;
        this.world = next;
    }

    @Override
    public void onEnable() {
        this.clear(getMc().world);
    }

    @Override
    public void onDisable() {
        this.clear(null);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world != this.world) {
            this.clear(client.world);
        }
        if (client.world == null || client.player == null) {
            return;
        }
        int range = ((Double) this.radius.getValue()).intValue();
        ChunkPos here = client.player.getChunkPos();
        int side = range * 2 + 1;
        int total = side * side;
        for (int i = 0; i < 2; i++) {
            int index = this.cursor % total;
            this.cursor = (this.cursor + 1) % total;
            int chunkX = here.x + (index % side - range);
            int chunkZ = here.z + (index / side - range);
            WorldChunk chunk = client.world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
            if (chunk == null) {
                continue;
            }
            long key = ChunkPos.toLong(chunkX, chunkZ);
            if (!this.scanned.add(key)) {
                continue;
            }
            for (BlockEntity entity : chunk.getBlockEntities().values()) {
                if (entity instanceof MobSpawnerBlockEntity) {
                    this.spawners.add(entity);
                }
            }
        }
        this.spawners.removeIf(BlockEntity::isRemoved);
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        int drawn = 0;
        int cap = ((Double) this.maxLabels.getValue()).intValue();
        for (BlockEntity entity : this.spawners) {
            if (drawn >= cap) {
                break;
            }
            Vec3d center = Vec3d.ofCenter(entity.getPos());
            String mob = mobOf(entity);
            double distance = center.squaredDistanceTo(client.player.getPos());
            String caption = (Boolean) this.showDistance.getValue()
                    ? mob + " \u00b7 " + (int) Math.sqrt(distance) + "m"
                    : mob;
            this.style.label(center.add(0.0, 0.6, 0.0), caption, 0xFFFFFFFF);
            drawn++;
        }
    }

    /** Reads the spawner's entity id, the same information the reference caption uses. */
    private static String mobOf(BlockEntity entity) {
        if (entity instanceof MobSpawnerBlockEntity spawner) {
            try {
                var logic = spawner.getLogic();
                if (logic != null) {
                    net.minecraft.nbt.NbtCompound nbt = logic.writeNbt(new net.minecraft.nbt.NbtCompound());
                    net.minecraft.nbt.NbtElement element = nbt.get("SpawnData");
                    if (element instanceof net.minecraft.nbt.NbtCompound data) {
                        String id = data.getCompound("entity").getString("id");
                        if (!id.isEmpty()) {
                            String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
                            return path.replace('_', ' ');
                        }
                    }
                }
            } catch (RuntimeException ignored) {
                // A spawner can be mid-update; the plain caption is still correct.
            }
        }
        return "Spawner";
    }

    @Override
    public String getStatus() {
        return this.spawners.size() + " spawners";
    }
}
