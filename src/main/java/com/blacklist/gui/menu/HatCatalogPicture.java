/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.RenderLayers
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.render.OverlayTexture
 *  net.minecraft.client.render.entity.model.LoadedEntityModels
 *  net.minecraft.client.render.entity.model.EntityModelLayers
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.entity.player.PlayerSkinType
 *  net.minecraft.client.gui.ScreenRect
 *  net.minecraft.entity.player.SkinTextures
 *  net.minecraft.client.render.entity.model.PlayerCapeModel
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix3x2fc
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector2f
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.HatCatalogSlot;
import com.blacklist.gui.menu.MenuCosmetics;
import com.blacklist.gui.menu.MenuPlayerModel;
import com.blacklist.gui.menu.MenuPlayerPresentation;
import com.blacklist.gui.menu.MenuPlayerPreview;
import com.blacklist.gui.menu.PlayerAvatar;
import com.blacklist.loader.Headwear;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.roblox.KorbloxLook;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector2f;

public final class HatCatalogPicture {
    private static final int q = 0xF000F0;
    private static final float B = 0.101f;
    private static final float S = (float)Math.toRadians(-32.0);
    private static final float o = (float)Math.toRadians(-24.0);
    private static final double u = 0.4;
    private static final double k = 0.5;
    private static final int r = 26;
    private final PlayerAvatar p = new PlayerAvatar();
    private final MenuCosmetics K = new MenuCosmetics();
    private final List<MenuPlayerModel> Y = new ArrayList<MenuPlayerModel>();
    private final List<Headwear.MenuWearer> X = new ArrayList<Headwear.MenuWearer>();
    private final long t = System.nanoTime();
    private MenuPlayerModel H;
    private MenuPlayerModel U;
    private PlayerCapeModel j;
    private int E = -1;
    private int a = -1;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean draw(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, float f, List<ChinaHat.Preview> list, List<HatCatalogSlot> list2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n9 = list2.stream().mapToInt(HatCatalogSlot::index).max().orElse(-1) + 1;
        if (n3 <= n || n4 <= n2 || !this.r(minecraftClient, n9)) {
            return false;
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        ScreenRect screenRect = new ScreenRect(n, n2, n3 - n, n4 - n2).transform((Matrix3x2fc)matrix3x2fStack);
        if (screenRect.width() <= 0 || screenRect.height() <= 0) {
            return false;
        }
        float f2 = matrix3x2fStack.m00();
        double d = (double)(System.nanoTime() - this.t) / 1.0E9;
        SkinTextures skinTextures = MenuCosmetics.appearance(minecraftClient.getGameProfile().id(), this.p.skin());
        MenuPlayerModel menuPlayerModel = skinTextures.model() == PlayerSkinType.SLIM ? this.U : this.H;
        Identifier identifier = skinTextures.body().texturePath();
        List<ChinaHat.Preview> list3 = list.stream().map(preview -> HatCatalogPicture.V(preview, 0.5)).toList();
        double d2 = MenuCosmetics.rise(list3, null);
        double d3 = 0.62;
        for (ChinaHat.Preview preview2 : list3) {
            d3 = Math.max(d3, HatCatalogPicture.U(preview2) + 0.05);
        }
        float f3 = (float)Math.max(1.0, Math.min((double)(n8 - 34) / (2.101 + d2 + 0.04), (double)(n7 - 12) / (2.0 * d3)));
        float f4 = f3 * f2;
        Vector2f vector2f = matrix3x2fStack.transformPosition((float)n5 + (float)n7 / 2.0f, (float)(n6 + n8 - 26), new Vector2f());
        float f5 = (float)screenRect.getLeft() + (float)screenRect.width() / 2.0f;
        float f6 = (vector2f.x - f5) / f4;
        float f7 = (vector2f.y - (float)screenRect.getBottom()) / f4 + 0.101f;
        MenuPlayerPreview.shadow(drawContext, (float)n5 + (float)n7 / 2.0f, n6 + n8 - 26, Math.min((float)n7 * 0.3f, f3 * 0.62f), 1.0);
        MenuPlayerPresentation.Pose pose = new MenuPlayerPresentation.Pose(f, 0.0f, 0.0f, 0.0f, 0.0f, (float)(d * 20.0));
        menuPlayerModel.pose(pose);
        menuPlayerModel.carry(0.0f, f6, f7);
        HeadlessKorblox headlessKorblox = HeadlessKorblox.getInstance();
        KorbloxLook korbloxLook = MenuCosmetics.korblox();
        if (korbloxLook != null && !HeadlessKorblox.prepareLeg()) {
            korbloxLook = null;
        }
        menuPlayerModel.cosmetics(this.K.frame(MenuCosmetics.cape(skinTextures), list3, null, headlessKorblox != null && headlessKorblox.previewHeadless() || list3.stream().anyMatch(ChinaHat.Preview::hidesHead), korbloxLook, pose, this.j));
        ArrayList<Placed> arrayList = new ArrayList<Placed>(list2.size());
        for (HatCatalogSlot hatCatalogSlot : list2) {
            ChinaHat.Preview preview3 = HatCatalogPicture.V(hatCatalogSlot.hat(), 0.4);
            double d4 = Math.max(0.0, preview3.rise());
            double d5 = HatCatalogPicture.U(preview3);
            double d6 = Math.min((double)(hatCatalogSlot.height() - 6) / (0.5 + d4 + 0.06), (double)(hatCatalogSlot.width() - 8) / (2.0 * Math.max(0.3, d5) + 0.04));
            Vector2f vector2f2 = matrix3x2fStack.transformPosition((float)hatCatalogSlot.x() + (float)hatCatalogSlot.width() / 2.0f, (float)hatCatalogSlot.y() + (float)hatCatalogSlot.height() / 2.0f - hatCatalogSlot.lift(), new Vector2f());
            float f8 = (float)(d6 / (double)f3);
            Matrix4f matrix4f = new Matrix4f().translate((vector2f2.x - f5) / f4 - f6, (vector2f2.y - (float)screenRect.getBottom()) / f4 - f7, 0.0f).scale(f8).rotateX(o).rotateY(S).translate(0.0f, (float)((0.5 + d4) / 2.0), 0.0f);
            MenuPlayerModel menuPlayerModel2 = this.Y.get(hatCatalogSlot.index());
            menuPlayerModel2.head().visible = !preview3.hidesHead();
            arrayList.add(new Placed(matrix4f, menuPlayerModel2, preview3, this.X.get(hatCatalogSlot.index())));
        }
        menuPlayerModel.extra(arrayList.isEmpty() ? null : (matrix4fc, immediate) -> HatCatalogPicture.K(matrix4fc, immediate, arrayList, identifier, d));
        drawContext.enableScissor(n, n2, n3, n4);
        try {
            drawContext.addPlayerSkin((PlayerEntityModel)menuPlayerModel, identifier, f4, 0.0f, f, -1.0625f, screenRect.getLeft(), screenRect.getTop(), screenRect.getRight(), screenRect.getBottom());
        }
        finally {
            drawContext.disableScissor();
        }
        return true;
    }

    private static void K(Matrix4fc matrix4fc, VertexConsumerProvider.Immediate immediate, List<Placed> list, Identifier identifier, double d) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.peek().getPositionMatrix().set(matrix4fc);
        for (Placed placed : list) {
            ModelPart modelPart = placed.head().head();
            MatrixStack matrixStack2 = new MatrixStack();
            matrixStack2.peek().multiplyPositionMatrix((Matrix4fc)new Matrix4f(matrix4fc).mul((Matrix4fc)placed.local()));
            if (modelPart.visible) {
                modelPart.render(matrixStack2, immediate.getBuffer(RenderLayers.entityTranslucent((Identifier)identifier)), 0xF000F0, OverlayTexture.DEFAULT_UV);
                immediate.draw();
            }
            MatrixStack matrixStack3 = new MatrixStack();
            matrixStack3.peek().getPositionMatrix().set((Matrix4fc)placed.local());
            modelPart.applyTransform(matrixStack3);
            MenuCosmetics.Recorder recorder = new MenuCosmetics.Recorder();
            MenuCosmetics.hats(recorder, placed.local(), matrixStack3.peek().getPositionMatrix(), List.of(placed.hat()), d, placed.wearer());
            recorder.submit(immediate, matrixStack);
        }
    }

