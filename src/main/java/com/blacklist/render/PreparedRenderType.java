/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.client.gl.ScissorState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.render.OutputTarget
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderSetup$Texture
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.gl.Framebuffer
 *  org.joml.Matrix4fStack
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.blacklist.render;

import com.blacklist.render.Gpu;
import com.blacklist.render.StagedVertexBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gl.Framebuffer;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public record PreparedRenderType(RenderPipeline pipeline, OutputTarget outputTarget, GpuBufferSlice dynamicTransforms, ScissorState scissorState, List<Texture> textures) {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static PreparedRenderType prepare(RenderLayer renderLayer) {
        RenderSetup renderSetup = renderLayer.renderSetup;
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        Consumer consumer = renderSetup.layeringTransform.getTransform();
        if (consumer != null) {
            matrix4fStack.pushMatrix();
            consumer.accept(matrix4fStack);
        }
        try {
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write((Matrix4fc)RenderSystem.getModelViewMatrix(), (Vector4fc)new Vector4f(1.0f), (Vector3fc)new Vector3f(), (Matrix4fc)renderSetup.textureTransform.getTransformSupplier());
            List<Texture> list = renderSetup.resolveTextures().entrySet().stream().map(entry -> new Texture((String)entry.getKey(), ((RenderSetup$Texture)entry.getValue()).comp_5226(), ((RenderSetup$Texture)entry.getValue()).comp_5227())).toList();
            ScissorState scissorState2 = RenderSystem.getScissorStateForRenderTypeDraws();
            ScissorState scissorState3 = new ScissorState();
            if (scissorState2.isEnabled()) {
                scissorState3.enable(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
            }
            PreparedRenderType preparedRenderType = new PreparedRenderType(renderLayer.getRenderPipeline(), renderSetup.outputTarget, gpuBufferSlice, scissorState3, list);
            return preparedRenderType;
        }
        finally {
            if (consumer != null) {
                matrix4fStack.popMatrix();
            }
        }
    }

    public void drawFromBuffer(StagedVertexBuffer.ExecuteInfo executeInfo) {
        GpuTextureView gpuTextureView;
        Framebuffer framebuffer = this.outputTarget.getFramebuffer();
        GpuTextureView gpuTextureView2 = gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
        GpuTextureView gpuTextureView3 = !framebuffer.useDepthAttachment ? null : (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView());
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist immediate material " + String.valueOf(this.pipeline.getLocation()), gpuTextureView, OptionalInt.empty(), gpuTextureView3, OptionalDouble.empty());){
            renderPass.setPipeline(this.pipeline);
            if (this.scissorState.isEnabled()) {
                renderPass.enableScissor(this.scissorState.getX(), this.scissorState.getY(), this.scissorState.getWidth(), this.scissorState.getHeight());
            }
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("DynamicTransforms", this.dynamicTransforms);
            for (Texture texture : this.textures) {
                Gpu.bindTexture(renderPass, texture.name(), texture.textureView(), texture.sampler());
            }
            renderPass.setVertexBuffer(0, executeInfo.vertexBuffer());
            renderPass.setIndexBuffer(executeInfo.indexBuffer(), executeInfo.indexType());
            renderPass.drawIndexed(executeInfo.baseVertex(), executeInfo.firstIndex(), executeInfo.indexCount(), 1);
        }
    }

    public record Texture(String name, GpuTextureView textureView, GpuSampler sampler) {
    }
}

