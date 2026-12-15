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
                A.update((double)(l2 - F) / 1.0E9);
            }
            F = l2;
            float f2 = f = G == null ? 0.0f : EntityHealth.current(G);
            if (G != null) {
                A.burst(t - f, ThreadLocalRandom.current());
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
    private static void G(DrawContext drawContext, int n, int n2, LivingEntity livingEntity, String string, float f, float f2, float f3, double d, double d2, double d3, double d4, boolean bl) {
        if (WyvernHud.active()) {
            WyvernHud.target(drawContext, n, n2, livingEntity, string, f, f2, f3, d, d2, d3, d4);
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        TargetHUD targetHUD = ControlServices.module(TargetHUD.class);
        int n3 = 224;
        int n4 = 52;
        double d5 = 0.92 + 0.08 * d2;
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().translate((float)n + (float)n3 / 2.0f, (float)n2 + (float)n4 / 2.0f).scale((float)d5).translate((float)(-n) - (float)n3 / 2.0f, (float)(-n2) - (float)n4 / 2.0f);
        try {
            int n5;
            HudModule hudModule = HudModule.getInstance();
            if (hudModule != null && hudModule.blurPanels() && !(minecraftClient.currentScreen instanceof ClickGui) && PostEffects.blurActive()) {
                GlassUi.blurBehind(drawContext, n, n2, n3, n4, 10.0f, d2);
            }
            Render2D.rounded(drawContext, n, n2, n3, n4, 10.0f, ColorUtil.fade(-468906478, d2));
            int n6 = n + 8;
            int n7 = n2 + 8;
            int n8 = n6 + 18;
            int n9 = n7 + 18;
            if (!bl && !A.dots().isEmpty()) {
                drawContext.enableScissor(n, n2, n + n3, n2 + n4);
                try {
                    for (BlacklistTargetParticles.Dot dot : A.dots()) {
                        double d6 = Math.clamp(dot.age / dot.lifetime, 0.0, 1.0);
                        double d7 = d2 * (1.0 - d6) * (dot.accent ? 1.0 : 0.72);
                        n5 = Math.max(1, (int)Math.round(dot.size * (1.0 - d6 * 0.35)));
                        int n10 = n8 + (int)Math.round(dot.x);
                        int n11 = n9 + (int)Math.round(dot.y);
                        int n12 = dot.accent ? Theme.accent : -419430401;
                        Render2D.circle(drawContext, n10, n11, (int)Math.ceil((double)n5 * 1.125), ColorUtil.fade(n12, d7 * 0.22));
                        Render2D.circle(drawContext, n10, n11, Math.max(1, n5 / 2), ColorUtil.fade(n12, d7));
                    }
                }
                finally {
                    drawContext.disableScissor();
                }
            }
            Render2D.rounded(drawContext, n6 - 1, n7 - 1, 38.0f, 38.0f, 3.0f, ColorUtil.fade(0x30FFFFFF, d2));
            if (livingEntity instanceof AbstractClientPlayerEntity) {
                AbstractClientPlayerEntity abstractClientPlayerEntity = (AbstractClientPlayerEntity)livingEntity;
                int n13 = Math.min(140, abstractClientPlayerEntity.hurtTime * 16);
                drawContext.getMatrices().pushMatrix();
                float f4 = (float)Math.sin((double)abstractClientPlayerEntity.hurtTime / 10.0 * Math.PI * 2.0) * 0.07f;
                drawContext.getMatrices().translate((float)n8, (float)n9).rotate(f4).translate((float)(-n8), (float)(-n9));
                PlayerSkinDrawer.draw((DrawContext)drawContext, (SkinTextures)abstractClientPlayerEntity.getSkin(), (int)n6, (int)n7, (int)36, (int)ColorUtil.fade(0xFFFF0000 | 255 - n13 << 8 | 255 - n13, d2));
                drawContext.getMatrices().popMatrix();
            } else if (livingEntity != null) {
                drawContext.getMatrices().pushMatrix();
                drawContext.getMatrices().translate((float)n6, (float)n7).scale(0.72f).translate((float)(-n6), (float)(-n7));
                try {
                    TargetCard.n(drawContext, n6, n7, livingEntity);
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            } else {
                BlacklistHud.vectorIcon(drawContext, "user", n6 + 7, n7 + 7, 22, ColorUtil.fade(-5592406, d2));
            }
            boolean bl2 = targetHUD == null || targetHUD.equipmentPosition.is("Above");
            boolean bl3 = targetHUD != null && targetHUD.healthPosition.is("Above");
            boolean bl4 = targetHUD != null && targetHUD.handPosition.is("Left");
            int n14 = n + 53;
            int n15 = n + n3 - 9;
            int n16 = ColorUtil.fade(-1, d2);
            n5 = ColorUtil.fade(-6645086, d2);
            double d8 = n7;
            for (TargetRow targetRow : TargetCard.n(bl2, bl3)) {
                int n17 = (int)Math.round(d8);
                switch (targetRow.ordinal()) {
                    case 0: {
                        String string2 = String.format(Locale.ROOT, d >= 100.0 ? "%.0fm" : "%.1fm", d);
                        int n18 = n15 - BlacklistHud.textWidth(string2, 10.0);
                        BlacklistHud.text(drawContext, string2, n18, (double)n17 + 1.5, 10.0, n5);
                        BlacklistHud.text(drawContext, BlacklistHud.ellipsis(string, Math.max(0, n18 - 6 - n14), 13.0), n14, n17, 13.0, n16);
                        break;
                    }
                    case 1: {
                        drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, q, n14, n17 + 2, 9, 9, n16);
                        drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, K, n14, n17 + 2, 9, 9, n16);
                        String string2 = TargetCard.E(f);
                        BlacklistHud.text(drawContext, string2, n14 + 12, n17 + 1, 12.0, n16);
                        if (f3 > 0.0f) {
                            BlacklistHud.text(drawContext, "+" + TargetCard.E(f3), n14 + 16 + BlacklistHud.textWidth(string2, 12.0), (double)n17 + 2.5, 10.0, ColorUtil.fade(-14003, d2));
                        }
                        if (!(livingEntity instanceof AbstractClientPlayerEntity)) break;
                        TargetCard.e(drawContext, livingEntity, n15 - 79, n17, bl4, d2);
                        break;
                    }
                    case 2: {
                        TargetCard.I(drawContext, n14, n17, n15 - n14, d3, d4, f2, f3, d2);
                    }
                }
                d8 += (double)targetRow.height + 1.5;
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static void I(DrawContext drawContext, int n, int n2, int n3, double d, double d2, float f, float f2, double d3) {
        int n4;
        double d4 = f / (f + Math.max(0.0f, f2));
        Render2D.rounded(drawContext, n, n2, n3, 5.0f, 2.0f, ColorUtil.fade(0x24FFFFFF, d3));
        int n5 = (int)Math.round((double)n3 * Math.clamp(d, 0.0, 1.0) * d4);
        int n6 = (int)Math.round((double)n3 * Math.clamp(d2, 0.0, 1.0) * d4);
        if (n6 > n5) {
            Render2D.rounded(drawContext, n, n2, n6, 5.0f, 2.0f, ColorUtil.fade(-1862270977, d3));
        }
        if (n5 > 0) {
            RoundedUi.horizontalGradient(drawContext, n, n2, n5, 5.0f, 2.0f, ColorUtil.fade(-4776932, d3), ColorUtil.fade(-42418, d3));
        }
        if (f2 > 0.0f && (n4 = Math.min(n3 - n5, Math.round((float)n3 * f2 / (f + f2)))) > 0) {
            Render2D.rounded(drawContext, n + n5, n2, n4, 5.0f, 2.0f, ColorUtil.fade(-14003, d3));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void e(DrawContext drawContext, LivingEntity livingEntity, int n, int n2, boolean bl, double d) {
        int n3 = n;
        for (int i = 0; i < 2; ++i) {
            boolean bl2 = bl == (i == 0);
            int n4 = bl2 ? 4 : 0;
            int n5 = bl2 ? 6 : 4;
            for (int j = n4; j < n5; ++j) {
                ItemStack itemStack = livingEntity.getEquippedStack(v[j]);
                if (itemStack.isEmpty()) {
                    Render2D.rounded(drawContext, n3 + 3, n2 + 3, 6.0f, 6.0f, 2.0f, ColorUtil.fade(0x1CFFFFFF, d));
                } else {
                    if (d > 0.5) {
                        drawContext.getMatrices().pushMatrix();
                        drawContext.getMatrices().translate((float)n3, (float)n2).scale(0.75f);
                        try {
                            drawContext.drawItem(itemStack, 0, 0);
                        }
                        finally {
                            drawContext.getMatrices().popMatrix();
                        }
                    }
                    if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                        double d2 = Math.clamp((double)(itemStack.getMaxDamage() - itemStack.getDamage()) / (double)Math.max(1, itemStack.getMaxDamage()), 0.0, 1.0);
                        Render2D.rounded(drawContext, n3 + 1, n2 + 12, 10.0f, 1.5f, 0.75f, ColorUtil.fade(-1610612736, d));
                        Render2D.rounded(drawContext, n3 + 1, n2 + 12, (float)Math.max(1.0, 10.0 * d2), 1.5f, 0.75f, ColorUtil.fade(ColorUtil.mix(-43434, -10755203, d2), d));
                    }
                }
                n3 += 13;
            }
            n3 += 2;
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

