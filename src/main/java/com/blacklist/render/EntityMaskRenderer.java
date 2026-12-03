/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.render.FrameBuffers;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.system.MemoryStack;

public final class EntityMaskRenderer {
    private static final FramebufferManager c = new FramebufferManager();
    private static final RenderPipeline D = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(EntityMaskRenderer.f("entity_halo")).withVertexShader(EntityMaskRenderer.f("post/fullscreen")).withFragmentShader(EntityMaskRenderer.f("post/entity_halo")).withSampler("Source").withSampler("Mask").withUniform("Halo", UniformType.field_60031).withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).withCull(false).build();
    private static RenderBatch U;
    private static FrameBuffers r;
    private static int f;
    private static boolean O;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render(MatrixStack matrixStack, EntityRenderState entityRenderState) {
        block15: {
            boolean bl;
            SelfVisuals selfVisuals = SelfVisuals.getInstance();
            boolean bl2 = bl = selfVisuals != null && selfVisuals.active() && selfVisuals.outlineStyle() && (Boolean)selfVisuals.outline.getValue() != false && entityRenderState != null;
            if (!bl) {
                return;
            }
            if (f != PostEffects.resourceGeneration) {
                EntityMaskRenderer.close();
                O = false;
                f = PostEffects.resourceGeneration;
            }
            if (O) {
                return;
            }
            GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
            try {
                int[] nArray;
                if (U == null) {
                    U = new RenderBatch();
                }
                if (r == null) {
                    ShaderManager.check(D);
                    r = new FrameBuffers(() -> "Blacklist entity halo parameters", 128, 32);
                    BlacklistLog.info("SelfVisuals", "Outline pass initialized; full-resolution silhouette edges", new Object[0]);
                }
                MinecraftClient minecraftClient = MinecraftClient.getInstance();
                Framebuffer framebuffer2 = minecraftClient.getFramebuffer();
                c.ensure(framebuffer2.textureWidth, framebuffer2.textureHeight, 2, (Boolean)selfVisuals.outlineBloom.getValue() != false ? FramebufferManager.Mode.MASK_AND_BLUR : FramebufferManager.Mode.MASK);
                if (!bl) break block15;
                long l = RenderProfiler.begin();
                EntityMaskRenderer.p();
                ModelVisualRenderer.beginScreenArea(framebuffer2.textureWidth, framebuffer2.textureHeight);
                try {
                    ModelVisualRenderer.draw(entityRenderState, matrixStack, U, ModelVisualRenderer.Material.MASK, -1, 1.0, true);
                }
                finally {
                    nArray = ModelVisualRenderer.endScreenArea();
                }
                U.draw();
                EntityMaskRenderer.s(gpuTextureView, gpuTextureView2);
                RenderProfiler.end("SelfVisuals outline mask", l);
                l = RenderProfiler.begin();
                if (nArray == null || nArray[2] > 0) {
                    EntityMaskRenderer.i((Integer)selfVisuals.outlineColor.getValue(), ((Double)selfVisuals.thickness.getValue()).floatValue(), ((Double)selfVisuals.outlineOpacity.getValue()).floatValue(), (Boolean)selfVisuals.outlineBloom.getValue() != false ? 0.2f : 0.0f, nArray);
                }
                RenderProfiler.end("SelfVisuals outline composite", l);
            }
            catch (RuntimeException runtimeException) {
                O = true;
                BlacklistLog.error("SelfVisuals", "EntityMaskRenderer stage=mask/composite framebuffer=entity mask shader=post/entity_halo; disabled until reload", runtimeException);
                EntityMaskRenderer.close();
            }
            finally {
                EntityMaskRenderer.s(gpuTextureView, gpuTextureView2);
                if (U != null) {
                    U.endFrame();
                }
            }
        }
    }

    private static void s(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2) {
        RenderSystem.outputColorTextureOverride = gpuTextureView;
        RenderSystem.outputDepthTextureOverride = gpuTextureView2;
    }

    private static void p() {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.clearColorTexture(EntityMaskRenderer.c.mask.getColorAttachment(), 0);
        EntityMaskRenderer.c.mask.copyDepthFrom(MinecraftClient.getInstance().getFramebuffer());
        RenderSystem.outputColorTextureOverride = EntityMaskRenderer.c.mask.getColorAttachmentView();
        RenderSystem.outputDepthTextureOverride = EntityMaskRenderer.c.mask.getDepthAttachmentView();
    }

    static int outlineReach(float f, boolean bl) {
        return (int)Math.ceil(f) * 2 + (bl ? 12 : 0) + 2;
    }

    private static void i(int n, float f, float f2, float f3, int[] nArray) {
        GpuBuffer gpuBuffer;
        if (f3 > 0.0f) {
            PostEffects.pass(ShaderManager.HORIZONTAL, (Framebuffer)EntityMaskRenderer.c.mask, (Framebuffer)EntityMaskRenderer.c.ping);
            PostEffects.pass(ShaderManager.VERTICAL, (Framebuffer)EntityMaskRenderer.c.ping, (Framebuffer)EntityMaskRenderer.c.pong);
        }
        Framebuffer framebuffer2 = MinecraftClient.getInstance().getFramebuffer();
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            ByteBuffer byteBuffer = memoryStack.malloc(32);
            byteBuffer.putFloat((float)(n >> 16 & 0xFF) / 255.0f).putFloat((float)(n >> 8 & 0xFF) / 255.0f).putFloat((float)(n & 0xFF) / 255.0f).putFloat(f2);
            byteBuffer.putFloat(f).putFloat(f3).putFloat(1.0f / (float)framebuffer2.textureWidth).putFloat(1.0f / (float)framebuffer2.textureHeight);
            byteBuffer.flip();
            gpuBuffer = r.write(byteBuffer);
        }
        RenderPass memoryStack = commandEncoder.createRenderPass(() -> "Blacklist entity outline and halo", StreamProofRuntime.worldTarget(framebuffer2).getColorAttachmentView(), OptionalInt.empty());
        try {
            Gpu.setPipeline((RenderPass)memoryStack, D);
            if (nArray != null) {
                int n2 = EntityMaskRenderer.outlineReach(f, f3 > 0.0f);
                int n3 = Math.clamp((long)(nArray[0] - n2), 0, framebuffer2.textureWidth);
                int n4 = Math.clamp((long)(nArray[1] - n2), 0, framebuffer2.textureHeight);
                int n5 = Math.clamp((long)(nArray[0] + nArray[2] + n2), n3, framebuffer2.textureWidth);
                int n6 = Math.clamp((long)(nArray[1] + nArray[3] + n2), n4, framebuffer2.textureHeight);
                memoryStack.enableScissor(n3, framebuffer2.textureHeight - n6, n5 - n3, n6 - n4);
            }
            memoryStack.setUniform("Halo", gpuBuffer.slice());
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            Gpu.bindTexture((RenderPass)memoryStack, "Source", (f3 > 0.0f ? EntityMaskRenderer.c.pong : EntityMaskRenderer.c.mask).getColorAttachmentView(), gpuSampler);
            Gpu.bindTexture((RenderPass)memoryStack, "Mask", EntityMaskRenderer.c.mask.getColorAttachmentView(), gpuSampler);
            memoryStack.draw(0, 3);
        }
        finally {
            if (memoryStack != null) {
                memoryStack.close();
            }
        }
    }

    public static void close() {
        c.close();
        if (r != null) {
            r.close();
            r = null;
        }
        if (U != null) {
            U.close();
            U = null;
        }
    }

    private static Identifier f(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    static {
        f = -1;
    }
}

