package com.blacklistclient.module;

import com.blacklistclient.RenderPipelineSupport287;
import com.blacklistclient.ClientLog;

public final class WorldColorModule extends Module {
   private static WorldColorModule p;
   public final NumericSetting t = this.addSetting(new NumericSetting("Saturation", "Color intensity", 1.0, 0.0, 2.0, 0.05));
   public final NumericSetting y = this.addSetting(new NumericSetting("Contrast", "Mid-tone contrast", 1.0, 0.5, 1.5, 0.025));
   public final NumericSetting S = this.addSetting(new NumericSetting("Exposure", "Exposure stops", 0.0, -2.0, 2.0, 0.05));
   public final NumericSetting w = this.addSetting(new NumericSetting("Gamma", "Display gamma adjustment", 1.0, 0.5, 2.0, 0.05));
   public final ClientSupport572 g = this.addSetting(new ClientSupport572("Tint", "Overall multiplicative tint", -1));
   public final ClientSupport572 T = this.addSetting(new ClientSupport572("Shadow Tint", "Dark-region tint", -1));
   public final ClientSupport572 Y = this.addSetting(new ClientSupport572("Highlight Tint", "Bright-region tint", -1));
   public final NumericSetting j = this.addSetting(new NumericSetting("Vignette", "Subtle edge darkening", 0.0, 0.0, 0.4, 0.01));
   public final ClientSupport572 k = this.addSetting(new ClientSupport572("Ambient Color", "Flat tint of native world lighting", -5342721));
   public final NumericSetting P = this.addSetting(new NumericSetting("Ambient Strength", "Lighting tint strength; zero keeps native lighting", 0.0, 0.0, 1.0, 0.05));

   public WorldColorModule() {
      super("WorldColor", "Adjust world colors", Category.RENDER, -1);
      p = this;
      this.k.O(() -> this.P.getValue() > 0.0);
   }

   public static WorldColorModule n() {
      return p;
   }

   public boolean O() {
      return this.isEnabled() ? this.isRuntimeActive() : false;
   }

   @Override
   public void onEnable() {
      ClientLog.G(
         "WorldColor",
         "Native lighting tint enabled; color={}; strength={}; grading controls retained",
         Integer.toHexString(this.k.getValue()),
         this.P.getValue()
      );
   }

   @Override
   public void onDisable() {
      RenderPipelineSupport287.P();
   }
}
