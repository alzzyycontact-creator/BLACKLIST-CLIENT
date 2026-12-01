package com.blacklistclient.module;

import com.blacklistclient.VectorGeometrySupport286;
import com.blacklistclient.AwtGeometrySupport329;
import com.blacklistclient.ClientData346;
import com.blacklistclient.VectorGeometrySupport348;
import com.blacklistclient.ParticleSimulation;
import com.blacklistclient.ClientLog;
import com.blacklistclient.VectorGeometrySupport651;
import com.blacklistclient.ParticleSpawnParameters;
import com.blacklistclient.ClientState722;
import com.blacklistclient.RenderSystemSupport765;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1676;
import net.minecraft.class_243;

public final class PlayerTrailModule extends Module {
   private static final int F = 3;
   private final ChoiceSetting y = this.addSetting(new ChoiceSetting("Style", "Movement effect", "Ribbon", "Ribbon", "Glow", "Comet", "Ghost Echo", "Helix", "Stardust"));
   private final ChoiceSetting M = this.addSetting(new ChoiceSetting("Alpha Curve", "Trail lifetime fade", "LINEAR", "LINEAR", "SMOOTH", "FADE_IN_OUT", "HOLD_FADE", "QUICK_FADE"));
   private final ChoiceSetting o = this.addSetting(new ChoiceSetting("Width Curve", "Strand taper", "TAPER_TAIL", "CONSTANT", "TAPER_TAIL", "TAPER_BOTH", "HEAD_HEAVY"));
   private final NumericSetting b = this.addSetting(new NumericSetting("Snapshot Interval", "Seconds between frozen poses", 1.2, 0.1, 4.0, 0.1));
   private final NumericSetting n = this.addSetting(new NumericSetting("Ghost Lifetime", "Seconds until fully faded", 2.4, 0.3, 8.0, 0.1));
   private final NumericSetting t = this.addSetting(new NumericSetting("Maximum Ghosts", "Hard snapshot limit", 6.0, 1.0, 12.0, 1.0));
   private final NumericSetting Y = this.addSetting(new NumericSetting("Ghost Opacity", "Starting opacity", 0.45, 0.05, 0.9, 0.05));
   private final ChoiceSetting Z = this.addSetting(
      new ChoiceSetting("Ghost Style", "Snapshot material", "Original", "Original", "Theme Tint", "Custom Tint", "Hologram", "Silhouette")
   );
   private final ChoiceSetting P = this.addSetting(new ChoiceSetting("Ghost Fade", "Lifetime opacity", "Smooth", "Smooth", "Linear"));
   private final BooleanSetting I = this.addSetting(new BooleanSetting("Player", "Trail behind yourself", true));
   private final BooleanSetting K = this.addSetting(new BooleanSetting("Entities", "Nearby living entities", false));
   private final BooleanSetting f = this.addSetting(new BooleanSetting("Projectiles", "Arrows and projectiles", true));
   private final BooleanSetting E = this.addSetting(new BooleanSetting("Full Body", "Span the whole body instead of a low band at the feet", true));
   private final NumericSetting T = this.addSetting(new NumericSetting("Width", "Strand thickness", 0.12, 0.02, 0.6, 0.01));
   private final NumericSetting N = this.addSetting(new NumericSetting("Lifetime", "Seconds", 1.2, 0.2, 5.0, 0.1));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Bloom", "Submit glow mask", true));
   private final BooleanSetting W = this.addSetting(new BooleanSetting("Smoothing", "Smooth trail curves", true));
   private final ClientSupport572 X = this.addSetting(new ClientSupport572("Color", "Head color", ClientData346.a));
   private final ClientSupport572 c = this.addSetting(new ClientSupport572("Gradient", "Tail color", ClientData346.f));
   private final BooleanSetting D = this.addSetting(new BooleanSetting("Trail Particles", "Style particles shed from the whole body while moving", true));
   private final NumericSetting d = this.addSetting(new NumericSetting("Particle Density", "Particles per block travelled", 1.0, 0.25, 3.0, 0.05));
   private final ParticleSpawnParameters L = new ParticleSpawnParameters();

