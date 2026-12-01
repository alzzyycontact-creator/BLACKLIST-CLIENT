package com.blacklistclient.module;

import com.blacklistclient.ClientSupport244;
import com.blacklistclient.ClientSupport249;
import com.blacklistclient.ClientData346;
import com.blacklistclient.WorldEffectRenderer;
import com.blacklistclient.VectorGeometrySupport447;
import com.blacklistclient.VectorGeometrySupport510;
import com.blacklistclient.ClientLog;
import java.util.List;
import net.minecraft.class_12075;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2874.class_12326;
import net.minecraft.class_2902.class_2903;

public final class CelestialWeatherModule extends Module implements com.blacklistclient.MinecraftClientSupport542 {
   private static CelestialWeatherModule L;
   public final ChoiceSetting O = this.addSetting(
      new ChoiceSetting("Style", "Local celestial atmosphere", "Meteor Shower", "Meteor Shower", "Stardust", "Astral Rain", "Glowing Snow")
   );
   public final NumericSetting l = this.g("Density", "Emission strength within the weather budget", 1.0, 0.1, 4.0, 0.1);
   public final NumericSetting d = this.g("Speed", "Flight and floating motion", 1.0, 0.0, 3.0, 0.1);
   public final NumericSetting B = this.g("Size", "Meteor cores, dust, droplets and snowflakes", 1.0, 0.4, 2.5, 0.1);
   public final BooleanSetting o = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
   public final ClientSupport572 s = this.addSetting(new ClientSupport572("Color", "Celestial cores and dust", -2561281));
   public final ClientSupport572 G = this.addSetting(new ClientSupport572("Secondary Color", "Celestial tails and contact glow", -6059009));
   public final BooleanSetting z = this.addSetting(new BooleanSetting("Bloom", "Use shared world glow", true));
   public final NumericSetting C = this.g("Radius", "World-space emission region in blocks", 28.0, 8.0, 48.0, 1.0);
   public final NumericSetting h = this.g("Wind Strength", "Coherent horizontal drift", 0.8, 0.0, 6.0, 0.1);
   public final BooleanSetting j = this.addSetting(new BooleanSetting("Surface Impacts", "Selected nearby flights contact actual block surfaces", true));
   public final NumericSetting N = this.g("Render Distance", "Fade celestial weather beyond this distance", 80.0, 24.0, 128.0, 4.0);
   public final ChoiceSetting R = this.addSetting(new ChoiceSetting("Dimension Filter", "Choose where local weather appears", "Overworld", "Overworld", "All"));
   public final ChoiceSetting X = this.addSetting(new ChoiceSetting("Indoors", "Fade weather when the camera is sheltered", "Fade", "Fade", "Allow"));
   private final VectorGeometrySupport510.Type_q k = this::B;
   private final VectorGeometrySupport510 e = new VectorGeometrySupport510();
   private Object n;
   private Object A;
   private class_243 W;
   private int u;
   private boolean b;
   private boolean t;

   public CelestialWeatherModule() {
      super("Celestial Weather", "Meteor showers, stardust, luminous rain and glowing snow", Category.VISUALS, -1);
      L = this;
      this.s.O(() -> !this.o.getValue());
      this.G.O(() -> !this.o.getValue());
      this.j.O(() -> !this.O.G("Stardust") && !this.O.G("Glowing Snow"));
      this.X.O(() -> !this.O.G("Glowing Snow"));
      this.O.a(var1 -> this.clear());
      this.R.a(var1 -> this.clear());
   }

   private NumericSetting g(String var1, String var2, double var3, double var5, double var7, double var9) {
      return this.addSetting(new NumericSetting(var1, var2, var3, var5, var7, var9));
   }

   public List<Setting<?>> appearanceSettings() {
      return List.of(this.O, this.l, this.d, this.B);
   }

   public List<Setting<?>> l() {
      return List.of(this.o, this.s, this.G, this.z);
   }

   public List<Setting<?>> t() {
      return List.of(this.C, this.h, this.j, this.N, this.R, this.X);
   }

   public static CelestialWeatherModule D() {
      return L;
   }

   public VectorGeometrySupport510 u() {
      return this.e;
   }

