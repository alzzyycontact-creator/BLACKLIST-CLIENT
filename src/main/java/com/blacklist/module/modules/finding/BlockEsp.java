package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's BlockESP.
 *
 * <p>Its tint kernel is one line: keep the block's own map colour and put the alpha on
 * top. That is worth copying because the alternative - one flat colour per block type -
 * loses the distinction between, say, oak and spruce planks, which is often the only
 * thing that says a build is finished rather than half made.
 *
 * <p>Scanning is done a couple of chunks per tick from already loaded chunks, so the
 * cost stays flat no matter how far you can see.
 */
public final class BlockEsp
extends Module {
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final NumberSetting maxAlpha = this.addSetting(new NumberSetting(
            "Max Alpha", "Opacity of a block right next to you", 180.0, 0.0, 255.0, 5.0));
    private final NumberSetting limit = this.addSetting(new NumberSetting(
            "Draw Limit", "Nearest hits drawn per frame", 4096.0, 256.0, 32768.0, 256.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockPos> hits = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int cursor;

    public BlockEsp() {
        super("BlockESP", "Outline the blocks a base is made of, each in its own colour",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.hits.clear();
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
        for (int i = 0; i < 2; i++) {
            int index = this.cursor % total;
            this.cursor = (this.cursor + 1) % total;
            int chunkX = here.x + (index % side - range);
            int chunkZ = here.z + (index / side - range);
            WorldChunk chunk = client.world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
            if (chunk == null || chunk.isEmpty()) {
                continue;
            }
            long key = ChunkPos.toLong(chunkX, chunkZ);
            if (!this.scanned.add(key)) {
                continue;
            }
            this.collect(chunk, chunkX, chunkZ);
        }
    }

    /** Counts the blocks that only appear where a player has worked. */
    private void collect(WorldChunk chunk, int chunkX, int chunkZ) {
        for (int s = 0; s < chunk.getSectionArray().length; s++) {
            ChunkSection section = chunk.getSectionArray()[s];
            if (section == null || section.isEmpty()) {
                continue;
            }
            int baseY = chunk.sectionIndexToCoord(s) << 4;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (interesting(state)) {
                            this.hits.add(new BlockPos(chunkX * 16 + x, baseY + y, chunkZ * 16 + z));
                        }
                    }
                }
            }
        }
    }

    private static boolean interesting(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        String id = Registries.BLOCK.getId(block).getPath();
        return id.endsWith("_planks") || id.endsWith("_log") || id.endsWith("_stairs")
                || id.endsWith("_slab") || id.endsWith("_bricks") || id.endsWith("_glass")
                || id.endsWith("_wall") || id.endsWith("_fence") || id.contains("concrete")
                || id.contains("terracotta") || id.contains("wool") || id.contains("carpet");
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        int drawn = 0;
        int cap = ((Double) this.limit.getValue()).intValue();
        double reach = this.radius.getValue() * 16.0;
        double reachSquared = reach * reach;
        for (BlockPos pos : this.hits) {
            if (drawn >= cap) {
                break;
            }
            double distance = pos.getSquaredDistance(client.player.getEntityPos());
            if (distance > reachSquared) {
                continue;
            }
            int strength = (int) Math.max(0.0, this.maxAlpha.getValue() * (1.0 - Math.sqrt(distance) / reach));
            this.style.box(new Box((net.minecraft.util.math.Vec3i) pos).expand(0.002), "Box", tint(this.world.getBlockState(pos), strength));
            drawn++;
        }
    }

    /** The reference kernel verbatim: own colour, alpha on top. */
    private static int tint(BlockState state, int alpha) {
        int rgb = MinecraftClient.getInstance().getBlockColors().getColor(state, null, null, 0) & 0xFFFFFF;
        return rgb | (Math.clamp(alpha, 0, 255) << 24);
    }

    @Override
    public String getStatus() {
        return this.hits.size() + " blocks";
    }
}
