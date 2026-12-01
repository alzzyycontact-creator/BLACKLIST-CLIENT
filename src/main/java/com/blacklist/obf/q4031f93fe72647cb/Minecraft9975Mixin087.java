package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.MinecraftClientSupport356;
import com.blacklistclient.BinaryBufferSupport771;
import com.blacklistclient.module.CustomSkyModule;
import com.blacklistclient.module.SkyShaderModule;
import net.minecraft.class_12076;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_9975;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_9975.class)
public class Minecraft9975Mixin087 {
   @Unique
   private final MinecraftClientSupport356 B = new MinecraftClientSupport356();

   @Inject(method = "method_62302", at = @At("HEAD"), cancellable = true)
   private void D(CallbackInfo var1) {
      if (this.k()) {
         var1.cancel();
      }
   }

   @Inject(method = "method_62312", at = @At("HEAD"), cancellable = true)
   private void v(CallbackInfo var1) {
      if (this.k()) {
         var1.cancel();
      }
   }

   @Unique
   private boolean k() {
      class_276 var1 = class_310.method_1551().method_1522();
      class_276 var2 = BinaryBufferSupport771.A(var1);
      boolean var3 = var2 != var1;
      if (CustomSkyModule.h$asboolean()) {
         return this.B.J(var2, CustomSkyModule.M$asCustomSkyModule()) && !var3;
      }

      SkyShaderModule var4 = SkyShaderModule.y();
      return var4 != null && var4.g$asboolean() && var4.g(var2) && !var3;
   }

   @Unique
   private static boolean x() {
      SkyShaderModule var0 = SkyShaderModule.y();
      return var0 != null && var0.O();
   }

   @Inject(method = "method_62307", at = @At("HEAD"), cancellable = true)
   private void u(CallbackInfo var1) {
      if (!BinaryBufferSupport771.s()) {
         if (x()) {
            var1.cancel();
         }
      }
   }

   @Inject(method = "method_74926", at = @At("RETURN"))
   private void K(class_638 var1, float var2, class_4184 var3, class_12076 var4, CallbackInfo var5) {
      if (!BinaryBufferSupport771.s()) {
         if (CustomSkyModule.h$asboolean()) {
            var4.field_63094 = CustomSkyModule.M$asCustomSkyModule().H() ? 0.0F : CustomSkyModule.M$asCustomSkyModule().M$asfloat() * var4.field_63093;
         }
      }
   }

   @Inject(method = "method_62303", at = @At("HEAD"), cancellable = true)
   private void R(CallbackInfo var1) {
      if (!BinaryBufferSupport771.s()) {
         if (CustomSkyModule.h$asboolean() && !CustomSkyModule.M$asCustomSkyModule().o$asboolean()) {
            var1.cancel();
         }
      }
   }

   @Inject(method = "method_62304", at = @At("HEAD"), cancellable = true)
   private void j(CallbackInfo var1) {
      if (!BinaryBufferSupport771.s()) {
         if (CustomSkyModule.h$asboolean() && !CustomSkyModule.M$asCustomSkyModule().T()) {
            var1.cancel();
         }
      }
   }

   @Inject(method = "method_62305", at = @At("HEAD"), cancellable = true)
   private void F(CallbackInfo var1) {
      if (!BinaryBufferSupport771.s()) {
         if (CustomSkyModule.h$asboolean() || x()) {
            var1.cancel();
         }
      }
   }

   @Inject(method = "method_62306", at = @At("HEAD"), cancellable = true)
   private void p(CallbackInfo var1) {
      if (!BinaryBufferSupport771.s()) {
         if (CustomSkyModule.h$asboolean() || x()) {
            var1.cancel();
         }
      }
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void d(CallbackInfo var1) {
      this.B.close();
   }
}
