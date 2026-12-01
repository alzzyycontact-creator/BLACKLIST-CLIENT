package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.MinecraftClientSupport259;
import com.blacklistclient.VectorGeometrySupport352;
import com.blacklistclient.MinecraftClientSupport465;
import com.blacklistclient.VectorGeometrySupport610;
import com.blacklistclient.MinecraftClientSupport679;
import com.blacklistclient.MinecraftClientSupport747;
import com.blacklistclient.MinecraftClientSupport801;
import net.minecraft.class_10442;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_916;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_916.class)
public class Minecraft916Mixin224 {
   @ModifyArg(
      method = "method_62470(Lnet/minecraft/class_1542;Lnet/minecraft/class_10039;F)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_10039;method_65581(Lnet/minecraft/class_1297;Lnet/minecraft/class_1799;Lnet/minecraft/class_10442;)V"
      ),
      index = 1
   )
   private class_1799 r(class_1297 var1, class_1799 var2, class_10442 var3) {
      class_1542 var4 = (class_1542)var1;
      var2 = MinecraftClientSupport465.o(var4, var2);
      var2 = VectorGeometrySupport352.L().h(var4, var2);
      var2 = MinecraftClientSupport679.c$ast3().C(var4, var2);
      class_1799 var5 = VectorGeometrySupport610.L().getVisualOverride(var2);
      if (var5 != null) {
         var2 = var5;
      }

      var2 = MinecraftClientSupport747.o$asux().V(var4, var2);
      var2 = MinecraftClientSupport801.b().E(var4, var2);
      return MinecraftClientSupport259.W().f(var4.method_5628(), var2);
   }
}
