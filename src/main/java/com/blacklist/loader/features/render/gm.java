/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.CrosshairDrawing
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Render2D
 *  com.blacklist.render.UiOpacity
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.r5;
import com.blacklist.loader.features.render.wy;
import com.blacklist.render.CrosshairDrawing;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.UiOpacity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.AbstractTexture;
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

public final class gm {
    private static final y K = new y("live");
    private static final y a = new y("preview");

    private gm() {
    }

    private static b l(y y2, wy.x x2) {
        TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
        if (y2.n != textureManager) {
            y2.C = null;
            y2.x = null;
            y2.n = textureManager;
        }
        if (x2.equals(y2.x)) {
            return null;
        }
        if (y2.C == null || !y2.C.d.equals(x2)) {
            AbstractTexture abstractTexture = null;
            try {
                abstractTexture = new b(y2.J, x2);
                textureManager.registerTexture(y2.J, (ReloadableTexture)abstractTexture);
            }
            catch (RuntimeException runtimeException) {
                if (abstractTexture != null) {
                    abstractTexture.close();
                }
                y2.x = x2;
                BlacklistLog.once((String)"Crosshair", (String)"Mask upload failed; using simple cross until settings change", (Throwable)runtimeException);
                return null;
            }
            y2.C = abstractTexture;
            y2.x = null;
            BlacklistLog.debug((String)"Crosshair", (String)"Prepared {} mask at {} pixels per GUI unit", (Object[])new Object[]{x2.j(), x2.w()});
        }
        return y2.C;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void q(DrawContext drawContext, int n2, int n3, String string, int n4, int n5, CrosshairDrawing crosshairDrawing, int n6, boolean bl, double d2, boolean bl2) {
        if (n6 >>> 24 == 0) {
            return;
        }
        y y2 = bl2 ? a : K;
        double d3 = MinecraftClient.getInstance().getWindow().getScaleFactor();
        double d4 = wy.q(Math.hypot(drawContext.getMatrices().m00(), drawContext.getMatrices().m01()) * d3);
        wy.x x2 = new wy.x(string, n4, n5, bl, d4, crosshairDrawing);
        b b3 = gm.l(y2, x2);
        if (b3 == null) {
            int n7 = Math.min(n4, n5 + 1);
            Render2D.rect((DrawContext)drawContext, (int)(n2 - n7), (int)n3, (int)(2 * n7 + 1), (int)1, (int)n6);
            Render2D.rect((DrawContext)drawContext, (int)n2, (int)(n3 - n7), (int)1, (int)(2 * n7 + 1), (int)n6);
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)n2, (float)n3);
            double d5 = b3.k % 2 == 0 ? 0.0 : 0.5;
            double d6 = (double)drawContext.getMatrices().m20() * d3;
            double d7 = (double)drawContext.getMatrices().m21() * d3;
            drawContext.getMatrices().translateLocal((float)(((double)Math.round(d6 - d5) + d5 - d6) / d3), (float)(((double)Math.round(d7 - d5) + d5 - d7) / d3));
            if (d2 != 0.0) {
                drawContext.getMatrices().rotate((float)d2);
            }
            drawContext.getMatrices().scale((float)(1.0 / d4));
            drawContext.getMatrices().translate((float)(-b3.k) / 2.0f, (float)(-b3.O) / 2.0f);
            gm.Q(drawContext, y2.J, b3, n6, bl);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void d(DrawContext drawContext, int n2, int n3, r5.y y2, int n4, int n5, double d2) {
        if (n5 >>> 24 == 0) {
            return;
        }
        double d3 = 2.0 * (double)n4 / (double)Math.max(y2.e(), y2.Z());
        float f2 = (float)((double)y2.e() * d3);
        float f3 = (float)((double)y2.Z() * d3);
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)n2, (float)n3);
            if (d2 != 0.0) {
                drawContext.getMatrices().rotate((float)d2);
            }
            drawContext.getMatrices().scale(f2 / 64.0f, f3 / 64.0f);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, y2.p(), -32, -32, 0.0f, 0.0f, 64, 64, y2.e(), y2.Z(), y2.e(), y2.Z(), UiOpacity.color((int)(n5 | 0xFFFFFF)));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public static int S(r5.y y2, int n2, boolean bl) {
        double d2 = 2.0 * (double)n2 / (double)Math.max(y2.e(), y2.Z());
        double d3 = bl ? Math.hypot(y2.e(), y2.Z()) * d2 / 2.0 : (double)n2;
        return (int)Math.ceil(d3 + 1.0);
    }

    private static void Q(DrawContext drawContext, Identifier identifier, b b3, int n2, boolean bl) {
        if (bl) {
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 0.0f, b3.O, b3.k, b3.O, b3.k, b3.O, b3.k, b3.O * 2, UiOpacity.color((int)(n2 & 0xFF000000)));
        }
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 0.0f, 0.0f, b3.k, b3.O, b3.k, b3.O, b3.k, b3.O * 2, UiOpacity.color((int)n2));
    }

    private static final class y {
        final Identifier J;
        b C;
        TextureManager n;
        wy.x x;

        y(String string) {
            this.J = Identifier.of("blacklist-client", "crosshair/" + string);
        }
    }

    private static final class b
    extends ReloadableTexture {
        final wy.x d;
        final int k;
        final int O;
        final wy.l z;

        b(Identifier identifier, wy.x x2) {
            super(identifier);
            this.d = x2;
            this.z = new wy(x2).l();
            this.k = this.z.m();
            this.O = this.z.a();
        }

        @Override
        public TextureContents loadContents(ResourceManager resourceManager) {
            NativeImage nativeImage = new NativeImage(this.k, this.O * 2, false);
            try {
                for (int i2 = 0; i2 < this.O * 2; ++i2) {
                    for (int i3 = 0; i3 < this.k; ++i3) {
                        nativeImage.setColorArgb(i3, i2, this.z.j()[i2 * this.k + i3]);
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

