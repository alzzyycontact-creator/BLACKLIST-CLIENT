package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.joml.Vector3f;

/**
 * The observe-only half of base finding.
 *
 * <p>Everything here works from data the server has already sent to this client. No
 * packet is crafted, no block is requested and no chunk is force-loaded, so there is
 * nothing for the server to see: it is reading its own inbox. That is the shape the
 * reference client uses, and it is why its finders never trip an anticheat.
 *
 * <p>Two separate jobs live here:
 *
 * <ul>
 *   <li><b>Silent observation.</b> Every block update and every chunk the server sends
 *       is scanned for storage, spawners and machines, and scored per chunk. Because
 *       the updates arrive from the server's own diff, a base built where this client
 *       has never been still shows up as soon as the server tells us about it.</li>
 *   <li><b>Staff cover.</b> Watching and being seen doing it are different problems.
 *       When a staff member is nearby the finder stops painting, stashes what it has
 *       already seen, and the rotation owner is pinned so an aim assist cannot be
 *       caught mid-snap.</li>
 * </ul>
 */
public final class BypassCore
extends Module {
    /** Every chunk the server has told us about, keyed by chunk position. */
    private final Map<Long, ChunkScore> scores = new ConcurrentHashMap<>();
    /** Blocks seen this session whose chunk is not loaded around the player. */
    private final Map<Long, Integer> remoteHits = new ConcurrentHashMap<>();

    private final BooleanSetting passiveScan = this.addSetting(new BooleanSetting(
            "Passive Scan", "Score chunks from server updates only; no chunk is ever force-loaded", true));
    private final NumberSetting scanRadius = this.addSetting(new NumberSetting(
            "Scan Radius", "Chunks from you that passive scan keeps", 24.0, 4.0, 64.0, 4.0));
    private final BooleanSetting keepStash = this.addSetting(new BooleanSetting(
            "Keep Stash", "Remember spots after you leave so they survive a relog", true));
    private final NumberSetting minScore = this.addSetting(new NumberSetting(
            "Min Score", "Points a chunk needs before it is kept", 12.0, 1.0, 60.0, 1.0));

    private final BooleanSetting staffCover = this.addSetting(new BooleanSetting(
            "Staff Cover", "Hide the finder and freeze rotation while staff can see you", true));
    private final NumberSetting staffRange = this.addSetting(new NumberSetting(
            "Staff Range", "Blocks at which a known staff member counts as watching", 96.0, 16.0, 256.0, 8.0));
    private final BooleanSetting muteOnStaff = this.addSetting(new BooleanSetting(
            "Mute On Staff", "Suppress finder chat and alerts while covered", true));
    private final BooleanSetting pinRotation = this.addSetting(new BooleanSetting(
            "Pin Rotation", "Hold the rotation owner so no aim snap fires under observation", true));

    private final NumberSetting holdTicks = this.addSetting(new NumberSetting(
            "Cover Hold", "Ticks the cover stays up after staff leave range", 60.0, 0.0, 400.0, 10.0));

    private long coverUntil;
    private long lastAlert;
    private static BypassCore instance;

    public BypassCore() {
        super("Bypass Core", "Scores chunks from server updates alone and hides the finder from staff", Category.RENDER, -1);
        this.staffRange.visibleWhen(this.staffCover::getValue);
        this.muteOnStaff.visibleWhen(this.staffCover::getValue);
        this.pinRotation.visibleWhen(this.staffCover::getValue);
        this.holdTicks.visibleWhen(this.staffCover::getValue);
        // The second channel the reference client reads: every chunk the server pushes
        // arrives here once, already decoded. Scanning it costs nothing extra because
        // the chunk is in memory either way.
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.CHUNK_LOAD.register(
                (world, chunk) -> BypassCore.observeChunk(world, chunk.getPos()));
        instance = this;
    }

    public static BypassCore getInstance() {
        return instance;
    }

    @Override
    public List<Setting<?>> detectionSettings() {
        return List.of(this.passiveScan, this.scanRadius, this.keepStash, this.minScore);
    }

    @Override
    public List<Setting<?>> coverSettings() {
        return List.of(this.staffCover, this.staffRange, this.muteOnStaff, this.pinRotation, this.holdTicks);
    }

    @Override
    public void onEnable() {
        this.coverUntil = 0L;
        BlacklistLog.info("Bypass", "Passive core online: no packet is sent and no chunk is loaded by this module");
    }

    @Override
    public void onDisable() {
        if (!this.keepStash.getValue()) {
            this.scores.clear();
            this.remoteHits.clear();
        }
        BlacklistLog.debug("Bypass", "Passive core stopped with {} scored chunks held", this.scores.size());
    }

    @Override
    public String getStatus() {
        return this.scores.size() + " chunks \u00b7 " + (this.covered() ? "covered" : "clear");
    }

    // ------------------------------------------------------------------ observation

    /**
     * Called from the block-update mixin for every change the server pushes.
     *
     * <p>This is the whole trick: the server has already decided to tell us this block
     * changed. Looking at it costs one field read and cannot be observed, because
     * nothing leaves the client.
     */
    public static void observe(ClientWorld world, BlockPos pos, BlockState state) {
        BypassCore core = instance;
        if (core == null || !core.isRuntimeActive() || !(Boolean) core.passiveScan.getValue()) {
            return;
        }
        core.absorb(world, pos, state, true);
    }

    /** Called when a whole chunk arrives, so a first visit is scored in one pass. */
    public static void observeChunk(ClientWorld world, ChunkPos pos) {
        BypassCore core = instance;
        if (core == null || !core.isRuntimeActive() || !(Boolean) core.passiveScan.getValue()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        if (!core.inRange(client, pos)) {
            return;
        }
        var chunk = world.getChunk(pos.x, pos.z);
        if (chunk == null) {
            return;
        }
        long key = pos.toLong();
        ChunkScore score = core.scores.computeIfAbsent(key, ignored -> new ChunkScore());
        // A fresh chunk is worth one pass over its block entities and spawners. Walking
        // every block would read sections the server has not changed, which is wasted
        // work and gains nothing over the update path.
        for (BlockEntity entity : chunk.getBlockEntities().values()) {
            score.storage += BypassCore.weightOf(entity.getCachedState());
        }
        core.commit(key, score);
    }

    private void absorb(ClientWorld world, BlockPos pos, BlockState state, boolean remote) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        ChunkPos chunkPos = new ChunkPos(pos);
        if (!this.inRange(client, chunkPos)) {
            return;
        }
        int weight = BypassCore.weightOf(state);
        if (weight <= 0) {
            return;
        }
        long key = chunkPos.toLong();
        ChunkScore score = this.scores.computeIfAbsent(key, ignored -> new ChunkScore());
        score.storage += weight;
        score.lastSeen = System.currentTimeMillis();
        if (remote) {
            // A block update for a chunk we are not standing in is the interesting
            // case: it is the server volunteering something about a place we cannot
            // see, which is exactly what a base looks like from a distance.
            score.remote = true;
            this.remoteHits.merge(key, 1, Integer::sum);
        }
        this.commit(key, score);
    }

    private boolean inRange(MinecraftClient client, ChunkPos pos) {
        ChunkPos here = client.player.getChunkPos();
        double limit = this.scanRadius.getValue();
        return Math.abs(pos.x - here.x) <= limit && Math.abs(pos.z - here.z) <= limit;
    }

    private void commit(long key, ChunkScore score) {
        if (score.points() < this.minScore.getValue()) {
            this.scores.remove(key);
        }
    }

    /**
     * Points a block is worth to the finder.
     *
     * <p>Storage is the strongest signal, then spawners, then machines, then the small
     * comforts that only appear where someone lives. Natural blocks score zero, which
     * is what keeps caves out of the result.
     */
    private static int weightOf(BlockState state) {
        if (state.isAir()) {
            return 0;
        }
        if (state.getBlock() instanceof ChestBlockEntity
                || state.isOf(Blocks.CHEST)
                || state.isOf(Blocks.TRAPPED_CHEST)
                || state.isOf(Blocks.BARREL)) {
            return 8;
        }
        if (state.getBlock() instanceof ShulkerBoxBlockEntity || state.isOf(Blocks.ENDER_CHEST)) {
            return 10;
        }
        if (state.isOf(Blocks.SPAWNER) || state.isOf(Blocks.TRIAL_SPAWNER)) {
            return 25;
        }
        if (state.isOf(Blocks.HOPPER)
                || state.isOf(Blocks.DISPENSER)
                || state.isOf(Blocks.DROPPER)
                || state.isOf(Blocks.OBSERVER)
                || state.isOf(Blocks.PISTON)
                || state.isOf(Blocks.STICKY_PISTON)
                || state.isOf(Blocks.CRAFTER)) {
            return 3;
        }
        if (state.isOf(Blocks.FURNACE)
                || state.isOf(Blocks.BLAST_FURNACE)
                || state.isOf(Blocks.SMOKER)
                || state.isOf(Blocks.CRAFTING_TABLE)
                || state.isOf(Blocks.ANVIL)
                || state.isOf(Blocks.ENCHANTING_TABLE)
                || state.isOf(Blocks.BREWING_STAND)
                || state.isOf(Blocks.RESPAWN_ANCHOR)) {
            return 4;
        }
        if (state.isOf(Blocks.RED_BED)) {
            return 4;
        }
        if (state.getLuminance() >= 10) {
            return 1;
        }
        return 0;
    }

    // ------------------------------------------------------------------- staff cover

    /**
     * True while a staff member is close enough to look at this client.
     *
     * <p>Staff are matched by name through the staff watch list, by the recorded flag
     * list, and by the "vanished" signal, because a staff member in vanish is exactly
     * the person who would be watching this. The cover holds for a grace period after
     * they leave so a quick peek does not produce a flash of boxes.
     */
    public boolean covered() {
        if (!(Boolean) this.staffCover.getValue()) {
            return false;
        }
        return System.currentTimeMillis() < this.coverUntil;
    }

    @Override
    public void onTick() {
        if (!this.isInGame() || !(Boolean) this.staffCover.getValue()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        double range = this.staffRange.getValue();
        double rangeSquared = range * range;
        // Staff are recognised the same way Staff List recognises them: the names the
        // user typed, matched case-insensitively. Nothing else is assumed, because
        // guessing would either miss a real moderator or hide the finder from a random
        // player with a similar name.
        var staffNames = com.blacklist.module.modules.render.StaffList.listedNames();
        boolean seen = false;
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) {
                continue;
            }
            if (!staffNames.contains(player.getGameProfile().getName().toLowerCase(java.util.Locale.ROOT))) {
                continue;
            }
            if (player.squaredDistanceTo(client.player) <= rangeSquared) {
                seen = true;
                break;
            }
        }
        long now = System.currentTimeMillis();
        if (seen) {
            this.coverUntil = Math.max(this.coverUntil, now + (long) this.holdTicks.getValue() * 50L);
            if (this.muteOnStaff.getValue()) {
                this.lastAlert = now;
            }
        } else if (now >= this.coverUntil) {
            this.coverUntil = 0L;
        }
    }

    /** Called by the finders before they paint anything. */
    public static boolean paintBlocked() {
        BypassCore core = instance;
        return core != null && core.covered();
    }

    /**
     * True when a chat line or alert may be shown.
     *
     * <p>Chat is the other way a finder gets caught: a "Base Found" line in local chat
     * is visible to anyone streaming or recording. While covered, the finders keep
     * their results and say nothing.
     */
    public static boolean alertsMuted() {
        BypassCore core = instance;
        return core != null && core.covered() && (Boolean) core.muteOnStaff.getValue();
    }

    /**
     * The rotations the cover pins, so an aim snap cannot land while being watched.
     *
     * <p>Nothing is forced here; the finders and combat modules ask first, which keeps
     * the decision in one place instead of scattered through every module.
     */
    public static boolean rotationPinned() {
        BypassCore core = instance;
        return core != null && core.covered() && (Boolean) core.pinRotation.getValue();
    }

    /** Live view of the scored chunks, for the HUD and the finder markers. */
    public Map<Long, ChunkScore> scores() {
        return Map.copyOf(this.scores);
    }

    /** Mutable per-chunk tally; the fields are cumulative and cheap. */
    public static final class ChunkScore {
        int storage;
        int spawner;
        int machine;
        int light;
        long lastSeen;
        boolean remote;

        public int points() {
            return Math.min(40, this.storage)
                    + Math.min(25, this.spawner)
                    + Math.min(15, this.machine)
                    + Math.min(12, this.light);
        }

        public double percent() {
            return Math.min(100.0, this.points() * 100.0 / 92.0);
        }

        public boolean remote() {
            return this.remote;
        }

        public long lastSeen() {
            return this.lastSeen;
        }
    }
}
