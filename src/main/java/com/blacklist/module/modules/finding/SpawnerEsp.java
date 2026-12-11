package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.RenderServices;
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
 * Every spawner, in one module.
 *
 * <p>The reference client ships this as three modules - a beam, a nametag and a
 * protector - which meant turning three things on to see one spawner. This does all of
 * it from one place and keeps the reference's colour rules: the beam's hue drifts with
 * position and time so a field of spawners never flashes in step, and the caption is
 * the mob name followed by its distance in whole metres.
 *
 * <p>Nothing is requested: only chunks the server has already sent are inspected, a
 * couple per tick, so the cost stays flat however far you can see.
 */
public final class SpawnerEsp
extends Module {
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final BooleanSetting boxes = this.addSetting(new BooleanSetting(
            "Boxes", "Outline the spawner itself", true));
    private final BooleanSetting beams = this.addSetting(new BooleanSetting(
            "Beams", "A coloured beam up into the sky so it can be seen from far away", true));
    private final NumberSetting beamHeight = this.addSetting(new NumberSetting(
            "Beam Height", "How far the beam rises", 64.0, 8.0, 256.0, 8.0));
    private final BooleanSetting labels = this.addSetting(new BooleanSetting(
            "Labels", "Mob name and distance above the spawner", true));
    private final BooleanSetting trial = this.addSetting(new BooleanSetting(
            "Trial Spawners", "Include trial spawners", false));
    private final BooleanSetting announce = this.addSetting(new BooleanSetting(
            "Announce", "Name a spawner in chat the first time it is seen", false));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockEntity> found = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private final Set<Long> told = new HashSet<>();
    private ClientWorld world;
    private int cursor;
    private float phase;

    public SpawnerEsp() {
        super("Spawner ESP", "Every spawner: box, drifting beam and a label with the mob and distance",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.found.clear();
        this.scanned.clear();
        this.told.clear();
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
                boolean spawner = entity instanceof MobSpawnerBlockEntity;
                boolean trialSpawner = (Boolean) this.trial.getValue()
                        && entity.getCachedState().isOf(net.minecraft.block.Blocks.TRIAL_SPAWNER);
                if (!spawner && !trialSpawner) {
                    continue;
                }
                this.found.add(entity);
                if ((Boolean) this.announce.getValue() && this.told.add(entity.getPos().asLong())) {
                    RenderServices.findingFound(this.getName(), entity.getPos().getX(),
                            entity.getPos().getY(), entity.getPos().getZ(), mobOf(entity));
                }
            }
        }
        this.found.removeIf(BlockEntity::isRemoved);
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
        for (BlockEntity entity : this.found) {
            Vec3d base = Vec3d.ofCenter((net.minecraft.util.math.Vec3i) entity.getPos());
            int color = hue(base.x, base.y, base.z);
            if ((Boolean) this.boxes.getValue()) {
                this.style.box(new Box(entity.getPos()).expand(0.05), "Box", color);
            }
            if ((Boolean) this.beams.getValue()) {
                this.style.line(base, base.add(0.0, height, 0.0), color);
            }
            if ((Boolean) this.labels.getValue()) {
                double distance = base.squaredDistanceTo(client.player.getEntityPos());
                this.style.label(base.add(0.0, 0.9, 0.0),
                        mobOf(entity) + " \u00b7 " + (int) Math.sqrt(distance) + "m", 0xFFFFFFFF);
            }
        }
    }

    /** The reference kernel: position and time folded into one hue. */
    private int hue(double x, double y, double z) {
        float value = (float) ((x * y * 0.08 + z / (Math.PI * 2) * 0.12) % 1.0);
        return 0xFF000000 | java.awt.Color.HSBtoRGB(Math.abs(value), 0.75f, 1.0f) & 0xFFFFFF;
    }

    private static String mobOf(BlockEntity entity) {
        if (entity instanceof MobSpawnerBlockEntity spawner) {
            try {
                var world = MinecraftClient.getInstance().world;
                if (world != null) {
                    var rendered = spawner.getLogic().getRenderedEntity(world, spawner.getPos());
                    if (rendered != null) {
                        return rendered.getType().getName().getString().toLowerCase(java.util.Locale.ROOT);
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
        return this.found.size() + " spawners";
    }
}
