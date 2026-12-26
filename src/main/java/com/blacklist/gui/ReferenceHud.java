/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.PlayerSkinDrawer
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.gui;

import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.SpeedCurve;
import com.blacklist.gui.SpeedHistory;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.entity.player.SkinTextures;

public final class ReferenceHud {
    public static final int ROW_HEIGHT = 17;
    public static final int SPEED_WIDTH = 172;
    public static final int SPEED_HEIGHT = 72;
    public static final int WATERMARK_HEIGHT = 42;
    public static final int WATERMARK_GAP = 6;
    public static final int WATERMARK_BODY = 30;
    private static final int H = 11;
    private static final int U = 12;
    private static final int V = 14;
    private static final int J = 16;
    private static final int F = 11;
    private static final int o = 8;
    public static final int CARD_BODY = -603321844;
    public static final int DOCK_ROW = 22;
    private static final String t = "XYZ";
    private static final double f = 22.0;
    private static final double g = 4.0;
    private static final double A = 6.0;
    public static final double WASH = 0.09;
    public static final double EDGE = 0.12;
    public static final int SPEED_HEADER = 30;
    public static final int GRAPH_LEFT = 12;
    public static final int GRAPH_RIGHT = 160;
    public static final int GRAPH_TOP = 38;
    public static final int GRAPH_BOTTOM = 63;
    public static final double GRAPH_MIN_TOP = 6.0;
    private static double i = 6.0;
    private static long W;

    private ReferenceHud() {
    }

    public static int rowWidth(int n) {
        return n + 12;
    }

    public static int moduleBackground() {
        return -267645934;
    }

    public static int railColor() {
        return Theme.accent;
    }

    public static void moduleRow(DrawContext drawContext, String string, int n, int n2, int n3, boolean bl) {
        int n4 = ReferenceHud.rowWidth(n);
        int n5 = n2 - n4;
        GlassUi.hudBlurBehind(drawContext, n5, n3, n4, 17.0f, 0.0f);
        Render2D.rect(drawContext, n5, n3, n4, 17, ReferenceHud.moduleBackground());
        ReferenceHud.rowGlow(drawContext, n5, n3, n4, 17, bl);
        ReferenceHud.lightSweep(drawContext, n5, n3, n4, 17, 0);
        Render2D.gradient(drawContext, bl ? n2 - 2 : n5, n3, 2, 17, Theme.accent, ColorUtil.mix(Theme.accent, -1, 0.45));
        BlacklistHud.text(drawContext, string, n5 + (bl ? 5 : 7), HudText.centered(n3, 17.0, 13.0), Theme.accent);
    }

    private static List<WatermarkPart> m(String string, String string2, String string3, String string4) {
        HudModule hudModule = HudModule.getInstance();
        ArrayList<WatermarkPart> arrayList = new ArrayList<WatermarkPart>();
        if (hudModule == null || ((Boolean)hudModule.watermarkUser.getValue()).booleanValue()) {
            arrayList.add(new WatermarkPart(string, Kind.USER));
        }
        if (hudModule == null || ((Boolean)hudModule.watermarkServer.getValue()).booleanValue()) {
            arrayList.add(new WatermarkPart(string2, Kind.SERVER));
        }
        if (hudModule == null || ((Boolean)hudModule.watermarkFps.getValue()).booleanValue()) {
            arrayList.add(new WatermarkPart(string3, Kind.FPS));
        }
        if (!string4.isEmpty() && (hudModule == null || ((Boolean)hudModule.watermarkTime.getValue()).booleanValue())) {
            arrayList.add(new WatermarkPart(string4, Kind.TIME));
        }
        return arrayList;
    }

    public static int watermarkTotalWidth(int ... nArray) {
        if (nArray.length == 0) {
            return 42;
        }
        return 72 + Arrays.stream(nArray).sum() + (nArray.length - 1) * 14;
    }

