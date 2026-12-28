package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.IdentityHashMap;
import java.util.List;
import com.blacklist.basefinding.ScanBudget;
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
            "Draw Limit", "Maximum hits drawn per frame", 1024.0, 256.0, 8192.0, 256.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private static final int MAX_HITS = 65_536;
    private static final Map<Block, Boolean> INTERESTING = new IdentityHashMap<>();
    private final Map<Long, List<BlockPos>> chunks = new HashMap<>();
    private final List<BlockPos> building = new ArrayList<>();
    private WorldChunk activeChunk;
    private int cell;
    private int hitCount;
    private boolean capped;
    private ClientWorld world;
    private int cursor;

    public BlockEsp() {
        super("BlockESP", "Outline the blocks a base is made of, each in its own colour",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.chunks.clear();
        this.building.clear();
        this.activeChunk = null;
        this.cell = 0;
        this.hitCount = 0;
        this.capped = false;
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
        // Discard departed chunks; a long flight must not retain every visited block.
        this.chunks.entrySet().removeIf(e -> {
            int x = ChunkPos.getPackedX(e.getKey()), z = ChunkPos.getPackedZ(e.getKey());
            boolean remove = Math.abs(x - here.x) > range || Math.abs(z - here.z) > range
                    || client.world.getChunkManager().getWorldChunk(x, z, false) == null;
            if (remove) this.hitCount -= e.getValue().size();
            return remove;
        });
        if (this.activeChunk != null) {
            ChunkPos cp = this.activeChunk.getPos();
            if (Math.abs(cp.x - here.x) > range || Math.abs(cp.z - here.z) > range
                    || client.world.getChunkManager().getWorldChunk(cp.x, cp.z, false) != this.activeChunk) {
                this.activeChunk = null;
                this.building.clear();
            }
        }
        if (this.activeChunk == null) {
            // Bound even empty/already scanned chunk lookups.
            for (int i = 0; i < 4; i++) {
                int index = this.cursor++ % total;
                if (this.cursor >= total) this.cursor = 0;
                int x = here.x + index % side - range, z = here.z + index / side - range;
                long key = ChunkPos.toLong(x, z);
                if (this.chunks.containsKey(key)) continue;
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(x, z, false);
                if (chunk == null || chunk.isEmpty()) continue;
                this.activeChunk = chunk;
                this.cell = 0;
                this.building.clear();
                break;
            }
        }
        if (this.activeChunk != null) this.collect();
    }

    /** Resume at a cell boundary, not at the start of a chunk after every yield. */
    private void collect() {
        WorldChunk chunk = this.activeChunk;
        ChunkSection[] sections = chunk.getSectionArray();
        int end = sections.length * 4096;
        int processed = 0;
        while (this.cell < end && processed < 4096) {
            if ((processed & 255) == 0 && ScanBudget.exhausted()) return;
            int sectionIndex = this.cell >>> 12;
            ChunkSection section = sections[sectionIndex];
            if (section == null || section.isEmpty() || ((this.cell & 4095) == 0 && !section.hasAny(BlockEsp::interesting))) {
                this.cell = (sectionIndex + 1) * 4096;
                processed += 256;
                continue;
            }
            int local = this.cell++ & 4095;
            int x = local & 15, z = local >>> 4 & 15, y = local >>> 8;
            BlockState state = section.getBlockState(x, y, z);
            if (interesting(state)) {
                if (this.hitCount + this.building.size() < MAX_HITS) {
                    this.building.add(new BlockPos(chunk.getPos().getStartX() + x,
                            (chunk.sectionIndexToCoord(sectionIndex) << 4) + y, chunk.getPos().getStartZ() + z));
                } else {
                    this.capped = true;
                }
            }
            processed++;
        }
        if (this.cell >= end) {
            this.chunks.put(chunk.getPos().toLong(), List.copyOf(this.building));
            this.hitCount += this.building.size();
            this.building.clear();
            this.activeChunk = null;
        }
    }

    private static boolean interesting(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        return INTERESTING.computeIfAbsent(block, BlockEsp::interestingBlock);
    }

    private static boolean interestingBlock(Block block) {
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
        drawing:
        for (List<BlockPos> positions : this.chunks.values()) {
          for (BlockPos pos : positions) {
            if (drawn >= cap) {
                break drawing;
            }
            double distance = pos.getSquaredDistance(client.player.getEntityPos());
            if (distance > reachSquared) {
                continue;
            }
            int strength = (int) Math.max(0.0, this.maxAlpha.getValue() * (1.0 - Math.sqrt(distance) / reach));
            this.style.box(new Box(pos).expand(0.002), "Box", tint(this.world.getBlockState(pos), strength));
            drawn++;
          }
        }
    }

    /** The reference kernel verbatim: own colour, alpha on top. */
    private static int tint(BlockState state, int alpha) {
        int rgb = MinecraftClient.getInstance().getBlockColors().getColor(state, null, null, 0) & 0xFFFFFF;
        return rgb | (Math.clamp(alpha, 0, 255) << 24);
    }

    @Override
    public String getStatus() {
        return this.hitCount + " blocks" + (this.capped ? " (scan cap reached)" : "");
    }
}
