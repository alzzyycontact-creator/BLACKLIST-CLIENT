package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameHud.class})
public class CrosshairMixin {
    @ModifyExpressionValue(method={"renderCrosshair"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/Perspective;isFirstPerson()Z")})
    private boolean D(boolean bl) {
        return CameraState.free() || bl;
    }

    @Inject(method={"renderCrosshair"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRenderCrosshair(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
        if (CustomCrosshair.isActive()) {
            callbackInfo.cancel();
        }
    }
}

