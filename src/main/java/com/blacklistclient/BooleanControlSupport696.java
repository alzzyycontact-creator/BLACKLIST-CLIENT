package com.blacklistclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class BooleanControlSupport696 extends ClientSupport677 {
   private static final List<String> B = List.of(
      "Free", "Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right"
   );
   private final class_437 O;
   private BooleanControlSupport485 x;
   private BooleanControlSupport485.Type_w E;
   private BooleanControlSupport485.k u = BooleanControlSupport485.k.G;
   private final List<BooleanControlSupport696.Type_f> n = new ArrayList<>();
   private final List<BooleanControlSupport696.Type_f> w = new ArrayList<>();
   private final List<GuiDrawingSupport533> v = new ArrayList<>();
   private final Set<GuiDrawingSupport533> d = Collections.newSetFromMap(new IdentityHashMap<>());
   private final ClientState615 t = new ClientState615(1.0);
   private final Map<com.blacklistclient.module.Setting<?>, Object> i = new IdentityHashMap<>();
   private GuiDrawingSupport545 J;
   private BooleanControlSupport696.Type_f a;
   private BooleanControlSupport696.Type_f o;
   private BooleanControlSupport696.Type_f M;
   private BooleanControlSupport696.Type_f p;
   private com.blacklistclient.module.NumericSetting R;
   private com.blacklistclient.module.NumericSetting e;
   private com.blacklistclient.module.NumericSetting j;
   private com.blacklistclient.module.ChoiceSetting W;
   private com.blacklistclient.module.BooleanSetting X;
   private com.blacklistclient.module.BooleanSetting f;
   private boolean L = true;
   private boolean H;
   private boolean A;
   private boolean I;
   private boolean D = true;
   private boolean Z;
   private boolean h;
   private boolean m = true;
   private double P;
   private double k;
   private int r;
   private int z;
   private int V = -1;
   private int N = -1;
   private static boolean s;
   private String Q = "";
   private Object g;

   public BooleanControlSupport696(class_437 var1) {
      super("HUD Editor");
      this.O = var1;
   }

   public boolean N() {
      return this.A;
   }

   private JsonConfigurationSupport624 R() {
      return BlackListClient.b().e();
   }

   private boolean W(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      return this.R().F().j(var1.s);
   }

   protected void method_25426() {
      if (this.x == null) {
         com.blacklistclient.module.ModuleRegistry var1 = BlackListClient.b().G();
         List<com.blacklistclient.module.Module> var2 = Stream.of(var1.j("HUD"), var1.j("TargetHUD"), var1.j("Staff List"), var1.j("CustomCrosshair")).filter(Objects::nonNull).toList();
         this.x = new BooleanControlSupport485(() -> this.R().d(this.R().d()), this::W, var2);
         this.g = this.field_22787.field_1687;
         this.Z = s;
         ClientLog.G("HUD editor", "Opened canvas with floating dock, {}x{}; profile {}", this.field_22789, this.field_22790, this.R().d());
      } else {
         this.x.v();
      }

      com.blacklistclient.GuiDrawingSupport518.O();
      this.i();
   }

   private BooleanControlSupport696.Type_f R(String var1, String var2, Runnable var3, BooleanSupplier var4) {
      BooleanControlSupport696.Type_f var5 = new BooleanControlSupport696.Type_f(var1, var2, var3, var4);
      this.K.add(var5);
      return var5;
   }

   private void w(com.blacklistclient.module.Setting<?> var1, boolean var2) {
      GuiDrawingSupport529 var3 = new GuiDrawingSupport529(var1, true);
      this.v.add(var3);
      this.K.add(var3);
      if (var2) {
         this.d.add(var3);
      }
   }

   private void K(String var1, Runnable var2, boolean var3, boolean var4) {
      GuiDrawingSupport549 var5 = new GuiDrawingSupport549(var1, var2);
      var5.S = true;
      var5.L = var4;
      var5.w = 28;
      this.v.add(var5);
      this.K.add(var5);
      if (var3) {
         this.d.add(var5);
      }
   }

   private void w(String var1, String var2, boolean var3, Consumer<Boolean> var4) {
      com.blacklistclient.module.BooleanSetting var5 = new com.blacklistclient.module.BooleanSetting(var1, var2, var3);
      var5.a(var4);
      this.w(var5, false);
   }

   private void i() {
      this.t();
      this.n.clear();
      this.w.clear();
      this.v.clear();
      this.d.clear();
      this.J = null;
      this.R = this.e = this.j = null;
      this.W = null;
      this.X = this.f = null;
      this.n.add(this.R("Widgets", "panels-top-left", () -> this.S(BooleanControlSupport485.k.d), () -> this.u == BooleanControlSupport485.k.d));
      this.a = this.R("Undo (Ctrl+Z)", "rotate-ccw", () -> {
         this.O();
         this.x.g();
      }, () -> false);
      this.a.S = true;
      this.n.add(this.a);
      this.o = this.R("Redo (Ctrl+Shift+Z)", "rotate-ccw", () -> {
         this.O();
         this.x.n();
      }, () -> false);
      this.o.S = this.o.Q = true;
      this.n.add(this.o);
      BooleanControlSupport696.Type_f var1 = this.R("Editor options", "settings", () -> this.S(BooleanControlSupport485.k.X), () -> this.u == BooleanControlSupport485.k.X);
      var1.S = true;
      this.n.add(var1);
      this.M = this.R("Edit", "paintbrush", () -> {
         if (this.x.t() != null) {
            if (this.u != BooleanControlSupport485.k.Q && this.u != BooleanControlSupport485.k.A) {
               this.j(this.x.t());
            } else {
               this.c(BooleanControlSupport485.k.G);
            }
         }
      }, () -> this.u == BooleanControlSupport485.k.Q || this.u == BooleanControlSupport485.k.A);
      this.n.add(this.M);
      BooleanControlSupport696.Type_f var2 = this.R("Done", "", this::method_25419, () -> false);
      var2.F = true;
      this.n.add(var2);
      this.p = this.R("Save failed. Retry", "rotate-ccw", () -> {
         this.x.f();
         this.s();
      }, () -> false);
      if (this.u != BooleanControlSupport485.k.G) {
         BooleanControlSupport696.Type_f var3 = this.R("Close panel", "x", () -> this.c(BooleanControlSupport485.k.G), () -> false);
         var3.S = true;
         this.w.add(var3);
         if (this.u == BooleanControlSupport485.k.d) {
            this.J = new GuiDrawingSupport545("Search widgets", var1x -> {
               this.Q = var1x;
               this.r = 0;
               this.I();
            }, 80);
            this.J.h = this.Q;
            this.K.add(this.J);

            for (com.blacklistclient.GuiDrawingSupport518.Type_l var5 : com.blacklistclient.GuiDrawingSupport518.A()) {
               BooleanControlSupport696.Type_z var6 = new BooleanControlSupport696.Type_z(var5);
               this.v.add(var6);
               this.K.add(var6);
            }
         } else if (this.u == BooleanControlSupport485.k.X) {
            this.w("Snap to guides", "Align with screen edges and center", JsonConfigurationSupport442.l.snapping(), var1x -> this.x.M(var1x, JsonConfigurationSupport442.l.grid()));
            this.w("Show grid", "Show an eight-pixel placement grid", JsonConfigurationSupport442.l.grid(), var1x -> this.x.M(JsonConfigurationSupport442.l.snapping(), var1x));
            com.blacklistclient.module.BooleanSetting var7 = new com.blacklistclient.module.BooleanSetting("Preview hidden widgets", "Preview without enabling widgets", this.H);
            var7.O(() -> !this.A);
            var7.a(var1x -> this.H = var1x);
            GuiDrawingSupport529 var9 = new GuiDrawingSupport529(var7);
            this.v.add(var9);
            this.K.add(var9);
            this.w("Use live content", "Show current gameplay content instead of samples", this.A, var1x -> {
               this.x.v();
               this.A = var1x;
               com.blacklistclient.GuiDrawingSupport518.O();
            });
            this.K("Reset layout", () -> {
               this.O();
               this.x.H();
            }, false, true);
         } else if (this.x.t() != null) {
            this.w.add(this.R("Appearance", "", () -> this.c(BooleanControlSupport485.k.Q), () -> this.u == BooleanControlSupport485.k.Q));
            this.w.add(this.R("Position", "", () -> this.c(BooleanControlSupport485.k.A), () -> this.u == BooleanControlSupport485.k.A));
            com.blacklistclient.GuiDrawingSupport518.Type_l var8 = this.x.t();
            if (this.u == BooleanControlSupport485.k.Q) {
               this.X = new com.blacklistclient.module.BooleanSetting("Show widget", "Keep this widget visible in gameplay", com.blacklistclient.GuiDrawingSupport518.B(var8));
               this.X.a(var2x -> {
                  if (!this.I) {
                     com.blacklistclient.GuiDrawingSupport518.F(var8, var2x);
                     this.x.s();
                  }
               });
               this.w(this.X, false);
               this.H(var8);

               for (com.blacklistclient.module.Setting var11 : com.blacklistclient.GuiDrawingSupport518.J$asList(var8)) {
                  this.w(var11, false);
               }
            } else {
               this.f = new com.blacklistclient.module.BooleanSetting("Lock position", "Prevent moving and resizing this widget", this.W(var8));
               this.f.a(var2x -> {
                  if (!this.I) {
                     this.Y(var8, var2x.booleanValue());
                  }
               });
               this.w(this.f, false);
               this.R = new com.blacklistclient.module.NumericSetting("X", "Horizontal position in GUI pixels", var8.l(this.field_22789), 0.0, this.field_22789, 1.0);
               this.e = new com.blacklistclient.module.NumericSetting("Y", "Vertical position in GUI pixels", var8.M(this.field_22790), 0.0, this.field_22790, 1.0);
               this.R.a(var2x -> {
                  if (!this.I && !this.W(var8)) {
                     var8.e(var2x.intValue(), var8.M(this.field_22790), this.field_22789, this.field_22790);
                  }
               });
               this.e.a(var2x -> {
                  if (!this.I && !this.W(var8)) {
                     var8.e(var8.l(this.field_22789), var2x.intValue(), this.field_22789, this.field_22790);
                  }
               });
               this.w(this.R, true);
               this.w(this.e, true);
               this.H(var8);
               this.W = new com.blacklistclient.module.ChoiceSetting("Align", "Align within the full game viewport", Q(var8), B.toArray(String[]::new));
               this.W.a(var2x -> {
                  if (!this.I && !this.W(var8) && !var2x.equals("Free")) {
                     int var3x = B.indexOf(var2x) - 1;
                     JsonConfigurationSupport442.J.put(var8.s, new JsonConfigurationSupport442.v(var3x % 3 * 0.5, var3x / 3 * 0.5));
                  }
               });
               this.w(this.W, true);
               this.K("Reset placement", () -> {
                  this.O();
                  if (!this.W(var8)) {
                     this.x.b(var8::x);
                  }
               }, true, false);
            }
         }
      }

      this.I();
   }

   private void H(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      this.j = new com.blacklistclient.module.NumericSetting("Size", "Uniform widget scale", var1.S(), 0.2, 4.0, 0.01);
      this.j.a(var2 -> {
         if (!this.I && !this.W(var1)) {
            var1.V(var2);
         }
      });
      this.w(this.j, true);
   }

   private void S(BooleanControlSupport485.k var1) {
      this.c(this.u == var1 ? BooleanControlSupport485.k.G : var1);
   }

   private void c(BooleanControlSupport485.k var1) {
      this.O();
      this.x.v();
      this.h = false;
      this.L = true;
      if (this.u == BooleanControlSupport485.k.G || var1 == BooleanControlSupport485.k.d || var1 == BooleanControlSupport485.k.X) {
         this.V = this.N = -1;
      }

      this.u = var1;
      this.r = 0;
      this.t.w(this.m ? 0.0 : 1.0);
      this.t.a(1.0, 160);
      this.i();
   }

   private void j(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      this.O();
      this.x.V(var1);
      this.o(var1);
      ClientData303.z var2 = com.blacklistclient.GuiDrawingSupport518.o(com.blacklistclient.GuiDrawingSupport518.D(), var1).orElse(var1.k(this.field_22789, this.field_22790));
      this.V = var2.x() + var2.width() + 14;
      this.N = var2.y();
      if (this.V + 260 > this.field_22789 - 12) {
         this.V = Math.max(12, var2.x() - 274);
      }

      this.u = BooleanControlSupport485.k.Q;
      this.L = true;
      this.r = 0;
      this.t.w(this.m ? 0.0 : 1.0);
      this.t.a(1.0, 160);
      this.i();
   }

   private void c(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      this.O();
      this.x.V(var1);
      this.o(var1);
      this.u = BooleanControlSupport485.k.G;
      this.r = 0;
      this.i();
   }

   private void o(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      if (this.A && com.blacklistclient.GuiDrawingSupport518.o(com.blacklistclient.GuiDrawingSupport518.D(), var1).isEmpty()) {
         this.A = false;
      }
   }

   private void Y(com.blacklistclient.GuiDrawingSupport518.Type_l var1, boolean var2) {
      this.x.v();
      this.R().F().J(var1.s, var2);
      this.s();
   }

   private void s() {
      this.Z = s = (!this.R().N());
   }

   private boolean T(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      return this.Q.isBlank() || (com.blacklistclient.GuiDrawingSupport518.L(var1.s) + " " + var1.s).toLowerCase(Locale.ROOT).contains(this.Q.toLowerCase(Locale.ROOT));
   }

   private boolean b(GuiDrawingSupport533 var1) {
      return !(var1 instanceof BooleanControlSupport696.Type_z var2 && !this.T(var2.k));
   }

   private boolean t(GuiDrawingSupport533 var1) {
      return !(var1 instanceof GuiDrawingSupport529 var2 && !var2.L());
   }

   private void I() {
      this.m = this.R().F().k;
      this.z = this.v.stream().filter(this::b).filter(this::t).mapToInt(var0 -> var0.w + 4).sum();
      this.E = BooleanControlSupport485.Type_w.calculate(this.field_22789, this.field_22790, this.u, this.z, this.V, this.N, this.L, this.x.k() || this.Z);

      for (int var1 = 0; var1 < this.n.size(); var1++) {
         BooleanControlSupport696.Type_f var2 = this.n.get(var1);
         var2.I = (this.E.dock() != null);
         if (var2.I) {
            d(var2, this.E.tools().get(var1));
         }
      }

      this.a.N = this.x.l();
      this.o.N = this.x.y();
      this.M.N = (this.x.t() != null);
      this.p.I = (this.E.retry() != null);
      if (this.p.I) {
         d(this.p, this.E.retry());
      }

      ClientData303.z var9 = this.E.panel();
      ClientData303.z var10 = this.E.body();

      for (BooleanControlSupport696.Type_f var4 : this.w) {
         var4.I = (var9 != null);
      }

      if (var9 != null && !this.w.isEmpty()) {
         this.w.getFirst().bounds(var9.x() + var9.width() - 36, var9.y() + 9, 26);
         this.w.getFirst().w = 26;
         if (this.w.size() == 3) {
            int var11 = (var9.width() - 24) / 2;

            for (int var13 = 1; var13 < 3; var13++) {
               this.w.get(var13).bounds(var9.x() + 10 + (var13 - 1) * (var11 + 4), var9.y() + 43, var11);
               this.w.get(var13).w = 26;
            }
         }
      }

      if (this.J != null) {
         this.J.I = (var9 != null);
         if (var9 != null) {
            this.J.bounds(var9.x() + 10, var9.y() + 43, var9.width() - 20);
            this.J.w = 25;
         }
      }

      int var12 = var10 == null ? 0 : var10.height();
      this.r = Math.clamp(this.r, 0, Math.max(0, this.z - var12));
      int var14 = var10 == null ? 0 : var10.y() - this.r;

      for (GuiDrawingSupport533 var6 : this.v) {
         int var7 = this.b(var6) && this.t(var6) ? 1 : 0;
         var6.I = (var10 != null && var7 != 0 && var14 + var6.w > var10.y() && var14 < var10.y() + var10.height());
         var6.N = !(this.d.contains(var6) && this.x.t() != null && this.W(this.x.t()));
         if (var10 != null && var7 != 0) {
            var6.bounds(var10.x(), var14, var10.width());
            if (var6 instanceof GuiDrawingSupport529 var8) {
               var8.Z(var10.y(), var10.y() + var10.height());
            }

            var14 += var6.w + 4;
         }
      }

      if (this.G != null && (!this.G.I || !this.G.N)) {
         this.G.blur();
         this.G = this.y = null;
         this.y();
      }
   }

   private static void d(GuiDrawingSupport533 var0, ClientData303.z var1) {
      var0.bounds(var1.x(), var1.y(), var1.width());
      var0.w = var1.height();
   }

   @Override
   protected boolean accepts(GuiDrawingSupport533 var1, double var2, double var4) {
      return this.v.contains(var1)
         ? var1.contains(var2, var4) && this.E.controlContains(new ClientData303.z(var1.D, var1.g, var1.d, var1.w), var2, var4)
         : var1.contains(var2, var4);
   }

   @Override
   protected void focusChanged(GuiDrawingSupport533 var1) {
      if (this.v.contains(var1) && this.E.body() != null) {
         ClientData303.z var2 = this.E.body();
         if (var1.g < var2.y()) {
            this.r = this.r - (var2.y() - var1.g);
         }

         if (var1.g + var1.w > var2.y() + var2.height()) {
            this.r = this.r + (var1.g + var1.w - var2.y() - var2.height());
         }

         this.I();
      }
   }

   private static String Q(com.blacklistclient.GuiDrawingSupport518.Type_l var0) {
      JsonConfigurationSupport442.v var1 = JsonConfigurationSupport442.J.get(var0.s);
      if (var1 == null) {
         return var0.s.equals("crosshair") ? "Center" : "Free";
      }

      int var2 = (int)Math.round(var1.x() * 2.0);
      int var3 = (int)Math.round(var1.y() * 2.0);
      return var2 >= 0 && var2 <= 2 && var3 >= 0 && var3 <= 2 && Math.abs(var1.x() - var2 * 0.5) < 0.001 && Math.abs(var1.y() - var3 * 0.5) < 0.001
         ? B.get(var3 * 3 + var2 + 1)
         : "Free";
   }

   private void h() {
      com.blacklistclient.GuiDrawingSupport518.Type_l var1 = this.x.t();
      if (var1 != null) {
         this.I = true;

         try {
            if (this.R != null) {
               this.R.q((double)var1.l(this.field_22789));
            }

            if (this.e != null) {
               this.e.q((double)var1.M(this.field_22790));
            }

            if (this.j != null) {
               this.j.q(var1.S());
            }

            if (this.W != null) {
               this.W.setValue(Q(var1));
            }

            if (this.X != null) {
               this.X.setValue(com.blacklistclient.GuiDrawingSupport518.B(var1));
            }

            if (this.f != null) {
               this.f.setValue(this.W(var1));
            }
         } finally {
            this.I = false;
         }
      }
   }

   private void M() {
      this.x.r();
      if (this.i.isEmpty() && this.x.t() != null) {
         for (com.blacklistclient.module.Setting var2 : com.blacklistclient.GuiDrawingSupport518.J$asList(this.x.t())) {
            this.i.put(var2, var2.getValue());
         }
      }
   }

   private void y() {
      if (this.i.entrySet().stream().anyMatch(var0 -> !Objects.equals(var0.getValue(), var0.getKey().getValue()))) {
         this.x.s();
      }

      this.i.clear();
      this.x.i();
   }

   private void S() {
      this.G = this.y = null;
      this.K.clear();
      this.i.clear();
      com.blacklistclient.GuiDrawingSupport518.O();
      this.u = BooleanControlSupport485.k.G;
      this.h = false;
      this.r = 0;
   }

   private void O() {
      if (this.x.Z$asboolean()) {
         this.S();
      } else {
         if (this.G != null) {
            this.G.blur();
         }

         this.G = this.y = null;
         this.y();
      }
   }

   private boolean l() {
      return this.G instanceof GuiDrawingSupport545 || this.G instanceof GuiDrawingSupport529 var1 && var1.P();
   }

   @Override
   public boolean method_25402(class_11909 var1, boolean var2) {
      if (this.field_22787.field_1724 != null && this.field_22787.field_1687 != null) {
         if (this.x.Z$asboolean()) {
            this.S();
            this.i();
         }

         if (this.x.j().O$asboolean()) {
            return true;
         }

         this.I();

         for (GuiDrawingSupport533 var4 : this.K) {
            if (var4 instanceof GuiDrawingSupport529 var5 && var5.j()) {
               if (var5.p(var1.comp_4798(), var1.comp_4799())) {
                  this.M();
                  var5.b(var1.comp_4798(), var1.comp_4799(), ClientSupport644.m(var1));
                  this.y = var5;
                  return true;
               }

               var5.f();
            }
         }

         GuiDrawingSupport533 var6 = this.K.stream().filter(var2x -> this.accepts(var2x, var1.comp_4798(), var1.comp_4799())).findFirst().orElse(null);
         if (var6 != this.G) {
            this.O();
         }

         if (var6 != null) {
            this.M();
            this.G = var6;
            var6.M = true;
            var6.q = false;
            if (var6.click(var1.comp_4798(), var1.comp_4799(), ClientSupport644.m(var1))) {
               if (this.K.contains(var6)) {
                  this.y = var6;
               } else {
                  this.G = this.y = null;
               }
            }

            if (!(this.y instanceof GuiDrawingSupport529) && !this.l()) {
               this.y();
            }

            return true;
         } else if (this.E.panelContains(var1.comp_4798(), var1.comp_4799())) {
            if (ClientSupport644.m(var1) == 0 && var1.comp_4799() < this.E.panel().y() + 39) {
               this.h = true;
               this.P = var1.comp_4798() - this.E.panel().x();
               this.k = var1.comp_4799() - this.E.panel().y();
            }

            return true;
         } else {
            if (this.E.dock() != null && this.E.dock().contains(var1.comp_4798(), var1.comp_4799(), 0)) {
               return true;
            }

            if (this.u != BooleanControlSupport485.k.G) {
               this.c(BooleanControlSupport485.k.G);
            }

            if (this.E.canvasContains(var1.comp_4798(), var1.comp_4799())) {
               com.blacklistclient.GuiDrawingSupport518.Type_i var7 = ClientData303.q(com.blacklistclient.GuiDrawingSupport518.D(), var0 -> true, com.blacklistclient.GuiDrawingSupport518.Type_i::bounds, var1.comp_4798(), var1.comp_4799());
               if (ClientSupport644.m(var1) == 1) {
                  if (var7 == null) {
                     this.c(BooleanControlSupport485.k.d);
                  } else {
                     this.j(var7.element());
                  }
               } else if (ClientSupport644.m(var1) == 0) {
                  this.M();
                  this.x.j().F(var1.comp_4798(), var1.comp_4799(), 0, this.field_22789, this.field_22790, com.blacklistclient.GuiDrawingSupport518.D(), false);
               }
            }

            if (!this.x.j().O$asboolean()) {
               this.y();
            }

            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
         return true;
      } else if (!this.field_22787.method_1569()) {
         this.e();
         return true;
      } else if (this.h && this.E.panel() != null) {
         this.V = Math.max(0, (int)Math.round(var1.comp_4798() - this.P));
         this.N = Math.max(0, (int)Math.round(var1.comp_4799() - this.k));
         this.I();
         return true;
      } else {
         return this.x.j().O$asboolean()
            ? this.x
               .j()
               .c(
                  var1.comp_4798(),
                  var1.comp_4799(),
                  ClientSupport644.m(var1),
                  this.field_22789,
                  this.field_22790,
                  this.field_22787.method_74189(),
                  this.field_22787.method_74187()
               )
            : super.method_25403(var1, var2, var4);
      }
   }

   @Override
   public boolean method_25406(class_11909 var1) {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
         return true;
      }

      this.h = false;
      this.x.j().u(ClientSupport644.m(var1));
      super.method_25406(var1);
      if (!this.l()) {
         this.y();
      }

      return true;
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
         return true;
      }

      for (GuiDrawingSupport533 var10 : this.K) {
         if (var10 instanceof GuiDrawingSupport529 var11 && var11.p(var1, var3)) {
            var11.V(var7);
            return true;
         }
      }

      if (this.E.panelContains(var1, var3)) {
         this.O();
         this.r = this.r - (int)Math.round(var7 * 28.0);
         this.I();
      }

      return true;
   }

   @Override
   public boolean method_25400(class_11905 var1) {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
         return true;
      } else {
         return super.method_25400(var1);
      }
   }

   @Override
   public boolean method_25404(class_11908 var1) {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
      }

      int var2 = ClientSupport644.i(var1);
      int var3 = (var1.comp_4797() & 2) != 0 ? 1 : 0;
      int var4 = (var1.comp_4797() & 1) != 0 ? 1 : 0;
      if (this.l()) {
         if (var2 == 258) {
            this.O();
            return super.method_25404(var1);
         }

         this.M();
         boolean var9 = super.method_25404(var1);
         if (!this.l()) {
            this.y();
         }

         return var9;
      } else if (var2 == 256) {
         for (GuiDrawingSupport533 var11 : this.v) {
            if (var11 instanceof GuiDrawingSupport529 var7 && var7.j()) {
               var7.f();
               return true;
            }
         }

         if (this.u != BooleanControlSupport485.k.G) {
            this.c(BooleanControlSupport485.k.G);
         } else {
            this.method_25419();
         }

         return true;
      } else {
         if (var2 == 290) {
            this.O();
            this.x.v();
            this.u = BooleanControlSupport485.k.G;
            this.h = false;
            this.L = (!this.L);
            this.i();
            return true;
         }

         if (var3 == 0 || var2 != 90 && var2 != 89) {
            if (var2 == 87 && var3 == 0) {
               this.S(BooleanControlSupport485.k.d);
               return true;
            }

            com.blacklistclient.GuiDrawingSupport518.Type_l var5 = this.x.t();
            if (var2 == 69 && var3 == 0 && var5 != null) {
               this.j(var5);
               return true;
            }

            if (this.G == null && var5 != null && !this.W(var5) && var2 >= 262 && var2 <= 265) {
               int var10 = var4 != 0 ? 10 : 1;
               this.x.A(var2 == 262 ? var10 : (var2 == 263 ? -var10 : 0), var2 == 264 ? var10 : (var2 == 265 ? -var10 : 0), this.field_22789, this.field_22790);
               return true;
            }

            if (this.G == null && (var2 == 261 || var2 == 259) && var5 != null) {
               this.O();
               this.x.b(() -> var5.a(true));
               return true;
            }

            this.M();
            boolean var6 = super.method_25404(var1);
            if (!this.l()) {
               this.y();
            }

            return var6;
         } else {
            this.O();
            if (var2 != 89 && var4 == 0) {
               this.x.g();
            } else {
               this.x.n();
            }

            return true;
         }
      }
   }

   private void e() {
      this.h = false;
      this.O();
      this.x.v();
   }

   public void method_25393() {
      if (this.x.Z$asboolean()) {
         this.S();
         this.i();
      }

      if (this.field_22787.field_1687 == this.g && this.field_22787.field_1724 != null) {
         boolean var1 = this.field_22787.method_1569();
         if (!var1 && this.D) {
            this.e();
         }

         this.D = var1;
      } else {
         this.method_25419();
      }
   }

   public void method_25410(int var1, int var2) {
      if (this.x != null) {
         this.e();
      }

      super.method_25410(var1, var2);
   }

   public void method_25419() {
      if (this.x != null) {
         this.O();
         this.x.C();
      }

      if (this.Z) {
         this.s();
      }

      if (this.x != null && this.x.k() || this.Z) {
         GuiDrawingSupport780.T().z("HUD save failed", "Edits remain in memory. Reopen the editor to retry.", GuiDrawingSupport780.s.a, 6000L);
      }

      this.field_22787.method_1507(this.field_22787.field_1687 == this.g ? this.O : null);
   }

   public void method_25432() {
      if (this.x != null) {
         this.O();
         this.x.C();
      }

      ClientLog.v("HUD editor", "Released canvas input");
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      if (this.x != null && this.field_22787.field_1724 != null && this.field_22787.field_1687 != null) {
         if (this.x.Z$asboolean()) {
            this.S();
            this.i();
         }

         this.I();
         if (JsonConfigurationSupport442.l.grid() && !this.A) {
            BooleanControlSupport297.W(var1, this.field_22789, this.field_22790, this.field_22790, 8, 5, 117440511, 318767103);
         }

         com.blacklistclient.GuiDrawingSupport518.C(var1, this.x.t(), this.H, this.A);
         this.C(var1, var2, var3);
         this.h();
         JsonConfigurationSupport789 var5 = this.R().F();

         try (ClientData346.Type_m var6 = ClientData346.G(var5.Gr, var5.G7, var5.O, var5.S())) {
            var1.method_71048();
            if (this.E.dock() != null) {
               o(var1, this.E.dock());

               for (BooleanControlSupport696.Type_f var8 : this.n) {
                  var8.render(var1, var2, var3);
               }

               if (this.p.I) {
                  this.p.render(var1, var2, var3);
               }

               if (this.E.panel() == null && !this.x.j().O$asboolean() && !this.p.I) {
                  String var16 = this.x.t() == null ? "HUD editor" : com.blacklistclient.GuiDrawingSupport518.L(this.x.t().s);
                  String var19 = this.x.t() == null ? "Drag to move  /  Right-click to edit" : "Right-click to edit  /  Arrows to nudge";
                  int var9 = GuiDrawingSupport746.C(var16, GuiDrawingSupport746.c.e);
                  int var10 = GuiDrawingSupport746.C(var19, GuiDrawingSupport746.c.M);
                  int var11 = Math.min(this.field_22789 - 24, var9 + var10 + 28);
                  int var12 = (this.field_22789 - var11) / 2;
                  int var13 = this.E.dock().y() - 28;
                  com.blacklistclient.GuiDrawingSupport601.B(var1, var12, var13, var11, 21, 8, ClientData346.X());
                  GuiDrawingSupport746.X(var1, var16, var12 + 9, var13 + 6, ClientData346.H, GuiDrawingSupport746.c.e);
                  if (var9 + var10 + 28 <= var11) {
                     GuiDrawingSupport746.X(var1, var19, var12 + var9 + 19, var13 + 7, ClientData346.PH, GuiDrawingSupport746.c.M);
                  }
               }
            }

            this.L(var1, var2, var3);

            for (GuiDrawingSupport533 var20 : this.v) {
               if (var20 instanceof GuiDrawingSupport529 var22 && var22.j() && var20.I) {
                  var22.S(var1, var2, var3);
               }
            }

            if (this.K.stream().noneMatch(var0 -> var0 instanceof GuiDrawingSupport529 var1x && var1x.j())) {
               for (BooleanControlSupport696.Type_f var21 : this.n) {
                  if (var21.I && (var21.contains(var2, var3) || var21.M && var21.q)) {
                     var21.Y(var1);
                  }
               }
            }
         }
      }
   }

   private static void o(class_332 var0, ClientData303.z var1) {
      com.blacklistclient.GuiDrawingSupport601.f(var0, var1.x(), var1.y(), var1.width(), var1.height(), 10);
      com.blacklistclient.GuiDrawingSupport601.W(var0, var1.x(), var1.y(), var1.width(), var1.height(), 10, ClientData346.X(), 0.75);
   }

   private void L(class_332 var1, int var2, int var3) {
      ClientData303.z var4 = this.E.panel();
      ClientData303.z var5 = this.E.body();
      if (var4 != null) {
         if (!this.m) {
            this.t.w(1.0);
         }

         try (ClientSupport373 var6 = ClientSupport373.O(this.t.u())) {
            o(var1, var4);
            String var7 = this.u == BooleanControlSupport485.k.d ? "Widgets" : (this.u == BooleanControlSupport485.k.X ? "Editor options" : com.blacklistclient.GuiDrawingSupport518.L(this.x.t().s));
            if (this.u == BooleanControlSupport485.k.Q || this.u == BooleanControlSupport485.k.A) {
               GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(GuiDrawingSupport554.j(this.x.t().s)), var4.x() + 13, var4.y() + 15, 13, ClientData346.PH);
            }

            int var8 = var4.x() + (this.u != BooleanControlSupport485.k.Q && this.u != BooleanControlSupport485.k.A ? 14 : 34);
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.J(var7, var4.x() + var4.width() - var8 - 42), var8, var4.y() + 16, ClientData346.H, GuiDrawingSupport746.c.e);

            for (BooleanControlSupport696.Type_f var10 : this.w) {
               var10.render(var1, var2, var3);
            }

            if (this.J != null) {
               this.J.render(var1, var2, var3);
            }

            var1.method_44379(var5.x(), var5.y(), var5.x() + var5.width(), var5.y() + var5.height());

            try {
               for (GuiDrawingSupport533 var19 : this.v) {
                  if (var19.I) {
                     var19.render(var1, var5.contains(var2, var3, 0) ? var2 : -100, var3);
                  }
               }

               if (this.u == BooleanControlSupport485.k.d && this.v.stream().noneMatch(this::b)) {
                  GuiDrawingSupport746.X(var1, "No matching widgets", var5.x() + 6, var5.y() + 10, ClientData346.PH, GuiDrawingSupport746.c.o);
               }
            } finally {
               var1.method_44380();
            }

            com.blacklistclient.GuiDrawingSupport601.t(var1, var4.x() + var4.width() - 5, var5.y(), var5.height(), this.z, this.r);
         }
      }
   }

   private void C(class_332 var1, int var2, int var3) {
      List<com.blacklistclient.GuiDrawingSupport518.Type_i> var4 = com.blacklistclient.GuiDrawingSupport518.D();
      com.blacklistclient.GuiDrawingSupport518.Type_i var5 = this.E.canvasContains(var2, var3) ? ClientData303.q(var4, var0 -> true, com.blacklistclient.GuiDrawingSupport518.Type_i::bounds, var2, var3) : null;
      if (var5 != null && var5.element() != this.x.t()) {
         F(var1, var5.bounds(), -2137614688);
      }

      com.blacklistclient.GuiDrawingSupport518.Type_l var6 = this.x.t();
      com.blacklistclient.GuiDrawingSupport518.o(var4, var6).ifPresent(var3x -> {
         F(var1, var3x, AwtGeometrySupport329.D(ClientData346.a, 0.85));
         if (!this.W(var6) && !com.blacklistclient.GuiDrawingSupport518.k(var6)) {
            ClientData303.z var4x = ClientData303.n(var3x, this.field_22789, this.field_22790);
            com.blacklistclient.GuiDrawingSupport601.B(var1, var4x.x() - 1, var4x.y() - 1, var4x.width() + 2, var4x.height() + 2, 3, -1072096999);
            com.blacklistclient.GuiDrawingSupport601.B(var1, var4x.x() + 1, var4x.y() + 1, var4x.width() - 2, var4x.height() - 2, 2, ClientData346.a);
         }

         if (this.x.j().O$asboolean()) {
            String var8 = var6.l(this.field_22789) + ", " + var6.M(this.field_22790);
            int var5x = GuiDrawingSupport746.C(var8, GuiDrawingSupport746.c.M) + 12;
            int var6x = ClientData303.o(var3x.x(), var5x, this.field_22789);
            int var7 = Math.max(2, var3x.y() - 20);
            com.blacklistclient.GuiDrawingSupport601.B(var1, var6x, var7, var5x, 16, 5, -552003303);
            GuiDrawingSupport746.X(var1, var8, var6x + 6, var7 + 4, -1381654, GuiDrawingSupport746.c.M);
         }
      });
      if (this.x.j().O$asboolean()) {
         BooleanControlSupport297.o(var1, this.field_22789, this.field_22790, this.x.j().Z(), this.x.j().O$asint());
      }
   }

   private static void F(class_332 var0, ClientData303.z var1, int var2) {
      GuiDrawingSupport414.a(var0, var1.x() - 1, var1.y() - 1, var1.width() + 2, var1.height() + 2, var2);
   }

   private final class Type_f extends GuiDrawingSupport533 {
      final String Y;
      final String k;
      final Runnable K;
      final BooleanSupplier m;
      final ClientState615 x = new ClientState615(0.0);
      boolean S;
      boolean Q;
      boolean F;

      Type_f(String var2, String var3, Runnable var4, BooleanSupplier var5) {
         this.Y = var2;
         this.k = var3;
         this.K = var4;
         this.m = var5;
      }

      @Override
      public void render(class_332 var1, int var2, int var3) {
         if (this.I) {
            boolean var4 = this.m.getAsBoolean();
            int var5 = !this.contains(var2, var3) && (!this.M || !this.q) ? 0 : 1;
            if (!BooleanControlSupport696.this.m) {
               this.x.w(var5 != 0 ? 1.0 : 0.0);
            }

            double var6 = this.x.a(var5 != 0 ? 1.0 : 0.0, 160);
            int var8 = this.F ? ClientData346.d : (this.N ? ClientData346.H : ClientData346.t);
            if (this.F || var4 || var6 > 0.001) {
               com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, 7, this.F ? AwtGeometrySupport329.W(ClientData346.H, ClientData346.PH, var6 * 0.12) : AwtGeometrySupport329.W(ClientData346.d, ClientData346.PC, var4 ? 1.0 : var6));
            }

            byte var9 = 13;
            int var10 = this.S ? 0 : GuiDrawingSupport746.r(this.Y);
            int var11 = var10 + (this.k.isEmpty() ? 0 : var9 + (var10 == 0 ? 0 : 6));
            int var12 = this.D + Math.max(5, (this.d - var11) / 2);
            if (!this.k.isEmpty()) {
               var1.method_51448().pushMatrix();

               try {
                  if (this.Q) {
                     var1.method_51448().translate(var12 * 2 + var9, 0.0F);
                     var1.method_51448().scale(-1.0F, 1.0F);
                  }

                  GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(this.k), this.S ? this.D + (this.d - var9) / 2 : var12, this.g + (this.w - var9) / 2, var9, var8);
               } finally {
                  var1.method_51448().popMatrix();
               }
            }

            if (!this.S) {
               GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.Y, this.d - (this.k.isEmpty() ? 12 : 27)), var12 + (this.k.isEmpty() ? 0 : var9 + 6), this.g + (this.w - 9) / 2, var8);
            }

            if (this.M && this.q) {
               com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, 7);
            }
         }
      }

      void Y(class_332 var1) {
         if (this.S) {
            int var2 = GuiDrawingSupport746.C(this.Y, GuiDrawingSupport746.c.M) + 16;
            int var3 = ClientData303.o(this.D + (this.d - var2) / 2, var2, BooleanControlSupport696.this.field_22789);
            int var4 = Math.max(0, this.g - 27);
            com.blacklistclient.GuiDrawingSupport601.B(var1, var3, var4, var2, 20, 6, ClientData346.p);
            GuiDrawingSupport746.X(var1, this.Y, var3 + 8, var4 + 6, ClientData346.H, GuiDrawingSupport746.c.M);
         }
      }

      @Override
      public boolean click(double var1, double var3, int var5) {
         if (var5 == 0 && this.contains(var1, var3)) {
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
            this.K.run();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean key(int var1) {
         if (this.N && (var1 == 257 || var1 == 32)) {
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
            this.K.run();
            return true;
         } else {
            return false;
         }
      }
   }

   private final class Type_z extends GuiDrawingSupport533 {
      final com.blacklistclient.GuiDrawingSupport518.Type_l k;
      private final ClientState615 f = new ClientState615(0.0);
      private final ClientState615 A = new ClientState615(0.0);

      Type_z(com.blacklistclient.GuiDrawingSupport518.Type_l var2) {
         this.k = var2;
         this.w = 36;
         this.A.w(com.blacklistclient.GuiDrawingSupport518.B(var2) ? 1.0 : 0.0);
      }

      @Override
      public void render(class_332 var1, int var2, int var3) {
         boolean var4 = com.blacklistclient.GuiDrawingSupport518.B(this.k);
         int var5 = BooleanControlSupport696.this.x.t() == this.k ? 1 : 0;
         if (!BooleanControlSupport696.this.m) {
            this.f.w(this.contains(var2, var3) ? 1.0 : 0.0);
            this.A.w(var4 ? 1.0 : 0.0);
         }

         double var6 = this.f.a(!this.contains(var2, var3) && !this.M ? 0.0 : 1.0, 160);
         if (var5 != 0 || var6 > 0.001) {
            com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, 7, AwtGeometrySupport329.W(ClientData346.d, ClientData346.PC, var5 != 0 ? 0.8 : var6 * 0.65));
         }

         com.blacklistclient.GuiDrawingSupport601.B(var1, this.D + 4, this.g + 6, 24, 24, 6, ClientData346.B);
         GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(GuiDrawingSupport554.j(this.k.s)), this.D + 10, this.g + 12, 12, var4 ? ClientData346.H : ClientData346.PH);
         GuiDrawingSupport746.X(var1, GuiDrawingSupport746.J(com.blacklistclient.GuiDrawingSupport518.L(this.k.s), this.d - 74), this.D + 36, this.g + 7, ClientData346.H, GuiDrawingSupport746.c.e);
         GuiDrawingSupport746.X(var1, var4 ? "Visible" : "Hidden", this.D + 36, this.g + 21, ClientData346.PH, GuiDrawingSupport746.c.M);
         com.blacklistclient.GuiDrawingSupport601.s(var1, this.D + this.d - 30, this.g + 12, this.A.a(var4 ? 1.0 : 0.0, 180));
         if (this.M && this.q) {
            com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, 7);
         }
      }

      private void f() {
         BooleanControlSupport696.this.x.b(() -> {
            com.blacklistclient.GuiDrawingSupport518.F(this.k, !com.blacklistclient.GuiDrawingSupport518.B(this.k));
            BooleanControlSupport696.this.x.s();
         });
         MinecraftClientSupport282.b(com.blacklistclient.GuiDrawingSupport518.B(this.k) ? MinecraftClientSupport282.d.d : MinecraftClientSupport282.d.n);
      }

      @Override
      public boolean click(double var1, double var3, int var5) {
         if (var5 == 1) {
            BooleanControlSupport696.this.j(this.k);
            return true;
         }

         if (var5 != 0) {
            return false;
         }

         if (var1 >= this.D + this.d - 38) {
            this.f();
         } else {
            BooleanControlSupport696.this.c(this.k);
         }

         return true;
      }

      @Override
      public boolean key(int var1) {
         if (var1 == 32) {
            this.f();
            return true;
         } else if (var1 == 257) {
            BooleanControlSupport696.this.c(this.k);
            return true;
         } else {
            return false;
         }
      }
   }
}
