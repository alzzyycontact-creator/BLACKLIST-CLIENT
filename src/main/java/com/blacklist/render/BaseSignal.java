package com.blacklist.render;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;


/**
 * How much a chunk looks like it holds a base.
 *
 * <p>Base finding is a scoring problem, not a detection one: no single block proves a base,
 * but a cluster of storage, a workstation, a light and a bed in one chunk almost always
 * means one. This class turns the blocks in a chunk into that score, broken into the four
 * things a player actually recognises a base by.
 *
 * <p>Everything is counted from block states the client has already received. Nothing here
 * asks the server for more data, so it sees exactly what a vanilla client sees: if a chunk
 * is not loaded, it cannot be scored, and hidden blocks stay hidden. That honesty is
 * deliberate — a finder that claims to see through the server is lying about what it does.
 */
public final class BaseSignal {

    /** Storage: chests, barrels, shulkers, hoppers and similar containers. */
    private static final java.util.Set<String> STORAGE = java.util.Set.of(
            "chest", "trapped_chest", "barrel", "shulker_box", "hopper", "dispenser",
            "dropper", "furnace", "blast_furnace", "smoker", "brewing_stand", "chest_minecart",
            "ender_chest", "crafter");

    /** Workstations: what someone sets down when they live somewhere. */
    private static final java.util.Set<String> WORKSTATIONS = java.util.Set.of(
            "crafting_table", "anvil", "chipped_anvil", "damaged_anvil", "enchanting_table",
            "grindstone", "smithing_table", "cartography_table", "fletching_table",
            "loom", "stonecutter", "composter", "cauldron", "water_cauldron",
            "lava_cauldron", "powder_snow_cauldron", "beacon", "conduit", "respawn_anchor");

    /** Living: beds, which are the strongest single sign that someone sleeps here. */
    private static final java.util.Set<String> LIVING = java.util.Set.of(
            "red_bed", "blue_bed", "green_bed", "black_bed", "white_bed", "orange_bed",
            "magenta_bed", "light_blue_bed", "yellow_bed", "lime_bed", "pink_bed",
            "gray_bed", "light_gray_bed", "cyan_bed", "purple_bed", "brown_bed");

    /** Light: torches and lanterns, which mark a hand-built interior. */
    private static final java.util.Set<String> LIGHT = java.util.Set.of(
            "torch", "wall_torch", "soul_torch", "soul_wall_torch", "lantern",
            "soul_lantern", "sea_lantern", "glowstone", "shroomlight", "jack_o_lantern",
            "redstone_lamp", "campfire", "soul_campfire", "end_rod");

    private BaseSignal() {
    }

