/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.client.render.item.ItemRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.SwingAnimationType
 *  net.minecraft.util.Hand
 *  net.minecraft.util.Arm
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.render.item.HeldItemRenderer
 *  net.minecraft.item.ItemDisplayContext
 *  net.minecraft.component.DataComponentTypes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.control.Swings;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.render.HandPlacement;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.effect.weapon.WeaponTrailRenderer;
import com.blacklist.render.emote.YartView;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.SwingAnimationType;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HeldItemRenderer.class})
public class HeldItemRendererMixin {
    @Unique
    private float J;
    @Unique
    private float R;
    @Unique
    private Hand m = Hand.MAIN_HAND;

    @Inject(method={"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"}, at={@At(value="HEAD")})
    private void blacklistItemScale(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        Animations animations;
        matrixStack.push();
        if (!itemDisplayContext.isFirstPerson() || livingEntity != MinecraftClient.getInstance().player) {
            return;
        }
        ViewModel viewModel = ViewModel.getInstance();
        if (viewModel != null && viewModel.isRuntimeActive()) {
            viewModel.shapeItem(matrixStack, this.m, itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
        }
        if ((animations = Animations.getInstance()) != null && !itemStack.isEmpty() && !itemStack.contains(DataComponentTypes.MAP_ID)) {
            animations.itemSpin(matrixStack);
        }
    }

    @Inject(method={"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"}, at={@At(value="RETURN")})
    private void blacklistRestoreItemScale(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        matrixStack.pop();
    }

    @Redirect(method={"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/item/ItemRenderState;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;III)V")})
    private void blacklistHeldMaterial(ItemRenderState itemRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, int n2, int n3, LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, MatrixStack matrixStack2, OrderedRenderCommandQueue orderedRenderCommandQueue2, int n4) {
        OrderedRenderCommandQueue orderedRenderCommandQueue3;
        OrderedRenderCommandQueue orderedRenderCommandQueue4 = orderedRenderCommandQueue3 = itemDisplayContext.isFirstPerson() && livingEntity == MinecraftClient.getInstance().player ? ModelVisualRenderer.firstPersonItems(orderedRenderCommandQueue) : orderedRenderCommandQueue;
        if (itemDisplayContext.isFirstPerson() && livingEntity == MinecraftClient.getInstance().player) {
            HandPlacement.captureItem(this.m, itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND, matrixStack, itemRenderState);
        }
        if (itemDisplayContext.isFirstPerson() && livingEntity == MinecraftClient.getInstance().player) {
            WeaponTrailRenderer.submit(itemRenderState, matrixStack, orderedRenderCommandQueue3, orderedRenderCommandQueue, itemStack, itemDisplayContext, this.m, this.J, this.R, n, n2, n3);
        } else {
            itemRenderState.render(matrixStack, orderedRenderCommandQueue3, n, n2, n3);
        }
    }

    @Shadow
    private void swingArm(float f, MatrixStack matrixStack, int n, Arm arm) {
        throw new AssertionError((Object)"Mixin shadow");
    }

    @Shadow
    private void applyEquipOffset(MatrixStack matrixStack, Arm arm, float f) {
        throw new AssertionError((Object)"Mixin shadow");
    }

