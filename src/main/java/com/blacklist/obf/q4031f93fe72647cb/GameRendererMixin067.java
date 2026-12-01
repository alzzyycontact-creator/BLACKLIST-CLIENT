package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.MinecraftClientSupport290;
import com.blacklistclient.MinecraftClientSupport432;
import com.blacklistclient.RenderPipelineSupport497;
import com.blacklistclient.BinaryBufferSupport771;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_757;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_757.class)
public abstract class GameRendererMixin067 {
   @WrapOperation(method = "method_3188", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_757;method_3172(FZLorg/joml/Matrix4f;)V"))
   private void v(class_757 var1, float var2, boolean var3, Matrix4f var4, Operation<Void> var5) {
      if (var1.method_35765()) {
         RenderPipelineSupport497.o();
         MinecraftClientSupport432.c$asvoid();
         MinecraftClientSupport290.H$asvoid();
      }

      boolean var6 = !var1.method_35765() && BinaryBufferSupport771.p();
      if (var6) {
         BinaryBufferSupport771.i();

         try {
            var5.call(new Object[]{var1, var2, var3, var4});
         } finally {
            BinaryBufferSupport771.X();
         }
      }

      boolean var7 = !var1.method_35765() && MinecraftClientSupport432.Y();
      boolean var8 = !var1.method_35765() && RenderPipelineSupport497.H();
      boolean var9 = !var1.method_35765() && MinecraftClientSupport290.V();
      boolean var10 = false;

      try {
         if (var6) {
            BinaryBufferSupport771.k(() -> var5.call(new Object[]{var1, var2, var3, var4}));
         } else {
            var5.call(new Object[]{var1, var2, var3, var4});
         }

         var10 = true;
      } finally {
         if (var7) {
            if (var10) {
               MinecraftClientSupport432.J();
            } else {
               MinecraftClientSupport432.c$asvoid();
            }
         }

         if (var8) {
            if (var10) {
               RenderPipelineSupport497.O();
            } else {
               RenderPipelineSupport497.x();
            }
         }

         if (var9) {
            if (var10) {
               MinecraftClientSupport290.q();
            } else {
               MinecraftClientSupport290.H$asvoid();
            }
         }

         if (var6) {
            BinaryBufferSupport771.V$asvoid();
         }
      }
   }
}
