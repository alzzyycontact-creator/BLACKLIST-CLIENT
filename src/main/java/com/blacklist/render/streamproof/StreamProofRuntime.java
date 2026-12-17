/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.gui.render.state.GuiRenderState
 *  net.minecraft.world.debug.gizmo.GizmoCollectorImpl
 *  net.minecraft.world.debug.gizmo.GizmoCollectorImpl$Entry
 *  net.minecraft.util.Util
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  org.joml.Matrix4f
 */
package com.blacklist.render.streamproof;

import com.blacklist.gui.ClientInterfaceScreen;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderServices;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.streamproof.OverlayWindow;
import com.blacklist.render.streamproof.StreamProofLayers;
import com.blacklist.render.streamproof.StreamProofPause;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.world.debug.gizmo.GizmoCollectorImpl;
import net.minecraft.util.Util;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.joml.Matrix4f;

public final class StreamProofRuntime {
    private static final StreamProofLayers h = new StreamProofLayers();
    private static final GizmoCollectorImpl e = new GizmoCollectorImpl();
    private static OverlayWindow G;
    private static String V;
    private static boolean y;
    private static boolean Q;
    private static boolean F;
    private static long H;
    private static long a;
    private static long W;
    private static long E;
    private static boolean C;
    private static long v;
    private static final long d = 400L;
    private static DrawContext l;
    private static List<GizmoCollectorImpl.Entry> u;
    private static int q;
    private static boolean U;
    private static String M;

    private StreamProofRuntime() {
    }

    public static void beginFrame() {
        boolean bl;
        ++H;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl2 = RenderServices.streamProofOperational();
        if (!bl2) {
            V = null;
        }
        boolean bl3 = bl = bl2 && minecraftClient.world != null && V == null && minecraftClient.getWindow() != null;
        if (!bl) {
            if (G != null) {
                StreamProofRuntime.b(bl2 ? "left the world" : "module turned off");
            }
            Q = false;
            y = false;
            StreamProofRuntime.x(false);
            return;
        }
        if (G == null) {
            StreamProofRuntime.l(minecraftClient);
        } else {
            StreamProofRuntime.g(minecraftClient);
        }
        if (G != null && (G.failure() != null || h.failed())) {
            StreamProofRuntime.X((String)(G.failure() != null ? "overlay presentation failed (" + G.failure() + ")" : "layer rendering failed"));
        }
        y = G != null;
        Q = y && RenderServices.streamProofHidesWorld();
        StreamProofRuntime.x(Q && RenderServices.streamProofPausesScene());
    }

    private static void x(boolean bl) {
        if (bl == StreamProofPause.active()) {
            return;
        }
        StreamProofPause.set(bl);
        if (!bl) {
            BlacklistLog.info("StreamProof", "Scene-altering visuals resume", new Object[0]);
            return;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Module module : RenderServices.modules()) {
            if (!module.isEnabled() || !RenderServices.streamProofPausesInHideEverything(module)) continue;
            module.suspendForDisconnect();
            arrayList.add(module.getName());
        }
        BlacklistLog.info("StreamProof", "Hide Everything paused scene-altering visuals for the stream: {}", arrayList);
    }

    private static void l(MinecraftClient minecraftClient) {
        try {
            G = OverlayWindow.create(minecraftClient.getWindow().getHandle());
            C = StreamProofRuntime.U(minecraftClient);
            v = 0L;
            W = Long.MAX_VALUE;
            F = false;
            q = Boolean.getBoolean("blacklist.streamProof.dump") ? 3 : 0;
            BlacklistLog.info("StreamProof", "Enabled; backend=OpenGL, {}, display capture exclusion={}", G.describe(), G.excludedFromDisplayCapture());
            if (!G.excludedFromDisplayCapture()) {
                StreamProofRuntime.I("Stream Proof limited", G.limitedNotice());
            }
        }
        catch (OverlayWindow.UnsupportedPlatformException unsupportedPlatformException) {
            V = unsupportedPlatformException.getMessage();
            BlacklistLog.warn("StreamProof", "Stream Proof unavailable: {}; the client is drawn normally", V);
            StreamProofRuntime.I("Stream Proof NOT protecting capture", V + ". Client visuals are visible to capture.");
        }
        catch (RuntimeException | UnsatisfiedLinkError throwable) {
            RuntimeException runtimeException;
            V = "overlay window could not be created";
            BlacklistLog.error("StreamProof", "Stream Proof could not create its overlay window; the client is drawn normally", throwable instanceof RuntimeException ? (runtimeException = (RuntimeException)throwable) : new RuntimeException(throwable));
            StreamProofRuntime.I("Stream Proof unavailable", "The capture-hidden overlay could not start; the client is drawn normally.");
        }
    }

