package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.ClientData346;
import com.blacklistclient.GuiDrawingSupport414;
import com.blacklistclient.AnimatedMainMenuScreen;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_350;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_350.class)
public abstract class Minecraft350Mixin133 {
   @Inject(method = "method_57715", at = @At("HEAD"), cancellable = true)
   private void j(class_332 var1, CallbackInfo var2) {
      if (class_310.method_1551().field_1687 == null && AnimatedMainMenuScreen.D$asboolean()) {
         class_350 var3 = (class_350)(Object)this;
         GuiDrawingSupport414.Z(var1, var3.method_46426(), var3.method_46427(), var3.method_25368(), var3.method_25364(), ClientData346.C);
         var2.cancel();
      }
   }

   @Inject(method = "method_57713", at = @At("HEAD"), cancellable = true)
   private void e(class_332 var1, CallbackInfo var2) {
      if (class_310.method_1551().field_1687 == null && AnimatedMainMenuScreen.D$asboolean()) {
         class_350 var3 = (class_350)(Object)this;
         int var4 = ClientData346.D;
         GuiDrawingSupport414.Z(var1, var3.method_46426(), var3.method_46427() - 1, var3.method_25368(), 1, var4);
         GuiDrawingSupport414.Z(var1, var3.method_46426(), var3.method_55443(), var3.method_25368(), 1, var4);
         var2.cancel();
      }
   }
}
