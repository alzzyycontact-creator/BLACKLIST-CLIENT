package com.blacklist.module.modules.finding;

import com.blacklist.loader.ChunkSurvey;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Finds bases by the beehives in them.
 *
 * <p>A honey level of five only happens where somebody has planted flowers nearby and
 * left the bees alone for long enough, which never happens in wild terrain on fire. It
 * is the cheapest honest signal there is: one block, read from chunks that are already
 * loaded, no traffic at all.
 *
 * <p>Chunks are only counted after they have been loaded for a full settling period,
 * because a hive fills while you watch it and the first look would otherwise always
 * read empty. Nearby hits merge into one marker so a cluster of hives reports once,
 * at its middle, instead of scattering across the map.
 */
public final class HiveChunkFinder
extends ChunkFinderModule {
    /** Ticks a chunk has to stay loaded before its hives are trusted. */
    private static final int SETTLE_TICKS = 200;
    /** Chunks examined per tick, the same budget the reference client uses. */
    private static final int PER_TICK = 8;

    private final NumberSetting mergeRadius = this.addSetting(new NumberSetting(
            "Merge Radius", "Hives within this many chunks merge into one midpoint marker", 4.0, 1.0, 8.0, 1.0));

    private final Set<Long> flagged = ConcurrentHashMap.newKeySet();
    private final Set<Long> announced = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<Long, Integer> firstSeen = new ConcurrentHashMap<>();
    private volatile Set<Long> merged = Set.of();
    private int cursor;
    private int ticks;
    private boolean dirty = true;
    private int mergedAt = -1;

    public HiveChunkFinder() {
        super("Chunk Finder", "Finds bases by full beehives: a honey level of five means flowers and a player");
        this.mergeRadius.onChange(v -> this.dirty = true);
    }

    @Override
    public List<Setting<?>> detectionSettings() {
        return List.of(this.mergeRadius);
    }

    @Override
    protected ChunkSurvey survey() {
        return null;
    }

    @Override
    protected ChunkSurvey attachedSurvey() {
        return null;
    }

    @Override
    protected ChunkSurvey.Host view() {
        return null;
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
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
            int dx = index % side - viewDistance;
            int dz = index / side - viewDistance;
            int chunkX = here.x + dx;
            int chunkZ = here.z + dz;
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
                this.announce(new ChunkPos(chunkX, chunkZ), key);
            } else if (this.flagged.remove(key)) {
                this.dirty = true;
            }
        }
        this.forgetFar(here, viewDistance);
        if (this.dirty || (Double) this.mergeRadius.getValue() != this.mergedAt) {
            this.rebuild();
        }
    }

    private void announce(ChunkPos pos, long key) {
        if (this.announced.add(key)) {
            com.blacklist.render.RenderServices.findingNotify(
                    this.getName(), "X " + pos.getCenterX() + " Z " + pos.getCenterZ());
        }
    }

    /** Drops chunks that left view so the map reflects what is still real. */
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

    /**
     * Groups neighbouring flags and keeps one point per group, at its middle. A base
     * with six hives should read as one place, not six markers that overlap the map.
     */
    private void rebuild() {
        this.dirty = false;
        this.mergedAt = ((Double) this.mergeRadius.getValue()).intValue();
        Set<Long> source = new HashSet<>(this.flagged);
        if (source.size() < 2) {
            this.merged = Set.copyOf(source);
            return;
        }
        int radius = Math.max(1, this.mergedAt);
        Set<Long> seen = new HashSet<>();
        Set<Long> out = new HashSet<>();
        for (long start : source) {
            if (!seen.add(start)) {
                continue;
            }
            List<Long> group = new ArrayList<>();
            java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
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

    private long midpoint(List<Long> group) {
        long sumX = 0L;
        long sumZ = 0L;
        for (long key : group) {
            sumX += ChunkPos.getPackedX(key);
            sumZ += ChunkPos.getPackedZ(key);
        }
        return ChunkPos.toLong((int) Math.round((double) sumX / group.size()), (int) Math.round((double) sumZ / group.size()));
    }

    /** A chunk holds a full hive if any section reports a level-five hive or nest. */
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

    /** Chunks currently standing as one merged find; read by the renderer. */
    public Set<Long> findings() {
        return this.merged;
    }

    @Override
    public String getStatus() {
        return this.merged.size() + " found";
    }
}
