/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.client.gl.SimpleFramebuffer
 */
package com.blacklist.render;

import com.blacklist.render.FloatTextureTarget;
import com.blacklist.render.BlacklistLog;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.Objects;
import net.minecraft.client.gl.SimpleFramebuffer;

public final class FramebufferManager
implements AutoCloseable {
    public SimpleFramebuffer mask;
    public SimpleFramebuffer ping;
    public SimpleFramebuffer pong;
    private final TargetFactory c;
    private final ColorFormat K;
    private Layout x;

    private static SimpleFramebuffer W(String string, int n, int n2, boolean bl, ColorFormat colorFormat) {
        return colorFormat == ColorFormat.RGBA16_FLOAT ? new FloatTextureTarget(string, n, n2, bl) : new SimpleFramebuffer(string, n, n2, bl);
    }

    public FramebufferManager() {
        this(FramebufferManager::W);
    }

    public FramebufferManager(ColorFormat colorFormat) {
        this(FramebufferManager::W, colorFormat);
    }

    FramebufferManager(TargetFactory targetFactory) {
        this(targetFactory, ColorFormat.RGBA8);
    }

    private FramebufferManager(TargetFactory targetFactory, ColorFormat colorFormat) {
        this.c = Objects.requireNonNull(targetFactory);
        this.K = Objects.requireNonNull(colorFormat);
    }

    public void ensure(int n, int n2, int n3, boolean bl) {
        this.ensure(n, n2, n3, bl ? Mode.MASK_AND_BLUR : Mode.BLUR);
    }

    public void ensure(int n, int n2, int n3, Mode mode) {
        Layout layout = new Layout(n, n2, n3, mode);
        if (layout.equals(this.x)) {
            return;
        }
        this.close();
        try {
            if (mode.mask) {
                this.mask = this.c.create("Blacklist glow mask", n, n2, mode != Mode.LOCAL_MASK, this.K);
            }
            if (mode.ping) {
                this.ping = this.c.create("Blacklist blur ping", layout.scaledWidth(), layout.scaledHeight(), false, this.K);
            }
            if (mode.pong) {
                this.pong = this.c.create("Blacklist blur pong", layout.scaledWidth(), layout.scaledHeight(), false, this.K);
            }
            this.x = layout;
        }
        catch (RuntimeException runtimeException) {
            try {
                this.close();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            throw runtimeException;
        }
        BlacklistLog.debug("Render", "Framebuffers recreated {}x{}, scale=1/{}, mode={}", new Object[]{n, n2, n3, mode});
    }

    public long allocatedBytes() {
        long l = 0L;
        for (SimpleFramebuffer simpleFramebuffer : new SimpleFramebuffer[]{this.mask, this.ping, this.pong}) {
            if (simpleFramebuffer == null) continue;
            for (GpuTexture gpuTexture : new GpuTexture[]{simpleFramebuffer.getColorAttachment(), simpleFramebuffer.getDepthAttachment()}) {
                if (gpuTexture == null) continue;
                l += (long)gpuTexture.getWidth(0) * (long)gpuTexture.getHeight(0) * (long)(simpleFramebuffer instanceof FloatTextureTarget && gpuTexture == simpleFramebuffer.getColorAttachment() ? 8 : gpuTexture.getFormat().pixelSize());
            }
        }
        return l;
    }

    @Override
    public void close() {
        SimpleFramebuffer simpleFramebuffer = this.mask;
        SimpleFramebuffer simpleFramebuffer2 = this.ping;
        SimpleFramebuffer simpleFramebuffer3 = this.pong;
        this.pong = null;
        this.ping = null;
        this.mask = null;
        this.x = null;
        RuntimeException runtimeException = null;
        for (SimpleFramebuffer simpleFramebuffer4 : new SimpleFramebuffer[]{simpleFramebuffer, simpleFramebuffer2, simpleFramebuffer3}) {
            if (simpleFramebuffer4 == null) continue;
            try {
                simpleFramebuffer4.delete();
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
            throw runtimeException;
        }
    }

    public static enum ColorFormat {

        RGBA8,
        RGBA16_FLOAT;

    }

    @FunctionalInterface
    static interface TargetFactory {
        public SimpleFramebuffer create(String var1, int var2, int var3, boolean var4, ColorFormat var5);
    }

    public static enum Mode {

        COLOR(false, true, false),
        MASK(true, false, false),
        LOCAL_MASK(true, false, false),
        BLUR(false, true, true),
        MASK_AND_BLUR(true, true, true);
        final boolean mask;
        final boolean ping;
        final boolean pong;

        private Mode(boolean bl, boolean bl2, boolean bl3) {
            this.mask = bl;
            this.ping = bl2;
            this.pong = bl3;
        }

    }

    public record Layout(int width, int height, int divisor, Mode mode) {
        public Layout {
            if (width < 1 || height < 1 || divisor < 1 || mode == null) {
                throw new IllegalArgumentException("Invalid framebuffer layout");
            }
        }

        public int scaledWidth() {
            return Math.max(1, this.width / this.divisor);
        }

        public int scaledHeight() {
            return Math.max(1, this.height / this.divisor);
        }

        public long colorBytes() {
            return (this.mode.mask ? (long)this.width * (long)this.height * 4L : 0L) + ((this.mode.ping ? 1L : 0L) + (this.mode.pong ? 1L : 0L)) * (long)this.scaledWidth() * (long)this.scaledHeight() * 4L;
        }
    }
}

