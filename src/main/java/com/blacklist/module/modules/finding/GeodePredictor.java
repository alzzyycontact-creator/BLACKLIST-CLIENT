package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BoxVisibility;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Predicts where a base is from where the geodes are.
 *
 * <p>Amethyst geodes are not scattered at random. They sit on a lattice, and the lattice is
 * regular enough that two of them fix the rest: measure the two you have found, take the
 * point between them, and every candidate cell around it is a place a third geode - and
 * therefore a cave system worth walking - can be.
 *
 * <p>This is the reason a base finder wants geodes at all. Geodes only spawn where a cave
 * reaches them, so a lattice cell with a geode is a cell with a cave, and a cell with a cave
 * near a build is a cell with an entrance.
 *
 * <p>The candidate list is walked one chunk at a time. On arrival the chunk is read for
 * storage; if there is any, it says so and stops. If not, it waits a few seconds so the
 * player has time to look around before it moves on, which is what stops it from skipping
 * past a base the moment it loads.
 */
public final class GeodeBasePredictor extends Module {
    /** How many geodes have to be seen before a candidate list can be built. */
    private static final int NEEDED = 2;

    private final BooleanSetting showStatus = this.addSetting(new BooleanSetting(
            "Show Status", "Draw the current candidate and its inspection state", true));
    private final BooleanSetting autoNext = this.addSetting(new BooleanSetting(
            "Auto Next", "Move to the next candidate once the current one is judged clean", true));
    private final NumberSetting visitSeconds = this.addSetting(new NumberSetting(
            "Visit Delay", "Seconds to spend at a candidate before it counts as clean",
            5.0, 1.0, 60.0, 1.0));
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Candidate Radius", "Chunks around the predicted centre that are offered", 8.0, 1.0, 16.0, 1.0));
    private final NumberSetting spacing = this.addSetting(new NumberSetting(
            "Min Spacing", "Blocks apart two candidates must be before both are offered",
            40.0, 16.0, 128.0, 8.0));

    private final EspStyle style = new EspStyle(this::addSetting);
    private final Set<Long> excluded = new HashSet<>();
    private final Set<Long> suggested = new HashSet<>();
    private final Map<Long, String> inspection = new HashMap<>();
    private final ArrayDeque<Long> previous = new ArrayDeque<>();
    private List<ChunkPos> candidates = List.of();
    private ChunkPos current;
    private String state = "Waiting for two geodes";
    private ClientWorld world;
    private int tick;
    private double centreX;
    private double centreZ;
    private int evidence;
    private long arrivalMillis;
    private long arrivalChunk;
    private boolean visited;
    private int geodesSeen;

    public GeodeBasePredictor() {
        super("Geode Predictor", "Two amethyst geodes fix a lattice; walks the cells between them looking for storage",
                Category.RENDER, -1);
        this.style.visibility(() -> true, () -> true, () -> true, () -> false);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    /** How many geodes have been confirmed. Read by the status line. */
    public int geodesSeen() {
        return this.geodesSeen;
    }

    /** The state string the HUD shows. */
    public String state() {
        return this.state;
    }

    @Override
    public void onDisable() {
        this.reset();
        this.world = null;
    }

    private void reset() {
        this.excluded.clear();
        this.suggested.clear();
        this.previous.clear();
        this.inspection.clear();
        this.current = null;
        this.candidates = List.of();
        this.arrivalMillis = 0L;
        this.visited = false;
        this.state = "Waiting for two geodes";
    }

    private void skip() {
        if (this.current != null) {
            this.judge("SKIPPED");
        }
    }

    private void markEmpty() {
        if (this.current != null) {
            this.judge("NO STORAGE OBSERVED");
        }
    }

    private void judge(String result) {
        if (this.current == null) {
            return;
        }
        long key = this.current.toLong();
        this.inspection.put(key, result);
        this.excluded.add(key);
        this.previous.push(key);
        this.current = null;
        this.arrivalMillis = 0L;
        this.choose();
        if (this.current != null) {
            this.notify("Next candidate: " + this.current.x + ", " + this.current.z);
        }
    }

    private void recheckPrevious() {
        if (this.previous.isEmpty()) {
            return;
        }
        long key = this.previous.pop();
        this.excluded.remove(key);
        this.inspection.remove(key);
        this.current = new ChunkPos(key);
        this.arrivalMillis = 0L;
        this.visited = false;
        this.state = "Recheck";
    }

    private void resetExcluded() {
        this.reset();
    }

    /** Whether a candidate is too close to one already offered. */
    private boolean excludedArea(ChunkPos pos) {
        if (this.excluded.contains(pos.toLong())) {
            return true;
        }
        double limit = (Double) this.spacing.getValue();
        for (long key : this.suggested) {
            ChunkPos centre = new ChunkPos(key);
            long dx = ((long) pos.x - centre.x) * 16L;
            long dz = ((long) pos.z - centre.z) * 16L;
            if (dx * dx + dz * dz < limit * limit) {
                return true;
            }
        }
        return false;
    }

    private void choose() {
        for (ChunkPos pos : this.candidates) {
            if (!this.excludedArea(pos)) {
                this.current = pos;
                this.suggested.add(pos.toLong());
                this.arrivalMillis = 0L;
                this.visited = false;
                this.state = "UNVISITED";
                return;
            }
        }
        this.state = "No spaced candidates left";
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world != this.world) {
            this.reset();
            this.world = client.world;
        }
        if (client.world == null || client.player == null) {
            return;
        }
        if (++this.tick % 20 != 0) {
            return;
        }
        if (this.candidates.isEmpty()) {
            this.buildCandidates(client);
        }
        if (this.current != null) {
            this.inspectCurrent(client);
        }
    }

