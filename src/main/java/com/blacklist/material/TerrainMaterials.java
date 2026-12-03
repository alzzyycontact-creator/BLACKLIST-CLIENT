/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.gl.GlGpuBuffer
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.block.enums.CameraSubmersionType
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.material;

import com.blacklist.material.DropletRenderer;
import com.blacklist.material.RealisticWater;
import com.blacklist.material.SingleColorTerrain;
import com.blacklist.material.SnowGround;
import com.blacklist.material.SodiumTerrain;
import com.blacklist.material.TerrainVertexTags;
import com.blacklist.material.VolumetricWater;
import com.blacklist.material.WavingFoliage;
import com.blacklist.material.WetGround;
import com.blacklist.module.Module;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.OptionalInt;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.GlGpuBuffer;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;

public final class TerrainMaterials {
    private static final IdentityHashMap<RenderPipeline, RenderPipeline> u = new IdentityHashMap();
    private static final IdentityHashMap<RenderPipeline, RenderPipeline> X = new IdentityHashMap();
    private static final RenderPipeline j = TerrainMaterials.h("wet_reflection");
    private static final RenderPipeline g = TerrainMaterials.h("underwater");
    public static final int PARAMETER_BYTES = 1088;
    private static final SceneCapture s = new SceneCapture();
    private static GpuBuffer c;
    private static boolean l;
    private static boolean k;
    private static boolean a;
    private static boolean R;
    private static boolean H;
    private static boolean q;
    private static int b;
    private static Object G;
    private static WorldRenderState z;
    private static double S;
    private static double t;
    private static boolean A;
    private static boolean n;

