package com.blacklist.obf.q4031f93fe72647cb.qf0760104d736e456;

import com.blacklistclient.ClientSupport397;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com/misterpemodder/shulkerboxtooltip/impl/renderer/BasePreviewRenderer")
public abstract class ClientTargetMixin199 {
   @Inject(method = "drawInnerTooltip", at = @At("HEAD"), require = 0)
   private void z(CallbackInfo var1) {
      ClientSupport397.f(true);
   }

   @Inject(method = "drawInnerTooltip", at = @At("RETURN"), require = 0)
   private void p(CallbackInfo var1) {
      ClientSupport397.f(false);
   }
}
