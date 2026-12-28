/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.RenderLayers
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.BipedEntityModel
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.util.math.RotationAxis
 *  org.joml.Quaternionfc
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.menu.MenuCosmetics;
import com.blacklist.gui.menu.MenuPlayerPresentation;
import com.blacklist.module.modules.render.Boobs;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class MenuPlayerModel
extends PlayerEntityModel {
    private final BipedEntityModel<BipedEntityRenderState> G;
    private final ModelPart V;
    private final ModelPart W;
    private final ModelPart Y;
    private final ModelPart K;
    private final ModelPart U;
    private final ModelPart J;
    private final PlayerEntityRenderState O = new PlayerEntityRenderState();
    private MenuCosmetics.Frame L;
    private MenuCosmetics.Extra T;
    private float A;
    private float Z;
    private float b;
    private Object B;
    private boolean menuEmote;

    public MenuPlayerModel(ModelPart modelPart) {
        this(modelPart, false);
    }

    public MenuPlayerModel(ModelPart modelPart, boolean bl) {
        super(modelPart, bl);
        this.G = new BipedEntityModel<BipedEntityRenderState>(modelPart, RenderLayers::entityTranslucent);
        this.V = modelPart.getChild("head");
        this.W = modelPart.getChild("body");
        this.Y = modelPart.getChild("right_arm");
        this.K = modelPart.getChild("left_arm");
        this.U = modelPart.getChild("right_leg");
        this.J = modelPart.getChild("left_leg");
    }

    public void pose(MenuPlayerPresentation.Pose pose) {
        this.pose(pose, null);
    }

    public void pose(MenuPlayerPresentation.Pose pose, MenuPlayerPresentation.Limbs limbs) {
        this.O.age = pose.ageInTicks();
        this.O.limbSwingAnimationProgress = pose.walkPosition();
        this.O.limbSwingAmplitude = pose.walkSpeed();
        this.O.relativeHeadYaw = (float)Math.toDegrees(pose.headYaw());
        this.O.pitch = (float)Math.toDegrees(pose.headPitch());
        this.O.isInSneakingPose = limbs != null && limbs.crouch();
        MenuCosmetics.capePose(this.O, pose);
        ((com.blacklist.cosmetic.WalkModelState)(Object)this).blacklistRestoreWalkRig();
        this.G.setAngles((BipedEntityRenderState)this.O);
        this.menuEmote = false;
        if (limbs == null || limbs.weight() <= 0.0f) {
            return;
        }
        float f = limbs.weight();
        MenuPlayerModel.J(this.Y, limbs.rightArmX(), limbs.rightArmZ(), f);
        MenuPlayerModel.J(this.K, limbs.leftArmX(), limbs.leftArmZ(), f);
        MenuPlayerModel.J(this.U, limbs.rightLegX(), limbs.rightLegZ(), f);
        MenuPlayerModel.J(this.J, limbs.leftLegX(), limbs.leftLegZ(), f);
        this.V.roll += limbs.headRoll() * f;
    }

    public void previewEmote() {
        this.menuEmote = MenuEmotePreview.apply(this.G);
        if (this.menuEmote) {
            float[] bends = com.blacklist.render.emote.EmotePose.bends(MenuEmotePreview.sample(), 1.0f);
            if (bends != null) ((com.blacklist.cosmetic.WalkModelState)(Object)this).blacklistApplyJoints(bends, this.O);
        }
    }

    private static void J(ModelPart modelPart, float f, float f2, float f3) {
        modelPart.pitch += (f - modelPart.pitch) * f3;
        modelPart.roll += (f2 - modelPart.roll) * f3;
    }

    public void carry(float f, float f2, float f3) {
        this.A = f;
        this.Z = f2;
        this.b = f3;
    }

    public void carry(MatrixStack matrixStack) {
        if (this.menuEmote) MenuEmotePreview.body(matrixStack);
        if (this.A == 0.0f && this.Z == 0.0f && this.b == 0.0f) {
            return;
        }
        matrixStack.translate(this.Z, this.b, 0.0f);
        matrixStack.multiply((Quaternionfc)RotationAxis.POSITIVE_Z.rotation(this.A), 0.0f, -1.251f, 0.0f);
    }

    public boolean hasMenuEmote() { return this.menuEmote; }

    public PlayerEntityRenderState state() {
        return this.O;
    }

    ModelPart head() {
        return this.V;
    }

    ModelPart body() {
        return this.W;
    }

    ModelPart rightLeg() {
        return this.U;
    }

    ModelPart leftLeg() {
        return this.J;
    }

    void cosmetics(MenuCosmetics.Frame frame) {
        this.L = frame;
        this.V.visible = true;
        this.U.visible = true;
        this.J.visible = true;
        this.B = Boobs.preview(this.W, this.U, this.J, this.O, this.B);
        boolean nativeBody=!MenuModelExtras.replacement();
        for(ModelPart part:java.util.List.of(this.V,this.W,this.Y,this.K,this.U,this.J,this.hat,this.jacket,this.leftSleeve,this.rightSleeve,this.leftPants,this.rightPants)) part.visible=nativeBody;
    }

    MenuCosmetics.Frame cosmetics() {
        return this.L;
    }

    void extra(MenuCosmetics.Extra extra) {
        this.T = extra;
    }

    MenuCosmetics.Extra extra() {
        return this.T;
    }
}

