package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.ScanBudget;
import com.blacklist.basefinding.WorldGfx;
import com.blacklist.module.Category;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Marks the one-by-one holes a player can be knocked into and not climb out of.
 *
 * <p>A hole is only a hole if all four sides and the floor are unbreakable: bedrock, or
 * obsidian. Anything softer means the player inside can dig out, so it is not a trap and
 * drawing it would be noise. That is why the check is on the block type and not just on
 * "is it surrounded".
 *
 * <p>The scan is spread over ticks with a cursor rather than run in one pass. A radius of
 * sixteen covers a hundred thousand positions, and doing that in a single tick is the
 * difference between a smooth frame and a stutter every time the player moves.
 *
 * <p>The other three kinds are separate answers to the same question: a shaft is a hole
 * that goes down, a tunnel is a strip with walls on two sides, and a stair block is where
 * a player can step up out of something that would otherwise look like a hole.
 */
public final class HoleEsp extends BaseModule {
    private final BaseSetting.Bool shafts = this.setting(
            new BaseSetting.Bool("Shafts", true));
    private final BaseSetting.Bool tunnels = this.setting(
            new BaseSetting.Bool("Tunnels", true));
    private final BaseSetting.Bool stairs = this.setting(
            new BaseSetting.Bool("Stairs", true));
    private final BaseSetting.Num depth = this.setting(
            new BaseSetting.Num("Shaft depth", 3.0, 1.0, 8.0, 1.0));
    private final BaseSetting.Num radius = this.setting(
            new BaseSetting.Num("Radius", 8.0, 2.0, 16.0, 1.0));
    private final BaseSetting.Num max = this.setting(
            new BaseSetting.Num("Max holes", 32.0, 1.0, 128.0, 1.0));

    private List<Mark> display = List.of();
    private final List<Mark> building = new ArrayList<>();
    private BlockPos origin;
    private World owner;
    private int cursor;
    private int scanRadius = -1;
    private final Mutable scratch = new Mutable();

    public HoleEsp() {
        super("Hole ESP bf", "Marks obsidian and bedrock holes a player cannot climb out of",
                Category.RENDER);
    }

    private BlockState loaded(int x, int y, int z) {
        MinecraftClient client = this.getMc();
        if (client.world == null) {
            return null;
        }
        WorldChunk chunk = client.world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false);
        return chunk == null ? null : chunk.getBlockState(this.scratch.set(x, y, z));
    }

    private boolean air(int x, int y, int z) {
        BlockState state = this.loaded(x, y, z);
        return state != null && state.isAir();
    }

    private boolean safe(int x, int y, int z) {
        BlockState state = this.loaded(x, y, z);
        return state != null && (state.isOf(Blocks.BEDROCK) || state.isOf(Blocks.OBSIDIAN)
                || state.isOf(Blocks.CRYING_OBSIDIAN));
    }

    private boolean solid(int x, int y, int z) {
        MinecraftClient client = this.getMc();
        BlockState state = this.loaded(x, y, z);
        return state != null && client.world != null && state.isFullCube(client.world, this.scratch.set(x, y, z));
    }

    /**
     * Whether a column of air is walled in on all four sides for its whole depth.
     *
     * <p>Depth matters: a one-block gap between two walls is a hole, but a player who can
     * drop two blocks and find an opening is not trapped, so the check runs down.
     */
    private boolean shaft(int x, int y, int z) {
        if (!this.shafts.value()) {
            return false;
        }
        int levels = this.depth.intValue();
        for (int d = 0; d < levels; d++) {
            int at = y - d;
            if (!this.air(x, at, z) || !this.solid(x - 1, at, z) || !this.solid(x + 1, at, z)
                    || !this.solid(x, at, z - 1) || !this.solid(x, at, z + 1)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onDisable() {
        this.display = List.of();
        this.building.clear();
        this.origin = null;
        this.owner = null;
        this.cursor = 0;
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            this.onDisable();
            return;
        }
        if (this.scanRadius != this.radius.intValue() || this.owner != client.world
                || this.origin == null
                || client.player.squaredDistanceTo(this.origin.getX(), this.origin.getY(),
                        this.origin.getZ()) > 16.0) {
            // Moving more than four blocks invalidates the walk, so it restarts from the
            // new position rather than answering for a place the player has left.
            this.scanRadius = this.radius.intValue();
            this.owner = client.world;
            this.origin = client.player.getBlockPos();
            this.building.clear();
            this.display = List.of();
            this.cursor = 0;
        }
        int r = this.radius.intValue();
        int side = 2 * r + 1;
        int total = side * side * 7;
        for (int visited = 0; visited < 64 && !ScanBudget.exhausted(); visited++) {
            int index = this.cursor++;
            int x = this.origin.getX() + index % side - r;
            int z = this.origin.getZ() + index / side % side - r;
            int y = this.origin.getY() + index / (side * side) - 3;
            if (this.building.size() < 256 && this.air(x, y, z) && this.air(x, y + 1, z)) {
                boolean west = this.safe(x - 1, y, z);
                boolean east = this.safe(x + 1, y, z);
                boolean north = this.safe(x, y, z - 1);
                boolean south = this.safe(x, y, z + 1);
                if (west && east && north && south && this.safe(x, y - 1, z)) {
                    this.building.add(new Mark(BlockPos.asLong(x, y, z), 0));
                } else if (this.shaft(x, y, z)) {
                    this.building.add(new Mark(BlockPos.asLong(x, y, z), 3));
                } else if (this.tunnels.value() && this.solid(x, y - 1, z)
                        && (this.solid(x - 1, y, z) && this.solid(x + 1, y, z)
                            && this.air(x, y, z - 1) && this.air(x, y, z + 1)
                            || this.solid(x, y, z - 1) && this.solid(x, y, z + 1)
                            && this.air(x - 1, y, z) && this.air(x + 1, y, z))) {
                    this.building.add(new Mark(BlockPos.asLong(x, y, z), 1));
                }
            } else if (this.stairs.value() && this.building.size() < 256) {
                BlockState state = this.loaded(x, y, z);
                if (state != null && state.getBlock() instanceof StairsBlock && this.air(x, y + 1, z)) {
                    this.building.add(new Mark(BlockPos.asLong(x, y, z), 2));
                }
            }
            if (this.cursor >= total) {
                this.display = List.copyOf(this.building);
                this.building.clear();
                this.cursor = 0;
                this.origin = client.player.getBlockPos();
                break;
            }
        }
    }

    @Override
    public void onWorld() {
        MinecraftClient client = this.getMc();
        if (this.owner != client.world || client.player == null) {
            return;
        }
        int drawn = 0;
        double limit = this.radius.value() * this.radius.value() * 3.0;
        for (Mark mark : this.display) {
            BlockPos pos = BlockPos.fromLong(mark.position());
            if (client.player.squaredDistanceTo(pos.getX(), pos.getY(), pos.getZ()) > limit) {
                continue;
            }
            if (drawn++ >= this.max.intValue()) {
                break;
            }
            // Four kinds, four colours: the trap, the tunnel, the stair and the shaft read
            // differently at a glance, which is the whole point of drawing them apart.
            int colour = switch (mark.kind()) {
                case 0 -> 0xFF65B868;
                case 1 -> 0xFF6BD67F;
                case 3 -> 0xFFFF7EE6;
                default -> 0xFFFFC070;
            };
            WorldGfx.box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 0.15,
                    pos.getZ() + 1, colour, (colour & 0x00FFFFFF) | 0x2D000000, 1, false);
        }
    }

    /** One detected hole: where it is, and which of the four kinds it is. */
    private record Mark(long position, int kind) {
    }
}
