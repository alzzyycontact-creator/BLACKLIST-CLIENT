/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.client.gui.hud.InGameHud
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={InGameHud.class})
public class GuiTabAnimationMixin {
    @ModifyExpressionValue(method={"renderPlayerList"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/KeyBinding;isPressed()Z")})
    private boolean s(boolean bl) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        return guiAnimation != null && guiAnimation.animateTab() ? bl || (double)guiAnimation.tabProgress() > 0.001 : bl;
    }
}

