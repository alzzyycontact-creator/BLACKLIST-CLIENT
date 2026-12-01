package com.blacklistclient.module;

import com.blacklistclient.JsonConfigurationSupport773;

public final class BLACKLISTModule extends Module {
   private static BLACKLISTModule X;
   public final BooleanSetting m = this.addSetting(new BooleanSetting("Share Appearance", "Retired sharing preference", false));
   public final BooleanSetting p = this.addSetting(new BooleanSetting("Receive Cosmetics", "Retired receive preference", true));

   public BLACKLISTModule() {
      super("BLACKLIST", "Copy a skin, cape and name locally", Category.PLAYER, -1);
      this.m.O(() -> false);
      this.p.O(() -> false);
      X = this;
   }

   public static BLACKLISTModule f() {
      return X;
   }

   @Override
   public void onEnable() {
      JsonConfigurationSupport773.b();
   }

   @Override
   public void onDisable() {
      JsonConfigurationSupport773.V();
   }

   @Override
   public String getStatus() {
      return (JsonConfigurationSupport773.C.isEmpty() ? "" : JsonConfigurationSupport773.C + " · ") + JsonConfigurationSupport773.H;
   }
}
