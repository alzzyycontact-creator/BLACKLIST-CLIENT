package com.blacklist.obf.q4031f93fe72647cb.q480c50b953c53a91.qad41357d687ba689;

import java.util.List;
import java.util.Map;
import net.minecraft.class_630;
import net.minecraft.class_630.class_628;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_630.class)
public interface Minecraft630Accessor059 {
   @Accessor("field_3661")
   Map<String, class_630> blacklistWalkChildren();

   @Accessor("field_3663")
   List<class_628> blacklistWalkCubes();
}
