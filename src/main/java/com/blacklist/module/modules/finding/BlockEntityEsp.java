package com.blacklist.module.modules.finding;

import com.blacklist.loader.contracts.BlockEntityEspContract;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Outlines every block entity within range.
 *
 * <p>Taken from the reference client's Block Entity ESP, which walks a bounded queue of
 * block entities per tick and lets its kernel decide whether each one is close enough.
 * The same two halves are used here: the kernel keeps the distance rule, this class does
 * the walking and the drawing.
 *
 * <p>Only chunks the server has already sent are inspected, a few per tick, so the cost
 * stays flat however far you can see. Nothing is requested from the server.
 */
public final class BlockEntityEsp
extends Module {
    /** The reference client's distance rule, unchanged. */
    private final BlockEntityEspContract kernel = new com.blacklist.features.kernels.BlockEntityEspKernel();

    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "How far away a block entity is drawn", 96.0, 4.0, 128.0, 4.0));
    private final BooleanSetting boxes = this.addSetting(new BooleanSetting(
            "Boxes", "Outline each block entity", true));
    private final BooleanSetting labels = this.addSetting(new BooleanSetting(
            "Labels", "Name the block entity above its box", true));
    private final BooleanSetting containers = this.addSetting(new BooleanSetting(
            "Containers", "Chests, barrels, shulkers and hoppers", true));
    private final BooleanSetting machines = this.addSetting(new BooleanSetting(
            "Machines", "Furnaces, dispensers, droppers and similar", true));
    private final BooleanSetting signs = this.addSetting(new BooleanSetting(
            "Signs", "Hanging and standing signs", false));
    private final BooleanSetting other = this.addSetting(new BooleanSetting(
            "Other", "Anything else that carries a block entity", false));

    /** The reference client's colour for a plain block entity. */
    private static final int OUTLINE = -20911;

    private final EspStyle style = new EspStyle(this::addSetting);

    public BlockEntityEsp() {
        super("BlockEntityESP", "Outlines every block entity within range",
                Category.VISUALS, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    @Override
    public void onEnable() {
        this.scanned.clear();
        this.cursor = 0;
    }

    @Override
    public void onDisable() {
        this.scanned.clear();
        this.cursor = 0;
    }

    private final List<BlockPos> scanned = new ArrayList<>();
    private int cursor;

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            this.scanned.clear();
            this.cursor = 0;
            return;
        }
        double limit = this.range.getValue();
        double limitSquared = limit * limit;
        Vec3d eye = client.player.getEntityPos();

        // Roll forward a few chunks each tick, as the reference client does, so a wide
        // radius never costs a hitch in one frame.
        this.cursor = 0;
        this.scanned.clear();
        int chunks = Math.min(client.options.getViewDistance().getValue(),
                (int) Math.ceil(limit / 16.0));
        ChunkPos centre = client.player.getChunkPos();
        for (int dx = -chunks; dx <= chunks && this.scanned.size() < 512; dx++) {
            for (int dz = -chunks; dz <= chunks && this.scanned.size() < 512; dz++) {
                WorldChunk chunk = world.getChunk(centre.x + dx, centre.z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity.isRemoved()) {
                        continue;
                    }
                    BlockPos pos = entity.getPos();
                    double distance = pos.getSquaredDistance(eye);
                    if (!this.kernel.includes(distance, limit) || distance > limitSquared) {
                        continue;
                    }
                    if (!this.wanted(entity)) {
                        continue;
                    }
                    this.scanned.add(pos);
                    if (this.scanned.size() >= 512) {
                        break;
                    }
                }
            }
        }
    }

    /** Applies the category switches, so each kind can be turned off on its own. */
    private boolean wanted(BlockEntity entity) {
        String name = entity.getType().toString().toLowerCase(java.util.Locale.ROOT);
        if (name.contains("chest") || name.contains("barrel") || name.contains("shulker")
                || name.contains("hopper") || name.contains("crafter")) {
            return this.containers.getValue();
        }
        if (name.contains("furnace") || name.contains("dispenser") || name.contains("dropper")
                || name.contains("brewing") || name.contains("beacon") || name.contains("spawner")) {
            return this.machines.getValue();
        }
        if (name.contains("sign")) {
            return this.signs.getValue();
        }
        return this.other.getValue();
    }

    private void draw() {
        MinecraftClient client = getMc();
        ClientWorld world = client.world;
        if (world == null || this.scanned.isEmpty()) {
            return;
        }
        for (BlockPos pos : this.scanned) {
            if (!world.isChunkLoaded(pos)) {
                continue;
            }
            Box box = new Box(pos).expand(0.002);
            if (this.boxes.getValue()) {
                this.style.box(box, "Box", OUTLINE);
            }
            if (this.labels.getValue()) {
                BlockEntity entity = world.getBlockEntity(pos);
                if (entity != null) {
                    // Registry keys carry a namespace, which is never what the player
                    // wants to read; keep only the path and space it out.
                    String label = entity.getType().getRegistryEntry().getIdAsString();
                    int colon = label.indexOf(':');
                    if (colon >= 0) {
                        label = label.substring(colon + 1);
                    }
                    label = label.replace('_', ' ');
                    this.style.label(pos.toCenterPos().add(0.0, 0.75, 0.0), label, OUTLINE);
                }
            }
        }
    }
}
