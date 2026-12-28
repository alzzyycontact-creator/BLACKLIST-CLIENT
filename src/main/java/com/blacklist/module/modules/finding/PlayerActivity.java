package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BoxVisibility;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Points at the chunks somebody built in, without needing to catch them in the act.
 *
 * <p>The core idea is that not every block a player places is worth the same. A chest could
 * be a farm chest; a shulker box, a beacon or an enchanting table could not. Those three are
 * what a base is actually made of, so they weigh the most, and a chunk only becomes a lead
 * when the total clears a bar. That is what keeps the map from filling with noise from
 * random players' temporary chests.
 *
 * <p>Spawners and trial spawners count against a chunk rather than for it: they exist in
 * the world already, so a chunk whose only interesting block is a spawner was probably not
 * built by anybody.
 *
 * <p>The score is turned into a percentage of the bar so the overlay can fade a weak lead
 * instead of drawing it as strongly as a shulker tower.
 */
public final class PlayerActivity extends Module {
    /** The score at which a chunk counts as a lead at all. */
    private static final int THRESHOLD = 8;

    private final NumberSetting minimum = this.addSetting(new NumberSetting(
            "Min %", "How sure a chunk has to be before it is drawn", 45.0, 10.0, 95.0, 5.0));
    private final BooleanSetting storage = this.addSetting(new BooleanSetting(
            "Storage Scan", "Score chunks by what is placed in them", true));
    private final NumberSetting ignoreNear = this.addSetting(new NumberSetting(
            "Ignore Near Me", "Blocks around the player that are not scanned", 32.0, 0.0, 128.0, 4.0));
    private final BooleanSetting notify = this.addSetting(new BooleanSetting(
            "Notify", "Write a chat line the first time a chunk becomes a lead", true));
    private final BooleanSetting chunkMarks = this.addSetting(new BooleanSetting(
            "Chunk Marks", "Highlight the chunk", true));
    private final BooleanSetting labels = this.addSetting(new BooleanSetting(
            "Labels", "Write the lead's reason above it", true));
    private final NumberSetting interval = this.addSetting(new NumberSetting(
            "Rescan", "Ticks between chunk reads", 40.0, 10.0, 200.0, 10.0));

    private final EspStyle style = new EspStyle(this::addSetting);
    private final Map<Long, Lead> leads = new HashMap<>();
    private final Set<Long> announced = new HashSet<>();
    /** Chunks already read this session, so a rescan does not repeat the same work. */
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int tick;

    public PlayerActivity() {
        super("Player Activity", "Scores chunks by what a player placed in them, shulkers counting most",
                Category.RENDER, -1);
        this.style.visibility(() -> true, () -> true, () -> true, () -> false);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    /** How many leads are on the map right now. */
    public int found() {
        return this.leads.size();
    }

    @Override
    public void onDisable() {
        this.leads.clear();
        this.announced.clear();
        this.scanned.clear();
        this.world = null;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world != this.world) {
            this.leads.clear();
            this.announced.clear();
            this.scanned.clear();
            this.world = client.world;
        }
        if (client.world == null || client.player == null) {
            return;
        }
        if (++this.tick % ((Double) this.interval.getValue()).intValue() != 0) {
            return;
        }
        if (!(Boolean) this.storage.getValue()) {
            return;
        }
        this.scan(client);
        this.prune();
    }

    private void scan(MinecraftClient client) {
        int reach = ((Integer) client.options.getViewDistance().getValue()).intValue();
        ChunkPos here = client.player.getChunkPos();
        double ignore = (Double) this.ignoreNear.getValue();
        double ignoreSquared = ignore * ignore;
        for (int cx = here.x - reach; cx <= here.x + reach; cx++) {
            for (int cz = here.z - reach; cz <= here.z + reach; cz++) {
                long key = new ChunkPos(cx, cz).toLong();
                if (this.scanned.contains(key)) {
                    continue;
                }
                double centreX = cx * 16.0 + 8.0;
                double centreZ = cz * 16.0 + 8.0;
                double dx = centreX - client.player.getX();
                double dz = centreZ - client.player.getZ();
                if (dx * dx + dz * dz < ignoreSquared) {
                    // Standing inside it, so every block would be "near"; the point of this
                    // module is what is out there, so the ring around the player is skipped.
                    continue;
                }
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                this.scanned.add(key);
                this.judge(cx, cz, key, chunk);
            }
        }
        // A long session crosses many chunks; the marks are a map, not a log, so the set is
        // dropped rather than grown without limit. The leads themselves stay.
        if (this.scanned.size() > 16384) {
            this.scanned.clear();
        }
    }

