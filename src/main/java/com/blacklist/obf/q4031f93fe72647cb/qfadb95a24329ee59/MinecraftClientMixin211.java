package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.VectorGeometrySupport512;
import com.blacklistclient.VectorGeometrySupport610;
import com.blacklistclient.VectorGeometrySupport709;
import com.blacklistclient.module.BoundingBoxSupport566;
import net.minecraft.class_1533;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class MinecraftClientMixin211 {
   @Inject(method = "method_1583", at = @At("HEAD"), cancellable = true)
   private void S(CallbackInfo var1) {
      if (BoundingBoxSupport566.i(class_310.method_1551())) {
         var1.cancel();
      } else if (VectorGeometrySupport512.b().B()) {
         var1.cancel();
      } else {
         class_310 var2 = class_310.method_1551();
         VectorGeometrySupport709 var3 = VectorGeometrySupport709.s();
         if (!var3.W(var2) && !var3.E()) {
            if (var2.field_1724 != null
               && var2.field_1765 instanceof class_3966 var4
               && var4.method_17782() instanceof class_1533
               && VectorGeometrySupport610.L().s(var2.field_1724.method_6047())) {
               var1.cancel();
            }
         } else {
            var1.cancel();
         }
      }
   }
}
