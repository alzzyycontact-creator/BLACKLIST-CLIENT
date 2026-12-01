package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_2338;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_636.class)
public interface ClientInteractionManagerAccessor025 {
   @Invoker("method_2911")
   void blacklistSyncCarriedItem();

   @Accessor("field_3716")
   int blacklistDestroyDelay();

   @Accessor("field_3716")
   void blacklistDestroyDelay(int var1);

   @Accessor("field_3715")
   float blacklistDestroyProgress();

   @Accessor("field_3717")
   boolean blacklistIsDestroying();

   @Accessor("field_3714")
   class_2338 blacklistDestroyBlockPos();

   @Accessor("field_3714")
   void blacklistDestroyBlockPos(class_2338 var1);

   @Accessor("field_3721")
   int blacklistCarriedIndex();
}