    private static boolean U(MinecraftClient minecraftClient) {
        return minecraftClient.getWindow().isFullscreen();
    }

    private static void g(MinecraftClient minecraftClient) {
        boolean bl = StreamProofRuntime.U(minecraftClient);
        long l = Util.getMeasuringTimeMs();
        if (bl != C) {
            C = bl;
            v = l;
            BlacklistLog.info("StreamProof", "Game window {} fullscreen; recreating the overlay once it settles", bl ? "entered" : "left");
            return;
        }
        if (v == 0L || l - v < 400L) {
            return;
        }
        v = 0L;
        G.close();
        G = null;
        StreamProofRuntime.l(minecraftClient);
        if (G != null) {
            BlacklistLog.info("StreamProof", "Overlay recreated after the fullscreen change (fullscreen={})", bl);
        }
    }

    private static void X(String string) {
        V = string;
        StreamProofRuntime.b(string);
        StreamProofRuntime.I("Stream Proof stopped", "The client is drawn normally again. Reason: " + string + ".");
    }

    private static void b(String string) {
        if (G != null) {
            G.close();
            G = null;
        }
        h.close();
        u = List.of();
        W = Long.MAX_VALUE;
        BlacklistLog.info("StreamProof", "Disabled ({})", string);
    }

    public static void shutdown() {
        StreamProofPause.set(false);
        StreamProofPause.setVanillaHand(false);
        if (G != null) {
            StreamProofRuntime.b("client shutdown");
        } else {
            h.close();
        }
        V = null;
    }

    public static void reloadLayers() {
        h.close();
        u = List.of();
    }

    /** Last frame actually presented by the native backend, not merely submitted. */
    public static long presentedSequence() {
        return G == null ? -1L : G.presentedSequence();
    }

    public static boolean active() {
        return G != null;
    }

    public static String status(boolean bl) {
        if (G == null) {
            return V != null ? "Unavailable: " + V : "";
        }
        String string = G.excludedFromDisplayCapture() ? "game, window, display" : "game, window";
        return (bl ? "Overlay: hide all (" : "Overlay: keep visuals (") + string + "); verify recording";
    }

