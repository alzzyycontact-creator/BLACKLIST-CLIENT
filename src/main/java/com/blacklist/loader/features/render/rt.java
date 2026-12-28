/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CrosshairPainter
 *  com.blacklist.render.CrosshairDrawing
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.CrosshairPainter;
import com.blacklist.loader.features.render.gm;
import com.blacklist.loader.features.render.r5;
import com.blacklist.loader.features.render.wy;
import com.blacklist.render.CrosshairDrawing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import com.blacklist.render.Render2D;
import com.blacklist.render.UiOpacity;

public final class rt
implements CrosshairPainter {
    private double v;
    private long x;
    private double d;
    private double X;
    private double L;
    private long Q;
    private r5.y z;
    private r5.y h;

    public void prepare(DrawContext drawContext, boolean bl, int n2, boolean bl2) {
        r5.y y2 = null;
        if (bl) {
            double d2 = Math.hypot(drawContext.getMatrices().m00(), drawContext.getMatrices().m01()) * (double)MinecraftClient.getInstance().getWindow().getScaleFactor();
            y2 = r5.W((int)Math.ceil((double)(2 * n2) * d2), bl2);
        }
        if (bl2) {
            this.h = y2;
        } else {
            this.z = y2;
        }
    }

    public int radius(boolean bl, String string, int n2, int n3, boolean bl2, boolean bl3) {
        if ("BL Logo".equals(string)) return (int)Math.ceil(n2 * (bl3 ? Math.sqrt(2.0) : 1.0)) + 1;
        r5.y y2 = bl ? this.z : null;
        return y2 != null ? gm.S(y2, n2, bl3) : wy.e(string, n2, n3, bl2);
    }

    public void draw(DrawContext drawContext, int n2, int n3, boolean bl, String string, int n4, int n5, CrosshairDrawing crosshairDrawing, int n6, boolean bl2, double d2, boolean bl3) {
        if ("BL Logo".equals(string)) {
            if (n6 >>> 24 == 0) return;
            // Draw the real monogram from a texture instead of assembling letters out of
            // rectangles. The shipped mark is a slanted BL whose B is built from bars and
            // whose L is a heavy diagonal; stroke rectangles cannot reproduce that, which is
            // why the old version read as two unrelated blocks. A texture also keeps the
            // proportions right at every radius instead of re-deriving them each time.
            int size = Math.max(8, n4 * 2);
            int colour = UiOpacity.color(n6);
            Identifier mark = Identifier.of("blacklist-client", "textures/gui/bl_logo.png");
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate((float) n2, (float) n3);
                if (d2 != 0.0) drawContext.getMatrices().rotate((float) d2);
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, mark,
                        -size / 2, -size / 2, 0.0f, 0.0f, size, size, size, size, colour);
            } finally { drawContext.getMatrices().popMatrix(); }
            return;
        }
        r5.y y2 = bl ? (bl3 ? this.h : this.z) : null;
        if (y2 != null) {
            gm.d(drawContext, n2, n3, y2, n4, n6, d2);
        } else {
            gm.q(drawContext, n2, n3, bl ? "Cross" : string, n4, n5, crosshairDrawing, n6, bl2, d2, bl3);
        }
    }

    public double spin(boolean bl, double d2) {
        long l5 = System.nanoTime();
        if (!bl) {
            this.v = 0.0;
            this.x = l5;
            return 0.0;
        }
        double d3 = Math.clamp((double)(l5 - this.x) / 1.0E9, 0.0, 0.1);
        this.x = l5;
        this.v = (this.v + d3 * Math.toRadians(d2)) % (Math.PI * 2);
        return this.v;
    }

    public double turnAngle(boolean bl, double d2) {
        if (!bl || this.Q == 0L) {
            return this.X;
        }
        double d3 = Math.clamp((double)(System.nanoTime() - this.Q) / 1.0E9 / d2, 0.0, 1.0);
        return this.Y(d3, d2);
    }

    public void queueTurn(long l5, double d2) {
        double d3 = this.Q == 0L ? 1.0 : Math.clamp((double)(l5 - this.Q) / 1.0E9 / d2, 0.0, 1.0);
        double d4 = this.Y(d3, d2);
        double d5 = this.S(d3, d2);
        double d6 = Math.floor(d4 / (Math.PI * 2)) * 2.0 * Math.PI;
        this.d = d4 - d6;
        this.X = this.X - d6 + 1.5707963267948966;
        this.L = d5;
        this.Q = l5;
    }

    private double Y(double d2, double d3) {
        double d4 = d2 * d2;
        double d5 = d4 * d2;
        return (2.0 * d5 - 3.0 * d4 + 1.0) * this.d + (d5 - 2.0 * d4 + d2) * this.L * d3 + (3.0 * d4 - 2.0 * d5) * this.X;
    }

    private double S(double d2, double d3) {
        double d4 = d2 * d2;
        return ((6.0 * d4 - 6.0 * d2) * this.d + (3.0 * d4 - 4.0 * d2 + 1.0) * this.L * d3 + (6.0 * d2 - 6.0 * d4) * this.X) / d3;
    }

    public void resetTurn() {
        this.L = 0.0;
        this.X = 0.0;
        this.d = 0.0;
        this.Q = 0L;
    }

    public void reset() {
        this.v = 0.0;
        this.resetTurn();
    }

    public void close() {
        this.reset();
        this.h = null;
        this.z = null;
        r5.release();
    }
}

