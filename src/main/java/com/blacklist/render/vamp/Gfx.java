package com.blacklist.render.vamp;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import static net.minecraft.client.gl.RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET;

/**
 * Collects the translucent geometry of one visual during a frame and draws it after the world:
 *  - plain vertex-coloured quads (sorted back to front, no depth writes)
 *  - textured quads per texture (block atlas, player skins) for the wet-ground reflections,
 *    drawn highest-first so the mirrored image layers correctly.
 * Same drawing path as Vamp's World Cubes (RenderLayer + immediate vertex consumer).
 * If textured drawing ever fails, texOk() turns false and callers fall back to plain colours.
 */
public final class Gfx {
    private static final RenderPipeline COLOR_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
            .withLocation(Identifier.of("blacklist-client", "visuals_color"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );

    private static final RenderLayer COLOR_LAYER = RenderLayer.of(
        "blacklist_expanded_color",
        RenderSetup.builder(COLOR_PIPELINE).translucent().expectedBufferSize(1 << 18).build()
    );

    private static final RenderPipeline TEX_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(TRANSFORMS_AND_PROJECTION_SNIPPET)
            .withLocation(Identifier.of("blacklist-client", "visuals_textured"))
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .build()
    );

    // no sorting on upload: the textured quads are already submitted in painter's order
    private static final Function<Identifier, RenderLayer> TEX_LAYER = Util.memoize(texture -> RenderLayer.of(
        "blacklist_expanded_textured",
        RenderSetup.builder(TEX_PIPELINE).texture("Sampler0", texture).expectedBufferSize(1 << 16).build()
    ));

    /** One textured quad: 4 corners of x, y, z, u, v (camera relative) plus 4 colours. */
    private static final class TexQuad {
        final float[] p = new float[20];
        final int[] c = new int[4];
        float top;
        float dist; // squared distance of the centre from the camera
    }

    /** Textures whose quads are drawn far-to-near (overlapping cards etc.) instead of highest-first. */
    private static final java.util.Set<Identifier> DEPTH_SORTED = new java.util.HashSet<>();

    public static void depthSorted(Identifier texture) {
        DEPTH_SORTED.add(texture);
    }

    private static final BufferAllocator ALLOC = new BufferAllocator(1 << 20);

    /** While set, quads are collected here (x, y, z, argb per corner) instead of being drawn (menu preview). */
    private static java.util.List<float[]> capture;

    /** The colour layer, for drawing captured quads somewhere else. */
    public static RenderLayer colorLayer() {
        return COLOR_LAYER;
    }

    /** Starts collecting quads in absolute coordinates; (camX, camY, camZ) is where glowing lines face. */
    public static void beginCapture(double camX, double camY, double camZ) {
        budget = 24000; // Menu previews are independent of the previous world effect.
        capture = new ArrayList<>();
        cx = camX;
        cy = camY;
        cz = camZ;
        quads = 0;
    }

    /** Stops collecting and returns the quads: 16 floats each (x, y, z, argb as float bits, for 4 corners). */
    public static java.util.List<float[]> endCapture() {
        java.util.List<float[]> out = capture;
        capture = null;
        return out == null ? java.util.List.of() : out;
    }
    private static final Map<Identifier, List<TexQuad>> TEX = new LinkedHashMap<>();

    private static VertexConsumerProvider.Immediate immediate;
    private static VertexConsumer color;
    private static Matrix4f pose = new Matrix4f();
    private static boolean texOk = true;

    /** Camera position of the current frame (all geometry is submitted in world coordinates). */
    public static double cx, cy, cz;
    private static int quads = 0;
    public static int lastQuads = 0;
    private static int budget = 24000;

    private Gfx() {}

    /** Forces the class (and its pipelines) to load at startup. */
    public static void init() {}

    /** False once the textured drawing failed: callers should draw plain colours instead. */
    public static boolean texOk() {
        return texOk;
    }

    // ------------------------------------------------------------ frame control

    /** Starts collecting geometry. positionMatrix = the world view rotation from Vamp's world render event. */
    public static void begin(Matrix4f positionMatrix) {
        budget = com.blacklist.module.modules.player.Performance.geometryLimit();
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        cx = cam.x;
        cy = cam.y;
        cz = cam.z;
        pose = positionMatrix;
        immediate = VertexConsumerProvider.immediate(ALLOC);
        color = null;
        for (List<TexQuad> l : TEX.values()) l.clear();
        quads = 0;
    }

