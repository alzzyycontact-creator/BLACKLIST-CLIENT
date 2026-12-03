/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.ItemEntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.ItemEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.render.ItemGroundState;
import com.blacklist.render.ItemPhysicPose;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemEntityRenderer.class})
public abstract class ItemPhysicMixin {
    @Inject(method={"method_62470(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklist$extractGround(ItemEntity itemEntity, ItemEntityRenderState itemEntityRenderState, float f, CallbackInfo callbackInfo) {
        ((ItemGroundState)itemEntityRenderState).blacklist$setGrounded(itemEntity.isOnGround());
        ((ItemGroundState)itemEntityRenderState).blacklist$setFloating(!itemEntity.isOnGround() && itemEntity.isTouchingWater());
    }

    @Inject(method={"method_3996(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/ItemEntityRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/Box;)V")})
    private void blacklist$applyPose(ItemEntityRenderState itemEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
        ItemPhysicPose.apply(itemEntityRenderState, matrixStack, cameraRenderState);
    }

    @Mixin(value={ItemEntityRenderState.class})
    public static abstract class State
    implements ItemGroundState {
        @Unique
        private boolean V;
        @Unique
        private boolean C;

        @Override
        public void blacklist$setGrounded(boolean bl) {
            this.V = bl;
        }

        @Override
        public boolean blacklist$isGrounded() {
            return this.V;
        }

        @Override
        public void blacklist$setFloating(boolean bl) {
            this.C = bl;
        }

        @Override
        public boolean blacklist$isFloating() {
            return this.C;
        }
    }
}