    public static int watermarkWidth(String string, String string2, String string3, String string4) {
        if (NovaHud.active()) return NovaHud.watermarkWidth(string, string2, string3, string4);
        if (WyvernHud.active()) return WyvernHud.watermarkWidth(string, string2, string3, string4);
        return ReferenceHud.watermarkTotalWidth(ReferenceHud.m(string, string2, string3, string4).stream().mapToInt(WatermarkPart::width).toArray());
    }

    public static int watermarkHeight(double d) {
        if (NovaHud.active()) return NovaHud.watermarkHeight(d);
        if (WyvernHud.active()) return WyvernHud.watermarkHeight(d);
        return 42 + (int)Math.round(22.0 * Math.clamp(d, 0.0, 1.0));
    }

    public static int dockRowWidth(String string) {
        return 24 + BlacklistHud.textWidth("XYZ " + string, 13.0);
    }

    public static int dockedWidth(int n, String string, double d) {
        int n2 = 48 + ReferenceHud.dockRowWidth(string);
        return n + (int)Math.round((double)Math.max(0, n2 - n) * Math.clamp(d, 0.0, 1.0));
    }

    public static HudPlacement.Bounds dockRow(int n, int n2, int n3, boolean bl, String string) {
        return ReferenceHud.dockRow(n, n2, n3, bl, ReferenceHud.dockRowWidth(string));
    }

    public static HudPlacement.Bounds dockRow(int n, int n2, int n3, boolean bl, int n4) {
        int n5 = bl ? n : n + 42 + 6;
        int n6 = n3 - 42 - 6;
        int n7 = Math.min(n6, n4);
        return new HudPlacement.Bounds(bl ? n5 + n6 - n7 : n5, n2 + 6 + 30, n7, 22);
    }

    public static boolean[] stepCorners(int n, int n2, boolean bl) {
        boolean bl2 = n > n2;
        boolean bl3 = n2 > n;
        boolean bl4 = n <= 0;
        boolean[] blArray = new boolean[8];
        blArray[0] = false;
        blArray[1] = false;
        boolean bl5 = bl ? !bl2 : (blArray[2] = true);
        blArray[3] = bl ? true : !bl2;
        blArray[4] = !bl4 && (!bl || !bl3);
        blArray[5] = !bl4 && (bl || !bl3);
        blArray[6] = false;
        blArray[7] = false;
        return blArray;
    }

    private static void s(DrawContext drawContext, int n, float f, int n2, float f2, int n3, int n4, int n5, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (n2 <= 0 || f2 <= 0.0f) {
            return;
        }
        GlassUi.hudBlurBehind(drawContext, n, f, n2, f2, bl ? 0.0f : (float)n5, bl2 ? 0.0f : (float)n5, bl4 ? 0.0f : (float)n5, bl3 ? 0.0f : (float)n5, 1.0);
        float f3 = drawContext.getMatrices().m00();
        float f4 = drawContext.getMatrices().m20();
        int n6 = (int)Math.floor(f4 + f3 * (float)n);
        int n7 = (int)Math.ceil(f4 + f3 * (float)(n + n2));
        int n8 = Math.round(f4 + f3 * ((float)n + (float)n2 / 2.0f));
        ReferenceHud.c(drawContext, n6, n8, n3, n4, n, f, n2, f2, n5, bl, bl3);
        ReferenceHud.c(drawContext, n8, n7, n3, n4, n, f, n2, f2, n5, bl2, bl4);
    }

