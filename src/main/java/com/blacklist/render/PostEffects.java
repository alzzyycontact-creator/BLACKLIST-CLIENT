/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.MinecraftClient
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.render.EntityMaskRenderer;
import com.blacklist.render.FrameBuffers;
import com.blacklist.render.FramebufferManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.HandChamsRenderer;
import com.blacklist.render.HudText;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.LocalizedRefraction;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.SceneResources;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.UiFont;
import com.blacklist.render.UiGoo;
import com.blacklist.render.VisualEffects;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.block.PlacementHighlight;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.system.MemoryStack;

public final class PostEffects {
    public static Quality bloom = Quality.Medium;
    public static Quality blur = Quality.Medium;
    public static Supplier<Quality> qualityCap = () -> null;
    private static Quality p;
    public static Framebuffer compositeTargetOverride;
    static final int BLUR_LEVELS = 6;
    private static final FramebufferManager f;
    private static final FramebufferManager[] D;
    private static Framebuffer x;
    private static BlurChain j;
    private static FrameBuffers R;
    private static final FramebufferManager L;
    private static final FramebufferManager u;
    private static boolean h;
    private static boolean k;
    private static long C;
    private static long O;
    public static int resourceGeneration;
    private static Quality y;
    private static Quality S;
    public static float intensity;
    public static float radius;
    private static FrameBuffers Q;
    private static boolean z;
    private static final List<float[]> G;
    private static int o;

    public static Quality effectiveBloom() {
        Quality quality = p;
        return quality != null && quality.ordinal() < bloom.ordinal() ? quality : bloom;
    }

    public static Quality effectiveBlur() {
        return p != null && p.ordinal() < blur.ordinal() ? p : blur;
    }

    private static Framebuffer o() {
        return compositeTargetOverride != null ? compositeTargetOverride : MinecraftClient.getInstance().getFramebuffer();
    }

    public static int bloomPassCount(Quality quality) {
        if (quality == Quality.Off) {
            return 0;
        }
        int n = quality.passes * 2 + 1;
        if (quality.ordinal() >= Quality.Medium.ordinal()) {
            n += Quality.Medium.passes * 2 + 1;
        }
        if (quality.ordinal() >= Quality.High.ordinal()) {
            n += quality.passes * 2 + 1;
        }
        return n;
    }

    static int bloomScaleCount(Quality quality) {
        return quality == Quality.Off ? 0 : (quality.ordinal() >= Quality.High.ordinal() ? 3 : (quality == Quality.Medium ? 2 : 1));
    }

    static float blurTexelStep(float f, int n) {
        if (n < 1 || !Float.isFinite(f) || f < 0.0f) {
            throw new IllegalArgumentException("Invalid blur footprint");
        }
        return f / (float)n;
    }

    public static BlurChain blurChain(Quality quality, int n, int n2, int n3) {
        int n4 = 0;
        if (quality == Quality.Off || n <= 0 || n2 < 1 || n3 < 1) {
            return null;
        }
        int n5 = switch (Math.min(n, 4)) {
            case 1 -> 3;
            case 2 -> 4;
            default -> 5;
        };
        float f = switch (Math.min(n, 4)) {
            case 1 -> 1.0f;
            case 2 -> 1.25f;
            case 3 -> 1.5f;
            default -> 2.25f;
        };
        switch (quality.ordinal()) {
            case 1: {
                int n6 = 2;
                break;
            }
            case 2: {
                int n6 = 1;
                break;
            }
            default: {
                int n6 = n4 = 0;
            }
        }
        if (quality == Quality.Low) {
            --n5;
        }
        for (n5 = Math.min(n5, 6); n5 > 1 && (n2 >> n5 < 8 || n3 >> n5 < 8); --n5) {
        }
        n4 = Math.min(n4, n5);
        return new BlurChain(n5, n4, f);
    }

    public static void beginExtraction() {
        UiFont.beginExtraction();
        z = false;
        G.clear();
        PostEffects.blurStrength(2);
    }

    public static void blurStrength(int n) {
        o = Math.clamp((long)n, 0, 4);
    }

    public static boolean blurActive() {
        return effectiveBlur() != Quality.Off && o > 0;
    }

