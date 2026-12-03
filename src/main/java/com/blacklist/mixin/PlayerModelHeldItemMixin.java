/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.util.Arm
 *  net.minecraft.client.render.entity.model.ModelWithArms
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.PlayerModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.util.Arm;
import net.minecraft.client.render.entity.model.ModelWithArms;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={HeldItemFeatureRenderer.class})
public class PlayerModelHeldItemMixin {
    @Redirect(method={"renderItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/model/ModelWithArms;setArmAngle(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/util/Arm;Lnet/minecraft/client/util/math/MatrixStack;)V")})
    private void blacklistPlayerModelHand(ModelWithArms<EntityRenderState> modelWithArms, EntityRenderState entityRenderState, Arm arm, MatrixStack matrixStack) {
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null && playerModel.handPose(entityRenderState, arm, matrixStack)) {
            return;
        }
        modelWithArms.setArmAngle(entityRenderState, arm, matrixStack);
    }
}

