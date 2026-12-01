package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.VectorGeometrySupport261;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1657.class)
public abstract class Minecraft1657Mixin205 {
   @Inject(method = "method_75124", at = @At("RETURN"))
   private void e(CallbackInfo var1) {
      VectorGeometrySupport261.b((class_1657)(Object)this);
   }
}
