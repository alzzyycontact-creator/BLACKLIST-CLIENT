package com.blacklist.mixin;

import com.blacklist.module.modules.render.CleanJoinScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ConnectScreen.class, LevelLoadingScreen.class})
public abstract class CleanJoinScreenMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawCenteredTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)V"), require = 1)
    private void blacklist$cleanStatus(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color, Operation<Void> operation) {
        operation.call(context, renderer, CleanJoinScreen.display(text), x, y, color);
    }
}
