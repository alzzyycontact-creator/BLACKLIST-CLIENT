package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.ClientContract275;
import com.blacklistclient.ClientData346;
import com.blacklistclient.GuiDrawingSupport414;
import com.blacklistclient.AnimatedMainMenuScreen;
import com.blacklistclient.RenderPipelineSupport555;
import com.blacklistclient.ClientLog;
import com.blacklistclient.MinecraftClientSupport637;
import com.blacklistclient.GuiDrawingSupport697;
import com.blacklistclient.JsonConfigurationSupport789;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3928;
import net.minecraft.class_408;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_437.class)
public abstract class ScreenMixin076 {
   @Unique
   private boolean x;

   @Redirect(method = "method_47413", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_437;method_25420(Lnet/minecraft/class_332;IIF)V"))
   private void B(class_437 var1, class_332 var2, int var3, int var4, float var5) {
      boolean var6 = var1 instanceof class_3928;
      if ((class_310.method_1551().field_1687 == null || var6) && !(var1 instanceof class_408) && J(var1)) {
         if (var6 && !this.x) {
            this.x = true;
            ClientLog.v("Menu", "Terrain loading uses the shared custom menu background");
         }

         boolean var7 = var1 instanceof MinecraftClientSupport637 var8 && var8.blacklistDrawingMenuPopup();
         if (var7) {
            var2.method_51448().pushMatrix();
            var2.method_51448().mul(MinecraftClientSupport637.A(var1).matrix(var1.field_22789 / 2.0, var1.field_22790 / 2.0).invert());
         }

         try {
            JsonConfigurationSupport789 var13 = BlackListClient.b().e().F();
            if (var1 instanceof ClientContract275 var9) {
               RenderPipelineSupport555.z(var2, var1.field_22789, var1.field_22790, var9.atmosphere(), var9.dimAtmosphere(), var13.k);
            } else {
               RenderPipelineSupport555.z(var2, var1.field_22789, var1.field_22790, var13.t, var1.method_73150(), var13.k);
            }

            class_310.method_1551().field_1705.method_72738();
         } finally {
            if (var7) {
               var2.method_51448().popMatrix();
            }
         }
      } else {
         var1.method_25420(var2, var3, var4, var5);
      }
   }

   @Unique
   private static boolean J(class_437 var0) {
      return AnimatedMainMenuScreen.D$asboolean() ? true : var0.getClass().getName().startsWith("com.blacklistclient.") && !(var0 instanceof GuiDrawingSupport697);
   }

   @Inject(method = "method_57737", at = @At("HEAD"), cancellable = true)
   private static void L(class_332 var0, class_2960 var1, int var2, int var3, float var4, float var5, int var6, int var7, CallbackInfo var8) {
      if (class_310.method_1551().field_1687 == null && AnimatedMainMenuScreen.D$asboolean()) {
         GuiDrawingSupport414.Z(var0, var2, var3, var6, var7, ClientData346.C);
         var8.cancel();
      }
   }
}
