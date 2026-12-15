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

/** Wyvern's Modern/Nurik/Velka visual vocabulary on Blacklist's existing HUD data and editor bounds. */
public final class WyvernHud {
    private WyvernHud() { }
    public static String style() {
        HudModule hud = HudModule.getInstance();
        return hud == null ? "Blacklist" : hud.style.getValue();
    }
    public static boolean active() { return !style().equals("Blacklist"); }

    public static void panel(DrawContext ctx, int x, int y, int w, int h, String title, String icon, int header, int textSize) {
        String style = style();
        boolean nurik = style.equals("Wyvern Nurik"), velka = style.equals("Wyvern Velka");
        int radius = nurik ? 4 : 8;
        GlassUi.hudBlurBehind(ctx, x, y, w, h, radius);
        Render2D.rounded(ctx, x, y, w, h, radius, nurik ? 0xA0101016 : 0xE60A0A0E);
        if (velka) {
            RoundedUi.rim(ctx, x, y, w, h, radius, ColorUtil.alpha(Theme.accent, .55), 0x303A344C);
            Render2D.gradient(ctx, x + 8, y, Math.max(1, w - 16), 2, Theme.accent, Theme.secondary);
        }
        if (header > 0) {
            Render2D.rounded(ctx, x + (nurik ? 1 : 0), y, w - (nurik ? 2 : 0), header, radius, nurik ? 0xDC14141D : 0xB2181821);
            int size = Math.max(10, textSize + 1);
            BlacklistHud.vectorIcon(ctx, icon, x + 10, y + (header - size) / 2, size, Theme.accent);
            Render2D.rect(ctx, x + 30, y + 7, 1, Math.max(1, header - 14), 0x354F4F63);
            BlacklistHud.text(ctx, BlacklistHud.ellipsis(title, w - 50, textSize), x + 39,
                    HudText.centered(y, header, textSize), textSize, 0xFFEEEEF2);
            if (!nurik) Render2D.rect(ctx, x + 8, y + header - 1, Math.max(1, w - 16), 1, 0x284F4F63);
        }
    }

    public static void row(DrawContext ctx, int x, int y, int w, int h, double alpha) {
        if (!style().equals("Wyvern Nurik")) return;
        Render2D.rounded(ctx, x + 3, y + 1, w - 6, Math.max(1, h - 2), 3, ColorUtil.fade(0xC016161F, alpha));
    }

    public static void watermark(DrawContext ctx, int x, int y, int w, String user, String server, String fps, String time, String session, double progress) {
        HudModule hud = HudModule.getInstance();
        boolean logoRight = hud != null && hud.watermarkLogo.is("Right");
        panel(ctx, x, y, w, ReferenceHud.watermarkHeight(progress), "", "", 0, 13);
        int logoX = logoRight ? x + w - 36 : x + 6;
        Render2D.rounded(ctx, logoX, y + 6, 30, 30, 6, ColorUtil.alpha(Theme.accent, .34));
        if (!HudText.icon(ctx, "logo", logoX + 2, y + 8, 26, 0xFFFFFFFF)) BlacklistHud.text(ctx, "BL", logoX + 5, y + 14, 13, Theme.accent);
        List<String> parts = new ArrayList<>();
        parts.add("BlackList");
        if (hud == null || hud.watermarkUser.getValue()) parts.add(user);
        if (hud == null || hud.watermarkFps.getValue()) parts.add(fps);
        if (hud == null || hud.watermarkServer.getValue()) parts.add(server);
        if (hud == null || hud.watermarkTime.getValue()) parts.add(time);
        int start = logoRight ? x + 10 : x + 45;
        int available = w - 55;
        String content = String.join("  |  ", parts);
        if (!session.isBlank() && progress > .01) {
            ctx.enableScissor(x, y + 42, x + w, y + ReferenceHud.watermarkHeight(progress));
            try { BlacklistHud.text(ctx, BlacklistHud.ellipsis(session, w - 18, 11), x + 9, y + 47, 11,
                    ColorUtil.alpha(0xFFEEEEF2, Math.clamp(progress, 0, 1))); }
            finally { ctx.disableScissor(); }
        }
        if (available <= 12) return;
        BlacklistHud.text(ctx, BlacklistHud.ellipsis(content, available, 12), start, HudText.centered(y, 42, 12), 12, 0xFFEEEEF2);
    }

    public static void info(DrawContext ctx, int x, int y, int w, String value) {
        panel(ctx, x, y, w, 27, "", "", 0, 13);
        BlacklistHud.vectorIcon(ctx, "scan", x + 7, y + 7, 13, Theme.accent);
        BlacklistHud.text(ctx, BlacklistHud.ellipsis(value, w - 34, 13), x + 27, HudText.centered(y, 27, 13), 13, 0xFFEEEEF2);
    }
}
