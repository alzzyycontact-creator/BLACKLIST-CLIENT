/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MotionBlurPass
 *  com.blacklist.render.FramebufferManager
 *  com.blacklist.render.FramebufferManager$ColorFormat
 *  com.blacklist.render.FramebufferManager$Mode
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.MotionBlurPass;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;

public final class r4
implements MotionBlurPass {
    static final float v = 0.033333335f;
    static final float u = 0.1f;
    static final float c = 0.03f;
    static final float t = 60.0f;
    private static final RenderPipeline R = r4.P("motion_blur", "motion_blur", true, true, false);
    private static final RenderPipeline U = r4.P("motion_accumulate", "motion_accumulate", true, true, true);
    private static final RenderPipeline b = r4.P("motion_present", "motion_present", false, false, false);
    private final FramebufferManager X = new FramebufferManager();
    private final FramebufferManager f = new FramebufferManager(FramebufferManager.ColorFormat.RGBA16_FLOAT);
    private GpuBuffer H;
    private int V = -1;
    private int M;
    private int B;
    private int J;
    private boolean z;
    private boolean j;
    private boolean g;
    private long q;
    private float Z;
    private float L;
    private float D;
    private float i;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(String string, float f2, String string2, float f3) {
        block44: {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (this.V != PostEffects.resourceGeneration) {
                this.close();
                this.z = false;
                this.V = PostEffects.resourceGeneration;
            }
            if (this.z) {
                return;
            }
            Camera camera = minecraftClient.gameRenderer.getCamera();
            long l5 = System.nanoTime();
            float f4 = this.g ? (float)(l5 - this.q) / 1.0E9f : 0.0f;
            float f5 = camera.getYaw();
            float f6 = camera.getPitch();
            int n2 = System.identityHashCode(minecraftClient.world) * 31 + System.identityHashCode(camera.getFocusedEntity());
            float f7 = MathHelper.wrapDegrees(f5 - this.Z);
            float f8 = f6 - this.L;
            if (!this.g || n2 != this.J || f4 <= 0.0f || f4 > 0.25f || Math.abs(f7) > 60.0f || Math.abs(f8) > 60.0f) {
                this.i = 0.0f;
                this.D = 0.0f;
                this.j = false;
            } else {
                this.D = r4.T(this.D, f7 / f4, f4);
                this.i = r4.T(this.i, f8 / f4, f4);
            }
            this.g = true;
            this.J = n2;
            this.q = l5;
            this.Z = f5;
            this.L = f6;
            boolean bl = string.equals("Classic");
            float f9 = f2 * 0.033333335f;
            if (bl) {
                this.X.close();
                this.j &= this.f.ping != null;
            } else {
                this.f.close();
                this.j = false;
                if (Math.max(Math.abs(this.D), Math.abs(this.i)) * f9 < 0.02f) {
                    return;
                }
            }
            long l9 = RenderProfiler.begin();
            String string3 = "resources";
            try {
                Object object;
                if (this.H == null) {
                    for (RenderPipeline object22 : new RenderPipeline[]{R, U, b}) {
                        ShaderManager.check((RenderPipeline)object22);
                    }
                    this.H = RenderSystem.getDevice().createBuffer(() -> "Blacklist MotionBlur parameters", 136, 96L);
                    BlacklistLog.info((String)"MotionBlur", (String)"Motion blur shaders loaded", (Object[])new Object[0]);
                }
                Framebuffer renderPipelineArray = minecraftClient.getFramebuffer();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                float f10 = (float)Math.tan(Math.toRadians(RenderFrameContext.fov()) / 2.0);
                try (MemoryStack memoryStack = MemoryStack.stackPush();){
                    object = memoryStack.malloc(96);
                    r4.c(f5, f6, f5 - this.D * f9, f6 - this.i * f9).get((ByteBuffer)object);
                    ((ByteBuffer)object).position(64);
                    ((ByteBuffer)object).putFloat(f10 * (float)renderPipelineArray.textureWidth / (float)Math.max(1, renderPipelineArray.textureHeight)).putFloat(f10).putFloat(f3 / 100.0f).putFloat(r4.C(string2));
                    ((ByteBuffer)object).putFloat(1.0f / (float)renderPipelineArray.textureWidth).putFloat(1.0f / (float)renderPipelineArray.textureHeight).putFloat(this.j ? r4.Y(f4, f2) : 0.0f).putFloat(this.j ? 0.0f : 1.0f);
                    ((ByteBuffer)object).flip();
                    commandEncoder.writeToBuffer(this.H.slice(), (ByteBuffer)object);
                }
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                object = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                if (bl) {
                    string3 = "accumulate";
                    if (renderPipelineArray.textureWidth != this.M || renderPipelineArray.textureHeight != this.B) {
                        this.j = false;
                    }
                    this.f.ensure(renderPipelineArray.textureWidth, renderPipelineArray.textureHeight, 1, FramebufferManager.Mode.BLUR);
                    this.M = renderPipelineArray.textureWidth;
                    this.B = renderPipelineArray.textureHeight;
                    try (RenderPass object2 = commandEncoder.createRenderPass(() -> "Blacklist MotionBlur accumulate", this.f.pong.getColorAttachmentView(), OptionalInt.empty());){
                        Gpu.setPipeline((RenderPass)object2, (RenderPipeline)U);
                        object2.setUniform("MotionBlur", this.H.slice());
                        Gpu.bindTexture((RenderPass)object2, (String)"Source", (GpuTextureView)renderPipelineArray.getColorAttachmentView(), (GpuSampler)object);
                        Gpu.bindTexture((RenderPass)object2, (String)"History", (GpuTextureView)this.f.ping.getColorAttachmentView(), (GpuSampler)object);
                        Gpu.bindTexture((RenderPass)object2, (String)"Depth", (GpuTextureView)renderPipelineArray.getDepthAttachmentView(), (GpuSampler)object);
                        object2.draw(0, 3);
                    }
                    net.minecraft.client.gl.SimpleFramebuffer object2 = this.f.pong;
                    this.f.pong = this.f.ping;
                    this.f.ping = object2;
                    this.j = true;
                    string3 = "present";
                    try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist MotionBlur present", renderPipelineArray.getColorAttachmentView(), OptionalInt.empty());){
                        Gpu.setPipeline((RenderPass)renderPass, (RenderPipeline)b);
                        Gpu.bindTexture((RenderPass)renderPass, (String)"History", (GpuTextureView)((Framebuffer)object2).getColorAttachmentView(), (GpuSampler)object);
                        Gpu.bindTexture((RenderPass)renderPass, (String)"Depth", (GpuTextureView)renderPipelineArray.getDepthAttachmentView(), (GpuSampler)object);
                        renderPass.draw(0, 3);
                        break block44;
                    }
                }
                string3 = "streak";
                this.X.ensure(renderPipelineArray.textureWidth, renderPipelineArray.textureHeight, 1, FramebufferManager.Mode.COLOR);
                PostEffects.pass((RenderPipeline)ShaderManager.COPY, (Framebuffer)renderPipelineArray, (Framebuffer)this.X.ping);
                try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist MotionBlur streaks", renderPipelineArray.getColorAttachmentView(), OptionalInt.empty());){
                    Gpu.setPipeline((RenderPass)renderPass, (RenderPipeline)R);
                    renderPass.setUniform("MotionBlur", this.H.slice());
                    Gpu.bindTexture((RenderPass)renderPass, (String)"Source", (GpuTextureView)this.X.ping.getColorAttachmentView(), (GpuSampler)gpuSampler);
                    Gpu.bindTexture((RenderPass)renderPass, (String)"Depth", (GpuTextureView)renderPipelineArray.getDepthAttachmentView(), (GpuSampler)object);
                    renderPass.draw(0, 3);
                }
            }
            catch (RuntimeException runtimeException) {
                this.z = true;
                try {
                    this.close();
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                }
                BlacklistLog.error((String)"MotionBlur", (String)("MotionBlurRenderer stage=" + string3 + " mode=" + string + " framebuffer=scene; disabled until resource reload"), (Throwable)runtimeException);
            }
            finally {
                RenderProfiler.end((String)"MotionBlur", (long)l9);
            }
        }
    }

    public static float T(float f2, float f3, float f4) {
        return f2 + (f3 - f2) * (1.0f - (float)Math.exp(-f4 / 0.03f));
    }

    public static float Y(float f2, float f3) {
        return (float)Math.exp(-f2 / (f3 * 0.1f));
    }

    public static int C(String string) {
        return switch (string) {
            case "Low" -> 8;
            case "High" -> 20;
            default -> 12;
        };
    }

    public static Matrix4f c(float f2, float f3, float f4, float f5) {
        return r4.a(f4, f5).mul((Matrix4fc)r4.a(f2, f3).transpose());
    }

    private static Matrix4f a(float f2, float f3) {
        return new Matrix4f().rotateX((float)Math.toRadians(f3)).rotateY((float)Math.toRadians(f2) + (float)Math.PI);
    }

    public void invalidate() {
        this.j = false;
        this.g = false;
        this.i = 0.0f;
        this.D = 0.0f;
    }

    public void close() {
        this.invalidate();
        try {
            this.X.close();
            this.f.close();
        }
        finally {
            if (this.H != null) {
                this.H.close();
                this.H = null;
            }
        }
    }

    private static RenderPipeline P(String string, String string2, boolean bl, boolean bl2, boolean bl3) {
        RenderPipeline.Builder builder = RenderPipeline.builder(new RenderPipeline.Snippet[0]).withLocation(r4.R(string)).withVertexShader(r4.R("post/fullscreen")).withFragmentShader(r4.R("post/" + string2)).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false);
        if (bl) {
            builder.withSampler("Source");
        }
        if (!string2.equals("motion_blur")) {
            builder.withSampler("History");
        }
        builder.withSampler("Depth");
        if (bl2) {
            builder.withUniform("MotionBlur", UniformType.UNIFORM_BUFFER);
        }
        return builder.build();
    }

    private static Identifier R(String string) {
        return Identifier.of("blacklist-client", string);
    }
}

