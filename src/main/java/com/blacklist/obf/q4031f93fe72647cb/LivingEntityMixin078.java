package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.ClientSupport758;
import com.blacklistclient.module.AnimationsModule;
import com.blacklistclient.module.SwordModelsModule;
import com.blacklistclient.module.ViewModelModule;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1309.class)
public class LivingEntityMixin078 {
   @Inject(method = "method_6028", at = @At("RETURN"), cancellable = true)
   private void N(CallbackInfoReturnable<Integer> var1) {
      if (((Object)this) instanceof class_746 var2) {
         if ((Object)this == class_310.method_1551().field_1724) {
            SwordModelsModule var9 = SwordModelsModule.X();
            class_1268 var4 = ClientSupport758.z(var2);
            class_1268 var5 = var4 == null ? class_1268.field_5808 : var4;
            if (var9 == null || !var9.b(var2.method_5998(var5))) {
               int var6 = (Integer)var1.getReturnValue();
               AnimationsModule var7 = AnimationsModule.W();
               if (var7 != null && var7.isRuntimeActive() && var7.F()) {
                  var6 = var7.h(var6);
               }

               ViewModelModule var8 = ViewModelModule.B();
               if (var8 != null && var8.isRuntimeActive()) {
                  var6 = var8.D(var6);
               }

               if (var6 != (Integer)var1.getReturnValue()) {
                  var1.setReturnValue(var6);
               }
            }
         }
      }
   }
}
