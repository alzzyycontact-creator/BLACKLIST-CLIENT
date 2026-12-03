/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.StyleSpriteSource
 *  net.minecraft.text.StyleSpriteSource$Font
 *  net.minecraft.text.Text
 *  net.minecraft.text.Style
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.font.TextRenderer
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.text.StringVisitable
 */
package com.blacklist.render;

import com.blacklist.gui.UiServices;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.TextLayoutCache;
import com.blacklist.render.UiFont;
import com.blacklist.render.UiOpacity;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.StringVisitable;

public final class FontManager {
    private static int q;
    private static final TextLayoutCache j;
    private static final Style[] v;
    private static final Style T;
    private static int Q;

    public static int layoutGeneration() {
        return q;
    }

    public static void invalidateLayout() {
        j.context(null, -1);
        ++q;
    }

    public static int uiWidth(String string, Role role) {
        if (FontManager.I()) {
            return FontManager.width(string, role.clickFace);
        }
        return (int)Math.ceil((float)FontManager.uiWidth(string, role.weight) * role.scale);
    }

    public static String uiEllipsis(String string, int n, Role role) {
        if (FontManager.I()) {
            return FontManager.ellipsis(string, n, role.clickFace);
        }
        return FontManager.uiEllipsis(string, Math.max(0, (int)Math.floor((float)n / role.scale)), role.weight);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void uiDraw(DrawContext drawContext, String string, int n, int n2, int n3, Role role) {
        if (FontManager.I()) {
            FontManager.draw(drawContext, string, n, n2, n3, role.clickFace);
            return;
        }
        if (role.scale == 1.0f) {
            FontManager.uiDraw(drawContext, string, n, n2, n3, role.weight);
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)n, (float)n2);
            drawContext.getMatrices().scale(role.scale, role.scale);
            FontManager.uiDraw(drawContext, string, 0, 0, n3, role.weight);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public static Text worldText(String string) {
        return Text.literal((String)string).setStyle(T);
    }

    public static ClickScope clickScope() {
        ++Q;
        return () -> --Q;
    }

    private static boolean I() {
        if (Q > 0) {
            return true;
        }
        return UiServices.clickTypography();
    }

    private static Weight P(Weight weight) {
        if (!FontManager.I()) {
            return weight;
        }
        return switch (weight.ordinal()) {
            case 0 -> Weight.CLICK_MEDIUM;
            case 1 -> Weight.CLICK_SEMIBOLD;
            case 2 -> Weight.CLICK_SEMIBOLD;
            default -> weight;
        };
    }

    public static int uiWidth(String string) {
        return FontManager.uiWidth(string, Weight.REGULAR);
    }

    public static int uiWidth(String string, Weight weight) {
        return FontManager.width(string, FontManager.P(weight));
    }

    public static void uiDraw(DrawContext drawContext, String string, int n, int n2, int n3) {
        FontManager.uiDraw(drawContext, string, n, n2, n3, Weight.REGULAR);
    }

    public static void uiDraw(DrawContext drawContext, String string, int n, int n2, int n3, Weight weight) {
        FontManager.draw(drawContext, string, n, n2, n3, FontManager.P(weight));
    }

    public static String uiEllipsis(String string, int n) {
        return FontManager.uiEllipsis(string, n, Weight.REGULAR);
    }

    public static String uiEllipsis(String string, int n, Weight weight) {
        return FontManager.ellipsis(string, n, FontManager.P(weight));
    }

    public static Text text(String string, Weight weight) {
        return Text.literal((String)string).setStyle(v[weight.ordinal()]);
    }

    public static int width(String string) {
        return FontManager.width(string, Weight.REGULAR);
    }

    public static int width(String string, Weight weight) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        j.context(textRenderer, UiServices.resourceGeneration());
        return j.width(string, weight.ordinal(), () -> UiFont.covers(weight, string) ? UiFont.width(string, weight) : textRenderer.getWidth((StringVisitable)FontManager.text(string, weight)));
    }

    public static void draw(DrawContext drawContext, String string, int n, int n2, int n3) {
        FontManager.draw(drawContext, string, n, n2, n3, Weight.REGULAR);
    }

