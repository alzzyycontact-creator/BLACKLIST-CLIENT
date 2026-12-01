package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.VectorGeometrySupport512;
import com.blacklistclient.VectorGeometrySupport709;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_746.class)
public class ClientPlayerEntityMixin213 {
   @Inject(method = "method_7290", at = @At("HEAD"), cancellable = true)
   private void U(boolean var1, CallbackInfoReturnable<Boolean> var2) {
      if (VectorGeometrySupport512.b().S() || VectorGeometrySupport709.s().x()) {
         var2.setReturnValue(false);
      }
   }
}
