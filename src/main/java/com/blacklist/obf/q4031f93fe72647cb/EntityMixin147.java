package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.VectorGeometrySupport776;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class EntityMixin147 {
   @Inject(method = "method_5872", at = @At("HEAD"), cancellable = true)
   private void s(double var1, double var3, CallbackInfo var5) {
      class_1297 var6 = (class_1297)(Object)this;
      class_310 var7 = class_310.method_1551();
      if (VectorGeometrySupport776.o$aswp_z() != VectorGeometrySupport776.z.D && var6 == var7.field_1724) {
         VectorGeometrySupport776.E(var1, var3);
         var5.cancel();
      }
   }
}
