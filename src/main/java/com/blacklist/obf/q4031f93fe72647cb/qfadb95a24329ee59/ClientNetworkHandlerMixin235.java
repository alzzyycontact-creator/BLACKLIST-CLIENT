package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.VectorGeometrySupport440;
import com.blacklistclient.MinecraftClientSupport465;
import com.blacklistclient.VectorGeometrySupport512;
import com.blacklistclient.VectorGeometrySupport610;
import com.blacklistclient.MinecraftClientSupport631;
import com.blacklistclient.MinecraftClientSupport679;
import com.blacklistclient.VectorGeometrySupport709;
import com.blacklistclient.VectorGeometrySupport820;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2645;
import net.minecraft.class_2649;
import net.minecraft.class_2653;
import net.minecraft.class_2673;
import net.minecraft.class_2767;
import net.minecraft.class_2775;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_634;
import net.minecraft.class_6880;
import net.minecraft.class_9209;
import net.minecraft.class_9334;
import net.minecraft.class_9834;
import net.minecraft.class_9835;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public abstract class ClientNetworkHandlerMixin235 {
   private static final double X = 256.0;

   @Inject(method = "method_11098", at = @At("TAIL"))
   private void O(class_2673 var1, CallbackInfo var2) {
      if (var1.method_11532() == 1000) {
         VectorGeometrySupport709.s().x(var1.method_11531());
      }
   }

   @Inject(method = "method_11136", at = @At("TAIL"))
   private void e(class_2626 var1, CallbackInfo var2) {
      VectorGeometrySupport512.b().H(var1.method_11309(), var1.method_11308());
      VectorGeometrySupport709.s().d(var1.method_11309(), var1.method_11308());
      VectorGeometrySupport440.f$ashu().E(class_310.method_1551(), var1.method_11309(), var1.method_11308());
   }

   @Inject(method = "method_11100", at = @At("TAIL"))
   private void q(class_2637 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      VectorGeometrySupport440 var4 = VectorGeometrySupport440.f$ashu();
      var1.method_30621((var2x, var3x) -> {
         VectorGeometrySupport512.b().H(var2x, var3x);
         VectorGeometrySupport709.s().d(var2x, var3x);
         var4.E(var3, var2x, var3x);
      });
   }

   @Inject(
      method = "method_11102",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      )
   )
   private void h(class_2645 var1, CallbackInfo var2) {
      VectorGeometrySupport610.B().L(var1.method_36148());
   }

   @Inject(method = "method_11153", at = @At("TAIL"))
   private void E(class_2649 var1, CallbackInfo var2) {
      if (var1 != null) {
         VectorGeometrySupport610.B().onInventorySynchronized(var1.comp_3837(), var1.comp_3839(), var1.comp_3840());
         VectorGeometrySupport440.f$ashu().S(var1.comp_3837());
         MinecraftClientSupport465.z(var1.comp_3837());
         VectorGeometrySupport512.b().k(var1.comp_3837(), var1.comp_3839(), var1.comp_3840());
         VectorGeometrySupport709.s().s(var1.comp_3837(), var1.comp_3839(), var1.comp_3840());
      }
   }

   @Inject(method = "method_61187", at = @At("TAIL"))
   private void q(class_9834 var1, CallbackInfo var2) {
      VectorGeometrySupport610.B().onServerSlot(-1, -1, var1.comp_2890());
   }

   @Inject(method = "method_61188", at = @At("TAIL"))
   private void X(class_9835 var1, CallbackInfo var2) {
      VectorGeometrySupport512.b().b(var1.comp_2891(), var1.comp_2892());
      VectorGeometrySupport709.s().t(var1.comp_2891(), var1.comp_2892());
      boolean var3 = !(VectorGeometrySupport610.B() instanceof MinecraftClientSupport631) && VectorGeometrySupport610.B().isSwapJuggling();
      VectorGeometrySupport610.B().onPlayerInventorySlot(var1.comp_2891(), var1.comp_2892());
      VectorGeometrySupport610 var4 = VectorGeometrySupport610.L();
      class_310 var5 = class_310.method_1551();
      if (!var3 && !(var4 instanceof MinecraftClientSupport631) && !var4.isSwapActive() && var5.field_1724 != null) {
         class_9209 var6 = (class_9209)var1.comp_2892().method_58694(class_9334.field_49646);
         if (var6 != null && var1.comp_2892().method_31574(class_1802.field_8204)) {
            for (class_1735 var8 : var5.field_1724.field_7498.field_7761) {
               if (var8.field_7871 == var5.field_1724.method_31548() && var8.method_34266() == var1.comp_2891()) {
                  var4.onDealtCardSlotUpdate(0, var8.field_7874, var6.comp_2315());
                  break;
               }
            }
         }
      }
   }

   @Inject(method = "method_11109", at = @At("TAIL"))
   private void i(class_2653 var1, CallbackInfo var2) {
      VectorGeometrySupport512.b().d(var1.method_11452(), var1.method_11450(), var1.method_11449());
      VectorGeometrySupport709.s().K(var1.method_11452(), var1.method_11450(), var1.method_11449());
      if (var1 != null) {
         boolean var3 = !(VectorGeometrySupport610.B() instanceof MinecraftClientSupport631) && VectorGeometrySupport610.B().isSwapJuggling();
         VectorGeometrySupport610.B().onServerSlot(var1.method_11452(), var1.method_11450(), var1.method_11449());
         MinecraftClientSupport465.g(var1.method_11452(), var1.method_11450());
         VectorGeometrySupport440 var4 = VectorGeometrySupport440.f$ashu();
         var4.V(var1.method_11452(), var1.method_11450());
         VectorGeometrySupport820 var5 = VectorGeometrySupport820.o$asyu();
         if (var4.f$ashu_q() == VectorGeometrySupport440.Type_q.Y && var4.z() == var1.method_11452()) {
            int var6 = var1.method_11450();
            if (var6 >= 0 && var6 <= 44) {
               var5.r(var4.W(), var6, var1.method_11449());
            }
         } else if (var1.method_11452() == 0) {
            var5.G(var1.method_11450(), var1.method_11449());
         }

         int var12 = var1.method_11452();
         int var7 = var1.method_11450();
         VectorGeometrySupport610 var8 = VectorGeometrySupport610.L();
         if (!var3 && (var8 instanceof MinecraftClientSupport631 || !var8.isSwapJuggling())) {
            boolean var9 = var12 == 0 || var12 == var8.getSwapSyncId() && var7 >= (var8 instanceof MinecraftClientSupport631 ? 36 : 9);
            if (var9) {
               class_1799 var10 = var1.method_11449();
               if (var10 != null && !var10.method_7960() && var10.method_31574(class_1802.field_8204)) {
                  class_9209 var11 = (class_9209)var10.method_57353().method_58694(class_9334.field_49646);
                  if (var11 != null) {
                     var8.onDealtCardSlotUpdate(var12, var7, var11.comp_2315());
                  }
               }
            }
         }
      }
   }

   @WrapOperation(method = "method_11109", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1799;method_7912(I)V"), require = 0)
   private void Z(class_1799 var1, int var2, Operation<Void> var3) {
      if (VectorGeometrySupport610.L().isDealBobAllowed(var1)) {
         var3.call(new Object[]{var1, var2});
      }
   }

   @Inject(method = "method_11150", at = @At("TAIL"))
   private void p(class_2775 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var1 != null && var3 != null && var3.field_1724 != null) {
         MinecraftClientSupport679.c$ast3().n(var3, var1.method_11915(), var1.method_11912(), var1.method_11913());
      }
   }

   @Inject(method = "method_11146", at = @At("HEAD"), cancellable = true)
   private void N(class_2767 var1, CallbackInfo var2) {
      if (var1 != null) {
         class_6880 var3 = var1.method_11894();
         if (var3 != null) {
            class_3414 var4 = (class_3414)var3.comp_349();
            if (var4 == class_3417.field_14585 || var4 == class_3417.field_14770) {
               class_310 var5 = class_310.method_1551();
               if (var5 != null && var5.field_1687 != null) {
                  VectorGeometrySupport820 var6 = VectorGeometrySupport820.o$asyu();
                  if (var6.C && !"off".equals(var6.B())) {
                     class_2338 var7 = VectorGeometrySupport440.f$ashu().F(VectorGeometrySupport440.Type_q.Y);
                     if (var7 != null) {
                        double var8 = var1.method_11890() - (var7.method_10263() + 0.5);
                        double var10 = var1.method_11889() - (var7.method_10264() + 0.5);
                        double var12 = var1.method_11893() - (var7.method_10260() + 0.5);
                        if (var8 * var8 + var10 * var10 + var12 * var12 <= 256.0) {
                           var2.cancel();
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
