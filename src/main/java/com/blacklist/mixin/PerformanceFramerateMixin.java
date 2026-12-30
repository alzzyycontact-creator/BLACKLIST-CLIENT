package com.blacklist.mixin;

import com.blacklist.module.modules.player.Performance;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={InactivityFpsLimiter.class})
public abstract class PerformanceFramerateMixin {
    @Inject(method={"update()I"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistStreamingLimit(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(Performance.frameLimit(callbackInfoReturnable.getReturnValueI()));
    }
}

