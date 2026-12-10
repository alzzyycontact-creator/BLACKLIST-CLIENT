/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.ShaderSourceGetter
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.util.Identifier
 *  org.jspecify.annotations.Nullable
 */
package com.blacklist.render;

import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.StagedVertexBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.ShaderSourceGetter;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;

public final class Gpu {
    public static void bindTexture(RenderPass renderPass, String string, GpuTextureView gpuTextureView, GpuSampler gpuSampler) {
        renderPass.bindTexture(string, gpuTextureView, gpuSampler);
    }

    public static boolean compile(RenderPipeline renderPipeline, @Nullable ShaderSourceGetter shaderSourceGetter) {
        return (shaderSourceGetter == null ? RenderSystem.getDevice().precompilePipeline(renderPipeline) : RenderSystem.getDevice().precompilePipeline(renderPipeline, shaderSourceGetter)).isValid();
    }

    public static void setPipeline(RenderPass renderPass, RenderPipeline renderPipeline) {
        renderPass.setPipeline(renderPipeline);
    }

    public static Identifier vertexShader(RenderPipeline renderPipeline) {
        return renderPipeline.getVertexShader();
    }

    public static Identifier fragmentShader(RenderPipeline renderPipeline) {
        return renderPipeline.getFragmentShader();
    }

    public static void draw(PreparedRenderType preparedRenderType, StagedVertexBuffer.ExecuteInfo executeInfo) {
        preparedRenderType.drawFromBuffer(executeInfo);
    }

    public static PreparedRenderType withPipeline(PreparedRenderType preparedRenderType, RenderPipeline renderPipeline) {
        return new PreparedRenderType(renderPipeline, preparedRenderType.outputTarget(), preparedRenderType.dynamicTransforms(), preparedRenderType.scissorState(), preparedRenderType.textures());
    }

    public static Framebuffer targetOf(PreparedRenderType preparedRenderType) {
        return preparedRenderType.outputTarget().getFramebuffer();
    }

    public static String backendName() {
        return "OpenGL";
    }

    public static boolean hasDepth(Framebuffer framebuffer) {
        return framebuffer.useDepthAttachment;
    }

    private Gpu() {
    }
}

