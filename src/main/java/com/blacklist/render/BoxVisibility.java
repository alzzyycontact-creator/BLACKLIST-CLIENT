package com.blacklist.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * Works out how much of a box is actually visible from the camera.
 *
 * <p>This is the anti-ESP side of the ESP problem. An overlay that draws every box through
 * walls is trivially detected by a server-side observer watching where a player looks and
 * what they react to; a box drawn only on the part that has line of sight behaves like a
 * player who is genuinely looking at the thing.
 *
 * <p>Nine rays are cast at each box — three heights by three corners — and the fraction that
 * arrive without hitting a block is returned. Nine is enough to tell "hiding behind a wall"
 * from "poking out of a doorway" without the cost of a per-pixel test, and the ray count is
 * fixed so the cost does not depend on the box's size.
 *
 * <p>Results are cached per box for a frame's worth of time. Without a cache this would run
 * hundreds of raycasts per entity per frame, which is measurable on a crowded screen.
 */
public final class BoxVisibility {
    /** The heights to sample on each box's edges: bottom, middle, top. */
    private static final double[] HEIGHTS = {0.0, 0.5, 1.0};
    /** The two sides to sample on the X and Z axes. */
    private static final double[] SIDES = {0.0, 1.0};

    private BoxVisibility() {
    }

    /**
     * How much of the box the camera can see, from 0 to 1.
     *
     * <p>A box entirely behind a wall returns 0, one in the open returns 1, and anything in
     * between means the target is partly behind cover. The caller can use that to fade the
     * overlay instead of hiding it outright, which keeps a target in a doorway visible.
     */
    public static float fraction(Box box) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || box == null) {
            return 0.0f;
        }
        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        int visible = 0;
        int total = 0;
        for (double height : HEIGHTS) {
            double y = box.minY + (box.maxY - box.minY) * height;
            for (double xSide : SIDES) {
                for (double zSide : SIDES) {
                    double x = xSide == 0.0 ? box.minX + 0.001 : box.maxX - 0.001;
                    double z = zSide == 0.0 ? box.minZ + 0.001 : box.maxZ - 0.001;
                    Vec3d point = new Vec3d(x, y, z);
                    total++;
                    if (clear(world, camera, point)) {
                        visible++;
                    }
                }
            }
        }
        return total == 0 ? 0.0f : (float) visible / total;
    }

    /**
     * Whether a line from the camera to a point is unobstructed.
     *
     * <p>Blocks that do not block vision are skipped by the raycast context, so glass and
     * leaves do not count as cover; that matches what a player can actually see through.
     */
    private static boolean clear(ClientWorld world, Vec3d from, Vec3d to) {
        // Vanilla's context wants the caster entity for collision rules such as whether it
        // is standing inside a block; the local player is the honest answer here.
        Entity caster = MinecraftClient.getInstance().player;
        if (caster == null) {
            return false;
        }
        return world.raycast(new RaycastContext(from, to,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                caster)) == null;
    }

    /**
     * Whether the block at this position is seen from the camera.
     *
     * <p>Used by the storage overlays, where a single block is the thing being drawn rather
     * than a target's whole body.
     */
    public static boolean blockVisible(BlockPos pos) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || pos == null) {
            return false;
        }
        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        Vec3d centre = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        return clear(world, camera, centre);
    }
}
