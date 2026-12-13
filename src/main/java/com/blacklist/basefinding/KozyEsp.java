package com.blacklist.basefinding;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Small helpers the ported finders share for beams, tracers and one-line notices.
 *
 * <p>The name is kept from the port on purpose: several finders call into it, and renaming
 * would mean touching all of them for no gain. What changed is the inside - the notification
 * goes through this client's own chat and the tracer through this client's own line drawing,
 * so a finder does not have to know which client it is running in.
 */
public final class KozyEsp {
    private static final double[] POINT = new double[2];

    private KozyEsp() {
    }

    /**
     * Every chunk that is fully loaded around the player.
     *
     * <p>Two past the view distance is deliberate: the player is usually moving, and a
     * chunk that has just come into range is loaded before it is visible. Asking for exactly
     * the view distance means the far edge of the box is always empty.
     */
    public static List<WorldChunk> loadedChunks() {
        MinecraftClient client = MinecraftClient.getInstance();
        List<WorldChunk> chunks = new ArrayList<>();
        if (client.world == null || client.player == null) {
            return chunks;
        }
        ChunkPos centre = client.player.getChunkPos();
        int radius = client.options.getClampedViewDistance() + 2;
        for (int x = centre.x - radius; x <= centre.x + radius; x++) {
            for (int z = centre.z - radius; z <= centre.z + radius; z++) {
                if (client.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false)
                        instanceof WorldChunk chunk) {
                    chunks.add(chunk);
                }
            }
        }
        return chunks;
    }

    /**
     * A vertical shaft of light from one height to another.
     *
     * <p>Two boxes, not one: a wide faint halo and a narrow bright core. A single box reads
     * as a wall from the side, and the point of a beam is that it is visible from any angle.
     */
    public static void beam(double cx, double cz, double bottom, double top, double radius,
            int argb, double pulse) {
        if (top <= bottom) {
            return;
        }
        int rgb = argb & 0x00FFFFFF;
        int alpha = argb >>> 24;
        double glow = radius * 2.2;
        WorldGfx.box(cx - glow, bottom, cz - glow, cx + glow, top, cz + glow, 0,
                (int) (alpha * 0.1 * pulse) << 24 | rgb, 1, false);
        WorldGfx.box(cx - radius, bottom, cz - radius, cx + radius, top, cz + radius,
                (int) (alpha * 0.9) << 24 | rgb,
                (int) (alpha * 0.45 * pulse) << 24 | rgb, 1, false);
    }

    /** A screen-space line from the crosshair to a world position. */
    public static void tracer(DrawContext context, double x, double y, double z, int argb) {
        if (!Projector.project(x, y, z, POINT)) {
            // Off-screen or behind the camera: clamping to the edge keeps the tracer pointing
            // the right way instead of disappearing at the moment it matters.
            Projector.projectOrPoint(x, y, z, POINT);
        }
        int a = Math.min(180, argb >>> 24);
        line(context, Projector.width() / 2.0, Projector.height() / 2.0, POINT[0], POINT[1], 1,
                (a << 24) | (argb & 0x00FFFFFF));
    }

    /**
     * A one-pixel line.
     *
     * <p>Drawn as a thin filled rectangle rather than through a line primitive because the
     * screen's line primitive is not available in this version's GUI pass.
     */
    private static void line(DrawContext context, double x1, double y1, double x2, double y2,
            int thickness, int colour) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.max(Math.abs(dx), Math.abs(dy));
        if (length < 1.0) {
            return;
        }
        int steps = (int) Math.min(512.0, length);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            int px = (int) (x1 + dx * t);
            int py = (int) (y1 + dy * t);
            context.fill(px, py, px + thickness, py + thickness, colour);
        }
    }

    /** A chat line carrying the finder's name, so several finders can be on at once. */
    public static void info(String module, String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("[" + module + "] ").formatted(Formatting.LIGHT_PURPLE)
                            .append(Text.literal(text).formatted(Formatting.WHITE)),
                    false);
        }
    }

    /** A cubic ease-out from zero to one over the given window. */
    public static double appear(long since, double ms) {
        double t = Math.min(1.0, (System.currentTimeMillis() - since) / ms);
        return 1.0 - Math.pow(1.0 - t, 3.0);
    }

    /** The same colour at a fraction of its alpha. */
    public static int alpha(int argb, double factor) {
        int a = (int) Math.max(0.0, Math.min(255.0, (argb >>> 24) * factor));
        return (a << 24) | (argb & 0x00FFFFFF);
    }
}