    /**
     * The score for one chunk, from 0 to 1, plus the raw counts behind it.
     *
     * <p>Chunks that are still loading or empty score zero rather than being skipped, so a
     * caller iterating a radius always gets a comparable answer and can decide what to do
     * with the gaps.
     */
    public static Signal of(WorldChunk chunk) {
        if (chunk == null) {
            return Signal.EMPTY;
        }
        int storage = 0;
        int workstations = 0;
        int living = 0;
        int light = 0;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        ChunkPos position = chunk.getPos();
        int baseX = position.getStartX();
        int baseZ = position.getStartZ();
        for (int y = chunk.getBottomY(); y < chunk.getTopYInclusive(); y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    BlockState state = chunk.getBlockState(cursor.set(baseX + x, y, baseZ + z));
                    if (state.isAir()) {
                        continue;
                    }
                    String id = state.getBlock().getTranslationKey();
                    // The translation key ends in the registry path, which is the only name the
                    // client has without a full id lookup on every block.
                    String path = id.substring(id.lastIndexOf('.') + 1);
                    if (STORAGE.contains(path)) {
                        storage++;
                    } else if (WORKSTATIONS.contains(path)) {
                        workstations++;
                    } else if (LIVING.contains(path)) {
                        living++;
                    } else if (LIGHT.contains(path)) {
                        light++;
                    }
                }
            }
        }
        return new Signal(storage, workstations, living, light);
    }

    /**
     * One chunk's evidence.
     *
     * <p>The score is a weighted sum rather than a boolean because a base with four chests
     * and no bed is still a base, and a player looking at a list of candidates wants to see
     * the strongest ones first. The weights follow how often each thing appears by accident:
     * light is everywhere, a bed almost never is.
     */
    public record Signal(int storage, int workstations, int living, int light) {
        public static final Signal EMPTY = new Signal(0, 0, 0, 0);

        /** Whether this chunk shows any sign at all. */
        public boolean any() {
            return this.storage > 0 || this.workstations > 0
                    || this.living > 0 || this.light > 0;
        }

        /**
         * Confidence from 0 to 1.
         *
         * <p>Capped contributions stop one category from dominating: a village has dozens
         * of light blocks, and without a cap every village would outrank a real base.
         */
        public double score() {
            double storagePart = Math.min(1.0, this.storage / 6.0) * 0.45;
            double workstationPart = Math.min(1.0, this.workstations / 2.0) * 0.2;
            double livingPart = Math.min(1.0, this.living) * 0.25;
            double lightPart = Math.min(1.0, this.light / 4.0) * 0.1;
            return Math.min(1.0, storagePart + workstationPart + livingPart + lightPart);
        }

        /**
         * The set of categories present, so the HUD can say <em>why</em> a chunk scored.
         *
         * <p>A bare number is not actionable; "storage, bed" tells the player what they are
         * flying toward before they get there.
         */
        public String describe() {
            StringBuilder text = new StringBuilder();
            append(text, this.storage, "storage");
            append(text, this.workstations, "workstation");
            append(text, this.living, "bed");
            append(text, this.light, "light");
            return text.isEmpty() ? "nothing" : text.toString();
        }

        private static void append(StringBuilder text, int count, String label) {
            if (count <= 0) {
                return;
            }
            if (!text.isEmpty()) {
                text.append(" · ");
            }
            text.append(count).append(' ').append(label);
        }

        /** The tint that best matches how sure the score is. */
        public int tint() {
            double score = score();
            if (score >= 0.7) {
                return 0xFFFF4D5E;
            }
            if (score >= 0.4) {
                return 0xFFFFC857;
            }
            return 0xFF55D98B;
        }
    }

    /**
     * Scores every chunk in a square radius around a centre, keeping the strongest first.
     *
     * <p>The world is walked through the client's chunk manager rather than the block
     * entities list, because a chunk can hold a base whose block entities have not all been
     * sent yet, and the block grid is the only complete picture.
     */
    public static java.util.List<Found> scan(net.minecraft.client.world.ClientWorld world,
                                              ChunkPos centre, int radius, int limit) {
        java.util.List<Found> found = new java.util.ArrayList<>();
        if (world == null) {
            return found;
        }
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                ChunkPos pos = new ChunkPos(centre.x + dx, centre.z + dz);
                WorldChunk chunk = world.getChunkManager().getWorldChunk(pos.x, pos.z);
                if (chunk == null) {
                    continue;
                }
                Signal signal = of(chunk);
                if (!signal.any()) {
                    continue;
                }
                found.add(new Found(pos, signal));
            }
        }
        found.sort(java.util.Comparator.comparingDouble((Found f) -> f.signal().score()).reversed());
        if (found.size() > limit) {
            return new java.util.ArrayList<>(found.subList(0, Math.max(0, limit)));
        }
        return found;
    }

    /** One scanned chunk, paired with what was found in it. */
    public record Found(ChunkPos pos, Signal signal) {
        /** Where to put a label: the middle of the chunk at the surface. */
        public net.minecraft.util.math.Vec3d labelPos(int y) {
            return new net.minecraft.util.math.Vec3d(this.pos.getStartX() + 8,
                    Math.max(y, 0) + 3, this.pos.getStartZ() + 8);
        }
    }
}