    public static void blurScene() {
        if (o > 0) {
            z = true;
        }
    }

    public static void blurPanel(int n, int n2, int n3, int n4) {
        PostEffects.blurPanel(n, n2, n3, n4, 0.0f, 1.0f);
    }

    public static void blurPanel(float f, float f2, float f3, float f4, float f5, float f6) {
        PostEffects.blurPanel(f, f2, f3, f4, f5, f5, f5, f5, f6);
    }

    public static void blurPanel(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9) {
        if (!(o > 0 && G.size() < 32 && f3 > 0.0f && f4 > 0.0f && f9 > 0.004f)) {
            return;
        }
        G.add(new float[]{f, f2, f3, f4, Math.max(0.0f, f5), Math.max(0.0f, f6), Math.max(0.0f, f7), Math.max(0.0f, f8), Math.min(1.0f, f9)});
    }

    public static void beforeGui() {
        RoundedUi.prepare();
        HudText.prepare();
        UiGoo.prepare();
        if (StreamProofRuntime.hidingInterface()) {
            if (z || !G.isEmpty()) {
                PostEffects.Y();
            }
            return;
        }
        PostEffects.h(MinecraftClient.getInstance().getFramebuffer());
    }

    private static void h(Framebuffer framebuffer) {
        if (z) {
            PostEffects.b(framebuffer);
        } else {
            for (float[] fArray : G) {
                PostEffects.q(framebuffer, fArray);
            }
        }
    }

    public static GpuTextureView blurredScene() {
        return PostEffects.Y() ? x.getColorAttachmentView() : null;
    }

    public static boolean sceneBlurRequested() {
        return z;
    }

    public static List<int[]> blurPanelRequests() {
        ArrayList<int[]> arrayList = new ArrayList<int[]>(G.size());
        for (float[] fArray : G) {
            int n = (int)Math.floor(fArray[0]);
            int n2 = (int)Math.floor(fArray[1]);
            arrayList.add(new int[]{n, n2, (int)Math.ceil(fArray[0] + fArray[2]) - n, (int)Math.ceil(fArray[1] + fArray[3]) - n2});
        }
        return arrayList;
    }

    public static void beginFrame() {
        ++C;
        p = qualityCap.get();
        EffectBudgets.applyCap(p);
        Quality quality = PostEffects.effectiveBloom();
        if (y != quality) {
            f.close();
            L.close();
            u.close();
            BlacklistLog.info("Bloom", "Quality changed: {}", new Object[]{quality});
            y = quality;
        }
        if (S != effectiveBlur()) {
            if (effectiveBlur() == Quality.Off) {
                PostEffects.b();
            }
            BlacklistLog.debug("Blur", "Quality: {}", new Object[]{blur});
            S = effectiveBlur();
        }
    }

    private static void p() {
        if (!k) {
            for (RenderPipeline renderPipeline : new RenderPipeline[]{ShaderManager.HORIZONTAL, ShaderManager.VERTICAL, ShaderManager.COPY, ShaderManager.COMPOSITE, ShaderManager.BLUR_DOWN, ShaderManager.BLUR_UP, ShaderManager.BLUR_PANEL}) {
                ShaderManager.check(renderPipeline);
            }
            k = true;
            BlacklistLog.info("Shader", "Post pipelines initialized", new Object[0]);
        }
    }

    public static void pass(RenderPipeline renderPipeline, Framebuffer framebuffer, Framebuffer framebuffer2) {
        PostEffects.U(renderPipeline, framebuffer, framebuffer2, 1.0f);
    }