    public static void draw(DrawContext drawContext, String string, int n, int n2, int n3, Weight weight) {
        if ((n3 = UiOpacity.color(n3)) >>> 24 < 4) {
            return;
        }
        if (UiFont.draw(drawContext, string, n, n2, n3, weight)) {
            return;
        }
        drawContext.drawText(MinecraftClient.getInstance().textRenderer, FontManager.text(string, weight), n, n2, n3, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void drawOutlined(DrawContext drawContext, String string, int n, int n2, int n3, int n4, float f, Weight weight) {
        n3 = UiOpacity.color(n3);
        n4 = UiOpacity.color(n4);
        if (n3 >>> 24 < 4) {
            return;
        }
        if (UiFont.draw(drawContext, string, n, n2, n3, weight, n4, f)) {
            return;
        }
        if (n4 >>> 24 >= 4 && f > 0.0f) {
            for (int i = 0; i < 8; ++i) {
                double d = (double)i * Math.PI / 4.0;
                drawContext.getMatrices().pushMatrix();
                try {
                    drawContext.getMatrices().translate((float)(Math.cos(d) * (double)f), (float)(Math.sin(d) * (double)f));
                    drawContext.drawText(MinecraftClient.getInstance().textRenderer, FontManager.text(string, weight), n, n2, n4, false);
                    continue;
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
        }
        drawContext.drawText(MinecraftClient.getInstance().textRenderer, FontManager.text(string, weight), n, n2, n3, false);
    }

    public static void drawGlow(DrawContext drawContext, String string, int n, int n2, int n3, float f, Weight weight) {
        if ((n3 = UiOpacity.color(n3)) >>> 24 < 2) {
            return;
        }
        UiFont.drawGlow(drawContext, string, n, n2, n3, weight, f);
    }

    public static float exactWidth(String string, Weight weight) {
        if (UiFont.covers(weight, string)) {
            return UiFont.advanceWidth(string, weight);
        }
        return MinecraftClient.getInstance().textRenderer.getTextHandler().getWidth((StringVisitable)FontManager.text(string, weight));
    }

    public static void centered(DrawContext drawContext, String string, int n, int n2, int n3) {
        FontManager.draw(drawContext, string, n - FontManager.width(string) / 2, n2, n3);
    }

    public static String ellipsis(String string, int n) {
        return FontManager.ellipsis(string, n, Weight.REGULAR);
    }

    public static String ellipsis(String string, int n, Weight weight) {
        j.context(MinecraftClient.getInstance().textRenderer, UiServices.resourceGeneration());
        return j.ellipsis(string, weight.ordinal(), n, () -> {
            if (FontManager.width(string, weight) <= n) {
                return string;
            }
            int n2 = string.length();
            while (n2 > 0 && FontManager.width(string.substring(0, n2) + "\u2026", weight) > n) {
                n2 = string.offsetByCodePoints(n2, -1);
            }
            return n2 == 0 ? "" : string.substring(0, n2) + "\u2026";
        });
    }

    static {
        j = new TextLayoutCache();
        v = (Style[])Arrays.stream(Weight.values()).map(weight -> weight == Weight.MINECRAFT ? Style.EMPTY : Style.EMPTY.withFont((StyleSpriteSource)new StyleSpriteSource.Font(Identifier.of((String)"blacklist-client", (String)weight.name().toLowerCase(Locale.ROOT))))).toArray(Style[]::new);
        BlacklistLog.info("Font", "Inter UI/HUD and ClickUI faces registered at native pixel sizes per role; ClickUI text is rasterized at the on-screen pixel size, other text by Minecraft", new Object[0]);
        T = Style.EMPTY.withFont((StyleSpriteSource)new StyleSpriteSource.Font(Identifier.of((String)"blacklist-client", (String)"world_semibold")));
    }

    public static enum Role {

        BRAND(Weight.SEMIBOLD, 1.2f, Weight.CLICK_BRAND),
        TITLE(Weight.SEMIBOLD, 1.15f, Weight.CLICK_TITLE),
        MODULE(Weight.MEDIUM, 1.0f, Weight.CLICK_MODULE),
        BODY(Weight.REGULAR, 1.0f, Weight.CLICK_BODY),
        NAVIGATION(Weight.MEDIUM, 0.9f, Weight.CLICK_NAVIGATION),
        SECTION(Weight.MEDIUM, 0.9f, Weight.CLICK_SECTION),
        HELP(Weight.REGULAR, 0.85f, Weight.CLICK_HELP),
        EYEBROW(Weight.SEMIBOLD, 0.8f, Weight.CLICK_EYEBROW);
        public final Weight weight;
        public final float scale;
        final Weight clickFace;

        private Role(Weight weight, float f, Weight weight2) {
            this.weight = weight;
            this.scale = f;
            this.clickFace = weight2;
        }

        public int height() {
            return (int)Math.ceil(9.0f * this.scale);
        }

    }

    public static enum Weight {

        REGULAR,
        MEDIUM,
        SEMIBOLD,
        CLOCK,
        HUD,
        HUD_SF_PRO,
        CLICK_REGULAR,
        CLICK_MEDIUM,
        CLICK_SEMIBOLD,
        CLICK_BRAND,
        CLICK_TITLE,
        CLICK_MODULE,
        CLICK_BODY,
        CLICK_NAVIGATION,
        CLICK_SECTION,
        CLICK_HELP,
        CLICK_EYEBROW,
        MINECRAFT;

    }

    public static interface ClickScope
    extends AutoCloseable {
        @Override
        public void close();
    }
}

