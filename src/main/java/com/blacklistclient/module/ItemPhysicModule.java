package com.blacklistclient.module;

import com.blacklistclient.ClientLog;

public final class ItemPhysicModule extends Module {
   private static ItemPhysicModule d;
   private final ChoiceSetting n = this.addSetting(new ChoiceSetting("Physics", "Dropped-item presentation", "Normal", "Normal", "2D"));

   public ItemPhysicModule() {
      super("Item Physic", "Rest dropped items on the ground, float them in water and tumble them in the air", Category.VISUALS, -1);
      d = this;
   }

   public static ItemPhysicModule o() {
      return d;
   }

   public boolean V() {
      return this.isEnabled() ? this.isRuntimeActive() : false;
   }

   public boolean J() {
      return this.n.G("2D");
   }

   @Override
   public void onEnable() {
      ClientLog.G("ItemPhysic", "Dropped-item render choreography enabled; native physics retained");
   }
}
