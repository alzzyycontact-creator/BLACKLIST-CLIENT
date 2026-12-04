/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.client.gui.hud.ChatHudLine$Visible
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.hud.ChatHud$Backend
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.text.OrderedText
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets={"net.minecraft.client.gui.hud.ChatHud$1"})
public class GuiChatAnimationMixin {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"accept"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/hud/ChatHud$Backend;text(IFLnet/minecraft/text/OrderedText;)Z")})
    private boolean X(ChatHud.Backend backend, int n, float f, OrderedText orderedText, Operation<Boolean> operation, @Local(argsOnly=true) ChatHudLine.Visible visible) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (guiAnimation == null || !guiAnimation.chat() || minecraftClient.currentScreen instanceof ChatScreen) {
            return (Boolean)operation.call(new Object[]{backend, n, Float.valueOf(f), orderedText});
        }
        double d = Math.clamp((double)((float)(minecraftClient.inGameHud.getTicks() - visible.addedTime()) + minecraftClient.getRenderTickCounter().getTickProgress(false)) / 9.0, 0.0, 1.0);
        float f2 = (float)(1.0 - Math.pow(1.0 - d, 3.0));
        float f3 = -8.0f * (1.0f - f2);
        backend.updatePose(matrix3x2f -> matrix3x2f.translate(f3, 0.0f));
        try {
            boolean bl = (Boolean)operation.call(new Object[]{backend, n, Float.valueOf(f * f2), orderedText});
            return bl;
        }
        finally {
            backend.updatePose(matrix3x2f -> matrix3x2f.translate(-f3, 0.0f));
        }
    }
}

