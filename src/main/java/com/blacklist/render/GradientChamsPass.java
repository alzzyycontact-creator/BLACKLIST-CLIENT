/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.render.FrameBuffers;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SceneResources;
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
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.system.MemoryStack;

public final class GradientChamsPass
implements AutoCloseable {
    private static final int Y = 0;
    private static final double G = 1.0;
    private static final RenderPipeline O = GradientChamsPass.z("chams_edge", false);
    private static final RenderPipeline K = GradientChamsPass.Y();
    private static final RenderPipeline B = GradientChamsPass.z("chams_blur", false);
    private static final RenderPipeline D = GradientChamsPass.z("chams_composite", true);
    private static final RenderPipeline C = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(GradientChamsPass.G("chams_hand_mask")).withVertexShader(GradientChamsPass.G("post/fullscreen")).withFragmentShader(GradientChamsPass.G("post/chams_hand_mask")).withSampler("Before").withSampler("After").withSampler("HandDepth").withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    private final String e;
    private final FramebufferManager s = new FramebufferManager();
    private SimpleFramebuffer f;
    private FrameBuffers m;
    private RenderBatch w;
    private int x = -1;
    private boolean E;
    private boolean T;
    private boolean V;
    private boolean k;
    private boolean l;
    private boolean u;
    private float L;
    private ModelVisualRenderer.Material A;
    private static final long I = 5000000000L;
    private long N;

    public GradientChamsPass(String string) {
        this.e = string;
    }

    private static RenderPipeline Y() {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(GradientChamsPass.G("chams_entity_mask")).withVertexShader(GradientChamsPass.G("post/fullscreen")).withFragmentShader(GradientChamsPass.G("post/chams_entity_mask")).withSampler("Source").withSampler("ModelDepth").withSampler("SceneDepth").withUniform("ChamsParameters", UniformType.UNIFORM_BUFFER).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withoutBlend().withCull(false).build();
    }

    private static RenderPipeline z(String string, boolean bl) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withSampler("Source").withUniform("ChamsParameters", UniformType.UNIFORM_BUFFER);
        if (bl) {
            builder.withSampler("Glow");
        }
        if (bl) {
            builder.withBlend(BlendFunction.TRANSLUCENT);
        } else {
            builder.withoutBlend();
        }
        return builder.withLocation(GradientChamsPass.G(string)).withVertexShader(GradientChamsPass.G("post/fullscreen")).withFragmentShader(GradientChamsPass.G("post/" + string)).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    private boolean o() {
        boolean bl;
        boolean bl2 = bl = RenderSystem.outputColorTextureOverride == null && RenderSystem.outputDepthTextureOverride == null;
        if (!bl && !this.T) {
            this.T = true;
            BlacklistLog.warn(this.e, "Gradient capture skipped while another renderer owns the output attachments", new Object[0]);
        }
        return bl;
    }

    private boolean b() {
        if (this.x != PostEffects.resourceGeneration) {
            this.close();
            this.x = PostEffects.resourceGeneration;
            this.E = false;
            this.A = null;
        }
        if (this.E || !this.o()) {
            return false;
        }
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (this.f != null && (this.f.textureWidth != framebuffer.textureWidth || this.f.textureHeight != framebuffer.textureHeight)) {
                this.close();
            }
            if (this.f == null) {
                ShaderManager.check(O);
                ShaderManager.check(K);
                ShaderManager.check(B);
                ShaderManager.check(D);
                this.s.ensure(framebuffer.textureWidth, framebuffer.textureHeight, 1, FramebufferManager.Mode.MASK_AND_BLUR);
                this.f = new SimpleFramebuffer("Blacklist " + this.e + " gradient", framebuffer.textureWidth, framebuffer.textureHeight, false);
                this.m = new FrameBuffers(() -> "Blacklist " + this.e + " gradient parameters", 128, 80);
                BlacklistLog.info(this.e, "Gradient pass initialized {}x{}; four full-resolution targets", framebuffer.textureWidth, framebuffer.textureHeight);
            }
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.J("allocate/check", runtimeException);
            return false;
        }
    }

    public void entities(List<Model> list, MatrixStack matrixStack, GradientChamsSettings.Frame frame, boolean bl, ModelVisualRenderer.Material material2, double d, float f) {
        if (list.isEmpty()) {
            this.idle();
            return;
        }
        boolean blEntity = material2 != ModelVisualRenderer.Material.CHAMS_SURFACE;
        this.I((renderBatch, material) -> {
            boolean bl2d = material != ModelVisualRenderer.Material.CHAMS_SURFACE;
            for (Model model : list) {
                if (bl2d) {
                    ModelVisualRenderer.surfaceParameters(frame.entityColor() ? GradientChamsPass.d(model.color) : frame.color2(), d, f);
                }
                ModelVisualRenderer.draw(model.state, matrixStack, renderBatch, material, model.color, 1.0, false, false);
            }
        }, frame, blEntity, material2, "entity mask/composite");
    }

    public void surfaces(MaskGeometry maskGeometry, GradientChamsSettings.Frame frame, boolean bl, ModelVisualRenderer.Material material) {
        this.I(maskGeometry, frame, bl, material, "surface mask/composite");
    }

    public void idle() {
        long l = System.nanoTime();
        if (this.N == 0L) {
            this.N = l;
        } else if (l - this.N > 5000000000L) {
            this.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void I(MaskGeometry maskGeometry, GradientChamsSettings.Frame frame, boolean bl, ModelVisualRenderer.Material material, String string) {
        this.N = 0L;
        if (!this.b()) {
            return;
        }
        if (!ModelVisualRenderer.surfaceStyle(material) || material == this.A) {
            material = ModelVisualRenderer.Material.CHAMS_SURFACE;
        }
        boolean bl2 = material != ModelVisualRenderer.Material.CHAMS_SURFACE;
        boolean bl3 = false;
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        try {
            int[] nArray;
            this.l = true;
            this.u = bl;
            float f = bl2 ? (ModelVisualRenderer.emissive(material) ? 2.0f : 1.0f) : (this.L = 0.0f);
            if (SceneResources.depth() == null) {
                throw new IllegalStateException("scene-depth capture unavailable");
            }
            if (this.w == null) {
                this.w = new RenderBatch();
            }
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(this.s.mask.getColorAttachment(), 0);
            commandEncoder.clearDepthTexture(this.s.mask.getDepthAttachment(), 1.0);
            RenderSystem.outputColorTextureOverride = this.s.mask.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = this.s.mask.getDepthAttachmentView();
            try {
                ModelVisualRenderer.beginScreenArea(this.s.mask.textureWidth, this.s.mask.textureHeight);
                bl3 = bl2;
                maskGeometry.draw(this.w, material);
                this.w.draw();
                bl3 = false;
            }
            finally {
                nArray = ModelVisualRenderer.endScreenArea();
                RenderSystem.outputColorTextureOverride = gpuTextureView;
                RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            }
            if (nArray == null || nArray[2] > 0) {
                this.C(frame, nArray);
            }
        }
        catch (RuntimeException runtimeException) {
            if (bl3) {
                this.A = material;
                BlacklistLog.error(this.e, "stage=surface style " + String.valueOf((Object)material) + "; gradient surface retained until resource reload", runtimeException);
                this.close();
            } else {
                this.J(string, runtimeException);
            }
        }
        finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            if (this.w != null) {
                this.w.endFrame();
            }
            this.l = false;
            this.L = 0.0f;
        }
    }

    private static int d(int n) {
        return 0xFF000000 | (n >> 16 & 0xFF) * 56 / 255 << 16 | (n >> 8 & 0xFF) * 56 / 255 << 8 | (n & 0xFF) * 56 / 255;
    }

    public boolean beforeHand() {
        this.V = false;
        if (!this.b()) {
            return false;
        }
        try {
            if (!this.k) {
                ShaderManager.check(C);
                this.k = true;
            }
            PostEffects.pass(ShaderManager.COPY, StreamProofRuntime.handScene(MinecraftClient.getInstance().getFramebuffer()), (Framebuffer)this.f);
            this.V = true;
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.J("hand scene capture", runtimeException);
            return false;
        }
    }

    public void afterHand(GradientChamsSettings.Frame frame) {
        Framebuffer framebuffer = this.m();
        if (framebuffer == null) {
            return;
        }
        try {
            this.C(frame, null);
        }
        catch (RuntimeException runtimeException) {
            this.J("hand mask/composite", runtimeException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void afterHand(List<Region> list) {
        Framebuffer framebuffer = this.m();
        if (framebuffer == null) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            for (Region region : list) {
                this.v(O, (Framebuffer)this.s.mask, (Framebuffer)this.f, region.frame(), 0.0f, 0.0f, region);
                this.v(D, (Framebuffer)this.f, framebuffer, region.frame(), 0.0f, 0.0f, region);
            }
            SceneResources.colorChanged();
        }
        catch (RuntimeException runtimeException) {
            this.J("hand region composite", runtimeException);
        }
        finally {
            RenderProfiler.end(this.e + " gradient post", l);
        }
    }

    private Framebuffer m() {
        if (!this.V) {
            return null;
        }
        this.V = false;
        if (!this.o()) {
            this.close();
            return null;
        }
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (framebuffer.textureWidth != this.f.textureWidth || framebuffer.textureHeight != this.f.textureHeight) {
                this.close();
                return null;
            }
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist " + this.e + " silhouette", this.s.mask.getColorAttachmentView(), OptionalInt.empty());){
                Gpu.setPipeline(renderPass, C);
                GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                Gpu.bindTexture(renderPass, "Before", this.f.getColorAttachmentView(), gpuSampler);
                Gpu.bindTexture(renderPass, "After", StreamProofRuntime.handScene(framebuffer).getColorAttachmentView(), gpuSampler);
                Gpu.bindTexture(renderPass, "HandDepth", framebuffer.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                renderPass.draw(0, 3);
            }
            return framebuffer;
        }
        catch (RuntimeException runtimeException) {
            this.J("hand mask", runtimeException);
            return null;
        }
    }

    public static int[][] passAreas(int[] nArray, float f, float f2) {
        int n = (int)Math.ceil(Math.max(f, 1.0f));
        int n2 = f2 > 0.0f ? (int)Math.ceil(Math.clamp(f2, 1.0f, 32.0f)) : 0;
        int[] nArray2 = GradientChamsPass.g(nArray, n + n2 + 2);
        int[] nArray3 = GradientChamsPass.g(nArray2, n2 + 1);
        int[] nArray4 = GradientChamsPass.g(nArray3, n2 + 1);
        return new int[][]{GradientChamsPass.g(nArray4, n + 1), nArray4, nArray3, nArray2};
    }

    private static int[] g(int[] nArray, int n) {
        return new int[]{nArray[0] - n, nArray[1] - n, nArray[2] + 2 * n, nArray[3] + 2 * n};
    }

    private static Region n(int[][] nArray, int n, GradientChamsSettings.Frame frame) {
        if (nArray == null) {
            return null;
        }
        int[] nArray2 = nArray[n];
        return new Region(nArray2[0], nArray2[1], nArray2[2], nArray2[3], frame);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void C(GradientChamsSettings.Frame frame, int[] nArray) {
        long l = RenderProfiler.begin();
        try {
            int[][] nArray2 = null;
            int[][] nArray3 = nArray == null ? null : (nArray2 = GradientChamsPass.passAreas(nArray, frame.lineWidth(), frame.glowing() ? frame.radius() : 0.0f));
            if (this.l) {
                this.v(K, (Framebuffer)this.s.mask, (Framebuffer)this.s.ping, frame, 0.0f, 0.0f, GradientChamsPass.n(nArray2, 0, frame));
            }
            this.v(O, (Framebuffer)(this.l ? this.s.ping : this.s.mask), (Framebuffer)this.f, frame, 0.0f, 0.0f, GradientChamsPass.n(nArray2, 1, frame));
            if (frame.glowing()) {
                this.v(B, (Framebuffer)this.f, (Framebuffer)this.s.ping, frame, 1.0f, 0.0f, GradientChamsPass.n(nArray2, 2, frame));
                this.v(B, (Framebuffer)this.s.ping, (Framebuffer)this.s.pong, frame, 0.0f, 1.0f, GradientChamsPass.n(nArray2, 3, frame));
            }
            this.v(D, (Framebuffer)this.f, StreamProofRuntime.worldTarget(MinecraftClient.getInstance().getFramebuffer()), frame, 0.0f, 0.0f, GradientChamsPass.n(nArray2, 3, frame));
            SceneResources.colorChanged();
        }
        finally {
            RenderProfiler.end(this.e + " gradient post", l);
        }
    }

    private void v(RenderPipeline renderPipeline, Framebuffer framebuffer, Framebuffer framebuffer2, GradientChamsSettings.Frame frame, float f, float f2, Region region) {
        GpuBuffer gpuBuffer;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            ByteBuffer byteBuffer = memoryStack.malloc(80);
            byteBuffer.putFloat(frame.lineWidth()).putFloat(frame.scale()).putFloat(frame.fill()).putFloat(frame.outline());
            byteBuffer.putFloat(frame.entityColor() ? 1.0f : 0.0f).putFloat(frame.phase()).putFloat(frame.radius()).putFloat(frame.glowing() ? frame.intensity() : 0.0f);
            GradientChamsPass.Z(byteBuffer, frame.color1());
            GradientChamsPass.Z(byteBuffer, frame.color2());
            byteBuffer.putFloat(f).putFloat(f2).putFloat(this.u ? 1.0f : 0.0f).putFloat(this.L).flip();
            gpuBuffer = this.m.write(byteBuffer);
        }
        RenderPass memoryStack = commandEncoder.createRenderPass(() -> "Blacklist " + this.e + " " + String.valueOf(renderPipeline.getLocation()), framebuffer2.getColorAttachmentView(), OptionalInt.empty());
        try {
            Gpu.setPipeline((RenderPass)memoryStack, renderPipeline);
            if (region != null) {
                int n = Math.clamp((long)region.x(), 0, framebuffer2.textureWidth);
                int n2 = Math.clamp((long)region.y(), 0, framebuffer2.textureHeight);
                int n3 = Math.clamp((long)(region.x() + region.width()), n, framebuffer2.textureWidth);
                int n4 = Math.clamp((long)(region.y() + region.height()), n2, framebuffer2.textureHeight);
                memoryStack.enableScissor(n, framebuffer2.textureHeight - n4, n3 - n, n4 - n2);
            }
            memoryStack.setUniform("ChamsParameters", gpuBuffer.slice());
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            Gpu.bindTexture((RenderPass)memoryStack, "Source", framebuffer.getColorAttachmentView(), gpuSampler);
            if (renderPipeline == K) {
                GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                Gpu.bindTexture((RenderPass)memoryStack, "Source", framebuffer.getColorAttachmentView(), gpuSampler2);
                Gpu.bindTexture((RenderPass)memoryStack, "ModelDepth", this.s.mask.getDepthAttachmentView(), gpuSampler2);
                Gpu.bindTexture((RenderPass)memoryStack, "SceneDepth", SceneResources.depth(), gpuSampler2);
            }
            if (renderPipeline == D) {
                Gpu.bindTexture((RenderPass)memoryStack, "Glow", (frame.glowing() ? this.s.pong : this.f).getColorAttachmentView(), gpuSampler);
            }
            memoryStack.draw(0, 3);
            RenderProfiler.add(this.e + " fullscreen draws", 1L);
        }
        finally {
            if (memoryStack != null) {
                memoryStack.close();
            }
        }
    }

    private static void Z(ByteBuffer byteBuffer, int n) {
        byteBuffer.putFloat((float)(n >> 16 & 0xFF) / 255.0f).putFloat((float)(n >> 8 & 0xFF) / 255.0f).putFloat((float)(n & 0xFF) / 255.0f).putFloat((float)(n >>> 24) / 255.0f);
    }

    private void J(String string, RuntimeException runtimeException) {
        this.E = true;
        this.close();
        BlacklistLog.error(this.e, "stage=" + string + "; gradient pass disabled until resource reload; ordinary models retained", runtimeException);
    }

    @Override
    public void close() {
        this.V = false;
        this.k = false;
        this.N = 0L;
        SimpleFramebuffer simpleFramebuffer = this.f;
        this.f = null;
        FrameBuffers frameBuffers = this.m;
        this.m = null;
        RenderBatch renderBatch = this.w;
        this.w = null;
        RuntimeException runtimeException = null;
        Runnable[] runnableArray = new Runnable[4];
        runnableArray[0] = this.s::close;
        runnableArray[1] = () -> {
            if (simpleFramebuffer != null) {
                simpleFramebuffer.delete();
            }
        };
        runnableArray[2] = () -> {
            if (frameBuffers != null) {
                frameBuffers.close();
            }
        };
        runnableArray[3] = () -> {
            if (renderBatch != null) {
                renderBatch.close();
            }
        };
        for (Runnable runnable : runnableArray) {
            try {
                runnable.run();
            }
            catch (RuntimeException runtimeException2) {
                if (runtimeException == null) {
                    runtimeException = runtimeException2;
                    continue;
                }
                runtimeException.addSuppressed(runtimeException2);
            }
        }
        if (runtimeException != null) {
            BlacklistLog.error(this.e, "stage=cleanup; all gradient resource releases attempted", runtimeException);
        }
    }

    private static Identifier G(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    public static interface MaskGeometry {
        public void draw(RenderBatch var1, ModelVisualRenderer.Material var2);
    }

    public record Region(int x, int y, int width, int height, GradientChamsSettings.Frame frame) {
    }

    public record Model(EntityRenderState state, int color) {
    }
}

