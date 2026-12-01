package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.StartupBrandResources;
import com.blacklistclient.ClientLog;
import com.blacklistclient.StartupOverlayRenderer;
import com.blacklistclient.StartupTimeline;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1060;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_425;
import net.minecraft.class_437;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_425.class)
public class StartupOverlayMixin {
   @Shadow
   @Final
   private class_310 field_18217;
   @Shadow
   @Final
   private boolean field_18219;
   @Shadow
   private long field_17771;
   @Unique
   private boolean A;
   @Unique
   private boolean M;
   @Unique
   private static boolean E;
   @Unique
   private static boolean a = true;

   @Inject(method = "method_18819", at = @At("TAIL"))
   private static void a(class_1060 var0, CallbackInfo var1) {
      try {
         var0.method_65876(StartupBrandResources.W, new StartupBrandResources());
         var0.method_65876(StartupBrandResources.C, new StartupBrandResources(StartupBrandResources.C, "textures/gui/startup-brand.png"));
         E = true;
      } catch (RuntimeException var3) {
         var0.method_4615(StartupBrandResources.W);
         var0.method_4615(StartupBrandResources.C);
         E = false;
         LoggerFactory.getLogger("BlackList/Startup").warn("Intro assets unavailable; vanilla startup fallback retained", var3);
      }

      a = StartupBrandResources.p(FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/menu.json")).motion();
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void M(CallbackInfo var1) {
      this.A = !this.field_18219 && !BlackListClient.q;
      if (!this.A) {
         ClientLog.v("Loading", "Resource reload overlay hidden; vanilla completion retained");
      }
   }

   @Inject(method = "method_74218", at = @At("HEAD"), cancellable = true)
   private void Y(CallbackInfoReturnable<Boolean> var1) {
      if (!this.A) {
         var1.setReturnValue(true);
      }
   }

   @Inject(method = "method_74217", at = @At("TAIL"))
   private void w(CallbackInfo var1) {
      if (this.field_17771 >= 0L && this.field_18217.method_18506() == (Object)this && (!this.A || E)) {
         if (this.A) {
            long var2 = System.nanoTime();
            if (!this.M) {
               this.M = true;
               StartupTimeline.K.a(var2);
               ClientLog.G("Startup", "Resources ready; finishing logo/title intro before menu reveal");
            }

            if (!StartupTimeline.K.q$asboolean(var2, a)) {
               return;
            }

            this.field_18217.method_1531().method_4615(StartupBrandResources.W);
            this.field_18217.method_1531().method_4615(StartupBrandResources.C);
            BlackListClient.q = true;
            ClientLog.G("Startup", "Black intro complete; destination visible and input released");
         }

         this.field_18217.method_18502(null);
      }
   }

   @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true)
   private void k(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!this.A) {
         var5.cancel();
         class_437 var10 = this.field_18217.field_1755;
         if (var10 != null) {
            var10.method_47413(var1, var2, var3, var4);
         } else {
            this.field_18217.field_1705.method_72738();
         }
      } else if (E) {
         var5.cancel();
         long var6 = System.nanoTime();
         StartupTimeline var8 = StartupTimeline.K;
         if (var8.L(var6, a) == StartupTimeline.e.B) {
            ClientLog.G("Startup", "Black intro started; logo spin, soft glow and typewriter title");
         }

         var8.n(var6);
         if (var8.z(var6, a) > 0.0) {
            class_437 var9 = this.field_18217.field_1755;
            if (var9 != null) {
               var9.method_47413(var1, -1, -1, var4);
            } else {
               this.field_18217.field_1705.method_72738();
            }

            var1.method_71048();
         }

         StartupOverlayRenderer.z(var1, var6, a);
      }
   }
}
