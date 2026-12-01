package com.blacklist.obf.q4031f93fe72647cb.q8e12f0a5e92d7494;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.class_7202;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_7202.class)
public interface Minecraft7202Accessor114 {
   @Accessor("field_37953")
   Long2ObjectOpenHashMap<?> blacklist$unconfirmed();
}
