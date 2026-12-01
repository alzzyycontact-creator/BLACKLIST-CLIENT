package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.ClientContract386;
import com.blacklistclient.ClientSupport428;
import com.blacklistclient.ClientSupport468;
import com.blacklistclient.ClientContract609;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientData821;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_11890;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1007.class)
public abstract class Minecraft1007Mixin128 {
   @Inject(method = "<init>(Lnet/minecraft/class_5617$class_5618;Z)V", at = @At("TAIL"))
   private void H(class_5618 var1, boolean var2, CallbackInfo var3) {
      class_1007 var4 = (class_1007)(Object)this;
      ((ClientContract609)var4.method_4038()).blacklist$markSkin();
      ((LivingEntityRendererAccessor002)(Object)this).blacklist$addLayer(new ClientSupport468(var4));
   }

   @Inject(method = "method_62604(Lnet/minecraft/class_11890;Lnet/minecraft/class_10055;F)V", at = @At("TAIL"))
   private void L(class_11890 var1, class_10055 var2, float var3, CallbackInfo var4) {
      try {
         ClientSupport428.o(var1, var2);
      } catch (RuntimeException var6) {
         ClientSupport428.m(var2);
         ClientLog.O("Roblox", "Headless/Korblox extraction failed; native head and legs kept", var6);
      }
   }

   @Mixin(class_10055.class)
   public abstract static class q04c433d4afc7fd6c implements ClientContract386 {
      @Unique
      private int h;
      @Unique
      private ClientData821 g;

      @Override
      public int blacklist$headless() {
         return this.h;
      }

      @Override
      public ClientData821 blacklist$korblox() {
         return this.g;
      }

      @Override
      public void blacklist$roblox(int var1, ClientData821 var2) {
         this.h = var1;
         this.g = var2;
      }
   }
}
