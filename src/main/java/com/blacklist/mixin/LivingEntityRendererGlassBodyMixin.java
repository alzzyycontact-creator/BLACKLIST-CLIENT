package com.blacklist.mixin;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.blacklist.module.modules.render.Glass;

/** Hides your normal body model while Glass Hands draws the glass version of it. */
@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererGlassBodyMixin {
   @Inject(
      method = {"getRenderLayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void blacklist$hideBodyUnderGlass(LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderLayer> cir) {
      if (Glass.hidesBody(state)) {
         cir.setReturnValue(null);
      }
   }
}
