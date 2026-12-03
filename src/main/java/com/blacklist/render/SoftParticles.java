/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.ScissorState
 *  net.minecraft.client.gl.Framebuffer
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SceneResources;
import com.blacklist.render.StagedVertexBuffer;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.system.MemoryStack;

public final class SoftParticles {
    private static GpuBuffer j;
    private static int Q;
    public static boolean enabled;
    private static boolean Y;
    private static boolean R;
    private static boolean i;

    public static void layout(RenderPipeline.Builder builder) {
        builder.withShaderDefine("SOFT_PARTICLE").withSampler("SceneDepth").withUniform("ParticleDepth", UniformType.field_60031);
    }

    public static boolean available() {
        return Y;
    }

    public static void prepare(boolean bl) {
        Y = false;
        try {
            if (Q != PostEffects.resourceGeneration) {
                SoftParticles.close();
                i = false;
                R = false;
                Q = PostEffects.resourceGeneration;
            }
            if (!enabled) {
                SoftParticles.close();
                return;
            }
            if (!bl) {
                SoftParticles.close();
                return;
            }
            if (R) {
                return;
            }
            if (!i) {
                Render3D.checkSoftSprites();
                i = true;
            }
            if (SceneResources.depth() == null) {
                return;
            }
            if (j == null) {
                j = RenderSystem.getDevice().createBuffer(() -> "Blacklist particle depth parameters", 136, 16L);
            }
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            boolean bl2 = false;
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                ByteBuffer byteBuffer = memoryStack.malloc(16);
                byteBuffer.putFloat(bl2 ? 1.0f : 2.0f).putFloat(bl2 ? 0.0f : -1.0f).putFloat(0.16f).putFloat(0.0f).flip();
                commandEncoder.writeToBuffer(j.slice(), byteBuffer);
            }
            Y = true;
            RenderProfiler.count("Soft particle depth consumers", 1L);
        }
        catch (RuntimeException runtimeException) {
            R = true;
            try {
                SoftParticles.close();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Particles", "Soft depth unavailable; ordinary sprites retained until resource reload", runtimeException);
        }
    }

    static boolean draw(PreparedRenderType preparedRenderType, StagedVertexBuffer.ExecuteInfo executeInfo) {
        GpuTextureView gpuTextureView;
        if (!preparedRenderType.pipeline().getShaderDefines().comp_3104().contains("SOFT_PARTICLE")) {
            return false;
        }
        if (!Y) {
            Gpu.draw(Render3D.ordinaryParticle(preparedRenderType), executeInfo);
            return true;
        }
        GpuTextureView gpuTextureView2 = SceneResources.depth();
        if (gpuTextureView2 == null) {
            Gpu.draw(Render3D.ordinaryParticle(preparedRenderType), executeInfo);
            return true;
        }
        Framebuffer framebuffer = Gpu.targetOf(preparedRenderType);
        GpuTextureView gpuTextureView3 = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
        GpuTextureView gpuTextureView4 = gpuTextureView = RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView();
        if (gpuTextureView2 == gpuTextureView) {
            Gpu.draw(Render3D.ordinaryParticle(preparedRenderType), executeInfo);
            return true;
        }
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist soft particles", gpuTextureView3, OptionalInt.empty(), gpuTextureView, OptionalDouble.empty());){
            Gpu.setPipeline(renderPass, preparedRenderType.pipeline());
            ScissorState scissorState2 = preparedRenderType.scissorState();
            if (scissorState2.isEnabled()) {
                renderPass.enableScissor(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
            }
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("DynamicTransforms", preparedRenderType.dynamicTransforms());
            renderPass.setUniform("ParticleDepth", j.slice());
            Gpu.bindTexture(renderPass, "SceneDepth", gpuTextureView2, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
            for (PreparedRenderType.Texture texture : preparedRenderType.textures()) {
                Gpu.bindTexture(renderPass, texture.name(), texture.textureView(), texture.sampler());
            }
            renderPass.setVertexBuffer(0, executeInfo.vertexBuffer());
            renderPass.setIndexBuffer(executeInfo.indexBuffer(), executeInfo.indexType());
            renderPass.drawIndexed(executeInfo.baseVertex(), executeInfo.firstIndex(), executeInfo.indexCount(), 1);
        }
        catch (RuntimeException runtimeException) {
            R = true;
            try {
                SoftParticles.close();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Particles", "Soft particle draw failed; ordinary sprites retained until resource reload", runtimeException);
        }
        return true;
    }

    public static void close() {
        Y = false;
        if (j == null) {
            return;
        }
        AutoCloseable[] autoCloseableArray = new AutoCloseable[]{j};
        j = null;
        RuntimeException runtimeException = null;
        for (AutoCloseable autoCloseable : autoCloseableArray) {
            if (autoCloseable == null) continue;
            try {
                autoCloseable.close();
            }
            catch (Exception exception) {
                RuntimeException runtimeException2;
                RuntimeException runtimeException3;
                RuntimeException runtimeException4 = runtimeException3 = exception instanceof RuntimeException ? (runtimeException2 = (RuntimeException)exception) : new IllegalStateException(exception);
                if (runtimeException == null) {
                    runtimeException = runtimeException3;
                    continue;
                }
                runtimeException.addSuppressed(runtimeException3);
            }
        }
        if (runtimeException != null) {
            throw runtimeException;
        }
    }

    private SoftParticles() {
    }

    static {
        Q = -1;
        enabled = true;
    }
}

