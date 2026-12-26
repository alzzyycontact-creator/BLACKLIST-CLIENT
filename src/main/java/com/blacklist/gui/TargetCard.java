package com.blacklist.gui;

import com.blacklist.control.ControlServices;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.util.EntityHealth;
import java.util.Locale;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.gui.PlayerSkinDrawer;

public final class TargetCard {
    private static final Animation f = new Animation(1.0);
    private static final Animation I = new Animation(0.0);
    private static final Animation i = new Animation(1.0);
    private static double p = 1.0;
    private static long S;
    private static LivingEntity G;

    private TargetCard() {
    }

    public static boolean waiting() {
        return G == null || I.value() < 0.01;
    }

    public static void draw(DrawContext drawContext, int n, int n2, boolean bl) {
        if (bl) {
            TargetCard.f(drawContext, n, n2);
        } else {
            TargetCard.N(drawContext, n, n2);
        }
    }

    public static void clear() {
        G = null;
        f.reset(1.0);
        i.reset(1.0);
        p = 1.0;
        S = 0L;
        I.reset(0.0);
    }

    private static void f(DrawContext drawContext, int n, int n2) {
        TargetCard.r(drawContext, n, n2, (LivingEntity)MinecraftClient.getInstance().player, "Sample opponent", 14.0f, 20.0f, 2.0f, 6.0);
    }