   public PlayerTrailModule() {
      super("Player Trail", "Leave fading trails and player copies", Category.VISUALS, -1);

      for (Setting var4 : new Setting[]{this.b, this.n, this.t, this.Y, this.Z, this.P}) {
         var4.O(() -> this.y.G("Ghost Echo"));
      }

      for (Setting var8 : new Setting[]{this.M, this.I, this.K, this.f, this.E, this.T, this.N, this.W, this.c}) {
         var8.O(() -> !this.y.G("Ghost Echo"));
      }

      this.d.O(this.D::getValue);
      this.X.O(() -> !this.y.G("Ghost Echo") || this.Z.G("Custom Tint") || this.Z.G("Hologram") || this.Z.G("Silhouette"));
      this.o.O(() -> !this.y.G("Ghost Echo") && !this.y.G("Comet") && !this.y.G("Stardust"));
      this.y.a(var0 -> {
         RenderSystemSupport765.i.S(3);
         RenderSystemSupport765.L.f();
         RenderSystemSupport765.O.d$asvoid();
         RenderSystemSupport765.h.e();
         ClientLog.G("Trails", "Style changed: {}", var0);
      });
   }

   public List<Setting<?>> b() {
      return List.of(this.y, this.I, this.K, this.f, this.E, this.Z);
   }

   public List<Setting<?>> W() {
      return List.of(this.T, this.X, this.c, this.z, this.Y);
   }

   public List<Setting<?>> y() {
      return List.of(this.N, this.M, this.o, this.W, this.D, this.d, this.b, this.n, this.P);
   }

   public List<Setting<?>> u() {
      return List.of(this.t);
   }

