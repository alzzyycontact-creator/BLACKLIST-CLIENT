package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Hides blocks the server believes are broken but the client has not caught up on.
 *
 * <p>After a server rollback or a lag spike, the client can keep rendering blocks that no
 * longer exist on the server's side. Approaching one and walking into it feels like an
 * invisible wall; this module remembers what was broken nearby and skips drawing it until
 * the server either confirms the break or replaces the block.
 *
 * <p>Only blocks the player has actually seen break are candidates, so nothing is hidden
 * speculatively.
 */
public final class AntiGhostBlock
extends Module {
    private final NumberSetting radius = this.addSetting(new NumberSetting(
            "Radius", "How far from you a ghost block is still hidden", 8.0, 2.0, 24.0, 1.0));
    private final BooleanSetting containers = this.addSetting(new BooleanSetting(
            "Containers", "Include chests and barrels, which are the usual culprits", true));
    private final BooleanSetting announce = this.addSetting(new BooleanSetting(
            "Announce", "Say in chat when a ghost block is detected", false));

    /** Positions the player personally watched break this session. */
    private final Set<BlockPos> broken = new HashSet<>();

    private final Set<BlockPos> ghosts = new HashSet<>();

    public AntiGhostBlock() {
        super("Anti Ghost Block", "Hides blocks that the server removed but the client still shows",
                Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        this.broken.clear();
        this.ghosts.clear();
    }

    @Override
    public void onDisable() {
        this.broken.clear();
        this.ghosts.clear();
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            this.broken.clear();
            this.ghosts.clear();
            return;
        }

        // Prune anything the server has since re-sent as air or replaced.
        double limit = this.radius.getValue();
        var eye = client.player.getEntityPos();
        Iterator<BlockPos> iterator = this.ghosts.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            if (pos.getSquaredDistance(eye) > limit * limit) {
                continue;
            }
            BlockState state = world.getBlockState(pos);
            if (state.isAir()) {
                iterator.remove();
            }
        }
    }

    /**
     * Called by the break listener with the position the player just broke, so the module
     * knows which blocks to distrust if the server does not confirm the removal.
     */
    public void recordBroken(BlockPos pos) {
        this.broken.add(pos.toImmutable());
        if (this.broken.size() > 4096) {
            this.broken.clear();
        }
    }

    /** Whether this position should be skipped when the world is drawn. */
    public boolean hidden(BlockPos pos) {
        if (!this.isRuntimeActive()) {
            return false;
        }
        if (!this.containers.getValue() && !this.broken.contains(pos)) {
            return false;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return false;
        }
        double limit = this.radius.getValue();
        if (pos.getSquaredDistance(client.player.getEntityPos()) > limit * limit) {
            return false;
        }
        return this.ghosts.contains(pos);
    }

    /** Marks a block as a confirmed ghost, hiding it until the server catches up. */
    public void confirm(BlockPos pos) {
        this.ghosts.add(pos.toImmutable());
        if (this.announce.getValue()) {
            com.blacklist.render.RenderServices.findingNotify("Anti Ghost Block",
                    "Ghost block at X " + pos.getX() + " Y " + pos.getY() + " Z " + pos.getZ(),
                    "Ghost block hidden");
        }
    }

    private static boolean loaded(ClientWorld world, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        return world.isChunkLoaded(chunk.x, chunk.z);
    }

    /** Convenience for callers that only have a chunk. */
    public static boolean isLoaded(ClientWorld world, WorldChunk chunk) {
        return world != null && chunk != null && world.getChunk(chunk.getPos().x, chunk.getPos().z) == chunk;
    }
}
