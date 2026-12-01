package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.RenderPipelineSupport497;
import com.blacklistclient.RenderPipelineSupport658;
import com.blacklistclient.RenderPipelineSupport686;
import com.blacklistclient.MinecraftClientSupport753;
import net.minecraft.class_10151;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_10151.class)
public class Minecraft10151Mixin139 {
   @Inject(method = "method_62945(Lnet/minecraft/class_10151$class_10153;Lnet/minecraft/class_3300;Lnet/minecraft/class_3695;)V", at = @At("TAIL"))
   private void c(CallbackInfo var1) {
      RenderPipelineSupport686.P$asvoid();
      RenderPipelineSupport658.E();
      RenderPipelineSupport497.o();
      MinecraftClientSupport753.J();
   }
}
