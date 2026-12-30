package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakeFps;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.hud.debug.FpsDebugHudEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={FpsDebugHudEntry.class})
public class FakeFpsDebugMixin {
    @ModifyExpressionValue(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/MinecraftClient;getCurrentFps()I")})
    private int a(int n) {
        return FakeFps.displayed(n);
    }
}

