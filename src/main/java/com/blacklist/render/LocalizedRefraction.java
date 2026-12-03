/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.render.FrameBuffers;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SceneResources;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryStack;

public final class LocalizedRefraction {
    private static final FramebufferManager K = new FramebufferManager(FramebufferManager.ColorFormat.RGBA16_FLOAT);
    private static final Set<String> c = new HashSet<String>();
    private static final RenderPipeline Q = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(LocalizedRefraction.S("localized_refraction")).withVertexShader(LocalizedRefraction.S("post/fullscreen")).withFragmentShader(LocalizedRefraction.S("post/refraction")).withSampler("Source").withSampler("Mask").withSampler("SceneDepth").withUniform("Refraction", UniformType.field_60031).withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    private static FrameBuffers L;
    private static int X;
    private static boolean z;
    private static boolean h;
    private static int H;

    public static void beginFrame() {
        if (X != PostEffects.resourceGeneration) {
            X = PostEffects.resourceGeneration;
            c.clear();
            h = false;
            try {
                LocalizedRefraction.close();
            }
            catch (RuntimeException runtimeException) {
                h = true;
                BlacklistLog.error("Refraction", "Generation cleanup failed; base materials retained until resource reload", runtimeException);
            }
        }
        z = false;
        H = 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean render(String string, Runnable runnable, double d) {
        if (h || H >= 2 || !EffectBudgets.enhanced() || d <= 0.0 || c.contains(string)) {
            return false;
        }
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        long l = RenderProfiler.begin();
        try {
            GpuBuffer gpuBuffer;
            ByteBuffer byteBuffer;
            GpuTextureView gpuTextureView3 = SceneResources.color();
            GpuTextureView gpuTextureView4 = SceneResources.depth();
            if (gpuTextureView3 == null || gpuTextureView4 == null) {
                boolean bl = false;
                return bl;
            }
            if (L == null) {
                ShaderManager.check(Q);
                L = new FrameBuffers(() -> "Blacklist refraction parameters", 128, 16);
                BlacklistLog.info("Refraction", "Localized depth-aware pipeline ready; shared scene samples and mask", new Object[0]);
            }
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            K.ensure(framebuffer.textureWidth, framebuffer.textureHeight, 1, FramebufferManager.Mode.LOCAL_MASK);
            z = true;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(LocalizedRefraction.K.mask.getColorAttachment(), 0);
            RenderSystem.outputColorTextureOverride = LocalizedRefraction.K.mask.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = gpuTextureView4;
            runnable.run();
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                byteBuffer = memoryStack.malloc(16);
                byteBuffer.putFloat((float)Math.clamp(d, 0.0, 24.0) / (float)framebuffer.textureWidth).putFloat((float)Math.clamp(d, 0.0, 24.0) / (float)framebuffer.textureHeight).putFloat(0.0f).putFloat(0.0f).flip();
                gpuBuffer = L.write(byteBuffer);
            }
            RenderPass memoryStack = StreamProofRuntime.worldTarget(framebuffer);
            byteBuffer = commandEncoder.createRenderPass(() -> "Blacklist localized refraction " + string, memoryStack.getColorAttachmentView(), OptionalInt.empty());
            try {
                Gpu.setPipeline((RenderPass)byteBuffer, Q);
                byteBuffer.setUniform("Refraction", gpuBuffer.slice());
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                Gpu.bindTexture((RenderPass)byteBuffer, "Source", gpuTextureView3, gpuSampler);
                Gpu.bindTexture((RenderPass)byteBuffer, "Mask", LocalizedRefraction.K.mask.getColorAttachmentView(), gpuSampler);
                Gpu.bindTexture((RenderPass)byteBuffer, "SceneDepth", gpuTextureView4, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                byteBuffer.draw(0, 3);
            }
            finally {
                if (byteBuffer != null) {
                    byteBuffer.close();
                }
            }
            ++H;
            SceneResources.colorChanged();
            RenderProfiler.add("Localized refraction composites", 1L);
            boolean bl = true;
            return bl;
        }
        catch (RuntimeException runtimeException) {
            c.add(string);
            BlacklistLog.error("Refraction", "Owner=" + string + "; mask/composite failed, base material retained until resource reload", runtimeException);
            boolean bl = false;
            return bl;
        }
        finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            RenderProfiler.end(string + " refraction CPU", l);
        }
    }

    public static void endFrame() {
        if (!z) {
            LocalizedRefraction.close();
        }
        RenderProfiler.count("Refraction mask bytes (estimate)", K.allocatedBytes());
        RenderProfiler.count("Refraction quarantined owners", c.size());
    }

    public static void close() {
        try {
            K.close();
        }
        finally {
            FrameBuffers frameBuffers = L;
            L = null;
            if (frameBuffers != null) {
                frameBuffers.close();
            }
        }
    }

    private static Identifier S(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    private LocalizedRefraction() {
    }

    static {
        X = -1;
    }
}

