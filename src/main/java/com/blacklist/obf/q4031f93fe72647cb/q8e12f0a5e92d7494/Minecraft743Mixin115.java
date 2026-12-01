package com.blacklist.obf.q4031f93fe72647cb.q8e12f0a5e92d7494;

import com.blacklistclient.BooleanControlSupport642;
import com.blacklistclient.VectorGeometrySupport653;
import com.blacklistclient.VectorGeometrySupport659;
import com.blacklistclient.VectorGeometrySupport674;
import com.blacklistclient.VectorGeometrySupport718;
import net.minecraft.class_10185;
import net.minecraft.class_743;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_743.class)
public abstract class Minecraft743Mixin115 extends class_744 {
   @Inject(method = "method_3129", at = @At("TAIL"))
   private void v(CallbackInfo var1) {
      class_10185 var2 = VectorGeometrySupport653.O$asclass_10185();
      if (var2 == null) {
         var2 = VectorGeometrySupport674.e$asclass_10185();
      }

      if (var2 == null) {
         var2 = VectorGeometrySupport659.k$asclass_10185();
      }

      if (var2 == null) {
         var2 = BooleanControlSupport642.e$asclass_10185();
      }

      if (var2 != null) {
         this.field_54155 = var2;
         this.field_55868 = VectorGeometrySupport718.R(var2);
      }
   }
}
