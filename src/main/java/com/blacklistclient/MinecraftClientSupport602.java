package com.blacklistclient;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class MinecraftClientSupport602 {
   private static final MinecraftClientSupport602 T = new MinecraftClientSupport602();
   private final List<com.blacklistclient.MinecraftClientSupport602.y> d = new ArrayList<>();
   private com.blacklistclient.MinecraftClientSupport602.n M = com.blacklistclient.MinecraftClientSupport602.n.q;
   private boolean X;
   private boolean I;
   private long O = Long.MIN_VALUE;
   private int[] f = JsonConfigurationSupport467.O();
   private boolean j;
   private boolean B;
   private boolean R;

   private MinecraftClientSupport602() {
   }

   public static MinecraftClientSupport602 U() {
      return T;
   }

   public void y(com.blacklistclient.MinecraftClientSupport602.y var1) {
      if (!this.d.contains(var1)) {
         this.d.add(var1);
      }
   }

   public synchronized void a() {
      if (!this.I) {
         this.I = true;
         JsonConfigurationSupport467.n(this);
         ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var1 -> JsonConfigurationSupport467.l(this));
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
            if (var0.field_1687 != null) {
               VectorGeometrySupport820.o$asyu().L(var0);
               MinecraftClientSupport465.D(var0);
               MinecraftClientSupport465.C(var0);
            }
         });
         ClientLog.G("Rig", "Casino game support ready");
      }
   }

   public com.blacklistclient.MinecraftClientSupport602.n D() {
      return this.X ? this.M : com.blacklistclient.MinecraftClientSupport602.n.q;
   }

   public boolean Z() {
      return this.X && !VectorGeometrySupport440.f$ashu().N();
   }

   public int[] n() {
      return (int[])this.f.clone();
   }

   public void X(int[] var1) {
      this.f = JsonConfigurationSupport467.L(var1);
   }

   public void C(com.blacklistclient.MinecraftClientSupport602.n var1) {
      if (var1 == null || var1 == com.blacklistclient.MinecraftClientSupport602.n.q) {
         this.x();
      } else if (this.M != var1 || !this.X) {
         com.blacklistclient.MinecraftClientSupport602.n var2 = this.D();
         this.M = var1;
         this.X = true;
         this.q();
         ClientLog.G("Rig", "Active game: {} (was {})", var1.N, var2.N);
         this.G();
      }
   }

   public void x() {
      boolean var1 = this.X;
      this.X = false;
      this.q();
      this.r();
      if (var1) {
         ClientLog.G("Rig", "Active game released: {}", this.M.N);
      }

      this.M = com.blacklistclient.MinecraftClientSupport602.n.q;
   }

   public void e() {
      MinecraftClientSupport465.A();
      this.x();
      VectorGeometrySupport610.u$asq7().clearQueue();
      MinecraftClientSupport631.h().clearQueue();
      MinecraftClientSupport259.W().U(false);
      ClientLog.G("Rig", "All games stopped");
      this.G();
   }

   private void G() {
      for (com.blacklistclient.MinecraftClientSupport602.y var2 : List.copyOf(this.d)) {
         var2.U(this.D());
      }
   }

   private void r() {
      this.B = false;
      this.R = false;
      MinecraftClientSupport465.A();
      VectorGeometrySupport610.u$asq7().clearQueue();
      MinecraftClientSupport631.h().clearQueue();
      MinecraftClientSupport616.i().clearQueue();
      ClientSupport630.f().clearQueue();
      MinecraftClientSupport625.Y().clearQueue();
      MinecraftClientSupport801.b().N = false;
   }

   private void l(com.blacklistclient.MinecraftClientSupport602.n var1) {
      VectorGeometrySupport512.b().C(var1 == com.blacklistclient.MinecraftClientSupport602.n.O);
      VectorGeometrySupport709.s().u(var1 == com.blacklistclient.MinecraftClientSupport602.n.x);
      VectorGeometrySupport352.H.a(var1 == com.blacklistclient.MinecraftClientSupport602.n.d);
      VectorGeometrySupport352.Y.a(var1 == com.blacklistclient.MinecraftClientSupport602.n.e);
      MinecraftClientSupport679.c$ast3().C = (var1 == com.blacklistclient.MinecraftClientSupport602.n.C);
      MinecraftClientSupport747.o$asux().n = (var1 == com.blacklistclient.MinecraftClientSupport602.n.P);
      ClientSupport481.g().W = (var1 == com.blacklistclient.MinecraftClientSupport602.n.W);
      MinecraftClientSupport438.B$ashs().p = (var1 == com.blacklistclient.MinecraftClientSupport602.n.S);
      MinecraftClientSupport362.h().v = (var1 == com.blacklistclient.MinecraftClientSupport602.n.g);
      MinecraftClientSupport750.D().V = (var1 == com.blacklistclient.MinecraftClientSupport602.n.j);
      MinecraftClientSupport643.j().e = (var1 == com.blacklistclient.MinecraftClientSupport602.n.m);
      VectorGeometrySupport820.o$asyu().C = (var1 == com.blacklistclient.MinecraftClientSupport602.n.X);
      MinecraftClientSupport801 var2 = MinecraftClientSupport801.b();
      var2.j = (var1 == com.blacklistclient.MinecraftClientSupport602.n.y);
      if (!var2.j) {
         var2.N = false;
      }
   }

   private void q() {
      this.l(this.X && !this.B ? this.M : com.blacklistclient.MinecraftClientSupport602.n.q);
   }

   public static boolean K() {
      MinecraftClientSupport602 var0 = T;
      return !var0.I ? false : VectorGeometrySupport610.L().isSwapBusy() || VectorGeometrySupport512.b().g() || VectorGeometrySupport709.s().m() || MinecraftClientSupport259.W().l();
   }

   public static void l() {
      MinecraftClientSupport602 var0 = T;
      if (var0.I && K()) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1724 != null && var1.field_1687 != null) {
            var0.E(var1);
         }
      }
   }

   public boolean y$asboolean() {
      return this.B;
   }

   public void E(class_310 var1) {
      if (var1 != null && var1.field_1724 != null && var1.field_1687 != null) {
         long var2 = var1.field_1687.method_75260() * 31L + System.identityHashCode(var1.field_1687);
         if (var2 != this.O) {
            this.O = var2;
            this.j = true;
            VectorGeometrySupport440.f$ashu().u(var1);
            this.m();
            MinecraftClientSupport259.W().I(var1);
            this.J(var1);
         }
      } else {
         this.Y();
      }
   }

   public void Y() {
      if (this.j) {
         this.j = false;
         this.O = Long.MIN_VALUE;
         this.r();
         MinecraftClientSupport465.A();
         VectorGeometrySupport610.u$asq7().clearQueue();
         MinecraftClientSupport679.c$ast3().O((class_310)null);
         ClientLog.G("Rig", "Game context lost; pending actions cleared");
      }
   }

   private void m() {
      boolean var1 = VectorGeometrySupport440.f$ashu().N();
      if (var1 && this.X && !this.B) {
         this.B = true;
         this.R = MinecraftClientSupport259.W().U;
         MinecraftClientSupport259.W().U(false);
         MinecraftClientSupport465.A();
         VectorGeometrySupport610.u$asq7().clearQueue();
         MinecraftClientSupport631.h().clearQueue();
         this.q();
         ClientLog.G("Rig", "Looking at an unassigned dispenser; games paused");
      } else if (!var1 && this.B) {
         this.B = false;
         this.q();
         if (this.R) {
            MinecraftClientSupport259.W().U(true);
         }

         this.R = false;
         ClientLog.G("Rig", "Games resumed");
      }
   }

   private void J(class_310 var1) {
      VectorGeometrySupport352.H.A(var1);
      VectorGeometrySupport352.Y.A(var1);
      MinecraftClientSupport679.c$ast3().O(var1);
      MinecraftClientSupport747.o$asux().h(var1);
      MinecraftClientSupport801.b().e(var1);
      VectorGeometrySupport440 var2 = VectorGeometrySupport440.f$ashu();
      int var3 = this.Z() && ClientSupport481.g().W ? 1 : 0;
      int var4 = this.Z() && VectorGeometrySupport709.s().j() ? 1 : 0;
      VectorGeometrySupport610 var5 = VectorGeometrySupport610.u$asq7();
      MinecraftClientSupport524.K$asl4().P(((var3) != 0));
      if (var3 != 0) {
         var5.tick(var1);
      } else if (var5.isSwapActive()) {
         var5.clearQueue();
         var5.tick(var1);
      } else {
         var5.clearQueue();
      }

      MinecraftClientSupport524.K$asl4().Q(var1, var5, var3 != 0 || var2.E(VectorGeometrySupport440.Type_q.G) || var4 != 0 && var2.E(VectorGeometrySupport440.Type_q.k));
      MinecraftClientSupport438.B$ashs().u(var1);
      MinecraftClientSupport362.h().m(var1);
      VectorGeometrySupport512.b().q(var1);
      VectorGeometrySupport709.s().L(var1);
      MinecraftClientSupport750.D().A(var1);
      MinecraftClientSupport541.k().Y(var1, ClientSupport630.f(), MinecraftClientSupport750.D().V || var2.E(VectorGeometrySupport440.Type_q.q) || var2.E(VectorGeometrySupport440.Type_q.E));
      MinecraftClientSupport643.j().F(var1);
      MinecraftClientSupport613.j$asq_().s(var1, MinecraftClientSupport625.Y(), MinecraftClientSupport643.j().e || var2.E(VectorGeometrySupport440.Type_q.m));
   }

   public String p(com.blacklistclient.MinecraftClientSupport602.n var1) {
      switch (var1) {
         case C:
            MinecraftClientSupport679 var10 = MinecraftClientSupport679.c$ast3();
            this.C(com.blacklistclient.MinecraftClientSupport602.n.C);
            var10.M();
            break;
         case P:
            MinecraftClientSupport747 var9 = MinecraftClientSupport747.o$asux();
            if (!var9.n) {
               var9.z = MinecraftClientSupport747.k.L;
               this.C(com.blacklistclient.MinecraftClientSupport602.n.P);
            } else if (var9.z == MinecraftClientSupport747.k.L) {
               var9.z = MinecraftClientSupport747.k.l;
            } else if (var9.z == MinecraftClientSupport747.k.l) {
               var9.z = MinecraftClientSupport747.k.V;
            } else {
               var9.z = MinecraftClientSupport747.k.L;
            }
            break;
         case O:
            VectorGeometrySupport512 var8 = VectorGeometrySupport512.b();
            if (!var8.U()) {
               var8.k(1);
               this.C(com.blacklistclient.MinecraftClientSupport602.n.O);
            } else if (var8.K() == 1) {
               var8.k(2);
            } else {
               this.x();
            }
            break;
         case W:
            this.C(com.blacklistclient.MinecraftClientSupport602.n.W);
            MinecraftClientSupport524.K$asl4().X$asvoid();
            break;
         case x:
            this.C(com.blacklistclient.MinecraftClientSupport602.n.x);
            break;
         case S:
            MinecraftClientSupport616 var7 = MinecraftClientSupport616.i();
            if (!MinecraftClientSupport438.B$ashs().p) {
               var7.p(0);
               this.C(com.blacklistclient.MinecraftClientSupport602.n.S);
            } else {
               var7.m();
               var7.clearQueue();
            }
            break;
         case g:
            MinecraftClientSupport631 var6 = MinecraftClientSupport631.h();
            if (MinecraftClientSupport362.h().v && var6.M() != MinecraftClientSupport631.z.u) {
               var6.k(var6.M() == MinecraftClientSupport631.z.a ? "lower" : "higher");
            } else {
               var6.k("higher");
               this.C(com.blacklistclient.MinecraftClientSupport602.n.g);
            }
            break;
         case j:
            this.C(com.blacklistclient.MinecraftClientSupport602.n.j);
            MinecraftClientSupport541 var5 = MinecraftClientSupport541.k();
            var5.U("player".equals(var5.m()) ? "banker" : "player", ClientSupport630.f());
            break;
         case m:
            this.C(com.blacklistclient.MinecraftClientSupport602.n.m);
            MinecraftClientSupport613.j$asq_().B(MinecraftClientSupport625.Y());
            break;
         case y:
            MinecraftClientSupport801 var4 = MinecraftClientSupport801.b();
            this.C(com.blacklistclient.MinecraftClientSupport602.n.y);
            if (var4.N) {
               var4.N = false;
            } else {
               var4.Z();
            }
            break;
         case X:
            VectorGeometrySupport820 var3 = VectorGeometrySupport820.o$asyu();
            if (var3.C && !"off".equals(var3.B())) {
               var3.q("win".equals(var3.B()) ? "lose" : "win");
            } else {
               var3.q("win");
               this.C(com.blacklistclient.MinecraftClientSupport602.n.X);
            }
            break;
         case d:
         case e:
            int var2 = var1 == com.blacklistclient.MinecraftClientSupport602.n.d ? 1 : 0;
            this.C(((var2) != 0), (var2 != 0 ? VectorGeometrySupport352.H : VectorGeometrySupport352.Y).l());
      }

      return this.k(var1);
   }

   public void C(boolean var1, String var2) {
      VectorGeometrySupport352 var3 = var1 ? VectorGeometrySupport352.H : VectorGeometrySupport352.Y;
      if ("off".equalsIgnoreCase(var2)) {
         this.x();
      } else {
         try {
            int var4 = Integer.parseInt(var2);
            if (var4 < 1 || var4 > var3.W()) {
               return;
            }

            this.C(var1 ? com.blacklistclient.MinecraftClientSupport602.n.d : com.blacklistclient.MinecraftClientSupport602.n.e);
            var3.x(var4);
            var3.a(true);
         } catch (NumberFormatException var5) {
         }
      }
   }

   public String k(com.blacklistclient.MinecraftClientSupport602.n var1) {
      return switch (var1) {
         case C -> MinecraftClientSupport679.c$ast3().B();
         case P -> MinecraftClientSupport747.o$asux().z.g;
         case O -> VectorGeometrySupport512.b().K() == 1 ? "First" : "Second";
         case W -> MinecraftClientSupport524.K$asl4().Z();
         case x -> (MinecraftClientSupport524.K$asl4().F() ? "Auto: " : "") + MinecraftClientSupport524.K$asl4().Z();
         case S -> MinecraftClientSupport616.i().h();
         case g -> R(MinecraftClientSupport631.h().p());
         case j -> R(MinecraftClientSupport541.k().m());
         case m -> R(MinecraftClientSupport613.j$asq_().v()) + " draws";
         case y -> MinecraftClientSupport801.b().N ? "Armed" : "Normal";
         case X -> VectorGeometrySupport820.o$asyu().A();
         case d -> VectorGeometrySupport352.H.q(VectorGeometrySupport352.H.e());
         case e -> VectorGeometrySupport352.Y.f(VectorGeometrySupport352.Y.e());
         default -> "";
      };
   }

   private static String R(String var0) {
      return var0 != null && !var0.isEmpty() ? Character.toUpperCase(var0.charAt(0)) + var0.substring(1) : "";
   }

   public boolean C() {
      return ClientSupport481.g().W || MinecraftClientSupport438.B$ashs().p || MinecraftClientSupport362.h().v || MinecraftClientSupport750.D().V || MinecraftClientSupport643.j().e;
   }

   public VectorGeometrySupport610 R() {
      if (MinecraftClientSupport362.h().v) {
         return MinecraftClientSupport631.h();
      } else if (MinecraftClientSupport438.B$ashs().p) {
         return MinecraftClientSupport616.i();
      } else if (MinecraftClientSupport750.D().V) {
         return ClientSupport630.f();
      } else {
         return MinecraftClientSupport643.j().e ? MinecraftClientSupport625.Y() : VectorGeometrySupport610.u$asq7();
      }
   }

   public boolean B(int var1, int[] var2) {
      return MinecraftClientSupport750.D().V && var2 != null && var2.length != 0 ? MinecraftClientSupport541.k().F(ClientSupport630.f(), var2) : false;
   }

   public class_1799 g(class_1799 var1) {
      if (var1 != null && !var1.method_7960()) {
         var1 = VectorGeometrySupport352.L().U(var1);
         class_1799 var2 = VectorGeometrySupport610.L().getVisualOverride(var1);
         if (var2 != null) {
            var1 = var2;
         }

         var1 = MinecraftClientSupport747.o$asux().X(var1);
         return MinecraftClientSupport801.b().U(var1);
      } else {
         return var1;
      }
   }

   public com.blacklistclient.MinecraftClientSupport602.z T(com.blacklistclient.MinecraftClientSupport602.n var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null) {
         class_1799 var3 = var2.field_1724.method_6047();
         if (var3 != null && !var3.method_7960()) {
            class_1792 var4 = var3.method_7909();
            switch (var1) {
               case C:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, "Paper learns items from its assigned dispensers");
               case P:
                  MinecraftClientSupport747 var6 = MinecraftClientSupport747.o$asux();
                  switch (var6.z) {
                     case L:
                        var6.Q = var4;
                        break;
                     case l:
                        var6.D = var4;
                        break;
                     case V:
                        var6.S = var4;
                  }

                  this.y$asvoid();
                  return new com.blacklistclient.MinecraftClientSupport602.z(true, "45/45/10: " + var6.z.g + " item set to " + var3.method_7964().getString());
               case O:
               default:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, "From Hand is unavailable for " + var1.N);
               case W:
               case x:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, "Blackjack imports from its dispenser or hotbar maps");
               case S:
               case j:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, var1.N + " imports from its dispenser maps");
               case g:
               case m:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, var1.N + " imports from its assigned dispenser");
               case y:
                  MinecraftClientSupport801 var5 = MinecraftClientSupport801.b();
                  if (var5.N) {
                     var5.P = var4;
                     this.y$asvoid();
                     return new com.blacklistclient.MinecraftClientSupport602.z(true, "Russian Roulette: trigger item set to " + var3.method_7964().getString());
                  }

                  var5.Y = var4;
                  this.y$asvoid();
                  return new com.blacklistclient.MinecraftClientSupport602.z(true, "Russian Roulette: normal item set to " + var3.method_7964().getString() + " (arm first to set the trigger item)");
               case X:
                  return new com.blacklistclient.MinecraftClientSupport602.z(false, "Arrow Game uses detected item frames and a held map");
            }
         } else {
            return new com.blacklistclient.MinecraftClientSupport602.z(false, "From Hand failed: main hand is empty");
         }
      } else {
         return new com.blacklistclient.MinecraftClientSupport602.z(false, "From Hand failed: no player");
      }
   }

   public void y$asvoid() {
      JsonConfigurationSupport467.l(this);
   }

   public enum n {
      C("Paper"),
      P("45/45/10"),
      O("50/50"),
      W("Blackjack"),
      x("Blackjack Force Only"),
      S("Even or Odd"),
      g("Higher or Lower"),
      j("Baccarat"),
      m("Mexican Jack"),
      y("Russian Roulette"),
      X("Arrow Game"),
      d("Horse Racing"),
      e("Armor Game"),
      q("Off");

      public final String N;

      n(String var3) {
         this.N = var3;
      }
   }

   public interface y {
      void U(com.blacklistclient.MinecraftClientSupport602.n var1);
   }

   public static final class z {
      public final boolean B;
      public final String f;

      public z(boolean var1, String var2) {
         this.B = var1;
         this.f = var2;
      }
   }
}
