package com.blacklist.mixin;

import com.blacklist.module.modules.render.SelfVisuals;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntityRenderer.class})
public class SelfBodyMixin {
    @Inject(method={"getRenderLayer"}, at={@At(value="HEAD")}, cancellable=true)
    private void material(LivingEntityRenderState livingEntityRenderState, boolean bl, boolean bl2, boolean bl3, CallbackInfoReturnable<RenderLayer> callbackInfoReturnable) {
        SelfVisuals selfVisuals = SelfVisuals.getInstance();
        if (selfVisuals != null && selfVisuals.isEnabled() && SelfVisuals.replacesBody(livingEntityRenderState)) {
            callbackInfoReturnable.setReturnValue(null);
        }
    }
}

