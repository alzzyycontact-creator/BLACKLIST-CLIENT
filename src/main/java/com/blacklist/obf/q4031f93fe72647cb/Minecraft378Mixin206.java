package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.GuiDrawingSupport746;
import net.minecraft.class_378;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_378.class)
public class Minecraft378Mixin206 {
   @Inject(method = {"method_51614", "method_57024"}, at = @At("TAIL"))
   private void d(CallbackInfo var1) {
      GuiDrawingSupport746.W();
   }
}