    private static void r(DrawContext drawContext, int n, int n2, LivingEntity livingEntity, String string, float f, float f2, float f3, double d) {
        double d2 = Math.clamp(f / Math.max(1.0f, f2), 0.0f, 1.0f);
        TargetCard.G(drawContext, n, n2, livingEntity, string, f, f2, f3, d, 1.0, d2, d2, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void N(DrawContext drawContext, int n, int n2) {
        long l = RenderProfiler.begin();
        try {
            LivingEntity livingEntity;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (G != null && G.getEntityWorld() != minecraftClient.world) {
                TargetCard.clear();
            }
            if ((livingEntity = VisualRuntime.target()) != null && livingEntity != G) {
                G = livingEntity;
                double d = EntityHealth.ratio(livingEntity);
                TargetCard.f.reset(d);
                i.reset(d);
                p = d;
                S = 0L;
            }
            long l2 = System.nanoTime();
            float f = G == null ? 0.0f : EntityHealth.current(G);
            double d = I.to(livingEntity == null ? 0.0 : 1.0, 200);
            if (G == null || d < 0.01) {
                if (livingEntity == null) {
                    G = null;
                }
                return;
            }
            HudOverlay.Element element = HudOverlay.element("target");
            double d2 = 0.92 + 0.08 * d;
            HudOverlay.recordRendered(element, TargetCard.Q(n, n2, element.scale(), d2, new HudPlacement.Bounds(0, 0, 224, 52)));
            double d3 = Math.clamp(f / Math.max(1.0f, G.getMaxHealth()), 0.0f, 1.0f);
            double d4 = TargetCard.f.to(d3, 220);
            TargetCard.G(drawContext, n, n2, G, SkinOverrides.name(G.getUuid(), G.getName().getString()), Math.max(0.0f, f), Math.max(1.0f, G.getMaxHealth()), Math.max(0.0f, G.getAbsorptionAmount()), minecraftClient.player == null ? 0.0 : (double)minecraftClient.player.distanceTo((Entity)G), d, d4, TargetCard.P(d3, d4, l2), false);
        }
        finally {
            RenderProfiler.end("TargetHUD", l);
        }
    }

    private static double P(double d, double d2, long l) {
        if (d < p) {
            i.reset(Math.max(i.value(), d2));
            S = l + 400000000L;
        }
        p = d;
        double d3 = l < S ? i.value() : i.to(d, 450, Animation.Ease.QUAD_OUT);
        return Math.max(d3, d2);
    }

    private static HudPlacement.Bounds Q(int n, int n2, double d, double d2, HudPlacement.Bounds bounds) {
        double d3 = 112.0;
        double d4 = 26.0;
        double d5 = (double)n + (d3 + ((double)bounds.x() - d3) * d2) * d;
        double d6 = (double)n2 + (d4 + ((double)bounds.y() - d4) * d2) * d;
        int n3 = (int)Math.floor(d5);
        int n4 = (int)Math.floor(d6);
        return new HudPlacement.Bounds(n3, n4, (int)Math.ceil(d5 + (double)bounds.width() * d2 * d) - n3, (int)Math.ceil(d6 + (double)bounds.height() * d2 * d) - n4);
    }

    private static String E(float f) {
        return (double)f == Math.rint(f) ? String.valueOf((int)f) : String.format(Locale.ROOT, "%.1f", Float.valueOf(f));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void G(DrawContext ctx, int x, int y, LivingEntity entity, String name,
                          float hp, float maxHp, float absorption, double distance,
                          double alpha, double health, double trailing, boolean preview) {
        double scale = .92 + .08 * alpha;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x + 112f, y + 26f).scale((float)scale).translate(-x - 112f, -y - 26f);
        try {
            HudModule hud = HudModule.getInstance();
            if (hud != null && hud.blurPanels() && !(MinecraftClient.getInstance().currentScreen instanceof ClickGui)
                    && PostEffects.blurActive()) GlassUi.blurBehind(ctx, x, y, 224, 52, 9f, alpha);
            com.blacklist.module.modules.render.TargetHUD targetHud = ControlServices.module(com.blacklist.module.modules.render.TargetHUD.class);
            boolean glowOn = targetHud == null || targetHud.glow.getValue();
            double strength = targetHud == null ? 1.0 : targetHud.glowStrength.getValue();
            boolean obsidian = WyvernHud.obsidian();
            if (glowOn) {
                double tsec = System.nanoTime() / 1_000_000_000.0;
                float pulse = 0.6f + 0.4f * (float)Math.sin(tsec * 4.2);
                int glowCol = ColorUtil.fade(ColorUtil.alpha(Theme.accent, (0.30 * pulse + (obsidian ? 0.16 : 0.0)) * strength), alpha);
                RoundedUi.glow(ctx, x - 2, y - 2, 228, 56, 11f, 8f, glowCol, 0x00000000);
                RoundedUi.rim(ctx, x, y, 224, 52, 9f, ColorUtil.fade(ColorUtil.alpha(Theme.accent, 0.7 * strength), alpha),
                        ColorUtil.fade(0xFF2A1E4A, alpha));
            }
            Render2D.rounded(ctx, x, y, 224, 52, 9f, ColorUtil.fade(obsidian ? 0xEB100C1E : 0xEB141820, alpha));
            Render2D.rounded(ctx, x + 1, y + 1, 222, 1, .5f, ColorUtil.fade(0x20FFFFFF, alpha));
            Render2D.rounded(ctx, x + 8, y + 8, 36, 36, 6f, ColorUtil.fade(0xFF252B36, alpha));
            if (entity instanceof AbstractClientPlayerEntity player) {
                PlayerSkinDrawer.draw(ctx, player.getSkin(), x + 10, y + 10, 32, ColorUtil.fade(-1, alpha));
            } else {
                BlacklistHud.vectorIcon(ctx, "user", x + 16, y + 16, 20, ColorUtil.fade(0xFFB9C4D5, alpha));
            }
            int left = x + 54, right = x + 214, width = 160;
            String metres = String.format(Locale.ROOT, "%.1fm", distance);
            int distanceWidth = BlacklistHud.textWidth(metres, 10);
            BlacklistHud.text(ctx, BlacklistHud.ellipsis(name, width - distanceWidth - 8, 12), left, y + 8, 12,
                    ColorUtil.fade(0xFFF3F5FA, alpha));
            BlacklistHud.text(ctx, metres, right - distanceWidth, y + 10, 10, ColorUtil.fade(0xFF909DAF, alpha));
            String value = E(hp) + " / " + E(maxHp) + " HP";
            BlacklistHud.text(ctx, value, left, y + 24, 10, ColorUtil.fade(0xFFBBC6D7, alpha));
            if (absorption > 0) {
                String extra = "+" + E(absorption);
                BlacklistHud.text(ctx, extra, right - BlacklistHud.textWidth(extra, 10), y + 24, 10,
                        ColorUtil.fade(0xFFF2CB72, alpha));
            }
            // HP always uses max health, never max health + absorption. Gold is a separate rail.
            Render2D.rounded(ctx, left, y + 39, width, 4, 2, ColorUtil.fade(0xFF303845, alpha));
            float fill = (float)(width * Math.clamp(health, 0, 1));
            float ghost = (float)(width * Math.clamp(trailing, 0, 1));
            if (ghost > fill) Render2D.rounded(ctx, left, y + 39, ghost, 4, 2, ColorUtil.fade(0xFF617084, alpha));
            if (fill > 0) Render2D.rounded(ctx, left, y + 39, fill, 4, 2,
                    ColorUtil.fade(health <= .25 ? 0xFFEF777D : 0xFF78D9BD, alpha));
            if (absorption > 0) Render2D.rounded(ctx, left, y + 46,
                    (float)(width * Math.clamp(absorption / Math.max(1f, maxHp), 0, 1)), 2, 1,
                    ColorUtil.fade(0xFFF2CB72, alpha));
        } finally {
            ctx.getMatrices().popMatrix();
        }
    }

}
