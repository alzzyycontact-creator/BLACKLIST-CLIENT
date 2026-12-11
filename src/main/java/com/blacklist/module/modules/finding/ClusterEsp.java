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
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The reference client's ClusterESP.
 *
 * <p>An amethyst cluster only grows on a bud that a geode placed, and geodes are rare
 * enough that finding one is worth knowing about. The tint is the reference's own
 * amethyst violet, kept so the colour means the same thing here as it does there.
 */
public final class ClusterEsp
extends Module {
    private static final int AMETHYST = -4879617;

    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "Chunks around you that are inspected", 6.0, 1.0, 12.0, 1.0));
    private final NumberSetting hitLimit = this.addSetting(new NumberSetting(
            "Draw Limit", "Nearest clusters drawn", 512.0, 16.0, 4096.0, 16.0));
    private final EspStyle style = new EspStyle(this::addSetting);

    private final List<BlockPos> clusters = new ArrayList<>();
    private final Set<Long> scanned = new HashSet<>();
    private ClientWorld world;
    private int cursor;

    public ClusterEsp() {
        super("Cluster ESP", "Outline amethyst clusters, the reference violet",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void clear(ClientWorld next) {
        this.clusters.clear();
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
            for (int s = 0; s < chunk.getSectionArray().length; s++) {
                ChunkSection section = chunk.getSectionArray()[s];
                if (section == null || section.isEmpty()) {
                    continue;
                }
                if (!section.getBlockStateContainer().hasAny(state -> state.isOf(Blocks.AMETHYST_CLUSTER))) {
                    continue;
                }
                int baseY = chunk.sectionIndexToCoord(s) << 4;
                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            BlockState state = section.getBlockState(x, y, z);
                            if (state.isOf(Blocks.AMETHYST_CLUSTER)) {
                                this.clusters.add(new BlockPos(chunkX * 16 + x, baseY + y, chunkZ * 16 + z));
                            }
                        }
                    }
                }
            }
        }
    }

    private void draw() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        int cap = ((Double) this.hitLimit.getValue()).intValue();
        int drawn = 0;
        Vec3d eye = client.player.getEntityPos();
        double reach = this.radius.getValue() * 16.0;
        double reachSquared = reach * reach;
        for (BlockPos pos : this.clusters) {
            if (drawn >= cap) {
                break;
            }
            if (pos.getSquaredDistance(eye) > reachSquared) {
                continue;
            }
            this.style.box(new Box((net.minecraft.util.math.Vec3i) pos).expand(0.002), "Box", AMETHYST);
            drawn++;
        }
    }

    @Override
    public String getStatus() {
        return this.clusters.size() + " clusters";
    }
}
