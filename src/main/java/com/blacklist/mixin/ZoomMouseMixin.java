/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.Mouse
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.module.modules.render.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={Mouse.class})
public abstract class ZoomMouseMixin {
    @ModifyArgs(method={"updateMouse(D)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V")})
    private void Q(Args args) {
        double d = Zoom.sensitivityScale();
        args.set(0, (Object)((Double)args.get(0) * d));
        args.set(1, (Object)((Double)args.get(1) * d));
    }

    @Inject(method={"onMouseScroll(JDD)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistZoomWheel(long l, double d, double d2, CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (l != minecraftClient.getWindow().getHandle() || d2 == 0.0) {
            return;
        }
        double d3 = ((Boolean)minecraftClient.options.getDiscreteMouseScroll().getValue() != false ? Math.signum(d2) : d2) * (Double)minecraftClient.options.getMouseWheelSensitivity().getValue();
        if (minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && (WorldMenu.scroll(d3) || Zoom.scroll(d3) || Freecam.scroll(d3))) {
            callbackInfo.cancel();
        }
    }
}