    public static float onScreenUnit(float f, float f2, float f3) {
        return f2 <= 0.0f ? f : ((float)Math.round(f3 + f2 * f) - f3) / f2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void c(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, float f, int n6, float f2, int n7, boolean bl, boolean bl2) {
        if (n2 <= n || n4 <= n3) {
            return;
        }
        int n8 = bl ? n7 : 0;
        int n9 = bl2 ? n7 : 0;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().identity();
            drawContext.enableScissor(n, n3, n2, n4);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        try {
            Render2D.rounded(drawContext, n5, f - (float)n8, n6, f2 + (float)n8 + (float)n9, n7, ReferenceHud.moduleBackground());
            HudModule hudModule = HudModule.getInstance();
            if (hudModule == null || hudModule.panelGlow()) {
                int n10 = ColorUtil.mix(Theme.accent, Theme.secondary, 0.5);
                RoundedUi.horizontalGradient(drawContext, n5, f - (float)n8, n6, f2 + (float)n8 + (float)n9, n7, ColorUtil.alpha(Theme.accent, 0.09 * Theme.accentPresence()), ColorUtil.alpha(n10, 0.0));
            }
        }
        finally {
            drawContext.disableScissor();
        }
    }

    public static void watermark(DrawContext drawContext, int n, int n2, int n3, String string, String string2, String string3, String string4) {
        ReferenceHud.watermark(drawContext, n, n2, n3, string, string2, string3, string4, "", 0.0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void watermark(DrawContext drawContext, int n, int n2, int n3, String string, String string2, String string3, String string4, String string5, double d) {
        if (NovaHud.active()) {
            NovaHud.watermark(drawContext, n, n2, n3, string, string2, string3, string4, string5, d);
            return;
        }
        if (WyvernHud.active()) {
            WyvernHud.watermark(drawContext, n, n2, n3, string, string2, string3, string4, string5, d);
            return;
        }
        int n4;
        boolean bl;
        HudModule hudModule = HudModule.getInstance();
        boolean bl2 = hudModule != null && hudModule.watermarkLogo.is("Right");
        d = Math.clamp(d, 0.0, 1.0);
        double d2 = (double)System.nanoTime() / 1.0E9;
        int n5 = ReferenceHud.watermarkHeight(d);
        int n6 = bl2 ? n + n3 - 42 : n;
        GlassUi.hudBlurBehind(drawContext, n6, n2, 42.0f, n5, 11.0f);
        Render2D.rounded(drawContext, n6, n2, 42.0f, n5, 11.0f, ReferenceHud.moduleBackground());
        ReferenceHud.panelGlow(drawContext, n6, n2, 42.0f, n5, 11.0f);
        ReferenceHud.lightSweep(drawContext, n6, n2, 42, n5, 11);
        int n7 = n2 + (n5 - 32) / 2;
        if (!HudText.icon(drawContext, "logo", n6 + 5, n7, 32.0, -1)) {
            Render2D.texture(drawContext, Identifier.of((String)"blacklist-client", (String)"textures/gui/logo.png"), n6 + 5, n7, 32, 32, 64, 64);
        }
        List<WatermarkPart> list = ReferenceHud.m(string, string2, string3, string4);
        boolean bl3 = bl = d > 0.01 && !string5.isEmpty();
        if (list.isEmpty() && !bl) {
            return;
        }
        int n8 = bl2 ? n : n + 42 + 6;
        int n9 = n3 - 42 - 6;
        int n10 = n2 + 6;
        int n11 = n5 - 12;
        int n12 = n8 + n9;
        int n13 = n8;
        if (!bl) {
            GlassUi.hudBlurBehind(drawContext, n8, n10, n9, n11, 8.0f);
            Render2D.rounded(drawContext, n8, n10, n9, n11, 8.0f, ReferenceHud.moduleBackground());
            ReferenceHud.panelGlow(drawContext, n8, n10, n9, n11, 8.0f);
            ReferenceHud.lightSweep(drawContext, n8, n10, n9, n11, 8);
        } else {
            n4 = list.isEmpty() ? 0 : Math.min(n9, ReferenceHud.watermarkWidth(string, string2, string3, string4) - 42 - 6);
            int n14 = Math.min(n9, ReferenceHud.dockRowWidth(string5));
            int n15 = n10 + 30;
            int n16 = n11 - 30;
            n13 = bl2 ? n12 - n4 : n8;
            int n17 = bl2 ? n12 - n14 : n8;
            boolean[] blArray = ReferenceHud.stepCorners(n4, n14, bl2);
            float f = drawContext.getMatrices().m11();
            float f2 = drawContext.getMatrices().m21();
            float f3 = ReferenceHud.onScreenUnit(n15, f, f2);
            int n18 = Math.round(f2 + f * f3);
            int n19 = n10 + n11;
            ReferenceHud.s(drawContext, n13, n10, n4, f3 - (float)n10, (int)Math.floor(f2 + f * (float)n10), n18, 8, blArray[0], blArray[1], blArray[2], blArray[3]);
            ReferenceHud.s(drawContext, n17, f3, n14, (float)n19 - f3, n18, (int)Math.ceil(f2 + f * (float)n19), 8, blArray[4], blArray[5], blArray[6], blArray[7]);
            if (n4 > 0) {
                ReferenceHud.lightSweep(drawContext, n13, n10, n4, 30, 8);
            }
            ReferenceHud.lightSweep(drawContext, n17, n15, n14, n16, 8);
            int n20 = Math.min(n4, n14);
            if (n20 > 24) {
                RoundedUi.round(drawContext, (bl2 ? n12 - n20 : n8) + 12, f3, n20 - 24, 1.0f, 0.5f, ColorUtil.fade(675036230, d));
            }
            drawContext.enableScissor(n17, n15, n17 + n14, n15 + n16);
            try {
                double d3 = HudText.centered(n15, 22.0, 13.0);
                BlacklistHud.text(drawContext, t, n17 + 12, d3, 13.0, ColorUtil.fade(Theme.accent, d));
                BlacklistHud.text(drawContext, " " + string5, n17 + 12 + BlacklistHud.textWidth(t, 13.0), d3, 13.0, ColorUtil.fade(-1, d));
            }
            finally {
                drawContext.disableScissor();
            }
        }
        n4 = n13 + 12;
        double d4 = HudText.lowercaseCentered(n10, 30.0, 13.0);
        for (WatermarkPart watermarkPart : list) {
            int n21 = n4;
            switch (watermarkPart.kind().ordinal()) {
                case 0: {
                    if (MinecraftClient.getInstance().player != null) {
                        PlayerSkinDrawer.draw((DrawContext)drawContext, (SkinTextures)MinecraftClient.getInstance().player.getSkin(), (int)n4, (int)(n10 + 7), (int)16);
                    }
                    n4 += 22;
                    break;
                }
                case 2: {
                    ReferenceHud.Q(drawContext, n4, n10 + 8, d2);
                    n4 += 17;
                    break;
                }
            }
            if (watermarkPart.kind() == Kind.TIME) {
                ReferenceHud.v(drawContext, watermarkPart.label(), n4, d4, d2);
            } else {
                BlacklistHud.text(drawContext, watermarkPart.label(), n4, d4, 13.0, -1);
            }
            n4 = n21 + watermarkPart.width() + 14;
        }
    }

    private static void Q(DrawContext drawContext, int n, int n2, double d) {
        double[] dArray = new double[]{5.2, 7.1, 4.3};
        double[] dArray2 = new double[]{0.0, 1.7, 3.1};
        for (int i = 0; i < 3; ++i) {
            int n3 = 4 + (int)Math.round(10.0 * (0.5 + 0.5 * Math.sin(d * dArray[i] + dArray2[i])));
            RoundedUi.round(drawContext, n + i * 4, n2 + 14 - n3, 3.0f, n3, 1.0f, Theme.accent);
        }
    }

    private static void v(DrawContext drawContext, String string, int n, double d, double d2) {
        int n2 = string.indexOf(58);
        if (n2 < 0) {
            BlacklistHud.text(drawContext, string, n, d, 13.0, -1);
            return;
        }
        String string2 = string.substring(0, n2 + 1);
        double d3 = 0.55 + 0.45 * Math.cos(d2 * Math.PI * 2.0);
        BlacklistHud.text(drawContext, string.substring(0, n2), n, d, 13.0, -1);
        BlacklistHud.text(drawContext, ":", n + BlacklistHud.textWidth(string.substring(0, n2), 13.0), d, 13.0, ColorUtil.fade(-1, d3));
        BlacklistHud.text(drawContext, string.substring(n2 + 1), n + BlacklistHud.textWidth(string2, 13.0), d, 13.0, -1);
    }

    public static void lightSweep(DrawContext drawContext, int n, int n2, int n3, int n4, int n5) {
        ReferenceHud.lightSweep(drawContext, n, n2, n3, n4, n5, 1.0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void lightSweep(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, double d) {
        HudModule hudModule = HudModule.getInstance();
        if (hudModule != null && !hudModule.lightSweep() || d <= 0.01) {
            return;
        }
        double d2 = (double)System.nanoTime() / 1.0E9 % 6.0 / 4.0;
        float f = drawContext.getMatrices().m00();
        if (d2 >= 1.0 || f <= 0.0f) {
            return;
        }
        double d3 = -22.0 + d2 * ((double)drawContext.getScaledWindowWidth() + 44.0);
        double d4 = (d3 - (double)drawContext.getMatrices().m20()) / (double)f;
        double d5 = 11.0 / (double)f;
        int n6 = n + n5;
        int n7 = n + n3 - n5;
        if (d4 + d5 <= (double)n6 || d4 - d5 >= (double)n7) {
            return;
        }
        int n8 = (int)Math.round(d4 - d5);
        int n9 = Math.max(1, (int)Math.round(d5));
        int n10 = ColorUtil.fade(0xEFFFFFF, d);
        drawContext.enableScissor(n6, n2, n7, n2 + n4);
        try {
            RoundedUi.horizontalGradient(drawContext, n8, n2, n9, n4, 0.0f, n10 & 0xFFFFFF, n10);
            RoundedUi.horizontalGradient(drawContext, n8 + n9, n2, n9, n4, 0.0f, n10, n10 & 0xFFFFFF);
        }
        finally {
            drawContext.disableScissor();
        }
    }

    public static void panelGlow(DrawContext drawContext, float f, float f2, float f3, float f4, float f5) {
        HudModule hudModule = HudModule.getInstance();
        if (hudModule != null && !hudModule.panelGlow() || f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        double d = Theme.accentPresence();
        int n = Theme.accent;
        int n2 = ColorUtil.mix(Theme.accent, Theme.secondary, 0.5);
        RoundedUi.horizontalGradient(drawContext, f, f2, f3, f4, f5, ColorUtil.alpha(n, 0.09 * d), ColorUtil.alpha(n2, 0.0));
        int n3 = ColorUtil.alpha(n, 0.12 * d);
        RoundedUi.rim(drawContext, f, f2, f3, f4, f5, n3, n3);
    }

    public static void rowGlow(DrawContext drawContext, int n, int n2, int n3, int n4, boolean bl) {
        HudModule hudModule = HudModule.getInstance();
        if (hudModule != null && !hudModule.panelGlow() || n3 <= 0 || n4 <= 0) {
            return;
        }
        int n5 = ColorUtil.alpha(Theme.accent, 0.09 * Theme.accentPresence());
        int n6 = n5 & 0xFFFFFF;
        RoundedUi.horizontalGradient(drawContext, n, n2, n3, n4, 0.0f, bl ? n6 : n5, bl ? n5 : n6);
    }

    public static int infoWidth(String string) {
        return 12 + BlacklistHud.textWidth("XYZ " + string, 15.0);
    }

    public static void info(DrawContext drawContext, int n, int n2, int n3, String string) {
        if (NovaHud.active()) { NovaHud.info(drawContext, n, n2, n3, string); return; }
        if (WyvernHud.active()) { WyvernHud.info(drawContext, n, n2, n3, string); return; }
        GlassUi.hudBlurBehind(drawContext, n, n2, n3, 27.0f, 8.0f);
        Render2D.rounded(drawContext, n, n2, n3, 27.0f, 8.0f, ReferenceHud.moduleBackground());
        ReferenceHud.panelGlow(drawContext, n, n2, n3, 27.0f, 8.0f);
        ReferenceHud.lightSweep(drawContext, n, n2, n3, 27, 8);
        double d = HudText.centered(n2, 27.0, 15.0);
        BlacklistHud.text(drawContext, t, n + 6, d, 15.0, Theme.accent);
        BlacklistHud.text(drawContext, " " + string, n + 6 + BlacklistHud.textWidth(t, 15.0), d, 15.0, -1);
    }

    public static String speedText(double d) {
        return String.format(Locale.ROOT, "%.2f bps", d);
    }

    public static void speed(DrawContext drawContext, int n, int n2, SpeedHistory speedHistory, boolean bl) {
        int n3;
        float f;
        int n4;
        HudModule hudModule = HudModule.getInstance();
        boolean bl2 = hudModule == null || (Boolean)hudModule.speedCardBackground.getValue() != false;
        int n5 = bl2 ? -267645934 : (Integer)hudModule.speedHeader.getValue();
        int n6 = bl2 ? -603321844 : (Integer)hudModule.speedBackground.getValue();
        int n7 = hudModule == null ? -1841171 : (Integer)hudModule.speedLine.getValue();
        drawContext.enableScissor(n, n2 + 30, n + 172, n2 + 72);
        Render2D.rounded(drawContext, n, n2, 172.0f, 72.0f, 12.0f, n6);
        drawContext.disableScissor();
        drawContext.enableScissor(n, n2, n + 172, n2 + 30);
        Render2D.rounded(drawContext, n, n2, 172.0f, 72.0f, 12.0f, n5);
        drawContext.disableScissor();
        ReferenceHud.panelGlow(drawContext, n, n2, 172.0f, 72.0f, 12.0f);
        ReferenceHud.lightSweep(drawContext, n, n2, 172, 72, 12);
        if (bl2) {
            RoundedUi.round(drawContext, n + 2, n2 + 30, 168.0f, 1.0f, 0.5f, 675036230);
        }
        BlacklistHud.text(drawContext, "Speed", n + 12, HudText.centered(n2, 30.0, 13.0), 13.0, ReferenceHud.contrastText(n5));
        double d = bl ? 4.3 : speedHistory.current();
        String string = String.format(Locale.ROOT, "%.2f", d);
        String string2 = " bps";
        double d2 = HudText.centered(n2, 30.0, 13.0);
        double d3 = d2 + 1.890909147262573;
        int n8 = BlacklistHud.textWidth(string2, 10.4);
        int n9 = n + 172 - 12;
        BlacklistHud.text(drawContext, string, n9 - n8 - BlacklistHud.textWidth(string, 13.0), d2, 13.0, ReferenceHud.contrastText(n5));
        BlacklistHud.text(drawContext, string2, n9 - n8, d3, 10.4, ColorUtil.fade(ReferenceHud.contrastText(n5), 0.55));
        int n10 = bl ? 40 : Math.min(40, speedHistory.size());
        double d4 = 0.0;
        for (int i = 0; i < n10; ++i) {
            d4 = Math.max(d4, ReferenceHud.j(speedHistory, bl, i, n10));
        }
        double d5 = ReferenceHud.E(d4, bl);
        int n11 = n + 12;
        int n12 = 148;
        int n13 = n2 + 63;
        int n14 = Math.round(ReferenceHud.speedY(n2, d5 / 2.0, d5));
        for (n4 = 0; n4 < n12; n4 += 6) {
            Render2D.rect(drawContext, n11 + n4, n14, Math.min(3, n12 - n4), 1, ColorUtil.fade(n7, 0.1));
        }
        Render2D.rect(drawContext, n11, n13, n12, 1, ColorUtil.fade(n7, 0.16));
        if (n10 < 2) {
            return;
        }
        for (n4 = 0; n4 <= n12; ++n4) {
            f = ReferenceHud.speedY(n2, ReferenceHud.x(speedHistory, bl, n10, (double)n4 / (double)n12), d5);
            n3 = Math.round(f);
            if (n13 - n3 <= 0) continue;
            Render2D.gradient(drawContext, n11 + n4, n3, 1, n13 - n3, ColorUtil.fade(n7, 0.26), ColorUtil.fade(n7, 0.0));
        }
        float f2 = n11;
        f = ReferenceHud.speedY(n2, ReferenceHud.j(speedHistory, bl, 0, n10), d5);
        n3 = 0;
        while (n3 + 1 < n10) {
            double d6 = ReferenceHud.j(speedHistory, bl, Math.max(0, n3 - 1), n10);
            double d7 = ReferenceHud.j(speedHistory, bl, n3, n10);
            double d8 = ReferenceHud.j(speedHistory, bl, n3 + 1, n10);
            double d9 = ReferenceHud.j(speedHistory, bl, Math.min(n10 - 1, n3 + 2), n10);
            for (int i = 1; i <= 4; ++i) {
                double d10 = (double)i / 4.0;
                float f3 = (float)n11 + (float)(((double)n3 + d10) * (double)n12 / (double)(n10 - 1));
                float f4 = ReferenceHud.speedY(n2, SpeedCurve.sample(d6, d7, d8, d9, d10), d5);
                drawContext.getMatrices().pushMatrix();
                drawContext.getMatrices().translate(f2, f).rotate((float)Math.atan2(f4 - f, f3 - f2));
                RoundedUi.round(drawContext, 0.0f, -0.25f, (float)Math.hypot(f3 - f2, f4 - f) + 0.5f, 1.5f, 0.75f, n7);
                drawContext.getMatrices().popMatrix();
                f2 = f3;
                f = f4;
            }
            ++n3;
        }
        RoundedUi.round(drawContext, f2 - 3.5f, f - 3.5f, 7.0f, 7.0f, 3.5f, ColorUtil.fade(n7, 0.25));
        RoundedUi.round(drawContext, f2 - 2.0f, f - 2.0f, 4.0f, 4.0f, 2.0f, n7);
    }

    private static double x(SpeedHistory speedHistory, boolean bl, int n, double d) {
        double d2 = Math.clamp(d, 0.0, 1.0) * (double)(n - 1);
        int n2 = Math.min(n - 2, (int)Math.floor(d2));
        return SpeedCurve.sample(ReferenceHud.j(speedHistory, bl, Math.max(0, n2 - 1), n), ReferenceHud.j(speedHistory, bl, n2, n), ReferenceHud.j(speedHistory, bl, n2 + 1, n), ReferenceHud.j(speedHistory, bl, Math.min(n - 1, n2 + 2), n), d2 - (double)n2);
    }

    private static double E(double d, boolean bl) {
        double d2 = Math.max(6.0, d * 1.15);
        if (bl) {
            return d2;
        }
        long l = System.nanoTime();
        double d3 = W == 0L ? 1.0 : Math.clamp((double)(l - W) / 1.0E9, 0.0, 0.25);
        W = l;
        i += (d2 - i) * (1.0 - Math.exp(-6.0 * d3));
        return Math.max(i, d);
    }

    private static double j(SpeedHistory speedHistory, boolean bl, int n, int n2) {
        return bl ? (Math.sin((double)n * 0.18) + 1.0) * 2.2 : (n2 == 0 ? 0.0 : speedHistory.get(speedHistory.size() - n2 + n));
    }

    public static float speedY(int n, double d) {
        return ReferenceHud.speedY(n, d, 6.0);
    }

    public static float speedY(int n, double d, double d2) {
        return (float)(n + 63) - (float)(Math.clamp(d / Math.max(0.01, d2), 0.0, 1.0) * 25.0);
    }

    public static int contrastText(int n) {
        double d = (double)(n >> 16 & 0xFF) * 0.2126 + (double)(n >> 8 & 0xFF) * 0.7152 + (double)(n & 0xFF) * 0.0722;
        return d > 150.0 ? -15197408 : -986637;
    }

    private record WatermarkPart(String label, Kind kind) {
        int width() {
            int n = BlacklistHud.textWidth(this.label, 13.0);
            return switch (this.kind.ordinal()) {
                case 0 -> 22 + n;
                case 2 -> 17 + n;
                default -> n;
            };
        }
    }

    private static enum Kind {

        USER,
        SERVER,
        FPS,
        TIME;

    }
}

