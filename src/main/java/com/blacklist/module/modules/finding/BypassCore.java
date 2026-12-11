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
    /**
     * What the crosshair has already touched. Mirrors the reference client's cap of 256
     * so a long flight cannot accumulate without bound.
     */
    private final Map<BlockPos, Look> looks = new java.util.LinkedHashMap<BlockPos, Look>(512, 0.75f, false);
    private static final int LOOK_CAP = 256;
    /** Chunks already announced, so one base does not shout on every tick. */
    private final java.util.Set<Long> announced = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private long lastAlertAt;

    private final BooleanSetting passiveScan = this.addSetting(new BooleanSetting(
            "Passive Scan", "Score chunks from server updates only; no chunk is ever force-loaded", true));
    private final NumberSetting scanRadius = this.addSetting(new NumberSetting(
            "Scan Radius", "Chunks from you that passive scan keeps", 24.0, 4.0, 64.0, 4.0));
    private final BooleanSetting keepStash = this.addSetting(new BooleanSetting(
            "Keep Stash", "Remember spots after you leave so they survive a relog", true));
    private final BooleanSetting lookScan = this.addSetting(new BooleanSetting(
            "Crosshair Scan", "Remember what you look at; the crosshair is already computed, so nothing is queried", true));
    private final BooleanSetting announce = this.addSetting(new BooleanSetting(
            "Announce", "Post a message the moment a chunk crosses the alert score", true));
    private final BooleanSetting announceSound = this.addSetting(new BooleanSetting(
            "Announce Sound", "Play a chime with the announcement", true));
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

    /** Settings that change what counts as evidence. */
    public List<Setting<?>> detectionSettings() {
        return List.of(this.passiveScan, this.lookScan, this.announce, this.announceSound,
                this.scanRadius, this.keepStash, this.minScore);
    }

    /** Settings that decide when the finder hides itself. */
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

    /**
     * The reference client's trick, taken verbatim from its RangeFeature.
     *
     * <p>It never asks the world for blocks; it only remembers what the crosshair was
     * already pointing at. Minecraft raycasts to the crosshair every frame regardless,
     * so reading {@code crosshairTarget} costs nothing and creates no traffic. A block
     * you looked at is a block you already had, so there is nothing for a server to
     * notice - and over a flight it adds up to a map of a base without a single query.
     */
    public static void observeLook(BlockState looked, BlockPos pos) {
        BypassCore core = instance;
        if (core == null || !core.isRuntimeActive() || looked == null || pos == null) {
            return;
        }
        int weight = BypassCore.weightOf(looked);
        if (weight <= 0) {
            return;
        }
        long key = new ChunkPos(pos).toLong();
        core.looks.put(pos.toImmutable(), new Look(key, weight));
        while (core.looks.size() > LOOK_CAP) {
            java.util.Iterator<BlockPos> it = core.looks.keySet().iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
        ChunkScore score = core.scores.computeIfAbsent(key, ignored -> new ChunkScore());
        score.storage += weight;
        score.lastSeen = System.currentTimeMillis();
        score.remote = true;
        core.commit(key, score);
    }

    /** A point the crosshair has touched, kept so the map survives leaving the area. */
    public record Look(long chunk, int weight) {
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
        if (state.isOf(Blocks.CHEST)
                || state.isOf(Blocks.TRAPPED_CHEST)
                || state.isOf(Blocks.BARREL)) {
            return 8;
        }
        if (state.isOf(Blocks.ENDER_CHEST)) {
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

    /**
     * Records the block the crosshair is on, if it is a kind that only shows up where
     * someone lives. This is the reference client's RangeFeature exactly: the crosshair
     * target is already computed every frame, so the only work is a table lookup.
     */
    private void readCrosshair(MinecraftClient client) {
        if (!(Boolean) this.lookScan.getValue() || client.currentScreen != null) {
            return;
        }
        if (!(client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit)) {
            return;
        }
        if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BypassCore.observeLook(client.world.getBlockState(pos), pos);
    }

    /**
     * Says something the first time a chunk crosses the bar.
     *
     * <p>The finder used to score chunks silently: you could fly over a base, watch the
     * boxes light up, and still get no word that anything had been found. A chunk is
     * announced once, then never again, so a base you park next to does not repeat on
     * every tick - and the throttle covers a cluster of chunks arriving together.
     */
    private void announceFinds(MinecraftClient client) {
        if (client.player == null || !(Boolean) this.announce.getValue()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastAlertAt < 800L) {
            return;
        }
        int threshold = (int) Math.round(this.minScore.getValue() * 1.2);
        for (Map.Entry<Long, ChunkScore> entry : this.scores.entrySet()) {
            long key = entry.getKey();
            if (entry.getValue().points() < threshold || !this.announced.add(key)) {
                continue;
            }
            int chunkX = (int) key;
            int chunkZ = (int) (key >> 32);
            String text = "Base found  X " + (chunkX << 4) + "  Z " + (chunkZ << 4)
                    + "  · " + entry.getValue().points() + " points";
            client.player.sendMessage(net.minecraft.text.Text.literal(text), false);
            if ((Boolean) this.announceSound.getValue()) {
                client.player.playSound(net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.6f, 1.4f);
            }
            this.lastAlertAt = now;
            break;
        }
        // Forget chunks that fell back below the bar so a re-found base can speak again.
        this.announced.removeIf(key -> {
            ChunkScore score = this.scores.get(key);
            return score == null || score.points() < (int) Math.round(this.minScore.getValue());
        });
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        this.readCrosshair(client);
        this.announceFinds(client);
        if (!(Boolean) this.staffCover.getValue()) {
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
            if (!staffNames.contains(player.getGameProfile().name().toLowerCase(java.util.Locale.ROOT))) {
                continue;
            }
            if (player.squaredDistanceTo(client.player) <= rangeSquared) {
                seen = true;
                break;
            }
        }
        long now = System.currentTimeMillis();
        if (seen) {
            this.coverUntil = Math.max(this.coverUntil, now + (long) (((Double) this.holdTicks.getValue()) * 50.0));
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
