/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.util.Arm
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.cosmetic;

import com.blacklist.cosmetic.WalkModelState;
import com.blacklist.cosmetic.WalkRig;
import com.blacklist.cosmetic.WalkStyle;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Arm;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityModel.class})
public abstract class WalkPlayerModelMixin
implements WalkModelState {
    @Unique
    private WalkRig s;

    @Override
    @Unique
    public void blacklistRestoreWalkRig() {
        if (this.s != null) {
            this.s.restore();
        }
    }

    @Override
    @Unique
    public void blacklistApplyJoints(float[] fArray, PlayerEntityRenderState playerEntityRenderState) {
        if (this.s == null) {
            this.s = new WalkRig((PlayerEntityModel)(Object)this);
        }
        this.s.apply(fArray, playerEntityRenderState);
    }

    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"}, at={@At(value="HEAD")})
    private void blacklistRestoreWalk(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
        if (this.s != null) {
            this.s.restore();
        }
    }

    @Inject(method={"setArmAngle(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/util/Arm;Lnet/minecraft/client/util/math/MatrixStack;)V"}, at={@At(value="RETURN")})
    private void blacklistWalkHand(PlayerEntityRenderState playerEntityRenderState, Arm arm, MatrixStack matrixStack, CallbackInfo callbackInfo) {
        if (this.s != null) {
            this.s.hand(arm, matrixStack);
        }
    }

    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"}, at={@At(value="TAIL")})
    private void blacklistWalkPose(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
        WalkStyle walkStyle = WalkStyle.getInstance();
        if (walkStyle == null) {
            return;
        }
        PlayerEntityModel playerEntityModel = (PlayerEntityModel)(Object)this;
        float[] fArray = walkStyle.pose(playerEntityModel, playerEntityRenderState);
        if (fArray == null) {
            return;
        }
        if (this.s == null) {
            this.s = new WalkRig(playerEntityModel);
        }
        this.s.apply(fArray, playerEntityRenderState);
    }
}

