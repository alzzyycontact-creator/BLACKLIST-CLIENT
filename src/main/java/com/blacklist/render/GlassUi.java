/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  org.joml.Matrix3x2fStack
 *  org.joml.Vector2f
 */
package com.blacklist.render;

import com.blacklist.gui.UiServices;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class GlassUi {
    private static final Identifier x = Identifier.of((String)"blacklist-client", (String)"textures/gui/glass/fill.png");
    private static final Identifier q = Identifier.of((String)"blacklist-client", (String)"textures/gui/glass/rim.png");
    private static final int[] o = new int[]{0, 48, 80};
    private static final int[] V = new int[]{48, 32, 48};
    private static boolean c;
    static final double CONTOUR_LAP_SECONDS = 6.0;
    public static final double CARD_WASH = 0.075;
    public static final double PANEL_WASH = 0.045;
    public static final double FIELD_WASH = 0.055;

    private GlassUi() {
    }

    private static void G(DrawContext drawContext, Identifier identifier, int n, int n2, int n3, int n4, int n5, int n6) {
        n6 = UiOpacity.color(n6);
        if (n3 <= 0 || n4 <= 0 || n6 >>> 24 == 0) {
            return;
        }
        int n7 = Math.min(n5, Math.min(n3, n4) / 2);
        for (int i = 0; i < 3; ++i) {
            int n8;
            int n9 = i == 0 ? n2 : (i == 1 ? n2 + n7 : n2 + n4 - n7);
            int n10 = n8 = i == 1 ? n4 - 2 * n7 : n7;
            if (n8 <= 0) continue;
            for (int j = 0; j < 3; ++j) {
                int n11;
                int n12 = j == 0 ? n : (j == 1 ? n + n7 : n + n3 - n7);
                int n13 = n11 = j == 1 ? n3 - 2 * n7 : n7;
                if (n11 <= 0) continue;
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, n12, n9, (float)o[j], (float)o[i], n11, n8, V[j], V[i], 128, 128, identifier.equals((Object)q) ? ColorUtil.fade(n6, i == 0 ? 1.0 : (i == 1 ? 0.55 : 0.28)) : n6);
            }
        }
    }

    public static void round(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        RoundedUi.round(drawContext, n, n2, n3, n4, n5, n6);
    }

    static void mask(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        GlassUi.G(drawContext, x, n, n2, n3, n4, n5, n6);
    }

    static void maskRim(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        GlassUi.G(drawContext, q, n, n2, n3, n4, n5, n6);
    }

    public static void surface(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, int n7, double d) {
        GlassUi.round(drawContext, n, n2, n3, n4, n5, ColorUtil.mix(n6, n7, 0.6));
        RoundedUi.rim(drawContext, n, n2, n3, n4, n5, ColorUtil.fade(Theme.EDGE, d), ColorUtil.fade(Theme.EDGE_LOW, d));
    }

    public static void material(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, double d) {
        GlassUi.surface(drawContext, n, n2, n3, n4, n5, n6, n6, d);
    }

    public static void window(DrawContext drawContext, int n, int n2, int n3, int n4) {
        GlassUi.backdrop(drawContext, n, n2, n3, n4);
        GlassUi.edge(drawContext, n, n2, n3, n4);
    }

    public static void backdrop(DrawContext drawContext, int n, int n2, int n3, int n4) {
        boolean bl;
        boolean bl2 = MinecraftClient.getInstance().world != null;
        boolean bl3 = bl = bl2 && !UiServices.extractingWarp() && UiServices.blurActive();
        if (bl) {
            GlassUi.blurBehind(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW, 1.0);
        }
        GlassUi.shadow(drawContext, n, n2, n3, n4);
        GlassUi.round(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW, bl2 && !bl ? Theme.windowFill() : Theme.BACKGROUND);
        double d = Theme.accentChroma();
        if (Theme.workspaceStyle() && d > 0.01) {
            RoundedUi.gradient(drawContext, n, n2, n3, (float)n4 * 0.5f, Theme.RADIUS_WINDOW, ColorUtil.alpha(Theme.accent, 0.07 * d), ColorUtil.alpha(Theme.accent, 0.0));
        }
    }

    public static void blurBehind(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, double d) {
        GlassUi.blurBehind(drawContext, f, f2, f3, f4, f5, f5, f5, f5, d);
    }

    public static void blurBehind(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, double d) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        Vector2f vector2f = matrix3x2fStack.transformPosition(f, f2, new Vector2f());
        float f9 = f3 * matrix3x2fStack.m00();
        float f10 = f3 * matrix3x2fStack.m01();
        float f11 = f4 * matrix3x2fStack.m10();
        float f12 = f4 * matrix3x2fStack.m11();
        float f13 = (float)Math.sqrt(Math.abs(matrix3x2fStack.m00() * matrix3x2fStack.m11() - matrix3x2fStack.m01() * matrix3x2fStack.m10()));
        UiServices.blurPanel(vector2f.x + Math.min(0.0f, f9) + Math.min(0.0f, f11), vector2f.y + Math.min(0.0f, f10) + Math.min(0.0f, f12), Math.abs(f9) + Math.abs(f11), Math.abs(f10) + Math.abs(f12), f5 * f13, f6 * f13, f7 * f13, f8 * f13, (float)(Math.clamp(d, 0.0, 1.0) * UiOpacity.current()));
    }

    public static HudBlurScope hudBlur(boolean bl) {
        HudBlurScope hudBlurScope = new HudBlurScope(c);
        c = bl;
        return hudBlurScope;
    }

    public static void hudBlurBehind(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, double d) {
        if (c && UiServices.blurActive() && !UiServices.extractingWarp()) {
            GlassUi.blurBehind(drawContext, f, f2, f3, f4, f5, f6, f7, f8, d);
        }
    }

    public static void hudBlurBehind(DrawContext drawContext, float f, float f2, float f3, float f4, float f5) {
        GlassUi.hudBlurBehind(drawContext, f, f2, f3, f4, f5, f5, f5, f5, 1.0);
    }

    public static void windowGlow(DrawContext drawContext, int n, int n2, int n3, int n4) {
        double d = Theme.accentChroma();
        if (d <= 0.01) {
            return;
        }
        double d2 = UiServices.motion() ? 0.5 + 0.5 * Math.sin((double)System.nanoTime() / 1.0E9 * 1.6) : 0.5;
        GlassUi.glow(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW, 14.0f, ColorUtil.alpha(Theme.accent, (0.12 + 0.05 * d2) * d));
    }

    public static void edge(DrawContext drawContext, int n, int n2, int n3, int n4) {
        if (Theme.workspaceStyle()) {
            RoundedUi.rim(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW, ColorUtil.mix(Theme.EDGE, ColorUtil.alpha(Theme.accent, 0.5), 0.65 * Theme.accentPresence()), Theme.EDGE_LOW);
            return;
        }
        RoundedUi.rim(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW, Theme.EDGE, Theme.EDGE_LOW);
    }

    public static void card(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, double d) {
        if (Theme.workspaceStyle() && d > 0.0) {
            RoundedUi.glow(drawContext, n, n2, n3, n4, n5, 10.0f + 6.0f * (float)d, ColorUtil.fade(Theme.SHADOW, 0.35 * d), ColorUtil.fade(Theme.SHADOW, 0.7 * d));
        }
        GlassUi.round(drawContext, n, n2, n3, n4, n5, n6);
        RoundedUi.rim(drawContext, n, n2, n3, n4, n5, Theme.EDGE, Theme.EDGE);
    }

    public static void glow(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, int n) {
        if (!Theme.workspaceStyle() || !UiServices.bloomActive()) {
            return;
        }
        RoundedUi.glow(drawContext, f, f2, f3, f4, f5, f6, n, n);
    }

    public static void contourLight(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        if (!Theme.workspaceStyle()) {
            return;
        }
        double d = UiServices.motion() ? (double)System.nanoTime() / 1.0E9 / 6.0 : 0.0;
        RoundedUi.sweep(drawContext, n, n2, n3, n4, n5, UiServices.bloomActive() ? 6.0f : 0.0f, d, n6);
    }

    public static void input(DrawContext drawContext, int n, int n2, int n3, int n4, double d) {
        GlassUi.input(drawContext, n, n2, n3, n4, Theme.workspaceStyle() ? Math.min(8, n4 / 2) : Theme.RADIUS_CONTROL, d);
    }

    public static void input(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, double d) {
        if (!Theme.workspaceStyle()) {
            GlassUi.material(drawContext, n, n2, n3, n4, n5, Theme.INPUT, 0.5 + 0.6 * d);
            if (d > 0.001) {
                RoundedUi.rim(drawContext, n, n2, n3, n4, n5, ColorUtil.alpha(Theme.TEXT, 0.45 * d), ColorUtil.alpha(Theme.TEXT, 0.25 * d));
            }
            return;
        }
        int n6 = Theme.focusAccent(n, Theme.INPUT);
        if (d > 0.001) {
            RoundedUi.glow(drawContext, n, n2, n3, n4, n5, 7.0f, ColorUtil.alpha(n6, 0.24 * d), ColorUtil.alpha(n6, 0.24 * d));
        }
        GlassUi.round(drawContext, n, n2, n3, n4, n5, GlassUi.wash(ColorUtil.mix(Theme.INPUT, Theme.HOVER, 0.5 * d), 0.055 + 0.03 * d));
        RoundedUi.rim(drawContext, n, n2, n3, n4, n5, ColorUtil.mix(Theme.EDGE, ColorUtil.alpha(n6, 0.9), d), ColorUtil.mix(Theme.EDGE_LOW, ColorUtil.alpha(n6, 0.9), d));
    }

    public static void inspector(DrawContext drawContext, int n, int n2, int n3, int n4) {
        if (Theme.workspaceStyle()) {
            GlassUi.card(drawContext, n, n2, n3, n4, Theme.RADIUS_MODULE, GlassUi.wash(ColorUtil.mix(Theme.PANEL, Theme.SUNKEN | 0xFF000000, 0.35), 0.045), 1.0);
            return;
        }
        GlassUi.round(drawContext, n, n2, n3, n4, Theme.RADIUS_PANEL, Theme.INSPECTOR);
        Render2D.hairline(drawContext, n, n2 + 4, Math.max(0, n4 - 8), true, Theme.EDGE);
    }

    public static void focus(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        if (Theme.workspaceStyle()) {
            RoundedUi.ring(drawContext, n - 1, n2 - 1, n3 + 2, n4 + 2, n5 + 1, ColorUtil.alpha(Theme.focusAccent(n, Theme.PANEL), 0.85));
            return;
        }
        RoundedUi.rim(drawContext, n - 1, n2 - 1, n3 + 2, n4 + 2, n5 + 1, ColorUtil.fade(Theme.TEXT, 0.55), ColorUtil.fade(Theme.TEXT, 0.3));
    }

    public static void control(DrawContext drawContext, int n, int n2, int n3, int n4, double d, boolean bl) {
        GlassUi.material(drawContext, n, n2, n3, n4, Theme.RADIUS_CONTROL, ColorUtil.mix(Theme.PANEL, Theme.HOVER, bl ? 1.0 : d), 0.6 + d * 0.4);
    }

    public static void toggle(DrawContext drawContext, int n, int n2, boolean bl) {
        GlassUi.toggle(drawContext, n, n2, bl ? 1.0 : 0.0);
    }

    public static void toggle(DrawContext drawContext, int n, int n2, double d) {
        GlassUi.toggle(drawContext, n, n2, d, Theme.controlAccent(n), ModuleRowStyle.controlInk(Theme.SOLID) == -15132391);
    }

    public static void toggle(DrawContext drawContext, int n, int n2, double d, int n3, boolean bl) {
        double d2 = Math.clamp(d, 0.0, 1.0);
        int n4 = ModuleRowStyle.readableAccent(n3, Theme.PANEL | 0xFF000000);
        int n5 = ModuleRowStyle.controlInk(n4);
        if (Theme.workspaceStyle()) {
            n5 = ModuleRowStyle.contrast(-1, n4) >= 2.2 ? -1 : -15132388;
            int n6 = bl ? -2894888 : ColorUtil.mix(Theme.RECESS | 0xFF000000, Theme.TEXT, 0.12);
            int n7 = bl ? -1 : -3552816;
            switch (Theme.look().switches()) {
                case "Square": {
                    GlassUi.k(drawContext, n, n2, d2, n4, n6, ColorUtil.mix(n7, n5, d2), bl);
                    return;
                }
                case "Minimal": {
                    GlassUi.X(drawContext, n, n2, d2, n4, n6, bl);
                    return;
                }
            }
            if (d2 > 0.01) {
                GlassUi.glow(drawContext, n, n2, 24.0f, 13.0f, 6.5f, 5.0f, ColorUtil.alpha(n4, 0.35 * d2));
            }
            RoundedUi.round(drawContext, n, n2, 24.0f, 13.0f, 6.5f, ColorUtil.mix(n6, n4, d2));
            if (d2 > 0.01) {
                RoundedUi.horizontalGradient(drawContext, n, n2, 24.0f, 13.0f, 6.5f, ColorUtil.alpha(Theme.secondary, 0.0), ColorUtil.alpha(Theme.secondary, 0.55 * d2));
            }
            if (d2 < 0.999) {
                RoundedUi.rim(drawContext, n, n2, 24.0f, 13.0f, 6.5f, ColorUtil.fade(Theme.EDGE, 1.0 - d2), ColorUtil.fade(Theme.EDGE_LOW, 1.0 - d2));
            }
            float f = (float)(3.15 * (1.0 - Math.abs(d2 * 2.0 - 1.0)));
            float f2 = 9.0f + f;
            float f3 = (float)(n + 2) + (float)(11.0 * d2) - f * (float)d2;
            RoundedUi.glow(drawContext, f3, n2 + 2, f2, 9.0f, 4.5f, 3.0f, 0x48000000, 0x5A000000);
            RoundedUi.round(drawContext, f3, n2 + 2, f2, 9.0f, 4.5f, ColorUtil.mix(n7, n5, d2));
            if (bl) {
                RoundedUi.rim(drawContext, f3, n2 + 2, f2, 9.0f, 4.5f, 0x1C000000, 0x2A000000);
            }
            return;
        }
        int n8 = ColorUtil.mix(bl ? -9143678 : -12961217, n4, d2);
        GlassUi.material(drawContext, n + 1, n2 + 1, 22, 12, 6, n8, 0.35);
        int n9 = n + 3 + (int)Math.round(d2 * 10.0);
        GlassUi.round(drawContext, n9, n2 + 3, 8, 8, 4, 0x38000000);
        GlassUi.round(drawContext, n9, n2 + 3, 8, 8, 4, ColorUtil.mix(-1776408, n5, d2));
    }

    private static void k(DrawContext drawContext, int n, int n2, double d, int n3, int n4, int n5, boolean bl) {
        if (d > 0.01) {
            GlassUi.glow(drawContext, n, n2, 24.0f, 13.0f, 2.5f, 5.0f, ColorUtil.alpha(n3, 0.3 * d));
        }
        RoundedUi.round(drawContext, n, n2, 24.0f, 13.0f, 2.5f, ColorUtil.mix(n4, n3, d));
        if (d < 0.999) {
            RoundedUi.rim(drawContext, n, n2, 24.0f, 13.0f, 2.5f, ColorUtil.fade(Theme.EDGE, 1.0 - d), ColorUtil.fade(Theme.EDGE_LOW, 1.0 - d));
        }
        float f = (float)(n + 2) + (float)(11.0 * d);
        RoundedUi.glow(drawContext, f, n2 + 2, 9.0f, 9.0f, 1.5f, 2.5f, 0x40000000, 0x50000000);
        RoundedUi.round(drawContext, f, n2 + 2, 9.0f, 9.0f, 1.5f, n5);
        if (bl) {
            RoundedUi.rim(drawContext, f, n2 + 2, 9.0f, 9.0f, 1.5f, 0x1C000000, 0x2A000000);
        }
    }

    private static void X(DrawContext drawContext, int n, int n2, double d, int n3, int n4, boolean bl) {
        RoundedUi.round(drawContext, n + 1, n2 + 4, 22.0f, 5.0f, 2.5f, ColorUtil.mix(n4, ColorUtil.alpha(n3, 0.55), d));
        float f = 5.5f;
        float f2 = (float)(n + 1) + f + (float)((double)(22.0f - 2.0f * f) * d);
        RoundedUi.glow(drawContext, f2 - f, n2 + 1, 2.0f * f, 2.0f * f, f, 2.5f, 0x40000000, 0x50000000);
        int n5 = ColorUtil.mix(bl ? -1 : -1776408, n3 | 0xFF000000, d);
        RoundedUi.round(drawContext, f2 - f, n2 + 1, 2.0f * f, 2.0f * f, f, n5);
        float f3 = f * 0.42f;
        RoundedUi.round(drawContext, f2 - f3, (float)(n2 + 1) + f - f3, 2.0f * f3, 2.0f * f3, f3, ColorUtil.mix(ColorUtil.alpha(Theme.SOLID, 0.6), -1, d));
    }

    public static void scrollbar(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        if (n4 <= n3) {
            return;
        }
        int n6 = Math.min(n3, Math.max(18, n3 * n3 / n4));
        int n7 = (int)((double)(n3 - n6) * (double)n5 / (double)(n4 - n3));
        GlassUi.round(drawContext, n, n2 + n7, 2, n6, 1, Theme.workspaceStyle() ? ColorUtil.alpha(Theme.MUTED, 0.4) : -2139654281);
    }

    public static void raisedCard(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n, double d) {
        if (d > 0.0) {
            RoundedUi.glow(drawContext, f, f2, f3, f4, f5, 5.0f + 4.0f * (float)d, ColorUtil.alpha(-16777216, 0.08 * d), ColorUtil.alpha(-16777216, 0.2 * d));
        }
        RoundedUi.round(drawContext, f, f2, f3, f4, f5, n);
        RoundedUi.rim(drawContext, f, f2, f3, f4, f5, ColorUtil.fade(Theme.EDGE, 0.8), ColorUtil.fade(Theme.EDGE_LOW, 0.8));
    }

    public static boolean darkGlass() {
        return Theme.workspaceStyle() && ModuleRowStyle.controlInk(Theme.PANEL | 0xFF000000) == -1;
    }

    public static int wash(int n, double d) {
        return GlassUi.darkGlass() ? ColorUtil.alpha(Theme.TEXT, Math.clamp(d, 0.0, 1.0)) : n;
    }

    public static int cardFill(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return GlassUi.wash(ColorUtil.fade(Theme.PANEL, d), 0.075 * d);
    }

    public static int restFill(int n, double d) {
        return ColorUtil.mix(n | 0xFF000000, Theme.TEXT | 0xFF000000, 0.065 + 0.045 * Math.clamp(d, 0.0, 1.0));
    }

    public static void pillToggle(DrawContext drawContext, int n, int n2, double d, int n3) {
        d = Math.clamp(d, 0.0, 1.0);
        int n4 = Theme.onColor(n, n3);
        boolean bl = ModuleRowStyle.controlInk(Theme.PANEL | 0xFF000000) == -15132391;
        int n5 = ColorUtil.mix(GlassUi.restFill(n3, 0.0), Theme.TEXT | 0xFF000000, bl ? 0.2 : 0.07);
        int n6 = bl ? -1 : -3158058;
        int n7 = ModuleRowStyle.controlInk(n4) == -1 ? -1 : -15198181;
        int n8 = ColorUtil.mix(n6, n7, d);
        switch (Theme.look().switches()) {
            case "Square": {
                GlassUi.k(drawContext, n, n2, d, n4, n5, n8, bl);
                return;
            }
            case "Minimal": {
                GlassUi.X(drawContext, n, n2, d, n4, n5, bl);
                return;
            }
        }
        RoundedUi.round(drawContext, n, n2, 24.0f, 13.0f, 6.5f, ColorUtil.mix(n5, n4, d));
        float f = (float)(2.6999999999999997 * (1.0 - Math.abs(d * 2.0 - 1.0)));
        float f2 = (float)(n + 2) + (float)(11.0 * d) - f * (float)d;
        RoundedUi.glow(drawContext, f2, n2 + 2, 9.0f + f, 9.0f, 4.5f, 2.0f, 0x26000000, 0x38000000);
        RoundedUi.round(drawContext, f2, n2 + 2, 9.0f + f, 9.0f, 4.5f, n8);
    }

    public static void hud(DrawContext drawContext, int n, int n2, int n3, int n4, double d) {
        GlassUi.material(drawContext, n, n2, n3, n4, Theme.RADIUS_CARD, ColorUtil.fade(Theme.BACKGROUND, d), d * 0.7);
    }

    public static void border(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        GlassUi.border(drawContext, n, n2, n3, n4, Theme.RADIUS_PANEL, n5);
    }

    public static void border(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6) {
        RoundedUi.rim(drawContext, n, n2, n3, n4, n5, n6, ColorUtil.fade(n6, 0.28));
    }

    public static void shadow(DrawContext drawContext, int n, int n2, int n3, int n4) {
        GlassUi.shadow(drawContext, n, n2, n3, n4, Theme.RADIUS_WINDOW);
    }

    public static void shadow(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        if (Theme.workspaceStyle()) {
            RoundedUi.glow(drawContext, n, n2, n3, n4, n5, 30.0f, ColorUtil.fade(Theme.SHADOW, 0.25), Theme.SHADOW);
            RoundedUi.glow(drawContext, n, n2, n3, n4, n5, 6.0f, ColorUtil.fade(Theme.SHADOW, 0.45), ColorUtil.fade(Theme.SHADOW, 0.7));
            return;
        }
        for (int i = 8; i >= 2; i -= 2) {
            GlassUi.round(drawContext, n - i, n2 - i + 5, n3 + i * 2, n4 + i * 2, Theme.RADIUS_WINDOW + i, 0x9000000);
        }
    }

    public record HudBlurScope(boolean previous) implements AutoCloseable
    {
        @Override
        public void close() {
            c = this.previous;
        }
    }
}