   public VectorGeometrySupport510.a i() {
      VectorGeometrySupport510.Type_s var1 = this.O.G("Stardust") ? VectorGeometrySupport510.Type_s.K : (this.O.G("Astral Rain") ? VectorGeometrySupport510.Type_s.i : (this.O.G("Glowing Snow") ? VectorGeometrySupport510.Type_s.F : VectorGeometrySupport510.Type_s.q));
      return new VectorGeometrySupport510.a(
         var1,
         this.l.getValue(),
         this.C.getValue(),
         this.d.getValue(),
         this.B.getValue(),
         this.h.getValue(),
         this.N.getValue(),
         this.o.getValue() ? ClientData346.a : this.s.getValue(),
         this.o.getValue() ? ClientData346.f : this.G.getValue(),
         this.z.getValue(),
         this.j.getValue(),
         ClientSupport244.Y(256)
      );
   }

   @Override
   public String effectName() {
      return "Celestial Weather";
   }

   @Override
   public void tick(class_310 var1) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && var1.field_1687 != null && var1.field_1724 != null && var1.field_1724.method_5805()) {
            this.t = var1.method_1493();
            if (!this.t) {
               class_243 var2 = var1.field_1773.method_19418().method_71156();
               if (this.n != var1.field_1687 || this.A != var1.field_1724 || this.W != null && this.W.method_1025(var2) > 4096.0) {
                  this.clear();
                  this.n = var1.field_1687;
                  this.A = var1.field_1724;
                  ClientLog.v(
                     this.effectName(),
                     "World field initialized; style={}; max flights={}; max sprites={}; max terrain queries/tick={}",
                     this.O.getValue(),
                     256,
                     1024,
                     4
                  );
               }

               this.W = var2;
               if (this.R.G("Overworld") && var1.field_1687.method_8597().comp_5220() != class_12326.field_64386) {
                  this.e.a();
               } else {
                  if (this.u++ % 5 == 0) {
                     class_2338 var3 = class_2338.method_49638(var2);
                     int var4 = this.X.G("Allow") || this.O.G("Glowing Snow") || var1.field_1687.method_22340(var3) && var1.field_1687.method_8311(var3)
                        ? 1
                        : 0;
                     if (var4 != ((this.b) ? 1 : 0)) {
                        ClientLog.v(this.effectName(), "Exposure changed: {}; doorway fade active", var4 != 0 ? "outdoors" : "sheltered");
                     }

                     this.b = ((var4) != 0);
                  }

                  this.e.v(var2, this.i(), this.b, (var1x, var2x) -> VectorGeometrySupport447.c(var1.field_1687, var1x, var2x), this.O.G("Glowing Snow") ? this.k : null);
               }
            }
         } else {
            this.clear();
         }
      }
   }

   private double B(int var1, int var2) {
      class_638 var3 = class_310.method_1551().field_1687;
      return var3 != null && var3.method_8393(var1 >> 4, var2 >> 4) ? var3.method_8624(class_2903.field_13197, var1, var2) : Double.NaN;
   }

   @Override
   public void prepare(float var1, class_12075 var2) {
      if (this.isEnabled()) {
         if (!this.isRuntimeActive()) {
            this.e.a();
         } else {
            this.e.J(var2.field_63078, this.t ? 1.0F : var1, ClientSupport249.k());
         }
      }
   }

   @Override
   public void render(WorldEffectRenderer var1, boolean var2) {
      if (this.isEnabled()) {
         this.e.q(var1, var2);
      }
   }

   @Override
   public boolean glowing() {
      return this.isEnabled() ? this.e.y$asboolean() : false;
   }

   @Override
   public boolean soft() {
      return this.e.f();
   }

   @Override
   public void clear() {
      this.e.a();
      this.n = this.A = null;
      this.W = null;
      this.u = 0;
      this.b = this.t = false;
   }

   @Override
   public void onEnable() {
      this.clear();
      ClientLog.G(this.effectName(), "Enabled {}; isolated weather pool; terrain queries capped at {}/tick", this.O.getValue(), 4);
   }

   @Override
   public void onDisable() {
      this.clear();
   }
}
