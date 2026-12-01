package com.blacklistclient;

import com.blacklistclient.module.FakeSpawnerModule;
import com.blacklistclient.module.Module;
import com.blacklistclient.module.ClientSupport562;
import java.awt.Color;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class GuiDrawingSupport529 extends GuiDrawingSupport533 {
   private final com.blacklistclient.module.Setting<?> s;
   private final boolean A;
   private boolean F;
   private boolean p;
   private boolean R;
   private boolean e;
   private boolean Y;
   private boolean l;
   private boolean V;
   private static final long Z = 300000000L;
   private long U;
   private Module j;
   private boolean P;
   private String E = "";
   private long x;
   private long v;
   private String W;
   private final ClientState615 G = new ClientState615(0.0);
   private final ClientState615 B = new ClientState615(0.0);
   private final ClientState615 c;
   private final ClientState615 m;
   private final ClientState615 o;
   private int K = 1;
   private int u = -1;
   private int y;
   private int H;
   private int b;
   private int k;
   private int T;
   private int L;
   private int X;
   private int a;
   private final GuiDrawingSupport545 C;
   private final GuiDrawingSupport545 t;
   private boolean n;
   private List<String> r = List.of();
   private int S;

   public GuiDrawingSupport529(com.blacklistclient.module.Setting<?> var1) {
      this(var1, false);
   }

   public GuiDrawingSupport529(com.blacklistclient.module.Setting<?> var1, boolean var2) {
      this.A = var2;
      this.s = var1;
      this.C = var1 instanceof com.blacklistclient.module.ChoiceSetting var3 && var3.isSearchable() ? new GuiDrawingSupport545("Search options...", var1x -> this.X$asvoid(), 96) : null;
      this.t = var1 instanceof ClientSupport562 var4 ? new GuiDrawingSupport545(var4.m(), var0 -> {}, 128).T(this::w$asvoid) : null;
      if (var1 instanceof com.blacklistclient.module.ChoiceSetting var5) {
         this.r = var5.getVisibleModes();
      }

      this.c = new ClientState615(var1 instanceof com.blacklistclient.module.BooleanSetting var6 && var6.getValue() ? 1 : 0);
      this.m = new ClientState615(var1 instanceof com.blacklistclient.module.NumericSetting var7 ? var7.L() : 0.0);
      this.o = new ClientState615(this.A() != null ? this.A().L() : 0.0);
      this.w = this.Q() > 0 ? this.Q() + 6 : (this.u() ? 38 : 26);
   }

   public boolean L() {
      return this.A || this.s.B();
   }

   public static GuiDrawingSupport529 g(com.blacklistclient.module.Setting<?> var0) {
      if (!(var0 instanceof com.blacklistclient.module.BooleanSetting)) {
         throw new IllegalArgumentException("Toggle chips require boolean settings");
      }

      GuiDrawingSupport529 var1 = new GuiDrawingSupport529(var0);
      var1.F = true;
      var1.w = 24;
      return var1;
   }

   public boolean i$asboolean() {
      return this.F;
   }

   public int O() {
      String var1 = this.q();
      return GuiDrawingSupport746.r(this.s.getDisplayName()) + 20 + (var1 == null ? 0 : i(var1) + 4);
   }

   public String J() {
      if (this.h() == null) {
         return this.s.F();
      }

      int var1 = this.p();
      String var2 = this.s instanceof com.blacklistclient.module.BooleanSetting ? "toggle" : "cycle";
      String var3 = var1 == -1
         ? "Middle click to bind a key or mouse button that " + var2 + "s this."
         : "Shortcut: " + ClientSupport647.S(var1) + ". Middle click to change, then Escape/Delete to clear.";
      return this.s.F() + " " + var3;
   }

   private Module h() {
      if (!this.P) {
         this.P = true;
         BlackListClient var1 = BlackListClient.b();
         if (var1 != null && var1.G() != null && JsonConfigurationSupport496.O(this.s)) {
            this.j = JsonConfigurationSupport496.S(var1.G().M(), this.s);
         }
      }

      return this.j;
   }

   private int p() {
      Module var1 = this.h();
      return var1 == null ? -1 : BlackListClient.b().e().F().j.C(var1, this.s);
   }

   private void r(int var1) {
      Module var2 = this.h();
      if (var2 != null && BlackListClient.b().e().L(var2, this.s, var1)) {
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
      }
   }

   private String q() {
      if (this.Y) {
         return "Press key…";
      }

      int var1 = this.p();
      return var1 == -1 ? null : ClientSupport647.S(var1);
   }

   private static int i(String var0) {
      return GuiDrawingSupport746.C(var0, GuiDrawingSupport746.c.M) + 8;
   }

   private void O(class_332 var1, int var2, int var3, int var4, int var5, int var6) {
      String var7 = this.q();
      if (var7 == null) {
         GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.s.getDisplayName(), var2), var3, var4, var5);
      } else {
         int var8 = Math.min(i(var7), Math.max(1, var2 / 2));
         String var9 = GuiDrawingSupport746.J(this.s.getDisplayName(), Math.max(1, var2 - var8 - 4));
         GuiDrawingSupport746.G(var1, var9, var3, var4, var5);
         int var10 = var3 + GuiDrawingSupport746.r(var9) + 4;
         com.blacklistclient.GuiDrawingSupport601.B(var1, var10, var4 - 2, var8, 13, 3, AwtGeometrySupport329.D(var5, 0.08));
         GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(var7, var8 - 8, GuiDrawingSupport746.c.M), var10 + 4, var4, this.Y ? var6 : AwtGeometrySupport329.D(var5, 0.7), GuiDrawingSupport746.c.M);
      }
   }

   public boolean j() {
      return this.p && this.I;
   }

   public void f() {
      this.p = false;
      this.R = false;
      this.B.w(0.0);
      if (this.C != null) {
         this.C.blur();
      }
   }

   private int o() {
      return this.C == null ? 0 : Math.min(24, this.T);
   }

   private int X$asint() {
      return Math.max(0, (this.T - this.o()) / this.T());
   }

   private int Q() {
      return this.s instanceof com.blacklistclient.module.ChoiceSetting var1 ? var1.o() : 0;
   }

   private int T() {
      return this.Q() > 0 ? 30 : 20;
   }

   private void X$asvoid() {
      this.r = ((com.blacklistclient.module.ChoiceSetting)this.s).j(this.C.h);
      this.L = this.S = 0;
      this.Z(this.X, this.a);
   }

   private int n() {
      return Math.min(148, this.d / 2 - 4);
   }

   private int k() {
      return this.D + this.d - this.n() - 4;
   }

   private boolean u() {
      return this.s instanceof com.blacklistclient.module.NumericSetting var1 && (var1.S() || var1.k() != null);
   }

   private int s() {
      return this.u() ? this.D + 6 : this.k();
   }

   private int d() {
      return this.u() ? this.g + 29 : this.g + 11;
   }

   private int R() {
      return Math.max(1, this.u() ? this.d - 12 : this.n() - this.i$asint() - 14);
   }

   private com.blacklistclient.module.NumericSetting A() {
      return this.s instanceof com.blacklistclient.module.NumericSetting var1 ? var1.k() : null;
   }

   private int i$asint() {
      if (!this.u()) {
         return 44;
      }

      if (class_310.method_1551() == null) {
         return 44;
      }

      if (this.u < 0) {
         this.u = Math.clamp(GuiDrawingSupport746.r(((com.blacklistclient.module.NumericSetting)this.s).I()) + 10, 44, 96);
      }

      return this.u;
   }

   private int w$asint() {
      return this.D + this.d - 4 - this.i$asint();
   }

   private String w$asString() {
      if (this.s instanceof com.blacklistclient.module.NumericSetting var8) {
         com.blacklistclient.module.NumericSetting var11 = var8.k();
         long var3 = Double.doubleToLongBits(var8.getValue());
         long var5 = var11 == null ? 0L : Double.doubleToLongBits(var11.getValue());
         if (this.W == null || this.x != var3 || this.v != var5) {
            this.W = !var8.S() && var11 == null && !var8.usesCompactNotation() ? BigDecimal.valueOf(var8.getValue()).stripTrailingZeros().toPlainString() : var8.r();
            this.x = var3;
            this.v = var5;
         }

         return this.W;
      } else if (this.s instanceof com.blacklistclient.module.ClientSupport589 var7) {
         return ClientSupport647.S(var7.getValue());
      } else {
         return this.s instanceof com.blacklistclient.module.ChoiceSetting var1 ? var1.getModeLabel(var1.getValue()) : this.s.getValueAsString();
      }
   }

   public void Z(int var1, int var2) {
      if (this.C == null && this.s instanceof com.blacklistclient.module.ChoiceSetting var3) {
         this.r = var3.getVisibleModes();
      }

      this.X = var1;
      this.a = var2;
      this.H = this.s instanceof com.blacklistclient.module.ChoiceSetting ? this.k() : this.D;
      this.k = this.s instanceof com.blacklistclient.module.ChoiceSetting ? this.n() : this.d;
      int var5 = this.s instanceof com.blacklistclient.module.ChoiceSetting ? (this.C == null ? 0 : 24) + Math.max(1, Math.min(8, this.r.size())) * this.T() : 80;
      this.T = Math.min(var5, Math.max(0, var2 - var1));
      int var6 = (int)Math.round((1.0 - this.B.a(this.p ? 1.0 : 0.0, 160)) * 4.0);
      this.b = Math.clamp(this.g + this.w + var6, var1, Math.max(var1, var2 - this.T));
      if (this.s instanceof com.blacklistclient.module.ChoiceSetting) {
         this.L = Math.clamp(this.L, 0, Math.max(0, this.r.size() - Math.max(1, this.X$asint())));
      }

      if (this.C != null) {
         this.C.D = this.H + 3;
         this.C.g = this.b + 2;
         this.C.d = Math.max(1, this.k - 6);
         this.C.w = Math.max(0, this.o() - 4);
      }
   }

   public boolean p(double var1, double var3) {
      return this.j() && GuiDrawingSupport414.X(var1, var3, this.H, this.b, this.k, this.T);
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      if (this.I) {
         boolean var4 = this.contains(var2, var3);
         double var5 = this.G.a(!var4 && !this.M ? 0.0 : 1.0, 150);
         int var7 = ClientData515.readableAccent(ClientData346.P(this.D), ClientData346.d);
         if (this.F && this.s instanceof com.blacklistclient.module.BooleanSetting var22) {
            double var24 = this.c.a(var22.getValue() ? 1.0 : 0.0, 150);
            int var26 = ClientData515.readableAccent(ClientData346.P(this.D), ClientData346.M | 0xFF000000);
            int var28 = AwtGeometrySupport329.W(ClientData346.B | 0xFF000000, ClientData346.K | 0xFF000000, var5);
            int var29 = AwtGeometrySupport329.W(var28, var26, var24);
            int var33 = ClientData346.d() ? this.w / 2 : 7;
            if (var24 > 0.01) {
               com.blacklistclient.GuiDrawingSupport601.a(var1, this.D, this.g, this.d, this.w, var33, 5.0F, AwtGeometrySupport329.D(var26, 0.22 * var24));
            }

            com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var33, var29);
            com.blacklistclient.GuiDrawingSupport601.a(var1, this.D, this.g, this.d, this.w, var33, AwtGeometrySupport329.W(ClientData346.D, var26, var24));
            if (this.M && this.q) {
               com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, var33);
            }

            this.O(var1, this.d - 16, this.D + 8, this.g + (this.w - 9) / 2, ClientData515.controlInk(var29), var7);
         } else {
            if (var5 > 0.001 && ClientData346.d()) {
               com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, ClientData346.m + 1, AwtGeometrySupport329.D(ClientData346.H, 0.028 * var5));
            }

            int var8 = this.Q();
            int var23 = var8 > 0 ? var8 + 8 : 0;
            int var10 = var8 > 0 ? this.g + (this.w - 26) / 2 : this.g;
            if (var8 > 0 && this.s instanceof com.blacklistclient.module.ChoiceSetting var11) {
               var11.m(var1, var11.getValue(), this.D + 4, this.g + 3, var8);
            }

            this.O(
               var1,
               this.s instanceof com.blacklistclient.module.BooleanSetting ? this.d - 42 : (this.u() ? this.d - this.i$asint() - 16 : this.d / 2 - 12 - var23),
               this.D + 4 + var23,
               var10 + 7,
               ClientData346.H,
               var7
            );
            int var25 = this.M && this.q ? 1 : 0;
            if (this.s instanceof com.blacklistclient.module.BooleanSetting var27) {
               if (var25 != 0) {
                  com.blacklistclient.GuiDrawingSupport601.C(var1, this.D + this.d - 28, this.g + 6, 24, 13, 6);
               }

               com.blacklistclient.GuiDrawingSupport601.s(var1, this.D + this.d - 28, this.g + 6, this.c.a(var27.getValue() ? 1.0 : 0.0, 180));
            } else if (this.s instanceof com.blacklistclient.module.NumericSetting var13) {
               com.blacklistclient.GuiDrawingSupport601.x(var1, this.w$asint(), this.g + 3, this.i$asint(), 20, !this.l && var25 == 0 ? var5 * 0.3 : 1.0);
               String var31 = GuiDrawingSupport746.J(this.l ? this.E + "_" : this.w$asString(), this.i$asint() - 10);
               GuiDrawingSupport746.G(var1, var31, this.w$asint() + this.i$asint() - 6 - GuiDrawingSupport746.r(var31), this.g + 7, this.l ? ClientData346.H : AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, var5));
               if (this.R) {
                  this.m.w(var13.L());
               }

               double var15 = this.m.a(var13.L(), 160);
               com.blacklistclient.module.NumericSetting var17 = this.A();
               if (ClientData346.d()) {
                  double var37 = -1.0;
                  if (var17 != null) {
                     if (this.R) {
                        this.o.w(var17.L());
                     }

                     var37 = this.o.a(var17.L(), 160);
                  }

                  this.b(var1, var15, var37, Math.max(var5, this.R ? 1.0 : 0.0), var7);
                  return;
               }

               com.blacklistclient.GuiDrawingSupport601.B(var1, this.s(), this.d() + 1, this.R(), 2, 1, ClientData346.D);
               if (var17 == null) {
                  com.blacklistclient.GuiDrawingSupport601.B(var1, this.s(), this.d() + 1, (int)(this.R() * var15), 2, 1, var7);
                  j(var1, this.s() + (int)(this.R() * var15), this.d() + 2, var5);
               } else {
                  if (this.R) {
                     this.o.w(var17.L());
                  }

                  double var18 = this.o.a(var17.L(), 160);
                  int var20 = (int)(this.R() * var15);
                  int var21 = (int)(this.R() * var18);
                  com.blacklistclient.GuiDrawingSupport601.B(var1, this.s() + var20, this.d() + 1, Math.max(0, var21 - var20), 2, 1, var7);
                  j(var1, this.s() + var20, this.d() + 2, var5);
                  j(var1, this.s() + var21, this.d() + 2, var5);
               }
            } else {
               int var32 = this.k();
               int var34 = this.n();
               com.blacklistclient.GuiDrawingSupport601.x(var1, var32, var10 + 2, var34, 20, !this.p && !this.e && var25 == 0 ? var5 * 0.3 : 1.0);
               if (this.s instanceof ClientSupport562) {
                  this.t.bounds(var32, this.g + 2, var34);
                  this.t.w = 20;
                  if (!this.n) {
                     this.t.h = this.w$asString();
                  }

                  this.t.render(var1, var2, var3);
               } else if (this.s instanceof com.blacklistclient.module.ClientSupport572 var16) {
                  GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(String.format("#%08X", var16.getValue()), var34 - 28), var32 + 6, this.g + 6, ClientData346.PH);
                  com.blacklistclient.GuiDrawingSupport601.B(var1, this.D + this.d - 23, this.g + 6, 14, 12, 3, var16.getValue());
                  RenderPipelineSupport779.A(var1, this.D + this.d - 23, this.g + 6, 14.0F, 12.0F, 3.0F, AwtGeometrySupport329.R(ClientData346.o, 2.0), AwtGeometrySupport329.R(ClientData346.J, 2.5));
               } else {
                  int var36 = this.s instanceof com.blacklistclient.module.ChoiceSetting var38 ? A(var1, var38, var38.getValue(), var32 + 6, var10 + 4) : 0;
                  int var39 = this.s instanceof com.blacklistclient.module.ClientSupport589 var40 && var40.getValue() < 0 ? 1 : 0;
                  String var41 = this.s instanceof com.blacklistclient.module.ClientSupport589 var43 && var43.D() ? "Press or click…" : "Press key…";
                  GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.e ? var41 : this.w$asString(), var34 - 22 - var36), var32 + 6 + var36, var10 + 6, this.e ? var7 : (var39 != 0 ? ClientData346.PH : ClientData346.H));
                  if (this.s instanceof com.blacklistclient.module.ChoiceSetting) {
                     GuiDrawingSupport554.N(var1, this.p ? GuiDrawingSupport554.G : GuiDrawingSupport554.s, this.D + this.d - 20, var10 + 5, 14, ClientData346.PH);
                  }
               }
            }
         }
      }
   }

   private void b(class_332 var1, double var2, double var4, double var6, int var8) {
      switch (ClientData346.x().slider()) {
         case "Minimal":
         case "Classic":
            this.H(var1, var2, var4, var6, var8, ClientData346.x().slider().equals("Classic"));
            return;
         default:
            float var23 = this.d() + 2;
            float var24 = this.R();
            float var11 = this.s();
            float var12 = 6.0F + (float)var6;
            float var13 = var12 / 2.0F;
            float var14 = var23 - var13;
            int var15 = var4 >= 0.0 ? 1 : 0;
            RenderPipelineSupport779.r(var1, var11, var14, var24, var12, var13, AwtGeometrySupport329.D(ClientData346.H, 0.1));
            RenderPipelineSupport779.A(var1, var11, var14, var24, var12, var13, AwtGeometrySupport329.D(ClientData346.D, 0.5), AwtGeometrySupport329.D(ClientData346.D, 0.5));
            float var16 = var15 != 0 ? (float)(var24 * Math.min(var2, var4)) : 0.0F;
            float var17 = (float)(var24 * (var15 != 0 ? Math.max(var2, var4) : var2));
            float var18 = var11 + Math.max(0.0F, Math.min(var16 - var13, var24 - var12));
            float var19 = var11 + Math.min(var24, Math.max(var17 + var13, var16 + var12));
            float var20 = Math.max(var12, var19 - var18);
            int var21 = AwtGeometrySupport329.W(var8, ClientData346.f | 0xFF000000, 0.6);
            if (var6 > 0.01) {
               com.blacklistclient.GuiDrawingSupport601.a(var1, var18, var14, var20, var12, var13, 5.0F, AwtGeometrySupport329.D(var8, 0.35 * var6));
            }

            RenderPipelineSupport779.u(var1, var18, var14, var20, var12, var13, var21, var8);
            RenderPipelineSupport779.F(var1, var18, var14, var20, var12 / 2.0F, var13, 956301311, 16777215);
            float var22 = var12 - 2.5F;
            if (var15 != 0) {
               U(var1, var18 + var13, var23, var22, this.R && this.K == 1 ? 1.0 : 0.0, var8);
               U(var1, var18 + var20 - var13, var23, var22, this.R && this.K == 2 ? 1.0 : 0.0, var8);
            } else {
               U(var1, var18 + var20 - var13, var23, var22, this.R ? 1.0 : 0.0, var8);
            }
      }
   }

   private void H(class_332 var1, double var2, double var4, double var6, int var8, boolean var9) {
      float var10 = this.d() + 2;
      float var11 = this.R();
      float var12 = this.s();
      float var13 = var9 ? 4.0F : 2.5F + (float)var6;
      float var14 = var10 - var13 / 2.0F;
      int var15 = var4 >= 0.0 ? 1 : 0;
      RenderPipelineSupport779.r(var1, var12, var14, var11, var13, var13 / 2.0F, AwtGeometrySupport329.D(ClientData346.H, var9 ? 0.14 : 0.16));
      float var16 = var15 != 0 ? (float)(var11 * Math.min(var2, var4)) : 0.0F;
      float var17 = (float)(var11 * (var15 != 0 ? Math.max(var2, var4) : var2));
      float var18 = Math.max(var13, var17 - var16);
      if (var9) {
         if (var6 > 0.01) {
            com.blacklistclient.GuiDrawingSupport601.a(var1, var12 + var16, var14, var18, var13, var13 / 2.0F, 5.0F, AwtGeometrySupport329.D(var8, 0.4 * var6));
         }

         RenderPipelineSupport779.u(var1, var12 + var16, var14, var18, var13, var13 / 2.0F, AwtGeometrySupport329.W(var8, ClientData346.f | 0xFF000000, 0.6), var8);
      } else {
         RenderPipelineSupport779.r(var1, var12 + var16, var14, var18, var13, var13 / 2.0F, var8);
      }

      float var19 = (var9 ? 7 : 6) + 2.0F * (float)var6;
      if (var15 != 0) {
         F(var1, var12 + var16, var10, var19, var8, var9);
      }

      F(var1, var12 + var17, var10, var19, var8, var9);
   }

   private static void F(class_332 var0, float var1, float var2, float var3, int var4, boolean var5) {
      float var6 = var1 - var3 / 2.0F;
      float var7 = var2 - var3 / 2.0F;
      RenderPipelineSupport779.K(var0, var6, var7, var3, var3, var3 / 2.0F, 1.5F, 1073741824, 1342177280);
      RenderPipelineSupport779.r(var0, var6, var7, var3, var3, var3 / 2.0F, var5 ? -1 : ClientData346.d | 0xFF000000);
      RenderPipelineSupport779.X(var0, var6, var7, var3, var3, var3 / 2.0F, var4);
   }

   private static void U(class_332 var0, float var1, float var2, float var3, double var4, int var6) {
      float var7 = var1 - var3 / 2.0F;
      float var8 = var2 - var3 / 2.0F;
      RenderPipelineSupport779.K(var0, var7, var8, var3, var3, var3 / 2.0F, 1.5F, 1174405120, 1375731712);
      if (var4 > 0.01) {
         com.blacklistclient.GuiDrawingSupport601.a(var0, var7, var8, var3, var3, var3 / 2.0F, 5.0F, AwtGeometrySupport329.D(var6, 0.45 * var4));
      }

      RenderPipelineSupport779.r(var0, var7, var8, var3, var3, var3 / 2.0F, -1);
   }

   private static void j(class_332 var0, int var1, int var2, double var3) {
      int var5 = 8 + (int)Math.round(var3);
      RenderPipelineSupport779.r(var0, var1 - var5 / 2 - 1, var2 - var5 / 2 - 1, var5 + 2, var5 + 2, var5 / 2.0F + 1.0F, 855638016);
      RenderPipelineSupport779.r(var0, var1 - var5 / 2, var2 - var5 / 2, var5, var5, var5 / 2.0F, -723722);
   }

   public void S(class_332 var1, int var2, int var3) {
      if (this.j()) {
         try (ClientSupport373 var4 = ClientSupport373.O(this.B.a(1.0, 160))) {
            boolean var5 = ClientData346.d();
            if (var5) {
               com.blacklistclient.GuiDrawingSupport601.N(var1, this.H, this.b, this.k, this.T, ClientData346.X, ClientData346.p, 1.0);
            } else {
               com.blacklistclient.GuiDrawingSupport601.o(var1, this.H, this.b, this.k, this.T);
               com.blacklistclient.GuiDrawingSupport601.W(var1, this.H, this.b, this.k, this.T, ClientData346.m, ClientData346.p, 1.0);
            }

            var1.method_44379(this.H, this.b, this.H + this.k, this.b + this.T);

            try {
               if (this.s instanceof com.blacklistclient.module.ChoiceSetting var6) {
                  if (this.C != null) {
                     this.C.render(var1, var2, var3);
                  }

                  int var27 = this.b + this.o();
                  int var28 = Math.min(this.r.size() - this.L, this.X$asint());
                  int var29 = this.T();
                  if (this.r.isEmpty() && this.X$asint() > 0) {
                     GuiDrawingSupport746.G(var1, "No matching blocks", this.H + 8, var27 + 6, ClientData346.PH);
                  }

                  for (int var30 = 0; var30 < var28; var30++) {
                     String var31 = this.r.get(var30 + this.L);
                     int var33 = var27 + var30 * var29;
                     boolean var34 = GuiDrawingSupport414.X(var2, var3, this.H, var33, this.k, var29);
                     boolean var35 = var6.G(var31);
                     int var16 = !var34 && (this.C == null || this.S != var30 + this.L) ? 0 : 1;
                     if (var5 && var35) {
                        com.blacklistclient.GuiDrawingSupport601.B(var1, this.H + 2, var33 + 1, this.k - 4, var29 - 2, ClientData346.m, ClientData346.i(this.H, var16 != 0 ? 1.3 : 1.0));
                     } else if (var16 != 0 || var35) {
                        com.blacklistclient.GuiDrawingSupport601.B(var1, this.H + 2, var33 + 1, this.k - 4, var29 - 2, ClientData346.m, var5 ? AwtGeometrySupport329.D(ClientData346.H, 0.08) : ClientData346.K);
                     }

                     int var17;
                     if (var6.o() > 0) {
                        var6.m(var1, var31, this.H + 5, var33 + 3, var29 - 6);
                        var17 = var29 - 4;
                     } else {
                        var17 = A(var1, var6, var31, this.H + 8, var33 + 2);
                     }

                     GuiDrawingSupport746.G(
                        var1,
                        GuiDrawingSupport746.J(var6.getModeLabel(var31), this.k - 16 - var17),
                        this.H + 8 + var17,
                        var33 + (var29 - 8) / 2,
                        !var35 && !var34 ? AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, 0.5) : ClientData346.H
                     );
                  }

                  com.blacklistclient.GuiDrawingSupport601.t(var1, this.H + this.k - 3, var27, this.X$asint() * var29, this.r.size() * var29, this.L * var29);
               } else if (this.s instanceof com.blacklistclient.module.ClientSupport572 var7) {
                  float[] var26 = Color.RGBtoHSB(var7.getValue() >> 16 & 0xFF, var7.getValue() >> 8 & 0xFF, var7.getValue() & 0xFF, null);
                  String[] var9 = new String[]{"H", "S", "V", "A"};
                  int var10 = Math.max(1, this.k - 28);

                  for (int var11 = 0; var11 < 4; var11++) {
                     int var12 = this.b + 6 + var11 * 18;
                     GuiDrawingSupport746.G(var1, var9[var11], this.H + 5, var12, ClientData346.PH);

                     for (byte var13 = 0; var13 < var10; var13 += 3) {
                        float var14 = (float)var13 / var10;

                        int var15 = switch (var11) {
                           case 0 -> AwtGeometrySupport329.X(var14, 1.0F, 1.0F);
                           case 1 -> AwtGeometrySupport329.X(var26[0], var14, var26[2]);
                           case 2 -> AwtGeometrySupport329.X(var26[0], var26[1], var14);
                           default -> AwtGeometrySupport329.W(ClientData346.Z, var7.getValue() | 0xFF000000, var14);
                        };
                        GuiDrawingSupport414.Z(var1, this.H + 20 + var13, var12, Math.min(3, var10 - var13), 10, var15);
                     }

                     float var32 = var11 < 3 ? var26[var11] : (var7.getValue() >>> 24) / 255.0F;
                     GuiDrawingSupport414.a(var1, this.H + 19 + (int)(var32 * var10), var12 - 1, 3, 12, ClientData346.H);
                  }
               }
            } finally {
               var1.method_44380();
            }

            if (!var5) {
               RenderPipelineSupport779.A(var1, this.H, this.b, this.k, this.T, ClientData346.m, AwtGeometrySupport329.R(ClientData346.o, 1.5), AwtGeometrySupport329.R(ClientData346.J, 1.5));
            }
         }
      }
   }

   private static int A(class_332 var0, com.blacklistclient.module.ChoiceSetting var1, String var2, int var3, int var4) {
      int var5 = var1.drawModeIcon(var0, var2, var3, var4);
      if (var5 > 0) {
         return var5;
      }

      class_1799 var6 = var1.getModeIcon(var2);
      if (var6.method_7960()) {
         return 0;
      }

      var0.method_51427(var6, var3, var4);
      return 18;
   }

   public boolean b(double var1, double var3, int var5) {
      if (!this.p(var1, var3)) {
         return false;
      }

      if (var5 != 0) {
         return true;
      }

      if (this.s instanceof com.blacklistclient.module.ChoiceSetting var6) {
         if (this.C != null && var3 < this.b + this.o()) {
            this.C.click(var1, var3, var5);
            return true;
         }

         int var8 = (int)(var3 - this.b - this.o()) / this.T();
         if (var8 < 0 || var8 >= this.X$asint() || var8 + this.L >= this.r.size()) {
            return true;
         }

         this.K(var6, this.r.get(var8 + this.L));
         this.f();
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
      } else if (this.s instanceof com.blacklistclient.module.ClientSupport572) {
         this.y = Math.clamp((int)(var3 - this.b - 6.0) / 18, 0, 3);
         this.R = true;
         this.drag(var1, var3);
      }

      return true;
   }

   private void K(com.blacklistclient.module.ChoiceSetting var1, String var2) {
      try {
         var1.setValue(var2);
      } catch (IllegalArgumentException var5) {
         FakeSpawnerModule var4 = FakeSpawnerModule.i();
         if (var4 == null || !var4.W().contains(var1)) {
            throw var5;
         }

         MinecraftClientSupport245.q(class_2561.method_43470(var5.getMessage()), true);
      }
   }

   public void V(double var1) {
      if (this.s instanceof com.blacklistclient.module.ChoiceSetting) {
         this.L -= (int)var1;
         this.Z(this.X, this.a);
      }
   }

   @Override
   public boolean click(double var1, double var3, int var5) {
      if (!this.contains(var1, var3)) {
         return false;
      }

      this.M = true;
      if (this.e && (var5 == 0 || var5 == 1) && this.s instanceof com.blacklistclient.module.ClientSupport589 var6 && var6.D()) {
         if (System.nanoTime() - this.U < 300000000L) {
            return true;
         }

         var6.J(ClientSupport647.K(var5));
         this.e = false;
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
         return true;
      } else if (var5 == 2 && this.h() != null && !this.Y) {
         this.l = false;
         this.n = false;
         this.e = false;
         this.f();
         if (this.t != null) {
            this.t.blur();
         }

         this.Y = true;
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
         return true;
      } else if (var5 == 1) {
         this.l = false;
         this.n = false;
         this.e = false;
         this.Y = false;
         if (this.t != null) {
            this.t.blur();
         }

         if (this.s instanceof com.blacklistclient.module.ChoiceSetting var12) {
            this.K(var12, var12.O());
         } else {
            this.s.T();
         }

         if (this.A() != null) {
            this.A().T();
         }

         MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
         return true;
      } else {
         if (var5 != 0) {
            return false;
         }

         if (this.Y) {
            this.Y = false;
            return true;
         }

         if (this.s instanceof com.blacklistclient.module.BooleanSetting var11) {
            var11.h();
            MinecraftClientSupport282.b(var11.getValue() ? MinecraftClientSupport282.d.d : MinecraftClientSupport282.d.n);
         } else if (this.s instanceof com.blacklistclient.module.NumericSetting var13) {
            if (this.A() != null) {
               if (var3 >= this.g + 22) {
                  double var16 = this.G(var1);
                  this.K = Math.abs(var16 - var13.getValue()) > Math.abs(var16 - this.A().getValue()) ? 2 : 1;
                  this.R = true;
                  this.drag(var1, var3);
               }
            } else if (this.u() ? !(var3 < this.g + 24) || !(var1 >= this.w$asint() - 4) : !(var1 >= this.w$asint() - 4)) {
               if (this.u() ? var3 >= this.g + 22 : var1 >= this.k() - 4) {
                  this.N();
                  this.R = true;
                  this.drag(var1, var3);
               }
            } else {
               this.E = var13.getEditValueAsString();
               this.l = true;
               this.V = true;
            }
         } else if (this.s instanceof com.blacklistclient.module.ChoiceSetting var8) {
            this.p = (!this.p);
            MinecraftClientSupport282.b(this.p ? MinecraftClientSupport282.d.D : MinecraftClientSupport282.d.g);
            if (this.C != null) {
               this.C.h = "";
               this.C.M = this.p;
            }

            this.r = var8.getVisibleModes();
            this.S = Math.max(0, this.r.indexOf(var8.getValue()));
            this.L = Math.max(0, this.S - 2);
            this.Z(this.X, this.a);
         } else if (this.s instanceof com.blacklistclient.module.ClientSupport572) {
            this.p = (!this.p);
            MinecraftClientSupport282.b(this.p ? MinecraftClientSupport282.d.D : MinecraftClientSupport282.d.g);
         } else if (this.s instanceof ClientSupport562) {
            this.t.bounds(this.k(), this.g + 2, this.n());
            this.t.w = 20;
            this.t.h = this.w$asString();
            this.n = true;
            this.t.click(this.k() + 2, this.g + 4, 0);
            this.t.T$asvoid();
         } else if (this.s instanceof com.blacklistclient.module.ClientSupport589) {
            this.e = true;
            this.U = System.nanoTime();
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
         }

         return true;
      }
   }

   @Override
   public void drag(double var1, double var3) {
      if (this.R) {
         if (this.A() != null) {
            if (this.d(this.G(var1))) {
               MinecraftClientSupport282.b(MinecraftClientSupport282.d.E);
            }
         } else if (this.s instanceof com.blacklistclient.module.NumericSetting var5) {
            double var12 = var5.getValue();
            var5.a((var1 - this.s()) / this.R());
            if (var12 != var5.getValue()) {
               MinecraftClientSupport282.b(MinecraftClientSupport282.d.E);
            }
         }

         if (this.s instanceof com.blacklistclient.module.ClientSupport572 var11) {
            double var14 = Math.clamp((var1 - this.H - 20.0) / Math.max(1, this.k - 28), 0.0, 1.0);
            int var8 = var11.getValue();
            float[] var9 = Color.RGBtoHSB(var8 >> 16 & 0xFF, var8 >> 8 & 0xFF, var8 & 0xFF, null);
            if (this.y < 3) {
               var9[this.y] = (float)var14;
            }

            int var10 = this.y == 3 ? (int)(var14 * 255.0) : var8 >>> 24;
            var11.setValue(AwtGeometrySupport329.X(var9[0], var9[1], var9[2]) & 16777215 | var10 << 24);
            if (var8 != var11.getValue()) {
               MinecraftClientSupport282.b(MinecraftClientSupport282.d.E);
            }
         }
      }
   }

   private double G(double var1) {
      com.blacklistclient.module.NumericSetting var3 = (com.blacklistclient.module.NumericSetting)this.s;
      return var3.A() + Math.clamp((var1 - this.s()) / this.R(), 0.0, 1.0) * (var3.G() - var3.A());
   }

   private boolean d(double var1) {
      com.blacklistclient.module.NumericSetting var3 = (com.blacklistclient.module.NumericSetting)this.s;
      com.blacklistclient.module.NumericSetting var4 = this.A();
      double var5 = var3.getValue();
      double var7 = var4.getValue();
      if (this.K == 1) {
         var3.q(Math.min(var1, var4.getValue()));
      } else {
         var4.q(Math.max(var1, var3.getValue()));
      }

      return var5 != var3.getValue() || var7 != var4.getValue();
   }

   private void N() {
      if (this.l) {
         try {
            ((com.blacklistclient.module.NumericSetting)this.s).setFromEditString(this.E);
         } catch (IllegalArgumentException var2) {
         }

         this.l = false;
      }
   }

   private void w$asvoid() {
      if (this.n && this.s instanceof ClientSupport562 var1) {
         try {
            var1.Y(this.t.h);
         } catch (IllegalArgumentException var3) {
         }

         this.n = false;
         this.t.blur();
      }
   }

   @Override
   public void release() {
      this.R = false;
   }

   @Override
   public void blur() {
      super.blur();
      this.e = false;
      this.Y = false;
      this.f();
      this.N();
      this.w$asvoid();
   }

   public boolean P() {
      return this.M && (this.l || this.n || this.e || this.Y || this.p && this.C != null);
   }

   @Override
   public boolean captureMouse(int var1) {
      if (this.M && ClientSupport647.z(var1)) {
         int var2 = ClientSupport647.K(var1);
         if (this.e && this.s instanceof com.blacklistclient.module.ClientSupport589 var3) {
            var3.J(var2);
            this.e = false;
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
            return true;
         } else if (this.Y) {
            this.Y = false;
            this.r(var2);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean character(int var1) {
      if (this.M && this.n) {
         return this.t.character(var1);
      }

      if (this.M && this.p && this.C != null) {
         return this.C.character(var1);
      }

      int var2 = this.s instanceof com.blacklistclient.module.NumericSetting var3 && var3.usesCompactNotation() && "kKmMbBtT,$".indexOf(var1) >= 0 ? 1 : 0;
      if (this.M && this.l && ("0123456789.-+eE".indexOf(var1) >= 0 || var2 != 0)) {
         if (this.V) {
            this.E = "";
            this.V = false;
         }

         if (this.E.length() < 24) {
            this.E = this.E + (char)var1;
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.Q);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int var1) {
      if (!this.M) {
         return false;
      }

      if (this.n) {
         if (var1 == 256) {
            this.n = false;
            this.t.blur();
            return true;
         }

         if (var1 != 257 && var1 != 335) {
            return this.t.key(var1);
         }

         this.w$asvoid();
         return true;
      } else {
         if (this.e && this.s instanceof com.blacklistclient.module.ClientSupport589 var8) {
            var8.J(var1 != 256 && var1 != 261 ? var1 : -1);
            this.e = false;
            return true;
         }

         if (this.Y) {
            this.Y = false;
            this.r(var1 != 256 && var1 != 261 ? var1 : -1);
            return true;
         }

         if (this.l) {
            if (var1 == 256) {
               this.l = false;
            } else if (var1 == 257) {
               this.N();
            } else if (var1 == 259) {
               this.E = !this.V && !this.E.isEmpty() ? this.E.substring(0, this.E.length() - 1) : "";
               this.V = false;
            }

            return true;
         } else {
            if (this.p && var1 == 256) {
               this.f();
               return true;
            }

            if (this.p && this.C != null && this.s instanceof com.blacklistclient.module.ChoiceSetting var7) {
               if (var1 == 264 || var1 == 265) {
                  this.S = Math.clamp(this.S + (var1 == 264 ? 1 : -1), 0, Math.max(0, this.r.size() - 1));
                  if (this.S < this.L) {
                     this.L = this.S;
                  } else if (this.S >= this.L + Math.max(1, this.X$asint())) {
                     this.L = this.S - Math.max(1, this.X$asint()) + 1;
                  }

                  this.Z(this.X, this.a);
                  return true;
               } else {
                  if (var1 != 257 && var1 != 335) {
                     return this.C.key(var1);
                  }

                  if (!this.r.isEmpty()) {
                     this.K(var7, this.r.get(this.S));
                     this.f();
                     MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
                  }

                  return true;
               }
            } else if (this.s instanceof com.blacklistclient.module.ChoiceSetting var2 && this.p && (var1 == 264 || var1 == 265)) {
               List<java.lang.String> var15 = var2.getVisibleModes();
               int var4 = Math.clamp(var15.indexOf(var2.getValue()) + (var1 == 264 ? 1 : -1), 0, var15.size() - 1);
               this.K(var2, (String)var15.get(var4));
               this.L = Math.max(0, var4 - 2);
               this.Z(this.X, this.a);
               return true;
            } else if (this.s instanceof com.blacklistclient.module.NumericSetting var5 && this.A() != null && (var1 == 262 || var1 == 263)) {
               double var14 = this.K == 1 ? var5.getValue() : this.A().getValue();
               if (this.d(var14 + (var1 == 262 ? 1 : -1) * var5.J())) {
                  MinecraftClientSupport282.b(MinecraftClientSupport282.d.E);
               }

               return true;
            } else if (this.s instanceof com.blacklistclient.module.NumericSetting var6 && (var1 == 262 || var1 == 263)) {
               double var13 = var6.getValue();
               var6.q(var13 + (var1 == 262 ? 1 : -1) * var6.J());
               if (var13 != var6.getValue()) {
                  MinecraftClientSupport282.b(MinecraftClientSupport282.d.E);
               }

               return true;
            } else {
               return var1 != 257 && var1 != 32 ? false : this.click(this.F ? this.D + this.d / 2.0 : this.D + 2, this.g + 2, 0);
            }
         }
      }
   }
}
