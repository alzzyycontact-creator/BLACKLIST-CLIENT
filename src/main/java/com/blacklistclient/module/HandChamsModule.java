package com.blacklistclient.module;

import com.blacklistclient.ClientData251;
import com.blacklistclient.MinecraftClientSupport432;
import com.blacklistclient.ClientLog;

public final class HandChamsModule extends Module {
   private static HandChamsModule E;
   public final ClientData251 C = new ClientData251(var1 -> this.addSetting(var1));

   public HandChamsModule() {
      super("Hand Chams", "Animated gradient outlines, fill and glow on your hands and held items", Category.RENDER, -1);
      E = this;
   }

   public static HandChamsModule Z() {
      return E;
   }

   @Override
   public void onEnable() {
      ClientLog.G("HandChams", "Echo gradient enabled for native hands and held items");
   }

   @Override
   public void onDisable() {
      MinecraftClientSupport432.c$asvoid();
      this.C.B();
   }

   @Override
   public void onTick() {
      MinecraftClientSupport432.P();
   }
}
