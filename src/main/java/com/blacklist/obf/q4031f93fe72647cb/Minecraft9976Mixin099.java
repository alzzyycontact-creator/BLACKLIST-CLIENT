package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.SnowGroundModule;
import com.blacklistclient.module.NoWeatherModule;
import com.blacklistclient.module.RemovalsModule;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_9976.class)
public class Minecraft9976Mixin099 {
   @Inject(method = "method_62320", at = @At("HEAD"), cancellable = true)
   private void y(CallbackInfo var1) {
      if (SnowGroundModule.e() || NoWeatherModule.b() || RemovalsModule.o("weather")) {
         var1.cancel();
      }
   }
}