    /** Draws everything collected since begin(). */
    public static void end() {
        lastQuads = quads;
        if (immediate == null) return;
        try {
            if (texOk) {
                for (Map.Entry<Identifier, List<TexQuad>> e : TEX.entrySet()) {
                    List<TexQuad> list = e.getValue();
                    if (list.isEmpty()) continue;
                    if (DEPTH_SORTED.contains(e.getKey())) {
                        list.sort((a, b) -> Float.compare(b.dist, a.dist)); // farthest first
                    } else {
                        list.sort((a, b) -> Float.compare(b.top, a.top)); // highest quad first
                    }
                    VertexConsumer vc;
                    try {
                        vc = immediate.getBuffer(TEX_LAYER.apply(e.getKey()));
                    } catch (Throwable t) {
                        Modules.lastError = "textured layer: " + t;
                        texOk = false;
                        break;
                    }
                    for (TexQuad q : list) {
                        for (int k = 0; k < 4; k++) {
                            int c = q.c[k];
                            vc.vertex(pose, q.p[k * 5], q.p[k * 5 + 1], q.p[k * 5 + 2])
                                .color((c >> 16) & 255, (c >> 8) & 255, c & 255, c >>> 24)
                                .texture(q.p[k * 5 + 3], q.p[k * 5 + 4]);
                        }
                    }
                }
            }
            immediate.draw();
        } catch (Throwable t) {
            Modules.lastError = "draw: " + t;
            t.printStackTrace();
        } finally {
            immediate = null;
            color = null;
            for (List<TexQuad> l : TEX.values()) l.clear();
        }
    }

    // ------------------------------------------------------------ geometry

