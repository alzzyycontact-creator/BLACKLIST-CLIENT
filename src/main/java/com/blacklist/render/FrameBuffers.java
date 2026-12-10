/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.fabricmc.loader.api.FabricLoader
 */
package com.blacklist.render;

import com.blacklist.render.BlacklistLog;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public final class FrameBuffers
implements AutoCloseable {
    public static final boolean DEFERRED_WRITES = FrameBuffers.k();
    private static long e;
    private final Supplier<String> d;
    private final int A;
    private final int R;
    private final ArrayList<GpuBuffer> n = new ArrayList();
    private int M;
    private long z = -1L;
    private boolean F;

    private static boolean k() {
        try {
            return FabricLoader.getInstance().isModLoaded("vulkanmod");
        }
        catch (LinkageError | RuntimeException throwable) {
            return false;
        }
    }

    public static void beginFrame() {
        if (e++ == 0L && DEFERRED_WRITES) {
            BlacklistLog.info("Render", "VulkanMod detected; effect buffers rewritten within a frame use separate per-frame storage", new Object[0]);
        }
    }

    public static long frame() {
        return e;
    }

    public FrameBuffers(Supplier<String> supplier, int n, int n2) {
        this.d = supplier;
        this.A = n | 8;
        this.R = n2;
    }

    public GpuBuffer write(ByteBuffer byteBuffer) {
        if (!DEFERRED_WRITES || this.z != e) {
            this.M = 0;
            this.z = e;
        }
        if (this.M == this.n.size()) {
            this.n.add(RenderSystem.getDevice().createBuffer(this.d, this.A, (long)this.R));
            if (this.M > 0 && !this.F) {
                this.F = true;
                BlacklistLog.debug("Render", "{}: separate storage for repeated writes in one frame", this.d.get());
            }
        }
        GpuBuffer gpuBuffer = this.n.get(this.M++);
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), byteBuffer);
        return gpuBuffer;
    }

    @Override
    public void close() {
        RuntimeException runtimeException = null;
        for (GpuBuffer gpuBuffer : this.n) {
            try {
                gpuBuffer.close();
            }
            catch (RuntimeException runtimeException2) {
                if (runtimeException == null) {
                    runtimeException = runtimeException2;
                    continue;
                }
                runtimeException.addSuppressed(runtimeException2);
            }
        }
        this.n.clear();
        this.M = 0;
        this.z = -1L;
        if (runtimeException != null) {
            throw runtimeException;
        }
    }
}

