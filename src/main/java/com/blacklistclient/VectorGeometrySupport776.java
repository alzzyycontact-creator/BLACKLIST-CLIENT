package com.blacklistclient;

import com.blacklist.obf.q4031f93fe72647cb.Minecraft304Accessor023;
import com.blacklistclient.module.AuraModule;
import com.blacklistclient.module.AutoAnchorModule;
import com.blacklistclient.module.AutoCrystalModule;
import com.blacklistclient.module.AutoPearlCatchModule;
import com.blacklistclient.module.FreecamModule;
import com.blacklistclient.module.MaceModule;
import com.blacklistclient.module.ScaffoldModule;
import com.blacklistclient.module.WindChargeHopModule;
import com.blacklistclient.module.VectorGeometrySupport561;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_5498;
import net.minecraft.class_746;

public final class VectorGeometrySupport776 {
   private static final VectorGeometrySupport776.p W = new VectorGeometrySupport776.p();
   private static class_5498 j;
   private static class_5498 b;
   private static float m;
   private static float C;
   private static class_243 e = class_243.field_1353;
   private static class_243 D = class_243.field_1353;
   public static final int y = 40;
   private static ClientSupport408 u;
   private static double c;
   private static boolean G;
   private static VectorGeometrySupport776.z r = VectorGeometrySupport776.z.D;
   private static int N;

   public static boolean h(VectorGeometrySupport776.z var0) {
      o$aswp_z();
      return W.G(var0);
   }

   public static void S(VectorGeometrySupport776.z var0) {
      class_310 var1 = class_310.method_1551();
      o$aswp_z();
      if (W.G(var0)) {
         if (W.p == var0) {
            if (!r(var0)) {
               X(var0);
            }
         } else if (W.p == VectorGeometrySupport776.z.u && r(var0)) {
            t("taken over by " + var0);
            h();
            W.I(var0, var1.field_1724, var1.field_1687);
            w("acquired");
         } else {
            if (r(W.p)) {
               k(W.p);
            }

            if (W.p == VectorGeometrySupport776.z.D && !r(var0)) {
               j = var1.field_1690.method_31044();
            }

            if (W.I(var0, var1.field_1724, var1.field_1687)) {
               m = var1.field_1724.method_36454();
               C = var1.field_1724.method_36455();
               b = var1.field_1690.method_31044();
               if (r(var0) && b.method_31035()) {
                  m += 180.0F;
                  C = -C;
               }

               D = e = var0 == VectorGeometrySupport776.z.w
                  ? var1.field_1724.method_73189().method_1031(0.0, var1.field_1724.method_18381(class_4050.field_18076), 0.0)
                  : var1.field_1724.method_33571();
               if (!r(var0)) {
                  X(var0);
               } else {
                  w("acquired");
               }
            }
         }
      }
   }

   public static void k(VectorGeometrySupport776.z var0) {
      if (W.p == var0) {
         class_310 var1 = class_310.method_1551();
         if (r(var0) && W.z(var1.field_1724, var1.field_1687, var1.field_1724 != null && var1.field_1724.method_5805())) {
            F();
            float[] var2 = N(m, C, var1.field_1690.method_31044().method_31035());
            var2[0] = var1.field_1724.method_36454() + class_3532.method_15393(var2[0] - var1.field_1724.method_36454());
            var1.field_1724.method_36456(var2[0]);
            var1.field_1724.method_36457(var2[1]);
            if (var0 == VectorGeometrySupport776.z.e) {
               var1.field_1724.method_5847(var2[0]);
            }

            var1.field_1724.field_5982 = var2[0];
            var1.field_1724.field_6004 = var2[1];
         }

         B();
         if (var0 == VectorGeometrySupport776.z.x || var0 == VectorGeometrySupport776.z.w) {
            ScaffoldModule.G();
         }
      }
   }

