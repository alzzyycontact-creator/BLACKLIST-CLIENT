package com.blacklistclient;

import com.blacklistclient.module.Category;
import com.blacklistclient.module.Module;

public final class WetGroundModule extends Module {
   private static WetGroundModule p;
   public final com.blacklistclient.module.ChoiceSetting b = this.addSetting(
      new com.blacklistclient.module.ChoiceSetting("Style", "Patches of puddles or a reflective sheet across exposed ground", "Puddles", "Puddles", "Flooded")
   );
   public final com.blacklistclient.module.NumericSetting f = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Puddles", "Coverage of exposed ground, percent", 45.0, 0.0, 100.0, 5.0)
   );
   public final com.blacklistclient.module.NumericSetting r = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Wetness", "Soaked look: darker soil, wider puddles and mirror-like reflections, percent", 50.0, 0.0, 100.0, 5.0)
   );
   public final com.blacklistclient.module.NumericSetting q = this.addSetting(
      new com.blacklistclient.module.NumericSetting("Shine", "Strength of sky, world and sun reflections, percent", 70.0, 0.0, 100.0, 5.0)
   );
   public final com.blacklistclient.module.BooleanSetting n = this.addSetting(
      new com.blacklistclient.module.BooleanSetting("World reflections", "Reflect visible trees, buildings and entities; costs GPU time", true)
   );
   public final com.blacklistclient.module.BooleanSetting m = this.addSetting(new com.blacklistclient.module.BooleanSetting("Raindrops", "Expanding rings disturb puddle reflections", true));
   public final com.blacklistclient.module.BooleanSetting A = this.addSetting(new com.blacklistclient.module.BooleanSetting("Wetter in rain", "Rain increases puddle coverage and sheen", true));

   public WetGroundModule() {
      super("Wet Ground", "Damp soil, reflective puddles and rain rings on exposed terrain", Category.RENDER, -1);
      p = this;
      this.f.O(() -> this.b.G("Puddles"));
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() && RenderPipelineSupport632.M() ? "Material fallback" : "";
   }

   public static WetGroundModule M() {
      return p;
   }

   @Override
   public void onEnable() {
      RenderPipelineSupport632.w();
   }

   @Override
   public void onDisable() {
      RenderPipelineSupport632.B();
   }
}
