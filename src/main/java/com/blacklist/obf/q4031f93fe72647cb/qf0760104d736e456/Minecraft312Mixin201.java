package com.blacklist.obf.q4031f93fe72647cb.qf0760104d736e456;

import com.blacklistclient.MinecraftClientSupport478;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_1661;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_312.class)
public abstract class Minecraft312Mixin201 {
   @WrapOperation(method = "method_1598", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1661;method_61496(I)V"))
   private void m(class_1661 var1, int var2, Operation<Void> var3) {
      if (MinecraftClientSupport478.n()) {
         MinecraftClientSupport478.S(var2);
      } else {
         var3.call(new Object[]{var1, var2});
      }
   }

   @WrapOperation(method = "method_1598", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1661;method_67532()I"))
   private int J(class_1661 var1, Operation<Integer> var2) {
      return MinecraftClientSupport478.p$asint((Integer)var2.call(new Object[]{var1}));
   }
}