   public static void g(VectorGeometrySupport776.z var0, ClientSupport408 var1, double var2, boolean var4) {
      if (W.p == var0 && var0 != VectorGeometrySupport776.z.u) {
         if (var1 != null && !(var2 >= 180.0) && r(var0) && z()) {
            class_310 var5 = class_310.method_1551();
            F();
            float[] var6 = N(m, C, var5.field_1690.method_31044().method_31035());
            if (ClientSupport408.j(var5.field_1724.method_36454(), var5.field_1724.method_36455(), var6[0], var6[1], VectorGeometrySupport561.i())) {
               B();
            } else {
               W.D(var0);
               u = var1;
               c = var2;
               G = var4;
               r = var0;
               N = 0;
               var1.z();
            }
         } else {
            k(var0);
         }
      }
   }

   public static void s() {
      if (o$aswp_z() == VectorGeometrySupport776.z.u) {
         class_310 var0 = class_310.method_1551();
         class_746 var1 = var0.field_1724;
         float[] var2 = N(m, C, var0.field_1690.method_31044().method_31035());
         float var3 = VectorGeometrySupport561.i();
         if (ClientSupport408.j(var1.method_36454(), var1.method_36455(), var2[0], var2[1], var3)) {
            t("done, " + u.E());
            B();
         } else if (++N > 40) {
            t("not on your look after 40 ticks, so handed back at once; " + u.E());
            k(VectorGeometrySupport776.z.u);
         } else {
            float[] var4 = u.J(var1.method_36454(), var1.method_36455(), var2[0], var2[1], c, G, var3);
            VectorGeometrySupport685.H(VectorGeometrySupport685.v.r, var4[0], var4[1], 1.0, var1.method_36454(), var1.method_36455());
         }
      }
   }

   public static void W() {
      if (W.p == VectorGeometrySupport776.z.u && VectorGeometrySupport685.I() && !VectorGeometrySupport685.k(VectorGeometrySupport685.v.r)) {
         t("ended by another module's turn; " + u.E());
         B();
      }
   }

   public static void N() {
      if (W.p == VectorGeometrySupport776.z.u) {
         class_310 var0 = class_310.method_1551();
         if (i(var0.field_1690.field_1886) || i(var0.field_1690.field_1904)) {
            B("your click");
         }
      }
   }

   public static void B(String var0) {
      if (W.p == VectorGeometrySupport776.z.u) {
         t("finished at once for " + var0 + "; " + u.E());
         k(VectorGeometrySupport776.z.u);
      }
   }

   private static boolean i(class_304 var0) {
      return var0.method_1434() || ((Minecraft304Accessor023)var0).blacklistClickCount() > 0;
   }

   public static boolean o$asboolean() {
      return W.p == VectorGeometrySupport776.z.u;
   }

   private static void h() {
      u = null;
      r = VectorGeometrySupport776.z.D;
      N = 0;
   }

   private static void t(String var0) {
      String var1 = switch (r) {
         case M -> "Auto Builder";
         default -> "Camera";
         case m -> "Mace";
         case g -> "WindHop";
         case V -> "PearlCatch";
      };
      ClientLog.G(var1, "Return to your look {}", var0);
   }

   private static boolean z() {
      class_310 var0 = class_310.method_1551();
      return W.z(var0.field_1724, var0.field_1687, var0.field_1724 != null && var0.field_1724.method_5805())
         && var0.field_1755 == null
         && var0.method_1569()
         && !var0.field_1724.method_7325();
   }

   public static void B() {
      if (r(W.p)) {
         w("released");
         l();
      }

      if (j != null) {
         class_310.method_1551().field_1690.method_31043(j);
      }

      j = null;
      b = null;
      W.e(W.p);
      h();
      D = e = class_243.field_1353;
      C = 0.0F;
      m = 0.0F;
   }

