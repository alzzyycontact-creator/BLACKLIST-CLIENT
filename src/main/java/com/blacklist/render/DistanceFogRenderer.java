/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.fabric.api.event.Event
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.block.enums.CameraSubmersionType
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.DistanceFog;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SceneResources;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;

public final class DistanceFogRenderer {
    private static final Identifier i = Identifier.of((String)"blacklist-client", (String)"distance_fog");
    private static final RenderPipeline R = DistanceFogRenderer.p("distance_fog", false);
    private static final RenderPipeline f = DistanceFogRenderer.p("distance_fog_layer", true);
    static final int UNIFORM_BYTES = 128;
    private static final Matrix4f l = new Matrix4f();
    private static boolean F;
    private static boolean z;
    private static boolean g;
    private static boolean a;
    private static boolean K;
    private static final GpuBuffer[] T;
    private static GpuTexture S;
    private static GpuTextureView c;
    private static boolean s;
    private static int n;
    private static String k;
    private static String v;

    private static RenderPipeline p(String string, boolean bl) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Identifier.of((String)"blacklist-client", (String)string)).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"post/distance_fog")).withSampler("Depth").withSampler("OpaqueDepth").withUniform("DistanceFog", UniformType.UNIFORM_BUFFER).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withBlend(BlendFunction.TRANSLUCENT).withColorWrite(true, bl).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    public static void init() {
        WorldRenderEvents.START_MAIN.register(worldTerrainRenderContext -> {
            s = false;
        });
        WorldRenderEvents.BEFORE_TRANSLUCENT.addPhaseOrdering(i, Event.DEFAULT_PHASE);
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(i, DistanceFogRenderer::G);
        WorldRenderEvents.END_MAIN.addPhaseOrdering(i, Event.DEFAULT_PHASE);
        WorldRenderEvents.END_MAIN.register(i, DistanceFogRenderer::q);
    }

    public static void projection(Matrix4f matrix4f) {
        l.set((Matrix4fc)matrix4f);
        F = true;
    }

    public static boolean worldProjection(Matrix4f matrix4f) {
        if (F) {
            matrix4f.set((Matrix4fc)l);
        }
        return F;
    }

    private static void G(WorldRenderContext worldRenderContext) {
        s = false;
        if (K || StreamProofRuntime.hidingWorldEffects()) {
            return;
        }
        s = DistanceFogRenderer.i(worldRenderContext, Pass.BEHIND_TRANSLUCENT);
    }

    private static void q(WorldRenderContext worldRenderContext) {
        Pass pass = s && c != null ? Pass.TRANSLUCENT_SURFACES : Pass.WHOLE_SCENE;
        s = false;
        if (!DistanceFogRenderer.i(worldRenderContext, pass)) {
            return;
        }
        String string = pass == Pass.TRANSLUCENT_SURFACES ? "before translucent terrain, then translucent surfaces by their own depth" : "once from the final depth (" + (StreamProofRuntime.hidingWorldEffects() ? "Stream Proof Hide Everything" : (K ? "opaque depth copy failed" : "no draw before translucent terrain")) + ")";
        if (!string.equals(v)) {
            v = string;
            BlacklistLog.info("Fog", "Composed {}", string);
        }
        if (Boolean.getBoolean("blacklist.smoke.world") && pass == Pass.TRANSLUCENT_SURFACES) {
            com.blacklist.loader.WorldSmoke.fogComposed();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean i(WorldRenderContext worldRenderContext, Pass pass) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        DistanceFog distanceFog = DistanceFog.getInstance();
        if (minecraftClient.world == null || distanceFog == null || !distanceFog.activeHere()) {
            k = null;
            return false;
        }
        CameraRenderState cameraRenderState = worldRenderContext.worldState().cameraRenderState;
        if (cameraRenderState == null || cameraRenderState.pos == null || !RenderFrameContext.captured()) {
            DistanceFogRenderer.m("camera state not extracted");
            return false;
        }
        if (!DistanceFogRenderer.atmospheric(RenderFrameContext.fogType())) {
            DistanceFogRenderer.m("camera in " + String.valueOf(RenderFrameContext.fogType()) + " fog");
            return false;
        }
        if (DistanceFogRenderer.Y()) {
            DistanceFogRenderer.m("shader pack active");
            return false;
        }
        float f = distanceFog.exposure(minecraftClient.getRenderTickCounter().getTickProgress(false));
        if (f <= 0.001f) {
            DistanceFogRenderer.m("faded underground");
            return false;
        }
        if (k != null) {
            BlacklistLog.debug("Fog", "Resumed after {}", k);
            k = null;
        }
        if (n != PostEffects.resourceGeneration) {
            DistanceFogRenderer.close();
            K = false;
            z = false;
            n = PostEffects.resourceGeneration;
        }
        if (z) {
            return false;
        }
        long l = RenderProfiler.begin();
        Object object = "resources";
        try {
            ByteBuffer byteBuffer;
            GpuBuffer gpuBuffer;
            if (T[0] == null) {
                ShaderManager.check(R);
                ShaderManager.check(DistanceFogRenderer.f);
                BlacklistLog.info("Fog", "Fog shader loaded; composed before translucent terrain and over translucent surfaces", new Object[0]);
            }
            if ((gpuBuffer = T[pass.slot]) == null) {
                gpuBuffer = DistanceFogRenderer.T[pass.slot] = RenderSystem.getDevice().createBuffer(() -> "Blacklist distance fog parameters", 136, 128L);
            }
            Framebuffer framebuffer = minecraftClient.getFramebuffer();
            if (pass == Pass.BEHIND_TRANSLUCENT) {
                object = "opaque depth copy";
                if (!DistanceFogRenderer.H(framebuffer)) {
                    boolean bl = false;
                    return bl;
                }
            }
            object = "parameters";
            if (!F && !a) {
                a = true;
                BlacklistLog.warn("Fog", "World projection was not captured; using the unbobbed camera projection", new Object[0]);
            }
            Matrix4f matrix4f = new Matrix4f((Matrix4fc)(F ? DistanceFogRenderer.l : RenderFrameContext.projection())).mul(RenderFrameContext.view()).invert();
            WorldRenderState worldRenderState = worldRenderContext.worldState();
            float f2 = worldRenderState.skyRenderState.sunAngle;
            float f3 = -((float)Math.sin(f2));
            float f4 = (float)Math.cos(f2);
            float f5 = Math.clamp(worldRenderState.weatherRenderState.intensity, 0.0f, 1.0f);
            float f6 = DistanceFogRenderer.smooth(-0.08f, 0.14f, f4) * (1.0f - f5 * 0.85f);
            Vector4fc vector4fc = RenderFrameContext.fogColor();
            float[] fArray = DistanceFogRenderer.tint(distanceFog, new Vector4f(vector4fc.x(), vector4fc.y(), vector4fc.z(), vector4fc.w()));
            float f7 = minecraftClient.world.getSeaLevel();
            float f8 = (float)Math.sin(Math.toRadians((Double)distanceFog.skyHeight.getValue()));
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                byteBuffer = memoryStack.malloc(128);
                matrix4f.get(byteBuffer);
                byteBuffer.position(64);
                byteBuffer.putFloat((float)cameraRenderState.pos.y - f7).putFloat(1.0f / ((Double)distanceFog.height.getValue()).floatValue()).putFloat(0.0f).putFloat(pass.mode);
                byteBuffer.putFloat(((Double)distanceFog.start.getValue()).floatValue()).putFloat(distanceFog.endDistance()).putFloat(1.0f * f).putFloat(f8);
                byteBuffer.putFloat(fArray[0]).putFloat(fArray[1]).putFloat(fArray[2]).putFloat(((Double)distanceFog.sunGlow.getValue()).floatValue());
                byteBuffer.putFloat(f3).putFloat(f4).putFloat(0.0f).putFloat(f6);
                byteBuffer.flip();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), byteBuffer);
            }
            object = "compose " + pass.label;
            Framebuffer fogTarget = StreamProofRuntime.worldTarget(framebuffer);
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist distance fog", fogTarget.getColorAttachmentView(), OptionalInt.empty());
            try {
                Gpu.setPipeline((RenderPass)renderPass, fogTarget == framebuffer ? R : DistanceFogRenderer.f);
                renderPass.setUniform("DistanceFog", gpuBuffer.slice());
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                Gpu.bindTexture((RenderPass)renderPass, "Depth", framebuffer.getDepthAttachmentView(), gpuSampler);
                Gpu.bindTexture((RenderPass)renderPass, "OpaqueDepth", pass == Pass.TRANSLUCENT_SURFACES ? c : framebuffer.getDepthAttachmentView(), gpuSampler);
                renderPass.draw(0, 3);
            }
            finally {
                if (renderPass != null) {
                    renderPass.close();
                }
            }
            SceneResources.colorChanged();
            RenderProfiler.add("Distance fog passes", 1L);
            boolean bl = true;
            return bl;
        }
        catch (RuntimeException runtimeException) {
            z = true;
            try {
                DistanceFogRenderer.close();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Fog", "DistanceFogRenderer stage=" + (String)object + "; fog disabled until resource reload", runtimeException);
            boolean bl = false;
            return bl;
        }
        finally {
            RenderProfiler.end("Distance fog", l);
        }
    }

    private static boolean H(Framebuffer framebuffer) {
        try {
            GpuTexture gpuTexture = framebuffer.getDepthAttachment();
            if (gpuTexture == null) {
                return false;
            }
            if (S == null || S.getWidth(0) != gpuTexture.getWidth(0) || S.getHeight(0) != gpuTexture.getHeight(0) || S.getFormat() != gpuTexture.getFormat()) {
                DistanceFogRenderer.i();
                S = RenderSystem.getDevice().createTexture("Blacklist fog depth before translucent terrain", 13, gpuTexture.getFormat(), gpuTexture.getWidth(0), gpuTexture.getHeight(0), 1, 1);
                c = RenderSystem.getDevice().createTextureView(S);
                BlacklistLog.debug("Fog", "Opaque depth copy allocated {}x{}", gpuTexture.getWidth(0), gpuTexture.getHeight(0));
            }
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(gpuTexture, S, 0, 0, 0, 0, 0, gpuTexture.getWidth(0), gpuTexture.getHeight(0));
            return true;
        }
        catch (RuntimeException runtimeException) {
            K = true;
            try {
                DistanceFogRenderer.i();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Fog", "Depth copy before translucent terrain failed; fog is composed once from the final depth until resource reload", runtimeException);
            return false;
        }
    }

    private static void i() {
        GpuTextureView gpuTextureView = c;
        GpuTexture gpuTexture = S;
        c = null;
        S = null;
        try {
            if (gpuTextureView != null) {
                gpuTextureView.close();
            }
        }
        finally {
            if (gpuTexture != null) {
                gpuTexture.close();
            }
        }
    }

    static boolean atmospheric(CameraSubmersionType cameraSubmersionType) {
        return cameraSubmersionType == CameraSubmersionType.NONE || cameraSubmersionType == CameraSubmersionType.ATMOSPHERIC;
    }

    private static void m(String string) {
        if (string.equals(k)) {
            return;
        }
        k = string;
        BlacklistLog.debug("Fog", "Pass skipped: {}", string);
    }

    static float[] tint(DistanceFog distanceFog, Vector4f vector4f) {
        Integer n;
        if (distanceFog.colorMode.is("Custom") || vector4f == null) {
            int n2 = distanceFog.colorMode.is("Custom") ? (Integer)distanceFog.color.getValue() : -4601895;
            return new float[]{(float)(n2 >> 16 & 0xFF) / 255.0f, (float)(n2 >> 8 & 0xFF) / 255.0f, (float)(n2 & 0xFF) / 255.0f};
        }
        Integer n3 = n = StreamProofRuntime.routesSky() ? DistanceFogRenderer.f() : null;
        if (n != null) {
            return new float[]{(float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f};
        }
        return new float[]{Math.clamp(vector4f.x, 0.0f, 1.0f), Math.clamp(vector4f.y, 0.0f, 1.0f), Math.clamp(vector4f.z, 0.0f, 1.0f)};
    }

    private static Integer f() {
        CustomSky customSky = CustomSky.getInstance();
        if (CustomSky.active()) {
            return customSky.matchFog() ? Integer.valueOf(customSky.palette().horizon()) : null;
        }
        SkyShader skyShader = SkyShader.getInstance();
        return skyShader != null && skyShader.activeForCurrentDimension() ? Integer.valueOf(skyShader.fogColor()) : null;
    }

    static float smooth(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static boolean Y() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return false;
        }
        try {
            Object object = Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            boolean bl = (Boolean)object.getClass().getMethod("isShaderPackInUse", new Class[0]).invoke(object, new Object[0]);
            if (bl && !g) {
                g = true;
                BlacklistLog.info("Fog", "Iris shader pack in use; fog paused", new Object[0]);
            }
            if (!bl) {
                g = false;
            }
            return bl;
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            if (!g) {
                g = true;
                BlacklistLog.warn("Fog", "Iris detected without its API; fog paused", new Object[0]);
            }
            return true;
        }
    }

    public static void close() {
        s = false;
        try {
            for (int i = 0; i < T.length; ++i) {
                GpuBuffer gpuBuffer = T[i];
                DistanceFogRenderer.T[i] = null;
                if (gpuBuffer == null) continue;
                gpuBuffer.close();
            }
        }
        finally {
            DistanceFogRenderer.i();
        }
    }

    private DistanceFogRenderer() {
    }

    static {
        T = new GpuBuffer[2];
        n = -1;
    }

    static enum Pass {

        WHOLE_SCENE(0, 0, "end of the main pass"),
        BEHIND_TRANSLUCENT(0, 0, "before translucent terrain"),
        TRANSLUCENT_SURFACES(1, 1, "translucent surfaces");
        final int mode;
        final int slot;
        final String label;

        private Pass(int n2, int n3, String string2) {
            this.mode = n2;
            this.slot = n3;
            this.label = string2;
        }

    }
}

