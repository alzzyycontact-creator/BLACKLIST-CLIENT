/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Arm
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.item.HeldItemRenderer
 *  net.minecraft.item.ItemDisplayContext
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.FlameHands;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HeldItemRenderer.class})
public final class FlameHandMixin {
    @Inject(method={"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"}, at={@At(value="HEAD")})
    private void blacklistFlameItem(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, CallbackInfo callbackInfo) {
        if (livingEntity == MinecraftClient.getInstance().player && itemDisplayContext.isFirstPerson() && !itemStack.isEmpty()) {
            FlameHands.capture(itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? Arm.LEFT : Arm.RIGHT, matrixStack, orderedRenderCommandQueue, true);
        }
    }

    @Inject(method={"renderArmHoldingItem"}, at={@At(value="RETURN")})
    private void blacklistFlameArm(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, float f, float f2, Arm arm, CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null) {
            ItemStack itemStack = arm == minecraftClient.player.getMainArm() ? minecraftClient.player.getMainHandStack() : minecraftClient.player.getOffHandStack();
            FlameHands.capture(arm, matrixStack, orderedRenderCommandQueue, !itemStack.isEmpty());
        }
    }

    @Inject(method={"renderArm"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/util/math/MatrixStack;pop()V", shift=At.Shift.BEFORE)}, require=1, allow=1)
    private void blacklistFlameMapHand(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, Arm arm, CallbackInfo callbackInfo) {
        FlameHands.capture(arm, matrixStack, orderedRenderCommandQueue, true);
    }
}