   @Override
   public void onEnable() {
      ClientLog.G("Trails", "Style: {}; full body: {}; particles: {} at density {}", this.y.getValue(), this.E.getValue(), this.D.getValue(), this.d.getValue());
      ClientLog.G("GhostEcho", "Snapshot interval: {}s; lifetime: {}s; limit: {}", this.b.getValue(), this.n.getValue(), this.t.getValue());
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         int var10000 = ((this.y.G("Ghost Echo")) ? 1 : 0);
         boolean var11 = false;
         byte var10 = (byte)var10000;
         var10000 = Integer.signum(var10);
         if (((var10000 | -var10000) >>> 31 ^ 1) == 0) {
            VectorGeometrySupport348 var16 = RenderSystemSupport765.h;
            var16.a = this.b.getValue();
            var16.y = this.n.getValue();
            var16.d = this.t.getValue().intValue();
            var16.H = this.Y.getValue();
            var16.U = this.Z.getValue();
            var16.e = this.P.getValue();
            var16.D = this.z.getValue();
            var16.i = this.X.getValue();
            var16.Z();
            int var18 = ((this.D.getValue()) ? 1 : 0);
            boolean var13 = false;
            byte var12 = (byte)var18;
            var18 = Integer.signum(var12);
            if (((var18 | -var18) >>> 31 ^ 1) == 0) {
               this.a(mc.field_1724, mc.field_1724.method_17682(), 1.0);
            }
         } else {
            VectorGeometrySupport286.b var1 = this.y.G("Comet") ? VectorGeometrySupport286.b.P : (this.y.G("Stardust") ? VectorGeometrySupport286.b.p : VectorGeometrySupport286.b.valueOf(this.o.getValue()));
            VectorGeometrySupport651 var2 = RenderSystemSupport765.O;
            var2.E = this.S();
            var2.b = ClientState722.u.valueOf(this.M.getValue());
            var2.g = var1;
            var2.o = this.T.getValue();
            var2.z = this.N.getValue();
            var2.q = this.z.getValue();
            var2.a = this.W.getValue();
            var2.k = this.X.getValue();
            var2.l = this.c.getValue();
            VectorGeometrySupport286 var3 = RenderSystemSupport765.L;
            var3.W = var2.b;
            int var10001 = ((this.y.G("Ribbon")) ? 1 : 0);
            boolean var9 = false;
            byte var8 = (byte)var10001;
            var10001 = Integer.signum(var8);
            var3.V = ((var10001 | -var10001) >>> 31 == 0);
            var3.J = var1;
            int var21 = ((this.y.G("Ribbon")) ? 1 : 0);
            boolean var15 = false;
            byte var14 = (byte)var21;
            var21 = Integer.signum(var14);
            var3.D = ((var21 | -var21) >>> 31 ^ 1) == 0 ? ParticleSpawnParameters.Blend.G : ParticleSpawnParameters.Blend.l;
            var3.d = this.T.getValue();
            var3.K = this.N.getValue();
            var3.R = this.z.getValue();
            var3.L = this.W.getValue();
            var3.T = this.X.getValue();
            var3.m = this.c.getValue();
            if (this.I.getValue()) {
               this.E(mc.field_1724, 1.0);
            }

            int var4 = 0;
            int var5 = 0;

            for (class_1297 var7 : mc.field_1687.method_18112()) {
               if (var7 != mc.field_1724 && !(var7.method_5858(mc.field_1724) > 2304.0)) {
                  if (this.K.getValue() && var7 instanceof class_1309 && var4 < 15) {
                     this.E(var7, 0.35);
                     var4++;
                  } else if (this.f.getValue() && var7 instanceof class_1676) {
                     var3.W(var7.method_5628(), var7.method_73189().method_1031(0.0, 0.15, 0.0));
                     if (++var5 >= 31) {
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private VectorGeometrySupport651.s S() {
      return switch ((String)this.y.getValue()) {
         case "Glow" -> VectorGeometrySupport651.s.h;
         case "Comet" -> VectorGeometrySupport651.s.e;
         case "Helix" -> VectorGeometrySupport651.s.V;
         case "Stardust" -> VectorGeometrySupport651.s.Z;
         default -> VectorGeometrySupport651.s.T;
      };
   }

   private void E(class_1297 var1, double var2) {
      double var4 = this.E.getValue() ? var1.method_17682() : 0.3;
      RenderSystemSupport765.O.F(var1.method_5628(), var1.method_73189(), var4, var1.method_17681());
      if (this.D.getValue()) {
         this.a(var1, var4, var2);
      }
   }

   private void a(class_1297 var1, double var2, double var4) {
      class_243 var6 = var1.method_73189();
      class_243 var7 = new class_243(var1.field_6014, var1.field_6036, var1.field_5969);
      double var8 = var6.method_1022(var7);
      if (var8 > 4.0) {
         var7 = var6;
         var8 = 0.0;
      }

      ThreadLocalRandom var10 = ThreadLocalRandom.current();

      double var11 = switch ((String)this.y.getValue()) {
         case "Glow" -> 8.0;
         case "Comet" -> 9.0;
         case "Helix" -> 6.0;
         case "Stardust" -> 12.0;
         default -> 4.0;
      };
      double var25 = this.y.G("Stardust") ? 0.12 : 0.0;
      double var15 = (var11 * var8 + var25) * this.d.getValue() * var4;
      int var17 = (int)var15 + (var10.nextDouble() < var15 - (int)var15 ? 1 : 0);
      if (var17 != 0) {
         ParticleSpawnParameters var18 = this.L;
         this.q(var18, var2);
         var18.E = var18.h = var1.method_17681() * 1.15;
         double var19 = this.y.G("Comet") ? 7.0 : (this.y.G("Stardust") ? 1.2 : 3.0);
         var18.o = (var7.field_1352 - var6.field_1352) * var19;
         var18.c = (var7.field_1350 - var6.field_1350) * var19;
         double var21 = this.y.G("Comet") ? 0.55 : 0.5;

         for (int var23 = 0; var23 < Math.min(var17, 24); var23++) {
            var18.Q = this.D(var10.nextDouble());
            class_243 var24 = var7.method_35590(var6, var10.nextDouble()).method_1031(0.0, var2 * var21, 0.0);
            RenderSystemSupport765.i.V(var24, var18);
         }
      }
   }

   private void q(ParticleSpawnParameters var1, double var2) {
      int var4 = this.X.getValue();
      int var5 = this.c.getValue();
      var1.t = 3;
      var1.G = 1;
      var1.z = ParticleSpawnParameters.SpawnShape.O;
      var1.A = var2;
      var1.x = ParticleSpawnParameters.Blend.l;
      var1.a = this.z.getValue();
      var1.f = (int)Math.round(140.0 + 260.0 * this.d.getValue());
      var1.l = AwtGeometrySupport329.R(var4, 0.9);
      var1.b = AwtGeometrySupport329.R(var5, 0.25);
      var1.X = 0.0;
      var1.r = 1.0;
      var1.g = 0.0;
      var1.y = 0.0;
      var1.w = 3.0;
      switch ((String)this.y.getValue()) {
         case "Glow":
            var1.M = 0.025;
            var1.F = 0.06;
            var1.i = 0.45;
            var1.B = 0.95;
            var1.O = 0.18;
            var1.d = 0.45;
            var1.R = -0.35;
            var1.j = 1.6;
            var1.v = 0.4;
            var1.D = ClientState722.u.M;
            var1.W = ClientState722.o.D;
            break;
         case "Comet":
            var1.A = var2 * 0.5;
            var1.M = 0.018;
            var1.F = 0.038;
            var1.i = 0.25;
            var1.B = 0.55;
            var1.O = 0.9;
            var1.d = 0.2;
            var1.R = 0.7;
            var1.j = 1.8;
            var1.v = 0.1;
            var1.D = ClientState722.u.i;
            var1.W = ClientState722.o.D;
            var1.b = AwtGeometrySupport329.R(AwtGeometrySupport329.W(var4, var5, 0.6), 0.3);
            break;
         case "Helix":
            var1.M = 0.02;
            var1.F = 0.045;
            var1.i = 0.5;
            var1.B = 0.9;
            var1.O = 0.45;
            var1.d = 0.05;
            var1.R = -0.05;
            var1.j = 1.4;
            var1.v = 0.15;
            var1.X = 3.2;
            var1.r = 1.2;
            var1.D = ClientState722.u.M;
            var1.W = ClientState722.o.I;
            break;
         case "Stardust":
            var1.M = 0.016;
            var1.F = 0.05;
            var1.i = 0.8;
            var1.B = 1.7;
            var1.O = 0.06;
            var1.d = 0.02;
            var1.R = -0.03;
            var1.j = 2.5;
            var1.v = 0.15;
            var1.w = 1.2;
            var1.D = ClientState722.u.b;
            var1.W = ClientState722.o.G;
            var1.l = AwtGeometrySupport329.R(AwtGeometrySupport329.W(var4, -1, 0.35), 0.95);
            var1.b = AwtGeometrySupport329.R(var5, 0.35);
            break;
         default:
            var1.M = 0.02;
            var1.F = 0.045;
            var1.i = 0.55;
            var1.B = 1.0;
            var1.O = 0.06;
            var1.d = 0.08;
            var1.R = -0.04;
            var1.j = 2.0;
            var1.v = 0.25;
            var1.D = ClientState722.u.M;
            var1.W = ClientState722.o.D;
      }
   }

   private ParticleSimulation.Shape D(double var1) {
      return switch ((String)this.y.getValue()) {
         case "Glow" -> var1 < 0.72 ? ParticleSimulation.Shape.f : ParticleSimulation.Shape.P;
         case "Comet" -> var1 < 0.6 ? ParticleSimulation.Shape.E : (var1 < 0.85 ? ParticleSimulation.Shape.P : ParticleSimulation.Shape.L);
         case "Helix" -> var1 < 0.5 ? ParticleSimulation.Shape.t : ParticleSimulation.Shape.f;
         case "Stardust" -> var1 < 0.5 ? ParticleSimulation.Shape.L : (var1 < 0.75 ? ParticleSimulation.Shape.t : ParticleSimulation.Shape.f);
         case "Ghost Echo" -> var1 < 0.6 ? ParticleSimulation.Shape.t : ParticleSimulation.Shape.f;
         default -> var1 < 0.7 ? ParticleSimulation.Shape.x : ParticleSimulation.Shape.f;
      };
   }

   @Override
   public void onDisable() {
      RenderSystemSupport765.i.S(3);
      RenderSystemSupport765.L.f();
      RenderSystemSupport765.O.d$asvoid();
      RenderSystemSupport765.h.e();
   }
}
