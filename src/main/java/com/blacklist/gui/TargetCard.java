/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.client.gui.PlayerSkinDrawer
 *  net.minecraft.client.gui.ScreenRect
 *  net.minecraft.entity.player.SkinTextures
 *  net.minecraft.client.render.entity.EntityRenderer
 *  org.joml.Matrix3x2fc
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.blacklist.gui;

import com.blacklist.control.ControlServices;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.BlacklistTargetParticles;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.TargetHUD;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.util.EntityHealth;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.client.render.entity.EntityRenderer;
import org.joml.Matrix3x2fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class TargetCard {
    private static final int L = 224;
    private static final int a = 52;
    private static final int R = 36;
    private static final int V = 12;
    private static final int n = 79;
    private static final EquipmentSlot[] v = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private static final Animation f = new Animation(1.0);
    private static final Animation I = new Animation(0.0);
    private static final Animation i = new Animation(1.0);
    private static double p = 1.0;
    private static long S;
    private static final Identifier q;
    private static final Identifier K;
    private static LivingEntity G;
    private static final BlacklistTargetParticles A;
    private static float t;
    private static long F;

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
        A.clear();
        F = 0L;
        t = 0.0f;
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
            float f;
            LivingEntity livingEntity;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (G != null && G.getEntityWorld() != minecraftClient.world) {
                TargetCard.clear();
            }
            if ((livingEntity = VisualRuntime.target()) != null && livingEntity != G) {
                G = livingEntity;
                BlacklistLog.debug("TargetHUD", "Target {}: {} x {} blocks, portrait scale {} before HUD transform", livingEntity.getType(), Float.valueOf(livingEntity.getWidth()), Float.valueOf(livingEntity.getHeight()), Float.valueOf(TargetCard.U(livingEntity.getWidth(), livingEntity.getHeight())));
                A.clear();
                t = EntityHealth.current(livingEntity);
                F = System.nanoTime();
                double d = EntityHealth.ratio(livingEntity);
                TargetCard.f.reset(d);
                i.reset(d);
                p = d;
                S = 0L;
            }
            long l2 = System.nanoTime();
            if (F != 0L) {
                // Stable portrait: no orbiting damage particles.
            }
            F = l2;
            float f2 = f = G == null ? 0.0f : EntityHealth.current(G);
            if (G != null) {
                // Damage feedback is the restrained trailing health bar.
                t = f;
            }
            double d = I.to(livingEntity == null ? 0.0 : 1.0, 200);
            if (G == null || d < 0.01) {
                if (livingEntity == null) {
                    G = null;
                    A.clear();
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

    private static float U(float f, float f2) {
        if (!Float.isFinite(f) || !Float.isFinite(f2) || f <= 0.0f || f2 <= 0.0f) {
            return 0.0f;
        }
        return Math.min(32.0f, 42.0f / Math.max(f, f2));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void n(DrawContext drawContext, int n, int n2, LivingEntity livingEntity) {
        LivingEntityRenderState livingEntityRenderState;
        EntityRenderer entityRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer((Entity)livingEntity);
        EntityRenderState entityRenderState = entityRenderer.getAndUpdateRenderState((Entity)livingEntity, 1.0f);
        float f = TargetCard.U(entityRenderState.width, entityRenderState.height);
        if (f <= 0.0f) {
            BlacklistLog.once("TargetHUD", "Invalid portrait dimensions; using an icon until target state recovers", null);
            BlacklistHud.vectorIcon(drawContext, "user", n + 10, n2 + 10, 30, -5592406);
            return;
        }
        entityRenderState.shadowPieces.clear();
        entityRenderState.outlineColor = 0;
        if (entityRenderState instanceof LivingEntityRenderState) {
            livingEntityRenderState = (LivingEntityRenderState)entityRenderState;
            livingEntityRenderState.bodyYaw = 180.0f;
            livingEntityRenderState.relativeHeadYaw = 0.0f;
            livingEntityRenderState.pitch = 0.0f;
        }
        ScreenRect bounds = new ScreenRect(n, n2, 50, 50).transform((Matrix3x2fc)drawContext.getMatrices());
        drawContext.enableScissor(n, n2, n + 50, n2 + 50);
        try {
            drawContext.addEntity(entityRenderState, f * drawContext.getMatrices().m00(), new Vector3f(0.0f, entityRenderState.height / 2.0f, 0.0f), new Quaternionf().rotateZ((float)Math.PI), new Quaternionf(), bounds.getLeft(), bounds.getTop(), bounds.getRight(), bounds.getBottom());
        }
        finally {
            drawContext.disableScissor();
        }
    }

    private static List<TargetRow> n(boolean bl, boolean bl2) {
        if (bl2) {
            return bl ? List.of(TargetRow.STATS, TargetRow.BAR, TargetRow.NAME) : List.of(TargetRow.BAR, TargetRow.NAME, TargetRow.STATS);
        }
        return bl ? List.of(TargetRow.NAME, TargetRow.STATS, TargetRow.BAR) : List.of(TargetRow.NAME, TargetRow.BAR, TargetRow.STATS);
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
            Render2D.rounded(ctx, x, y, 224, 52, 9f, ColorUtil.fade(0xEB141820, alpha));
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

    static {
        q = Identifier.ofVanilla((String)"hud/heart/container");
        K = Identifier.ofVanilla((String)"hud/heart/full");
        A = new BlacklistTargetParticles();
    }

    private static enum TargetRow {

        NAME(14),
        STATS(14),
        BAR(5);
        final int height;

        private TargetRow(int n2) {
            this.height = n2;
        }

    }
}

