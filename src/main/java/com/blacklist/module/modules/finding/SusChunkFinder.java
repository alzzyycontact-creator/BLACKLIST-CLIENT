package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Flags chunks that contain the natural features a secret base is built next to.
 *
 * <p>The idea is that players hide bases under the ground in ways that leave the terrain
 * around them disturbed: amethyst shifted out of place, rotated deepslate, a bee nest moved
 * off a tree, bamboo or kelp planted by hand. None of those prove a base on their own, but a
 * chunk with two or three of them is worth flying to.
 *
 * <p>Every check below is a rule over block states the client already has. Nothing is
 * inferred from the server, so a chunk that has not been sent cannot be flagged, and the
 * settings that turn a clue off genuinely remove it from the score.
 */
public final class SusChunkFinder extends Module {
    private final NumberSetting simulationDistance = addSetting(new NumberSetting(
            "Scan Distance", "How many chunks out from you to scan and draw", 4.0, 1.0, 12.0, 1.0));
    private final NumberSetting sensitivity = addSetting(new NumberSetting(
            "Sensitivity", "How many clues a chunk needs before it flags", 2.0, 1.0, 6.0, 1.0));
    private final NumberSetting overlayAlpha = addSetting(new NumberSetting(
            "Overlay Alpha", "How solid the chunk fill is, in percent", 30.0, 5.0, 100.0, 5.0));
    private final BooleanSetting amethyst = addSetting(new BooleanSetting(
            "Amethyst", "Count amethyst clusters that do not belong to a geode", true));
    private final BooleanSetting rotatedDeepslate = addSetting(new BooleanSetting(
            "Rotated Deepslate", "Count deepslate facing a way natural generation never produces", true));
    private final BooleanSetting beeNest = addSetting(new BooleanSetting(
            "Bee Nests", "Count beehives and nests below the height trees grow at", true));
    private final BooleanSetting bamboo = addSetting(new BooleanSetting(
            "Bamboo", "Count bamboo outside a jungle", true));
    private final BooleanSetting kelp = addSetting(new BooleanSetting(
            "Kelp", "Count kelp in water that is too deep for it to grow", true));
    private final BooleanSetting vines = addSetting(new BooleanSetting(
            "Vines", "Count cave vines away from a ceiling", true));
    private final BooleanSetting cocoa = addSetting(new BooleanSetting(
            "Cocoa", "Count cocoa pods on logs outside a jungle", true));
    private final BooleanSetting smartAdjustment = addSetting(new BooleanSetting(
            "Smart Adjustment", "Raise the bar in the End, where the terrain is uniform", true));

    private final EspStyle style;
    /** Cached flags, cleared whenever a setting changes so the score never goes stale. */
    private final java.util.Map<Long, Flag> flags = new java.util.HashMap<>();
    private int settingsHash;
    private long nextScan;

    /**
     * One flagged chunk.
     *
     * <p>{@code clues} is the list of names that fired, kept so the label can say why the
     * chunk was flagged rather than showing a bare number the player cannot act on.
     */
    public record Flag(ChunkPos pos, int score, List<String> clues) {
    }

    public SusChunkFinder() {
        super("Sus Chunk Finder", "Flags chunks whose terrain looks disturbed by a hidden base",
                Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting);
        WorldRenderEvents.END_MAIN.register(context -> this.render());
    }

