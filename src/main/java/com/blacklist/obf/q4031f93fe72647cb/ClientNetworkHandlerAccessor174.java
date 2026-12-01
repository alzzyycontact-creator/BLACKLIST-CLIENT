package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_634.class)
public interface ClientNetworkHandlerAccessor174 {
   @Accessor("field_19144")
   int blacklistServerChunkRadius();
}
