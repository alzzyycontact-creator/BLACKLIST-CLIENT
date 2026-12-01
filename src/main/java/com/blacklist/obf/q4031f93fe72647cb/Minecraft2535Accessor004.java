package com.blacklist.obf.q4031f93fe72647cb;

import io.netty.channel.Channel;
import net.minecraft.class_2535;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_2535.class)
public interface Minecraft2535Accessor004 {
   @Accessor("field_11651")
   Channel blacklistProxyChannel();
}
