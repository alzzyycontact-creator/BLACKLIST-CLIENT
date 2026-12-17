package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BoxVisibility;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Finds bases by counting what a base is made of, chunk by chunk.
 *
 * <p>Two independent signals feed this. Storage is the strong one: a chunk holding four
 * or more chests, barrels or shulkers is not a mining outpost. Spawners are the second,
 * because a grinder builds itself around one. Either alone is enough to flag a chunk, so
 * a stash with no spawner and a mob farm with no storage both land here.
 *
 * <p>The scan reads only chunks the client already has. That matters: asking the server
 * for chunks it never sent is exactly what a base finder is not allowed to do, and it is
 * also what makes the difference between a finder that survives a session and one that
 * does not.
 *
 * <p>Group merge exists because a real base is rarely one chunk. When four chunks each
 * hold a chest wall, drawing four boxes is noise; this walks the neighbours and keeps the
 * densest chunk, carrying the total into its label.
 */
public final class BaseFinder extends Module {
    /**
     * What counts as storage.
     *
     * <p>Matched by block entity class rather than by {@code BlockEntityType} constant:
     * this mapping of the game has no public type fields, so the class is the honest
     * test. A barrel in a farm is still storage, which is why the list is this long.
     */
    private static boolean isStorage(BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity
                || blockEntity instanceof EnderChestBlockEntity
                || blockEntity instanceof ShulkerBoxBlockEntity
                || blockEntity instanceof BarrelBlockEntity
                || blockEntity instanceof HopperBlockEntity
                || blockEntity instanceof DispenserBlockEntity
                || blockEntity instanceof DropperBlockEntity
                || blockEntity instanceof FurnaceBlockEntity
                || blockEntity instanceof BlastFurnaceBlockEntity
                || blockEntity instanceof SmokerBlockEntity
                || blockEntity instanceof BrewingStandBlockEntity;
    }

    /** Mob and trial spawners, the second reason a chunk is worth a look. */
    private static boolean isSpawner(BlockEntity blockEntity) {
        return blockEntity instanceof MobSpawnerBlockEntity
                || blockEntity instanceof TrialSpawnerBlockEntity;
    }

    private final BooleanSetting storage = this.addSetting(new BooleanSetting(
            "Storage", "Flag chunks with a run of chests, barrels or shulkers", true));
    private final NumberSetting minimumStorage = this.addSetting(new NumberSetting(
            "Minimum Storage", "How many storage blocks a chunk needs before it counts",
            4.0, 1.0, 64.0, 1.0));
    private final BooleanSetting merge = this.addSetting(new BooleanSetting(
            "Merge Groups", "Keep only the densest chunk of a run of neighbouring ones", true));
    private final NumberSetting groupGap = this.addSetting(new NumberSetting(
            "Group Distance", "How many chunks apart two hits still count as one base",
            2.0, 1.0, 4.0, 1.0));
    private final BooleanSetting spawners = this.addSetting(new BooleanSetting(
            "Spawners", "Flag chunks holding a spawner", true));
    private final BooleanSetting players = this.addSetting(new BooleanSetting(
            "Players", "Flag the chunk another player is standing in", true));
    private final NumberSetting minY = this.addSetting(new NumberSetting(
            "Min Y", "Lowest height a hit can be found at", -64.0, -64.0, 320.0, 1.0));
    private final NumberSetting maxY = this.addSetting(new NumberSetting(
            "Max Y", "Highest height a hit can be found at", 2.0, -64.0, 320.0, 1.0));
    private final NumberSetting interval = this.addSetting(new NumberSetting(
            "Rescan", "Seconds between scans", 10.0, 1.0, 60.0, 1.0));
    private final BooleanSetting notify = this.addSetting(new BooleanSetting(
            "Notify", "Announce a new hit in chat the first time it is seen", true));
    private final NumberSetting fillOpacity = this.addSetting(new NumberSetting(
            "Fill Opacity", "Opacity of the chunk box interior", 12.0, 0.0, 60.0, 1.0));
    private final NumberSetting lineOpacity = this.addSetting(new NumberSetting(
            "Line Opacity", "Opacity of the chunk box edges", 90.0, 0.0, 100.0, 1.0));
    private final BooleanSetting seeThrough = this.addSetting(new BooleanSetting(
            "See Through", "Draw hits even when a wall is in the way", true));
    private final ModeSetting shape = this.addSetting(new ModeSetting(
            "Shape", "How each chunk is drawn", "Both", "Lines", "Sides", "Both"));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final Map<Long, Hit> hits = new HashMap<>();
    private final Set<Long> announced = new HashSet<>();
    private ClientWorld world;
    private int ticks;
    private final ArrayDeque<Long> pendingChunks = new ArrayDeque<>();
    private final Map<Long, Hit> pendingHits = new HashMap<>();

