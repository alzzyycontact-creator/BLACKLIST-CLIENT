package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_304;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_304.class)
public interface Minecraft304Accessor023 {
   @Accessor("field_1661")
   int blacklistClickCount();

   @Accessor("field_1661")
   void blacklistSetClickCount(int var1);
}
