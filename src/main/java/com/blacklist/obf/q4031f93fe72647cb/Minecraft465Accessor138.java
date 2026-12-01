package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_465.class)
public interface Minecraft465Accessor138 {
   @Accessor("field_2787")
   class_1735 blacklistHoveredSlot();
}
