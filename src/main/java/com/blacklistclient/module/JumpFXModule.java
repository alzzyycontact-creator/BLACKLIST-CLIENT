package com.blacklistclient.module;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.BlackListBrandGeometry;
import com.blacklistclient.WorldOutlineGeometry;
import com.blacklistclient.AwtGeometrySupport329;
import com.blacklistclient.ClientData346;
import com.blacklistclient.WorldEffectRenderer;
import com.blacklistclient.VectorGeometrySupport361;
import com.blacklistclient.VectorGeometrySupport377;
import com.blacklistclient.RenderPipelineSupport498;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport628;
import com.blacklistclient.ParticleSpawnParameters;
import com.blacklistclient.VectorGeometrySupport740;
import com.blacklistclient.SharedOutlineGeometry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2394;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3726;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_746;

public final class JumpFXModule extends Module {
   private static JumpFXModule w;
   private final ChoiceSetting P = this.addSetting(
      new ChoiceSetting(
         "Mode",
         "Terrain outlines, stars and Clarity jump effects",
         "BlackList",
         "Terrain",
         "BlackList",
         "Ripple",
         "Shockwave",
         "Rune",
         "Bloom",
         "Corona",
         "Vortex",
         "Spectrum",
         "Cloud",
         "End Rod",
         "Crit",
         "Flame",
         "Soul Flame",
         "Happy Villager"
      )
   );
   private final ChoiceSetting D = this.addSetting(new ChoiceSetting("Trigger", "Movement transition", "Land", "Jump", "Land", "Both"));
   private final NumericSetting E = this.addSetting(new NumericSetting("Maximum Radius", "Blocks", 1.0, 1.0, 8.0, 0.25));
   private final NumericSetting u = this.addSetting(new NumericSetting("Pulse Duration", "Seconds", 1.0, 0.3, 3.0, 0.05));
   private final NumericSetting m = this.addSetting(new NumericSetting("Wave Width", "Soft wave band in blocks", 0.9, 0.5, 3.0, 0.05));
   private final NumericSetting H = this.addSetting(new NumericSetting("Outline Thickness", "World-space stroke width", 0.04, 0.005, 0.08, 0.005) {
      @Override
      public String getValueAsString() {
         return String.format(Locale.ROOT, "%.3f", this.getValue());
      }
   });
   private final ChoiceSetting s = this.addSetting(new ChoiceSetting("Color Theme", "Theme gradient, white or custom color", "Custom", "Theme", "White", "Custom"));
   private final ClientSupport572 A = this.addSetting(new ClientSupport572("Color", "Custom outline color", -15204097));
   private final NumericSetting R = this.addSetting(new NumericSetting("Opacity", "Outline opacity", 0.35, 0.05, 1.0, 0.05));
   private final NumericSetting x = this.addSetting(new NumericSetting("Glow Intensity", "Soft strokes and quality-controlled bloom", 2.0, 0.0, 2.0, 0.05));
   private final ClientSupport572 t = this.addSetting(new ClientSupport572("Circle Colour", "Primary circle color", -9452545));
   private final ClientSupport572 a = this.addSetting(new ClientSupport572("Circle Colour 2", "Secondary circle color", -3703297));
   private final NumericSetting h = this.addSetting(new NumericSetting("Circle Size", "Circle scale in blocks", 1.6, 0.5, 6.0, 0.1));
   private final NumericSetting S = this.addSetting(new NumericSetting("Circle Duration", "Seconds", 0.9, 0.2, 3.0, 0.1));
   private final BooleanSetting T = this.addSetting(new BooleanSetting("Circle Through Walls", "Show circles through terrain", false));
   private final NumericSetting p = this.addSetting(new NumericSetting("Radius", "Particle ring radius in blocks", 0.6, 0.1, 3.0, 0.1));
   private final NumericSetting B = this.addSetting(new NumericSetting("Points", "Particles per jump or landing", 16.0, 4.0, 64.0, 1.0));
   private final BooleanSetting K = this.addSetting(new BooleanSetting("Only Sprinting", "Emit Clarity effects only while sprinting", false));
   private final VectorGeometrySupport377.j g = new VectorGeometrySupport377.j();
   private final ArrayList<class_703> L = new ArrayList<>();
   private JumpFXModule.e j;
   private final VectorGeometrySupport361 l = new VectorGeometrySupport361();
   private final VectorGeometrySupport740 C = new VectorGeometrySupport740();
   private Object d;
   private Object W;

