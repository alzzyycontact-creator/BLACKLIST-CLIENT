package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_465.class)
public interface Minecraft465Accessor072 {
   @Accessor("field_2776")
   int blacklistLeftPos();

   @Accessor("field_2800")
   int blacklistTopPos();

   @Accessor("field_2792")
   int blacklistImageWidth();

   @Accessor("field_2779")
   int blacklistImageHeight();
}