    @Redirect(method={"renderFirstPersonItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V", ordinal=2)}, require=1, allow=1)
    private void blacklistSwing(HeldItemRenderer heldItemRenderer, float f, MatrixStack matrixStack, int n, Arm arm) {
        Animations animations = Animations.getInstance();
        if (animations != null && animations.customSwing(arm)) {
            animations.swing(matrixStack, arm, f);
        } else {
            this.swingArm(f, matrixStack, n, arm);
        }
    }

    @Redirect(method={"renderFirstPersonItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V", ordinal=4)}, require=1, allow=1)
    private void blacklistEquip(HeldItemRenderer heldItemRenderer, MatrixStack matrixStack, Arm arm, float f, AbstractClientPlayerEntity abstractClientPlayerEntity, float f2, float f3, Hand hand, float f4, ItemStack itemStack, float f5, MatrixStack matrixStack2, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        boolean bl;
        Animations animations = Animations.getInstance();
        boolean bl2 = bl = animations != null && animations.customSwing(arm) && Swings.animation(itemStack).type() == SwingAnimationType.WHACK;
        if (!bl) {
            this.applyEquipOffset(matrixStack, arm, f);
        }
    }

    @Inject(method={"renderFirstPersonItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity abstractClientPlayerEntity, float f, float f2, Hand hand, float f3, ItemStack itemStack, float f4, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        this.m = hand;
        this.J = f3;
        this.R = f4;
        if (YartView.render(abstractClientPlayerEntity, hand, f, matrixStack, orderedRenderCommandQueue, n)) {
            callbackInfo.cancel();
            return;
        }
        if (SwordModels.render(abstractClientPlayerEntity, hand, itemStack, f3, f4, f, matrixStack, orderedRenderCommandQueue, n)) {
            callbackInfo.cancel();
            return;
        }
        matrixStack.push();
        YartView.lower(abstractClientPlayerEntity, hand, f, matrixStack);
        ViewModel viewModel = ViewModel.getInstance();
        if (viewModel != null && viewModel.isRuntimeActive()) {
            boolean bl = hand == Hand.MAIN_HAND ? abstractClientPlayerEntity.getMainArm() == Arm.LEFT : abstractClientPlayerEntity.getMainArm() != Arm.LEFT;
            viewModel.translate(matrixStack, hand, bl);
        }
    }

    @Inject(method={"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"}, at={@At(value="HEAD")})
    private void blacklistHandFrame(float f, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity clientPlayerEntity, int n, CallbackInfo callbackInfo) {
        HandPlacement.beginFrame();
    }

    @WrapOperation(method={"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getYaw(F)F")}, require=1, allow=1)
    private float t(ClientPlayerEntity clientPlayerEntity, float f, Operation<Float> operation) {
        float f2 = CameraState.handYaw(MathHelper.lerp((float)f, (float)clientPlayerEntity.lastRenderYaw, (float)clientPlayerEntity.renderYaw));
        return Float.isNaN(f2) ? ((Float)operation.call(new Object[]{clientPlayerEntity, Float.valueOf(f)})).floatValue() : f2;
    }

    @WrapOperation(method={"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getPitch(F)F"), @At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getLerpedPitch(F)F")}, require=2, allow=2)
    private float C(ClientPlayerEntity clientPlayerEntity, float f, Operation<Float> operation) {
        float f2 = CameraState.handPitch();
        return Float.isNaN(f2) ? ((Float)operation.call(new Object[]{clientPlayerEntity, Float.valueOf(f)})).floatValue() : f2;
    }

    @WrapOperation(method={"renderArmHoldingItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderRightArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Z)V")}, require=1, allow=1)
    private void S(PlayerEntityRenderer playerEntityRenderer, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, Identifier identifier, boolean bl, Operation<Void> operation) {
        HeldItemRendererMixin.F(matrixStack, false);
        operation.call(new Object[]{playerEntityRenderer, matrixStack, orderedRenderCommandQueue, n, identifier, bl});
        HandPlacement.captureArm(Hand.MAIN_HAND, false, matrixStack, ((PlayerEntityModel)playerEntityRenderer.getModel()).rightArm);
    }

    @WrapOperation(method={"renderArmHoldingItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderLeftArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Z)V")}, require=1, allow=1)
    private void Y(PlayerEntityRenderer playerEntityRenderer, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, Identifier identifier, boolean bl, Operation<Void> operation) {
        HeldItemRendererMixin.F(matrixStack, true);
        operation.call(new Object[]{playerEntityRenderer, matrixStack, orderedRenderCommandQueue, n, identifier, bl});
        HandPlacement.captureArm(Hand.MAIN_HAND, true, matrixStack, ((PlayerEntityModel)playerEntityRenderer.getModel()).leftArm);
    }

    @Unique
    private static void F(MatrixStack matrixStack, boolean bl) {
        ViewModel viewModel = ViewModel.getInstance();
        if (viewModel != null && viewModel.isRuntimeActive()) {
            viewModel.shapeArm(matrixStack, Hand.MAIN_HAND, bl);
        }
    }

    @Inject(method={"renderFirstPersonItem"}, at={@At(value="RETURN")})
    private void blacklistRestore(AbstractClientPlayerEntity abstractClientPlayerEntity, float f, float f2, Hand hand, float f3, ItemStack itemStack, float f4, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        matrixStack.pop();
    }
}

