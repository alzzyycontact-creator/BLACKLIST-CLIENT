package com.blacklistclient.module;

import com.blacklistclient.ClientLog;
import com.blacklistclient.RenderPipelineSupport658;
import java.util.List;
import java.util.Locale;

public final class FlameHandsModule extends Module {
   private static FlameHandsModule i;
   public final ChoiceSetting r = this.addSetting(new ChoiceSetting("Hands", "Hands that emit flames", "Both", "Both", "Main Only", "Off Only"));
   public final ChoiceSetting T = this.addSetting(new ChoiceSetting("Render Mode", "Reference particle texture", "Bloom", "Bloom", "Glow"));
   public final ChoiceSetting A = this.addSetting(new ChoiceSetting("Color Mode", "Particle color animation", "Static", "Static", "Gradient", "Rainbow"));
   public final ClientSupport572 I = this.addSetting(new ClientSupport572("Primary Color", "Color at emission", -45036));
   public final ClientSupport572 m = this.addSetting(new ClientSupport572("Secondary Color", "Gradient destination", -14336));
   public final NumericSetting E = this.addSetting(A("Size", "Particle diameter", 0.25, 0.05, 0.8, 0.01));
   public final NumericSetting P = this.addSetting(A("Density", "Particles emitted per second per hand", 100.0, 10.0, 300.0, 5.0));
   public final NumericSetting g = this.addSetting(A("Lifetime", "Particle life in seconds", 0.35, 0.1, 2.0, 0.05));
   public final NumericSetting L = this.addSetting(A("Buoyancy", "Upward acceleration", 0.5, 0.0, 2.0, 0.05));
   public final NumericSetting H = this.addSetting(A("Turbulence", "Random swirling motion", 0.3, 0.0, 1.0, 0.05));
   public final NumericSetting D = this.addSetting(A("Inertia Lag", "Response to camera and player movement", 0.5, 0.0, 1.0, 0.05));
   public final BooleanSetting C = this.addSetting(new BooleanSetting("Only When Holding", "Emit only from hands holding an item", false));

   private static NumericSetting A(final String var0, String var1, double var2, double var4, double var6, final double var8) {
      return new NumericSetting(var0, var1, var2, var4, var6, var8) {
         @Override
         public String getDisplayName() {
            return var0.equals("Inertia Lag") ? "Inertia/Lag" : var0;
         }

         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, var8 >= 1.0 ? "%.0f" : "%.2f", this.getValue());
         }
      };
   }

   public FlameHandsModule() {
      super("Flame Hands", "Animated flames attached to first-person hands", Category.VISUALS, -1);
      i = this;
      this.I.O(() -> !this.A.G("Rainbow"));
      this.m.O(() -> this.A.G("Gradient"));
      this.r.a(var0 -> RenderPipelineSupport658.E());
      this.C.a(var0 -> RenderPipelineSupport658.E());
   }

   public static FlameHandsModule L() {
      return i;
   }

   public List<Setting<?>> F() {
      return List.of(this.r, this.C, this.T, this.E, this.P, this.g);
   }

   public List<Setting<?>> n() {
      return List.of(this.A, this.I, this.m);
   }

   public List<Setting<?>> R() {
      return List.of(this.L, this.H, this.D);
   }

   public boolean K(boolean var1, boolean var2) {
      return !this.isEnabled() ? false : (!this.C.getValue() || var2) && (!this.r.G("Main Only") || var1) && (!this.r.G("Off Only") || !var1);
   }

   public RenderPipelineSupport658.w j() {
      return new RenderPipelineSupport658.w(
         this.E.getValue().floatValue(),
         this.P.getValue().floatValue(),
         this.g.getValue().floatValue(),
         this.L.getValue().floatValue(),
         this.H.getValue().floatValue(),
         this.D.getValue().floatValue(),
         this.I.getValue(),
         this.m.getValue(),
         this.A.getValue()
      );
   }

   @Override
   public void onEnable() {
      RenderPipelineSupport658.E();
      ClientLog.v("FlameHands", "Activated hand-attached reference particles");
   }

   @Override
   public void onDisable() {
      RenderPipelineSupport658.E();
      ClientLog.v("FlameHands", "Cleared both hand particle histories");
   }

   @Override
   public void onTick() {
      RenderPipelineSupport658.N();
   }
}