    public BaseFinder() {
        super("Base Finder", "Flags chunks holding a stash or a spawner, and merges runs into one base",
                Category.RENDER, -1);
        // Only the fill toggle drives the interior; edges are always drawn. Passing the
        // same supplier for both keeps EspStyle from adding its own duplicate switch.
        this.style.visibility(() -> true, () -> true, () -> (Boolean) this.seeThrough.getValue(), () -> false);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    @Override
    public void onDisable() {
        this.hits.clear();
        this.announced.clear();
        this.pendingChunks.clear();
        this.pendingHits.clear();
        this.world = null;
    }

    private boolean inRange(int y) {
        double low = Math.min((Double) this.minY.getValue(), (Double) this.maxY.getValue());
        double high = Math.max((Double) this.minY.getValue(), (Double) this.maxY.getValue());
        return y >= low && y <= high;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world != this.world) {
            this.hits.clear();
            this.announced.clear();
            this.world = client.world;
            this.ticks = 0;
            this.pendingChunks.clear();
            this.pendingHits.clear();
        }
        if (client.world == null || client.player == null) {
            return;
        }
        if (this.pendingChunks.isEmpty()) {
            if (++this.ticks < (Double) this.interval.getValue() * 20.0) return;
            this.ticks = 0;
            this.pendingHits.clear();
            int reach = client.options.getViewDistance().getValue();
            ChunkPos here = client.player.getChunkPos();
            for (int cx = here.x - reach; cx <= here.x + reach; cx++) {
                for (int cz = here.z - reach; cz <= here.z + reach; cz++) {
                    this.pendingChunks.addLast(ChunkPos.toLong(cx, cz));
                }
            }
        }
        // Publish only a complete pass: yielding must not erase the previous results.
        for (int n = 0; n < 4 && !this.pendingChunks.isEmpty()
                && !com.blacklist.basefinding.ScanBudget.exhausted(); n++) {
            long key = this.pendingChunks.removeFirst();
            WorldChunk chunk = client.world.getChunkManager().getWorldChunk(
                    ChunkPos.getPackedX(key), ChunkPos.getPackedZ(key), false);
            if (chunk == null) continue;
            int storageCount = 0;
            int storageY = 0;
            for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                int y = blockEntity.getPos().getY();
                if (!this.inRange(y)) continue;
                if (isSpawner(blockEntity)) {
                    if (this.spawners.getValue()) this.pendingHits.put(key, new Hit("Spawner", y, 0, List.of(key)));
                } else if (this.storage.getValue() && isStorage(blockEntity)) {
                    storageCount++;
                    storageY = y;
                }
            }
            if (this.storage.getValue() && storageCount >= this.minimumStorage.getValue()) {
                this.pendingHits.putIfAbsent(key,
                        new Hit("Storage x" + storageCount, storageY, storageCount, List.of(key)));
            }
        }
        if (!this.pendingChunks.isEmpty()) return;
        this.publish(client);
    }

    private void publish(MinecraftClient client) {
        Map<Long, Hit> found = this.pendingHits;
        if ((Boolean) this.players.getValue()) {
            for (AbstractClientPlayerEntity other : client.world.getPlayers()) {
                if (other == client.player || !this.inRange(other.getBlockPos().getY())) {
                    continue;
                }
                long key = other.getChunkPos().toLong();
                found.putIfAbsent(key,
                        new Hit("Player", other.getBlockPos().getY(), 0, List.of(key)));
            }
        }

        if ((Boolean) this.merge.getValue()) {
            this.mergeGroups(found);
        }
        if ((Boolean) this.notify.getValue()) {
            this.announce(found);
        }
        found.values().forEach(hit -> this.announced.addAll(hit.group));
        this.hits.clear();
        this.hits.putAll(found);
    }

    /**
     * Collapses a run of neighbouring storage chunks into the densest one.
     *
     * <p>Breadth first rather than pairwise so a long base is walked once; each chunk checks only the fixed-size
     * neighbouring coordinate window, keeping cost linear in the number of hits.
     */
    private void mergeGroups(Map<Long, Hit> found) {
        List<Long> storageKeys = new ArrayList<>();
        found.forEach((key, hit) -> {
            if (hit.label.startsWith("Storage")) {
                storageKeys.add(key);
            }
        });
        Set<Long> done = new HashSet<>();
        int gap = ((Double) this.groupGap.getValue()).intValue();
        for (long start : storageKeys) {
            if (!done.add(start)) {
                continue;
            }
            List<Long> group = new ArrayList<>();
            ArrayDeque<Long> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                long current = queue.poll();
                group.add(current);
                int cx = ChunkPos.getPackedX(current);
                int cz = ChunkPos.getPackedZ(current);
                for (int dx = -gap; dx <= gap; dx++) {
                    for (int dz = -gap; dz <= gap; dz++) {
                        long other = ChunkPos.toLong(cx + dx, cz + dz);
                        Hit neighbour = found.get(other);
                        if (neighbour != null && neighbour.label.startsWith("Storage") && done.add(other)) {
                            queue.addLast(other);
                        }
                    }
                }
            }
            if (group.size() < 2) {
                continue;
            }
            long best = group.get(0);
            int total = 0;
            for (long member : group) {
                Hit hit = found.get(member);
                if (hit == null) {
                    continue;
                }
                total += hit.count;
                Hit bestHit = found.get(best);
                if (bestHit != null && hit.count > bestHit.count) {
                    best = member;
                }
            }
            Hit top = found.get(best);
            if (top == null) {
                continue;
            }
            for (long member : group) {
                found.remove(member);
            }
            // The label carries the group total, so a merged base still reports how much
            // was found rather than only the densest chunk's share.
            found.put(best, new Hit(
                    "Storage x" + top.count + " (" + total + " in " + group.size() + " chunks)",
                    top.y, top.count, List.copyOf(group)));
        }
    }

    private void announce(Map<Long, Hit> found) {
        found.forEach((key, hit) -> {
            boolean seen = false;
            for (long member : hit.group) {
                if (this.announced.contains(member)) {
                    seen = true;
                    break;
                }
            }
            if (seen || this.hits.containsKey(key)) {
                return;
            }
            ChunkPos pos = new ChunkPos(key);
            this.notification(hit.label + " at chunk " + pos.x + ", " + pos.z + " (Y " + hit.y + ")");
        });
    }

    private void notification(String message) {
        MinecraftClient client = this.getMc();
        if (client.player == null) {
            return;
        }
        client.player.sendMessage(net.minecraft.text.Text.literal("[Base Finder] " + message), false);
    }

    private void draw() {
        MinecraftClient client = this.getMc();
        if (!this.isRuntimeActive() || !this.isInGame() || this.hits.isEmpty()) {
            return;
        }
        if (client.world == null) {
            return;
        }
        int bottom = client.world.getBottomY();
        int top = client.world.getTopYInclusive() + 1;
        double line = (Double) this.lineOpacity.getValue() / 100.0;
        double fill = (Double) this.fillOpacity.getValue() / 100.0;
        boolean through = (Boolean) this.seeThrough.getValue();
        String mode = (String) this.shape.getValue();
        boolean wantLines = !mode.equals("Sides");
        boolean wantFill = !mode.equals("Lines");
        for (Map.Entry<Long, Hit> entry : this.hits.entrySet()) {
            ChunkPos pos = new ChunkPos(entry.getKey());
            Box box = new Box(pos.getStartX(), bottom, pos.getStartZ(),
                    pos.getStartX() + 16, top, pos.getStartZ() + 16);
            if (!through && BoxVisibility.fraction(box) <= 0.0f) {
                continue;
            }
            int tint = entry.getValue().color();
            // The chunk column is tall, so drawing it as a full filled box would flood
            // the screen; the line pass carries the shape and the fill only tints it.
            if (wantLines && line > 0.0) {
                this.style.box(box, "Filled", ColorUtil.alpha(tint, line));
            }
            if (wantFill && fill > 0.0) {
                this.style.box(box, "Filled", ColorUtil.alpha(tint, fill * line));
            }
        }
    }

    @Override
    public String getStatus() {
        return this.hits.size() + " bases" + (this.pendingChunks.isEmpty() ? "" : " (scanning)");
    }

    /** One chunk's find: what it holds, how many, and the chunks it merged with. */
    private record Hit(String label, int y, int count, List<Long> group) {
        /**
         * The colour this kind of hit draws in.
         *
         * <p>Storage, spawner and player are told apart by hue rather than by reading the
         * label, so a glance at the world is enough once the pattern is known.
         */
        int color() {
            if (this.label.startsWith("Storage")) {
                return 0x4DD0E1;
            }
            if (this.label.startsWith("Spawner")) {
                return 0xFF8A65;
            }
            return 0xFFD54F;
        }
    }
}