    public static void initialize() {
        if (l) {
            return;
        }
        l = true;
        H = FabricLoader.getInstance().isModLoaded("sodium") || FabricLoader.getInstance().isModLoaded("iris");
        q = H && SodiumTerrain.supported();
        SingleColorTerrain.initialize();
        if (q) {
            BlacklistLog.info("TerrainMaterials", "Sodium {} detected; Wet Ground and Snow Ground draw through a variant of Sodium's chunk program, other terrain materials keep Sodium output", SodiumTerrain.version());
        } else if (H) {
            BlacklistLog.warn("TerrainMaterials", "Sodium/Iris detected; native terrain material hooks are unavailable, preserving renderer output and saved module choices", new Object[0]);
        }
        WorldRenderEvents.START_MAIN.register(worldTerrainRenderContext -> TerrainMaterials.h(worldTerrainRenderContext.worldState()));
        WorldRenderEvents.AFTER_ENTITIES.register(worldRenderContext -> TerrainMaterials.w());
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(worldRenderContext -> TerrainMaterials.Y());
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> {
            if (TerrainMaterials.isReady()) {
                try {
                    DropletRenderer.render();
                }
                catch (RuntimeException runtimeException) {
                    TerrainMaterials.R("volumetric-surface", runtimeException);
                }
            }
            TerrainMaterials.M();
        });
        ClientTickEvents.END_CLIENT_TICK.register(VolumetricWater::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((clientPlayNetworkHandler, minecraftClient) -> TerrainMaterials.reset());
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> TerrainMaterials.reset());
    }

    public static boolean isFailed() {
        return k || H;
    }

    public static boolean isReady() {
        return a && !TerrainMaterials.isFailed();
    }

    public static boolean groundFailed() {
        return k || H && (!q || SodiumTerrain.unhooked() || SodiumTerrain.failed());
    }

    public static boolean snowFailed() {
        return TerrainMaterials.groundFailed() || H && (SodiumTerrain.meshFailed() || SodiumTerrain.meshUnhooked());
    }

    static boolean snowTagsAvailable() {
        return !k && (!H || q && !SodiumTerrain.failed() && !SodiumTerrain.meshFailed());
    }

    private static boolean v() {
        return a && !TerrainMaterials.groundFailed();
    }

    private static boolean G() {
        return H ? !TerrainMaterials.groundFailed() && (TerrainMaterials.w(WetGround.getInstance()) || SnowGround.terrainActive()) : !k;
    }

    static boolean sodiumActive() {
        return q && c != null && TerrainMaterials.v() && (TerrainMaterials.w(WetGround.getInstance()) || SnowGround.terrainActive());
    }

    static int parameterHandle() {
        return ((GlGpuBuffer)TerrainMaterials.c).id;
    }

    private static boolean w(Module module) {
        return module != null && module.isRuntimeActive();
    }

    private static boolean d() {
        return TerrainMaterials.w(WavingFoliage.getInstance()) || TerrainMaterials.w(WetGround.getInstance()) || SnowGround.terrainActive() || TerrainMaterials.w(RealisticWater.getInstance());
    }

    public static void activated() {
        BlacklistLog.debug("TerrainMaterials", "Native terrain material activated; generations follow shader reloads", new Object[0]);
    }

    static void describeSnow(int n) {
        if (!H) {
            BlacklistLog.info("SnowGround", "Subdivided drift surfaces; cells per top={}, maximum relief={} blocks", n >= 2 ? 9 : 4, Float.valueOf(0.55f));
        } else if (q) {
            BlacklistLog.info("SnowGround", "Sodium {} chunk meshes carry snow tags; drift relief follows block corners without subdivision, maximum relief={} blocks", SodiumTerrain.version(), Float.valueOf(0.55f));
        } else {
            BlacklistLog.warn("SnowGround", "Sodium/Iris without a supported terrain hook; snow terrain keeps renderer output, snowfall still draws", new Object[0]);
        }
    }

    public static void refreshTags() {
        boolean bl;
        TerrainVertexTags.refresh();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl2 = bl = TerrainMaterials.w(WavingFoliage.getInstance()) || TerrainMaterials.w(RealisticWater.getInstance()) || SnowGround.terrainActive();
        if (minecraftClient == null || !bl && !A) {
            return;
        }
        A = bl;
        minecraftClient.execute(() -> {
            if (minecraftClient.world != null) {
                minecraftClient.worldRenderer.reload();
            }
        });
    }

    public static void releaseIfIdle() {
        if (!TerrainMaterials.d()) {
            TerrainMaterials.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void h(WorldRenderState worldRenderState) {
        z = worldRenderState;
        R = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (G != minecraftClient.world) {
            TerrainMaterials.close();
            G = minecraftClient.world;
            S = VisualClock.time();
            t = 0.0;
            TerrainVertexTags.refresh();
        }
        if (b != PostEffects.resourceGeneration) {
            TerrainMaterials.close();
            k = false;
            b = PostEffects.resourceGeneration;
            u.clear();
            X.clear();
            SodiumTerrain.clear();
            TerrainMaterials.refreshTags();
        }
        if (!(TerrainMaterials.d() && TerrainMaterials.G() && worldRenderState.cameraRenderState.pos != null && RenderFrameContext.captured())) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            if (c == null) {
                c = RenderSystem.getDevice().createBuffer(() -> "Blacklist terrain material parameters", 136, 1088L);
                if (q) {
                    ShaderManager.check(j);
                    BlacklistLog.info("TerrainMaterials", "Sodium Wet Ground and Snow Ground material parameters and wet reflection shader ready", new Object[0]);
                } else {
                    TerrainMaterials.b(RenderPipelines.SOLID_TERRAIN);
                    TerrainMaterials.b(RenderPipelines.CUTOUT_TERRAIN);
                    TerrainMaterials.b(RenderPipelines.TRANSLUCENT);
                    TerrainMaterials.replacement(RenderPipelines.SOLID_TERRAIN);
                    TerrainMaterials.replacement(RenderPipelines.CUTOUT_TERRAIN);
                    TerrainMaterials.replacement(RenderPipelines.TRANSLUCENT);
                    ShaderManager.check(j);
                    ShaderManager.check(g);
                    BlacklistLog.info("TerrainMaterials", "Terrain, water, foliage, wet reflection, snow and underwater shaders ready", new Object[0]);
                }
            }
            TerrainMaterials.C(worldRenderState);
            if (q) {
                SodiumTerrain.frame(TerrainVertexTags.snowTagging());
            }
            a = true;
        }
        catch (RuntimeException runtimeException) {
            TerrainMaterials.R(q ? "sodium-prepare" : "prepare", runtimeException);
        }
        finally {
            RenderProfiler.end("TerrainMaterials", l);
        }
    }

    public static RenderPipeline replacement(RenderPipeline renderPipeline2) {
        if (H) {
            return renderPipeline2;
        }
        RenderPipeline renderPipeline3 = SingleColorTerrain.replacement(renderPipeline2);
        if (renderPipeline3 != null) {
            return renderPipeline3;
        }
        if (k || !TerrainMaterials.d() || renderPipeline2 == RenderPipelines.TRANSLUCENT && !TerrainMaterials.w(RealisticWater.getInstance())) {
            return X.getOrDefault(renderPipeline2, renderPipeline2);
        }
        if (renderPipeline2 != RenderPipelines.SOLID_TERRAIN && renderPipeline2 != RenderPipelines.CUTOUT_TERRAIN && renderPipeline2 != RenderPipelines.TRANSLUCENT) {
            return renderPipeline2;
        }
        return u.computeIfAbsent(renderPipeline2, renderPipeline -> {
            boolean bl = renderPipeline == RenderPipelines.TRANSLUCENT;
            RenderPipeline.Builder builder = ShaderManager.copy(renderPipeline).withLocation(TerrainMaterials.V("pipeline/blacklist_material/" + renderPipeline.getLocation().getPath())).withVertexShader(TerrainMaterials.V("blacklist_material/terrain")).withFragmentShader(TerrainMaterials.V("blacklist_material/terrain")).withUniform("BlacklistMaterial", UniformType.field_60031);
            if (bl) {
                builder.withSampler("SceneColor").withSampler("SceneDepth");
            }
            if (bl) {
                builder.withShaderDefine("BLACKLIST_WATER");
            }
            RenderPipeline renderPipeline2 = builder.build();
            ShaderManager.check(renderPipeline2);
            return renderPipeline2;
        });
    }

    private static RenderPipeline b(RenderPipeline renderPipeline2) {
        return X.computeIfAbsent(renderPipeline2, renderPipeline -> {
            RenderPipeline.Builder builder = ShaderManager.copy(renderPipeline).withLocation(TerrainMaterials.V("pipeline/blacklist_material/decode/" + renderPipeline.getLocation().getPath())).withVertexShader(TerrainMaterials.V("blacklist_material/terrain_decode"));
            RenderPipeline renderPipeline2 = builder.build();
            ShaderManager.check(renderPipeline2);
            return renderPipeline2;
        });
    }

    public static void bind(RenderPass renderPass, RenderPipeline renderPipeline) {
        if (SingleColorTerrain.bind(renderPass, renderPipeline)) {
            return;
        }
        if (c == null || k || !u.containsValue(renderPipeline)) {
            return;
        }
        renderPass.setUniform("BlacklistMaterial", c.slice());
        if (renderPipeline.getShaderDefines().comp_3104().contains("BLACKLIST_WATER") && TerrainMaterials.s.I != null) {
            Gpu.bindTexture(renderPass, "SceneColor", TerrainMaterials.s.I, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            Gpu.bindTexture(renderPass, "SceneDepth", TerrainMaterials.s.S, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
        }
    }

    private static void C(WorldRenderState worldRenderState) {
        float f;
        WavingFoliage wavingFoliage = WavingFoliage.getInstance();
        RealisticWater realisticWater = RealisticWater.getInstance();
        WetGround wetGround = WetGround.getInstance();
        SnowGround snowGround = SnowGround.getInstance();
        boolean bl = SnowGround.terrainActive();
        boolean bl2 = TerrainMaterials.w(wavingFoliage);
        boolean bl3 = TerrainMaterials.w(realisticWater);
        boolean bl4 = TerrainMaterials.w(wetGround);
        double d = VisualClock.time();
        t += Math.clamp(d - S, 0.0, 0.1) * (bl2 ? (Double)wavingFoliage.speed.getValue() : 1.0);
        S = d;
        float f2 = Math.clamp(worldRenderState.weatherRenderState.intensity, 0.0f, 1.0f);
        float f3 = bl4 ? ((Double)wetGround.puddles.getValue()).floatValue() / 100.0f : 0.0f;
        float f4 = bl4 ? ((Double)wetGround.shine.getValue()).floatValue() / 100.0f : 0.0f;
        float f5 = f = bl4 ? ((Double)wetGround.wetness.getValue()).floatValue() / 100.0f : 0.0f;
        if (bl4 && ((Boolean)wetGround.wetterInRain.getValue()).booleanValue()) {
            f3 = Math.min(1.0f, f3 + f2 * 0.35f);
            f4 = Math.min(1.0f, f4 + f2 * 0.25f);
            f = Math.min(1.0f, f + f2 * 0.25f);
        }
        CameraRenderState cameraRenderState = worldRenderState.cameraRenderState;
        Matrix4f matrix4f = new Matrix4f(RenderFrameContext.projection()).mul(RenderFrameContext.view());
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrix4f).invert();
        float f6 = worldRenderState.skyRenderState.sunAngle;
        float f7 = -((float)Math.sin(f6));
        float f8 = (float)Math.cos(f6);
        float f9 = Math.clamp(f8 * 1.8f + 0.15f, 0.0f, 1.0f) * (1.0f - f2 * 0.9f);
        int n = worldRenderState.skyRenderState.skyColor;
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            ByteBuffer byteBuffer = memoryStack.malloc(1088);
            TerrainMaterials.e(byteBuffer, (float)t, bl2 ? ((Double)wavingFoliage.strength.getValue()).floatValue() : 0.0f, bl2 ? ((Double)wavingFoliage.gusts.getValue()).floatValue() / 100.0f : 0.0f, (float)d);
            TerrainMaterials.e(byteBuffer, bl3 ? ((Double)realisticWater.intensity.getValue()).floatValue() / 100.0f : 0.0f, bl3 ? ((Double)realisticWater.waves.getValue()).floatValue() / 100.0f : 0.0f, bl3 && (Boolean)realisticWater.reflections.getValue() != false ? 1.0f : 0.0f, bl3 ? 1.0f : 0.0f);
            TerrainMaterials.e(byteBuffer, bl3 && (Boolean)realisticWater.foam.getValue() != false ? 1.0f : 0.0f, bl3 && (Boolean)realisticWater.caustics.getValue() != false ? 1.0f : 0.0f, bl3 && (Boolean)realisticWater.underwater.getValue() != false ? 1.0f : 0.0f, 0.0f);
            TerrainMaterials.e(byteBuffer, f3, f4, bl4 && (Boolean)wetGround.raindrops.getValue() != false ? 1.0f + f2 : 0.0f, bl4 && wetGround.style.is("Flooded") ? 1.0f : 0.0f);
            TerrainMaterials.e(byteBuffer, bl4 ? 1.0f : 0.0f, bl4 && (Boolean)wetGround.reflections.getValue() != false ? 1.0f : 0.0f, R ? 1.0f : 0.0f, RenderFrameContext.fogType() == CameraSubmersionType.field_27886 ? 1.0f : 0.0f);
            TerrainMaterials.e(byteBuffer, f7, f8, 0.0f, f9);
            TerrainMaterials.e(byteBuffer, (float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, f2);
            TerrainMaterials.e(byteBuffer, (float)(cameraRenderState.pos.x % 8192.0), (float)cameraRenderState.pos.y, (float)(cameraRenderState.pos.z % 8192.0), f);
            TerrainMaterials.e(byteBuffer, bl ? ((Double)snowGround.coverage.getValue()).floatValue() / 100.0f : 0.0f, bl ? ((Double)snowGround.depth.getValue()).floatValue() / 100.0f : 0.0f, bl ? ((Double)snowGround.sparkle.getValue()).floatValue() / 100.0f : 0.0f, bl ? (float)snowGround.detail() : 0.0f);
            matrix4f.get(byteBuffer);
            byteBuffer.position(byteBuffer.position() + 64);
            matrix4f2.get(byteBuffer);
            byteBuffer.position(byteBuffer.position() + 64);
            if (snowGround != null) {
                snowGround.writeTrail(byteBuffer, cameraRenderState.pos, d, bl);
            } else {
                for (int i = 0; i < 100; ++i) {
                    byteBuffer.putLong(0L);
                }
            }
            TerrainMaterials.e(byteBuffer, (float)cameraRenderState.pos.x, (float)cameraRenderState.pos.y, (float)cameraRenderState.pos.z, 0.0f);
            byteBuffer.flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(c.slice(), byteBuffer);
        }
    }

    private static void Y() {
        if (!TerrainMaterials.isReady() || !TerrainMaterials.w(RealisticWater.getInstance())) {
            return;
        }
        try {
            s.J(MinecraftClient.getInstance().getFramebuffer());
            R = true;
            TerrainMaterials.C(z);
        }
        catch (RuntimeException runtimeException) {
            TerrainMaterials.R("capture-water-scene", runtimeException);
        }
    }

    private static void w() {
        WetGround wetGround = WetGround.getInstance();
        if (!(TerrainMaterials.v() && TerrainMaterials.w(wetGround) && ((Boolean)wetGround.reflections.getValue()).booleanValue())) {
            return;
        }
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            s.J(framebuffer);
            R = true;
            TerrainMaterials.C(z);
            TerrainMaterials.P(j, framebuffer);
        }
        catch (RuntimeException runtimeException) {
            TerrainMaterials.R("wet-reflection", runtimeException);
        }
    }

    private static void M() {
        RealisticWater realisticWater = RealisticWater.getInstance();
        if (!(TerrainMaterials.isReady() && TerrainMaterials.w(realisticWater) && ((Boolean)realisticWater.underwater.getValue()).booleanValue() && RenderFrameContext.fogType() == CameraSubmersionType.field_27886)) {
            return;
        }
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            s.J(framebuffer);
            R = true;
            TerrainMaterials.C(z);
            TerrainMaterials.P(g, framebuffer);
        }
        catch (RuntimeException runtimeException) {
            TerrainMaterials.R("underwater", runtimeException);
        }
    }

    private static void P(RenderPipeline renderPipeline, Framebuffer framebuffer) {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist " + String.valueOf(renderPipeline.getLocation()), framebuffer.getColorAttachmentView(), OptionalInt.empty());){
            Gpu.setPipeline(renderPass, renderPipeline);
            renderPass.setUniform("BlacklistMaterial", c.slice());
            Gpu.bindTexture(renderPass, "SceneColor", TerrainMaterials.s.I, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            Gpu.bindTexture(renderPass, "SceneDepth", TerrainMaterials.s.S, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
            renderPass.draw(0, 3);
        }
    }

    static GpuBuffer parameters() {
        return c;
    }

    static GpuTextureView sceneColor() {
        return TerrainMaterials.s.I;
    }

    static GpuTextureView sceneDepth() {
        return TerrainMaterials.s.S;
    }

    static WorldRenderState renderState() {
        return z;
    }

    static void captureScene() {
        s.J(MinecraftClient.getInstance().getFramebuffer());
        R = true;
        TerrainMaterials.C(z);
    }

    private static RenderPipeline h(String string) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(TerrainMaterials.V("pipeline/blacklist_material/" + string)).withVertexShader(TerrainMaterials.V("post/fullscreen")).withFragmentShader(TerrainMaterials.V("blacklist_material/" + string)).withUniform("BlacklistMaterial", UniformType.field_60031).withSampler("SceneColor").withSampler("SceneDepth").withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    private static void e(ByteBuffer byteBuffer, float f, float f2, float f3, float f4) {
        byteBuffer.putFloat(f).putFloat(f2).putFloat(f3).putFloat(f4);
    }

    private static Identifier V(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    private static void R(String string, RuntimeException runtimeException) {
        k = true;
        TerrainMaterials.close();
        TerrainMaterials.refreshTags();
        BlacklistLog.error("TerrainMaterials", "stage=" + string + "; restored vanilla terrain; retry after resource reload", runtimeException);
    }

    public static void close() {
        R = false;
        a = false;
        if (c != null) {
            c.close();
            c = null;
        }
        s.h();
        DropletRenderer.close();
    }

    public static void reset() {
        VolumetricWater.clear();
        TerrainMaterials.close();
        z = null;
        G = null;
        t = 0.0;
        S = VisualClock.time();
    }

    private TerrainMaterials() {
    }

    static {
        b = -1;
    }

    private static final class SceneCapture {
        private GpuTexture s;
        private GpuTexture F;
        private GpuTextureView I;
        private GpuTextureView S;

        private SceneCapture() {
        }

        private void J(Framebuffer framebuffer) {
            GpuDevice gpuDevice;
            if (framebuffer.getDepthAttachment() == null) {
                throw new IllegalStateException("Terrain target has no depth texture");
            }
            if (this.s == null || this.s.getWidth(0) != framebuffer.textureWidth || this.s.getHeight(0) != framebuffer.textureHeight || this.s.getFormat() != framebuffer.getColorAttachment().getFormat() || this.F.getFormat() != framebuffer.getDepthAttachment().getFormat()) {
                this.h();
                gpuDevice = RenderSystem.getDevice();
                int n = 5;
                this.s = gpuDevice.createTexture("Blacklist material scene", n, framebuffer.getColorAttachment().getFormat(), framebuffer.textureWidth, framebuffer.textureHeight, 1, 1);
                this.F = gpuDevice.createTexture("Blacklist material depth", n, framebuffer.getDepthAttachment().getFormat(), framebuffer.textureWidth, framebuffer.textureHeight, 1, 1);
                this.I = gpuDevice.createTextureView(this.s);
                this.S = gpuDevice.createTextureView(this.F);
            }
            gpuDevice = RenderSystem.getDevice().createCommandEncoder();
            gpuDevice.copyTextureToTexture(framebuffer.getColorAttachment(), this.s, 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
            gpuDevice.copyTextureToTexture(framebuffer.getDepthAttachment(), this.F, 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        }

        private void h() {
            if (this.I != null) {
                this.I.close();
                this.I = null;
            }
            if (this.S != null) {
                this.S.close();
                this.S = null;
            }
            if (this.s != null) {
                this.s.close();
                this.s = null;
            }
            if (this.F != null) {
                this.F.close();
                this.F = null;
            }
        }
    }
}

