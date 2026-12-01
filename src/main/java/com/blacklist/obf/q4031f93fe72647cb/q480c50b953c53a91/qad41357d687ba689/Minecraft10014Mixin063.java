package com.blacklist.obf.q4031f93fe72647cb.q480c50b953c53a91.qad41357d687ba689;

import com.blacklistclient.ClientContract252;
import net.minecraft.class_10014;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(class_10014.class)
public class Minecraft10014Mixin063 implements ClientContract252 {
   @Unique
   private int B = Integer.MIN_VALUE;

   @Override
   public int blacklistCrystalId() {
      return this.B;
   }

   @Override
   public void blacklistCrystalId(int var1) {
      this.B = var1;
   }
}
