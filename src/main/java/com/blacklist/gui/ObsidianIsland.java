package com.blacklist.gui;

import com.blacklist.module.modules.render.IslandLyrics;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.MenuScene;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.util.EntityHealth;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/**
 * Obsidian Island pill for the "Obsidian Island" HUD style (Obsidian Glass
 * panels + a dynamic island): a frosted-glass pill with the spinning BL
 * mark, an equalizer tail and morphing width. Content priority: locked
 * target (name / HP / distance), then the Island Lyrics song state, then
 * clock / FPS / ping with a day-progress hairline.
 */
public final class ObsidianIsland {
    private static float widthAnim = 150.0f;
    private static boolean widthInit;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);

    private ObsidianIsland() {
    }

    public static void draw(DrawContext ctx, int x, int y, int w, int h, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        LivingEntity target = preview ? null : VisualRuntime.target();
        String label;
        boolean targetMode = target != null;
        if (targetMode) {
            double dist = mc.player == null ? 0.0 : mc.player.distanceTo(target);
            label = target.getName().getString() + "  |  " + Math.round(EntityHealth.current(target)) + " HP  |  "
                    + String.format(Locale.ROOT, "%.0fm", dist);
        } else if (!preview && IslandLyrics.content()) {
            label = IslandLyrics.getInstance().getStatus();
        } else {
            label = LocalTime.now().format(CLOCK) + "  |  " + mc.getCurrentFps() + " FPS";
            if (!preview && mc.player != null && mc.player.networkHandler != null) {
                var entry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
                if (entry != null) {
                    label += "  |  " + entry.getLatency() + " ms";
                }
            }
        }
        double textW = BlacklistHud.textWidth(label, 12);
        float targetW = (float)Math.clamp(84 + textW, 132, Math.max(132, w));
        if (!ObsidianIsland.widthInit) {
            widthAnim = targetW;
            ObsidianIsland.widthInit = true;
        }
        widthAnim += (targetW - widthAnim) * 0.16f;
        int pw = Math.round(widthAnim);
        int px = x + (w - pw) / 2;
        int py = y + Math.max(0, (h - 26) / 2);
        label = BlacklistHud.ellipsis(label, Math.max(40, pw - 72), 12);

        double tsec = System.nanoTime() / 1_000_000_000.0;
        float pulse = 0.55f + 0.30f * (float)Math.sin(tsec * 3.1);
        int accent = Theme.accent;
        RoundedUi.glow(ctx, px, py, pw, 26, 13f, 7f,
                ColorUtil.alpha(accent, targetMode ? 0.5 : 0.22 + 0.18 * pulse), 0x00000000);
        GlassUi.hudBlurBehind(ctx, px, py, pw, 26f, 13f);
        Render2D.rounded(ctx, px, py, pw, 26, 13f, 0xD90D0B1A);
        RoundedUi.rim(ctx, px, py, pw, 26, 13f, ColorUtil.alpha(accent, 0.4 + 0.3 * pulse), 0x403A2A5C);

        // Spinning BL mark on the left.
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(px + 17, py + 13);
        ctx.getMatrices().rotate((float)(tsec * 0.9));
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), -8, -8, 0.0f, 0.0f, 16, 16, 64, 64, 64, 64, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();

        BlacklistHud.text(ctx, label, px + 32, HudText.centered(py, 26, 12), 12, 0xFFF2EEFF);

        // Equalizer tail.
        int eqX = px + pw - 24;
        for (int i = 0; i < 4; i++) {
            double wave = 0.5 + 0.5 * Math.sin(tsec * 6.0 + i * 1.8);
            int bh = Math.max(2, (int)Math.round(2.0 + 9.0 * wave));
            Render2D.rect(ctx, eqX + i * 5, py + 13 - bh / 2, 2, bh, ColorUtil.alpha(accent, 0.45 + 0.4 * wave));
        }

        // Day-progress hairline in status mode.
        if (!targetMode && mc.world != null) {
            float day = (mc.world.getTimeOfDay() % 24000L) / 24000.0f;
            Render2D.rect(ctx, px + 34, py + 22, Math.max(1, (int)((pw - 68) * day)), 2, ColorUtil.alpha(accent, 0.6));
        }
    }
}