   public static VectorGeometrySupport776.z o$aswp_z() {
      if (W.p == VectorGeometrySupport776.z.e) {
         ScaffoldModule var0 = ScaffoldModule.y$asScaffoldModule();
         if (!z() || var0 == null || !var0.y$asboolean()) {
            k(VectorGeometrySupport776.z.e);
         }
      }

      if (W.p == VectorGeometrySupport776.z.v) {
         com.blacklistclient.module.VectorGeometrySupport570 var1 = com.blacklistclient.module.VectorGeometrySupport570.K();
         if (!z() || var1 == null || !var1.x()) {
            k(VectorGeometrySupport776.z.v);
         }
      }

      if (W.p == VectorGeometrySupport776.z.r) {
         com.blacklistclient.module.VectorGeometrySupport568 var2 = com.blacklistclient.module.VectorGeometrySupport568.getInstance();
         if (!z() || var2 == null || !var2.F()) {
            k(VectorGeometrySupport776.z.r);
         }
      }

      if (W.p == VectorGeometrySupport776.z.J) {
         AutoAnchorModule var3 = AutoAnchorModule.T();
         if (!z() || var3 == null || !var3.y$asboolean()) {
            k(VectorGeometrySupport776.z.J);
         }
      }

      if (W.p == VectorGeometrySupport776.z.L) {
         AuraModule var4 = AuraModule.R();
         if (!z() || var4 == null || !var4.G()) {
            k(VectorGeometrySupport776.z.L);
         }
      }

      if (W.p == VectorGeometrySupport776.z.m) {
         MaceModule var5 = MaceModule.c();
         if (!z() || var5 == null) {
            k(VectorGeometrySupport776.z.m);
         } else if (!var5.l()) {
            g(VectorGeometrySupport776.z.m, var5.A(), var5.L$asdouble(), true);
         }
      }

      if (W.p == VectorGeometrySupport776.z.h) {
         AutoCrystalModule var6 = AutoCrystalModule.l();
         if (!z() || var6 == null || !var6.q()) {
            k(VectorGeometrySupport776.z.h);
         }
      }

      if (W.p == VectorGeometrySupport776.z.V) {
         AutoPearlCatchModule var7 = AutoPearlCatchModule.M$asAutoPearlCatchModule();
         if (!z() || var7 == null) {
            k(VectorGeometrySupport776.z.V);
         } else if (!var7.l()) {
            g(VectorGeometrySupport776.z.V, var7.k(), var7.x$asdouble(), var7.X());
         }
      }

      if (W.p == VectorGeometrySupport776.z.g) {
         WindChargeHopModule var8 = WindChargeHopModule.T();
         if (!z() || var8 == null) {
            k(VectorGeometrySupport776.z.g);
         } else if (!var8.u()) {
            g(VectorGeometrySupport776.z.g, var8.H$asgn(), var8.t$asdouble(), var8.J());
         }
      }

      if (W.p == VectorGeometrySupport776.z.M) {
         BooleanControlSupport642 var9 = BooleanControlSupport642.u$ass0();
         if (!z() || var9 == null) {
            k(VectorGeometrySupport776.z.M);
         } else if (!var9.m$asboolean()) {
            g(VectorGeometrySupport776.z.M, var9.F$asgn(), var9.M$asdouble(), true);
         }
      }

      if (W.p == VectorGeometrySupport776.z.u && !z()) {
         k(VectorGeometrySupport776.z.u);
      }

      class_310 var10 = class_310.method_1551();
      if (W.p != VectorGeometrySupport776.z.D && !W.z(var10.field_1724, var10.field_1687, var10.field_1724 != null && var10.field_1724.method_5805())) {
         B();
      }

      if (r(W.p)) {
         F();
      }

      return W.p;
   }

   private static boolean r(VectorGeometrySupport776.z var0) {
      return var0 == VectorGeometrySupport776.z.L
         || var0 == VectorGeometrySupport776.z.m
         || var0 == VectorGeometrySupport776.z.v
         || var0 == VectorGeometrySupport776.z.r
         || var0 == VectorGeometrySupport776.z.J
         || var0 == VectorGeometrySupport776.z.h
         || var0 == VectorGeometrySupport776.z.e
         || var0 == VectorGeometrySupport776.z.V
         || var0 == VectorGeometrySupport776.z.g
         || var0 == VectorGeometrySupport776.z.u
         || var0 == VectorGeometrySupport776.z.M;
   }