   public JumpFXModule() {
      super("JumpFX", "Show glowing effects on jumps and landings", Category.VISUALS, -1);
      w = this;
      this.A.O(() -> this.V() && this.s.G("Custom"));

      for (Setting var2 : List.of(this.E, this.u, this.H, this.s, this.R)) {
         var2.O(this::V);
      }

      for (Setting var5 : List.of(this.t, this.a, this.h, this.S, this.T)) {
         var5.O(() -> VectorGeometrySupport377.U(this.P.getValue()) >= 0);
      }

      for (NumericSetting var6 : List.of(this.p, this.B)) {
         var6.O(() -> VectorGeometrySupport377.b(this.P.getValue()));
      }

      this.K.O(() -> VectorGeometrySupport377.F(this.P.getValue()));
      this.x.O(() -> this.V() || VectorGeometrySupport377.U(this.P.getValue()) >= 0);
      this.m.O(() -> this.P.G("Terrain"));
      this.P.a(var1 -> {
         this.R();
         ClientLog.G("JumpFX", "Mode changed: {}; active pulses cleared", var1);
      });
   }

   public Setting<?> K() {
      return this.P;
   }

   public List<Setting<?>> l() {
      return List.of(this.P, this.D, this.K);
   }

   public List<Setting<?>> i$asList() {
      return List.of(this.E, this.u, this.m, this.H, this.h, this.S, this.T, this.p, this.B);
   }

   public List<Setting<?>> d() {
      return List.of(this.s, this.A, this.R, this.x, this.t, this.a);
   }

   public static JumpFXModule p() {
      return w;
   }

   @Override
   public void onEnable() {
      this.w();
      ClientLog.G("JumpFX", "Enabled; mode={}, trigger={}, bounded world effects and native particles", this.P.getValue(), this.D.getValue());
   }

   @Override
   public void onDisable() {
      this.w();
   }

   private boolean V() {
      return this.P.G("Terrain") || this.P.G("BlackList");
   }

   private void R() {
      this.C.B();
      this.g.k();
      this.j = null;

      for (class_703 var2 : this.L) {
         var2.method_3085();
      }

      this.L.clear();
      RenderPipelineSupport498.d();
   }

   public void w() {
      this.l.g();
      this.R();
      this.d = this.W = null;
   }

   public void I() {
      if (this.isEnabled()) {
         this.j = null;
         int var1 = VectorGeometrySupport377.U(this.P.getValue());
         if (this.isRuntimeActive() && var1 >= 0 && !this.g.D().isEmpty()) {
            this.j = new JumpFXModule.e(
               var1, this.t.getValue(), this.h.getValue(), this.S.getValue(), this.T.getValue(), this.x.getValue().floatValue(), ClientSupport628.x()
            );
            RenderPipelineSupport498.E(this.a.getValue());
         }
      }
   }

   private boolean h() {
      class_746 var1 = this.getPlayer();
      Module var2 = BlackListClient.b().G().j("Fly");
      Module var3 = BlackListClient.b().G().j("Freecam");
      return var1 != null
         && var1.method_5805()
         && !var1.method_7325()
         && !var1.method_5799()
         && !var1.method_5771()
         && !var1.method_6101()
         && !var1.method_5765()
         && !var1.method_6128()
         && !var1.method_31549().field_7479
         && (var2 == null || !var2.isOperational())
         && (var3 == null || !var3.isOperational());
   }

   private VectorGeometrySupport361.n Q() {
      class_746 var1 = this.getPlayer();
      if (this.d != getMc().field_1687 || this.W != var1) {
         this.w();
         this.d = getMc().field_1687;
         this.W = var1;
      }

      return new VectorGeometrySupport361.n(this.d, var1, var1.method_73189(), var1.method_24828(), this.h());
   }

