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
package com.blacklist.gui;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.UiOpacity;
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

final class EmoteWheelArt {
    static final int SLOTS = 8;
    static final int OUTER = 142;
    static final int INNER = 54;
    static final int GAP = 4;
    static final double MID = 98.0;
    private static final double z = 0.39269908169872414;
    static final double STEP = 0.7853981633974483;
    private static final double G = 3.5;
    private static final int W = -((int)Math.ceil(142.0 * Math.sin(0.39269908169872414))) - 1;
    private static final int w = -143;
    private static final int L = -W * 2;
    private static final int E = 143 - (int)Math.floor(54.0 * Math.cos(0.39269908169872414) - 2.0);
    private static final Identifier y = Identifier.of((String)"blacklist-client", (String)"emote/wheel_wedge");
    private static Wedge f;
    private static TextureManager h;
    private static int R;

    private EmoteWheelArt() {
    }

    static double signedDistance(double d, double d2) {
        double d3 = Math.hypot(d, d2);
        double d4 = Math.cos(0.39269908169872414);
        double d5 = Math.sin(0.39269908169872414);
        double d6 = Math.min(d3 - 54.0, 142.0 - d3);
        double d7 = Math.min(-d * d4 - d2 * d5, d * d4 - d2 * d5) - 2.0;
        return Math.min(d6, d7);
    }

    private static Wedge W() {
        int n;
        TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
        if (textureManager != h) {
            f = null;
            R = 0;
            h = textureManager;
        }
        if ((n = (int)Math.clamp(Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor()), 1.0, 6.0)) == R) {
            return null;
        }
        if (f == null || EmoteWheelArt.f.density != n) {
            Wedge wedge = null;
            try {
                wedge = new Wedge(n);
                textureManager.registerTexture(y, (ReloadableTexture)wedge);
            }
            catch (RuntimeException runtimeException) {
                if (wedge != null) {
                    wedge.close();
                }
                R = n;
                BlacklistLog.once("Emotes", "Wheel wedge upload failed; drawing plain slot markers", runtimeException);
                return null;
            }
            f = wedge;
            BlacklistLog.debug("Emotes", "Prepared wheel wedge at {} pixels per GUI unit", n);
        }
        return f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void wedge(DrawContext drawContext, double d, double d2, double d3, int n, int n2, int n3) {
        Wedge wedge = EmoteWheelArt.W();
        if (wedge == null) {
            double d4 = 98.0 + d2;
            Render2D.circle(drawContext, (int)Math.round(Math.sin(d) * d4), (int)Math.round(-Math.cos(d) * d4), (int)Math.round(18.0 * d3), n);
            return;
        }
        EmoteWheelArt.c(drawContext, d, d2, d3);
        try {
            EmoteWheelArt.C(drawContext, wedge, 0, n);
            if (n2 >>> 24 != 0) {
                EmoteWheelArt.C(drawContext, wedge, 1, n2);
            }
            if (n3 >>> 24 != 0) {
                EmoteWheelArt.C(drawContext, wedge, 2, n3);
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void edge(DrawContext drawContext, double d, double d2, int n) {
        Wedge wedge = EmoteWheelArt.W();
        if (wedge == null || n >>> 24 == 0) {
            return;
        }
        EmoteWheelArt.c(drawContext, d, d2, 1.0);
        try {
            EmoteWheelArt.C(drawContext, wedge, 2, n);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static void c(DrawContext drawContext, double d, double d2, double d3) {
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().rotate((float)d);
        drawContext.getMatrices().translate(0.0f, (float)(-(d2 + 98.0)));
        drawContext.getMatrices().scale((float)d3, (float)d3);
        drawContext.getMatrices().translate(0.0f, 98.0f);
    }

    private static void C(DrawContext drawContext, Wedge wedge, int n, int n2) {
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, y, W, -143, 0.0f, (float)(wedge.height * n), L, E, wedge.width, wedge.height, wedge.width, wedge.height * 3, UiOpacity.color(n2));
    }

    private static final class Wedge
    extends ReloadableTexture {
        final int density;
        final int width;
        final int height;

        Wedge(int n) {
            super(y);
            this.density = n;
            this.width = L * n;
            this.height = E * n;
        }

        public TextureContents loadContents(ResourceManager resourceManager) {
            NativeImage nativeImage = new NativeImage(this.width, this.height * 3, false);
            try {
                for (int i = 0; i < this.height; ++i) {
                    for (int j = 0; j < this.width; ++j) {
                        double d = (double)W + ((double)j + 0.5) / (double)this.density;
                        double d2 = -143.0 + ((double)i + 0.5) / (double)this.density;
                        double d3 = EmoteWheelArt.signedDistance(d, d2);
                        double d4 = this.p(d3);
                        double d5 = this.p(d3) - this.p(d3 - 1.1);
                        double d6 = Math.min(d4, this.p(Math.hypot(d, d2) - 138.5));
                        nativeImage.setColorArgb(j, i, (int)Math.round(d4 * 255.0) << 24 | 0xFFFFFF);
                        nativeImage.setColorArgb(j, i + this.height, (int)Math.round(Math.max(0.0, d5) * 255.0) << 24 | 0xFFFFFF);
                        nativeImage.setColorArgb(j, i + this.height * 2, (int)Math.round(d6 * 255.0) << 24 | 0xFFFFFF);
                    }
                }
                return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.field_64077, 0.0f));
            }
            catch (RuntimeException runtimeException) {
                nativeImage.close();
                throw runtimeException;
            }
        }

        private double p(double d) {
            return Math.clamp(d * (double)this.density + 0.5, 0.0, 1.0);
        }
    }
}

