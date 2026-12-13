package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.KozyEsp;
import com.blacklist.basefinding.WorldGfx;
import com.blacklist.module.Category;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.RandomSplitter;
import net.minecraft.util.math.random.Xoroshiro128PlusPlusRandom;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Finds chunks a player has covered over with deepslate, given the server's seed.
 *
 * <p>The world generator only places deepslate where the seed says it should, and it only
 * does so between y=1 and y=7. So a deepslate block at y=3 in a column where the generator
 * would have put stone could only have got there because somebody placed it. A filled-in
 * chunk is the signature of a base whose floor was dug out and covered.
 *
 * <p>The generator's answer is computed, not stored, and it depends on the seed. That is why
 * the seed is an input: without it there is nothing to compare against, and the module says
 * so and switches itself off rather than guessing.
 *
 * <p>Chunks are analysed on one background thread. Reading a chunk's blocks is cheap but
 * doing a few hundred of them in a single tick is not, and this is the kind of scan that
 * would show up as a stutter exactly when the player is moving into new terrain.
 */
public final class SeedChunkFinder extends BaseModule {
    private final BaseSetting.Text seed = this.setting(
            new BaseSetting.Text("Seed", value -> { }).persistValue());
    private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
    private final BaseSetting.Hue colour = this.setting(
            new BaseSetting.Hue("Color", 0.55f).wheel());
    private final BaseSetting.Num shape = this.setting(
            new BaseSetting.Num("Shape Mode", 0.0, 0.0, 2.0, 1.0));
    private final BaseSetting.Num renderY = this.setting(
            new BaseSetting.Num("Render Y", 63.0, -64.0, 320.0, 1.0));

    private final Set<ChunkPos> suspicious = ConcurrentHashMap.newKeySet();
    private final Set<Long> seen = ConcurrentHashMap.newKeySet();
    private volatile RandomSplitter deepslateRandom;
    private ExecutorService executor;
    private String activeSeed = "";
    private World lastWorld;
    private int ticks;

    public SeedChunkFinder() {
        super("Seed Chunk Finder bf", "Flags chunks filled with deepslate the seed would not have placed",
                Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (!this.start()) {
            KozyEsp.info(this.getName(), "Set a valid numeric server seed first.");
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        if (this.executor != null) {
            this.executor.shutdownNow();
        }
        this.executor = null;
        this.suspicious.clear();
        this.seen.clear();
    }

    private boolean start() {
        long worldSeed;
        try {
            worldSeed = Long.parseLong(seed.value().trim());
        } catch (NumberFormatException notANumber) {
            return false;
        }
        this.deepslateRandom = new Xoroshiro128PlusPlusRandom(worldSeed)
                .nextSplitter()
                .split("minecraft:deepslate")
                .nextSplitter();
        this.activeSeed = seed.value().trim();
        if (this.executor != null) {
            this.executor.shutdownNow();
        }
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "BlackList-SeedChunkFinder");
            // Daemon so a scan in progress can never hold the game open.
            thread.setDaemon(true);
            return thread;
        });
        this.suspicious.clear();
        this.seen.clear();
        this.lastWorld = this.getMc().world;
        return true;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        boolean changed = !seed.value().trim().equals(this.activeSeed) || client.world != this.lastWorld;
        if (changed && !this.start()) {
            KozyEsp.info(this.getName(), "Set a valid numeric server seed first.");
            this.setEnabled(false);
            return;
        }
        if (++this.ticks % 5 != 0) {
            return;
        }
        ExecutorService pool = this.executor;
        if (pool == null) {
            return;
        }
        for (WorldChunk chunk : KozyEsp.loadedChunks()) {
            if (this.seen.add(chunk.getPos().toLong())) {
                pool.submit(() -> {
                    try {
                        this.analyze(chunk);
                    } catch (RuntimeException ignored) {
                        // A chunk can unload mid-scan; that is not an error worth a line.
                    }
                });
            }
        }
        if (this.ticks % 100 == 0) {
            // Unloaded chunks are dropped rather than remembered: the player has left, and
            // keeping them would slowly turn the set into a list of everywhere they have been.
            this.suspicious.removeIf(pos -> !client.world.getChunkManager().isChunkLoaded(pos.x, pos.z));
            this.seen.removeIf(packed -> !client.world.getChunkManager()
                    .isChunkLoaded(ChunkPos.getPackedX(packed), ChunkPos.getPackedZ(packed)));
        }
    }

    /**
     * Whether the generator itself would put deepslate at this position.
     *
     * <p>The band is y=1 to y=7 with a probability that falls off towards the top, so the
     * chance of the generator placing deepslate near y=7 is small. A block there is a much
     * stronger signal than one at y=2, which is why the check is per-height rather than a
     * flat "is there deepslate below zero".
     */
    private boolean shouldBeDeepslate(int x, int y, int z) {
        if (y <= 0) {
            return true;
        }
        if (y >= 8) {
            return false;
        }
        return this.deepslateRandom.split(x, y, z).nextFloat() < 1.0 - y / 8.0;
    }

    private void analyze(WorldChunk chunk) {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        ChunkPos position = chunk.getPos();
        Mutable cursor = new Mutable();
        for (int x = position.getStartX(); x < position.getStartX() + 16; x++) {
            for (int z = position.getStartZ(); z < position.getStartZ() + 16; z++) {
                for (int y = 1; y < 8; y++) {
                    cursor.set(x, y, z);
                    if (chunk.getBlockState(cursor).isOf(Blocks.DEEPSLATE)
                            && !this.shouldBeDeepslate(x, y, z)) {
                        if (this.suspicious.add(position) && notify.value()) {
                            int bx = position.getStartX();
                            int bz = position.getStartZ();
                            client.execute(() -> KozyEsp.info(this.getName(),
                                    "Suspicious chunk at X: " + bx + " Z: " + bz));
                        }
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void onWorld() {
        if (this.suspicious.isEmpty()) {
            return;
        }
        double y = renderY.value();
        int rgb = colour.rgb();
        int mode = shape.intValue();
        int line = mode == 1 ? 0 : 0xE6000000 | rgb;
        int fill = mode == 0 ? 0 : 0x60000000 | rgb;
        for (ChunkPos position : this.suspicious) {
            WorldGfx.box(position.getStartX(), y, position.getStartZ(),
                    position.getStartX() + 16, y + 0.1, position.getStartZ() + 16,
                    line, fill, 1, false);
        }
    }

    @Override
    protected void onWorldReset() {
        // Every stored chunk belongs to the old world's generator, so nothing here survives.
        this.suspicious.clear();
        this.seen.clear();
    }
}
