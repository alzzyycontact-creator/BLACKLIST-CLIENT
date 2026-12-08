/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.Poses
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderBatch
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.w3;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.Poses;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderBatch;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.player.PlayerSkinType;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class gq {
    private PlayerEntityModel j;
    private PlayerEntityModel o;
    private int F = -1;

    public void clear() {
        this.o = null;
        this.j = null;
        this.F = -1;
    }

    public void prepare() {
        if (this.F == PostEffects.resourceGeneration && this.j != null) {
            return;
        }
        LoadedEntityModels loadedEntityModels = MinecraftClient.getInstance().getLoadedEntityModels();
        this.j = new PlayerEntityModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER), false);
        this.o = new PlayerEntityModel(loadedEntityModels.getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")), true);
        this.F = PostEffects.resourceGeneration;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void i(PlayerEntityRenderState playerEntityRenderState, w3 w32, w3.n[] nArray, Vec3d vec3d, MatrixStack matrixStack, RenderBatch renderBatch, int n2, boolean bl) {
        if (this.F != PostEffects.resourceGeneration || this.j == null) {
            return;
        }
        boolean bl2 = playerEntityRenderState.skinTextures.model() == PlayerSkinType.SLIM;
        PlayerEntityModel playerEntityModel = bl2 ? this.o : this.j;
        for (ModelPart modelPart : playerEntityModel.getRootPart().traverse()) {
            modelPart.resetTransform();
            modelPart.visible = true;
        }
        playerEntityModel.hat.visible = playerEntityRenderState.hatVisible;
        playerEntityModel.jacket.visible = playerEntityRenderState.jacketVisible;
        playerEntityModel.leftSleeve.visible = playerEntityRenderState.leftSleeveVisible;
        playerEntityModel.rightSleeve.visible = playerEntityRenderState.rightSleeveVisible;
        playerEntityModel.leftPants.visible = playerEntityRenderState.leftPantsLegVisible;
        playerEntityModel.rightPants.visible = playerEntityRenderState.rightPantsLegVisible;
        ModelPart[] ModelPartArray = new ModelPart[]{playerEntityModel.head, playerEntityModel.body, playerEntityModel.rightArm, playerEntityModel.leftArm, playerEntityModel.rightLeg, playerEntityModel.leftLeg};
        for (int i2 = 0; i2 < nArray.length; ++i2) {
            w3.n n3 = nArray[i2];
            if (n3.f() <= 0.001 || n3.b() <= 0.001 || n3.j() >= 1.0) continue;
            matrixStack.push();
            try {
                gq.s(matrixStack, n3, w32.u, i2, bl2, vec3d);
                ModelVisualRenderer.drawKillPart((ModelPart)ModelPartArray[i2], (MatrixStack)matrixStack, (RenderBatch)renderBatch, (Identifier)playerEntityRenderState.skinTextures.body().texturePath(), (int)n2, (double)n3.f(), (double)n3.j(), (boolean)bl);
                continue;
            }
            finally {
                matrixStack.pop();
            }
        }
    }

    public static void s(MatrixStack matrixStack, w3.n n2, double d2, int n3, boolean bl, Vec3d vec3d) {
        matrixStack.translate(n2.W().x - vec3d.x, n2.W().y - vec3d.y, n2.W().z - vec3d.z);
        if (n2.z() != null) {
            Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)n2.z());
        } else {
            Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)new Quaternionf().rotateY((float)(Math.PI - d2)).rotateXYZ((float)n2.v(), (float)n2.y(), (float)n2.L()));
        }
        float f2 = (float)(0.9375 * n2.b());
        if (n2.n() == null) {
            matrixStack.scale(-f2, -f2, f2);
        } else {
            matrixStack.scale((float)((double)(-f2) * n2.n().x), (float)((double)(-f2) * n2.n().y), (float)((double)f2 * n2.n().z));
        }
        matrixStack.translate(-w3.t(n3, bl) / 16.0, -w3.V[n3][1] / 16.0, 0.0);
    }
}

