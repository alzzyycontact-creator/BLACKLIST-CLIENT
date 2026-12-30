package com.blacklist.mixin.material;

import com.blacklist.material.RealisticWater;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameOverlayRenderer.class})
public abstract class WaterOverlayMixin {
    @Inject(method={"renderUnderwaterOverlay"}, at={@At(value="HEAD")}, cancellable=true)
    private static void blacklist$clearWater(CallbackInfo callbackInfo) {
        if (RealisticWater.replacesUnderwaterOverlay()) {
            callbackInfo.cancel();
        }
    }
}