    private static void vtx(double x, double y, double z, int argb) {
        color.vertex(pose, (float) (x - cx), (float) (y - cy), (float) (z - cz))
            .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, argb >>> 24);
    }

    /** A double-sided quad with one ARGB colour per corner (corners in order around the quad). */
    public static void quad(double x1, double y1, double z1, int c1,
                            double x2, double y2, double z2, int c2,
                            double x3, double y3, double z3, int c3,
                            double x4, double y4, double z4, int c4) {
        if (capture != null) {
            if (((c1 >>> 24) | (c2 >>> 24) | (c3 >>> 24) | (c4 >>> 24)) == 0 || quads >= budget) return;
            capture.add(new float[]{
                (float) x1, (float) y1, (float) z1, Float.intBitsToFloat(c1),
                (float) x2, (float) y2, (float) z2, Float.intBitsToFloat(c2),
                (float) x3, (float) y3, (float) z3, Float.intBitsToFloat(c3),
                (float) x4, (float) y4, (float) z4, Float.intBitsToFloat(c4)});
            quads++;
            return;
        }
        if (immediate == null || quads >= budget) return;
        if (((c1 >>> 24) | (c2 >>> 24) | (c3 >>> 24) | (c4 >>> 24)) == 0) return;
        if (color == null) color = immediate.getBuffer(COLOR_LAYER);
        vtx(x1, y1, z1, c1);
        vtx(x2, y2, z2, c2);
        vtx(x3, y3, z3, c3);
        vtx(x4, y4, z4, c4);
        vtx(x4, y4, z4, c4);
        vtx(x3, y3, z3, c3);
        vtx(x2, y2, z2, c2);
        vtx(x1, y1, z1, c1);
        quads += 2;
    }

    /**
     * A textured quad (visible from both sides). Each corner is x, y, z, u, v, argb; the colour is
     * multiplied with the texture, so alpha controls the opacity.
     */
    public static void quadTex(Identifier texture,
                               double x1, double y1, double z1, float u1, float v1, int c1,
                               double x2, double y2, double z2, float u2, float v2, int c2,
                               double x3, double y3, double z3, float u3, float v3, int c3,
                               double x4, double y4, double z4, float u4, float v4, int c4) {
        if (!texOk || immediate == null || quads >= budget) return;
        if (((c1 >>> 24) | (c2 >>> 24) | (c3 >>> 24) | (c4 >>> 24)) == 0) return;
        TexQuad q = new TexQuad();
        put(q, 0, x1, y1, z1, u1, v1, c1);
        put(q, 1, x2, y2, z2, u2, v2, c2);
        put(q, 2, x3, y3, z3, u3, v3, c3);
        put(q, 3, x4, y4, z4, u4, v4, c4);
        q.top = Math.max(Math.max(q.p[1], q.p[6]), Math.max(q.p[11], q.p[16]));
        float mx = (q.p[0] + q.p[5] + q.p[10] + q.p[15]) * 0.25f, my = (q.p[1] + q.p[6] + q.p[11] + q.p[16]) * 0.25f;
        float mz = (q.p[2] + q.p[7] + q.p[12] + q.p[17]) * 0.25f;
        q.dist = mx * mx + my * my + mz * mz;
        TEX.computeIfAbsent(texture, k -> new ArrayList<>()).add(q);
        quads++;
    }

    private static void put(TexQuad q, int k, double x, double y, double z, float u, float v, int c) {
        q.p[k * 5] = (float) (x - cx);
        q.p[k * 5 + 1] = (float) (y - cy);
        q.p[k * 5 + 2] = (float) (z - cz);
        q.p[k * 5 + 3] = u;
        q.p[k * 5 + 4] = v;
        q.c[k] = c;
    }

    /**
     * A glowing line that always faces the camera: bright in the middle, soft edges.
     * hw = half width in blocks, alA / alB = alpha at the two ends.
     */
    public static void line(double ax, double ay, double az, double bx, double by, double bz,
                            double hw, int rgb, double alA, double alB) {
        double dx = bx - ax, dy = by - ay, dz = bz - az;
        double mx = (ax + bx) / 2 - cx, my = (ay + by) / 2 - cy, mz = (az + bz) / 2 - cz;
        double sx = dy * mz - dz * my, sy = dz * mx - dx * mz, sz = dx * my - dy * mx;
        double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-9) return;
        double k = hw / len;
        sx *= k; sy *= k; sz *= k;
        int cA = argb(rgb, alA), cB = argb(rgb, alB), eA = argb(rgb, 0), eB = argb(rgb, 0);
        quad(ax - sx, ay - sy, az - sz, eA, ax, ay, az, cA, bx, by, bz, cB, bx - sx, by - sy, bz - sz, eB);
        quad(ax, ay, az, cA, ax + sx, ay + sy, az + sz, eA, bx + sx, by + sy, bz + sz, eB, bx, by, bz, cB);
    }

    /** Axis aligned cube centred on (x, y, z). */
    public static void cube(double x, double y, double z, double h, int argb) {
        double x0 = x - h, x1 = x + h, y0 = y - h, y1 = y + h, z0 = z - h, z1 = z + h;
        quad(x0, y0, z0, argb, x1, y0, z0, argb, x1, y1, z0, argb, x0, y1, z0, argb);
        quad(x0, y0, z1, argb, x1, y0, z1, argb, x1, y1, z1, argb, x0, y1, z1, argb);
        quad(x0, y0, z0, argb, x0, y0, z1, argb, x0, y1, z1, argb, x0, y1, z0, argb);
        quad(x1, y0, z0, argb, x1, y0, z1, argb, x1, y1, z1, argb, x1, y1, z0, argb);
        quad(x0, y1, z0, argb, x1, y1, z0, argb, x1, y1, z1, argb, x0, y1, z1, argb);
        quad(x0, y0, z0, argb, x1, y0, z0, argb, x1, y0, z1, argb, x0, y0, z1, argb);
    }

    // ------------------------------------------------------------ colour helpers

    public static int argb(int rgb, double alpha) {
        int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int mix(int rgb1, int rgb2, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (((rgb1 >> 16) & 255) * (1 - t) + ((rgb2 >> 16) & 255) * t);
        int g = (int) (((rgb1 >> 8) & 255) * (1 - t) + ((rgb2 >> 8) & 255) * t);
        int b = (int) ((rgb1 & 255) * (1 - t) + (rgb2 & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    public static int hsv(double h, double s, double v) {
        h = (h - Math.floor(h)) * 6.0;
        int i = (int) Math.floor(h);
        double f = h - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        double r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
