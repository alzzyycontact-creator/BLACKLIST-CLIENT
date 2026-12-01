package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import com.blacklistclient.MinecraftClientSupport259;
import com.blacklistclient.VectorGeometrySupport352;
import com.blacklistclient.MinecraftClientSupport465;
import com.blacklistclient.VectorGeometrySupport512;
import com.blacklistclient.MinecraftClientSupport602;
import com.blacklistclient.VectorGeometrySupport610;
import com.blacklistclient.MinecraftClientSupport679;
import com.blacklistclient.VectorGeometrySupport709;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.lang.reflect.Method;
import net.minecraft.class_1304;
import net.minecraft.class_1324;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_5134;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public class Minecraft329Mixin234 {
   @Shadow
   private class_1799 field_2031;
   private class_1799 f;
   private static final Method z = n();

   @WrapOperation(method = {"method_1736", "method_1759"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_7261(F)F"))
   private float k(class_746 var1, float var2, Operation<Float> var3) {
      return VectorGeometrySupport610.L().isSwapFreezing() ? 1.0F : (Float)var3.call(new Object[]{var1, var2});
   }

   @WrapOperation(method = "method_58478", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_6096()I"))
   private static int K(class_1657 var0, Operation<Integer> var1) {
      class_310 var2 = class_310.method_1551();
      if (var0 != var2.field_1724) {
         return (Integer)var1.call(new Object[]{var0});
      }

      class_1799[] var3 = VectorGeometrySupport352.Y.p(var2);
      if (var3 == null) {
         return (Integer)var1.call(new Object[]{var0});
      }

      class_6880 var4 = class_5134.field_23724;
      class_1324 var5 = var0.method_5996(var4);
      if (var5 == null) {
         return (Integer)var1.call(new Object[]{var0});
      }

      class_1324 var6 = new class_1324(var4, var0x -> {});
      var6.method_26831(var5);
      class_1304[] var7 = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};

      for (class_1304 var11 : var7) {
         var0.method_6118(var11).method_57354(var11, (var2x, var3x) -> {
            if (var2x.equals(var4)) {
               var6.method_6200(var3x.comp_2447());
            }
         });
      }

      for (int var12 = 0; var12 < var7.length; var12++) {
         var3[var12 + 1].method_57354(var7[var12], (var2x, var3x) -> {
            if (var2x.equals(var4)) {
               var6.method_55696(var3x);
            }
         });
      }

      return class_3532.method_15357(var6.method_6194());
   }

   @WrapOperation(method = "method_1748()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1661;method_7391()Lnet/minecraft/class_1799;"))
   private class_1799 a(class_1661 var1, Operation<class_1799> var2) {
      return VectorGeometrySupport610.L().projectSlot(MinecraftClientSupport465.I(), (class_1799)var2.call(new Object[]{var1}));
   }

   @ModifyVariable(method = "method_1762", at = @At("HEAD"), argsOnly = true)
   private class_1799 Q(class_1799 var1, class_332 var2, int var3, int var4, class_9779 var5, class_1657 var6, class_1799 var7, int var8) {
      if (!var1.method_7960() && VectorGeometrySupport512.b().q(var1).method_7960()) {
         return class_1799.field_8037;
      }

      if (!var1.method_7960() && VectorGeometrySupport709.s().k(var1).method_7960()) {
         return class_1799.field_8037;
      }

      MinecraftClientSupport602 var9 = MinecraftClientSupport602.U();
      if (var9 == null) {
         return var1;
      }

      int var10 = var8 >= 1 && var8 <= 9 ? var8 - 1 : -1;
      if (var6 == class_310.method_1551().field_1724 && var10 >= 0) {
         var10 = K(var10);
      }

      if (var6 == class_310.method_1551().field_1724) {
         class_1799 var11 = VectorGeometrySupport610.L().getInventorySlotProjection(var10);
         if (var11 != null) {
            return var11;
         }
      }

      class_1799 var12 = var9.g(var1);
      var12 = MinecraftClientSupport679.c$ast3().Z(var10, var12);
      return MinecraftClientSupport259.W().c(var10, var12);
   }

   private static Method n() {
      try {
         return Class.forName("com.verz.fakeelytra.client.VisualInventory", false, class_310.class.getClassLoader()).getMethod("actual", int.class);
      } catch (ReflectiveOperationException | LinkageError var1) {
         return null;
      }
   }

   private static int K(int var0) {
      if (z != null) {
         try {
            return (Integer)z.invoke(null, var0);
         } catch (ReflectiveOperationException | LinkageError var2) {
         }
      }

      return var0;
   }

   @WrapOperation(method = "method_1762", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1799;method_7965()I"), require = 1)
   private int f(class_1799 var1, Operation<Integer> var2) {
      return VectorGeometrySupport610.L().isHotbarBobAllowed(var1) ? (Integer)var2.call(new Object[]{var1}) : 0;
   }

   @WrapOperation(method = "method_1759", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1661;method_67532()I"))
   private int k(class_1661 var1, Operation<Integer> var2) {
      return MinecraftClientSupport259.W().E() ? MinecraftClientSupport259.W().i$asint() : MinecraftClientSupport465.I();
   }

   @Inject(method = "method_1749", at = @At("HEAD"))
   private void W(class_332 var1, CallbackInfo var2) {
      MinecraftClientSupport602 var3 = MinecraftClientSupport602.U();
      if (var3 != null && this.field_2031 != null) {
         this.f = this.field_2031;
         this.field_2031 = var3.g(this.field_2031);
         class_310 var4 = class_310.method_1551();
         if (var4.field_1724 != null) {
            int var5 = MinecraftClientSupport465.I();
            class_1799 var6 = VectorGeometrySupport610.L().getInventorySlotProjection(var5);
            if (var6 != null) {
               this.field_2031 = var6;
               return;
            }

            this.field_2031 = VectorGeometrySupport352.L().U(this.field_2031);
            this.field_2031 = MinecraftClientSupport679.c$ast3().Z(var5, this.field_2031);
            this.field_2031 = MinecraftClientSupport259.W().c(var5, this.field_2031);
         }
      }
   }

   @Inject(method = "method_1749", at = @At("RETURN"))
   private void F(class_332 var1, CallbackInfo var2) {
      if (this.f != null) {
         this.field_2031 = this.f;
         this.f = null;
      }
   }
}