    private static void U(RenderPipeline renderPipeline, Framebuffer framebuffer, Framebuffer framebuffer2, float f) {
        MemoryStack memoryStack;
        boolean bl = renderPipeline != ShaderManager.COPY;
        GpuBuffer gpuBuffer = null;
        if (bl) {
            if (Q == null) {
                Q = new FrameBuffers(() -> "Blacklist post parameters", 128, 16);
            }
            memoryStack = MemoryStack.stackPush();
            try {
                ByteBuffer byteBuffer = memoryStack.malloc(16);
                int n = Math.max(1, PostEffects.bloomScaleCount(PostEffects.effectiveBloom()));
                byteBuffer.putFloat(intensity / (float)n).putFloat(f).putFloat(PostEffects.blurTexelStep(f, framebuffer2.textureWidth)).putFloat(PostEffects.blurTexelStep(f, framebuffer2.textureHeight)).flip();
                gpuBuffer = Q.write(byteBuffer);
            }
            finally {
                if (memoryStack != null) {
                    memoryStack.close();
                }
            }
        }
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist post " + String.valueOf(renderPipeline.getLocation()), framebuffer2.getColorAttachmentView(), OptionalInt.empty());
        try {
            Gpu.setPipeline((RenderPass)renderPass, renderPipeline);
            if (gpuBuffer != null) {
                renderPass.setUniform("PostParameters", gpuBuffer.slice());
            }
            Gpu.bindTexture((RenderPass)renderPass, "Source", framebuffer.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            renderPass.draw(0, 3);
            RenderProfiler.add("Post fullscreen draws", 1L);
        }
        finally {
            if (renderPass != null) {
                renderPass.close();
            }
        }
    }

    public static void copyScene(Framebuffer framebuffer) {
        PostEffects.p();
        PostEffects.pass(ShaderManager.COPY, MinecraftClient.getInstance().getFramebuffer(), framebuffer);
    }

    private static void E(Framebuffer framebuffer, FramebufferManager framebufferManager, Quality quality) {
        PostEffects.F(framebuffer, framebufferManager, quality, 1.0f);
    }

    private static void F(Framebuffer framebuffer, FramebufferManager framebufferManager, Quality quality, float f) {
        PostEffects.f(framebuffer, framebufferManager, quality, f, 0);
    }

    private static void f(Framebuffer framebuffer, FramebufferManager framebufferManager, Quality quality, float f, int n) {
        PostEffects.U(ShaderManager.HORIZONTAL, framebuffer, (Framebuffer)framebufferManager.ping, f);
        PostEffects.U(ShaderManager.VERTICAL, (Framebuffer)framebufferManager.ping, (Framebuffer)framebufferManager.pong, f);
        for (int i = 1; i < quality.passes + n; ++i) {
            PostEffects.U(ShaderManager.HORIZONTAL, (Framebuffer)framebufferManager.pong, (Framebuffer)framebufferManager.ping, f);
            PostEffects.U(ShaderManager.VERTICAL, (Framebuffer)framebufferManager.ping, (Framebuffer)framebufferManager.pong, f);
        }
    }

    public static Framebuffer beginGlow() {
        Quality quality = PostEffects.effectiveBloom();
        if (h || quality == Quality.Off) {
            return null;
        }
        try {
            PostEffects.p();
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            f.ensure(framebuffer.textureWidth, framebuffer.textureHeight, quality.divisor, true);
            PostEffects.f.mask.copyDepthFrom(framebuffer);
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(PostEffects.f.mask.getColorAttachment(), 0);
            return PostEffects.f.mask;
        }
        catch (RuntimeException runtimeException) {
            PostEffects.b("Bloom", runtimeException);
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void compositeGlow() {
        Quality quality = PostEffects.effectiveBloom();
        if (h || quality == Quality.Off || PostEffects.f.mask == null) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            PostEffects.F((Framebuffer)PostEffects.f.mask, f, quality, radius);
            Framebuffer framebuffer = PostEffects.o();
            PostEffects.pass(ShaderManager.COMPOSITE, (Framebuffer)PostEffects.f.pong, framebuffer);
            if (quality.ordinal() >= Quality.Medium.ordinal()) {
                L.ensure(framebuffer.textureWidth, framebuffer.textureHeight, Math.max(4, quality.divisor * 2), false);
                PostEffects.F((Framebuffer)PostEffects.f.pong, L, Quality.Medium, radius);
                PostEffects.pass(ShaderManager.COMPOSITE, (Framebuffer)PostEffects.L.pong, framebuffer);
            }
            if (quality.ordinal() >= Quality.High.ordinal()) {
                u.ensure(framebuffer.textureWidth, framebuffer.textureHeight, Math.max(8, quality.divisor * 4), false);
                PostEffects.F((Framebuffer)PostEffects.L.pong, u, quality, radius);
                PostEffects.pass(ShaderManager.COMPOSITE, (Framebuffer)PostEffects.u.pong, framebuffer);
            }
        }
        catch (RuntimeException runtimeException) {
            PostEffects.b("Bloom", runtimeException);
        }
        finally {
            RenderProfiler.end("Bloom", l);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean Y() {
        if (h || effectiveBlur() == Quality.Off) {
            return false;
        }
        if (O == C) {
            return true;
        }
        long l = RenderProfiler.begin();
        try {
            int n;
            PostEffects.p();
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            BlurChain blurChain = PostEffects.blurChain(effectiveBlur(), o, framebuffer.textureWidth, framebuffer.textureHeight);
            if (blurChain == null) {
                boolean bl = false;
                return bl;
            }
            if (!blurChain.equals(j)) {
                for (int i = 0; i < D.length; ++i) {
                    if (i >= blurChain.output() && i <= blurChain.depth()) continue;
                    D[i].close();
                }
                BlacklistLog.debug("Blur", "Chain: {} halvings, read at 1/{}, offset {}, {} passes, {} reads per pixel", blurChain.depth(), 1 << blurChain.output(), Float.valueOf(blurChain.offset()), blurChain.passes(), String.format(Locale.ROOT, "%.2f", blurChain.readsPerPixel()));
                j = blurChain;
            }
            Framebuffer framebuffer2 = framebuffer;
            for (n = 1; n <= blurChain.depth(); ++n) {
                D[n].ensure(framebuffer.textureWidth, framebuffer.textureHeight, 1 << n, FramebufferManager.Mode.COLOR);
                PostEffects.U(ShaderManager.BLUR_DOWN, framebuffer2, (Framebuffer)PostEffects.D[n].ping, blurChain.offset());
                framebuffer2 = PostEffects.D[n].ping;
            }
            for (n = blurChain.depth() - 1; n >= blurChain.output(); --n) {
                D[n].ensure(framebuffer.textureWidth, framebuffer.textureHeight, 1 << n, FramebufferManager.Mode.COLOR);
                PostEffects.U(ShaderManager.BLUR_UP, framebuffer2, (Framebuffer)PostEffects.D[n].ping, blurChain.offset());
                framebuffer2 = PostEffects.D[n].ping;
            }
            x = framebuffer2;
            O = C;
            n = 1;
            return n != 0;
        }
        catch (RuntimeException runtimeException) {
            PostEffects.b("Blur", runtimeException);
            boolean bl = false;
            return bl;
        }
        finally {
            RenderProfiler.end("Blur", l);
        }
    }

    private static void b(Framebuffer framebuffer) {
        if (PostEffects.Y()) {
            try {
                PostEffects.pass(ShaderManager.COPY, x, framebuffer);
            }
            catch (RuntimeException runtimeException) {
                PostEffects.b("Blur", runtimeException);
            }
        }
    }

    static float[] panelPixels(float f, float f2, float f3, float f4, float f5, int n) {
        return new float[]{f * f5, (float)n - (f2 + f4) * f5, (f + f3) * f5, (float)n - f2 * f5};
    }

    private static void q(Framebuffer framebuffer, float[] fArray) {
        if (!PostEffects.Y()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        float f = minecraftClient.getWindow().getScaleFactor();
        float[] fArray2 = PostEffects.panelPixels(fArray[0], fArray[1], fArray[2], fArray[3], f, framebuffer.textureHeight);
        int n = Math.max(0, (int)Math.floor(fArray2[0]));
        int n2 = Math.max(0, (int)Math.floor(fArray2[1]));
        int n3 = Math.min(framebuffer.textureWidth, (int)Math.ceil(fArray2[2]));
        int n4 = Math.min(framebuffer.textureHeight, (int)Math.ceil(fArray2[3]));
        if (n3 <= n || n4 <= n2) {
            return;
        }
        try {
            GpuBuffer gpuBuffer;
            if (R == null) {
                R = new FrameBuffers(() -> "Blacklist panel blur parameters", 128, 48);
            }
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                ByteBuffer byteBuffer = memoryStack.malloc(48);
                byteBuffer.putFloat(fArray2[0]).putFloat(fArray2[1]).putFloat(fArray2[2]).putFloat(fArray2[3]).putFloat(fArray[5] * f).putFloat(fArray[6] * f).putFloat(fArray[4] * f).putFloat(fArray[7] * f).putFloat(fArray[8]).putFloat(0.0f).putFloat(0.0f).putFloat(0.0f).flip();
                gpuBuffer = R.write(byteBuffer);
            }
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist panel blur", framebuffer.getColorAttachmentView(), OptionalInt.empty());
            try {
                Gpu.setPipeline((RenderPass)renderPass, ShaderManager.BLUR_PANEL);
                renderPass.setUniform("PanelParameters", gpuBuffer.slice());
                Gpu.bindTexture((RenderPass)renderPass, "Source", x.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
                renderPass.enableScissor(n, n2, n3 - n, n4 - n2);
                renderPass.draw(0, 3);
                RenderProfiler.add("Post fullscreen draws", 1L);
            }
            finally {
                if (renderPass != null) {
                    renderPass.close();
                }
            }
        }
        catch (RuntimeException runtimeException) {
            PostEffects.b("Blur", runtimeException);
        }
    }

    private static void b() {
        RuntimeException runtimeException = null;
        for (FramebufferManager framebufferManager : D) {
            try {
                framebufferManager.close();
            }
            catch (RuntimeException runtimeException2) {
                if (runtimeException == null) {
                    runtimeException = runtimeException2;
                    continue;
                }
                runtimeException.addSuppressed(runtimeException2);
            }
        }
        x = null;
        j = null;
        if (runtimeException != null) {
            throw runtimeException;
        }
    }

    private static void b(String string, RuntimeException runtimeException) {
        h = true;
        BlacklistLog.error(string, "Post-processing disabled for this session; see shader/compiler diagnostics", runtimeException);
        PostEffects.close();
    }

    public static void close() {
        f.close();
        L.close();
        u.close();
        PostEffects.b();
        WorldColor.closeGrade();
        MotionBlur.closeResources();
        EntityMaskRenderer.close();
        HandChamsRenderer.close();
        Chams chams = Chams.getInstance();
        if (chams != null) {
            chams.clear();
        }
        PlacementHighlight.closeSurfaces();
        ModelVisualRenderer.clear();
        if (Q != null) {
            Q.close();
            Q = null;
        }
        if (R != null) {
            R.close();
            R = null;
        }
        k = false;
        O = -1L;
    }

    public static void reload() {
        ++resourceGeneration;
        StreamProofRuntime.reloadLayers();
        VisualEffects.clear();
        VisualRuntime.stage("Scene resource cleanup", SceneResources::close);
        VisualRuntime.stage("Refraction cleanup", LocalizedRefraction::close);
        RoundedUi.reload();
        HudText.reload();
        UiGoo.reload();
        SoftParticles.close();
        Trails.clearGhosts();
        KillFX killFX = KillFX.getInstance();
        if (killFX != null) {
            killFX.clear();
        }
        PostEffects.close();
        h = false;
        BlacklistLog.info("Shader", "Resources reloaded; post pipelines will be checked on next use", new Object[0]);
    }

    static {
        f = new FramebufferManager();
        D = new FramebufferManager[7];
        for (int i = 0; i < D.length; ++i) {
            PostEffects.D[i] = new FramebufferManager();
        }
        L = new FramebufferManager();
        u = new FramebufferManager();
        O = -1L;
        intensity = 0.55f;
        radius = 1.0f;
        G = new ArrayList<float[]>();
        o = 2;
    }

    public static enum Quality {

        Off(0, 0),
        Low(4, 1),
        Medium(2, 1),
        High(2, 2),
        Ultra(1, 2);
        final int divisor;
        final int passes;

        private Quality(int n2, int n3) {
            this.divisor = n2;
            this.passes = n3;
        }

    }

    public record BlurChain(int depth, int output, float offset) {
        public int passes() {
            return this.depth + this.depth - this.output;
        }

        public double readsPerPixel() {
            int n;
            double d = 0.0;
            for (n = 1; n <= this.depth; ++n) {
                d += 5.0 / Math.pow(4.0, n);
            }
            for (n = this.output; n < this.depth; ++n) {
                d += 8.0 / Math.pow(4.0, n);
            }
            return d;
        }
    }
}