    private void judge(int cx, int cz, long key, WorldChunk chunk) {
        int score = 0;
        int ySum = 0;
        int counted = 0;
        boolean structure = false;
        boolean strong = false;
        Map<Class<?>, Integer> perType = new HashMap<>();
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            int weight = weight(blockEntity);
            if (weight < 0) {
                structure = true;
                continue;
            }
            if (weight == 0) {
                continue;
            }
            // Counting at most eight of one class keeps a single room of chests from
            // drowning out the shulker the base actually hinges on.
            int seen = perType.merge(blockEntity.getClass(), 1, Integer::sum);
            if (seen > 8) {
                continue;
            }
            score += weight;
            ySum += blockEntity.getPos().getY();
            counted++;
            if (weight >= 4) {
                strong = true;
            }
        }
        if (score < THRESHOLD) {
            return;
        }
        // A spawner on its own means a dungeon, not a base; the score is cut so it has to
        // carry real storage as well before it shows.
        if (structure && !strong) {
            score /= 4;
        }
        if (score < THRESHOLD) {
            return;
        }
        int y = counted == 0 ? 64 : ySum / counted;
        // Percentage of a full bar: a shulker tower alone reads high, one chest reads low.
        double percent = Math.min(100.0, 35.0 + score * 2.0);
        this.leads.put(key, new Lead(cx, cz, y, percent, counted + " blocks, score " + score));
        if ((Boolean) this.notify.getValue() && this.announced.add(key)) {
            MinecraftClient client = this.getMc();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("[Player Activity] lead at chunk "
                        + cx + ", " + cz + " (Y " + y + ") — " + counted + " blocks"), false);
            }
        }
    }

    /**
     * The weight of one block entity.
     *
     * <p>Negative means "this is world structure, not a build". Zero means "not evidence".
     * The ordering matters more than the exact numbers: a shulker box or an ender chest can
     * only get where it is because somebody carried it there, and that is what the score is
     * measuring. The list stays on classes confirmed present in this mapping.
     */
    private static int weight(BlockEntity blockEntity) {
        if (blockEntity instanceof MobSpawnerBlockEntity
                || blockEntity instanceof TrialSpawnerBlockEntity) {
            return -1;
        }
        if (blockEntity instanceof ShulkerBoxBlockEntity) {
            return 8;
        }
        if (blockEntity instanceof EnderChestBlockEntity) {
            return 6;
        }
        if (blockEntity instanceof HopperBlockEntity) {
            return 3;
        }
        if (blockEntity instanceof BarrelBlockEntity
                || blockEntity instanceof BrewingStandBlockEntity) {
            return 2;
        }
        if (blockEntity instanceof ChestBlockEntity) {
            return 1;
        }
        if (blockEntity instanceof FurnaceBlockEntity
                || blockEntity instanceof BlastFurnaceBlockEntity
                || blockEntity instanceof SmokerBlockEntity
                || blockEntity instanceof DispenserBlockEntity
                || blockEntity instanceof DropperBlockEntity) {
            return 1;
        }
        return 0;
    }

    /** Drops leads that no longer clear the bar after the player raises the minimum. */
    private void prune() {
        double bar = (Double) this.minimum.getValue();
        this.leads.values().removeIf(lead -> lead.percent < bar);
    }

    private void draw() {
        MinecraftClient client = this.getMc();
        if (!this.isRuntimeActive() || !this.isInGame() || this.leads.isEmpty()) {
            return;
        }
        if (!(Boolean) this.chunkMarks.getValue() || client.player == null) {
            return;
        }
        for (Lead lead : this.leads.values()) {
            Box box = new Box(lead.cx * 16.0 + 0.05, lead.y - 0.9, lead.cz * 16.0 + 0.05,
                    lead.cx * 16.0 + 15.95, lead.y + 1.4, lead.cz * 16.0 + 15.95);
            if (BoxVisibility.fraction(box) <= 0.0f) {
                continue;
            }
            int tint = ColorUtil.alpha(0xFFB388FF, Math.min(1.0, lead.percent / 100.0));
            this.style.box(box, "Filled", tint);
            if ((Boolean) this.labels.getValue()) {
                this.style.label(new net.minecraft.util.math.Vec3d(box.getCenter().x, box.maxY + 0.4,
                        box.getCenter().z), lead.reason, tint);
            }
        }
    }

    /** One chunk lead: where, how high, how sure, and why. */
    private record Lead(int cx, int cz, int y, double percent, String reason) {
    }
}
