package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.RenderServices;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/** 67-style full-honey signal; this is independent of the existing scanners. */
public final class ChunkFinderV2 extends Module {
    private final NumberSetting mergeRadius = addSetting(new NumberSetting("Merge Radius", "Merge nearby matching chunks", 4, 1, 8, 1));
    private final BooleanSetting fullOnly = addSetting(new BooleanSetting("Level 5 Only", "Require a completely full honey level; off also marks nests with honey 3-5", true));
    private final NumberSetting markerY = addSetting(new NumberSetting("Marker Y", "Height of chunk highlights", 55, -64, 320, 1));
    private final EspStyle style = new EspStyle(this::addSetting);
    private final Map<Long, Integer> firstSeen = new HashMap<>();
    private final Set<Long> matching = new HashSet<>();
    private final Set<Long> notified = new HashSet<>();
    private Set<Long> markers = Set.of();
    private ClientWorld world;
    private int tick;
    private int cursor;
    private int lastRadius = -1;
    private boolean dirty;

    public ChunkFinderV2() {
        super("Chunk Finder V2", "Marks loaded chunks with a full bee nest or hive; natural hives can match", Category.RENDER, -1);
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, chunk) -> {
            if (clientWorld == world) {
                long key = chunk.getPos().toLong();
                firstSeen.remove(key);
                notified.remove(key);
                if (matching.remove(key)) dirty = true;
            }
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> draw());
    }

    private void clear(ClientWorld next) {
        world = next;
        firstSeen.clear(); matching.clear(); notified.clear(); markers = Set.of();
        tick = 0; cursor = 0; dirty = false; lastRadius = -1;
    }

    @Override public void onEnable() { clear(getMc().world); }
    @Override public void onDisable() { clear(null); }

    @Override public void onTick() {
        if (!isInGame()) return;
        if (world != getMc().world) clear(getMc().world);
        tick++;
        int range = getMc().options.getViewDistance().getValue();
        ChunkPos center = getMc().player.getChunkPos();
        int width = range * 2 + 1;
        int count = width * width;
        for (int i = 0; i < 8; i++) {
            int index = cursor++ % count;
            if (cursor >= count) cursor = 0;
            int x = center.x + index % width - range;
            int z = center.z + index / width - range;
            WorldChunk chunk = world.getChunkManager().getWorldChunk(x, z, false);
            if (chunk == null || chunk.isEmpty()) continue;
            long key = ChunkPos.toLong(x, z);
            int first = firstSeen.computeIfAbsent(key, unused -> tick);
            boolean hit = tick - first >= 200 && hasHive(chunk, fullOnly.getValue());
            if (hit && matching.add(key)) dirty = true;
            if (!hit && matching.remove(key)) dirty = true;
            if (hit && notified.add(key)) RenderServices.findingNotify(getName(), "Full hive at X " + (x * 16 + 8) + " Z " + (z * 16 + 8));
        }
        if (matching.removeIf(key -> outOfRange(key, center, range))) dirty = true;
        firstSeen.keySet().removeIf(key -> outOfRange(key, center, range));
        notified.removeIf(key -> outOfRange(key, center, range));
        int radius = mergeRadius.getValue().intValue();
        if (dirty || radius != lastRadius) {
            markers = ChunkClusters.merge(matching, radius); dirty = false; lastRadius = radius;
        }
    }

    private static boolean outOfRange(long key, ChunkPos center, int range) {
        return Math.abs(ChunkPos.getPackedX(key) - center.x) > range || Math.abs(ChunkPos.getPackedZ(key) - center.z) > range;
    }

    private static boolean hive(BlockState state, boolean fullOnly) {
        if (!(state.isOf(Blocks.BEEHIVE) || state.isOf(Blocks.BEE_NEST)) || !state.contains(Properties.HONEY_LEVEL)) {
            return false;
        }
        int honey = state.get(Properties.HONEY_LEVEL);
        return fullOnly ? honey == 5 : honey >= 3;
    }

    private static boolean hasHive(WorldChunk chunk, boolean fullOnly) {
        for (ChunkSection section : chunk.getSectionArray()) {
            if (section == null || section.isEmpty()
                    || !section.getBlockStateContainer().hasAny(state -> hive(state, fullOnly))) continue;
            for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                if (hive(section.getBlockState(x, y, z), fullOnly)) return true;
            }
        }
        return false;
    }

    private void draw() {
        if (!isRuntimeActive() || !isInGame() || world != getMc().world) return;
        double y = markerY.getValue();
        for (long key : markers) {
            ChunkPos pos = new ChunkPos(key);
            Vec3d at = new Vec3d(pos.getStartX() + 8, y, pos.getStartZ() + 8);
            int color = style.color(-10101600, at.distanceTo(getMc().player.getEntityPos()), (getMc().options.getViewDistance().getValue() + 1.0) * 16, 1, pos.hashCode());
            style.box(new Box(pos.getStartX(), y - 0.1, pos.getStartZ(), pos.getStartX() + 16, y + 0.1, pos.getStartZ() + 16), "Filled", color);
        }
    }

    @Override public String getStatus() { return markers.size() + " zones"; }
}
