/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.platform.DestFactor
 *  com.mojang.blaze3d.platform.SourceFactor
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.gui.render.GuiRenderer
 *  net.minecraft.client.gui.render.BannerResultGuiElementRenderer
 *  net.minecraft.client.gui.render.BookModelGuiElementRenderer
 *  net.minecraft.client.gui.render.EntityGuiElementRenderer
 *  net.minecraft.client.gui.render.ProfilerChartGuiElementRenderer
 *  net.minecraft.client.gui.render.SignGuiElementRenderer
 *  net.minecraft.client.gui.render.PlayerSkinGuiElementRenderer
 *  net.minecraft.client.gui.render.state.GuiRenderState
 *  net.minecraft.client.gui.render.state.GuiRenderState$LayerFilter
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.texture.SpriteHolder
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.render.gizmo.GizmoDrawerImpl
 *  net.minecraft.world.debug.gizmo.GizmoDrawer
 *  net.minecraft.world.debug.gizmo.GizmoCollectorImpl$Entry
 *  net.minecraft.util.Util
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumerProvider
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.joml.Matrix4f
 */
package com.blacklist.render.streamproof;

import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.BannerResultGuiElementRenderer;
import net.minecraft.client.gui.render.BookModelGuiElementRenderer;
import net.minecraft.client.gui.render.EntityGuiElementRenderer;
import net.minecraft.client.gui.render.ProfilerChartGuiElementRenderer;
import net.minecraft.client.gui.render.SignGuiElementRenderer;
import net.minecraft.client.gui.render.PlayerSkinGuiElementRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.gizmo.GizmoDrawerImpl;
import net.minecraft.world.debug.gizmo.GizmoDrawer;
import net.minecraft.world.debug.gizmo.GizmoCollectorImpl;
import net.minecraft.util.Util;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;

final class StreamProofLayers {
    private static final int Z = 0;
    private static final double p = 1.0;
    private static final int T = 3;
    static final RenderPipeline PACK = StreamProofLayers.f("streamproof_pack", "Interface", "Effects");
    static final RenderPipeline PACK_INTERFACE = StreamProofLayers.f("streamproof_pack_interface", "Interface");
    static final RenderPipeline OPAQUE_BLUR = StreamProofLayers.f("streamproof_opaque_blur", "Source");
    static final RenderPipeline HAND_COVER = StreamProofLayers.u("streamproof_hand_cover", StreamProofLayers.P(), "Scene", "Depth");
    static final RenderPipeline SKY = StreamProofLayers.u("streamproof_sky", StreamProofLayers.P(), "Sky", "Depth");
    private final GuiRenderState v = new GuiRenderState();
    private GuiRenderer q;
    private SimpleFramebuffer G;
    private SimpleFramebuffer y;
    private SimpleFramebuffer j;
    private SimpleFramebuffer r;
    private SimpleFramebuffer g;
    private SimpleFramebuffer l;
    private boolean N;
    private GpuBufferSlice S;
    private long O = -1L;
    private final Slot[] J = new Slot[3];
    private boolean D;
    private boolean o;
    private boolean s;
    private boolean b;
    private long M = -1L;
    private long K = -1L;
    private int P;

    StreamProofLayers() {
    }

    private static BlendFunction P() {
        return new BlendFunction(SourceFactor.ONE_MINUS_DST_ALPHA, DestFactor.ONE, SourceFactor.ONE_MINUS_DST_ALPHA, DestFactor.ONE);
    }

    GuiRenderState interfaceState() {
        return this.v;
    }

    boolean isInterfaceRenderer(Object object) {
        return object != null && object == this.q;
    }

    void guiFog(GpuBufferSlice gpuBufferSlice) {
        this.S = gpuBufferSlice;
    }

    Framebuffer interfaceTarget() {
        return this.G;
    }

    boolean failed() {
        return this.o;
    }

    boolean routingEffects() {
        return this.P > 0;
    }

    boolean effectsUsed(long l) {
        return this.M == l;
    }

    Framebuffer effectsTargetIfRouting() {
        return this.P > 0 ? this.y : null;
    }

