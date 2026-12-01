package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_11246;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_332.class)
public interface DrawContextAccessor085 {
   @Accessor("field_59826")
   class_11246 blacklistGuiRenderState();
}
