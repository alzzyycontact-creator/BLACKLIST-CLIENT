package com.blacklistclient;

import com.blacklistclient.module.Category;
import com.blacklistclient.module.Module;

public final class WavingFoliageModule extends Module {
   private static WavingFoliageModule j;
   public final com.blacklistclient.module.BooleanSetting S = this.addSetting(new com.blacklistclient.module.BooleanSetting("Leaves", "Leaves and vines sway", true));
   public final com.blacklistclient.module.BooleanSetting K = this.addSetting(
      new com.blacklistclient.module.BooleanSetting("Trees", "Bend natural trees from their planted base; log buildings stay still", true)
   );
   public final com.blacklistclient.module.BooleanSetting v = this.addSetting(
      new com.blacklistclient.module.BooleanSetting("Plants", "Grass, flowers, crops and saplings bend from their base", true)
   );
   public final com.blacklistclient.module.NumericSetting z = this.addSetting(new com.blacklistclient.module.NumericSetting("Strength", "How far foliage sways", 1.0, 0.2, 3.0, 0.1));
   public final com.blacklistclient.module.NumericSetting Q = this.addSetting(new com.blacklistclient.module.NumericSetting("Speed", "Wind animation speed", 1.0, 0.2, 3.0, 0.1));
   public final com.blacklistclient.module.NumericSetting G = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Gusts", "Variation in wind strength, percent", 60.0, 0.0, 100.0, 5.0)
   );

   public WavingFoliageModule() {
      super("Waving Foliage", "Trees, grass, flowers and crops sway in wind and passing gusts", Category.RENDER, -1);
      j = this;
      this.K.O(() -> this.S.getValue());
      this.S.a(var1 -> this.L());
      this.K.a(var1 -> this.L());
      this.v.a(var1 -> this.L());
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() && RenderPipelineSupport632.k$asboolean() ? "Material fallback" : "";
   }

   public static WavingFoliageModule y() {
      return j;
   }

   private void L() {
      RenderPipelineSupport632.O();
   }

   @Override
   public void onEnable() {
      this.L();
   }

   @Override
   public void onDisable() {
      this.L();
      RenderPipelineSupport632.B();
   }
}