    boolean hasInterfaceContent() {
        boolean[] blArray = new boolean[]{false};
        this.v.forEachSimpleElement(simpleGuiElementRenderState -> {
            blArray[0] = true;
        }, GuiRenderState.LayerFilter.field_60315);
        if (!blArray[0]) {
            this.v.forEachTextElement(value2 -> {
                blArray[0] = true;
            });
        }
        if (!blArray[0]) {
            this.v.forEachItemElement(value -> {
                blArray[0] = true;
            });
        }
        if (!blArray[0]) {
            this.v.forEachSpecialElement(value3 -> {
                blArray[0] = true;
            });
        }
        return blArray[0];
    }

    void beginWorld(long l) {
        if (this.M == l) {
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        this.y = StreamProofLayers.j(this.y, "Blacklist Stream Proof effects", framebuffer.textureWidth, framebuffer.textureHeight, true);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        commandEncoder.clearColorTexture(this.y.getColorAttachment(), 0);
        this.M = l;
        this.s = false;
        this.b = false;
    }

    Framebuffer worldTarget(long l) {
        this.beginWorld(l);
        this.j();
        return this.y;
    }

    private void j() {
        if (this.s) {
            return;
        }
        this.y.copyDepthFrom(MinecraftClient.getInstance().getFramebuffer());
        this.s = true;
    }

    Framebuffer skyTarget(long l) {
        this.beginWorld(l);
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        this.j = StreamProofLayers.j(this.j, "Blacklist Stream Proof sky", framebuffer.textureWidth, framebuffer.textureHeight, true);
        if (!this.b) {
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.j.getColorAttachment(), 0, this.j.getDepthAttachment(), 1.0);
            this.b = true;
        }
        return this.j;
    }

    void composeSky(long l, boolean bl) {
        if (!this.b || this.M != l || this.o) {
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        this.j();
        Framebuffer framebuffer2 = bl ? this.y : framebuffer;
        try {
            this.z();
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist Stream Proof sky", this.y.getColorAttachmentView(), OptionalInt.empty());){
                Gpu.setPipeline(renderPass, SKY);
                Gpu.bindTexture(renderPass, "Sky", this.j.getColorAttachmentView(), gpuSampler);
                Gpu.bindTexture(renderPass, "Depth", framebuffer2.getDepthAttachmentView(), gpuSampler);
                renderPass.draw(0, 3);
            }
        }
        catch (RuntimeException runtimeException) {
            this.p("sky", runtimeException);
        }
    }

