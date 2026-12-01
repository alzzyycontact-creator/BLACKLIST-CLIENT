package com.blacklistclient.module;

import com.blacklistclient.RenderPipelineSupport258;
import com.blacklistclient.ClientLog;

public final class MotionBlurModule extends Module {
   private static MotionBlurModule j;
   public final ChoiceSetting s = this.addSetting(new ChoiceSetting("Mode", "Smooth follows camera turns; Classic blends recent frames", "Smooth", "Smooth", "Classic"));
   public final NumericSetting h = this.addSetting(new NumericSetting("Strength", "Shutter length; higher leaves longer streaks", 0.5, 0.1, 1.0, 0.05));
   public final ChoiceSetting p = this.addSetting(new ChoiceSetting("Quality", "Samples along each streak", "Medium", "Low", "Medium", "High"));
   public final NumericSetting N = this.addSetting(new NumericSetting("Max Length", "Longest streak as a percent of the screen", 12.0, 2.0, 25.0, 1.0));

   public MotionBlurModule() {
      super("Motion Blur", "Smooth camera motion blur", Category.RENDER, -1);
      j = this;
      this.p.O(() -> this.s.getValue().equals("Smooth"));
      this.N.O(() -> this.s.getValue().equals("Smooth"));
   }

   public static MotionBlurModule L() {
      return j;
   }

   @Override
   public void onEnable() {
      ClientLog.G("MotionBlur", "Enabled; mode={}; strength={}; quality={}", this.s.getValue(), this.h.getValue(), this.p.getValue());
   }

   @Override
   public void onDisable() {
      RenderPipelineSupport258.M();
   }
}
