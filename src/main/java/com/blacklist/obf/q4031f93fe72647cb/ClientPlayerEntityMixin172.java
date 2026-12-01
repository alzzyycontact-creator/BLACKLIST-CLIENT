package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.VectorGeometrySupport261;
import com.blacklistclient.BooleanControlSupport299;
import com.blacklistclient.MinecraftClientSupport364;
import com.blacklistclient.VectorGeometrySupport776;
import com.blacklistclient.module.AuraModule;
import com.blacklistclient.module.AutoSprintModule;
import com.blacklistclient.module.GrimSpeedModule;
import com.blacklistclient.module.MaceModule;
import com.blacklistclient.module.ScaffoldModule;
import com.blacklistclient.module.TargetStrafeModule;
import com.blacklistclient.module.WTapModule;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_241;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_746.class)
public class ClientPlayerEntityMixin172 {
   @Inject(method = "method_6007()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_744;method_3129()V", shift = Shift.AFTER))
   private void C(CallbackInfo var1) {
      class_746 var2 = (class_746)(Object)this;
      var2.field_3913.field_54155 = AutoSprintModule.f(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = AuraModule.j(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = TargetStrafeModule.P(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = GrimSpeedModule.t(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = WTapModule.B(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = MaceModule.p(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = MinecraftClientSupport364.j(var2, var2.field_3913.field_54155);
      var2.field_3913.field_54155 = ScaffoldModule.F(var2, var2.field_3913.field_54155);
      if (MaceModule.O$asboolean() || AuraModule.N()) {
         var2.field_3913.field_54155 = VectorGeometrySupport261.I(var2.field_3913.field_54155);
      }

      AuraModule.e(var2, "input-final");
   }

   @WrapOperation(method = "method_66282", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_36454()F"), require = 1, allow = 1)
   private float p(class_746 var1, Operation<Float> var2) {
      float var3 = VectorGeometrySupport776.R(var1.field_3932);
      return Float.isNaN(var3) ? (Float)var2.call(new Object[]{var1}) : var3;
   }

   @WrapOperation(method = "method_66282", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_36455()F"), require = 1, allow = 1)
   private float I(class_746 var1, Operation<Float> var2) {
      float var3 = VectorGeometrySupport776.n();
      return Float.isNaN(var3) ? (Float)var2.call(new Object[]{var1}) : var3;
   }

   @Inject(method = "method_48300", at = @At("HEAD"), cancellable = true)
   private void X(CallbackInfoReturnable<Boolean> var1) {
      if (WTapModule.C() || MaceModule.O$asboolean() || AuraModule.N()) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "method_5773", at = @At("HEAD"))
   private void z(CallbackInfo var1) {
      if (BlackListClient.b() != null && BlackListClient.b().G() != null) {
         BlackListClient.b().G().j();
      }
   }

   @Inject(method = "method_5773", at = @At("RETURN"))
   private void e(CallbackInfo var1) {
      AuraModule.e((class_746)(Object)this, "tick-end");
   }

   @Inject(method = "method_67270", at = @At("RETURN"), cancellable = true)
   private void P(class_241 var1, CallbackInfoReturnable<class_241> var2) {
      var2.setReturnValue(MinecraftClientSupport364.B((class_241)var2.getReturnValue()));
   }

   @Inject(method = "method_5773", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_742;method_5773()V"))
   private void E(CallbackInfo var1) {
      BooleanControlSupport299.Q();
      BooleanControlSupport299.p();
   }
}
