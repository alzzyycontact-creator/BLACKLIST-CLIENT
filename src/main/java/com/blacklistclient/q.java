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
public final class q {
   private static final q T = new q();
   private final List<com.blacklistclient.q.y> d = new ArrayList<>();
   private com.blacklistclient.q.n M = com.blacklistclient.q.n.q;
   private boolean X;
   private boolean I;
   private long O = Long.MIN_VALUE;
   private int[] f = in.O();
   private boolean j;
   private boolean B;
   private boolean R;

   private q() {
   }

   public static q U() {
      return T;
   }

   public void y(com.blacklistclient.q.y var1) {
      if (!this.d.contains(var1)) {
         this.d.add(var1);
      }
   }

   public synchronized void a() {
      if (!this.I) {
         this.I = true;
         in.n(this);
         ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var1 -> in.l(this));
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
            if (var0.field_1687 != null) {
               yu.o$asyu().L(var0);
               il.D(var0);
               il.C(var0);
            }
         });
         q8.G("Rig", "Casino game support ready");
      }
   }

   public com.blacklistclient.q.n D() {
      return this.X ? this.M : com.blacklistclient.q.n.q;
   }

   public boolean Z() {
      return this.X && !hu.f$ashu().N();
   }

   public int[] n() {
      return (int[])this.f.clone();
   }

   public void X(int[] var1) {
      this.f = in.L(var1);
   }

   public void C(com.blacklistclient.q.n var1) {
      if (var1 == null || var1 == com.blacklistclient.q.n.q) {
         this.x();
      } else if (this.M != var1 || !this.X) {
         com.blacklistclient.q.n var2 = this.D();
         this.M = var1;
         this.X = true;
         this.q();
         q8.G("Rig", "Active game: {} (was {})", var1.N, var2.N);
         this.G();
      }
   }

   public void x() {
      boolean var1 = this.X;
      this.X = false;
      this.q();
      this.r();
      if (var1) {
         q8.G("Rig", "Active game released: {}", this.M.N);
      }

      this.M = com.blacklistclient.q.n.q;
   }

   public void e() {
      il.A();
      this.x();
      q7.u$asq7().clearQueue();
      qr.h().clearQueue();
      bk.W().U(false);
      q8.G("Rig", "All games stopped");
      this.G();
   }

   private void G() {
      for (com.blacklistclient.q.y var2 : List.copyOf(this.d)) {
         var2.U(this.D());
      }
   }

   private void r() {
      this.B = false;
      this.R = false;
      il.A();
      q7.u$asq7().clearQueue();
      qr.h().clearQueue();
      qc.i().clearQueue();
      qq.f().clearQueue();
      ql.Y().clearQueue();
      yb.b().N = false;
   }

   private void l(com.blacklistclient.q.n var1) {
      ju.b().C(var1 == com.blacklistclient.q.n.O);
      tw.s().u(var1 == com.blacklistclient.q.n.x);
      f4.H.a(var1 == com.blacklistclient.q.n.d);
      f4.Y.a(var1 == com.blacklistclient.q.n.e);
      t3.c$ast3().C = (var1 == com.blacklistclient.q.n.C);
      ux.o$asux().n = (var1 == com.blacklistclient.q.n.P);
      j0.g().W = (var1 == com.blacklistclient.q.n.W);
      hs.B$ashs().p = (var1 == com.blacklistclient.q.n.S);
      fd.h().v = (var1 == com.blacklistclient.q.n.g);
      v.D().V = (var1 == com.blacklistclient.q.n.j);
      s1.j().e = (var1 == com.blacklistclient.q.n.m);
      yu.o$asyu().C = (var1 == com.blacklistclient.q.n.X);
      yb var2 = yb.b();
      var2.j = (var1 == com.blacklistclient.q.n.y);
      if (!var2.j) {
         var2.N = false;
      }
   }

   private void q() {
      this.l(this.X && !this.B ? this.M : com.blacklistclient.q.n.q);
   }

   public static boolean K() {
      q var0 = T;
      return !var0.I ? false : q7.L().isSwapBusy() || ju.b().g() || tw.s().m() || bk.W().l();
   }

   public static void l() {
      q var0 = T;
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
            hu.f$ashu().u(var1);
            this.m();
            bk.W().I(var1);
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
         il.A();
         q7.u$asq7().clearQueue();
         t3.c$ast3().O((class_310)null);
         q8.G("Rig", "Game context lost; pending actions cleared");
      }
   }

   private void m() {
      boolean var1 = hu.f$ashu().N();
      if (var1 && this.X && !this.B) {
         this.B = true;
         this.R = bk.W().U;
         bk.W().U(false);
         il.A();
         q7.u$asq7().clearQueue();
         qr.h().clearQueue();
         this.q();
         q8.G("Rig", "Looking at an unassigned dispenser; games paused");
      } else if (!var1 && this.B) {
         this.B = false;
         this.q();
         if (this.R) {
            bk.W().U(true);
         }

         this.R = false;
         q8.G("Rig", "Games resumed");
      }
   }

   private void J(class_310 var1) {
      f4.H.A(var1);
      f4.Y.A(var1);
      t3.c$ast3().O(var1);
      ux.o$asux().h(var1);
      yb.b().e(var1);
      hu var2 = hu.f$ashu();
      int var3 = this.Z() && j0.g().W ? 1 : 0;
      int var4 = this.Z() && tw.s().j() ? 1 : 0;
      q7 var5 = q7.u$asq7();
      l4.K$asl4().P(((var3) != 0));
      if (var3 != 0) {
         var5.tick(var1);
      } else if (var5.isSwapActive()) {
         var5.clearQueue();
         var5.tick(var1);
      } else {
         var5.clearQueue();
      }

      l4.K$asl4().Q(var1, var5, var3 != 0 || var2.E(hu.Type_q.G) || var4 != 0 && var2.E(hu.Type_q.k));
      hs.B$ashs().u(var1);
      fd.h().m(var1);
      ju.b().q(var1);
      tw.s().L(var1);
      v.D().A(var1);
      lk.k().Y(var1, qq.f(), v.D().V || var2.E(hu.Type_q.q) || var2.E(hu.Type_q.E));
      s1.j().F(var1);
      q_.j$asq_().s(var1, ql.Y(), s1.j().e || var2.E(hu.Type_q.m));
   }

   public String p(com.blacklistclient.q.n var1) {
      switch (var1) {
         case C:
            t3 var10 = t3.c$ast3();
            this.C(com.blacklistclient.q.n.C);
            var10.M();
            break;
         case P:
            ux var9 = ux.o$asux();
            if (!var9.n) {
               var9.z = ux.k.L;
               this.C(com.blacklistclient.q.n.P);
            } else if (var9.z == ux.k.L) {
               var9.z = ux.k.l;
            } else if (var9.z == ux.k.l) {
               var9.z = ux.k.V;
            } else {
               var9.z = ux.k.L;
            }
            break;
         case O:
            ju var8 = ju.b();
            if (!var8.U()) {
               var8.k(1);
               this.C(com.blacklistclient.q.n.O);
            } else if (var8.K() == 1) {
               var8.k(2);
            } else {
               this.x();
            }
            break;
         case W:
            this.C(com.blacklistclient.q.n.W);
            l4.K$asl4().X$asvoid();
            break;
         case x:
            this.C(com.blacklistclient.q.n.x);
            break;
         case S:
            qc var7 = qc.i();
            if (!hs.B$ashs().p) {
               var7.p(0);
               this.C(com.blacklistclient.q.n.S);
            } else {
               var7.m();
               var7.clearQueue();
            }
            break;
         case g:
            qr var6 = qr.h();
            if (fd.h().v && var6.M() != qr.z.u) {
               var6.k(var6.M() == qr.z.a ? "lower" : "higher");
            } else {
               var6.k("higher");
               this.C(com.blacklistclient.q.n.g);
            }
            break;
         case j:
            this.C(com.blacklistclient.q.n.j);
            lk var5 = lk.k();
            var5.U("player".equals(var5.m()) ? "banker" : "player", qq.f());
            break;
         case m:
            this.C(com.blacklistclient.q.n.m);
            q_.j$asq_().B(ql.Y());
            break;
         case y:
            yb var4 = yb.b();
            this.C(com.blacklistclient.q.n.y);
            if (var4.N) {
               var4.N = false;
            } else {
               var4.Z();
            }
            break;
         case X:
            yu var3 = yu.o$asyu();
            if (var3.C && !"off".equals(var3.B())) {
               var3.q("win".equals(var3.B()) ? "lose" : "win");
            } else {
               var3.q("win");
               this.C(com.blacklistclient.q.n.X);
            }
            break;
         case d:
         case e:
            int var2 = var1 == com.blacklistclient.q.n.d ? 1 : 0;
            this.C(((var2) != 0), (var2 != 0 ? f4.H : f4.Y).l());
      }

      return this.k(var1);
   }

   public void C(boolean var1, String var2) {
      f4 var3 = var1 ? f4.H : f4.Y;
      if ("off".equalsIgnoreCase(var2)) {
         this.x();
      } else {
         try {
            int var4 = Integer.parseInt(var2);
            if (var4 < 1 || var4 > var3.W()) {
               return;
            }

            this.C(var1 ? com.blacklistclient.q.n.d : com.blacklistclient.q.n.e);
            var3.x(var4);
            var3.a(true);
         } catch (NumberFormatException var5) {
         }
      }
   }

   public String k(com.blacklistclient.q.n var1) {
      return switch (var1) {
         case C -> t3.c$ast3().B();
         case P -> ux.o$asux().z.g;
         case O -> ju.b().K() == 1 ? "First" : "Second";
         case W -> l4.K$asl4().Z();
         case x -> (l4.K$asl4().F() ? "Auto: " : "") + l4.K$asl4().Z();
         case S -> qc.i().h();
         case g -> R(qr.h().p());
         case j -> R(lk.k().m());
         case m -> R(q_.j$asq_().v()) + " draws";
         case y -> yb.b().N ? "Armed" : "Normal";
         case X -> yu.o$asyu().A();
         case d -> f4.H.q(f4.H.e());
         case e -> f4.Y.f(f4.Y.e());
         default -> "";
      };
   }

   private static String R(String var0) {
      return var0 != null && !var0.isEmpty() ? Character.toUpperCase(var0.charAt(0)) + var0.substring(1) : "";
   }

   public boolean C() {
      return j0.g().W || hs.B$ashs().p || fd.h().v || v.D().V || s1.j().e;
   }

   public q7 R() {
      if (fd.h().v) {
         return qr.h();
      } else if (hs.B$ashs().p) {
         return qc.i();
      } else if (v.D().V) {
         return qq.f();
      } else {
         return s1.j().e ? ql.Y() : q7.u$asq7();
      }
   }

   public boolean B(int var1, int[] var2) {
      return v.D().V && var2 != null && var2.length != 0 ? lk.k().F(qq.f(), var2) : false;
   }

   public class_1799 g(class_1799 var1) {
      if (var1 != null && !var1.method_7960()) {
         var1 = f4.L().U(var1);
         class_1799 var2 = q7.L().getVisualOverride(var1);
         if (var2 != null) {
            var1 = var2;
         }

         var1 = ux.o$asux().X(var1);
         return yb.b().U(var1);
      } else {
         return var1;
      }
   }

   public com.blacklistclient.q.z T(com.blacklistclient.q.n var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null) {
         class_1799 var3 = var2.field_1724.method_6047();
         if (var3 != null && !var3.method_7960()) {
            class_1792 var4 = var3.method_7909();
            switch (var1) {
               case C:
                  return new com.blacklistclient.q.z(false, "Paper learns items from its assigned dispensers");
               case P:
                  ux var6 = ux.o$asux();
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
                  return new com.blacklistclient.q.z(true, "45/45/10: " + var6.z.g + " item set to " + var3.method_7964().getString());
               case O:
               default:
                  return new com.blacklistclient.q.z(false, "From Hand is unavailable for " + var1.N);
               case W:
               case x:
                  return new com.blacklistclient.q.z(false, "Blackjack imports from its dispenser or hotbar maps");
               case S:
               case j:
                  return new com.blacklistclient.q.z(false, var1.N + " imports from its dispenser maps");
               case g:
               case m:
                  return new com.blacklistclient.q.z(false, var1.N + " imports from its assigned dispenser");
               case y:
                  yb var5 = yb.b();
                  if (var5.N) {
                     var5.P = var4;
                     this.y$asvoid();
                     return new com.blacklistclient.q.z(true, "Russian Roulette: trigger item set to " + var3.method_7964().getString());
                  }

                  var5.Y = var4;
                  this.y$asvoid();
                  return new com.blacklistclient.q.z(true, "Russian Roulette: normal item set to " + var3.method_7964().getString() + " (arm first to set the trigger item)");
               case X:
                  return new com.blacklistclient.q.z(false, "Arrow Game uses detected item frames and a held map");
            }
         } else {
            return new com.blacklistclient.q.z(false, "From Hand failed: main hand is empty");
         }
      } else {
         return new com.blacklistclient.q.z(false, "From Hand failed: no player");
      }
   }

   public void y$asvoid() {
      in.l(this);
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
      void U(com.blacklistclient.q.n var1);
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
