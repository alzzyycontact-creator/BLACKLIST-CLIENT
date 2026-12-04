/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.material.VolumetricWater;
import com.blacklist.render.FrameBuffers;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

public final class DropletRenderer {
    private static final int o = 512;
    private static final int B = 8240;
    private static final RenderPipeline v = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(DropletRenderer.O("pipeline/blacklist_material/droplet_surface")).withVertexShader(DropletRenderer.O("blacklist_material/droplet_surface")).withFragmentShader(DropletRenderer.O("blacklist_material/droplet_surface")).withUniform("BlacklistMaterial", UniformType.UNIFORM_BUFFER).withUniform("DropletBatch", UniformType.UNIFORM_BUFFER).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withCull(false).build();
    private static final RenderPipeline C = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(DropletRenderer.O("pipeline/blacklist_material/droplet_composite")).withVertexShader(DropletRenderer.O("post/fullscreen")).withFragmentShader(DropletRenderer.O("blacklist_material/droplet_composite")).withUniform("BlacklistMaterial", UniformType.UNIFORM_BUFFER).withSampler("SceneColor").withSampler("SceneDepth").withSampler("DropletMask").withSampler("DropletDepth").withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    private static SimpleFramebuffer N;
    private static FrameBuffers q;

    public static void render() {
        GpuSampler gpuSampler;
        com.mojang.blaze3d.buffers.GpuBuffer dropletBuffer;
        if (VolumetricWater.size() == 0 || !TerrainMaterials.isReady()) {
            return;
        }
        WorldRenderState worldRenderState = TerrainMaterials.renderState();
        if (worldRenderState == null) {
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        if (N == null || DropletRenderer.N.textureWidth != framebuffer.textureWidth || DropletRenderer.N.textureHeight != framebuffer.textureHeight) {
            DropletRenderer.close();
            N = new SimpleFramebuffer("Blacklist volumetric water surface", framebuffer.textureWidth, framebuffer.textureHeight, true);
        }
        if (q == null) {
            ShaderManager.check(v);
            ShaderManager.check(C);
            q = new FrameBuffers(() -> "Blacklist volumetric droplet batch", 128, 8240);
            BlacklistLog.info("TerrainMaterials", "Volumetric surface ready; {} droplets maximum, {} per draw", 4096, 512);
        }
        TerrainMaterials.captureScene();
        GpuDevice gpuDevice = RenderSystem.getDevice();
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        commandEncoder.clearColorAndDepthTextures(N.getColorAttachment(), 0, N.getDepthAttachment(), 1.0);
        commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), N.getDepthAttachment(), 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
        CameraRenderState cameraRenderState = worldRenderState.cameraRenderState;
        Matrix4f matrix4f = new Matrix4f(RenderFrameContext.view()).invert();
        Vector3f vector3f = matrix4f.transformDirection(new Vector3f(1.0f, 0.0f, 0.0f));
        Vector3f vector3f2 = matrix4f.transformDirection(new Vector3f(0.0f, 1.0f, 0.0f));
        float f = VisualClock.partial();
        for (int i = 0; i < VolumetricWater.size(); i += 512) {
            int n = Math.min(512, VolumetricWater.size() - i);
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                ByteBuffer byteBuffer = memoryStack.calloc(8240);
                for (int j = 0; j < n; ++j) {
                    int n2 = i + j;
                    byteBuffer.putFloat((float)(VolumetricWater.x(n2, f) - cameraRenderState.pos.x)).putFloat((float)(VolumetricWater.y(n2, f) - cameraRenderState.pos.y)).putFloat((float)(VolumetricWater.z(n2, f) - cameraRenderState.pos.z)).putFloat((float)VolumetricWater.radius());
                }
                byteBuffer.position(8192);
                byteBuffer.putFloat(vector3f.x).putFloat(vector3f.y).putFloat(vector3f.z).putFloat(0.0f);
                byteBuffer.putFloat(vector3f2.x).putFloat(vector3f2.y).putFloat(vector3f2.z).putFloat(0.0f);
                byteBuffer.putFloat(framebuffer.textureWidth).putFloat(framebuffer.textureHeight).putFloat(0.0f).putFloat(0.0f);
                byteBuffer.flip();
                dropletBuffer = q.write(byteBuffer);
            }
            RenderPass memoryStack = commandEncoder.createRenderPass(() -> "Blacklist volumetric surface", N.getColorAttachmentView(), OptionalInt.empty(), N.getDepthAttachmentView(), OptionalDouble.empty());
            try {
                Gpu.setPipeline((RenderPass)memoryStack, v);
                memoryStack.setUniform("BlacklistMaterial", TerrainMaterials.parameters().slice());
                memoryStack.setUniform("DropletBatch", dropletBuffer.slice());
                memoryStack.draw(0, 6 * n);
                continue;
            }
            finally {
                if (memoryStack != null) {
                    memoryStack.close();
                }
            }
        }
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist volumetric water composite", framebuffer.getColorAttachmentView(), OptionalInt.empty());){
            Gpu.setPipeline(renderPass, C);
            renderPass.setUniform("BlacklistMaterial", TerrainMaterials.parameters().slice());
            GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            Gpu.bindTexture(renderPass, "SceneColor", TerrainMaterials.sceneColor(), gpuSampler2);
            Gpu.bindTexture(renderPass, "SceneDepth", TerrainMaterials.sceneDepth(), gpuSampler);
            Gpu.bindTexture(renderPass, "DropletMask", N.getColorAttachmentView(), gpuSampler);
            Gpu.bindTexture(renderPass, "DropletDepth", N.getDepthAttachmentView(), gpuSampler);
            renderPass.draw(0, 3);
        }
    }

    public static void close() {
        if (N != null) {
            N.delete();
            N = null;
        }
        if (q != null) {
            q.close();
            q = null;
        }
    }

    private static Identifier O(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    private DropletRenderer() {
    }
}

