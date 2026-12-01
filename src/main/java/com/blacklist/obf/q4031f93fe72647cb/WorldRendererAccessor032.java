package com.blacklist.obf.q4031f93fe72647cb;

import net.minecraft.class_761;
import net.minecraft.class_8679;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_761.class)
public interface WorldRendererAccessor032 {
   @Accessor("field_45615")
   class_8679 blacklistOcclusionGraph();
}
