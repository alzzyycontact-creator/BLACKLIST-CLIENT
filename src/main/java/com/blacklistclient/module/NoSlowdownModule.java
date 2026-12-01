package com.blacklistclient.module;

import java.util.Set;

public class NoSlowdownModule extends Module {
   private final BooleanSetting B = this.addSetting(new BooleanSetting("Items", "No item use slowdown", true));
   private final BooleanSetting R = this.addSetting(new BooleanSetting("Webs", "No cobweb slowdown", true));
   private final BooleanSetting F = this.addSetting(new BooleanSetting("Soul Sand", "No soul sand slowdown", true));
   private static NoSlowdownModule s;

   @Override
   public Set<ClientState575> getNetworkImpacts() {
      return Set.of(ClientState575.F);
   }

   public NoSlowdownModule() {
      super("NoSlowdown", "Reduce item and block slowdown", Category.MOVEMENT, -1);
      s = this;
   }

   public static NoSlowdownModule k() {
      return s;
   }

   public boolean H() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.B.getValue();
   }

   public boolean a() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.R.getValue();
   }

   public boolean p() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.F.getValue();
   }
}