   public static boolean Y() {
      return r(o$aswp_z());
   }

   private static void F() {
      class_5498 var0 = class_310.method_1551().field_1690.method_31044();
      if (b != null && b.method_31035() != var0.method_31035()) {
         m = m + (var0.method_31035() ? 180.0F : -180.0F);
         C = -C;
      }

      b = var0;
   }

   public static boolean d() {
      return o$aswp_z() == VectorGeometrySupport776.z.w;
   }

   public static float R(float var0) {
      return !Y() ? Float.NaN : D(N(m, C, class_310.method_1551().field_1690.method_31044().method_31035())[0], var0);
   }

   public static float n() {
      return !Y() ? Float.NaN : N(m, C, class_310.method_1551().field_1690.method_31044().method_31035())[1];
   }

   public static float D(float var0, float var1) {
      return var1 + class_3532.method_15393(var0 - var1);
   }

   public static float n(float var0, float var1) {
      return Math.round((var1 - var0) / 360.0F) * 360.0F;
   }

   private static void l() {
      class_746 var0 = class_310.method_1551().field_1724;
      if (var0 != null) {
         float var1 = n(var0.field_3932, var0.method_36454());
         if (var1 != 0.0F) {
            var0.field_3932 += var1;
            var0.field_3931 += var1;
            ClientLog.v("Camera", "Hand sway moved {} degrees back onto the player's rotation", var1);
         }
      }
   }

   public static void E(double var0, double var2) {
      m += (float)var0 * 0.15F;
      float var4 = d() ? 90.0F : 89.0F;
      C = class_3532.method_15363(C + (float)var2 * 0.15F, -var4, var4);
   }

   public static float g() {
      return m;
   }

   public static float o$asfloat() {
      return class_310.method_1551().field_1690.method_31044().method_31035() ? m - 180.0F : m;
   }

   public static float J() {
      return C;
   }

   public static class_243 W(float var0) {
      return D.method_35590(e, var0);
   }

   public static void A(double var0, double var2, boolean var4) {
      class_310 var5 = class_310.method_1551();
      D = e;
      if (d() && var5.field_1755 == null && var5.method_1569()) {
         e = e.method_1019(VectorGeometrySupport436.T(m, FreecamModule.c(), var0, var2, var4));
      }
   }

   private static void X(VectorGeometrySupport776.z var0) {
      class_310 var1 = class_310.method_1551();
      class_5498 var2 = j == null ? var1.field_1690.method_31044() : j;
      class_5498 var3 = var0 == VectorGeometrySupport776.z.w ? (FreecamModule.z$asboolean() && var2.method_31034() ? class_5498.field_26665 : var2) : class_5498.field_26665;
      if (var1.field_1690.method_31044() != var3) {
         var1.field_1690.method_31043(var3);
      }
   }

   public static float[] N(float var0, float var1, boolean var2) {
      return new float[]{var2 ? var0 - 180.0F : var0, var2 ? -var1 : var1};
   }

