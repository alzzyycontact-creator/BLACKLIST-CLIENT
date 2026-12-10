package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Scores each loaded chunk for how much of a player base it looks like, and draws a
 * percentage, the way the reference client did.
 *
 * <p>The score is a weighted count of the things a base leaves behind: storage,
 * spawners, workstations, light sources, beds and the placed blocks players bring.
 * Natural terrain produces almost none of these, so a chunk above the threshold is
 * worth a look even before anyone is visible.
 */
public final class BaseHeat
extends Module {
    private final NumberSetting minPercent = this.addSetting(new NumberSetting(
            "Min Percent", "Chunks below this score are not drawn", 35.0, 1.0, 100.0, 1.0));
    private final NumberSetting maxMarkers = this.addSetting(new NumberSetting(
            "Max Markers", "Nearest chunks drawn per frame", 32.0, 1.0, 128.0, 1.0));
    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "Chunks further than this are ignored", 160.0, 32.0, 320.0, 16.0));
    private final BooleanSetting storage = this.addSetting(new BooleanSetting(
            "Storage", "Count chests, barrels, shulkers and ender chests", true));
    private final BooleanSetting spawners = this.addSetting(new BooleanSetting(
            "Spawners", "Count mob spawners", true));
    private final BooleanSetting machines = this.addSetting(new BooleanSetting(
            "Machines", "Count hoppers, dispensers, droppers and observers", true));
    private final BooleanSetting light = this.addSetting(new BooleanSetting(
            "Light Sources", "Count torches, lanterns, campfires and candles", true));
    private final BooleanSetting beds = this.addSetting(new BooleanSetting(
            "Beds", "Count beds and respawn anchors", true));
    private final BooleanSetting tracers = this.addSetting(new BooleanSetting(
            "Tracers", "Line from the camera to each scored chunk", true));
    private final BooleanSetting labels = this.addSetting(new BooleanSetting(
            "Labels", "Show the score and the distance", true));
    private final ColorSetting highColor = this.addSetting(new ColorSetting(
            "High Color", "Colour for chunks at or above the alert percent", 0xFFFF4040));
    private final ColorSetting lowColor = this.addSetting(new ColorSetting(
            "Low Color", "Colour for chunks above the minimum but below the alert", 0xFFFFB040));
    private final NumberSetting alertPercent = this.addSetting(new NumberSetting(
            "Alert Percent", "Score that turns the marker red", 70.0, 1.0, 100.0, 1.0));
    private final EspStyle style;

    private final Map<Long, Score> scores = new ConcurrentHashMap<>();

    public BaseHeat() {
        super("Base Heat", "Scores every loaded chunk for how much of a player base it looks like, as a percentage", Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting, false);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
        ClientChunkEvents.CHUNK_LOAD.register(this::onChunkLoad);
        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> this.scores.remove(chunk.getPos().toLong()));
    }

    @Override
    public void onDisable() {
        this.scores.clear();
    }

    public List<Setting<?>> detectionSettings() {
        return List.of(this.storage, this.spawners, this.machines, this.light, this.beds);
    }

    public List<Setting<?>> markerSettings() {
        return List.of(this.minPercent, this.alertPercent, this.maxMarkers, this.range, this.tracers, this.labels);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.highColor, this.lowColor);
    }

    private void onChunkLoad(ClientWorld world, WorldChunk chunk) {
        if (!this.isRuntimeActive()) {
            return;
        }
        Score score = this.measure(world, chunk);
        if (score.percent() < 1.0) {
            this.scores.remove(chunk.getPos().toLong());
        } else {
            this.scores.put(chunk.getPos().toLong(), score);
        }
    }

    /**
     * Turn the leftovers of a base into one percentage.
     *
     * <p>Each category contributes a fixed weight, so a chunk with three chests and a
     * spawner reads higher than one with a few torches. The total is capped at 100.
     */
    private Score measure(ClientWorld world, WorldChunk chunk) {
        ChunkPos pos = chunk.getPos();
        int container = 0;
        int spawner = 0;
        int machine = 0;
        int lights = 0;
        int sleep = 0;

        if (this.storage.getValue() || this.spawners.getValue()) {
            for (BlockEntity entity : chunk.getBlockEntities().values()) {
                if (!(entity instanceof ChestBlockEntity
                        || entity instanceof BarrelBlockEntity
                        || entity instanceof ShulkerBlockEntity
                        || entity instanceof EnderChestBlockEntity)) {
                    continue;
                }
                if (this.storage.getValue()) {
                    ++container;
                }
            }
        }

        BlockPos.Mutable cursor = new BlockPos.Mutable();
        int top = world.getTopY(Heightmap.Type.WORLD_SURFACE, pos.getStartX(), pos.getStartZ());
        int floor = chunk.getBottomY();
        ChunkSection[] sections = chunk.getSectionArray();
        for (int index = 0; index < sections.length; ++index) {
            ChunkSection section = sections[index];
            if (section == null || section.isEmpty()) {
                continue;
            }
            int baseY = index * 16 + floor;
            if (baseY > top) {
                continue;
            }
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    for (int y = 0; y < 16; ++y) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (state.isAir()) {
                            continue;
                        }
                        if (this.spawners.getValue() && state.isOf(Blocks.SPAWNER)) {
                            ++spawner;
                        } else if (this.machines.getValue() && isMachine(state)) {
                            ++machine;
                        } else if (this.light.getValue() && state.getLuminance() >= 10) {
                            ++lights;
                        } else if (this.beds.getValue() && (state.isOf(Blocks.RED_BED) || state.isOf(Blocks.RESPAWN_ANCHOR))) {
                            ++sleep;
                        }
                    }
                }
            }
        }

        double points = Math.min(40, container * 8)
                + Math.min(25, spawner * 25)
                + Math.min(15, machine * 3)
                + Math.min(12, lights * 0.4)
                + Math.min(8, sleep * 4);
        double percent = Math.min(100.0, points);
        return new Score(percent, container, spawner, machine, lights, sleep);
    }

    private static boolean isMachine(BlockState state) {
        return state.isOf(Blocks.HOPPER)
                || state.isOf(Blocks.DISPENSER)
                || state.isOf(Blocks.DROPPER)
                || state.isOf(Blocks.OBSERVER)
                || state.isOf(Blocks.PISTON)
                || state.isOf(Blocks.STICKY_PISTON)
                || state.isOf(Blocks.CRAFTER);
    }

    private void draw() {
        if (!this.isRuntimeActive()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        double min = this.minPercent.getValue();
        double limit = this.range.getValue();
        double limitSquared = limit * limit;
        Vec3d eye = client.gameRenderer.getCamera().getCameraPos();
        Vec3d origin = client.player.getLerpedPos(1.0f);
        List<Entry> nearby = new ArrayList<>();
        for (Map.Entry<Long, Score> entry : this.scores.entrySet()) {
            if (entry.getValue().percent() < min) {
                continue;
            }
            ChunkPos pos = new ChunkPos(entry.getKey());
            Vec3d center = new Vec3d(pos.getStartX() + 8.0, origin.y, pos.getStartZ() + 8.0);
            if (center.squaredDistanceTo(origin) > limitSquared) {
                continue;
            }
            nearby.add(new Entry(center, entry.getValue()));
        }
        nearby.sort(Comparator.comparingDouble(entry -> entry.center().squaredDistanceTo(origin)));
        int cap = (int) (double) this.maxMarkers.getValue();
        for (int i = 0; i < nearby.size() && i < cap; ++i) {
            Entry entry = nearby.get(i);
            Vec3d center = entry.center();
            int color = entry.score().percent() >= this.alertPercent.getValue()
                    ? this.highColor.getValue()
                    : this.lowColor.getValue();
            this.style.box(new Box(center.x - 8.0, center.y - 3.0, center.z - 8.0,
                    center.x + 8.0, center.y + 3.0, center.z + 8.0), "Corners", color);
            if (this.tracers.getValue()) {
                this.style.line(eye, center, color);
            }
            if (this.labels.getValue()) {
                int distance = (int) Math.round(Math.sqrt(center.squaredDistanceTo(origin)));
                this.style.label(center.add(0.0, 3.4, 0.0),
                        "Base " + (int) Math.round(entry.score().percent()) + "% " + distance + " m", color);
            }
        }
    }

    private record Entry(Vec3d center, Score score) {
    }

    private record Score(double percent, int storage, int spawners, int machines, int lights, int beds) {
    }
}
