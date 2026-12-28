package com.blacklist.gui;

import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

/**
 * Nova — a HUD style drawn from zero, independent of the Blacklist and
 * Wyvern renderers. It only borrows their data contract (element bounds and
 * the parts passed by ReferenceHud / BlacklistHudLoadout); every pixel here
 * is Nova's own: pill glass with a blurred backdrop, a soft accent aura, a
 * gradient hairline, and gradient icon tiles.
 *
 * <p>Colour follows the settings, not a fixed palette: the accent and
 * secondary come from the global colour style ({@link Theme#accent} /
 * {@link Theme#secondary}) and the panel opacity/gradient follow the ClickGUI
 * appearance preferences, so retinting in settings restyles Nova instantly.
 */
public final class NovaHud {
    private static final int PANEL_RGB = 0x0B0D14;
    private static final int HEADER_RGB = 0x161B28;
    private static final int TEXT_MAIN = 0xFFEEF1F6;
    private static final int TEXT_DIM = 0xFF9BA3B5;

    private NovaHud() { }

    public static String style() {
        HudModule hud = HudModule.getInstance();
        return hud == null ? "Blacklist" : hud.style.getValue();
    }

    public static boolean active() {
        return "Nova".equals(style());
    }

    private static int panelBg() {
        double opacity = Math.clamp(HudServices.opacity(), 0.3, 1.0);
        return ColorUtil.alpha(PANEL_RGB | 0xE6000000, opacity);
    }

    private static int headerBg() {
        double opacity = Math.clamp(HudServices.opacity(), 0.3, 1.0);
        return ColorUtil.alpha(HEADER_RGB | 0xDB000000, opacity);
    }

    /** Shared pill-glass shell: blur, body, aura, rim and the top hairline. */
    private static void shell(DrawContext ctx, int x, int y, int w, int h, int radius) {
        GlassUi.hudBlurBehind(ctx, x, y, w, h, radius);
        Render2D.rounded(ctx, x, y, w, h, radius, panelBg());
        RoundedUi.glow(ctx, x, y, w, h, radius, 7.0f, ColorUtil.alpha(Theme.accent, 0.16), 0x00000000);
        RoundedUi.rim(ctx, x, y, w, h, radius, ColorUtil.alpha(Theme.accent, 0.5), 0xFF232B3D);
        int lineW = Math.max(1, w - 24);
        if (HudServices.gradient()) {
            Render2D.gradient(ctx, x + 12, y, lineW, 2, Theme.accent, Theme.secondary);
        } else {
            Render2D.rect(ctx, x + 12, y, lineW, 2, Theme.accent);
        }
    }

    public static void panel(DrawContext ctx, int x, int y, int w, int h, String title, String icon, int header, int textSize) {
        int radius = Math.min(14, Math.max(4, h / 2));
        shell(ctx, x, y, w, h, radius);
        if (header > 0) {
            boolean compact = h - header <= 18;
            Render2D.rounded(ctx, x + 1, y + 1, Math.max(1, w - 2), Math.max(1, (compact ? h : header) - 1),
                    Math.max(3, radius - 1), headerBg());
            int size = Math.max(10, textSize + 2);
            int tileX = x + 8;
            int tileY = y + (header - size) / 2;
            if (HudServices.gradient()) {
                RoundedUi.gradient(ctx, tileX, tileY, size, size, 4.0f, Theme.accent, Theme.secondary);
            } else {
                Render2D.rounded(ctx, tileX, tileY, size, size, 4, Theme.accent);
            }
            BlacklistHud.vectorIcon(ctx, icon, tileX + 2, tileY + 2, size - 4, 0xFFFFFFFF);
            int dividerX = tileX + size + 7;
            Render2D.rect(ctx, dividerX, y + 6, 1, Math.max(1, header - 12), ColorUtil.alpha(Theme.accent, 0.35));
            BlacklistHud.text(ctx, BlacklistHud.ellipsis(title, Math.max(1, w - (dividerX - x) - 10), textSize),
                    dividerX + 8, HudText.centered(y, header, textSize), textSize, TEXT_MAIN);
            if (!compact) {
                Render2D.rect(ctx, x + 10, y + header, Math.max(1, w - 20), 1, ColorUtil.alpha(Theme.secondary, 0.28));
            }
        }
    }

