package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_1309.class)
public interface LivingEntityAccessor065 {
   @Accessor("field_6273")
   int blacklistAttackStrengthTicker();

   @Accessor("field_6273")
   void blacklistAttackStrengthTicker(int var1);

   @Accessor("field_6228")
   int blacklistNoJumpDelay();
}
