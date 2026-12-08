/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BitcoinRenderer
 *  com.blacklist.render.BitcoinRenderer$Coin
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  com.blacklist.render.emote.CryptoMine
 *  com.blacklist.render.emote.CryptoMine$Chip
 *  com.blacklist.render.emote.PropMesh
 *  com.blacklist.render.emote.PropMesh$Data
 *  com.blacklist.render.emote.PropMesh$Part
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.r0;
import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.emote.CryptoMine;
import com.blacklist.render.emote.PropMesh;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.client.world.ClientWorld;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class g9 {
    private static final String X = "models/emotes/";
    private static final float B = 0.86f;
    private static final float o = 2.25f;
    private static final float L = 0.05f;
    private static final float U = 0.66f;
    private static final int b = 9;
    private static final RenderPipeline d = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(g9.E("emote_prop")).withFragmentShader(g9.E("particle/sprite")).withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(true).build();
    private static final Map<String, g> j = new HashMap<String, g>();
    private static final Map<String, RenderLayer> n = new HashMap<String, RenderLayer>();
    private static z z;
    private static String currentSmokeProp = "";

    private static Identifier E(String string) {
        return Identifier.of("blacklist-client", string);
    }

    private g9() {
    }

    public static void clear() {
        z = null;
    }

    private static g P(String string2) {
        g cached = j.get(string2);
        if (cached != null && cached.m == (long)PostEffects.resourceGeneration) return cached;
        ResourceManager resources = MinecraftClient.getInstance().getResourceManager();
        if (com.blacklist.render.emote.SceneProps.NAMES.contains(string2)) {
            Identifier texture = g9.E("textures/gui/emotes/scene-white.png");
            ShaderManager.check(d);
            RenderLayer layer = n.computeIfAbsent(string2, name -> RenderLayer.of("blacklist_emote_scene_" + name, RenderSetup.builder(d).texture("Sampler0", texture).build()));
            g result = new g(com.blacklist.render.emote.SceneProps.build(string2), layer, PostEffects.resourceGeneration);
            j.put(string2, result);
            return result;
        }
        Identifier texture = g9.E(X + string2 + "/albedo.png");
        try (InputStream input = resources.getResourceOrThrow(g9.E(X + string2 + "/mesh.bin")).getInputStream()) {
            resources.getResourceOrThrow(texture);
            PropMesh.Data data = PropMesh.load(input);
            if (data.parts().size() != 2) throw new IOException("Prop needs a body and a wheel part");
            ShaderManager.check(d);
            RenderLayer layer = n.computeIfAbsent(string2, name -> RenderLayer.of("blacklist_emote_prop_" + name, RenderSetup.builder(d).texture("Sampler0", texture).build()));
            g result = new g(data, layer, PostEffects.resourceGeneration);
            j.put(string2, result);
            BlacklistLog.info("Emotes", "Prop {} ready: {} triangles, resource generation {}", string2, data.triangles(), result.m);
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Emote prop " + string2 + " failed to load; reload resources to retry", e);
        }
    }

    static void T(r0.e e2) {
        float f2 = 0.0f;
        float f3;
        z = null;
        if (e2 == null) {
            return;
        }
        float f4 = e2.d()[6] * e2.t() * e2.F();
        float f5 = Math.min(1.0f, e2.M() / 9.0f);
        float f6 = f3 = e2.a() ? Math.min(1.0f, e2.N() / 4.0f) : f5;
        float f7 = e2.a() ? (1.0f - f3) * 0.45f : (f2 = f5 < 1.0f ? (1.0f - f5) * (1.0f - f5) * 0.55f : 0.0f);
        if (f4 < 0.001f && f2 <= 0.0f) {
            return;
        }
        g g10 = g9.P(e2.e());
        currentSmokeProp = e2.e();
        float[] fArray = e2.d();
        Quaternionf quaternionf = new Quaternionf().rotationY((float)Math.toRadians(180.0f - e2.G()));
        Quaternionf quaternionf2 = new Quaternionf((Quaternionfc)quaternionf).rotateY(fArray[4]);
        Quaternionf quaternionf3 = new Quaternionf((Quaternionfc)quaternionf2).rotateZ(fArray[5]).rotateX(fArray[3]);
        boolean bl = "crypto_rock".equals(e2.e());
        float f8 = bl ? e2.F() : f4;
        Vector3f vector3f = quaternionf.transform(new Vector3f(fArray[0] * f8, 0.0f, fArray[2] * f8));
        Vec3d vec3d = e2.s().add(vector3f.x, vector3f.y, vector3f.z);
        Vector3f vector3f2 = quaternionf2.transform(new Vector3f(0.0f, fArray[1] * f4, 0.0f));
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        int n2 = 15;
        if (clientWorld != null) {
            BlockPos blockPos = BlockPos.ofFloored(vec3d.x, vec3d.y + 1.2, vec3d.z);
            n2 = clientWorld.getBaseLightLevel(blockPos, clientWorld.getAmbientDarkness());
        }
        g9.b(g10, n2);
        z = new z(g10, vec3d, quaternionf2, quaternionf3, vec3d.add(vector3f2.x, vector3f2.y, vector3f2.z), f4, Math.clamp(0.42f - fArray[1] * 0.9f, 0.0f, 0.5f) * Math.min(1.0f, f4), 0.55f + 1.9f * f3, f2, bl ? e2.M() + e2.N() : -1.0f, bl && BitcoinRenderer.tryPrepare((String)"Emotes"), Math.round(170.0f * g9.G(n2)));
    }

    /** Draw the same packaged vehicle/rock model in the menu's player picture. */
    public static void renderMenu(String name, net.minecraft.client.util.math.MatrixStack matrices,
                                  net.minecraft.client.render.VertexConsumerProvider.Immediate immediate, float[] sample) {
        g model = P(name);
        matrices.push();
        try {
            // Player model coordinates place feet at +1.5; prop meshes have ground at y=0.
            int prop = com.blacklist.render.emote.EmoteAnimation.Part.PROP.ordinal() * 10;
            float x = Float.isNaN(sample[prop]) ? 0 : sample[prop];
            float y = Float.isNaN(sample[prop + 1]) ? 0 : sample[prop + 1];
            float z = Float.isNaN(sample[prop + 2]) ? 0 : sample[prop + 2];
            float pitch = Float.isNaN(sample[prop + 3]) ? 0 : sample[prop + 3];
            float yaw = Float.isNaN(sample[prop + 4]) ? 0 : sample[prop + 4];
            float roll = Float.isNaN(sample[prop + 5]) ? 0 : sample[prop + 5];
            float size = Float.isNaN(sample[prop + 7]) ? 1 : Math.max(0, sample[prop + 7]);
            // World playback scales both the placement offset and mesh by the prop size.
            // The large car gets a menu-specific reduction so the avatar remains legible.
            if ("maybach".equals(name)) { x *= .55f; z *= .55f; size *= .72f; }
            matrices.translate(x * size, 1.5 - y * size, z * size);
            matrices.scale(size, -size, size);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation(yaw));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(roll));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotation(pitch));
            var consumer = immediate.getBuffer(model.w);
            var transform = matrices.peek().getPositionMatrix();
            for (PropMesh.Part part : model.b.parts()) {
                float[] vertices = part.vertices();
                int[] colors = part.colors();
                for (int i = 0; i < colors.length; i++) {
                    int vertex = i - i % 3 + (2 - i % 3); // the Y reflection reverses face winding
                    int k = vertex * 5;
                    consumer.vertex(transform, vertices[k], vertices[k + 1], vertices[k + 2])
                            .texture(vertices[k + 3], vertices[k + 4]).color(colors[vertex]);
                }
            }
            immediate.draw();
        } finally { matrices.pop(); }
    }

    private static float G(int n2) {
        return 0.22f + 0.78f * (float)Math.pow((double)n2 / 15.0, 1.3);
    }

    private static void b(g g10, int n2) {
        if (g10.E == n2) {
            return;
        }
        float f2 = g9.G(n2);
        for (int i2 = 0; i2 < g10.R.length; ++i2) {
            int[] nArray = ((PropMesh.Part)g10.b.parts().get(i2)).colors();
            int[] nArray2 = g10.R[i2];
            for (int i3 = 0; i3 < nArray.length; ++i3) {
                int color = nArray[i3];
                int red = Math.round((color >> 16 & 255) * f2);
                int green = Math.round((color >> 8 & 255) * f2);
                int blue = Math.round((color & 255) * f2);
                nArray2[i3] = 0xFF000000 | red << 16 | green << 8 | blue;
            }
        }
        g10.E = n2;
    }

    public static void render(Render3D render3D, boolean bl) {
        z z2 = z;
        if (z2 == null || bl) {
            return;
        }
        if (z2.v > 0.0f) {
            render3D.softRing(z2.b.x, z2.b.y + 0.02, z2.b.z, 1.1 * (double)z2.X, 0.5 + 0.4 * (double)z2.X, ColorUtil.alpha((int)-1446155, (double)z2.v));
            render3D.softRing(z2.b.x, z2.b.y + 0.03, z2.b.z, 0.6 * (double)z2.X, 0.35, ColorUtil.alpha((int)-1, (double)((double)z2.v * 0.7)));
        }
        if (z2.Z < 0.001f) {
            return;
        }
        // The old rectangular ground quad was conspicuous around animated props.
        // Leave the natural world shadow unobstructed rather than drawing a square.

        com.blacklist.loader.WorldSmoke.propRendered(z2.l == null ? "" : currentSmokeProp);
        List list = z2.l.b.parts();
        render3D.texturedModel(z2.l.w, z2.y, (Quaternionfc)z2.h, z2.Z, ((PropMesh.Part)list.get(0)).vertices(), z2.l.R[0]);
        render3D.texturedModel(z2.l.w, z2.b, (Quaternionfc)z2.p, z2.Z, ((PropMesh.Part)list.get(1)).vertices(), z2.l.R[1]);
        RenderProfiler.add((String)"Emote prop triangles", (long)z2.l.b.triangles());
        if (z2.u >= 0.0f) {
            g9.P(render3D, z2);
        }
    }

    private static void P(Render3D render3D, z z2) {
        Quaternionf quaternionf;
        float f2 = CryptoMine.sinceHit((float)z2.u);
        if (f2 >= 0.0f && f2 < 3.0f) {
            Vec3d vec3d = g9.L(z2, -0.3672f, 0.37802f, 0.43596f);
            float f3 = f2 / 3.0f;
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, (double)(0.34f * z2.Z * (1.0f - f3 * f3)), (double)(f2 * 0.7f), ColorUtil.alpha((int)-11654, (double)(1.0f - f3)));
        }
        if (f2 >= 0.0f && f2 < 6.0f) {
            float f4 = f2 / 6.0f;
            render3D.softRing(z2.b.x, z2.b.y + 0.02, z2.b.z, (double)((0.72f + 0.5f * f4) * z2.Z), (double)0.3f, ColorUtil.alpha((int)-4607064, (double)(0.28f * (1.0f - f4))));
        }
        int n2 = z2.W;
        int[] nArray = new int[CryptoMine.CHIP_MESH.length / 5];
        Arrays.fill(nArray, 0xFF000000 | n2 << 16 | n2 << 8 | n2);
        for (CryptoMine.Chip chip : CryptoMine.chips((float)z2.u)) {
            if (chip.scale() <= 0.0f) continue;
            quaternionf = new Quaternionf((Quaternionfc)z2.p).rotateXYZ(chip.spin(), chip.spin() * 0.7f, chip.spin() * 1.3f);
            render3D.texturedModel(z2.l.w, g9.L(z2, chip.x(), chip.y(), chip.z()), (Quaternionfc)quaternionf, chip.scale() * z2.Z, CryptoMine.CHIP_MESH, nArray);
        }
        if (z2.O) {
            for (CryptoMine.Coin chip : CryptoMine.coins((float)z2.u)) {
                if (chip.scale() <= 0.0f) continue;
                quaternionf = new Quaternionf((Quaternionfc)z2.p).rotateY(chip.yaw()).rotateX(chip.pitch());
                BitcoinRenderer.render((Render3D)render3D, (BitcoinRenderer.Coin)((BitcoinRenderer.Coin)BitcoinRenderer.COINS.get(chip.kind())), (Vec3d)g9.L(z2, chip.x(), chip.y(), chip.z()), (Quaternionfc)quaternionf, (float)(chip.scale() * z2.Z));
            }
        }
    }

    private static Vec3d L(z z2, float f2, float f3, float f4) {
        Vector3f vector3f = z2.p.transform(new Vector3f(f2, f3, f4).mul(z2.Z));
        return z2.b.add(vector3f.x, vector3f.y, vector3f.z);
    }

    private static void i(Render3D render3D, z z2) {
        boolean bl = z2.u >= 0.0f;
        float f2 = 0.32f * z2.Z;
        float f3 = (bl ? 0.66f : 0.86f) * z2.Z;
        float f4 = (bl ? 0.66f : 2.25f) * z2.Z;
        float f5 = bl ? 0.0f : 0.05f * z2.Z;
        int n2 = ColorUtil.alpha((int)-16777216, (double)z2.o);
        int n3 = 0;
        float[][] fArrayArray = new float[][]{{-f3, f5 - f4}, {f3, f5 - f4}, {f3, f5 + f4}, {-f3, f5 + f4}};
        float[][] fArrayArray2 = new float[][]{{-f3 - f2, f5 - f4 - f2}, {f3 + f2, f5 - f4 - f2}, {f3 + f2, f5 + f4 + f2}, {-f3 - f2, f5 + f4 + f2}};
        g9.Z(render3D, z2, fArrayArray[3], n2, fArrayArray[2], n2, fArrayArray[1], n2, fArrayArray[0], n2);
        for (int i2 = 0; i2 < 4; ++i2) {
            int n4 = (i2 + 1) % 4;
            g9.Z(render3D, z2, fArrayArray2[i2], n3, fArrayArray2[n4], n3, fArrayArray[n4], n2, fArrayArray[i2], n2);
        }
    }

    private static void Z(Render3D render3D, z z2, float[] fArray, int n2, float[] fArray2, int n3, float[] fArray3, int n4, float[] fArray4, int n5) {
        g9.h(render3D, z2, fArray, n2);
        g9.h(render3D, z2, fArray2, n3);
        g9.h(render3D, z2, fArray3, n4);
        g9.h(render3D, z2, fArray4, n5);
    }

    private static void h(Render3D render3D, z z2, float[] fArray, int n2) {
        Vector3f vector3f = z2.p.transform(new Vector3f(fArray[0], 0.0f, fArray[1]));
        render3D.vertex(z2.b.x + (double)vector3f.x, z2.b.y + 0.015, z2.b.z + (double)vector3f.z, n2);
    }

    private static final class z {
        private final g l;
        private final Vec3d b;
        private final Quaternionf p;
        private final Quaternionf h;
        private final Vec3d y;
        private final float Z;
        private final float o;
        private final float X;
        private final float v;
        private final float u;
        private final boolean O;
        private final int W;

        private z(g g10, Vec3d vec3d, Quaternionf quaternionf, Quaternionf quaternionf2, Vec3d vec3d2, float f2, float f3, float f4, float f5, float f6, boolean bl, int n2) {
            this.l = g10;
            this.b = vec3d;
            this.p = quaternionf;
            this.h = quaternionf2;
            this.y = vec3d2;
            this.Z = f2;
            this.o = f3;
            this.X = f4;
            this.v = f5;
            this.u = f6;
            this.O = bl;
            this.W = n2;
        }




        public g h() {
            return this.l;
        }

        public Vec3d P() {
            return this.b;
        }

        public Quaternionf L() {
            return this.p;
        }

        public Quaternionf s() {
            return this.h;
        }

        public Vec3d V() {
            return this.y;
        }

        public float t() {
            return this.Z;
        }

        public float m() {
            return this.o;
        }

        public float A() {
            return this.X;
        }

        public float v() {
            return this.v;
        }

        public float K() {
            return this.u;
        }

        public boolean N() {
            return this.O;
        }

        public int y() {
            return this.W;
        }
    }

    private static final class g {
        final PropMesh.Data b;
        final RenderLayer w;
        final long m;
        final int[][] R;
        int E = -1;

        g(PropMesh.Data data, RenderLayer renderLayer, long l5) {
            this.b = data;
            this.w = renderLayer;
            this.m = l5;
            this.R = new int[data.parts().size()][];
            for (int i2 = 0; i2 < this.R.length; ++i2) {
                this.R[i2] = new int[((PropMesh.Part)data.parts().get(i2)).colors().length];
            }
        }
    }
}

