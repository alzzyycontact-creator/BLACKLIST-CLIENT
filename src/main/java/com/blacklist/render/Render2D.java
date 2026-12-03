/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  org.joml.Matrix3x2fStack
 */
package com.blacklist.render;

import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

public final class Render2D {
    public static void rect(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        if (n3 > 0 && n4 > 0) {
            drawContext.fill(n, n2, n + n3, n2 + n4, UiOpacity.color(n5));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void area(DrawContext drawContext, float f, float f2, float f3, float f4, int n) {
        if (!(f3 > f) || !(f4 > f2) || n >>> 24 == 0) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2);
            drawContext.getMatrices().scale(f3 - f, f4 - f2);
            drawContext.fill(0, 0, 1, 1, UiOpacity.color(n));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void areaGradient(DrawContext drawContext, float f, float f2, float f3, float f4, int n, int n2) {
        if (!(f3 > f) || !(f4 > f2) || (n | n2) >>> 24 == 0) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2);
            drawContext.getMatrices().scale(f3 - f, f4 - f2);
            drawContext.fillGradient(0, 0, 1, 1, UiOpacity.color(n), UiOpacity.color(n2));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void line(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n) {
        float f6 = f3 - f;
        float f7 = f4 - f2;
        float f8 = (float)Math.hypot(f6, f7);
        if (f5 <= 0.0f || n >>> 24 == 0 || !Float.isFinite(f8)) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2);
            drawContext.getMatrices().rotate((float)Math.atan2(f7, f6));
            drawContext.getMatrices().translate(-f5 / 2.0f, -f5 / 2.0f);
            drawContext.getMatrices().scale(f8 + f5, f5);
            drawContext.fill(0, 0, 1, 1, UiOpacity.color(n));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void hairline(DrawContext drawContext, int n, int n2, int n3, boolean bl, int n4) {
        if (n3 <= 0 || n4 >>> 24 == 0) {
            return;
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        float f = bl ? matrix3x2fStack.m00() : matrix3x2fStack.m11();
        float f2 = f * (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
        if (f2 <= 1.001f || matrix3x2fStack.m01() != 0.0f || matrix3x2fStack.m10() != 0.0f) {
            Render2D.rect(drawContext, n, n2, bl ? 1 : n3, bl ? n3 : 1, n4);
            return;
        }
        float f3 = bl ? matrix3x2fStack.m20() : matrix3x2fStack.m21();
        float f4 = (float)Math.floor((f * (float)(bl ? n : n2) + f3) * f2 / f + 0.001f);
        float f5 = (f4 * f / f2 - f3) / f;
        matrix3x2fStack.pushMatrix();
        try {
            if (bl) {
                matrix3x2fStack.translate(f5, (float)n2).scale(1.0f / f2, (float)n3);
            } else {
                matrix3x2fStack.translate((float)n, f5).scale((float)n3, 1.0f / f2);
            }
            drawContext.fill(0, 0, 1, 1, UiOpacity.color(n4));
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
    }

    public static void rounded(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n) {
        RoundedUi.round(drawContext, f, f2, f3, f4, f5, n);
    }

    public static void outline(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        Render2D.rect(drawContext, n, n2, n3, 1, n5);
        Render2D.rect(drawContext, n, n2 + n4 - 1, n3, 1, n5);
        Render2D.rect(drawContext, n, n2, 1, n4, n5);
        Render2D.rect(drawContext, n + n3 - 1, n2, 1, n4, n5);
    }

    public static void gradient(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        drawContext.fillGradient(n, n2, n + n3, n2 + n4, UiOpacity.color(n5), UiOpacity.color(n6));
    }

    public static void circle(DrawContext drawContext, int n, int n2, int n3, int n4) {
        if (n3 < 0) {
            return;
        }
        RoundedUi.round(drawContext, n - n3, n2 - n3, n3 * 2 + 1, n3 * 2 + 1, (float)n3 + 0.5f, n4);
    }

    public static void arc(DrawContext drawContext, int n, int n2, int n3, double d, double d2, int n4) {
        int n5 = Math.max(4, Math.min(96, n3 * 4));
        for (int i = 0; i <= n5; ++i) {
            double d3 = d + (d2 - d) * (double)i / (double)n5;
            Render2D.rect(drawContext, n + (int)(Math.cos(d3) * (double)n3), n2 + (int)(Math.sin(d3) * (double)n3), 1, 1, n4);
        }
    }

    public static void texture(DrawContext drawContext, Identifier identifier, int n, int n2, int n3, int n4, int n5, int n6) {
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, n, n2, 0.0f, 0.0f, n3, n4, n5, n6, n5, n6);
    }

    public static void panel(DrawContext drawContext, int n, int n2, int n3, int n4) {
        GlassUi.shadow(drawContext, n, n2, n3, n4);
        GlassUi.material(drawContext, n, n2, n3, n4, Theme.RADIUS_PANEL, Theme.PANEL, 0.8);
    }

    public static boolean contains(double d, double d2, int n, int n2, int n3, int n4) {
        return d >= (double)n && d < (double)(n + n3) && d2 >= (double)n2 && d2 < (double)(n2 + n4);
    }
}

