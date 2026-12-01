package com.blacklist.obf.q4031f93fe72647cb.qf0760104d736e456;

import com.blacklistclient.MinecraftClientSupport245;
import com.blacklistclient.JsonConfigurationSupport307;
import com.blacklistclient.MinecraftClientSupport478;
import com.blacklistclient.MinecraftClientSupport676;
import com.blacklistclient.MinecraftClientSupport815;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Set;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_465.class)
public abstract class Minecraft465Mixin184 {
   @Shadow
   protected class_1703 field_2797;
   @Shadow
   protected class_1735 field_2787;
   @Shadow
   @Final
   protected Set<class_1735> field_2793;

   @ModifyVariable(method = "method_2385", at = @At("HEAD"), argsOnly = true)
   private class_1735 u(class_1735 var1) {
      return MinecraftClientSupport478.x(this.field_2797, var1);
   }

   @Inject(method = "method_64240", at = @At("RETURN"), cancellable = true)
   private void R(double var1, double var3, CallbackInfoReturnable<class_1735> var5) {
      if (var5.getReturnValue() != null) {
         var5.setReturnValue(MinecraftClientSupport478.i(this.field_2797, (class_1735)var5.getReturnValue(), this.field_2793));
      }
   }

   @WrapOperation(
      method = {"method_2385", "method_71083"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1799;method_46651(I)Lnet/minecraft/class_1799;")
   )
   private class_1799 a(class_1799 var1, int var2, Operation<class_1799> var3) {
      return JsonConfigurationSupport307.T$ascz().K(var1, (class_1799)var3.call(new Object[]{var1, var2}));
   }

   @Inject(method = "method_64508", at = @At("TAIL"))
   private void M(class_332 var1, int var2, int var3, CallbackInfo var4) {
      if (this.field_2787 != null) {
         this.field_2787 = MinecraftClientSupport478.x(this.field_2797, this.field_2787);
      }
   }

   @Inject(method = "method_2383(Lnet/minecraft/class_1735;IILnet/minecraft/class_1713;)V", at = @At("HEAD"), cancellable = true)
   private void O(class_1735 var1, int var2, int var3, class_1713 var4, CallbackInfo var5) {
      if (MinecraftClientSupport478.m()) {
         var5.cancel();
      } else if (var4 == class_1713.field_7790 && JsonConfigurationSupport307.T$ascz().h(this.field_2797, var1, var3)) {
         var5.cancel();
      } else if (MinecraftClientSupport478.l(var1)) {
         MinecraftClientSupport245.q(class_2561.method_43470("This slot is reserved or awaiting real items. Free a physical slot or finish the operation first."), true);
         var5.cancel();
      } else if (var4 == class_1713.field_7793 && JsonConfigurationSupport307.T$ascz().H(this.field_2797.method_34255())) {
         MinecraftClientSupport245.q(class_2561.method_43470("These backing stacks are reserved by placed spawners. Move visible stacks individually."), true);
         var5.cancel();
      } else if (var4 == class_1713.field_7791 && var3 >= 0 && var3 < 9 && MinecraftClientSupport478.n()) {
         MinecraftClientSupport478.i(this.field_2797, var1, var3);
         var5.cancel();
      } else {
         if (var4 == class_1713.field_7794) {
            JsonConfigurationSupport307.T$ascz().C(var1);
         }

         if (var4 == class_1713.field_7791 && var1 != null && var1.method_7677().method_31574(class_1802.field_8606) && var3 >= 0 && var3 < 9) {
            JsonConfigurationSupport307.T$ascz().e(MinecraftClientSupport478.E(var3));
         }

         JsonConfigurationSupport307.T$ascz().q(this.field_2797, var1);
         MinecraftClientSupport478.U(var1);
      }
   }

   @Inject(method = "method_25432", at = @At("HEAD"))
   private void f(CallbackInfo var1) {
      JsonConfigurationSupport307.T$ascz().W(((class_437)(Object)this).method_25440(), this.field_2797);
   }

   @Inject(method = "method_2383(Lnet/minecraft/class_1735;IILnet/minecraft/class_1713;)V", at = @At("HEAD"))
   private void D(class_1735 var1, int var2, int var3, class_1713 var4, CallbackInfo var5) {
      if (var1 != null && var4 == class_1713.field_7790 && MinecraftClientSupport676.u(var1.method_7677())) {
         long var6 = MinecraftClientSupport676.k();
         if (var6 > 0L) {
            MinecraftClientSupport815.K(var6);
         }
      }
   }
}