   public void i$asvoid() {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.isInGame()) {
            this.K(this.l.M(this.Q()));
         }
      }
   }

   public void v() {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.isInGame()) {
            this.C.U(ClientSupport628.K());
            this.g.Y(ClientSupport628.K(), this.S.getValue());
            this.L.removeIf(var0 -> !var0.method_3086());
            this.K(this.l.r(this.Q()));
         } else {
            this.w();
         }
      }
   }

   private void K(VectorGeometrySupport361.y var1) {
      if (VectorGeometrySupport361.T(this.D.getValue(), var1.event())) {
         if (!this.V()) {
            if (!this.K.getValue() || this.getPlayer().method_5624()) {
               int var7 = VectorGeometrySupport377.U(this.P.getValue());
               if (var7 >= 0) {
                  this.g.A(new VectorGeometrySupport377.m(var1.source(), ClientSupport628.K(), ThreadLocalRandom.current().nextFloat()));
               } else {
                  class_2394 var3 = VectorGeometrySupport377.y(this.P.getValue());
                  if (var3 == null) {
                     return;
                  }

                  for (class_243 var5 : VectorGeometrySupport377.C(var1.source(), this.p.getValue(), this.B.getValue().intValue())) {
                     if (this.L.size() == 384) {
                        this.L.removeFirst().method_3085();
                     }

                     class_703 var6 = getMc().field_1713.method_3056(var3, var5.field_1352, var5.field_1351, var5.field_1350, 0.0, 0.02, 0.0);
                     if (var6 != null) {
                        this.L.add(var6);
                     }
                  }
               }
            }
         } else {
            VectorGeometrySupport740.f var2 = this.I(var1.source(), ClientSupport628.K(), this.P.G("Terrain") ? this.N(var1.source().field_1351) : null);
            if (var2 != null) {
               this.C.s(var2);
            }
         }
      }
   }

   public VectorGeometrySupport740.f I(class_243 var1, double var2, WorldOutlineGeometry.o var4) {
      if (this.isEnabled()) {
         if (!this.V()) {
            return null;
         }

         boolean var5 = this.P.G("BlackList");
         var var6 = var5 ? BlackListBrandGeometry.EDGES : WorldOutlineGeometry.E(var1, this.E.getValue(), var4);
         if (var6.isEmpty()) {
            return null;
         }

         int var7 = this.s.G("Theme") ? ClientData346.a : (this.s.G("White") ? -1 : this.A.getValue());
         int var8 = this.s.G("Theme") ? ClientData346.f : var7;
         return new VectorGeometrySupport740.f(
            var1,
            var2,
            this.E.getValue(),
            this.u.getValue(),
            this.m.getValue(),
            this.H.getValue(),
            var7,
            var8,
            this.R.getValue(),
            this.x.getValue(),
            var6,
            var5 ? VectorGeometrySupport740.o.Q : VectorGeometrySupport740.o.R
         );
      } else {
         return null;
      }
   }

   private WorldOutlineGeometry.o N(double var1) {
      class_638 var3 = getMc().field_1687;
      class_3726 var4 = class_3726.method_16195(this.getPlayer());
      return (var4x, var5) -> {
         ArrayList<net.minecraft.class_238> var6 = new ArrayList<>();
         int var7 = (int)Math.floor(var1);

         for (int var8 = var7 - 3; var8 <= var7 + 3; var8++) {
            class_2338 var9 = new class_2338(var4x, var8, var5);
            if (var3.method_22340(var9)) {
               class_2680 var10 = var3.method_8320(var9);
               if (var10.method_26227().method_15769()) {
                  for (class_238 var12 : var10.method_26194(var3, var9, var4).method_1090()) {
                     var6.add(var12.method_989(var4x, var8, var5));
                     if (var6.size() > 32) {
                        return var6;
                     }
                  }
               }
            }
         }

         return var6;
      };
   }

   public boolean n() {
      return !this.isEnabled()
         ? false
         : this.isRuntimeActive() && (this.j != null && this.j.glow() > 0.0F || this.C.e().stream().anyMatch(var0 -> var0.glow() > 0.0));
   }

   public void Y(WorldEffectRenderer var1, boolean var2) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive()) {
            if (this.j != null) {
               JumpFXModule.e var3 = this.j;
               float var4 = var2 ? Math.clamp(var3.glow() * 0.2F, 0.0F, 1.0F) : 1.0F;
               if (var4 > 0.0F) {
                  for (VectorGeometrySupport377.m var6 : this.g.D()) {
                     float var7 = (float)((var3.now() - var6.born()) / var3.duration());
                     if (var7 >= 0.0F && var7 < 1.0F) {
                        var1.f(var6.source(), var3.size(), var7, var6.seed(), var3.primary(), var3.style(), var3.walls(), var4);
                     }
                  }
               }
            }

            var1.blend(ParticleSpawnParameters.Blend.l);
            double var31 = ClientSupport628.x();

            for (VectorGeometrySupport740.f var33 : this.C.e()) {
               if (!var2 || !(var33.glow() <= 0.0)) {
                  double var34 = Math.clamp((var31 - var33.born()) / var33.duration(), 0.0, 1.0);
                  int var9 = AwtGeometrySupport329.W(var33.from(), var33.to(), var34);
                  int var10 = var33.style() == VectorGeometrySupport740.o.Q ? 1 : 0;
                  double var11 = var10 != 0 ? VectorGeometrySupport740.c(var33, var31) : 1.0;

                  for (WorldOutlineGeometry.e var14 : var33.edges()) {
                     double var15 = (var10 != 0 ? VectorGeometrySupport740.b(var33, var31) : VectorGeometrySupport740.k(var33, var14.distance(), var31)) * var33.opacity();
                     if (!(var15 < 0.003)) {
                        class_243 var17 = var14.from();
                        class_243 var18 = var14.to();
                        double var19 = var17.field_1352;
                        double var21 = var17.field_1351;
                        double var23 = var17.field_1350;
                        double var25 = var18.field_1352;
                        double var27 = var18.field_1351;
                        double var29 = var18.field_1350;
                        if (var10 != 0) {
                           var19 = SharedOutlineGeometry.A(var33.source().field_1352, var19, var11);
                           var23 = SharedOutlineGeometry.A(var33.source().field_1350, var23, var11);
                           var25 = SharedOutlineGeometry.A(var33.source().field_1352, var25, var11);
                           var29 = SharedOutlineGeometry.A(var33.source().field_1350, var29, var11);
                           var21 = var27 = var33.source().field_1351 + 0.012;
                        }

                        w(var1, var33, var2, var9, var15, var19, var21, var23, var25, var27, var29);
                     }
                  }
               }
            }

            var1.blend(ParticleSpawnParameters.Blend.G);
         }
      }
   }

   private static void w(
      WorldEffectRenderer var0, VectorGeometrySupport740.f var1, boolean var2, int var3, double var4, double var6, double var8, double var10, double var12, double var14, double var16
   ) {
      if (var2) {
         int var18 = AwtGeometrySupport329.R(var3, var4 * var1.glow() * 0.2);
         var0.g(var6, var8, var10, var12, var14, var16, var1.thickness() * 2.0, var1.thickness() * 2.0, var18, var18);
      } else {
         for (int var22 = 0; var22 < 3 && var1.glow() > 0.0; var22++) {
            double var19 = var1.thickness() * (2.0 + var22 * 1.5);
            int var21 = AwtGeometrySupport329.R(var3, var4 * var1.glow() * 0.065 / (var22 + 1));
            var0.g(var6, var8, var10, var12, var14, var16, var19, var19, var21, var21);
         }

         int var23 = AwtGeometrySupport329.R(AwtGeometrySupport329.W(var3, var3 & 0xFF000000 | 16777215, 0.4), var4);
         var0.g(var6, var8, var10, var12, var14, var16, var1.thickness(), var1.thickness(), var23, var23);
      }
   }

   private record e(int style, int primary, double size, double duration, boolean walls, float glow, double now) {
   }
}
