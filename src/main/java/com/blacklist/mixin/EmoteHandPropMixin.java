/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.state.ArmedEntityRenderState
 *  net.minecraft.client.render.item.ItemRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Arm
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.render.entity.feature.FeatureRenderer
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.EntityModel
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.Emotes;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.YartRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HeldItemFeatureRenderer.class})
public abstract class EmoteHandPropMixin {
    @Inject(method={"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ArmedEntityRenderState;FF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$handProp(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, ArmedEntityRenderState armedEntityRenderState, float f, float f2, CallbackInfo callbackInfo) {
        EntityModel entityModel;
        PlayerEntityRenderState playerEntityRenderState;
        block5: {
            block4: {
                if (!(armedEntityRenderState instanceof PlayerEntityRenderState)) break block4;
                playerEntityRenderState = (PlayerEntityRenderState)armedEntityRenderState;
                entityModel = ((FeatureRenderer)(Object)this).getContextModel();
                if (entityModel instanceof PlayerEntityModel) break block5;
            }
            return;
        }
        PlayerEntityModel playerEntityModel = (PlayerEntityModel)entityModel;
        if (Emotes.handProp(playerEntityModel, playerEntityRenderState, matrixStack, orderedRenderCommandQueue, n)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$hitProp(ArmedEntityRenderState armedEntityRenderState, ItemRenderState itemRenderState, ItemStack itemStack, Arm arm, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        EntityModel entityModel;
        PlayerEntityRenderState playerEntityRenderState;
        block8: {
            block7: {
                if (!(armedEntityRenderState instanceof PlayerEntityRenderState)) break block7;
                playerEntityRenderState = (PlayerEntityRenderState)armedEntityRenderState;
                entityModel = ((FeatureRenderer)(Object)this).getContextModel();
                if (entityModel instanceof PlayerEntityModel) break block8;
            }
            return;
        }
        PlayerEntityModel playerEntityModel = (PlayerEntityModel)entityModel;
        try {
            if (YartRenderer.submitArm(playerEntityModel, playerEntityRenderState, arm, matrixStack, orderedRenderCommandQueue, n)) {
                callbackInfo.cancel();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("Yart", "Hit prop submission failed; held items stay visible", runtimeException);
        }
    }
}

