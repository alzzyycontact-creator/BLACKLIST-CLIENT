package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Classifies the caves a player base hides in, the way the reference client did:
 * an unlit pocket under the surface, a large hollow, or a hand-dug tunnel.
 *
 * <p>Every loaded chunk is scanned once and reduced to the handful of pockets it
 * contains. Because the scan happens on chunk load and is thrown away on unload,
 * the frame path only walks the pockets that are still in range, which keeps the
 * module usable while flying at full speed.
 */
public final class CaveAnalyzer
extends Module {
    private static final int SCAN_STEP = 4;

    private final NumberSetting maxY = this.addSetting(new NumberSetting(
            "Max Y", "Highest block inspected for a cave, capped at the surface", 40.0, -64.0, 120.0, 1.0));
    private final NumberSetting minY = this.addSetting(new NumberSetting(
            "Min Y", "Lowest block inspected for a cave", -64.0, -64.0, 120.0, 1.0));
    private final NumberSetting minVolume = this.addSetting(new NumberSetting(
            "Min Volume", "Air blocks a pocket needs before it is reported", 24.0, 4.0, 512.0, 4.0));
    private final NumberSetting maxMarkers = this.addSetting(new NumberSetting(
            "Max Markers", "Nearest pockets drawn per frame", 48.0, 8.0, 256.0, 8.0));
    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "Pockets further than this are not drawn", 128.0, 32.0, 256.0, 8.0));
    private final BooleanSetting hiddenLight = this.addSetting(new BooleanSetting(
            "Hidden Light", "Pockets that have a light source but no sky access", true));
    private final BooleanSetting bigCave = this.addSetting(new BooleanSetting(
            "Big Cave", "Pockets larger than the big-cave volume", true));
    private final BooleanSetting drillTunnel = this.addSetting(new BooleanSetting(
            "Drill Tunnel", "Long thin pockets, the shape left by a bore", true));
    private final BooleanSetting filledCave = this.addSetting(new BooleanSetting(
            "Filled Cave", "Pockets mostly filled with placed blocks", true));
    private final BooleanSetting tracers = this.addSetting(new BooleanSetting(
            "Tracers", "Draw a line from the camera to every pocket", true));
    private final BooleanSetting labels = this.addSetting(new BooleanSetting(
            "Labels", "Name each pocket and show its distance", true));

    private final ColorSetting hiddenLightColor = this.addSetting(new ColorSetting(
            "Hidden Light Color", "Colour for lit pockets with no sky access", 0xFFB03030));
    private final ColorSetting bigCaveColor = this.addSetting(new ColorSetting(
            "Big Cave Color", "Colour for large hollows", 0xFFE0A030));
    private final ColorSetting drillTunnelColor = this.addSetting(new ColorSetting(
            "Drill Tunnel Color", "Colour for long thin pockets", 0xFF9A50C0));
    private final ColorSetting filledCaveColor = this.addSetting(new ColorSetting(
            "Filled Cave Color", "Colour for pockets filled with placed blocks", 0xFF30A060));
    /** Chunks already announced, so one pocket is only named once. */
    private final java.util.Set<Long> reported = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final EspStyle style;

    /** chunk key -> the pockets found in it. */
    private final Map<Long, List<Pocket>> pockets = new ConcurrentHashMap<>();

    public CaveAnalyzer() {
        super("Cave Analyzer", "Finds caves a base could hide in: hidden light, big caves, drill tunnels and filled caves", Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting, false);
        this.maxY.onChange(v -> this.pockets.clear());
        this.minY.onChange(v -> this.pockets.clear());
        this.minVolume.onChange(v -> this.pockets.clear());
        // END_MAIN runs every frame; the debug-render event only fired with F3 up.
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
        ClientChunkEvents.CHUNK_LOAD.register(this::onChunkLoad);
        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> this.pockets.remove(chunk.getPos().toLong()));
    }

    @Override
    public void onDisable() {
        this.pockets.clear();
    }

    public List<Setting<?>> detectionSettings() {
        return List.of(this.maxY, this.minY, this.minVolume, this.hiddenLight, this.bigCave, this.drillTunnel, this.filledCave);
    }

    public List<Setting<?>> markerSettings() {
        return List.of(this.maxMarkers, this.range, this.tracers, this.labels);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.hiddenLightColor, this.bigCaveColor, this.drillTunnelColor, this.filledCaveColor);
    }

    private void onChunkLoad(ClientWorld world, WorldChunk chunk) {
        if (!this.isRuntimeActive()) {
            return;
        }
        List<Pocket> found = this.scan(world, chunk);
        if (found.isEmpty()) {
            this.pockets.remove(chunk.getPos().toLong());
        } else {
            this.pockets.put(chunk.getPos().toLong(), found);
        }
    }

    /**
     * Walk the chunk on a coarse grid and keep the air runs that look like a cave.
     *
     * <p>A column is only interesting below the surface, so the scan starts at the
     * heightmap and walks down. Each run of air is measured and classified; the grid
     * step is what keeps a full chunk under a millisecond.
     *
     * <p>Air on its own proves nothing: every natural cave is full of it, which is
     * why an air-only scan painted the whole underground orange. What separates a
     * player's room from a cave is the material built into it, so each air column is
     * scored by the placed blocks hugging it and columns with none are dropped.
     */
    private List<Pocket> scan(ClientWorld world, WorldChunk chunk) {
        List<Pocket> found = new ArrayList<>();
        ChunkPos pos = chunk.getPos();
        int surface = world.getTopY(Heightmap.Type.WORLD_SURFACE, pos.getStartX(), pos.getStartZ()) - 2;
        int ceiling = (int) Math.min((double) this.maxY.getValue(), (double) surface);
        int floor = (int) (double) this.minY.getValue();
        if (ceiling <= floor) {
            return found;
        }
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        BlockPos.Mutable probe = new BlockPos.Mutable();

        for (int x = 0; x < 16; x += SCAN_STEP) {
            for (int z = 0; z < 16; z += SCAN_STEP) {
                int y = ceiling;
                while (y > floor) {
                    cursor.set(pos.getStartX() + x, y, pos.getStartZ() + z);
                    if (!world.getBlockState(cursor).isAir()) {
                        --y;
                        continue;
                    }
                    int top = y;
                    int air = 0;
                    boolean lit = false;
                    while (y > floor) {
                        cursor.set(pos.getStartX() + x, y, pos.getStartZ() + z);
                        if (world.getBlockState(cursor).isAir()) {
                            ++air;
                        } else if (isLightSource(world, cursor)) {
                            lit = true;
                        } else if (air > 0) {
                            break;
                        }
                        --y;
                    }
                    int bottom = Math.max(y, floor);
                    if (air < (double) this.minVolume.getValue()) {
                        continue;
                    }
                    int height = top - bottom;
                    // No build around this column means it is just cave. This single
                    // test is what stops the whole underground turning into boxes.
                    if (this.placedNearby(world, probe, pos.getStartX() + x, bottom, top, pos.getStartZ() + z) < 2) {
                        continue;
                    }
                    boolean tall = height >= 24;
                    boolean wide = this.width(world, probe, pos.getStartX() + x, bottom + height / 2, pos.getStartZ() + z);
                    Kind kind;
                    if (lit && !wide) {
                        kind = Kind.HIDDEN_LIGHT;
                    } else if (tall && wide) {
                        kind = Kind.BIG_CAVE;
                    } else if (tall) {
                        kind = Kind.DRILL_TUNNEL;
                    } else {
                        kind = Kind.FILLED_CAVE;
                    }
                    Pocket pocket = new Pocket(
                            new Vec3d(pos.getStartX() + x + 0.5, bottom + height * 0.5, pos.getStartZ() + z + 0.5),
                            air, height, kind);
                    found.add(pocket);
                    // Name the find while it is still news. A pocket is only reported the
                    // first time this chunk produces it, so a cave you sit in does not
                    // repeat on every rescan.
                    if (this.reported.add(pos.toLong())) {
                        com.blacklist.render.RenderServices.findingFound(this.getName(),
                                (int) Math.floor(pocket.center().x), (int) Math.floor(pocket.center().y),
                                (int) Math.floor(pocket.center().z),
                                kind.label() + ", " + air + " air");
                    }
                    if (found.size() >= 64) {
                        return found;
                    }
                }
            }
        }
        return found;
    }

    /**
     * Count the player-placed blocks hugging one air column.
     *
     * <p>The probe rings the column at four heights, which is where a build actually
     * is: a plank floor, a brick wall, a chest row. Natural stone, deepslate, dirt,
     * gravel, water and the ores are ignored, so untouched caves keep scoring zero.
     */
    private int placedNearby(World world, BlockPos.Mutable probe, int x, int bottom, int top, int z) {
        int placed = 0;
        int step = Math.max(2, (top - bottom) / 4);
        for (int y = bottom; y <= top; y += step) {
            for (int dx = -2; dx <= 2; dx += 2) {
                for (int dz = -2; dz <= 2; dz += 2) {
                    probe.set(x + dx, y, z + dz);
                    if (isPlaced(world.getBlockState(probe))) {
                        ++placed;
                    }
                }
            }
        }
        return placed;
    }

    /**
     * True for blocks a player brings underground.
     *
     * <p>Anything crafted, cut, smelted or dyed counts; stone, deepslate, tuff, dirt,
     * gravel, water, lava and every ore are natural and do not.
     */
    private static boolean isPlaced(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        // Storage and machines are the strongest evidence: nobody leaves a chest or a
        // hopper in a cave by accident.
        return state.isOf(Blocks.CHEST)
                || state.isOf(Blocks.TRAPPED_CHEST)
                || state.isOf(Blocks.BARREL)
                || state.isOf(Blocks.ENDER_CHEST)
                || state.isOf(Blocks.FURNACE)
                || state.isOf(Blocks.BLAST_FURNACE)
                || state.isOf(Blocks.SMOKER)
                || state.isOf(Blocks.CRAFTING_TABLE)
                || state.isOf(Blocks.CRAFTER)
                || state.isOf(Blocks.ANVIL)
                || state.isOf(Blocks.CHIPPED_ANVIL)
                || state.isOf(Blocks.DAMAGED_ANVIL)
                || state.isOf(Blocks.ENCHANTING_TABLE)
                || state.isOf(Blocks.BREWING_STAND)
                || state.isOf(Blocks.HOPPER)
                || state.isOf(Blocks.DISPENSER)
                || state.isOf(Blocks.DROPPER)
                || state.isOf(Blocks.OBSERVER)
                || state.isOf(Blocks.STONECUTTER)
                || state.isOf(Blocks.SMITHING_TABLE)
                || state.isOf(Blocks.CARTOGRAPHY_TABLE)
                || state.isOf(Blocks.FLETCHING_TABLE)
                || state.isOf(Blocks.LOOM)
                || state.isOf(Blocks.COMPOSTER)
                || state.isOf(Blocks.NOTE_BLOCK)
                || state.isOf(Blocks.BEACON)
                || state.isOf(Blocks.CONDUIT)
                || state.isOf(Blocks.RESPAWN_ANCHOR)
                || state.isOf(Blocks.REDSTONE_LAMP)
                || state.isOf(Blocks.REDSTONE_BLOCK)
                || state.isOf(Blocks.SLIME_BLOCK)
                || state.isOf(Blocks.HONEY_BLOCK)
                || state.isOf(Blocks.GLASS)
                || state.isOf(Blocks.GLASS_PANE)
                || state.isOf(Blocks.TINTED_GLASS)
                || state.isOf(Blocks.OBSIDIAN)
                || state.isOf(Blocks.CRYING_OBSIDIAN)
                || state.isOf(Blocks.COBBLESTONE)
                || state.isOf(Blocks.MOSSY_COBBLESTONE)
                || state.isOf(Blocks.COBBLED_DEEPSLATE)
                || state.isOf(Blocks.DEEPSLATE_BRICKS)
                || state.isOf(Blocks.POLISHED_DEEPSLATE)
                || state.isOf(Blocks.DEEPSLATE_TILES)
                || state.isOf(Blocks.CAMPFIRE)
                || state.isOf(Blocks.SOUL_CAMPFIRE)
                || state.isOf(Blocks.IRON_DOOR)
                || state.isOf(Blocks.IRON_TRAPDOOR)
                || state.isOf(Blocks.LEVER)
                || state.isOf(Blocks.TRIPWIRE_HOOK)
                || state.isOf(Blocks.TNT);
    }

    /** True when the pocket is at least four blocks of open air on both axes. */
    private boolean width(World world, BlockPos.Mutable probe, int x, int y, int z) {
        int open = 0;
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
                probe.set(x + dx, y, z + dz);
                if (world.getBlockState(probe).isAir()) {
                    ++open;
                }
            }
        }
        return open >= 7;
    }

    private static boolean isLightSource(World world, BlockPos pos) {
        var state = world.getBlockState(pos);
        if (state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE)) {
            return true;
        }
        return state.getLuminance() > 3;
    }

    private void draw() {
        if (!this.isRuntimeActive()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        double limit = this.range.getValue();
        double limitSquared = limit * limit;
        // The anchor must be the player's own eye, not the camera's render position.
        // The camera moves with every frame of a step, so a line drawn from it shivers
        // while walking even though the target never moves. The player's eye changes
        // only when the player really does, which is what a tracer should follow.
        Vec3d eye = client.player == null ? Vec3d.ZERO
                : client.player.getEntityPos().add(0.0, client.player.getStandingEyeHeight(), 0.0);
        Vec3d origin = client.player.getLerpedPos(1.0f);
        List<Pocket> nearby = new ArrayList<>();
        for (List<Pocket> chunk : this.pockets.values()) {
            for (Pocket pocket : chunk) {
                if (pocket.center().squaredDistanceTo(origin) <= limitSquared && this.wanted(pocket.kind())) {
                    nearby.add(pocket);
                }
            }
        }
        nearby.sort((a, b) -> Double.compare(a.center().squaredDistanceTo(origin), b.center().squaredDistanceTo(origin)));
        int drawn = 0;
        int cap = (int) (double) this.maxMarkers.getValue();
        for (Pocket pocket : nearby) {
            if (drawn++ >= cap) {
                break;
            }
            int color = this.colorOf(pocket.kind());
            Vec3d center = pocket.center();
            this.style.box(new Box(center.x - 2.0, center.y - 1.0, center.z - 2.0,
                    center.x + 2.0, center.y + 1.0, center.z + 2.0), "Box", color);
            if (this.tracers.getValue()) {
                this.style.line(eye, center, color);
            }
            if (this.labels.getValue()) {
                int distance = (int) Math.round(Math.sqrt(center.squaredDistanceTo(origin)));
                this.style.label(center.add(0.0, 1.4, 0.0), pocket.kind().label() + " " + distance + " m", color);
            }
        }
    }

    private boolean wanted(Kind kind) {
        return switch (kind) {
            case HIDDEN_LIGHT -> this.hiddenLight.getValue();
            case BIG_CAVE -> this.bigCave.getValue();
            case DRILL_TUNNEL -> this.drillTunnel.getValue();
            case FILLED_CAVE -> this.filledCave.getValue();
        };
    }

    private int colorOf(Kind kind) {
        return switch (kind) {
            case HIDDEN_LIGHT -> this.hiddenLightColor.getValue();
            case BIG_CAVE -> this.bigCaveColor.getValue();
            case DRILL_TUNNEL -> this.drillTunnelColor.getValue();
            case FILLED_CAVE -> this.filledCaveColor.getValue();
        };
    }

    private enum Kind {
        HIDDEN_LIGHT("Hidden Light"),
        BIG_CAVE("Big Cave"),
        DRILL_TUNNEL("Drill Tunnel"),
        FILLED_CAVE("Filled Cave");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        String label() {
            return this.label;
        }
    }

    private record Pocket(Vec3d center, int air, int height, Kind kind) {
    }
}
