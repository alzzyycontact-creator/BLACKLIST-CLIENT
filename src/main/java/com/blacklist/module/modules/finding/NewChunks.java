package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

/**
 * Marks chunks that somebody else has already been in.
 *
 * <p>The tell is a flowing fluid. A block update that carries fluid which is not still
 * cannot be world generation: the server only pushes a moving fluid once something has
 * broken a block next to it, and the only thing that breaks blocks is a player. So every
 * such update is a footprint, and the chunk it lands in goes on the list.
 *
 * <p>That makes this a history tool rather than an overlay. A chunk marked today is still
 * marked tomorrow, which is what makes it useful on a server where you are mapping a
 * valley over many sessions. The list is stored per server and per dimension, so a
 * Nether stash never gets confused with an Overworld one.
 *
 * <p>It reads only updates the client is already being sent. Nothing is requested, so
 * there is nothing on the wire to notice.
 */
public final class NewChunks extends Module {
    /** How far out the overlay draws, in chunks. */
    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "How far out chunks are drawn, in chunks", 8.0, 2.0, 16.0, 1.0));
    private final BooleanSetting outline = this.addSetting(new BooleanSetting(
            "Outline", "Draw the chunk edge", true));
    private final BooleanSetting fill = this.addSetting(new BooleanSetting(
            "Fill", "Draw the chunk interior", true));
    private final NumberSetting fillOpacity = this.addSetting(new NumberSetting(
            "Fill Opacity", "Opacity of the interior, 0 being invisible", 40.0, 0.0, 255.0, 5.0));
    private final NumberSetting fillRange = this.addSetting(new NumberSetting(
            "Fill Range", "Only fill chunks this close; further ones are outline only",
            6.0, 1.0, 16.0, 1.0));
    private final BooleanSetting fade = this.addSetting(new BooleanSetting(
            "Fade", "Dim a chunk the further it is from you", true));
    private final BooleanSetting followY = this.addSetting(new BooleanSetting(
            "Follow My Height", "Draw at your feet rather than at a fixed height", true));
    private final NumberSetting height = this.addSetting(new NumberSetting(
            "Fixed Height", "Height the overlay sits at when Follow My Height is off",
            64.0, -64.0, 320.0, 1.0));
    private final NumberSetting red = this.addSetting(new NumberSetting(
            "Red", "Red component of the chunk colour", 120.0, 0.0, 255.0, 5.0));
    private final NumberSetting green = this.addSetting(new NumberSetting(
            "Green", "Green component of the chunk colour", 90.0, 0.0, 255.0, 5.0));
    private final NumberSetting blue = this.addSetting(new NumberSetting(
            "Blue", "Blue component of the chunk colour", 255.0, 0.0, 255.0, 5.0));

    private final EspStyle style = new EspStyle(this::addSetting);
    private final Set<Long> chunks = new HashSet<>();
    private String lastKey = "";
    private boolean dirty;
    private int saveTimer;

    public NewChunks() {
        super("New Chunks", "Remembers which chunks a player has broken blocks in, per server",
                Category.RENDER, -1);
        this.style.visibility(() -> true, () -> true, () -> true, () -> false);
        instance = this;
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    /** The live instance, so the block update hook can reach it without a registry lookup. */
    private static NewChunks instance;

    public static void onBlockUpdate(BlockPos pos, BlockState state) {
        NewChunks self = instance;
        if (self == null || !self.isEnabled()) {
            return;
        }
        FluidState fluid = state.getFluidState();
        if (fluid.isEmpty() || fluid.isStill()) {
            return;
        }
        if (!self.syncWorld()) {
            return;
        }
        if (self.chunks.add(new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4).toLong())) {
            self.dirty = true;
        }
    }

    /** Clears the list for the current world. Wired to the Clear button in the menu. */
    public void clear() {
        this.chunks.clear();
        this.dirty = true;
        this.save(this.lastKey);
    }

    /** How many chunks are on the list. Read by the HUD. */
    public int found() {
        return this.chunks.size();
    }

    /** A server-and-dimension key, safe to use as a file name. */
    private String worldKey() {
        MinecraftClient client = this.getMc();
        String server = client.getCurrentServerEntry() != null
                ? client.getCurrentServerEntry().address : "singleplayer";
        String dimension = client.world != null
                ? client.world.getRegistryKey().getValue().toString() : "unknown";
        return (server + "_" + dimension).replaceAll("[^A-Za-z0-9._\\-]", "_");
    }

    private Path file(String key) {
        return FabricLoader.getInstance().getConfigDir()
                .resolve("blacklist").resolve("newchunks").resolve(key + ".txt");
    }

    /**
     * Switches the list over when the world changes.
     *
     * <p>Saves the old world first, then loads the new one, so nothing is lost walking
     * between a hub and a survival world.
     */
    private boolean syncWorld() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            return false;
        }
        String key = this.worldKey();
        if (key.equals(this.lastKey)) {
            return true;
        }
        if (!this.lastKey.isEmpty()) {
            this.save(this.lastKey);
        }
        this.lastKey = key;
        this.chunks.clear();
        this.dirty = false;
        this.saveTimer = 0;
        this.load(key);
        return true;
    }

    @Override
    public void onDisable() {
        this.save(this.lastKey);
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            if (this.dirty) {
                this.save(this.lastKey);
            }
            return;
        }
        this.syncWorld();
        // Ten seconds between saves rather than per hit; a big session adds hundreds of
        // chunks and writing each one would stutter the client.
        if (this.dirty && ++this.saveTimer >= 200) {
            this.saveTimer = 0;
            this.save(this.lastKey);
        }
    }

    private void load(String key) {
        Path path = this.file(key);
        if (!Files.exists(path)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                String[] parts = line.trim().split(" ");
                if (parts.length < 2) {
                    continue;
                }
                try {
                    this.chunks.add(new ChunkPos(
                            Integer.parseInt(parts[0]), Integer.parseInt(parts[1])).toLong());
                } catch (NumberFormatException ignored) {
                    // A corrupt line is skipped rather than failing the whole file.
                }
            }
        } catch (IOException ignored) {
            // A missing or unreadable file just means an empty list.
        }
    }

    private void save(String key) {
        if (key == null || key.isEmpty() || !this.dirty) {
            return;
        }
        try {
            List<String> lines = new ArrayList<>(this.chunks.size());
            for (long chunk : this.chunks) {
                lines.add(ChunkPos.getPackedX(chunk) + " " + ChunkPos.getPackedZ(chunk));
            }
            Files.createDirectories(this.file(key).getParent());
            Files.write(this.file(key), lines);
            this.dirty = false;
        } catch (IOException ignored) {
            // Keeping the dirty flag set means the next tick retries.
        }
    }

    private void draw() {
        MinecraftClient client = this.getMc();
        if (!this.isRuntimeActive() || !this.isInGame() || this.chunks.isEmpty()) {
            return;
        }
        if (client.player == null) {
            return;
        }
        int radius = ((Double) this.range.getValue()).intValue();
        int fillRadius = Math.min(radius, ((Double) this.fillRange.getValue()).intValue());
        ChunkPos here = client.player.getChunkPos();
        double y = (Boolean) this.followY.getValue()
                ? Math.floor(client.player.getY()) : (Double) this.height.getValue();
        int tint = 0xFF000000
                | ((Double) this.red.getValue()).intValue() << 16
                | ((Double) this.green.getValue()).intValue() << 8
                | ((Double) this.blue.getValue()).intValue();
        boolean doFade = (Boolean) this.fade.getValue();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = here.x + dx;
                int cz = here.z + dz;
                if (!this.chunks.contains(new ChunkPos(cx, cz).toLong())) {
                    continue;
                }
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                double strength = doFade ? 1.0 - 0.6 * ring / Math.max(1, radius) : 1.0;
                // The quad sits just above the ground so it does not z-fight the block it
                // is lying on.
                Box quad = new Box(cx * 16.0 + 0.05, y + 0.03, cz * 16.0 + 0.05,
                        cx * 16.0 + 15.95, y + 0.03, cz * 16.0 + 15.95);
                if ((Boolean) this.fill.getValue() && ring <= fillRadius) {
                    this.style.box(quad, "Filled", ColorUtil.alpha(tint, (Double) this.fillOpacity.getValue() / 255.0 * strength));
                }
                if ((Boolean) this.outline.getValue()) {
                    this.style.box(quad, "Filled", ColorUtil.alpha(tint, strength));
                }
            }
        }
    }


    /**
     * The chunks a player has broken blocks in, for the other finders to read.
     *
     * <p>Exposed as a copy: the trail tracker walks this set over several ticks and a live
     * view would change size underneath it the moment a block breaks.
     */
    public java.util.Set<Long> chunkSet() {
        return java.util.Set.copyOf(this.chunks);
    }

    /** The finder itself, so a dependent module can check whether it is running. */
    public static NewChunks get() {
        return instance;
    }
}
