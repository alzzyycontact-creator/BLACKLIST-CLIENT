package com.blacklist.obf.q4031f93fe72647cb.q8e12f0a5e92d7494;

import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_1747.class)
public interface Minecraft1747Accessor116 {
   @Invoker("method_7707")
   class_2680 blacklist$placementState(class_1750 var1);
}
