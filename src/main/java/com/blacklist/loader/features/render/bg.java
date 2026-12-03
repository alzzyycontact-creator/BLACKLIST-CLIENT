/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.FrameBuffers
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.PreparedRenderType
 *  com.blacklist.render.ShaderManager
 *  com.blacklist.render.StagedVertexBuffer$ExecuteInfo
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.FrameBuffers;
import com.blacklist.render.Gpu;
import com.blacklist.render.PostEffects;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.StagedVertexBuffer;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class bg {
    private static final RenderLayer[][] n = new RenderLayer[7][2];
    private static FrameBuffers K;
    private static int r;
    private static int b;
    private static float v;

    public static void y(int n2) {
        b = n2;
        v = (float)((double)System.nanoTime() / 1.0E9 % 3600.0);
    }

    public static RenderLayer G(int n2, boolean bl) {
        int n3;
        if (r != PostEffects.resourceGeneration) {
            bg.close();
            r = PostEffects.resourceGeneration;
            for (Object[] object : n) {
                Arrays.fill(object, null);
            }
        }
        int n4 = n3 = bl ? 1 : 0;
        if (n[n2][n3] == null) {
            Identifier identifier = Identifier.of("blacklist-client", "jump/jumpring");
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "jump_" + n2 + "_" + n3)).withVertexShader(identifier).withFragmentShader(identifier).withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.class_5596.field_27382).withShaderDefine("CLARITY_JUMP").withShaderDefine("JUMP_STYLE", n2).withUniform("JumpParameters", UniformType.field_60031).withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA).withCull(false);
            if (bl) {
                builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false);
            } else {
                builder.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false);
            }
            RenderPipeline renderPipeline = builder.build();
            ShaderManager.check((RenderPipeline)renderPipeline);
            bg.n[n2][n3] = RenderLayer.of("blacklist_jump_" + n2 + "_" + n3, RenderSetup.builder(renderPipeline).translucent().build());
        }
        return n[n2][n3];
    }

    public static boolean F(PreparedRenderType preparedRenderType, StagedVertexBuffer.ExecuteInfo executeInfo) {
        GpuBuffer gpuBuffer;
        Object object;
        if (!preparedRenderType.pipeline().getShaderDefines().comp_3104().contains("CLARITY_JUMP")) {
            return false;
        }
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        if (K == null) {
            K = new FrameBuffers(() -> "Blacklist jump parameters", 128, 16);
        }
        try (Object object2 = MemoryStack.stackPush();){
            object = object2.malloc(16);
            ((ByteBuffer)object).putFloat((float)(b >> 16 & 0xFF) / 255.0f).putFloat((float)(b >> 8 & 0xFF) / 255.0f).putFloat((float)(b & 0xFF) / 255.0f).putFloat(v).flip();
            gpuBuffer = K.write((ByteBuffer)object);
        }
        Framebuffer object2 = Gpu.targetOf((PreparedRenderType)preparedRenderType);
        object = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : ((Framebuffer)object2).getColorAttachmentView();
        GpuTextureView gpuTextureView = RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : ((Framebuffer)object2).getDepthAttachmentView();
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist jump circles", (GpuTextureView)object, OptionalInt.empty(), gpuTextureView, OptionalDouble.empty());){
            Gpu.setPipeline((RenderPass)renderPass, (RenderPipeline)preparedRenderType.pipeline());
            ScissorState scissorState2 = preparedRenderType.scissorState();
            if (scissorState2.isEnabled()) {
                renderPass.enableScissor(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
            }
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", preparedRenderType.dynamicTransforms());
            renderPass.setUniform("JumpParameters", gpuBuffer.slice());
            renderPass.setVertexBuffer(0, executeInfo.vertexBuffer());
            renderPass.setIndexBuffer(executeInfo.indexBuffer(), executeInfo.indexType());
            renderPass.drawIndexed(executeInfo.baseVertex(), executeInfo.firstIndex(), executeInfo.indexCount(), 1);
        }
        return true;
    }

    public static void close() {
        if (K != null) {
            K.close();
            K = null;
        }
    }

    private bg() {
    }

    static {
        r = -1;
    }
}

