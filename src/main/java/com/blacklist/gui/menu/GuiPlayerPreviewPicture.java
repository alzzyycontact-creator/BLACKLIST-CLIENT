package com.blacklist.gui.menu;

import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fc;

/**
 * Compact interactive 3D player & cosmetics showcase renderer for the modern ClickGUI.
 */
public final class GuiPlayerPreviewPicture {
    private final PlayerAvatar avatar = new PlayerAvatar();
    private final MenuCosmetics cosmetics = new MenuCosmetics();
    private MenuPlayerModel wideModel;
    private MenuPlayerModel slimModel;
    private PlayerCapeModel capeModel;
    private int readyGeneration = -1;
    private int failedGeneration = -1;
    private float bodyYaw = -22.0f;

    public float bodyYaw() {
        return this.bodyYaw;
    }

    public void setBodyYaw(float yaw) {
        this.bodyYaw = yaw;
    }

    public void addBodyYaw(float deltaDegrees) {
        this.bodyYaw = wrapDegrees(this.bodyYaw + deltaDegrees);
    }

    public void resetBodyYaw() {
        this.bodyYaw = -22.0f;
    }

    public void draw(DrawContext context, int x, int y, int width, int height, double mouseX, double mouseY, int accentColor) {
        if (width < 20 || height < 32) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return;
        }
        List<ChinaHat.Preview> hats = MenuCosmetics.hats();
        com.blacklist.module.modules.render.PlayerModel playerModel = com.blacklist.module.modules.render.PlayerModel.getInstance();
        if (playerModel != null && playerModel.previewCharacter() != null) {
            ChinaHat.Preview playerHat = playerModel.hatPreview();
            hats = playerHat == null ? List.of() : List.of(playerHat);
        }
        Wings.Preview wings = MenuCosmetics.wings();
        double rise = MenuCosmetics.rise(hats, wings);
        double halfSpan = MenuCosmetics.halfSpan(hats, wings);

        int padX = 3;
        int padTop = 4;
        int padBottom = 6;
        int innerW = Math.max(16, width - padX * 2);
        int innerH = Math.max(24, height - padTop - padBottom);
        int centerX = x + width / 2;
        int floorY = y + height - padBottom - 2;

        drawPedestal(context, centerX, floorY, Math.min(innerW * 0.36f, 30.0f), accentColor);

        float ageInTicks = (float) ((System.nanoTime() / 1_000_000L) % 360_000L) / 50.0f;
        float dx = (float) (mouseX - centerX);
        float dy = (float) (mouseY - (y + height * 0.48));
        float headYawRad = PreviewLook.yaw(dx, this.bodyYaw);
        float headPitchRad = PreviewLook.pitch(dy);
        MenuPlayerPresentation.Pose pose = new MenuPlayerPresentation.Pose(
                this.bodyYaw, headYawRad, headPitchRad, 0.0f, 0.0f, ageInTicks);

        context.enableScissor(x + 1, y + 1, x + width - 1, y + height - 1);
        try {
            if (ensureModels(client)) {
                SkinTextures skin = MenuCosmetics.appearance(client.getGameProfile().id(), this.avatar.skin());
                MenuPlayerModel model = skin.model() == PlayerSkinType.SLIM ? this.slimModel : this.wideModel;
                model.pose(pose, null);
                model.previewEmote();
                model.cosmetics(this.cosmetics.frame(
                        MenuCosmetics.cape(skin), hats, wings, pose, this.capeModel));
                model.carry(0.0f, 0.0f, 0.0f);

                // Transform logical GUI coordinates into screen-space coordinates for addPlayerSkin
                ScreenRect stageRect = new ScreenRect(x + padX, y + padTop, innerW, innerH)
                        .transform((Matrix3x2fc) context.getMatrices());
                if (stageRect.width() > 4 && stageRect.height() > 8) {
                    // addPlayerSkin clips to the rect it is given, and the model is anchored
                    // at -1.02 blocks with the feet below that. Sizing purely off the stage
                    // height made the model taller than the card, so the scissor cut it off at
                    // roughly one block. Reserve the headroom the anchor and the hat rise need.
                    double effectiveBlocksTall = 2.25 + Math.max(0, rise);
                    double anchorBlocks = 1.02;
                    double headroomBlocks = 0.35 + Math.max(0, rise);
                    double totalBlocks = effectiveBlocksTall + anchorBlocks + headroomBlocks;
                    var replacement=com.blacklist.module.modules.render.PlayerModel.getInstance();
                    if(replacement!=null&&replacement.previewCharacter()!=null) totalBlocks=Math.max(totalBlocks,2.25*replacement.previewScale()+1.35);
                    float screenScale = PreviewBounds.scale(stageRect.width(), stageRect.height(), totalBlocks, halfSpan, MenuModelExtras.sideSpan());
                    context.addPlayerSkin(
                            (PlayerEntityModel) model,
                            skin.body().texturePath(),
                            screenScale,
                            0.0f,
                            this.bodyYaw,
                            -1.02f,
                            stageRect.getLeft(),
                            stageRect.getTop(),
                            stageRect.getRight(),
                            stageRect.getBottom());
                }
            } else {
                int portrait = Math.min(36, Math.min(innerW, innerH) / 2);
                this.avatar.draw(context, centerX - portrait / 2, y + (height - portrait) / 2, portrait);
            }
        } finally {
            context.disableScissor();
        }
    }

    private static void drawPedestal(DrawContext context, int cx, int cy, float radius, int accent) {
        int r1 = Math.max(8, Math.round(radius));
        int r2 = Math.max(5, Math.round(radius * 0.68f));
        context.getMatrices().pushMatrix();
        try {
            context.getMatrices().translate((float) cx, (float) cy);
            context.getMatrices().scale(1.0f, 0.28f);
            Render2D.circle(context, 0, 0, r1 + 4, ColorUtil.alpha(accent, 0.12));
            Render2D.circle(context, 0, 0, r1, ColorUtil.alpha(accent, 0.28));
            Render2D.circle(context, 0, 0, r2, ColorUtil.alpha(0xFF0A0B12, 0.72));
        } finally {
            context.getMatrices().popMatrix();
        }
    }

    private boolean ensureModels(MinecraftClient client) {
        int gen = PostEffects.resourceGeneration;
        if (this.failedGeneration == gen) {
            return false;
        }
        if (this.readyGeneration == gen && this.wideModel != null) {
            return true;
        }
        try {
            LoadedEntityModels loaded = client.getLoadedEntityModels();
            this.wideModel = new MenuPlayerModel(loaded.getModelPart(EntityModelLayers.PLAYER));
            this.slimModel = new MenuPlayerModel(
                    loaded.getModelPart(new EntityModelLayer(Identifier.ofVanilla("player_slim"), "main")), true);
            this.capeModel = new PlayerCapeModel(loaded.getModelPart(EntityModelLayers.PLAYER_CAPE));
            this.readyGeneration = gen;
            return true;
        } catch (RuntimeException ex) {
            this.wideModel = null;
            this.slimModel = null;
            this.capeModel = null;
            this.failedGeneration = gen;
            return false;
        }
    }

    private static float wrapDegrees(float deg) {
        float w = deg % 360.0f;
        if (w >= 180.0f) {
            w -= 360.0f;
        }
        if (w < -180.0f) {
            w += 360.0f;
        }
        return w;
    }
}