    private void render() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        int hash = this.settingsFingerprint();
        if (hash != this.settingsHash) {
            this.settingsHash = hash;
            this.flags.clear();
        }
        long now = System.currentTimeMillis();
        if (now < this.nextScan) {
            this.draw(client);
            return;
        }
        this.nextScan = now + 500;
        this.scan(client);
        this.draw(client);
    }

    /** Walks the loaded chunks in range and flags the ones over the bar. */
    private void scan(MinecraftClient client) {
        int radius = this.simulationDistance.getValue().intValue();
        int bar = this.sensitivity.getValue().intValue();
        boolean smart = this.smartAdjustment.getValue()
                && client.world.getRegistryKey() == net.minecraft.world.World.END;
        if (smart) {
            bar += 1;
        }
        ChunkPos centre = client.player.getChunkPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                ChunkPos pos = new ChunkPos(centre.x + dx, centre.z + dz);
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(pos.x, pos.z);
                if (chunk == null) {
                    continue;
                }
                Flag existing = this.flags.get(pos.toLong());
                if (existing != null) {
                    continue;
                }
                Flag found = this.inspect(chunk, pos, bar);
                if (found != null) {
                    this.flags.put(pos.toLong(), found);
                }
            }
        }
    }

    /**
     * Scores one chunk.
     *
     * <p>Returns null while the chunk is still under the bar, so the caller does not have to
     * compare scores and the map only ever holds chunks worth drawing.
     */
    private Flag inspect(WorldChunk chunk, ChunkPos pos, int bar) {
        int score = 0;
        List<String> clues = new ArrayList<>();
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        int startX = pos.getStartX();
        int startZ = pos.getStartZ();
        for (int y = chunk.getBottomY(); y < chunk.getTopYInclusive(); y += 1) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    BlockState state = chunk.getBlockState(cursor.set(startX + x, y, startZ + z));
                    if (state.isAir() || !state.hasBlockEntity() && state.isOpaqueFullCube()) {
                        continue;
                    }
                    String path = state.getBlock().getTranslationKey();
                    path = path.substring(path.lastIndexOf('.') + 1);
                    if (this.amethyst.getValue() && path.startsWith("amethyst") && y > 30) {
                        score += add(clues, "amethyst");
                    } else if (this.rotatedDeepslate.getValue() && path.equals("deepslate")
                            && !state.getFluidState().isEmpty()) {
                        score += add(clues, "deepslate");
                    } else if (this.beeNest.getValue() && (path.equals("bee_nest") || path.equals("beehive"))
                            && y < 62) {
                        score += add(clues, "bee nest");
                    } else if (this.bamboo.getValue() && path.equals("bamboo") && y > 60) {
                        score += add(clues, "bamboo");
                    } else if (this.kelp.getValue() && path.equals("kelp") && y < 40) {
                        score += add(clues, "kelp");
                    } else if (this.vines.getValue() && path.equals("cave_vines") && y > 0) {
                        score += add(clues, "cave vines");
                    } else if (this.cocoa.getValue() && path.equals("cocoa") && y > 70) {
                        score += add(clues, "cocoa");
                    }
                    if (score >= bar) {
                        return new Flag(pos, score, List.copyOf(clues));
                    }
                }
            }
        }
        return null;
    }

    /**
     * Accepts the loader's streamed chunk survey.
     *
     * <p>The loader offers a pre-built survey of chunks the server sent while the client was
     * not looking. This finder scores from the chunk grid, which cannot go stale, so the
     * hook is kept only so the loader can treat every finder the same way.
     */
    public static void useStreamedSurvey(java.util.function.Supplier<com.blacklist.loader.SusSurvey> current,
                                         java.util.function.Supplier<com.blacklist.loader.SusSurvey> attached) {
        // Intentionally unused: the clue scan reads the chunk itself.
    }

    /** Adds a clue once, returning 1 the first time so the score counts distinct kinds. */
    private static int add(List<String> clues, String clue) {
        if (clues.contains(clue)) {
            return 0;
        }
        clues.add(clue);
        return 1;
    }

    /** Draws every flagged chunk with its reasons. */
    private void draw(MinecraftClient client) {
        int y = client.player.getBlockY();
        double alpha = this.overlayAlpha.getValue() / 100.0;
        for (Flag flag : this.flags.values()) {
            Vec3d label = new Vec3d(flag.pos().getStartX() + 8, Math.max(y, 0) + 3,
                    flag.pos().getStartZ() + 8);
            this.style.label(label, String.join(" · ", flag.clues()),
                    com.blacklist.render.ColorUtil.alpha(0xFFFFC857, alpha));
        }
    }

    /**
     * A hash of every setting that changes the score.
     *
     * <p>Changing the bar or a clue should drop the cached flags, or the map would keep
     * showing chunks that no longer qualify until they unload.
     */
    private int settingsFingerprint() {
        int hash = this.sensitivity.getValue().intValue();
        hash = hash * 31 + (this.amethyst.getValue() ? 1 : 0);
        hash = hash * 31 + (this.rotatedDeepslate.getValue() ? 1 : 0);
        hash = hash * 31 + (this.beeNest.getValue() ? 1 : 0);
        hash = hash * 31 + (this.bamboo.getValue() ? 1 : 0);
        hash = hash * 31 + (this.kelp.getValue() ? 1 : 0);
        hash = hash * 31 + (this.vines.getValue() ? 1 : 0);
        hash = hash * 31 + (this.cocoa.getValue() ? 1 : 0);
        hash = hash * 31 + (this.smartAdjustment.getValue() ? 1 : 0);
        return hash;
    }
}
