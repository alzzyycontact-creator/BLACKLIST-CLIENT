package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.VectorGeometrySupport440;
import com.blacklistclient.MinecraftClientSupport750;
import net.minecraft.class_1703;
import net.minecraft.class_1716;
import net.minecraft.class_310;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_465.class)
public abstract class Minecraft465Mixin237 {
   @Shadow
   @Final
   protected class_1703 field_2797;

   @Inject(method = "method_25426", at = @At("TAIL"))
   private void m(CallbackInfo var1) {
      if (this.field_2797 instanceof class_1716 var2) {
         MinecraftClientSupport750.D().T$asvoid();
         VectorGeometrySupport440.f$ashu().M(class_310.method_1551(), var2);
      }
   }
}
