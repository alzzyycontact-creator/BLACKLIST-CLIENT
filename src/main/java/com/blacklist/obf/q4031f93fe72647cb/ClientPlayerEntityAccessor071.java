package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_10185;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_746.class)
public interface ClientPlayerEntityAccessor071 {
   @Accessor("field_54156")
   class_10185 blacklistLastSentInput();

   @Accessor("field_3919")
   boolean blacklistWasSprinting();

   @Accessor("field_3941")
   float blacklistYRotLast();

   @Accessor("field_3925")
   float blacklistXRotLast();

   @Accessor("field_3926")
   double blacklistXLast();

   @Accessor("field_3940")
   double blacklistYLast();

   @Accessor("field_3924")
   double blacklistZLast();
}
