/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.hud.InGameHud
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakePay;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.text.Text;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={InGameHud.class})
public class FakePayOverlayMixin {
    @ModifyExpressionValue(method={"renderOverlayMessage"}, at={@At(value="FIELD", target="Lnet/minecraft/client/gui/hud/InGameHud;overlayMessage:Lnet/minecraft/text/Text;")})
    private Text P(Text text) {
        return FakePay.balanceMessage(text, true);
    }
}

