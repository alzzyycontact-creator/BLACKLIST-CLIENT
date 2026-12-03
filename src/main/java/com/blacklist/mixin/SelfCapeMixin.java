/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.equipment.EquipmentModel$LayerType
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.feature.CapeFeatureRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.Wings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={CapeFeatureRenderer.class})
public class SelfCapeMixin {
    @WrapOperation(method={"method_4177(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/PlayerEntityRenderState;FF)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/feature/CapeFeatureRenderer;hasCustomModelForLayer(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;)Z")})
    private boolean i(CapeFeatureRenderer capeFeatureRenderer, ItemStack itemStack, EquipmentModel$LayerType layerType, Operation<Boolean> operation, @Local(argsOnly=true) PlayerEntityRenderState playerEntityRenderState) {
        return (Boolean)operation.call(new Object[]{capeFeatureRenderer, itemStack, layerType}) != false && (layerType != EquipmentModel$LayerType.field_54127 || !Wings.replacesElytra((BipedEntityRenderState)playerEntityRenderState));
    }

    @Inject(method={"method_4177(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/PlayerEntityRenderState;FF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void cape(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, PlayerEntityRenderState playerEntityRenderState, float f, float f2, CallbackInfo callbackInfo) {
        if (SelfVisuals.replacesCape(playerEntityRenderState)) {
            callbackInfo.cancel();
        }
    }
}

