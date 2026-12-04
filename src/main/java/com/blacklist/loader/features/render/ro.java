/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.WorldGrade
 *  com.blacklist.module.modules.render.WorldColor
 *  com.blacklist.render.FramebufferManager
 *  com.blacklist.render.FramebufferManager$Mode
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  com.blacklist.render.VisualClock
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.WorldGrade;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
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
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryStack;

public final class ro
implements WorldGrade {
    private static final RenderPipeline i = RenderPipeline.builder(new RenderPipeline.Snippet[0]).withLocation(ro.o("world_color")).withVertexShader(ro.o("post/fullscreen")).withFragmentShader(ro.o("post/world_color")).withSampler("Source").withUniform("Grade", UniformType.UNIFORM_BUFFER).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    private final FramebufferManager p = new FramebufferManager();
    private GpuBuffer n;
    private double D = -100.0;
    private int E;
    private int P = -1;
    private boolean w;

    public void impact(int n2) {
        this.D = VisualClock.time();
        this.E = n2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(WorldColor worldColor, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == null) {
            return;
        }
        double d2 = Math.max(0.0, 1.0 - (VisualClock.time() - this.D) / 0.24);
        d2 *= d2;
        if (!bl && d2 == 0.0) {
            return;
        }
        if (this.P != PostEffects.resourceGeneration) {
            this.close();
            this.w = false;
            this.P = PostEffects.resourceGeneration;
        }
        if (this.w) {
            return;
        }
        long l5 = RenderProfiler.begin();
        try {
            if (this.n == null) {
                ShaderManager.check((RenderPipeline)i);
                this.n = RenderSystem.getDevice().createBuffer(() -> "Blacklist WorldColor parameters", 136, 96L);
                BlacklistLog.info((String)"Shader", (String)"WorldColor shader loaded", (Object[])new Object[0]);
            }
            Framebuffer framebuffer2 = minecraftClient.getFramebuffer();
            this.p.ensure(framebuffer2.textureWidth, framebuffer2.textureHeight, 1, FramebufferManager.Mode.COLOR);
            PostEffects.pass((RenderPipeline)ShaderManager.COPY, (Framebuffer)framebuffer2, (Framebuffer)this.p.ping);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            try (MemoryStack object = MemoryStack.stackPush();){
                ByteBuffer byteBuffer = object.malloc(96);
                byteBuffer.putFloat(bl ? ((Double)worldColor.saturation.getValue()).floatValue() : 1.0f).putFloat(bl ? ((Double)worldColor.contrast.getValue()).floatValue() : 1.0f).putFloat(bl ? ((Double)worldColor.exposure.getValue()).floatValue() : 0.0f).putFloat(bl ? ((Double)worldColor.gamma.getValue()).floatValue() : 1.0f);
                ro.K(byteBuffer, bl ? (Integer)worldColor.tint.getValue() : -1, bl ? ((Double)worldColor.vignette.getValue()).floatValue() : 0.0f);
                ro.K(byteBuffer, bl ? (Integer)worldColor.shadows.getValue() : -1, 0.0f);
                ro.K(byteBuffer, bl ? (Integer)worldColor.highlights.getValue() : -1, 0.0f);
                ro.K(byteBuffer, this.E, (float)d2);
                byteBuffer.putFloat(1.0f / (float)framebuffer2.textureWidth).putFloat(1.0f / (float)framebuffer2.textureHeight).putFloat(0.0f).putFloat(0.0f);
                byteBuffer.flip();
                commandEncoder.writeToBuffer(this.n.slice(), byteBuffer);
            }
            RenderPass object = commandEncoder.createRenderPass(() -> "Blacklist WorldColor grade + impact", framebuffer2.getColorAttachmentView(), OptionalInt.empty());
            try {
                Gpu.setPipeline((RenderPass)object, (RenderPipeline)i);
                object.setUniform("Grade", this.n.slice());
                Gpu.bindTexture((RenderPass)object, (String)"Source", (GpuTextureView)this.p.ping.getColorAttachmentView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                object.draw(0, 3);
            }
            finally {
                if (object != null) {
                    object.close();
                }
            }
        }
        catch (RuntimeException runtimeException) {
            this.w = true;
            this.close();
            BlacklistLog.error((String)"WorldColor", (String)"WorldPostRenderer stage=grade framebuffer=scene shader=post/world_color; disabled until reload", (Throwable)runtimeException);
        }
        finally {
            RenderProfiler.end((String)"WorldColor", (long)l5);
        }
    }

    private static void K(ByteBuffer byteBuffer, int n2, float f2) {
        byteBuffer.putFloat((float)(n2 >> 16 & 0xFF) / 255.0f).putFloat((float)(n2 >> 8 & 0xFF) / 255.0f).putFloat((float)(n2 & 0xFF) / 255.0f).putFloat(f2);
    }

    public void close() {
        this.p.close();
        if (this.n != null) {
            this.n.close();
            this.n = null;
        }
    }

    public void reset() {
        this.D = -100.0;
        this.close();
    }

    private static Identifier o(String string) {
        return Identifier.of("blacklist-client", string);
    }
}

