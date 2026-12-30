/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.widget.ButtonWidget
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.MenuEntrance;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.Theme;
import com.blacklist.render.UiGoo;
import java.util.function.Consumer;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;

public final class MainMenuButton
extends ButtonWidget {
    private final Kind X;
    private final Animation H = new Animation(0.0);
    private MenuEntrance.Pose B = MenuEntrance.Pose.REST;
    private double G;
    private float f;
    private float j;
    private long c;
    private float y;
    private float h;
    private double Y;
    private double W;
    private long t;
    private boolean x = true;
    private double Q = Double.POSITIVE_INFINITY;
    public Consumer<DrawContext> content;
    public static final int STROKE = -16777216;
    public static final float STROKE_WIDTH = 0.55f;
    public static final FontManager.Weight LABEL = FontManager.Weight.CLICK_MEDIUM;
    public static final float LABEL_SIZE = 1.375f;
    public static final float CAP_CENTER = 4.6f;
    public static final float UNDERLINE = 10.2f;
    public static final float GLOW_WIDTH = 2.6f;
    public static final float GLOW_REACH = 56.0f;
    public static final float GOO_FOLLOW_MS = 45.0f;
    public static final float GOO_SWELL_MS = 110.0f;
    public static final float GOO_ROOM = 3.0f;
    public static final float PULL_MAX = 3.0f;
    public static final float PULL_REACH = 56.0f;
    public static final float PULL_MS = 90.0f;

    public MainMenuButton(net.minecraft.text.Text text2, Kind kind, Runnable runnable, MainMenuLayout.Box box) {
        super(box.x(), box.y(), box.width(), box.height(), text2, buttonWidget -> runnable.run(), DEFAULT_NARRATION_SUPPLIER);
        this.X = kind;
    }

    private boolean selectedDesign;
    private boolean selectedPrimary;

    public MainMenuButton selectedDesign(boolean primary) {
        this.selectedDesign = true;
        this.selectedPrimary = primary;
        return this;
    }

    private void drawSelectedDesign(DrawContext ctx, int mx, int my) {
        boolean hovered = this.isMouseOver(mx, my) || this.isFocused();
        int fill = selectedPrimary ? (hovered ? 0xFF7545AD : 0xFF593285) : (hovered ? 0xFF30263F : 0xFF211B2D);
        com.blacklist.render.RoundedUi.round(ctx, getX(), getY(), getWidth(), getHeight(), 6, fill);
        com.blacklist.render.RoundedUi.rim(ctx, getX(), getY(), getWidth(), getHeight(), 6,
                selectedPrimary ? 0xFFAA79EF : 0xFF574067, 0xFF3E2A4E);
        String label = FontManager.uiEllipsis(getMessage().getString(), getWidth() - 18, FontManager.Role.BODY);
        FontManager.uiDraw(ctx, label, getX() + (getWidth() - FontManager.uiWidth(label, FontManager.Role.BODY)) / 2,
                getY() + (getHeight() - FontManager.Role.BODY.height()) / 2, hovered ? 0xFFFFFFFF : 0xFFE7DEF1, FontManager.Role.BODY);
    }

    public static int ink(Kind kind, double d) {
        int n = switch (kind.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> -2171170;
            case 1 -> -5592406;
            case 2 -> -6513508;
            case 3 -> -3618616;
        };
        return ColorUtil.mix(n, -657931, d);
    }

    public static int rule(double d, boolean bl) {
        return bl ? -657931 : ColorUtil.alpha(-3092272, d * 0.65);
    }

    public static float labelScale(Kind kind) {
        return switch (kind.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> 1.2f;
            case 1 -> 1.12f;
            case 2, 3 -> 1.05f;
        };
    }

    public static double proximity(double d, double d2) {
        double d3 = Math.clamp(1.0 - d / d2, 0.0, 1.0);
        return d3 * d3 * (3.0 - 2.0 * d3);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void rule(DrawContext drawContext, float f, int n, float f2, int n2) {
        if (f2 <= 0.0f || n2 >>> 24 == 0) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, (float)n);
            drawContext.getMatrices().scale(f2 / 2.0f, 1.0f);
            drawContext.fill(-1, 0, 1, 1, n2);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public void entrance(MenuEntrance.Pose pose) {
        this.B = pose;
    }

    public void droplet(boolean bl, double d) {
        this.x = bl;
        this.Q = d;
    }

    public double labelDistance(double d, double d2) {
        Label label = this.u();
        double d3 = Math.max(0.0, Math.max((double)label.left - d, d - (double)(label.left + label.width)));
        double d4 = Math.max(0.0, Math.max((double)label.top - d2, d2 - (double)(label.top + 11.0f * label.scale)));
        return Math.hypot(d3, d4);
    }

    public double opacity() {
        return this.B.alpha();
    }

    public double highlight() {
        return this.G;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void drawIcon(DrawContext drawContext, int n, int n2, float f) {
        if (this.selectedDesign) { drawSelectedDesign(drawContext, n, n2); return; }
        if (this.B.alpha() <= 0.0) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            float f2 = (float)this.getX() + (float)this.getWidth() / 2.0f;
            float f3 = (float)this.getY() + (float)this.getHeight() / 2.0f;
            drawContext.getMatrices().translate((float)((double)f2 + this.B.x()), (float)((double)f3 + this.B.y()));
            drawContext.getMatrices().rotate((float)this.B.rotation());
            drawContext.getMatrices().scale((float)this.B.scaleX(), (float)this.B.scaleY());
            drawContext.getMatrices().translate(-f2, -f3);
            this.U(drawContext, n, n2);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void U(DrawContext drawContext, int n, int n2) {
        boolean bl;
        double d;
        boolean bl2 = MenuServices.preferences().motion;
        boolean bl3 = MinecraftClient.getInstance().getNavigationType().isKeyboard();
        boolean bl4 = this.active && this.isFocused() && bl3;
        double d2 = this.active && this.isHovered() && !bl3 ? 1.0 : 0.0;
        double d3 = d = bl2 ? this.H.to(d2, 140) : d2;
        if (bl4) {
            d = 1.0;
        }
        this.G = d;
        if (this.content != null) {
            this.content.accept(drawContext);
            return;
        }
        int n3 = this.getX();
        int n4 = this.getY();
        int n5 = this.getWidth();
        int n6 = this.getHeight();
        double d4 = this.B.alpha();
        Label label = this.u();
        String string = label.text;
        float f = label.scale;
        float f2 = label.width;
        float f3 = label.left;
        float f4 = label.top;
        boolean bl5 = this.active && n >= 0 && n2 >= 0 && !bl3;
        float f5 = f3 + f2 / 2.0f;
        float f6 = (float)n4 + (float)n6 / 2.0f;
        this.k(bl5 && bl2, n, n2, f3, f4, f2, 11.0f * f, f5, f6);
        this.t(bl5, bl2, n, n2, f3, f4, f2, 11.0f * f);
        f3 += this.f;
        f4 += this.j;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f3, f4);
            drawContext.getMatrices().scale(f, f);
            bl = UiGoo.draw(drawContext, string, LABEL, (this.y - f3) / f, (this.h - f4) / f, this.Y, this.W, bl4 ? 1.0 : 0.0, Theme.accent, d4, bl2 ? (float)((double)System.nanoTime() / 1.0E9 % 3600.0) : 0.0f);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        if (!bl) {
            MainMenuButton.y(drawContext, string, f3, f4, f, bl4 ? 1.0 : 0.0, bl5 ? (float)n : Float.NaN, bl5 ? (float)n2 : Float.NaN, d4);
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f3, f4);
            drawContext.getMatrices().scale(f, f);
            FontManager.drawOutlined(drawContext, string, 0, 0, ColorUtil.fade(MainMenuButton.ink(this.X, d), d4), ColorUtil.fade(-16777216, d4), 0.55f, LABEL);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        if (d > 0.0) {
            MainMenuButton.rule(drawContext, (float)n3 + (float)n5 / 2.0f + this.f, (int)Math.min(f4 + 10.2f * f, (float)(n4 + n6 - 1)), (float)((double)f2 * d), ColorUtil.fade(MainMenuButton.rule(d, bl4), d4));
        }
    }

    private Label u() {
        int n = this.getX();
        int n2 = this.getY();
        int n3 = this.getWidth();
        int n4 = this.getHeight();
        float f = Math.min(MainMenuButton.labelScale(this.X), (float)(n4 - 4) / 9.0f) * 1.375f;
        String string = FontManager.ellipsis(this.getMessage().getString(), (int)((float)(n3 - 40) / f), LABEL);
        float f2 = (float)FontManager.width(string, LABEL) * f;
        return new Label(string, f, (float)n + ((float)n3 - f2) / 2.0f, (float)n2 + (float)n4 / 2.0f - 4.6f * f, f2);
    }

    private void t(boolean bl, boolean bl2, int n, int n2, float f, float f2, float f3, float f4) {
        double d;
        double d2;
        double d3;
        double d4 = 0.0;
        double d5 = 0.0;
        if (bl) {
            double d6 = Math.max(0.0f, Math.max(f - (float)n, (float)n - (f + f3)));
            d3 = Math.max(0.0f, Math.max(f2 - (float)n2, (float)n2 - (f2 + f4)));
            d4 = MainMenuButton.proximity(Math.hypot(d6, d3), 56.0);
            d2 = 4.6f * f4 / 11.0f;
            if (this.x) {
                d5 = Math.clamp((this.Q - 3.0) / d2, 0.0, d4);
            }
        }
        long l = System.nanoTime();
        d3 = this.t == 0L ? Double.POSITIVE_INFINITY : (double)(l - this.t) / 1000000.0;
        this.t = l;
        if (bl && this.Y < 0.01) {
            this.y = n;
            this.h = n2;
        }
        d2 = bl2 ? 1.0 - Math.exp(-d3 / 45.0) : 1.0;
        double d7 = d = bl2 ? 1.0 - Math.exp(-d3 / 110.0) : 1.0;
        if (bl) {
            this.y += (float)((double)((float)n - this.y) * d2);
            this.h += (float)((double)((float)n2 - this.h) * d2);
        }
        this.Y += (d4 - this.Y) * d;
        this.W += (d5 - this.W) * d;
        if (this.Y < 0.002 && d4 == 0.0) {
            this.Y = 0.0;
        }
        if (this.W < 0.002 && d5 == 0.0) {
            this.W = 0.0;
        }
    }

    private void k(boolean bl, int n, int n2, float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = 0.0f;
        float f8 = 0.0f;
        if (bl) {
            double d = Math.max(0.0f, Math.max(f - (float)n, (float)n - (f + f3)));
            double d2 = Math.max(0.0f, Math.max(f2 - (float)n2, (float)n2 - (f2 + f4)));
            double d3 = MainMenuButton.proximity(Math.hypot(d, d2), 56.0);
            double d4 = (float)n - f5;
            double d5 = (float)n2 - f6;
            double d6 = Math.hypot(d4, d5);
            if (d3 > 0.0 && d6 > 0.001) {
                double d7 = 3.0 * d3 * Math.min(1.0, d6 / 24.0);
                f7 = (float)(d4 / d6 * d7);
                f8 = (float)(d5 / d6 * d7 * 0.6);
            }
        }
        long l = System.nanoTime();
        float f9 = this.c == 0L ? 1.0f : (float)(1.0 - Math.exp((double)(-(l - this.c)) / 1000000.0 / 90.0));
        this.c = l;
        this.f += (f7 - this.f) * f9;
        this.j += (f8 - this.j) * f9;
        if (Math.abs(this.f) < 0.01f && Math.abs(this.j) < 0.01f && f7 == 0.0f && f8 == 0.0f) {
            this.j = 0.0f;
            this.f = 0.0f;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void y(DrawContext drawContext, String string, float f, float f2, float f3, double d, float f4, float f5, double d2) {
        if (d <= 0.0 && Float.isNaN(f4)) {
            return;
        }
        int n = Theme.accent | 0xFF000000;
        float f6 = f2 + 4.6f * f3;
        float f7 = 0.0f;
        int n2 = 0;
        while (n2 < string.length()) {
            int n3 = string.codePointAt(n2);
            String string2 = string.substring(n2, n2 + Character.charCount(n3));
            n2 += string2.length();
            float f8 = FontManager.exactWidth(string2, LABEL);
            double d3 = Float.isNaN(f4) ? 0.0 : MainMenuButton.proximity(Math.hypot(f4 - (f + (f7 + f8 / 2.0f) * f3), f5 - f6), 56.0);
            double d4 = Math.max(d * 0.8, d3) * d2;
            if (d4 > 0.01 && !string2.isBlank()) {
                drawContext.getMatrices().pushMatrix();
                try {
                    drawContext.getMatrices().translate(f + f7 * f3, f2);
                    drawContext.getMatrices().scale(f3, f3);
                    FontManager.drawGlow(drawContext, string2, 0, 0, ColorUtil.alpha(n, d4), 2.6f, LABEL);
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
            f7 += f8;
        }
    }

    public static enum Kind {

        PRIMARY,
        SECONDARY,
        QUIET,
        SESSION;

    }

    private record Label(String text, float scale, float left, float top, float width) {
    }
}

