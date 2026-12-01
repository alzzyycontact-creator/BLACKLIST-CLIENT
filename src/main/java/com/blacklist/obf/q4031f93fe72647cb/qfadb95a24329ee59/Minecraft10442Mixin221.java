package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.VectorGeometrySupport352;
import com.blacklistclient.VectorGeometrySupport512;
import com.blacklistclient.VectorGeometrySupport610;
import com.blacklistclient.MinecraftClientSupport679;
import com.blacklistclient.VectorGeometrySupport709;
import com.blacklistclient.MinecraftClientSupport747;
import com.blacklistclient.MinecraftClientSupport801;
import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_10442.class)
public abstract class Minecraft10442Mixin221 {
   @ModifyVariable(
      method = "method_65597(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_1309;)V",
      at = @At("HEAD"),
      argsOnly = true
   )
   private class_1799 p(class_1799 var1, class_10444 var2, class_1799 var3, class_811 var4, class_1309 var5) {
      if (var5 == class_310.method_1551().field_1724 && !var1.method_7960() && VectorGeometrySupport512.b().q(var1).method_7960()) {
         return class_1799.field_8037;
      }

      if (var5 == class_310.method_1551().field_1724 && !var1.method_7960() && VectorGeometrySupport709.s().k(var1).method_7960()) {
         return class_1799.field_8037;
      }

      class_1799 var6 = MinecraftClientSupport679.c$ast3().p(var5, var1);
      if (var5 == class_310.method_1551().field_1724) {
         var6 = VectorGeometrySupport352.L().U(var6);
      }

      var6 = MinecraftClientSupport747.o$asux().z(var5, var6);
      var6 = MinecraftClientSupport801.b().C(var5, var6);
      class_1799 var7 = VectorGeometrySupport610.L().getVisualOverride(var6);
      if (var7 != null) {
         var6 = var7;
      }

      return var6;
   }

   @ModifyVariable(
      method = "method_65595(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_1297;)V",
      at = @At("HEAD"),
      argsOnly = true
   )
   private class_1799 Q(class_1799 var1, class_10444 var2, class_1799 var3, class_811 var4, class_1297 var5) {
      if (var5 instanceof class_1542 var6) {
         var1 = VectorGeometrySupport352.L().h(var6, var1);
         var1 = MinecraftClientSupport679.c$ast3().C(var6, var1);
         var1 = MinecraftClientSupport747.o$asux().V(var6, var1);
         var1 = MinecraftClientSupport801.b().E(var6, var1);
      }

      class_1799 var10 = VectorGeometrySupport610.L().getVisualOverride(var1);
      if (var10 != null) {
         var1 = var10;
      }

      return var1;
   }
}