    private static void I(String string, String string2) {
        try {
            RenderServices.notifyWarning(string, string2, 6000);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static DrawContext route(DrawContext drawContext, boolean bl, boolean bl2) {
        boolean bl3;
        boolean bl4 = bl3 = bl ? Q : y;
        if (!bl3) {
            return drawContext;
        }
        return StreamProofRuntime.u();
    }

    public static DrawContext interfaceGui() {
        return StreamProofRuntime.u();
    }

    public static boolean replaceMenuBlur(Object object) {
        return h.isInterfaceRenderer(object) && h.drawMenuBlur();
    }

    public static Framebuffer interfaceDrawTarget(Object object) {
        return h.isInterfaceRenderer(object) ? h.interfaceTarget() : null;
    }

    public static void guiFog(Object object, GpuBufferSlice gpuBufferSlice) {
        if (!h.isInterfaceRenderer(object)) {
            h.guiFog(gpuBufferSlice);
        }
    }

    private static DrawContext u() {
        if (E != H) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            int n = (int)Math.round(minecraftClient.mouse.getScaledX(minecraftClient.getWindow()));
            int n2 = (int)Math.round(minecraftClient.mouse.getScaledY(minecraftClient.getWindow()));
            l = new DrawContext(minecraftClient, h.interfaceState(), n, n2);
            E = H;
        }
        return l;
    }

    public static GuiRenderState interfaceState(GuiRenderState guiRenderState) {
        return y ? h.interfaceState() : guiRenderState;
    }

    public static boolean copyInterfaceTo(Framebuffer framebuffer) {
        Framebuffer framebuffer2 = h.interfaceTarget();
        if (!y || framebuffer2 == null || framebuffer2.textureWidth != framebuffer.textureWidth || framebuffer2.textureHeight != framebuffer.textureHeight) {
            return false;
        }
        PostEffects.pass(ShaderManager.COPY, framebuffer2, framebuffer);
        return true;
    }

    public static boolean copiesVanillaScreens() {
        return y;
    }

    public static boolean hideClientScreen(Screen screen) {
        return y && screen instanceof ClientInterfaceScreen;
    }

    public static boolean hidingInterface() {
        return y;
    }

    public static boolean hidingWorldEffects() {
        return Q;
    }

    /** Route an independent world batch without replaying the shared gizmo list. */
    public static void worldOverlay(Runnable runnable) {
        if (Q) h.effects(H, runnable);
        else runnable.run();
    }

    public static void worldEffects(WorldRenderContext worldRenderContext, Runnable runnable) {
        if (!Q) {
            runnable.run();
            return;
        }
        h.effects(H, () -> {
            runnable.run();
            if (!u.isEmpty()) {
                h.drawGizmos(u, worldRenderContext.worldState().cameraRenderState, worldRenderContext.matrices(), new Matrix4f(RenderFrameContext.view()));
            }
        });
    }

    public static void beginRender() {
        if (Q) {
            h.beginWorld(H);
        }
    }

    public static boolean routesSky() {
        return Q;
    }

    public static Framebuffer skyTarget(Framebuffer framebuffer) {
        return Q ? h.skyTarget(H) : framebuffer;
    }

    public static Framebuffer worldTarget(Framebuffer framebuffer) {
        return Q ? h.worldTarget(H) : framebuffer;
    }

    public static void beforeHandDepthClear() {
        if (Q) {
            h.composeSky(H, StreamProofRuntime.M());
        }
    }

    private static boolean M() {
        if (CustomSky.active() && !CustomSky.getInstance().clouds()) {
            return true;
        }
        SkyShader skyShader = SkyShader.getInstance();
        return skyShader != null && skyShader.suppressVanillaSky();
    }

    public static boolean splitsHand() {
        return Q;
    }

    public static void beforeVanillaHand() {
        h.captureHandBackdrop(H);
        StreamProofPause.setVanillaHand(true);
    }

    public static void afterVanillaHand() {
        StreamProofPause.setVanillaHand(false);
        h.coverVanillaHand(H);
        h.setModdedHand(true);
    }

    public static void moddedHand(Runnable runnable) {
        h.moddedHand(H, runnable);
    }

    public static void endHand() {
        h.setModdedHand(false);
    }

    public static Framebuffer handScene(Framebuffer framebuffer) {
        return h.handScene(framebuffer);
    }

    public static void worldPass(Runnable runnable) {
        if (Q) {
            h.selfEffects(H, runnable);
        } else {
            runnable.run();
        }
    }

    public static void afterOpaqueTerrain() {
        if (Q) {
            h.captureSelfDepth(H);
        }
    }

    public static void captured(Runnable runnable) {
        if (Q) {
            h.captured(runnable);
        } else {
            runnable.run();
        }
    }

    public static List<GizmoCollectorImpl.Entry> routeGizmos(List<GizmoCollectorImpl.Entry> list) {
        if (!Q) {
            return list;
        }
        u = list.isEmpty() ? List.of() : List.copyOf(list);
        return List.of();
    }

    public static void afterGui() {
        boolean bl;
        if (G == null) {
            h.discard();
            u = List.of();
            return;
        }
        boolean bl2 = Q && h.effectsUsed(H);
        long l2 = a + 1L;
        boolean bl3 = bl = U || q > 0 && (l2 == 1L || l2 == 60L || l2 == 180L);
        if (U) {
            U = false;
            q = Math.max(q, 1);
        }
        boolean bl4 = bl && h.hasInterfaceContent();
        OverlayWindow overlayWindow = G;
        StreamProofLayers.Sink sink = !bl ? overlayWindow::submit : (l, n, n2, byteBuffer) -> {
            StreamProofRuntime.p(l, n, n2, byteBuffer, bl4, bl2);
            overlayWindow.submit(l, n, n2, byteBuffer);
        };
        boolean bl5 = h.compose(H, l2, bl2, h::drawBlurRequests, sink);
        u = List.of();
        if (!bl5) {
            return;
        }
        a = l2;
        if (W == Long.MAX_VALUE) {
            W = l2;
        }
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        G.place(true, W, framebuffer.textureWidth, framebuffer.textureHeight);
        if (!F && l2 - W > 240L && G.presentedSequence() < W) {
            F = true;
            BlacklistLog.warn("StreamProof", "Overlay has not presented a frame after {} submitted frames (presented={}, size {}x{}); read-back delivery or overlay presentation is failing", l2 - W, G.presentedSequence(), framebuffer.textureWidth, framebuffer.textureHeight);
        }
    }

    public static void requestDump() {
        StreamProofRuntime.requestDump(null);
    }

    public static void requestDump(String string) {
        U = true;
        M = string;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void p(long l, int n, int n2, ByteBuffer byteBuffer, boolean bl, boolean bl2) {
        if (q <= 0) {
            return;
        }
        --q;
        long l2 = 0L;
        long l3 = 0L;
        long l4 = 0L;
        long l5 = 0L;
        try (NativeImage nativeImage = new NativeImage(n, n2, false);){
            int n3 = byteBuffer.position();
            for (int i = 0; i < n2; ++i) {
                for (int j = 0; j < n; ++j) {
                    int n4 = n3 + (i * n + j) * 4;
                    int n5 = byteBuffer.get(n4) & 0xFF;
                    int n6 = byteBuffer.get(n4 + 1) & 0xFF;
                    int n7 = byteBuffer.get(n4 + 2) & 0xFF;
                    int n8 = byteBuffer.get(n4 + 3) & 0xFF;
                    if (n8 == 0) {
                        ++l2;
                    } else if (n8 == 255) {
                        ++l3;
                        if (n7 == 0 && n6 == 0 && n5 == 0) {
                            ++l5;
                        }
                    } else {
                        ++l4;
                    }
                    int n9 = n8 == 0 ? 0 : Math.min(255, n7 * 255 / n8);
                    int n10 = n8 == 0 ? 0 : Math.min(255, n6 * 255 / n8);
                    int n11 = n8 == 0 ? 0 : Math.min(255, n5 * 255 / n8);
                    nativeImage.setColor(j, i, n8 << 24 | n11 << 16 | n10 << 8 | n9);
                }
            }
            Path path = MinecraftClient.getInstance().runDirectory.toPath().resolve("screenshots");
            Files.createDirectories(path, new FileAttribute[0]);
            String string = M != null ? M : String.valueOf(l);
            M = null;
            Path path2 = path.resolve("streamproof-overlay-" + string + ".png");
            nativeImage.writeTo(path2);
            long l6 = (long)n * (long)n2;
            BlacklistLog.info("StreamProof", "Dumped overlay frame {} ({}x{}) to {}; transparent={}%, partial={}%, opaque={}% (opaque black={}%); interface content={}, effects layer={}", l, n, n2, path2, 100L * l2 / l6, 100L * l4 / l6, 100L * l3 / l6, 100L * l5 / l6, bl, bl2);
        } catch (java.io.IOException e) {
            BlacklistLog.error("StreamProof", "Could not dump overlay frame", e);
        }
    }

    static {
        W = Long.MAX_VALUE;
        E = -1L;
        u = List.of();
    }
}

