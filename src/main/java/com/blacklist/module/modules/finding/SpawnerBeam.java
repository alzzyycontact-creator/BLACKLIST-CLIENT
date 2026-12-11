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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's SpawnerBeam.
 *
 * <p>Its hue kernel walks with time and position, so a field of spawners never flashes
 * in step and one beam stays readable against the others. The beam is drawn from the
 * spawner up into the sky so it can be spotted from far outside render distance of the
 * block itself.
 */
public final class SpawnerBeam
extends Module {
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final NumberSetting beamHeight = this.addSetting(new NumberSetting(
            "Beam Height", "How far the beam rises", 64.0, 8.0, 256.0, 8.0));
    private final BooleanSetting trial = this.addSetting(new BooleanSetting(
            "Trial Spawners", "Include trial spawners", false));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockEntity> spawners = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int cursor;
    private float phase;

    public SpawnerBeam() {
        super("SpawnerBeam", "A coloured beam from every spawner, hue drifting so they never flash together",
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
        this.phase = (float) ((this.phase + 0.01) % 1.0);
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
                } else if ((Boolean) this.trial.getValue()
                        && entity.getCachedState().isOf(net.minecraft.block.Blocks.TRIAL_SPAWNER)) {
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
        double height = this.beamHeight.getValue();
        for (BlockEntity entity : this.spawners) {
            Vec3d base = Vec3d.ofCenter((net.minecraft.util.math.Vec3i) entity.getPos());
            Vec3d top = base.add(0.0, height, 0.0);
            this.style.line(base, top, hue(base.x, base.y, base.z));
            this.style.box(new Box((net.minecraft.util.math.Vec3i) entity.getPos()).expand(0.05), "Box", hue(base.x, base.y, base.z));
        }
    }

    /** The reference kernel: position and time folded into one hue. */
    private int hue(double x, double y, double z) {
        float value = (float) ((x * y * 0.08 + z / (Math.PI * 2) * 0.12) % 1.0);
        return 0xFF000000 | java.awt.Color.HSBtoRGB(Math.abs(value), 0.75f, 1.0f) & 0xFFFFFF;
    }

    @Override
    public String getStatus() {
        return this.spawners.size() + " spawners";
    }
}
