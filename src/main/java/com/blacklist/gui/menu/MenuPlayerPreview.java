/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.sound.PositionedSoundInstance
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.client.render.entity.model.LoadedEntityModels
 *  net.minecraft.client.render.entity.model.EntityModelLayers
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.entity.player.PlayerSkinType
 *  net.minecraft.entity.player.SkinTextures
 *  net.minecraft.client.render.entity.model.PlayerCapeModel
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.menu.CinematicLayout;
import com.blacklist.gui.menu.MenuCosmetics;
import com.blacklist.gui.menu.MenuEntrance;
import com.blacklist.gui.menu.MenuPlayerModel;
import com.blacklist.gui.menu.MenuPlayerPresentation;
import com.blacklist.gui.menu.PlayerAvatar;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuScene;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import org.lwjgl.glfw.GLFW;

public final class MenuPlayerPreview {
    static final double CARRIED_RADIUS = 1.45;
    private static final double L = 4.5;
    private static final double i = 0.09;
    private final MenuPlayerPresentation g;
    private final MenuCosmetics u = new MenuCosmetics();
    private MenuPlayerModel P;
    private MenuPlayerModel n;
    private PlayerCapeModel p;
    private int F = -1;
    private int U = -1;
    private MenuPlayerPresentation.Stage V;
    private double I;
    private MenuPlayerPresentation.Frame Z;
    private MenuPlayerPresentation.Layout h;
    private MenuPlayerModel b;
    private Identifier H;
    private double v;
    private long A;

    public MenuPlayerPreview(MenuPlayerPresentation menuPlayerPresentation) {
        this.g = menuPlayerPresentation;
    }

