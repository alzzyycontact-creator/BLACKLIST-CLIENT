/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.render;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.effect.CaptureEpoch;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.MinecraftClient;

public final class SceneResources {
    private static final CaptureEpoch L = new CaptureEpoch();
    private static GpuTexture J;
    private static GpuTexture y;
    private static GpuTextureView I;
    private static GpuTextureView r;
    private static GpuTexture R;
    private static GpuTexture K;
    private static GpuTexture f;
    private static GpuTextureView q;
    private static boolean B;
    private static boolean l;
    private static boolean p;
    private static boolean T;
    private static boolean Q;
    private static boolean C;
    private static int b;
    private static final long x = 3000000000L;
    private static long t;
    private static long G;

    public static void beginFrame() {
        if (b != PostEffects.resourceGeneration) {
            b = PostEffects.resourceGeneration;
            C = false;
            T = false;
            p = false;
            try {
                SceneResources.close();
            }
            catch (RuntimeException runtimeException) {
                C = true;
                T = true;
                p = true;
                BlacklistLog.error("Scene resources", "Generation cleanup failed; geometric materials retained until resource reload", runtimeException);
            }
        }
        L.beginFrame();
        Q = false;
        l = false;
        B = false;
    }

    public static void captureOpaqueDepth() {
        if (C) {
            return;
        }
        try {
            GpuTexture gpuTexture = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
            if (gpuTexture == null) {
                return;
            }
            if (!SceneResources.H(f, gpuTexture)) {
                SceneResources.i();
                f = SceneResources.x("Blacklist depth before translucent terrain", gpuTexture);
                q = RenderSystem.getDevice().createTextureView(f);
            }
            SceneResources.v(gpuTexture, f);
            Q = true;
            RenderProfiler.add("Scene depth copies", 1L);
        }
        catch (RuntimeException runtimeException) {
            C = true;
            try {
                SceneResources.i();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Scene resources", "Depth before translucent terrain failed; local glow stays hidden behind glass until resource reload", runtimeException);
        }
    }

    public static GpuTextureView opaqueDepth() {
        return Q ? q : null;
    }

    public static void colorChanged() {
        L.colorChanged();
    }

    public static void depthChanged() {
        L.depthChanged();
    }

    public static GpuTextureView color() {
        B = true;
        if (p) {
            return null;
        }
        try {
            GpuTexture gpuTexture = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
            if (gpuTexture == null) {
                return null;
            }
            if (!SceneResources.H(J, gpuTexture)) {
                SceneResources.I();
                J = SceneResources.x("Blacklist shared scene color", gpuTexture);
                I = RenderSystem.getDevice().createTextureView(J);
                L.colorChanged();
            }
            if (gpuTexture != R) {
                R = gpuTexture;
                L.colorChanged();
            }
            if (!L.colorValid()) {
                SceneResources.v(gpuTexture, J);
                L.capturedColor();
                RenderProfiler.add("Scene color copies", 1L);
            }
            return I;
        }
        catch (RuntimeException runtimeException) {
            p = true;
            try {
                SceneResources.I();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Scene resources", "Color capture failed; geometric materials retained until resource reload", runtimeException);
            return null;
        }
    }

    public static GpuTextureView depth() {
        l = true;
        if (T) {
            return null;
        }
        try {
            GpuTexture gpuTexture = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
            if (gpuTexture == null) {
                return null;
            }
            if (!SceneResources.H(y, gpuTexture)) {
                SceneResources.y();
                y = SceneResources.x("Blacklist shared scene depth", gpuTexture);
                r = RenderSystem.getDevice().createTextureView(y);
                L.depthChanged();
            }
            if (gpuTexture != K) {
                K = gpuTexture;
                L.depthChanged();
            }
            if (!L.depthValid()) {
                SceneResources.v(gpuTexture, y);
                L.capturedDepth();
                RenderProfiler.add("Scene depth copies", 1L);
            }
            return r;
        }
        catch (RuntimeException runtimeException) {
            T = true;
            try {
                SceneResources.y();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Scene resources", "Depth capture failed; hard-depth geometry retained until resource reload", runtimeException);
            return null;
        }
    }

    private static boolean H(GpuTexture gpuTexture, GpuTexture gpuTexture2) {
        return gpuTexture != null && gpuTexture.getWidth(0) == gpuTexture2.getWidth(0) && gpuTexture.getHeight(0) == gpuTexture2.getHeight(0) && gpuTexture.getFormat() == gpuTexture2.getFormat();
    }

    private static GpuTexture x(String string, GpuTexture gpuTexture) {
        GpuTexture gpuTexture2 = RenderSystem.getDevice().createTexture(string, 5 | (gpuTexture.getFormat().hasDepthAspect() ? 8 : 0), gpuTexture.getFormat(), gpuTexture.getWidth(0), gpuTexture.getHeight(0), 1, 1);
        BlacklistLog.debug("Scene resources", "Allocated {} {}x{}, {} bytes before alignment", string, gpuTexture.getWidth(0), gpuTexture.getHeight(0), SceneResources.S(gpuTexture2));
        return gpuTexture2;
    }

    private static void v(GpuTexture gpuTexture, GpuTexture gpuTexture2) {
        if (gpuTexture == gpuTexture2) {
            throw new IllegalStateException("Scene capture aliases output");
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(gpuTexture, gpuTexture2, 0, 0, 0, 0, 0, gpuTexture.getWidth(0), gpuTexture.getHeight(0));
    }

    private static long S(GpuTexture gpuTexture) {
        return gpuTexture == null ? 0L : (long)gpuTexture.getWidth(0) * (long)gpuTexture.getHeight(0) * (long)gpuTexture.getFormat().pixelSize();
    }

    public static long allocatedBytes() {
        return SceneResources.S(J) + SceneResources.S(y) + SceneResources.S(f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void endFrame() {
        long l;
        long l2 = l = J != null || y != null ? System.nanoTime() : 0L;
        if (B) {
            t = l;
        }
        if (SceneResources.l) {
            G = l;
        }
        try {
            if (!B && l - t > 3000000000L) {
                SceneResources.I();
            }
        }
        finally {
            try {
                if (!SceneResources.l && l - G > 3000000000L) {
                    SceneResources.y();
                }
            }
            finally {
                if (!Q) {
                    SceneResources.i();
                }
            }
        }
        RenderProfiler.count("Scene attachment bytes (estimate)", SceneResources.allocatedBytes());
    }

    private static void I() {
        GpuTextureView gpuTextureView = I;
        GpuTexture gpuTexture = J;
        I = null;
        J = null;
        R = null;
        try {
            if (gpuTextureView != null) {
                gpuTextureView.close();
            }
        }
        finally {
            if (gpuTexture != null) {
                gpuTexture.close();
            }
        }
        L.colorChanged();
    }

    private static void y() {
        GpuTextureView gpuTextureView = r;
        GpuTexture gpuTexture = y;
        r = null;
        y = null;
        K = null;
        try {
            if (gpuTextureView != null) {
                gpuTextureView.close();
            }
        }
        finally {
            if (gpuTexture != null) {
                gpuTexture.close();
            }
        }
        L.depthChanged();
    }

    private static void i() {
        GpuTextureView gpuTextureView = q;
        GpuTexture gpuTexture = f;
        q = null;
        f = null;
        Q = false;
        try {
            if (gpuTextureView != null) {
                gpuTextureView.close();
            }
        }
        finally {
            if (gpuTexture != null) {
                gpuTexture.close();
            }
        }
    }

    public static void close() {
        try {
            SceneResources.I();
        }
        finally {
            try {
                SceneResources.y();
            }
            finally {
                SceneResources.i();
                L.invalidate();
            }
        }
    }

    private SceneResources() {
    }

    static {
        b = -1;
    }
}

