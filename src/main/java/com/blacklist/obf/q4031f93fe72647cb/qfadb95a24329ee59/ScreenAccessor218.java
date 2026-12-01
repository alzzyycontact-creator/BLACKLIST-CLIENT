package com.blacklist.obf.q4031f93fe72647cb.qfadb95a24329ee59;

import net.minecraft.class_2561;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_437.class)
public interface ScreenAccessor218 {
   @Accessor("field_22785")
   class_2561 BlackListRig$getTitle();

   @Mutable
   @Accessor("field_22785")
   void BlackListRig$setTitle(class_2561 var1);
}
