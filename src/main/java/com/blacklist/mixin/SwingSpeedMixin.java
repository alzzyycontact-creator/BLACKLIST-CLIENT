/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.Swings;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.ViewModel;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntity.class})
public class SwingSpeedMixin {
    @Inject(method={"getHandSwingDuration"}, at={@At(value="RETURN")}, cancellable=true)
    private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        ViewModel viewModel;
        Hand hand;
        Object object = this;
        if (!(object instanceof ClientPlayerEntity)) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)object;
        if (this != MinecraftClient.getInstance().player) {
            return;
        }
        object = SwordModels.getInstance();
        Hand hand2 = Swings.arm((LivingEntity)clientPlayerEntity);
        Hand hand3 = hand = hand2 == null ? Hand.field_5808 : hand2;
        if (object != null && ((SwordModels)object).replaces(clientPlayerEntity.getStackInHand(hand))) {
            return;
        }
        int n = (Integer)callbackInfoReturnable.getReturnValue();
        Animations animations = Animations.getInstance();
        if (animations != null && animations.isRuntimeActive() && animations.slowEnabled()) {
            n = animations.swingDuration(n);
        }
        if ((viewModel = ViewModel.getInstance()) != null && viewModel.isRuntimeActive()) {
            n = viewModel.swingDuration(n);
        }
        if (n != (Integer)callbackInfoReturnable.getReturnValue()) {
            callbackInfoReturnable.setReturnValue((Object)n);
        }
    }
}