    private static ChinaHat.Preview V(ChinaHat.Preview preview, double d) {
        ChinaHat.HornLook hornLook = preview.horns();
        if (hornLook == null) {
            return preview;
        }
        ChinaHat.HornLook hornLook2 = new ChinaHat.HornLook(hornLook.horn(), hornLook.fire(), hornLook.core(), hornLook.size() * d, hornLook.heat(), hornLook.style());
        ChinaHat chinaHat = ChinaHat.getInstance();
        double d2 = chinaHat == null ? 0.0 : chinaHat.menuHornsRise(preview.radius(), hornLook2.size(), hornLook2.heat());
        return new ChinaHat.Preview(false, preview.radius(), d2, 0.0, preview.top(), preview.rim(), false, null, hornLook2);
    }

    private static double U(ChinaHat.Preview preview) {
        ChinaHat chinaHat = ChinaHat.getInstance();
        return chinaHat == null ? preview.radius() : chinaHat.menuHalfWidth(preview);
    }

    private boolean r(MinecraftClient minecraftClient, int n) {
        int n2 = PostEffects.resourceGeneration;
        if (this.a == n2) {
            return false;
        }
        try {
            LoadedEntityModels loadedEntityModels = minecraftClient.getLoadedEntityModels();
            if (this.E != n2 || this.H == null) {
                this.Y.clear();
                this.H = new MenuPlayerModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER));
                this.U = new MenuPlayerModel(loadedEntityModels.getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")), true);
                this.j = new PlayerCapeModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER_CAPE));
                this.E = n2;
                BlacklistLog.info("Hats", "Catalog picture ready; account body and card heads, resource generation {}", n2);
            }
            while (this.Y.size() < n) {
                this.Y.add(new MenuPlayerModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER)));
            }
            for (int i = 0; i < n; ++i) {
                Headwear.MenuWearer menuWearer = i < this.X.size() ? this.X.get(i) : null;
                Headwear.MenuWearer menuWearer2 = MenuCosmetics.wearer(menuWearer, i + 1);
                if (i < this.X.size()) {
                    this.X.set(i, menuWearer2);
                    continue;
                }
                this.X.add(menuWearer2);
            }
            return true;
        }
        catch (RuntimeException runtimeException) {
            this.U = null;
            this.H = null;
            this.j = null;
            this.Y.clear();
            this.a = n2;
            BlacklistLog.error("Hats", "Catalog picture bake failed; cards show names only until reopen or resource reload", runtimeException);
            return false;
        }
    }

    private record Placed(Matrix4f local, MenuPlayerModel head, ChinaHat.Preview hat, Headwear.MenuWearer wearer) {
    }
}

