/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.FrameBuffers
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import com.blacklist.render.FrameBuffers;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.BuiltBuffer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class d
implements AutoCloseable {
    public static final int Z = 160;
    private GpuBuffer e;
    private GpuBuffer o;
    private FrameBuffers M;

    public static RenderPipeline E(String string, String ... stringArray) {
        RenderPipeline.Builder builder = RenderPipeline.builder(new RenderPipeline.Snippet[0]).withUniform("SkyPalette", UniformType.field_60031);
        for (String string2 : stringArray) {
            builder.withSampler(string2);
        }
        RenderPipeline.Builder builder2 = builder.withLocation(Identifier.of("blacklist-client", "sky/" + string)).withVertexShader(Identifier.of("blacklist-client", string.startsWith("blacklist/") ? "blacklist/fullscreen" : "sky/dome")).withFragmentShader(Identifier.of("blacklist-client", (String)(string.startsWith("blacklist/") ? string : "sky/" + string))).withVertexFormat(VertexFormats.POSITION, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withoutBlend();
        if (string.startsWith("blacklist/")) {
            builder2.withBlend(BlendFunction.TRANSLUCENT);
        }
        if (!string.startsWith("blacklist/")) {
            builder2.withUniform("DynamicTransforms", UniformType.field_60031).withUniform("Projection", UniformType.field_60031);
        }
        return builder2.build();
    }

    private void Z(boolean bl) {
        if (!bl && this.e == null) {
            BlacklistLog.info((String)"Sky", (String)"Sky renderer initialized: camera-centered cube, no depth writes", (Object[])new Object[0]);
            try (BufferAllocator bufferAllocator = BufferAllocator.fixedSized(36 * VertexFormats.POSITION.getVertexSize());){
                BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.class_5596.field_27379, VertexFormats.POSITION);
                float[][] fArrayArray = new float[][]{{-1.0f, -1.0f, -1.0f}, {1.0f, -1.0f, -1.0f}, {1.0f, 1.0f, -1.0f}, {-1.0f, 1.0f, -1.0f}, {-1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f}};
                int[][] nArrayArray = new int[][]{{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
                int[] nArray = new int[]{0, 1, 2, 0, 2, 3};
                for (int[] nArray2 : nArrayArray) {
                    for (int n2 : nArray) {
                        float[] fArray = fArrayArray[nArray2[n2]];
                        bufferBuilder.vertex(fArray[0], fArray[1], fArray[2]);
                    }
                }
                try (net.minecraft.client.render.BuiltBuffer object = bufferBuilder.end();){
                    this.e = RenderSystem.getDevice().createBuffer(() -> "Blacklist sky cube", 32, object.getBuffer());
                }
            }
        }
        if (this.M == null) {
            this.M = new FrameBuffers(() -> "Blacklist sky uniforms", 128, 160);
        }
    }

    public void m(ge ge2, a a2, ByteBuffer byteBuffer) {
        boolean bl = Gpu.fragmentShader((RenderPipeline)a2.g()).getPath().startsWith("blacklist/");
        this.Z(bl);
        if (bl && this.o == null) {
            this.Y();
        }
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBuffer gpuBuffer = this.M.write(byteBuffer);
        GpuBufferSlice gpuBufferSlice = bl ? null : RenderSystem.getDynamicUniforms().write((Matrix4fc)RenderSystem.getModelViewMatrix(), (Vector4fc)new Vector4f(1.0f), (Vector3fc)new Vector3f(), (Matrix4fc)new Matrix4f());
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist world sky", ge2.u.getColorAttachmentView(), OptionalInt.empty(), ge2.u.getDepthAttachmentView(), OptionalDouble.empty());){
            Gpu.setPipeline((RenderPass)renderPass, (RenderPipeline)a2.g());
            if (!bl) {
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            }
            renderPass.setUniform("SkyPalette", gpuBuffer.slice());
            a2.u(renderPass);
            renderPass.setVertexBuffer(0, bl ? this.o : this.e);
            renderPass.draw(0, bl ? 3 : 36);
        }
    }

    private void Y() {
        try (BufferAllocator bufferAllocator = BufferAllocator.fixedSized(3 * VertexFormats.POSITION.getVertexSize());){
            BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.class_5596.field_27379, VertexFormats.POSITION);
            bufferBuilder.vertex(-1.0f, -1.0f, 0.0f);
            bufferBuilder.vertex(3.0f, -1.0f, 0.0f);
            bufferBuilder.vertex(-1.0f, 3.0f, 0.0f);
            try (BuiltBuffer builtBuffer = bufferBuilder.end();){
                this.o = RenderSystem.getDevice().createBuffer(() -> "Blacklist full-screen sky", 32, builtBuffer.getBuffer());
            }
        }
        BlacklistLog.info((String)"SkyShader", (String)"Full-screen sky triangle initialized; one fragment per pixel, camera rays independent of native sky transforms", (Object[])new Object[0]);
    }

    @Override
    public void close() {
        if (this.e != null) {
            this.e.close();
            this.e = null;
        }
        if (this.o != null) {
            this.o.close();
            this.o = null;
        }
        if (this.M != null) {
            this.M.close();
            this.M = null;
        }
    }
}

