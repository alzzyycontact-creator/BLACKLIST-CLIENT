package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_1011;
import net.minecraft.class_10538;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_10538.class)
public interface Minecraft10538Accessor077 {
   @Invoker("method_65863")
   static class_1011 blacklistProcessSkin(class_1011 var0, String var1) {
      throw new AssertionError("Mixin invoker");
   }
}