    private record Part(String value, boolean accent) { }

    private static List<Part> parts(String user, String server, String fps, String time) {
        HudModule hud = HudModule.getInstance();
        List<Part> parts = new ArrayList<>();
        if (hud == null || hud.watermarkUser.getValue()) parts.add(new Part(user, false));
        if (hud == null || hud.watermarkFps.getValue()) parts.add(new Part(fps, true));
        if (hud == null || hud.watermarkServer.getValue()) parts.add(new Part(server, false));
        if (hud == null || hud.watermarkTime.getValue()) parts.add(new Part(time, false));
        return parts;
    }

    public static int watermarkWidth(String user, String server, String fps, String time) {
        int width = 40 + BlacklistHud.textWidth("BlackList", 14);
        for (Part part : parts(user, server, fps, time)) {
            width += 14 + BlacklistHud.textWidth(part.value(), 12);
        }
        return width + 14;
    }

    public static int watermarkHeight(double progress) {
        return 36 + (int) Math.round(22 * Math.clamp(progress, 0, 1));
    }

    public static void watermark(DrawContext ctx, int x, int y, int w, String user, String server,
                                 String fps, String time, String session, double progress) {
        int baseHeight = 36;
        shell(ctx, x, y, w, watermarkHeight(progress), 18);
        HudModule hud = HudModule.getInstance();
        boolean logoRight = hud != null && hud.watermarkLogo.is("Right");
        int tileSize = 24;
        int tileX = logoRight ? x + w - tileSize - 6 : x + 6;
        int tileY = y + (baseHeight - tileSize) / 2;
        if (HudServices.gradient()) {
            RoundedUi.gradient(ctx, tileX, tileY, tileSize, tileSize, 7.0f, Theme.accent, Theme.secondary);
        } else {
            Render2D.rounded(ctx, tileX, tileY, tileSize, tileSize, 7, Theme.accent);
        }
        ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, com.blacklist.render.MenuScene.logo(),
                tileX + 2, tileY + 2, 0f, 0f, tileSize - 4, tileSize - 4, 64, 64, 64, 64, 0xFFFFFFFF);
        int cx = logoRight ? x + 12 : tileX + tileSize + 9;
        BlacklistHud.text(ctx, "BlackList", cx, HudText.centered(y, baseHeight, 14), 14, TEXT_MAIN);
        cx += BlacklistHud.textWidth("BlackList", 14) + 10;
        int right = x + w - (logoRight ? tileX - x + 10 : 10);
        ctx.enableScissor(x, y, x + w, y + baseHeight);
        try {
            for (Part part : parts(user, server, fps, time)) {
                if (cx + 12 >= right) break;
                Render2D.circle(ctx, cx + 2, y + baseHeight / 2, 2, ColorUtil.alpha(Theme.accent, 0.75));
                cx += 10;
                int max = right - cx;
                if (max <= 4) break;
                String value = BlacklistHud.ellipsis(part.value(), max, 12);
                BlacklistHud.text(ctx, value, cx, HudText.centered(y, baseHeight, 12), 12,
                        part.accent() ? Theme.accent : TEXT_DIM);
                cx += BlacklistHud.textWidth(value, 12) + 10;
            }
        } finally {
            ctx.disableScissor();
        }
        if (!session.isBlank() && progress > 0.01) {
            ctx.enableScissor(x, y + baseHeight, x + w, y + watermarkHeight(progress));
            try {
                BlacklistHud.text(ctx, BlacklistHud.ellipsis(session, w - 20, 11), x + 12, y + baseHeight + 5, 11,
                        ColorUtil.alpha(TEXT_MAIN, Math.clamp(progress, 0, 1)));
            } finally {
                ctx.disableScissor();
            }
        }
    }

    public static void info(DrawContext ctx, int x, int y, int w, String value) {
        shell(ctx, x, y, w, 27, 13);
        BlacklistHud.vectorIcon(ctx, "scan", x + 8, y + 7, 13, Theme.accent);
        BlacklistHud.text(ctx, BlacklistHud.ellipsis(value, Math.max(1, w - 34), 13), x + 28,
                HudText.centered(y, 27, 13), 13, TEXT_MAIN);
    }
}