    public static MenuPlayerPresentation.Layout layout(CinematicLayout cinematicLayout) {
        var hats=MenuCosmetics.hats();var wings=MenuCosmetics.wings();
        double rise=MenuCosmetics.rise(hats,wings);
        var replacement=com.blacklist.module.modules.render.PlayerModel.getInstance();
        if(replacement!=null&&replacement.previewCharacter()!=null)rise=Math.max(rise,1.8*(replacement.previewScale()-1));
        var base=MenuPlayerPresentation.layout(cinematicLayout,rise);
        if(!base.visible())return base;
        double span=Math.max(MenuCosmetics.halfSpan(hats,wings),MenuModelExtras.sideSpan());
        String prop=MenuEmotePreview.selected()==null?null:MenuEmotePreview.selected().prop();
        span=Math.max(span,"maybach".equals(prop)?1.75:"crypto_rock".equals(prop)?1.35:.85);
        var fit=MenuEmoteLayout.fit(cinematicLayout.width(),cinematicLayout.height(),
                cinematicLayout.navigation(0).x()+cinematicLayout.menuWidth(),Math.round(base.centerX()),
                MenuPlayerPresentation.pictureTop(base,rise),base.model().y()+base.model().height(),base.scale(),span,rise);
        var box=new com.blacklist.gui.MainMenuLayout.Box(fit.left(),fit.top(),fit.right()-fit.left(),fit.bottom()-fit.top());
        return new MenuPlayerPresentation.Layout(box,base.name(),fit.scale(),Math.round(fit.bottom()-.101f*fit.scale()),true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void draw(DrawContext drawContext, CinematicLayout cinematicLayout, MenuEntrance menuEntrance, PlayerAvatar playerAvatar, int n, int n2, boolean bl, boolean bl2) {
        Wings.Preview preview;
        List<ChinaHat.Preview> list;
        MenuPlayerPresentation.Layout layout;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.Z = null;
        if (this.g.held() && GLFW.glfwGetMouseButton((long)minecraftClient.getWindow().getHandle(), (int)0) != 1) {
            this.g.release();
        }
        list=MenuCosmetics.hats();preview=MenuCosmetics.wings();
        boolean bl3 = (layout = layout(cinematicLayout)).visible() && minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused();
        long l = System.nanoTime();
        MenuPlayerPresentation.Frame frame = this.g.update(l, bl3, bl, bl2, menuEntrance.active(), layout, cinematicLayout.width(), n, n2);
        this.I = frame.nameOpacity();
        this.x(frame);
        if (!layout.visible() || frame.stage() == MenuPlayerPresentation.Stage.HIDDEN) {
            return;
        }
        MenuPlayerPresentation.Toy toy = frame.toy();
        if (toy != null) {
            this.U(minecraftClient, toy, l);
        }
        MainMenuLayout.Box box = layout.model();
        int naturalCenter = Math.round(layout.centerX() + (float)frame.xOffset());
        double d = Math.max(MenuCosmetics.halfSpan(list, preview),MenuModelExtras.sideSpan());
        var fit = new MenuEmoteLayout.Fit(naturalCenter,
                box.x()+Math.round((float)frame.xOffset()),box.y(),
                box.x()+box.width()+Math.round((float)frame.xOffset()),box.y()+box.height(),layout.scale());
        int n3 = fit.centerX();
        int n5 = fit.left();
        int n6 = fit.top();
        if (toy == null && com.blacklist.gui.MenuServices.preferences().homePlatform)
            HomeMenuStyle.platform(drawContext, n3, fit.bottom() - Math.round(fit.scale() * .10f), Math.min((float)box.width() * .34f, layout.scale() * .72f), frame.nameOpacity());
        if (toy == null) {
            drawContext.enableScissor(fit.left(), fit.top(), fit.right(), fit.bottom());
        }
        try {
            if (toy == null) {
                MenuPlayerPreview.shadow(drawContext, n3, fit.bottom() - Math.round(fit.scale() * .10f), Math.min((float)box.width() * 0.3f, layout.scale() * 0.62f), 1.0);
            }
            if (this.X(minecraftClient)) {
                SkinTextures skinTextures = MenuCosmetics.appearance(minecraftClient.getGameProfile().id(), playerAvatar.skin());
                MenuPlayerModel menuPlayerModel = skinTextures.model() == PlayerSkinType.SLIM ? this.n : this.P;
                menuPlayerModel.pose(frame.pose(), toy == null ? null : toy.limbs());
                if (toy == null) menuPlayerModel.previewEmote();
                menuPlayerModel.cosmetics(this.u.frame(MenuCosmetics.cape(skinTextures), list, preview, frame.pose(), this.p));
                if (toy != null) {
                    this.Z = frame;
                    this.h = layout;
                    this.b = menuPlayerModel;
                    this.H = skinTextures.body().texturePath();
                    this.v = Math.max(1.45, Math.max(0.85 + MenuCosmetics.rise(list, preview) + 0.1, Math.hypot(d, 0.6) + 0.05));
                    return;
                }
                menuPlayerModel.carry(0.0f, 0.0f, 0.0f);
                float previewYaw = frame.pose().bodyYaw();
                drawContext.addPlayerSkin((PlayerEntityModel)menuPlayerModel, skinTextures.body().texturePath(), fit.scale(), 0.0f, previewYaw, -1.0625f, n5, n6, fit.right(), fit.bottom());
            } else if (toy == null) {
                int n7 = Math.min(48, box.width() / 2);
                playerAvatar.draw(drawContext, n3 - n7 / 2, box.y() + box.height() / 3, n7);
            }
        }
        finally {
            if (toy == null) {
                drawContext.disableScissor();
            }
        }
    }

    public void drawCarried(DrawContext drawContext) {
        if (this.Z == null) {
            return;
        }
        MenuPlayerPresentation.Toy toy = this.Z.toy();
        MenuPlayerPresentation.Layout layout = this.h;
        float f = layout.scale();
        drawContext.createNewRootLayer();
        double d = Math.abs(Math.sin(toy.roll()));
        double d2 = 1.0 / (1.0 + toy.lift() * 0.9);
        MenuPlayerPreview.shadow(drawContext, (float)toy.x(), layout.floorY(), (float)((double)Math.min((float)layout.model().width() * 0.3f, f * 0.62f) * (1.0 + 0.9 * d) / (1.0 + toy.lift() * 0.5)), d2);
        double d3 = (double)this.Z.pose().ageInTicks() / 20.0;
        MenuPlayerPreview.p(drawContext, toy, f, false, d3);
        MenuPlayerPresentation.Picture picture = MenuPlayerPresentation.Picture.of(toy, f, this.v);
        this.b.carry(toy.roll(), picture.shiftX(), picture.shiftY());
        drawContext.addPlayerSkin((PlayerEntityModel)this.b, this.H, f, 0.0f, this.Z.pose().bodyYaw(), -1.0625f, picture.left(), picture.top(), picture.left() + picture.side(), picture.top() + picture.side());
        drawContext.createNewRootLayer();
        MenuPlayerPreview.p(drawContext, toy, f, true, d3);
    }

    public double accountOpacity() {
        return this.I;
    }

    public double presentationSeconds() {
        return this.g.presentationSeconds();
    }

    public boolean grabbable(double d, double d2) {
        return this.g.grabbable(d, d2);
    }

    public boolean held() {
        return this.g.held();
    }

    public void pointer(double d, double d2) {
        this.g.pointer(d, d2);
    }

    public boolean grab(double d, double d2) {
        if (!this.g.grab(d, d2)) {
            return false;
        }
        this.g.pointer(d, d2);
        return true;
    }

    public boolean release() {
        return this.g.release();
    }

    private void x(MenuPlayerPresentation.Frame frame) {
        MenuPlayerPresentation.Stage stage = frame.stage();
        if (stage == this.V) {
            return;
        }
        MenuPlayerPresentation.Toy toy = frame.toy();
        switch (stage) {
            case WALKING: {
                if (this.V != MenuPlayerPresentation.Stage.HIDDEN) break;
                BlacklistLog.info("Menu", "Account walk-on started after menu reveal; native left-facing stride", new Object[0]);
                break;
            }
            case IDLE: {
                if (this.V == MenuPlayerPresentation.Stage.TURNING) {
                    BlacklistLog.info("Menu", "Account walk-on settled; native idle and pointer tracking active", new Object[0]);
                    break;
                }
                if (this.V == MenuPlayerPresentation.Stage.SETTLING) {
                    BlacklistLog.info("Menu", "Account model back home; account switcher restored", new Object[0]);
                    break;
                }
                if (this.V == null || this.V.ordinal() <= MenuPlayerPresentation.Stage.IDLE.ordinal()) break;
                BlacklistLog.info("Menu", "Account model reset to its resting composition from {}", new Object[]{this.V});
                break;
            }
            case HELD: {
                BlacklistLog.info("Menu", "Account model picked up from {}; account switcher hidden", new Object[]{this.V});
                break;
            }
            case THROWN: {
                BlacklistLog.info("Menu", "Account model thrown at {} blocks/s, spin {} rad/s", String.format(Locale.ROOT, "%.1f", Math.hypot(toy.vx(), toy.vy())), String.format(Locale.ROOT, "%.1f", Float.valueOf(toy.spin())));
                break;
            }
            case DOWN: {
                BlacklistLog.info("Menu", "Account model knocked down at roll {} deg{}", Math.round(Math.toDegrees(toy.roll())), toy.dizzy() > 0.0f ? ", dazed" : "");
                break;
            }
            case STEADYING: {
                if (this.V != MenuPlayerPresentation.Stage.THROWN) break;
                BlacklistLog.info("Menu", "Account model landed on its feet", new Object[0]);
                break;
            }
            case RUNNING: {
                BlacklistLog.info("Menu", "Account model running home from {} px away", Math.round(Math.abs(frame.xOffset())));
                break;
            }
        }
        this.V = stage;
        BlacklistLog.debug("Menu", "Account preview: {}", new Object[]{this.V});
    }

    private void U(MinecraftClient minecraftClient, MenuPlayerPresentation.Toy toy, long l) {
        if ((double)toy.impact() < 4.5 || (double)(l - this.A) < 9.0E7) {
            return;
        }
        this.A = l;
        SoundEvent soundEvent = toy.impact() >= 12.0f ? SoundEvents.ENTITY_PLAYER_BIG_FALL : SoundEvents.ENTITY_PLAYER_SMALL_FALL;
        minecraftClient.getSoundManager().play((SoundInstance)PositionedSoundInstance.ui((SoundEvent)soundEvent, (float)1.0f, (float)((float)Math.clamp((double)(toy.impact() / 16.0f), 0.18, 0.7))));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void p(DrawContext drawContext, MenuPlayerPresentation.Toy toy, float f, boolean bl, double d) {
        if (toy.dizzy() <= 0.0f) {
            return;
        }
        double d2 = Math.cos(toy.roll());
        double d3 = Math.sin(toy.roll());
        for (int i = 0; i < 3; ++i) {
            double d4 = d * 4.2 + (double)i * Math.PI * 2.0 / 3.0;
            double d5 = Math.sin(d4);
            if (d5 > 0.0 != bl) continue;
            double d6 = Math.cos(d4) * 0.42;
            double d7 = -0.99 + d5 * 0.08;
            float f2 = (float)(toy.x() + (d6 * d2 - d7 * d3) * (double)f);
            float f3 = (float)(toy.y() + (d6 * d3 + d7 * d2) * (double)f);
            float f4 = (float)((double)f * (0.13 + 0.03 * d5) / 64.0);
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate(f2, f3);
                drawContext.getMatrices().rotate((float)(d * 3.0 + (double)i));
                drawContext.getMatrices().scale(f4, f4);
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), -32, -32, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, ColorUtil.alpha(-855310, (double)toy.dizzy() * (0.75 + 0.25 * d5)));
                continue;
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }
    }

    private boolean X(MinecraftClient minecraftClient) {
        int n = PostEffects.resourceGeneration;
        if (this.U == n) {
            return false;
        }
        if (this.F == n && this.P != null) {
            return true;
        }
        try {
            LoadedEntityModels loadedEntityModels = minecraftClient.getLoadedEntityModels();
            this.P = new MenuPlayerModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER));
            this.n = new MenuPlayerModel(loadedEntityModels.getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")), true);
            this.p = new PlayerCapeModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER_CAPE));
            this.F = n;
            BlacklistLog.info("Menu", "Account skin preview ready; native wide/slim models and cape, resource generation {}", n);
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.n = null;
            this.P = null;
            this.p = null;
            this.U = n;
            BlacklistLog.error("Menu", "Account model bake failed; showing the account portrait until reopen or resource reload", runtimeException);
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void shadow(DrawContext drawContext, float f, int n, float f2, double d) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, (float)n);
            drawContext.getMatrices().scale(1.0f, 0.13f);
            for (int i = 8; i >= 1; --i) {
                Render2D.circle(drawContext, 0, 0, Math.max(1, Math.round(f2 * (float)i / 8.0f)), ColorUtil.fade(0x6989898, d));
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public void replay() {
        this.g.replay();
    }

    public void release(boolean bl) {
        this.n = null;
        this.P = null;
        this.p = null;
        this.Z = null;
        this.b = null;
        this.U = -1;
        this.F = -1;
        this.g.dismiss(bl);
    }
}

