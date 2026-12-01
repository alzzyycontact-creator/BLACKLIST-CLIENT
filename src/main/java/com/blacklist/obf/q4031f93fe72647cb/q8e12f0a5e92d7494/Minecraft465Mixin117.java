package com.blacklist.obf.q4031f93fe72647cb.q8e12f0a5e92d7494;

import com.blacklistclient.VectorGeometrySupport659;
import net.minecraft.class_11909;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_465.class)
public abstract class Minecraft465Mixin117 {
   @Shadow
   protected class_1735 field_2787;

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true)
   private void W(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (VectorGeometrySupport659.p$asboolean() && ((Object)this) instanceof class_490) {
         var3.setReturnValue(true);
         if (this.field_2787 != null && this.field_2787.method_7681()) {
            VectorGeometrySupport659.R(this.field_2787.method_7677());
         }
      }
   }
}
