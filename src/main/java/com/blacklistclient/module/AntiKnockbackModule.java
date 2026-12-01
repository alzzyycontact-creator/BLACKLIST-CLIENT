package com.blacklistclient.module;

import java.util.Set;

public class AntiKnockbackModule extends Module {
   private final NumericSetting v = this.addSetting(new NumericSetting("Horizontal", "Horizontal KB multiplier", 0.0, 0.0, 1.0, 0.05));
   private final NumericSetting R = this.addSetting(new NumericSetting("Vertical", "Vertical KB multiplier", 0.0, 0.0, 1.0, 0.05));

   @Override
   public Set<ClientState575> getNetworkImpacts() {
      return Set.of(ClientState575.F);
   }

   public AntiKnockbackModule() {
      super("AntiKnockback", "Reduce knockback from hits and explosions", Category.COMBAT, -1);
   }

   public double x() {
      return this.isEnabled() ? this.v.getValue() : 1.0;
   }

   public double f() {
      return this.isEnabled() ? this.R.getValue() : 1.0;
   }
}