    void captureHandBackdrop(long l) {
        if (this.M != l || this.o) {
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        try {
            this.g = StreamProofLayers.j(this.g, "Blacklist Stream Proof hand backdrop", framebuffer.textureWidth, framebuffer.textureHeight, false);
            PostEffects.pass(ShaderManager.COPY, framebuffer, (Framebuffer)this.g);
        }
        catch (RuntimeException runtimeException) {
            this.p("hand backdrop", runtimeException);
        }
    }

    void coverVanillaHand(long l) {
        if (this.M != l || this.o || this.g == null) {
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        try {
            this.z();
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist Stream Proof hand cover", this.y.getColorAttachmentView(), OptionalInt.empty());){
                Gpu.setPipeline(renderPass, HAND_COVER);
                Gpu.bindTexture(renderPass, "Scene", this.g.getColorAttachmentView(), gpuSampler);
                Gpu.bindTexture(renderPass, "Depth", framebuffer.getDepthAttachmentView(), gpuSampler);
                renderPass.draw(0, 3);
            }
            commandEncoder.clearDepthTexture(framebuffer.getDepthAttachment(), 1.0);
        }
        catch (RuntimeException runtimeException) {
            this.p("hand cover", runtimeException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void moddedHand(long l, Runnable runnable) {
        if (this.M != l || this.o) {
            runnable.run();
            return;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride = this.y.getColorAttachmentView();
        RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
        try {
            runnable.run();
        }
        finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
        }
    }

    void setModdedHand(boolean bl) {
        this.N = bl;
    }

    Framebuffer handScene(Framebuffer framebuffer) {
        return this.N && this.y != null ? this.y : framebuffer;
    }

    void captureSelfDepth(long l) {
        this.beginWorld(l);
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        this.r = StreamProofLayers.j(this.r, "Blacklist Stream Proof self depth", framebuffer.textureWidth, framebuffer.textureHeight, true);
        this.r.copyDepthFrom(framebuffer);
        this.O = l;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void selfEffects(long l, Runnable runnable) {
        if (this.O != l || this.r == null) {
            this.effects(l, runnable);
            return;
        }
        this.beginWorld(l);
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        Framebuffer framebuffer = PostEffects.compositeTargetOverride;
        RenderSystem.outputColorTextureOverride = this.y.getColorAttachmentView();
        RenderSystem.outputDepthTextureOverride = this.r.getDepthAttachmentView();
        PostEffects.compositeTargetOverride = this.y;
        ++this.P;
        try {
            runnable.run();
        }
        finally {
            --this.P;
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            PostEffects.compositeTargetOverride = framebuffer;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void effects(long l, Runnable runnable) {
        this.beginWorld(l);
        this.j();
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        Framebuffer framebuffer = PostEffects.compositeTargetOverride;
        RenderSystem.outputColorTextureOverride = this.y.getColorAttachmentView();
        RenderSystem.outputDepthTextureOverride = this.y.getDepthAttachmentView();
        PostEffects.compositeTargetOverride = this.y;
        ++this.P;
        try {
            runnable.run();
        }
        finally {
            --this.P;
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            PostEffects.compositeTargetOverride = framebuffer;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void captured(Runnable runnable) {
        if (this.P == 0) {
            runnable.run();
            return;
        }
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        Framebuffer framebuffer = PostEffects.compositeTargetOverride;
        int n = this.P;
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        PostEffects.compositeTargetOverride = null;
        this.P = 0;
        try {
            runnable.run();
        }
        finally {
            this.P = n;
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            PostEffects.compositeTargetOverride = framebuffer;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean compose(long l, long l2, boolean bl, Consumer<Framebuffer> consumer, Sink sink) {
        if (this.o) {
            this.v.clear();
            return false;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        String string = "resources";
        long l3 = RenderProfiler.begin();
        try {
            this.z();
            int n = framebuffer.textureWidth;
            int n2 = framebuffer.textureHeight;
            this.G = StreamProofLayers.j(this.G, "Blacklist Stream Proof interface", n, n2, true);
            this.l = StreamProofLayers.j(this.l, "Blacklist Stream Proof pack", n, n2, false);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorAndDepthTextures(this.G.getColorAttachment(), 0, this.G.getDepthAttachment(), 1.0);
            string = "interface blur";
            consumer.accept((Framebuffer)this.G);
            string = "interface GUI";
            if (this.S == null) {
                throw new IllegalStateException("the vanilla GUI fog buffer was not captured this frame");
            }
            this.o().render(this.S);
            this.o().incrementFrame();
            string = "compose";
            boolean bl2 = bl && this.M == l && this.y != null && this.y.textureWidth == n && this.y.textureHeight == n2;
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Blacklist Stream Proof compose", this.l.getColorAttachmentView(), OptionalInt.empty());){
                Gpu.setPipeline(renderPass, bl2 ? PACK : PACK_INTERFACE);
                Gpu.bindTexture(renderPass, "Interface", this.G.getColorAttachmentView(), gpuSampler);
                if (bl2) {
                    Gpu.bindTexture(renderPass, "Effects", this.y.getColorAttachmentView(), gpuSampler);
                }
                renderPass.draw(0, 3);
            }
            string = "read-back";
            boolean bl3 = this.b(l2, n, n2, sink);
            return bl3;
        }
        catch (RuntimeException runtimeException) {
            this.v.clear();
            this.p(string, runtimeException);
            boolean bl4 = false;
            return bl4;
        }
        finally {
            RenderProfiler.end("Stream Proof compose", l3);
        }
    }

    void discard() {
        this.v.clear();
    }

    void drawBlurRequests(Framebuffer framebuffer) {
        if (PostEffects.sceneBlurRequested()) {
            this.A(framebuffer, null);
        } else {
            for (int[] nArray : PostEffects.blurPanelRequests()) {
                this.A(framebuffer, nArray);
            }
        }
    }

    boolean drawMenuBlur() {
        if (this.G == null || this.o) {
            return false;
        }
        this.A((Framebuffer)this.G, null);
        return true;
    }

    private void A(Framebuffer framebuffer, int[] nArray) {
        GpuTextureView gpuTextureView = PostEffects.blurredScene();
        if (gpuTextureView == null) {
            return;
        }
        this.z();
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blacklist Stream Proof blur", framebuffer.getColorAttachmentView(), OptionalInt.empty());){
            Gpu.setPipeline(renderPass, OPAQUE_BLUR);
            Gpu.bindTexture(renderPass, "Source", gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            if (nArray != null) {
                int n = MinecraftClient.getInstance().getWindow().getScaleFactor();
                int n2 = nArray[0];
                int n3 = nArray[1];
                int n4 = nArray[2];
                int n5 = nArray[3];
                renderPass.enableScissor(Math.max(0, n2 * n), Math.max(0, framebuffer.textureHeight - (n3 + n5) * n), Math.max(0, Math.min(n4 * n, framebuffer.textureWidth - n2 * n)), Math.max(0, Math.min(n5 * n, framebuffer.textureHeight - n3 * n)));
            }
            renderPass.draw(0, 3);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawGizmos(List<GizmoCollectorImpl.Entry> list, CameraRenderState cameraRenderState, MatrixStack matrixStack, Matrix4f matrix4f) {
        if (this.o || list.isEmpty()) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            long l2 = Util.getMeasuringTimeMs();
            GizmoDrawerImpl gizmoDrawerImpl = new GizmoDrawerImpl();
            GizmoDrawerImpl gizmoDrawerImpl2 = new GizmoDrawerImpl();
            for (GizmoCollectorImpl.Entry entry : list) {
                entry.getGizmo().draw((GizmoDrawer)(entry.ignoresOcclusion() ? gizmoDrawerImpl2 : gizmoDrawerImpl), entry.getOpacity(l2));
            }
            VertexConsumerProvider.Immediate immediate = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
            gizmoDrawerImpl.draw(matrixStack, (VertexConsumerProvider)immediate, cameraRenderState, matrix4f);
            immediate.drawCurrentLayer();
            if (!gizmoDrawerImpl2.isEmpty()) {
                RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(this.y.getDepthAttachment(), 1.0);
                gizmoDrawerImpl2.draw(matrixStack, (VertexConsumerProvider)immediate, cameraRenderState, matrix4f);
                immediate.drawCurrentLayer();
            }
        }
        catch (RuntimeException runtimeException) {
            this.p("gizmo overlay", runtimeException);
        }
        finally {
            RenderProfiler.end("Stream Proof gizmos", l);
        }
    }

    private boolean b(long l, int n, int n2, Sink sink) {
        Slot slot = null;
        for (int i = 0; i < 3; ++i) {
            if (this.J[i] == null) {
                this.J[i] = new Slot();
            }
            Slot slot2 = this.J[i];
            if (slot2.busy) continue;
            if (slot2.buffer == null || slot2.width != n || slot2.height != n2) {
                if (slot2.buffer != null) {
                    slot2.buffer.close();
                }
                slot2.buffer = RenderSystem.getDevice().createBuffer(() -> "Blacklist Stream Proof read-back", 9, (long)n * (long)n2 * 4L);
                slot2.width = n;
                slot2.height = n2;
            }
            slot = slot2;
            break;
        }
        if (slot == null) {
            RenderProfiler.add("Stream Proof skipped read-backs", 1L);
            return false;
        }
        Slot slot3 = slot;
        slot3.busy = true;
        RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(this.l.getColorAttachment(), slot3.buffer, 0L, () -> {
            block12: {
                try {
                    if (slot.retired || l <= this.K) break block12;
                    try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(slot.buffer, true, false);){
                        sink.deliver(l, n, n2, mappedView.data());
                    }
                    this.K = l;
                }
                catch (RuntimeException runtimeException) {
                    BlacklistLog.once("StreamProof", "Read-back delivery failed; the overlay keeps its previous frame", runtimeException);
                }
                finally {
                    slot.busy = false;
                    if (slot.retired && slot.buffer != null) {
                        slot.buffer.close();
                        slot.buffer = null;
                    }
                }
            }
        }, 0);
        return true;
    }

    private GuiRenderer o() {
        if (this.q == null) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            VertexConsumerProvider.Immediate immediate = minecraftClient.getBufferBuilders().getEntityVertexConsumers();
            this.q = new GuiRenderer(this.v, immediate, (OrderedRenderCommandQueue)minecraftClient.gameRenderer.getEntityRenderCommandQueue(), minecraftClient.gameRenderer.getEntityRenderDispatcher(), List.of(new EntityGuiElementRenderer(immediate, minecraftClient.getEntityRenderDispatcher()), new PlayerSkinGuiElementRenderer(immediate), new BookModelGuiElementRenderer(immediate), new BannerResultGuiElementRenderer(immediate, (SpriteHolder)minecraftClient.getAtlasManager()), new SignGuiElementRenderer(immediate, (SpriteHolder)minecraftClient.getAtlasManager()), new ProfilerChartGuiElementRenderer(immediate)));
            BlacklistLog.debug("StreamProof", "Interface GUI renderer created", new Object[0]);
        }
        return this.q;
    }

    private void z() {
        if (this.D) {
            return;
        }
        for (RenderPipeline renderPipeline : new RenderPipeline[]{PACK, PACK_INTERFACE, OPAQUE_BLUR, HAND_COVER, SKY}) {
            ShaderManager.check(renderPipeline);
        }
        this.D = true;
        BlacklistLog.info("StreamProof", "Layer pipelines compiled", new Object[0]);
    }

    private void p(String string, RuntimeException runtimeException) {
        this.o = true;
        BlacklistLog.error("StreamProof", "Layer stage=" + string + " failed; Stream Proof falls back to normal drawing until it is re-enabled", runtimeException);
    }

    private static SimpleFramebuffer j(SimpleFramebuffer simpleFramebuffer, String string, int n, int n2, boolean bl) {
        if (simpleFramebuffer != null && simpleFramebuffer.textureWidth == n && simpleFramebuffer.textureHeight == n2) {
            return simpleFramebuffer;
        }
        if (simpleFramebuffer != null) {
            simpleFramebuffer.delete();
        }
        return new SimpleFramebuffer(string, n, n2, bl);
    }

    void close() {
        this.v.clear();
        if (this.q != null) {
            this.q.close();
            this.q = null;
        }
        for (SimpleFramebuffer simpleFramebuffer : new SimpleFramebuffer[]{this.G, this.y, this.j, this.r, this.g, this.l}) {
            if (simpleFramebuffer == null) continue;
            simpleFramebuffer.delete();
        }
        this.l = null;
        this.g = null;
        this.r = null;
        this.j = null;
        this.y = null;
        this.G = null;
        this.N = false;
        this.S = null;
        this.O = -1L;
        this.b = false;
        this.s = false;
        for (int i = 0; i < 3; ++i) {
            Slot slot = this.J[i];
            if (slot == null) continue;
            if (slot.busy) {
                slot.retired = true;
            } else if (slot.buffer != null) {
                slot.buffer.close();
            }
            this.J[i] = null;
        }
        this.M = -1L;
        this.K = -1L;
        this.P = 0;
        this.o = false;
        this.D = false;
    }

    private static RenderPipeline f(String string, String ... stringArray) {
        return StreamProofLayers.u(string, null, stringArray);
    }

    private static RenderPipeline u(String string, BlendFunction blendFunction, String ... stringArray) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Identifier.of((String)"blacklist-client", (String)string)).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)("post/" + string)));
        for (String string2 : stringArray) {
            builder.withSampler(string2);
        }
        if (blendFunction != null) {
            builder.withBlend(blendFunction);
        } else {
            builder.withoutBlend();
        }
        return builder.withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    private static final class Slot {
        GpuBuffer buffer;
        int width;
        int height;
        boolean busy;
        boolean retired;

        private Slot() {
        }
    }

    static interface Sink {
        public void deliver(long var1, int var3, int var4, ByteBuffer var5);
    }
}

