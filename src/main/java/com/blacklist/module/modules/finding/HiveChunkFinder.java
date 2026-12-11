package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.RenderServices;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's ChunkFinderModule, ported whole.
 *
 * <p>A hive only reaches honey level five when a player has planted flowers nearby and
 * left the bees alone for a while, which does not happen in the wild. That makes it the
 * cheapest honest base signal there is: one block, read from chunks that are already
 * loaded, nothing on the wire.
 *
 * <p>Chunks are only trusted after two hundred ticks of being loaded, because a hive
 * fills while you watch and the first look would always read empty. Neighbouring hits
 * merge into one marker at their midpoint so a base with six hives reports once instead
 * of six times, and the alert goes through Render Services, which routes it to the pet.
 */
public final class HiveChunkFinder
extends Module {
    /** Ticks a chunk stays loaded before its hives are believed. */
    private static final int SETTLE_TICKS = 200;
    /** Chunks examined per tick, the reference client's budget. */
    private static final int PER_TICK = 8;
    /** Honey amber, the colour the reference client marks finds with. */
    private static final int HONEY = 0xFFFFB300;

    private final NumberSetting mergeRadius = this.addSetting(new NumberSetting(
            "Merge Radius", "Hives within this many chunks merge into one midpoint marker", 4.0, 1.0, 8.0, 1.0));
    private final BooleanSetting tracers = this.addSetting(new BooleanSetting(
            "Tracers", "Thin lines from the crosshair to each flagged chunk", false));
    private final NumberSetting markerY = this.addSetting(new NumberSetting(
            "Marker Y", "Height of the chunk markers", 64.0, -64.0, 320.0, 1.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final Set<Long> flagged = ConcurrentHashMap.newKeySet();
    private final Set<Long> announced = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<Long, Integer> firstSeen = new ConcurrentHashMap<>();
    private volatile Set<Long> merged = Set.of();
    private ClientWorld world;
    private int cursor;
    private int ticks;
    private boolean dirty = true;
    private int mergedAt = -1;

    public HiveChunkFinder() {
        super("Chunk Finder", "Finds bases by full beehives: honey level five means flowers and a player",
                Category.RENDER, -1);
        this.mergeRadius.onChange(value -> this.dirty = true);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.flagged.clear();
        this.announced.clear();
        this.firstSeen.clear();
        this.merged = Set.of();
        this.cursor = 0;
        this.ticks = 0;
        this.dirty = true;
        this.mergedAt = -1;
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
        this.ticks++;
        int viewDistance = client.options.getViewDistance().getValue();
        ChunkPos here = client.player.getChunkPos();
        int side = viewDistance * 2 + 1;
        int total = side * side;
        if (total <= 0) {
            return;
        }
        for (int i = 0; i < PER_TICK; i++) {
            int index = this.cursor % total;
            this.cursor = (this.cursor + 1) % total;
            int chunkX = here.x + (index % side - viewDistance);
            int chunkZ = here.z + (index / side - viewDistance);
            WorldChunk chunk = client.world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
            if (chunk == null || chunk.isEmpty()) {
                continue;
            }
            long key = ChunkPos.toLong(chunkX, chunkZ);
            this.firstSeen.putIfAbsent(key, this.ticks);
            boolean settled = this.ticks - this.firstSeen.get(key) >= SETTLE_TICKS;
            if (settled && hasFullHive(chunk)) {
                if (this.flagged.add(key)) {
                    this.dirty = true;
                }
                if (this.announced.add(key)) {
                    this.alert(new ChunkPos(chunkX, chunkZ));
                }
            } else if (this.flagged.remove(key)) {
                this.dirty = true;
            }
        }
        this.forgetFar(here, viewDistance);
        int radius = ((Double) this.mergeRadius.getValue()).intValue();
        if (this.dirty || radius != this.mergedAt) {
            this.rebuild(radius);
        }
    }

    private void alert(ChunkPos pos) {
        RenderServices.findingFound(this.getName(), pos.getCenterX(), ((Double) this.markerY.getValue()).intValue(),
                pos.getCenterZ(), "full hive");
    }

    private void forgetFar(ChunkPos here, int viewDistance) {
        int limit = viewDistance + 2;
        if (this.flagged.removeIf(key ->
                Math.abs(ChunkPos.getPackedX(key) - here.x) > limit
                        || Math.abs(ChunkPos.getPackedZ(key) - here.z) > limit)) {
            this.dirty = true;
        }
        this.firstSeen.keySet().removeIf(key ->
                Math.abs(ChunkPos.getPackedX(key) - here.x) > limit
                        || Math.abs(ChunkPos.getPackedZ(key) - here.z) > limit);
    }

    /** Groups neighbours and keeps one point per group, at its middle. */
    private void rebuild(int radius) {
        this.dirty = false;
        this.mergedAt = radius;
        Set<Long> source = new HashSet<>(this.flagged);
        if (source.size() < 2) {
            this.merged = Set.copyOf(source);
            return;
        }
        if (radius < 1) {
            radius = 1;
        }
        Set<Long> seen = new HashSet<>();
        Set<Long> out = new HashSet<>();
        for (long start : source) {
            if (!seen.add(start)) {
                continue;
            }
            List<Long> group = new ArrayList<>();
            ArrayDeque<Long> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                long current = queue.poll();
                group.add(current);
                int x = ChunkPos.getPackedX(current);
                int z = ChunkPos.getPackedZ(current);
                for (int ox = -radius; ox <= radius; ox++) {
                    for (int oz = -radius; oz <= radius; oz++) {
                        if (ox == 0 && oz == 0) {
                            continue;
                        }
                        long near = ChunkPos.toLong(x + ox, z + oz);
                        if (source.contains(near) && seen.add(near)) {
                            queue.add(near);
                        }
                    }
                }
            }
            out.add(group.size() == 1 ? group.get(0) : midpoint(group));
        }
        this.merged = Set.copyOf(out);
    }

    private static long midpoint(List<Long> group) {
        long sumX = 0L;
        long sumZ = 0L;
        for (long key : group) {
            sumX += ChunkPos.getPackedX(key);
            sumZ += ChunkPos.getPackedZ(key);
        }
        return ChunkPos.toLong((int) Math.round((double) sumX / group.size()),
                (int) Math.round((double) sumZ / group.size()));
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        double y = this.markerY.getValue();
        for (long key : this.merged) {
            int x = ChunkPos.getPackedX(key) << 4;
            int z = ChunkPos.getPackedZ(key) << 4;
            Box box = new Box(x, y - 0.1, z, x + 16.0, y + 0.1, z + 16.0);
            this.style.box(box, "Filled", HONEY);
            if (this.tracers.getValue()) {
                this.style.line(client.player.getEntityPos().add(0.0, client.player.getStandingEyeHeight(), 0.0),
                        new net.minecraft.util.math.Vec3d(x + 8.0, y, z + 8.0), HONEY);
            }
        }
    }

    private static boolean hasFullHive(WorldChunk chunk) {
        for (ChunkSection section : chunk.getSectionArray()) {
            if (section == null || section.isEmpty()) {
                continue;
            }
            if (!section.getBlockStateContainer().hasAny(HiveChunkFinder::full)) {
                continue;
            }
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        if (full(section.getBlockState(x, y, z))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean full(BlockState state) {
        return (state.isOf(Blocks.BEEHIVE) || state.isOf(Blocks.BEE_NEST))
                && state.contains(Properties.HONEY_LEVEL)
                && state.get(Properties.HONEY_LEVEL) == 5;
    }

    @Override
    public String getStatus() {
        return this.merged.size() + " found";
    }
}
