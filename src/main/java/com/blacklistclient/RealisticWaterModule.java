package com.blacklistclient;

import com.blacklistclient.module.Category;
import com.blacklistclient.module.Module;

public final class RealisticWaterModule extends Module {
   private static RealisticWaterModule g;
   public final com.blacklistclient.module.NumericSetting W = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Intensity", "Strength of the water material, percent", 100.0, 0.0, 100.0, 5.0)
   );
   public final com.blacklistclient.module.NumericSetting Y = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Waves", "Height of rolling surface waves, percent", 60.0, 0.0, 100.0, 5.0)
   );
   public final com.blacklistclient.module.BooleanSetting G = this.addSetting(
      new com.blacklistclient.module.BooleanSetting("World reflections", "Reflect visible surroundings; costs GPU time", true)
   );
   public final com.blacklistclient.module.BooleanSetting E = this.addSetting(new com.blacklistclient.module.BooleanSetting("Foam", "Shoreline foam and waterfall streaks", true));
   public final com.blacklistclient.module.BooleanSetting V = this.addSetting(new com.blacklistclient.module.BooleanSetting("Caustics", "Sunlight patterns on the bed of shallow water", true));
   public final com.blacklistclient.module.BooleanSetting f = this.addSetting(
      new com.blacklistclient.module.BooleanSetting("Underwater", "Clear depth color, light shafts and caustics beneath water", true)
   );
   public final com.blacklistclient.module.BooleanSetting M = this.addSetting(
      new com.blacklistclient.module.BooleanSetting(
         "Volumetric", "Poured or newly released water becomes persistent droplets; real fluid still controls swimming and drowning", false
      )
   );

   public RealisticWaterModule() {
      super("Realistic Water", "Rolling waves, reflections, refraction, depth color and shoreline foam", Category.RENDER, -1);
      g = this;
      this.M.a(var0 -> {
         VectorGeometrySupport344.v();
         RenderPipelineSupport632.O();
      });
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() && RenderPipelineSupport632.k$asboolean() ? "Material fallback" : "";
   }

   public static RealisticWaterModule C() {
      return g;
   }

   @Override
   public void onEnable() {
      RenderPipelineSupport632.O();
   }

   @Override
   public void onDisable() {
      VectorGeometrySupport344.v();
      RenderPipelineSupport632.O();
      RenderPipelineSupport632.B();
   }

   public static boolean d() {
      if (g != null && g.isEnabled()) {
         RealisticWaterModule var0 = g;
         return var0 != null && var0.isRuntimeActive() && var0.f.getValue() && RenderPipelineSupport632.S();
      } else {
         return false;
      }
   }
}
