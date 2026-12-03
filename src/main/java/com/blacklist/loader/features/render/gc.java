/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.loader.HandEcho
 *  com.blacklist.module.modules.render.EchoHand
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.ShaderManager
 *  com.blacklist.render.VisualClock
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.CameraState;
import com.blacklist.loader.HandEcho;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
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
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.system.MemoryStack;

public final class gc
implements HandEcho {
    private static final RenderPipeline m = gc.V("echo_hand", false);
    private static final RenderPipeline I = gc.V("echo_hand", true);
    private static final RenderPipeline Z = gc.V("hand_flame", false);
    private static final RenderPipeline o = gc.V("hand_flame", true);
    private SimpleFramebuffer i;
    private SimpleFramebuffer S;
    private SimpleFramebuffer a;
    private SimpleFramebuffer f;
    private GpuBuffer k;
    private int E = -1;
    private boolean H;
    private boolean F;
    private boolean N;
    private long w;
    private Object Q;
    private Object R;
    private String b;
    private double X;
    private double r;
    private double O;
    private float h = 0.016666668f;
    private final z V = new z();

    private static RenderPipeline V(String string, boolean bl) {
        RenderPipeline.Builder builder = RenderPipeline.builder(new RenderPipeline.Snippet[0]);
        for (int i2 = 0; i2 < 5; ++i2) {
            builder.withSampler("Sampler" + i2);
        }
        builder.withUniform("EchoParameters", UniformType.UNIFORM_BUFFER);
        if (bl) {
            builder.withBlend(gc.C(string));
        }
        return builder.withLocation(gc.H("core/" + string + (bl ? "_composite" : "_history"))).withVertexShader(gc.H("core/echo_hand")).withFragmentShader(gc.H("core/" + string)).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    private static BlendFunction C(String string) {
        return string.equals("hand_flame") ? BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA : BlendFunction.LIGHTNING;
    }

    public void validateContext() {
        if (this.Q != null && (this.Q != MinecraftClient.getInstance().world || this.R != MinecraftClient.getInstance().player)) {
            this.close();
        }
    }

    public boolean beforeHand(EchoHand echoHand) {
        if (this.E != PostEffects.resourceGeneration) {
            this.close();
            this.E = PostEffects.resourceGeneration;
            this.H = false;
        }
        if (this.H) {
            return false;
        }
        try {
            boolean bl;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Framebuffer framebuffer = minecraftClient.getFramebuffer();
            if (RenderSystem.outputColorTextureOverride != null || RenderSystem.outputDepthTextureOverride != null) {
                this.close();
                return false;
            }
            boolean bl2 = bl = this.i == null || this.i.textureWidth != framebuffer.textureWidth || this.i.textureHeight != framebuffer.textureHeight || this.Q != minecraftClient.world || this.R != minecraftClient.player || !((String)echoHand.mode.getValue()).equals(this.b) || gc.N(minecraftClient.player.getX(), minecraftClient.player.getY(), minecraftClient.player.getZ(), this.X, this.r, this.O) > 256.0;
            if (bl) {
                this.close();
                this.K(framebuffer.textureWidth, framebuffer.textureHeight);
                this.Q = minecraftClient.world;
                this.R = minecraftClient.player;
                this.b = (String)echoHand.mode.getValue();
            }
            this.X = minecraftClient.player.getX();
            this.r = minecraftClient.player.getY();
            this.O = minecraftClient.player.getZ();
            if (minecraftClient.isPaused() != this.N) {
                this.N = !this.N;
                BlacklistLog.debug((String)"EchoHand", (String)"Game {}; history keeps settling", (Object[])new Object[]{this.N ? "paused" : "resumed"});
            }
            float f2 = minecraftClient.player.getYaw();
            float f3 = minecraftClient.player.getPitch();
            float f4 = CameraState.handYaw((float)f2);
            if (!Float.isNaN(f4)) {
                f2 = f4;
                f3 = CameraState.handPitch();
            }
            this.V.X(f2, f3, echoHand.flame() ? 1.0f : ((Double)echoHand.lag.getValue()).floatValue());
            PostEffects.pass((RenderPipeline)ShaderManager.COPY, (Framebuffer)framebuffer, (Framebuffer)this.i);
            this.i.copyDepthFrom(framebuffer);
            this.F = true;
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.n("capture", runtimeException);
            return false;
        }
    }

    public void afterHand(EchoHand echoHand) {
        if (!this.F) {
            return;
        }
        this.F = false;
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            PostEffects.pass((RenderPipeline)ShaderManager.COPY, (Framebuffer)framebuffer, (Framebuffer)this.S);
            this.S.copyDepthFrom(framebuffer);
            long l5 = System.nanoTime();
            this.h = this.w == 0L ? 0.016666668f : (float)Math.clamp((double)(l5 - this.w) / 1.0E9, 0.0, 0.1);
            this.w = l5;
            this.K(echoHand.flame() ? Z : m, this.f, echoHand, 0.0f);
            SimpleFramebuffer simpleFramebuffer = this.a;
            this.a = this.f;
            this.f = simpleFramebuffer;
            this.K(echoHand.flame() ? o : I, framebuffer, echoHand, 1.0f);
        }
        catch (RuntimeException runtimeException) {
            this.n("history/composite", runtimeException);
        }
    }

    public void abortHand() {
        this.F = false;
        this.close();
    }

    private void K(int n2, int n3) {
        try {
            ShaderManager.check((RenderPipeline)m);
            ShaderManager.check((RenderPipeline)I);
            ShaderManager.check((RenderPipeline)Z);
            ShaderManager.check((RenderPipeline)o);
            this.i = new SimpleFramebuffer("Blacklist EchoHand before", n2, n3, true);
            this.S = new SimpleFramebuffer("Blacklist EchoHand after", n2, n3, true);
            this.a = new SimpleFramebuffer("Blacklist EchoHand history", n2, n3, false);
            this.f = new SimpleFramebuffer("Blacklist EchoHand next", n2, n3, false);
            this.k = RenderSystem.getDevice().createBuffer(() -> "Blacklist EchoHand material", 136, 96L);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(this.a.getColorAttachment(), 0);
            commandEncoder.clearColorTexture(this.f.getColorAttachment(), 0);
            BlacklistLog.info((String)"EchoHand", (String)"History initialized {}x{}; four targets, both hands/items", (Object[])new Object[]{n2, n3});
        }
        catch (RuntimeException runtimeException) {
            this.close();
            throw runtimeException;
        }
    }

    private void K(RenderPipeline renderPipeline, Framebuffer framebuffer, EchoHand echoHand, float f2) {
        Object object;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (MemoryStack object2 = MemoryStack.stackPush();){
            object = object2.malloc(96);
            ((ByteBuffer)object).putFloat(this.i.textureWidth).putFloat(this.i.textureHeight).putFloat(((Double)(echoHand.flame() ? echoHand.flameStrength : echoHand.strength).getValue()).floatValue()).putFloat(((Double)echoHand.radius.getValue()).floatValue());
            ((ByteBuffer)object).putFloat(((Double)echoHand.trail.getValue()).floatValue()).putFloat(((Double)echoHand.lag.getValue()).floatValue()).putFloat(f2).putFloat((float)VisualClock.time());
            ((ByteBuffer)object).putFloat(this.V.I).putFloat(this.V.P).putFloat((Boolean)echoHand.outsideOnly.getValue() != false ? 1.0f : 0.0f).putFloat(this.h);
            int n2 = echoHand.effectColor();
            ((ByteBuffer)object).putFloat((float)(n2 >> 16 & 0xFF) / 255.0f).putFloat((float)(n2 >> 8 & 0xFF) / 255.0f).putFloat((float)(n2 & 0xFF) / 255.0f).putFloat((float)(n2 >>> 24) / 255.0f);
            ((ByteBuffer)object).putFloat(((Double)echoHand.riseSpeed.getValue()).floatValue()).putFloat(((Double)echoHand.wobble.getValue()).floatValue()).putFloat(((Double)echoHand.length.getValue()).floatValue()).putFloat(((Double)echoHand.flameBrightness.getValue()).floatValue());
            ((ByteBuffer)object).putFloat(((Double)echoHand.width.getValue()).floatValue()).putFloat(((Double)echoHand.fire.getValue()).floatValue()).putFloat(((Double)echoHand.turbulence.getValue()).floatValue()).putFloat(0.0f).flip();
            commandEncoder.writeToBuffer(this.k.slice(), (ByteBuffer)object);
        }
        RenderPass object2 = commandEncoder.createRenderPass(() -> "Blacklist EchoHand history/composite", framebuffer.getColorAttachmentView(), OptionalInt.empty());
        try {
            Gpu.setPipeline((RenderPass)object2, (RenderPipeline)renderPipeline);
            object2.setUniform("EchoParameters", this.k.slice());
            object = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            Gpu.bindTexture((RenderPass)object2, (String)"Sampler0", (GpuTextureView)this.S.getColorAttachmentView(), (GpuSampler)object);
            Gpu.bindTexture((RenderPass)object2, (String)"Sampler1", (GpuTextureView)this.i.getColorAttachmentView(), (GpuSampler)object);
            Gpu.bindTexture((RenderPass)object2, (String)"Sampler2", (GpuTextureView)this.a.getColorAttachmentView(), (GpuSampler)object);
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            Gpu.bindTexture((RenderPass)object2, (String)"Sampler3", (GpuTextureView)this.S.getDepthAttachmentView(), (GpuSampler)gpuSampler);
            Gpu.bindTexture((RenderPass)object2, (String)"Sampler4", (GpuTextureView)this.i.getDepthAttachmentView(), (GpuSampler)gpuSampler);
            object2.draw(0, 3);
        }
        finally {
            if (object2 != null) {
                object2.close();
            }
        }
    }

    private void n(String string, RuntimeException runtimeException) {
        this.H = true;
        this.close();
        BlacklistLog.error((String)"EchoHand", (String)("stage=" + string + "; history disabled until resource reload"), (Throwable)runtimeException);
    }

    public void close() {
        SimpleFramebuffer[] SimpleFramebufferArray = new SimpleFramebuffer[]{this.i, this.S, this.a, this.f};
        this.f = null;
        this.a = null;
        this.S = null;
        this.i = null;
        GpuBuffer gpuBuffer = this.k;
        this.k = null;
        this.F = false;
        this.R = null;
        this.Q = null;
        this.b = null;
        this.V.reset();
        this.w = 0L;
        RuntimeException runtimeException = null;
        for (SimpleFramebuffer simpleFramebuffer : SimpleFramebufferArray) {
            if (simpleFramebuffer == null) continue;
            try {
                simpleFramebuffer.delete();
            }
            catch (RuntimeException runtimeException2) {
                if (runtimeException == null) {
                    runtimeException = runtimeException2;
                    continue;
                }
                runtimeException.addSuppressed(runtimeException2);
            }
        }
        if (gpuBuffer != null) {
            try {
                gpuBuffer.close();
            }
            catch (RuntimeException runtimeException3) {
                if (runtimeException == null) {
                    runtimeException = runtimeException3;
                }
                runtimeException.addSuppressed(runtimeException3);
            }
        }
        if (runtimeException != null) {
            BlacklistLog.error((String)"EchoHand", (String)"stage=cleanup; attachments released", runtimeException);
        }
    }

    public static double N(double d2, double d3, double d4, double d5, double d6, double d7) {
        double d8 = d2 - d5;
        double d9 = d3 - d6;
        double d10 = d4 - d7;
        return d8 * d8 + d9 * d9 + d10 * d10;
    }

    private static Identifier H(String string) {
        return Identifier.of("blacklist-client", string);
    }

    public static final class z {
        public float I;
        public float P;
        private float x;
        private float s;
        private float l;
        private float K;
        private boolean U;

        public void X(float f2, float f3, float f4) {
            if (!this.U) {
                this.x = f2;
                this.s = f3;
                this.U = true;
                return;
            }
            float f5 = MathHelper.wrapDegrees(f2 - this.x);
            float f6 = f3 - this.s;
            this.x = f2;
            this.s = f3;
            float f7 = MathHelper.clamp(f5 * 0.002f * f4, -0.065f, 0.065f);
            float f8 = MathHelper.clamp(-f6 * 0.002f * f4, -0.065f, 0.065f);
            this.l = (this.l + (f7 - this.I) * 0.18f) * 0.74f;
            this.K = (this.K + (f8 - this.P) * 0.18f) * 0.74f;
            this.I = MathHelper.clamp((this.I + this.l) * 0.92f, -0.075f, 0.075f);
            this.P = MathHelper.clamp((this.P + this.K) * 0.92f, -0.075f, 0.075f);
        }

        public void reset() {
            this.U = false;
            this.K = 0.0f;
            this.l = 0.0f;
            this.s = 0.0f;
            this.x = 0.0f;
            this.P = 0.0f;
            this.I = 0.0f;
        }
    }
}

