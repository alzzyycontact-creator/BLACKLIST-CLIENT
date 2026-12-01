package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.cr;
import com.blacklistclient.q8;
import com.blacklistclient.wp;
import com.blacklistclient.module.MaceModule;
import com.blacklistclient.module.Module;
import com.blacklistclient.module.RodSwapModule;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class q4bf455b8548cc055 {
   @Inject(method = "method_1574", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_329;method_39191(Z)V"))
   private void a(CallbackInfo var1) {
      BlackListClient var2 = BlackListClient.b();
      cr.E();
      if (var2 != null && var2.G() != null) {
         var2.G().Z();
         wp.N();
         RodSwapModule var3 = var2.G().b(RodSwapModule.class);
         if (var3 != null && var3.isRuntimeActive()) {
            o(var3, var3::L);
         }

         MaceModule var4 = MaceModule.c();
         if (var4 != null && var4.isRuntimeActive()) {
            o(var4, MaceModule::E);
         }
      }
   }

   @Unique
   private static void o(Module var0, Runnable var1) {
      try {
         var1.run();
      } catch (RuntimeException var3) {
         q8.u("Combat", "Pre-input tick failed; releasing " + var0.getName(), var3);
         var0.disable();
      }
   }
}
