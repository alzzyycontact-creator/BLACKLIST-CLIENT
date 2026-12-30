package com.blacklist.mixin.spawner;

import com.blacklist.spawner.ShulkerPreviewContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"com/misterpemodder/shulkerboxtooltip/impl/renderer/BasePreviewRenderer"})
public abstract class ShulkerPreviewTooltipMixin {
    @Inject(method={"drawInnerTooltip"}, at={@At(value="HEAD")}, require=0)
    private void fakeElytra$beginPreviewTooltip(CallbackInfo callbackInfo) {
        ShulkerPreviewContext.set(true);
    }

    @Inject(method={"drawInnerTooltip"}, at={@At(value="RETURN")}, require=0)
    private void fakeElytra$endPreviewTooltip(CallbackInfo callbackInfo) {
        ShulkerPreviewContext.set(false);
    }
}

