package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's StorageESP, with its tint rule kept exactly.
 *
 * <p>Alpha is carried by distance rather than by a setting, so a chest at sixty blocks
 * is faint and one underfoot is solid; the fainter a box is, the further away it is.
 * That is the whole readout. Only chunks the server has sent are inspected, so nothing
 * is requested and nothing is loaded to make this work.
 */
public final class StorageEsp
extends Module {
    /** Reference colours: chest 6579300 (grey), otherwise the block's own map colour. */
    private static final int CHEST_GREY = 6579300;

    private final BooleanSetting ender = this.addSetting(new BooleanSetting(
            "Ender Chests", "Include ender chests", true));
    private final BooleanSetting shulkers = this.addSetting(new BooleanSetting(
            "Shulkers", "Include every shulker box", true));
    private final BooleanSetting barrels = this.addSetting(new BooleanSetting(
            "Barrels", "Include barrels", true));
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final NumberSetting maxAlpha = this.addSetting(new NumberSetting(
            "Max Alpha", "Opacity of a container right next to you", 200.0, 0.0, 255.0, 5.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockEntity> found = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int cursor;

    public StorageEsp() {
        super("StorageESP", "Outline containers by distance: the fainter the box, the further away it is",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.found.clear();
        this.scanned.clear();
        this.cursor = 0;
        this.world = next;
    }

    @Override
    public void onEnable() {
        this.clear(getMc().world);
    }

    @Override
    public void onDisable() {
        this.clear(null);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world != this.world) {
            this.clear(client.world);
        }
        if (client.world == null || client.player == null) {
            return;
        }
        int range = ((Double) this.radius.getValue()).intValue();
        ChunkPos here = client.player.getChunkPos();
        int side = range * 2 + 1;
        int total = side * side;
        // Two chunks a tick is enough to keep a six-chunk radius current without ever
        // walking the whole area in one frame.
        for (int i = 0; i < 2; i++) {
            int index = this.cursor % total;
            this.cursor = (this.cursor + 1) % total;
            int chunkX = here.x + (index % side - range);
            int chunkZ = here.z + (index / side - range);
            WorldChunk chunk = client.world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
            if (chunk == null) {
                continue;
            }
            long key = ChunkPos.toLong(chunkX, chunkZ);
            if (!this.scanned.add(key)) {
                continue;
            }
            for (BlockEntity entity : chunk.getBlockEntities().values()) {
                if (this.wanted(entity.getCachedState())) {
                    this.found.add(entity);
                }
            }
        }
        this.found.removeIf(entity -> entity.isRemoved() || !this.wanted(entity.getCachedState()));
    }

    private boolean wanted(net.minecraft.block.BlockState state) {
        if (state.isOf(net.minecraft.block.Blocks.CHEST) || state.isOf(net.minecraft.block.Blocks.TRAPPED_CHEST)) {
            return true;
        }
        if ((Boolean) this.ender.getValue() && state.isOf(net.minecraft.block.Blocks.ENDER_CHEST)) {
            return true;
        }
        if ((Boolean) this.barrels.getValue() && state.isOf(net.minecraft.block.Blocks.BARREL)) {
            return true;
        }
        String id = net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString();
        return (Boolean) this.shulkers.getValue() && id.endsWith("shulker_box");
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        double limit = this.radius.getValue() * 16.0;
        double limitSquared = limit * limit;
        double alpha = this.maxAlpha.getValue();
        for (BlockEntity entity : this.found) {
            net.minecraft.util.math.Vec3d center = net.minecraft.util.math.Vec3d.ofCenter((net.minecraft.util.math.Vec3i) entity.getPos());
            double distance = center.squaredDistanceTo(client.player.getEntityPos());
            if (distance > limitSquared) {
                continue;
            }
            // Closer is stronger: the box fades out as it gets further away, which is the
            // reference client's tint rule expressed as an alpha rather than a tint.
            int strength = (int) Math.max(0.0, alpha * (1.0 - Math.sqrt(distance) / limit));
            this.style.box(new Box((net.minecraft.util.math.Vec3i) entity.getPos()).expand(0.002), "Box", tint(entity.getCachedState(), strength));
        }
    }

    /** The reference kernel: grey for a plain chest, its own colour otherwise. */
    private static int tint(net.minecraft.block.BlockState state, int alpha) {
        boolean plain = state.isOf(net.minecraft.block.Blocks.CHEST)
                || state.isOf(net.minecraft.block.Blocks.TRAPPED_CHEST)
                || state.isOf(net.minecraft.block.Blocks.BARREL);
        int rgb = plain ? CHEST_GREY
                : net.minecraft.client.MinecraftClient.getInstance().getBlockColors()
                        .getColor(state, null, null, 0) & 0xFFFFFF;
        return (Math.clamp(alpha, 0, 255) << 24) | rgb;
    }

    @Override
    public String getStatus() {
        return this.found.size() + " containers";
    }
}