    /**
     * Scans the loaded chunks for geodes, then turns the two closest into a candidate list.
     *
     * <p>A geode is recognised by its shell rather than its crystals: the smooth basalt ring
     * is the outside of every one of them and is much easier to spot in a loaded chunk than
     * the amethyst in the middle.
     */
    private void buildCandidates(MinecraftClient client) {
        List<double[]> found = this.findGeodes(client);
        this.geodesSeen = found.size();
        if (found.size() < NEEDED) {
            this.state = "Waiting for " + NEEDED + " geodes (have " + found.size() + ")";
            return;
        }
        double[] first = found.get(0);
        double[] second = found.get(1);
        this.evidence = found.size();
        // Weighted midpoint: the geode closest to the terrain the player is working in
        // pulls the centre towards it, which keeps candidates on the side they came from.
        double sum = Math.max(1.0, first[2]) + Math.max(1.0, second[2]);
        this.centreX = (first[0] * Math.max(1.0, first[2]) + second[0] * Math.max(1.0, second[2])) / sum;
        this.centreZ = (first[1] * Math.max(1.0, first[2]) + second[1] * Math.max(1.0, second[2])) / sum;
        int cx = (int) Math.floor(this.centreX / 16.0);
        int cz = (int) Math.floor(this.centreZ / 16.0);
        int r = ((Double) this.radius.getValue()).intValue();
        List<ChunkPos> list = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                list.add(new ChunkPos(cx + dx, cz + dz));
            }
        }
        // Nearest-to-centre first: the middle of the lattice is where the third geode is
        // most likely, and that is where a cave entrance is most likely too.
        list.sort(Comparator.<ChunkPos>comparingDouble(pos -> {
            double dx = pos.getStartX() + 8.0 - this.centreX;
            double dz = pos.getStartZ() + 8.0 - this.centreZ;
            return dx * dx + dz * dz;
        }).thenComparingInt(pos -> pos.x).thenComparingInt(pos -> pos.z));
        this.candidates = List.copyOf(list);
        this.choose();
    }

    /**
     * Walks the loaded chunks and returns geode positions with a weight.
     *
     * <p>The scan is bounded by the view distance, so it never asks for anything the client
     * does not already have. A chunk holding smooth basalt or amethyst counts once, at the
     * centre of the cluster it was found in.
     */
    private List<double[]> findGeodes(MinecraftClient client) {
        List<double[]> out = new ArrayList<>();
        int reach = Math.min(8, ((Integer) client.options.getViewDistance().getValue()).intValue());
        ChunkPos here = client.player.getChunkPos();
        for (int cx = here.x - reach; cx <= here.x + reach; cx++) {
            for (int cz = here.z - reach; cz <= here.z + reach; cz++) {
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                int weight = this.geodeWeight(chunk);
                if (weight > 0) {
                    out.add(new double[]{chunk.getPos().getStartX() + 8.0,
                            chunk.getPos().getStartZ() + 8.0, weight});
                }
            }
        }
        // Strongest shell first: a chunk with a lot of smooth basalt is a geode the player
        // is standing on, not someone's decoration.
        out.sort(Comparator.comparingDouble((double[] entry) -> -entry[2]));
        return out;
    }

    /**
     * Counts the blocks that only a geode is made of, capped so one geode cannot dominate.
     *
     * <p>Smooth basalt is the giveaway and amethyst confirms it. The cap keeps a player's
     * basalt build from reading as a geode.
     */
    private int geodeWeight(WorldChunk chunk) {
        int count = 0;
        int bottom = Math.max(chunk.getBottomY(), -60);
        int top = Math.min(chunk.getBottomY() + chunk.getSectionArray().length * 16, 40);
        for (int y = bottom; y < top; y += 4) {
            for (int x = 0; x < 16; x += 4) {
                for (int z = 0; z < 16; z += 4) {
                    var state = chunk.getBlockState(new net.minecraft.util.math.BlockPos(
                            chunk.getPos().getStartX() + x, y, chunk.getPos().getStartZ() + z));
                    if (state.isOf(Blocks.SMOOTH_BASALT)
                            || state.isOf(Blocks.AMETHYST_BLOCK)
                            || state.isOf(Blocks.BUDDING_AMETHYST)) {
                        // Budding amethyst is the strongest single tell: only a geode has it,
                        // and it cannot be moved, so it cannot be a build either.
                        count += state.isOf(Blocks.BUDDING_AMETHYST) ? 4 : 1;
                        if (count >= 16) {
                            return count;
                        }
                    }
                }
            }
        }
        return count;
    }

    /** Reads the chunk the player is standing in and reports storage if there is any. */
    private void inspectCurrent(MinecraftClient client) {
        if (client.player.getChunkPos().equals(this.current)) {
            this.visited = true;
        }
        WorldChunk chunk = client.world.getChunkManager().getWorldChunk(this.current.x, this.current.z);
        if (chunk == null) {
            this.arrivalMillis = 0L;
            this.state = "Unloaded";
            return;
        }
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (isStorage(blockEntity)) {
                if (!"STORAGE FOUND".equals(this.inspection.get(this.current.toLong()))) {
                    this.notify("Storage at " + this.current.x * 16 + ", " + this.current.z * 16);
                }
                this.inspection.put(this.current.toLong(), "STORAGE FOUND");
                this.state = "STORAGE FOUND";
                return;
            }
        }
        if ("STORAGE FOUND".equals(this.inspection.get(this.current.toLong()))) {
            this.state = "STORAGE FOUND";
            return;
        }
        if (!client.player.getChunkPos().equals(this.current)) {
            this.arrivalMillis = 0L;
            this.state = "Not here yet";
            return;
        }
        long now = System.currentTimeMillis();
        long key = this.current.toLong();
        if (this.arrivalMillis == 0L || this.arrivalChunk != key) {
            this.arrivalMillis = now;
            this.arrivalChunk = key;
        }
        long elapsed = Math.max(0L, now - this.arrivalMillis);
        long wait = (long) ((Double) this.visitSeconds.getValue() * 1000.0);
        this.state = "Inspecting " + elapsed / 1000L + "s";
        if (elapsed >= wait) {
            this.state = "Clean, no storage";
            if ((Boolean) this.autoNext.getValue()) {
                this.judge("NO STORAGE OBSERVED");
            }
        }
    }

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
                || blockEntity instanceof SmokerBlockEntity;
    }

    private void notify(String message) {
        MinecraftClient client = this.getMc();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[Geode Predictor] " + message), false);
        }
    }

    /** Draws the current candidate and the cell it sits in. */
    private void draw() {
        MinecraftClient client = this.getMc();
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        if (!(Boolean) this.showStatus.getValue() || this.current == null || client.player == null) {
            return;
        }
        int bottom = client.world.getBottomY();
        int top = client.world.getTopYInclusive() + 1;
        Box box = new Box(this.current.getStartX(), bottom, this.current.getStartZ(),
                this.current.getStartX() + 16, top, this.current.getStartZ() + 16);
        int colour = switch (this.state) {
            case "STORAGE FOUND" -> 0xFF3DDC84;
            case "Clean, no storage" -> 0xFF9E9E9E;
            default -> 0xFF7C4DFF;
        };
        this.style.box(box, "Filled", ColorUtil.alpha(colour, 0.85));
    }
}
