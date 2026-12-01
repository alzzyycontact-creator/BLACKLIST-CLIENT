package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_310.class)
public interface MinecraftClientAccessor207 {
   @Accessor("field_1771")
   int blacklistAttackDelay();

   @Accessor("field_1771")
   void blacklistAttackDelay(int var1);

   @Accessor("field_1752")
   int blacklistUseDelay();

   @Accessor("field_1752")
   void blacklistUseDelay(int var1);
}
