/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.ReloadableTexture
 *  net.minecraft.client.texture.TextureContents
 *  net.minecraft.client.texture.TextureManager
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.resource.metadata.TextureResourceMetadata
 *  net.minecraft.client.texture.MipmapStrategy
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.resource.ResourceManager
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.menu;

import com.blacklist.discord.DiscordAccount;
import com.blacklist.discord.DiscordLink;
import com.blacklist.appearance.AppearanceHttp;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.UiOpacity;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.client.gui.DrawContext;

public final class DiscordAvatar {
    private static final int J = 128;
    private static final int q = 262144;
    private static final int o = 256;
    private static final int D = 512;
    private static final long B = TimeUnit.MINUTES.toNanos(1L);
    private static final AtomicInteger r = new AtomicInteger();
    private final Identifier V = Identifier.of((String)"blacklist-client", (String)("discord/avatar-" + r.getAndIncrement()));
    private volatile String d = "";
    private volatile BufferedImage N;
    private volatile boolean A;
    private volatile long H;
    private Masked m;
    private TextureManager n;
    private int O;

    public boolean draw(DrawContext drawContext, int n, int n2, int n3) {
        BufferedImage bufferedImage;
        DiscordAccount discordAccount = DiscordLink.current().account();
        if (discordAccount == null || n3 <= 0) {
            this.forget();
            return false;
        }
        String string = discordAccount.id() + "/" + discordAccount.avatar();
        if (!string.equals(this.d)) {
            this.forget();
            this.d = string;
        }
        if ((bufferedImage = this.N) == null) {
            if (!this.A && System.nanoTime() >= this.H) {
                this.J(discordAccount, string);
            }
            return false;
        }
        int n4 = (int)Math.clamp(Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor()), 1.0, 6.0);
        int n5 = Math.min(256, n3 * n4);
        if (!this.e(bufferedImage, n5)) {
            return false;
        }
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, this.V, n, n2, 0.0f, 0.0f, n3, n3, this.O, this.O, this.O, this.O, UiOpacity.color(-1));
        return true;
    }

    public void forget() {
        if (this.m == null && this.d.isEmpty()) {
            return;
        }
        if (this.m != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(this.V);
            this.m = null;
        }
        this.d = "";
        this.N = null;
        this.O = 0;
        this.H = 0L;
    }

    private boolean e(BufferedImage bufferedImage, int n) {
        TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
        if (textureManager != this.n) {
            this.m = null;
            this.O = 0;
            this.n = textureManager;
        }
        if (this.m != null && this.O == n) {
            return true;
        }
        Masked masked = new Masked(this.V, bufferedImage, n);
        try {
            textureManager.registerTexture(this.V, (ReloadableTexture)masked);
        }
        catch (RuntimeException runtimeException) {
            masked.close();
            this.N = null;
            this.m = null;
            this.O = 0;
            this.H = System.nanoTime() + B;
            BlacklistLog.once("Discord", "Avatar upload failed; the account card keeps the game head", runtimeException);
            return false;
        }
        this.m = masked;
        this.O = n;
        BlacklistLog.debug("Discord", "Prepared the linked avatar at {} pixels", n);
        return true;
    }

    private void J(DiscordAccount discordAccount, String string) {
        this.A = true;
        String string2 = discordAccount.avatarUrl(128);
        Thread.ofPlatform().daemon().name("Blacklist-Discord-Avatar").start(() -> {
            try {
                byte[] byArray = AppearanceHttp.getBytes(string2, 262144, "image/png");
                DiscordAvatar.J(byArray);
                BufferedImage bufferedImage = DiscordAvatar.n(byArray);
                if (string.equals(this.d)) {
                    this.N = bufferedImage;
                }
            }
            catch (Exception exception) {
                this.H = System.nanoTime() + B;
                BlacklistLog.once("Discord", "Avatar download failed; the account card keeps the game head", exception);
            }
            finally {
                this.A = false;
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static BufferedImage n(byte[] byArray) throws IOException {
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(byArray));){
            Iterator<ImageReader> iterator = ImageIO.getImageReaders(imageInputStream);
            if (!iterator.hasNext()) {
                throw new IOException("Avatar response is not a PNG");
            }
            ImageReader imageReader = iterator.next();
            try {
                imageReader.setInput(imageInputStream, true, true);
                if (!imageReader.getFormatName().equalsIgnoreCase("png")) {
                    throw new IOException("Avatar response is not a PNG");
                }
                BufferedImage bufferedImage = imageReader.read(0);
                if (bufferedImage.getWidth() > 512 || bufferedImage.getHeight() > 512) {
                    throw new IOException("Avatar is too large");
                }
                BufferedImage bufferedImage2 = bufferedImage;
                imageReader.dispose();
                return bufferedImage2;
            }
            catch (Throwable throwable) {
                imageReader.dispose();
                throw throwable;
            }
        }
    }

    private static void J(byte[] byArray) throws IOException {
        if (byArray.length < 24) {
            throw new IOException("Avatar response is not a PNG");
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
        if (byteBuffer.getLong() != -8552249625308161526L || byteBuffer.getInt() != 13 || byteBuffer.getInt() != 1229472850) {
            throw new IOException("Avatar response is not a PNG");
        }
        int n = byteBuffer.getInt();
        int n2 = byteBuffer.getInt();
        if (n < 1 || n2 < 1 || n > 512 || n2 > 512) {
            throw new IOException("Avatar is " + n + "x" + n2 + "; at most 512 per side");
        }
    }

    private static int[] J(BufferedImage bufferedImage, int n) {
        int n2 = bufferedImage.getWidth();
        int n3 = bufferedImage.getHeight();
        int[] nArray = bufferedImage.getRGB(0, 0, n2, n3, null, 0, n2);
        int[] nArray2 = new int[n * n];
        for (int i = 0; i < n; ++i) {
            int n4 = i * n3 / n;
            int n5 = Math.max(n4 + 1, (i + 1) * n3 / n);
            for (int j = 0; j < n; ++j) {
                int n6 = j * n2 / n;
                int n7 = Math.max(n6 + 1, (j + 1) * n2 / n);
                long l = 0L;
                long l2 = 0L;
                long l3 = 0L;
                long l4 = 0L;
                int n8 = 0;
                for (int k = n4; k < n5; ++k) {
                    for (int i2 = n6; i2 < n7; ++i2) {
                        int n9 = nArray[k * n2 + i2];
                        int n10 = n9 >>> 24;
                        l += (long)n10;
                        l2 += (long)((n9 >> 16 & 0xFF) * n10);
                        l3 += (long)((n9 >> 8 & 0xFF) * n10);
                        l4 += (long)((n9 & 0xFF) * n10);
                        ++n8;
                    }
                }
                nArray2[i * n + j] = l == 0L ? 0 : (int)(l / (long)n8) << 24 | (int)(l2 / l) << 16 | (int)(l3 / l) << 8 | (int)(l4 / l);
            }
        }
        return nArray2;
    }

    private static final class Masked
    extends ReloadableTexture {
        private final BufferedImage v;
        private final int T;

        Masked(Identifier identifier, BufferedImage bufferedImage, int n) {
            super(identifier);
            this.v = bufferedImage;
            this.T = n;
        }

        public TextureContents loadContents(ResourceManager resourceManager) {
            int[] nArray = DiscordAvatar.J(this.v, this.T);
            NativeImage nativeImage = new NativeImage(this.T, this.T, false);
            try {
                double d = (double)this.T / 2.0;
                for (int i = 0; i < this.T; ++i) {
                    for (int j = 0; j < this.T; ++j) {
                        double d2 = d - Math.hypot((double)j + 0.5 - d, (double)i + 0.5 - d);
                        int n = nArray[i * this.T + j];
                        int n2 = (int)Math.round((double)(n >>> 24) * Math.clamp(d2 + 0.5, 0.0, 1.0));
                        nativeImage.setColorArgb(j, i, n2 << 24 | n & 0xFFFFFF);
                    }
                }
                return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.field_64077, 0.0f));
            }
            catch (RuntimeException runtimeException) {
                nativeImage.close();
                throw runtimeException;
            }
        }
    }
}

