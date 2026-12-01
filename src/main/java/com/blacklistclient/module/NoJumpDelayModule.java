package com.blacklistclient.module;

import com.blacklistclient.VectorGeometrySupport480;
import com.blacklistclient.ClientLog;
import com.blacklistclient.VectorGeometrySupport776;
import java.util.Set;
import net.minecraft.class_1309;
import net.minecraft.class_310;

public final class NoJumpDelayModule extends Module {
   private static NoJumpDelayModule W;
   private final NumericSetting L = this.addSetting(new NumericSetting("Jump Cooldown", "Ticks before a held jump can rearm after a grounded jump", 0.0, 0.0, 10.0, 1.0));

   public NoJumpDelayModule() {
      super("No Jump Delay", "Remove the delay between grounded jumps", Category.MOVEMENT, -1);
      W = this;
   }

   public static int l(int var0) {
      return Math.clamp(var0, 0, 10);
   }

   public static int o(class_1309 var0, int var1) {
      if (W != null && W.isEnabled()) {
         NoJumpDelayModule var2 = W;
         if (var2 != null && var2.isRuntimeActive()) {
            class_310 var3 = getMc();
            if (var0 == var3.field_1724
               && var3.field_1724 != null
               && VectorGeometrySupport480.k()
               && VectorGeometrySupport776.o$aswp_z() == VectorGeometrySupport776.z.D
               && var3.field_1755 == null
               && var3.method_1569()
               && !var0.method_5765()
               && !var0.method_5799()
               && !var0.method_5771()
               && !var3.field_1724.method_31549().field_7479
               && !var3.field_1724.method_6128()) {
               AirStuckModule var4 = AirStuckModule.U();
               ElytraMotionModule var5 = ElytraMotionModule.N();
               FlyModule var6 = FlyModule.W();
               return (var4 == null || !var4.E()) && (var5 == null || !var5.k()) && (var6 == null || !var6.P()) ? l(var2.L.getValue().intValue()) : var1;
            } else {
               return var1;
            }
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   @Override
   public Set<ClientState575> getNetworkImpacts() {
      return Set.of(ClientState575.F);
   }

   @Override
   public void onEnable() {
      ClientLog.v("NoJumpDelay", "Native grounded jump cooldown: {} ticks", this.L.getValue().intValue());
   }

   @Override
   public String getStatus() {
      int var1 = this.L.getValue().intValue();
      return var1 == 0 ? "Ready immediately" : var1 + (var1 == 1 ? " tick cooldown" : " ticks cooldown");
   }
}
