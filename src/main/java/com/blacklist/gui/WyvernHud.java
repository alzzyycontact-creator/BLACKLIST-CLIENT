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

    private record Part(String value, String icon, boolean accent) { }

    private static List<Part> parts(String user, String server, String fps, String time) {
        HudModule hud = HudModule.getInstance();
        List<Part> parts = new ArrayList<>();
        if (hud == null || hud.watermarkUser.getValue()) parts.add(new Part(user, "user", false));
        if (hud == null || hud.watermarkFps.getValue()) parts.add(new Part(fps, "activity", true));
        if (hud == null || hud.watermarkServer.getValue()) parts.add(new Part(server, "globe", false));
        if (hud == null || hud.watermarkTime.getValue()) parts.add(new Part(time, "clock", false));
        if (style().equals("Wyvern Velka")) parts.add(new Part(com.blacklist.platform.ClientVersion.VERSION, "", false));
        return parts;
    }

    public static int watermarkWidth(String user, String server, String fps, String time) {
        int width = 38 + BlacklistHud.textWidth("BlackList", 14);
        for (Part part : parts(user, server, fps, time)) width += 18 + BlacklistHud.textWidth(part.value(), 12);
        return width + 12;
    }

    public static int watermarkHeight(double progress) {
        return (style().equals("Wyvern Nurik") ? 62 : 36) + (int)Math.round(22 * Math.clamp(progress, 0, 1));
    }

    public static void watermark(DrawContext ctx, int x, int y, int w, String user, String server, String fps, String time, String session, double progress) {
        boolean nurik = style().equals("Wyvern Nurik");
        boolean velka = style().equals("Wyvern Velka");
        int baseHeight = nurik ? 62 : 36;
        HudModule hud = HudModule.getInstance();
        boolean logoRight = hud != null && hud.watermarkLogo.is("Right");
        int brandW = 38 + BlacklistHud.textWidth("BlackList", 14);
        List<Part> values = parts(user, server, fps, time);
        // Modern/Velka: compact single strip. Nurik: detached brand and information
        // windows with a second coordinate/ping row, as in the supplied reference.
        if (nurik) {
            panel(ctx, x, y, brandW, 29, "", "", 0, 12);
            panel(ctx, x + brandW + 5, y, Math.max(1, w - brandW - 5), 29, "", "", 0, 12);
            panel(ctx, x, y + 34, w, 28, "", "", 0, 12);
        } else panel(ctx, x, y, w, watermarkHeight(progress), "", "", 0, 12);
        int logoX = logoRight && !nurik ? x + w - 30 : x + 6;
        Render2D.rounded(ctx, logoX, y + 6, 24, 24, 6, ColorUtil.alpha(Theme.accent, .25));
        ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, com.blacklist.render.MenuScene.logo(),
                logoX + 1, y + 7, 0f, 0f, 22, 22, 64, 64, 64, 64, 0xFFFFFFFF);
        int cx = logoRight && !nurik ? x + 10 : x + 36;
        int rowHeight = nurik ? 29 : 36;
        BlacklistHud.text(ctx, "BlackList", cx, HudText.centered(y, rowHeight, 14), 14, velka ? Theme.accent : 0xFFEEEEF2);
        cx += BlacklistHud.textWidth("BlackList", 14) + 9;
        if (nurik) cx = x + brandW + 12;
        int right = x + w - (logoRight && !nurik ? 36 : 8);
        ctx.enableScissor(x, y, x + w, y + rowHeight);
        try {
            for (Part part : values) {
                if (cx + 16 >= right) break;
                Render2D.rect(ctx, cx, y + 10, 1, Math.max(1, rowHeight - 20), 0x284F4F63);
                cx += 9;
                int max = right - cx;
                String value = BlacklistHud.ellipsis(part.value(), max, 12);
                BlacklistHud.text(ctx, value, cx, HudText.centered(y, rowHeight, 12), 12,
                        part.accent() ? Theme.accent : 0xFF9294A0);
                cx += BlacklistHud.textWidth(value, 12) + 9;
            }
        } finally { ctx.disableScissor(); }
        if (nurik) {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            String coordinates = client.player == null ? "XYZ —" : "XYZ " + client.player.getBlockPos().getX() + "  "
                    + client.player.getBlockPos().getY() + "  " + client.player.getBlockPos().getZ();
            var entry = client.player == null || client.getNetworkHandler() == null ? null
                    : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            String ping = entry == null ? "Ping —" : entry.getLatency() + " ms";
            BlacklistHud.vectorIcon(ctx, "scan", x + 8, y + 42, 12, Theme.accent);
            BlacklistHud.text(ctx, BlacklistHud.ellipsis(coordinates + "    •    " + ping, w - 38, 12), x + 27, y + 42, 12, 0xFFEEEEF2);
        }
        if (!session.isBlank() && progress > .01) {
            ctx.enableScissor(x, y + baseHeight, x + w, y + watermarkHeight(progress));
            try { BlacklistHud.text(ctx, BlacklistHud.ellipsis(session, w - 18, 11), x + 9, y + baseHeight + 5, 11,
                    ColorUtil.alpha(0xFFEEEEF2, Math.clamp(progress, 0, 1))); }
            finally { ctx.disableScissor(); }
        }
    }

    /** Target data is supplied by the existing BlackList combat tracker; only
     * portrait/name/health presentation changes, never combat targeting. */
    public static void target(DrawContext ctx, int x, int y, net.minecraft.entity.LivingEntity entity, String name,
                              float hp, float max, float absorption, double distance, double visible, double health, double ghost) {
        boolean nurik = style().equals("Wyvern Nurik");
        double a = Math.clamp(visible, 0, 1);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x + 112f, y + 26f).scale((float)(.92 + .08 * a)).translate(-x - 112f, -y - 26f);
        try {
            int radius = nurik ? 5 : 8;
            Render2D.rounded(ctx, x, y, 224, 52, radius, ColorUtil.alpha(nurik ? 0xFF101016 : 0xFF0A0A0E, a * .92));
            RoundedUi.rim(ctx, x, y, 224, 52, radius, ColorUtil.alpha(Theme.accent, .2 * a), ColorUtil.alpha(0xFF3F4048, .2 * a));
            if (entity instanceof net.minecraft.client.network.AbstractClientPlayerEntity player) {
                net.minecraft.client.gui.PlayerSkinDrawer.draw(ctx, player.getSkin(), x + 7, y + 8, 36, ColorUtil.alpha(0xFFFFFFFF, a));
            } else {
                Render2D.rounded(ctx, x + 7, y + 8, 36, 36, 5, ColorUtil.alpha(Theme.accent, .18 * a));
                BlacklistHud.vectorIcon(ctx, "user", x + 15, y + 16, 20, ColorUtil.alpha(Theme.accent, a));
            }
            int left = x + 51, right = x + 216;
            String healthText = String.format(java.util.Locale.ROOT, "%.1f hp", hp);
            int hpWidth = BlacklistHud.textWidth(healthText, 12);
            BlacklistHud.text(ctx, BlacklistHud.ellipsis(name, right - left - hpWidth - 8, 13), left, y + 8, 13, ColorUtil.alpha(0xFFEEEEF2, a));
            BlacklistHud.text(ctx, healthText, right - hpWidth, y + 9, 12, ColorUtil.alpha(Theme.accent, a));
            String info = String.format(java.util.Locale.ROOT, "%.1fm", distance)
                    + (absorption > 0 ? String.format(java.util.Locale.ROOT, "   +%.0f abs", absorption) : "");
            BlacklistHud.text(ctx, info, left, y + 24, 10, ColorUtil.alpha(0xFF9294A0, a));
            int barY = y + 39, barW = right - left;
            Render2D.rounded(ctx, left, barY, barW, 5, 2, ColorUtil.alpha(0xFF3F4048, a * .55));
            Render2D.rounded(ctx, left, barY, (float)(barW * Math.clamp(ghost, 0, 1)), 5, 2, ColorUtil.alpha(0xFFFFFFFF, a * .22));
            int fill = (int)Math.round(barW * Math.clamp(health, 0, 1));
            if (fill > 0) {
                Render2D.rounded(ctx, left, barY, fill, 5, 2, ColorUtil.alpha(Theme.accent, a));
            }
            int abs = (int)Math.round(barW * Math.clamp(absorption / Math.max(1, max), 0, 1));
            if (abs > 0) Render2D.rounded(ctx, left, barY, abs, 5, 2, ColorUtil.alpha(0xFFFFCC48, a * .85));
        } finally { ctx.getMatrices().popMatrix(); }
    }

    public static void info(DrawContext ctx, int x, int y, int w, String value) {
        panel(ctx, x, y, w, 27, "", "", 0, 13);
        BlacklistHud.vectorIcon(ctx, "scan", x + 7, y + 7, 13, Theme.accent);
        BlacklistHud.text(ctx, BlacklistHud.ellipsis(value, w - 34, 13), x + 27, HudText.centered(y, 27, 13), 13, 0xFFEEEEF2);
    }
}