   private static void w(String var0) {
      if (W.p != VectorGeometrySupport776.z.u) {
         if (W.p == VectorGeometrySupport776.z.e) {
            ClientLog.v("Scaffold", "Independent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.v) {
            ClientLog.G("AutoTrap", "Independent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.r) {
            ClientLog.G("AutoWeb", "Independent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.J) {
            ClientLog.G("AutoAnchor", "Independent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.h) {
            ClientLog.v("AutoCrystal", "Independent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.V) {
            ClientLog.G("PearlCatch", "Silent view {}", var0);
         } else if (W.p == VectorGeometrySupport776.z.g) {
            ClientLog.G("WindHop", "Silent view {}", var0);
         } else {
            if (W.p == VectorGeometrySupport776.z.L) {
               ClientLog.v("Aura", "Independent view {}", var0);
            }

            if (W.p == VectorGeometrySupport776.z.m) {
               ClientLog.v("Mace", "Independent view {}", var0);
            }
         }
      }
   }

   private VectorGeometrySupport776() {
   }

   public static final class p {
      private VectorGeometrySupport776.z p = VectorGeometrySupport776.z.D;
      private Object i;
      private Object R;

      public VectorGeometrySupport776.z s() {
         return this.p;
      }

      public boolean G(VectorGeometrySupport776.z var1) {
         if (var1 == VectorGeometrySupport776.z.u) {
            return false;
         } else if (this.p == VectorGeometrySupport776.z.u) {
            return true;
         } else if (var1 == VectorGeometrySupport776.z.M) {
            return this.p == VectorGeometrySupport776.z.D || this.p == var1;
         } else if (var1 == VectorGeometrySupport776.z.e) {
            return this.p == VectorGeometrySupport776.z.D || this.p == VectorGeometrySupport776.z.M || this.p == var1;
         } else if (V(var1)) {
            return this.p == VectorGeometrySupport776.z.D || this.p == VectorGeometrySupport776.z.e || this.p == VectorGeometrySupport776.z.M || V(this.p);
         } else if (var1 == VectorGeometrySupport776.z.L) {
            return this.p == VectorGeometrySupport776.z.D || this.p == VectorGeometrySupport776.z.e || this.p == VectorGeometrySupport776.z.M || V(this.p) || this.p == var1;
         } else if (var1 == VectorGeometrySupport776.z.m) {
            return this.p == VectorGeometrySupport776.z.D || this.p == VectorGeometrySupport776.z.e || this.p == VectorGeometrySupport776.z.M || V(this.p) || this.p == VectorGeometrySupport776.z.L || this.p == var1;
         } else if (var1 == VectorGeometrySupport776.z.h) {
            return this.p == VectorGeometrySupport776.z.D || this.p == VectorGeometrySupport776.z.e || this.p == VectorGeometrySupport776.z.M || V(this.p) || this.p == VectorGeometrySupport776.z.L || this.p == var1;
         } else if (var1 == VectorGeometrySupport776.z.g) {
            return this.p != VectorGeometrySupport776.z.x && this.p != VectorGeometrySupport776.z.w && this.p != VectorGeometrySupport776.z.V;
         } else if (var1 != VectorGeometrySupport776.z.V) {
            return var1 == VectorGeometrySupport776.z.x ? this.p != VectorGeometrySupport776.z.w : true;
         } else {
            return this.p != VectorGeometrySupport776.z.x && this.p != VectorGeometrySupport776.z.w;
         }
      }

      private static boolean V(VectorGeometrySupport776.z var0) {
         return var0 == VectorGeometrySupport776.z.v || var0 == VectorGeometrySupport776.z.r || var0 == VectorGeometrySupport776.z.J;
      }

      public boolean I(VectorGeometrySupport776.z var1, Object var2, Object var3) {
         if (!this.G(var1)) {
            return false;
         }

         this.p = var1;
         this.i = var2;
         this.R = var3;
         return true;
      }

      public boolean D(VectorGeometrySupport776.z var1) {
         if (this.p == var1 && var1 != VectorGeometrySupport776.z.D && var1 != VectorGeometrySupport776.z.u) {
            this.p = VectorGeometrySupport776.z.u;
            return true;
         } else {
            return false;
         }
      }

      public boolean z(Object var1, Object var2, boolean var3) {
         return var1 != null && var3 && this.i == var1 && this.R == var2;
      }

      public boolean e(VectorGeometrySupport776.z var1) {
         if (this.p != var1) {
            return false;
         }

         this.p = VectorGeometrySupport776.z.D;
         this.i = this.R = null;
         return true;
      }
   }

   public enum z {
      D,
      u,
      M,
      e,
      v,
      r,
      J,
      L,
      m,
      h,
      g,
      V,
      x,
      w;
   }
}
