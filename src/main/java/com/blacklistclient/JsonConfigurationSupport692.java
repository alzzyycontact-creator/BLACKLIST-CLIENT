package com.blacklistclient;

import com.google.gson.JsonObject;
import com.blacklistclient.module.Module;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class JsonConfigurationSupport692 extends GuiDrawingSupport682 {
   final HttpTransportSupport492 Jd = HttpTransportSupport492.n;
   final JsonConfigurationSupport624 L = BlackListClient.b().e();
   final JsonConfigurationSupport652 c = new JsonConfigurationSupport652(this);
   private final JsonConfigurationSupport666 u = new JsonConfigurationSupport666(this);
   String JK = "";
   String Jr = "";
   String U = "";
   boolean JP;
   boolean JT;
   private boolean JE;
   private boolean M;
   private String E = "";
   private String J = "";
   private Runnable t;
   private Runnable Y;
   private String Jp = "";
   private String k = "Confirm";
   private String Jb = "";
   private String q = "Cancel";
   private boolean Q;
   private final List<GuiDrawingSupport549> J2 = new ArrayList<>();
   private final List<GuiDrawingSupport549> Jx = new ArrayList<>();
   private final Map<GuiDrawingSupport549, List<GuiDrawingSupport549>> JB = new LinkedHashMap<>();
   private GuiDrawingSupport545 JC;
   private GuiDrawingSupport545 d;
   private GuiDrawingSupport545 J_;
   private int Ja;
   private int g;
   private int Jg = 62;
   private final ClientState615 V = new ClientState615(0.0);
   private final BooleanControlSupport656<JsonObject> o = new BooleanControlSupport656<>(var1x -> this.Z().execute(var1x), this::b);

   JsonConfigurationSupport692(GuiDrawingSupport697 var1) {
      super("Configs");
      this.X = var1;
   }

   private boolean b() {
      return this.Z().field_1755 == this.X && this.X.b(this);
   }

   List<Module> P() {
      return BlackListClient.b().G().M();
   }

   class_310 Z() {
      return this.X.c$asclass_310();
   }

   void z(GuiDrawingSupport533 var1) {
      this.K.add(var1);
   }

   @Override
   protected void text(String var1) {
      super.text(var1);
   }

   GuiDrawingSupport549 J(String var1, Runnable var2) {
      return this.s(var1, () -> {
         if (!this.JP) {
            this.E(var2);
         }
      });
   }

   @Override
   protected GuiDrawingSupport549 option(String var1, String var2, Runnable var3) {
      return super.option(var1, var2, () -> {
         if (!this.JP) {
            this.E(var3);
         }
      });
   }

   GuiDrawingSupport549 f(String var1, Runnable var2) {
      return this.k(var1, () -> {
         if (!this.JP) {
            this.E(var2);
         }
      });
   }

   void m(String var1, String var2) {
      this.h = var1;
      this.B = var2;
   }

   GuiDrawingSupport545 w(String var1, String var2, int var3, Consumer<String> var4) {
      GuiDrawingSupport545 var5 = new GuiDrawingSupport545(var1, var4, var3);
      var5.h = var2;
      this.u(var5);
      return var5;
   }

   void I(String var1, String var2, boolean var3, Runnable var4) {
      GuiDrawingSupport549 var5 = new GuiDrawingSupport549(var1, () -> {
         if (!this.JP) {
            this.Jr = "";
            this.W();
            this.E(var4);
         }
      });
      var5.S = true;
      var5.E = true;
      var5.T = var2;
      var5.o = var2.equals("Active");
      this.J2.add(var5);
      this.K.add(var5);
   }

   void y(String var1, Runnable var2) {
      if (!this.J2.isEmpty()) {
         GuiDrawingSupport549 var3 = this.J2.getLast();
         GuiDrawingSupport549 var4 = new GuiDrawingSupport549(var1, () -> {
            if (!this.JP) {
               this.E(var2);
            }
         });
         var4.v = !(!var1.equals("Load") && !var1.equals("Update"));
         var4.L = var1.equals("Delete");
         var4.x = true;
         this.JB.computeIfAbsent(var3, var0 -> new ArrayList<>()).add(var4);
         this.K.add(var4);
      }
   }

   private void z(String var1, Runnable var2) {
      GuiDrawingSupport549 var3 = new GuiDrawingSupport549(var1, () -> {
         if (!this.JP) {
            this.E(var2);
         }
      });
      var3.S = true;
      this.Jx.add(var3);
      this.K.add(var3);
   }

   private void E(Runnable var1) {
      try {
         var1.run();
      } catch (IllegalArgumentException var3) {
         this.JK = var3.getMessage();
         ClientLog.L("Config", "Config action rejected: {}", this.JK);
         this.build();
      } catch (RuntimeException var4) {
         this.JK = "The operation could not be completed. Try again.";
         ClientLog.u("Config", "Config action failed", var4);
         this.build();
      }
   }

   @Override
   protected void build() {
      this.o();
      this.J2.clear();
      this.Jx.clear();
      this.JB.clear();
      this.d = this.J_ = null;
      this.e = !(!this.JE && !this.JT && this.c.g == null && this.t == null && this.E.isEmpty() && !this.a());
      this.S("My Configs", !this.M, () -> this.b("My Configs"));
      this.S("Discover", this.M, () -> this.b("Discover"));
      this.JC = new GuiDrawingSupport545(this.M ? "Search this page of configs..." : "Search configs...", var1x -> {
         if (this.M) {
            this.u.X = var1x;
            this.u.g = System.currentTimeMillis() + 180L;
         } else {
            this.U = var1x;
            this.M$asvoid();
         }
      }, 80);
      this.JC.h = this.M ? this.u.X : this.U;
      this.K.add(this.JC);
      if (!this.M) {
         this.z("Save as new config", () -> this.V("New", ""));
         this.z("Import config", () -> {
            this.JT = true;
            this.f = 0;
            this.build();
            if (this.J_ != null) {
               this.p(this.J_);
            }
         });
         if (this.r != null && !this.r.columns()) {
            this.z("More", () -> {
               this.JE = true;
               this.f = 0;
               this.build();
            });
         } else {
            this.z("Refresh shared", () -> this.c.c(false));
            if (this.Jd.C()) {
               this.z(this.c.y ? "Regular storage" : "Experimental storage", this::S);
            }
         }

         if (!this.Jr.isEmpty()) {
            this.z("Copy share code", () -> {
               this.Z().field_1774.method_1455(this.Jr);
               this.JK = "Share code copied to clipboard.";
            });
         }
      } else {
         this.z("Refresh", this.u::k);
         this.z("Previous", () -> {
            if (this.u.d > 0) {
               this.u.d = Math.max(0, this.u.d - 30);
               this.u.k();
            }
         });
         this.z("Next", () -> {
            if (this.u.d + 30 < this.u.T) {
               this.u.d += 30;
               this.u.k();
            }
         });
         this.Jx.get(1).N = (this.u.d > 0);
         this.Jx.get(2).N = (this.u.d + 30 < this.u.T);
      }

      if (this.M) {
         this.u.C();
      } else {
         this.c.t$asvoid();
      }

      if (this.JE) {
         this.m("Shared configs", "");
         this.option("Refresh shared", "Add your uploaded configs to this list", () -> {
            this.JE = false;
            this.c.c(false);
         });
         if (this.Jd.C()) {
            this.option(
               this.c.y ? "Regular storage" : "Experimental storage",
               this.c.y ? "Show your regular shared configs" : "Show configs in experimental storage",
               () -> {
                  this.JE = false;
                  this.S();
               }
            );
         }
      } else if (this.t != null) {
         int var1 = this.Jp.indexOf(10);
         this.m(var1 < 0 ? this.Jp : this.Jp.substring(0, var1), "");
         if (var1 >= 0) {
            this.text(this.Jp.substring(var1 + 1));
         }

         this.f(this.q, () -> {
            this.t = this.Y = null;
            this.build();
         });
         if (this.Y != null) {
            this.f(this.Jb, () -> this.I(this.Y));
         }

         GuiDrawingSupport549 var2 = this.f(this.k, () -> this.I(this.t));
         var2.v = true;
         var2.L = this.Q;
      } else if (this.c.g != null) {
         this.c.Q();
      } else if (this.JT) {
         this.m("Import config", "Paste a share code. Nothing loads until you confirm.");
         this.J_ = this.c.J();
         this.f("Cancel", () -> {
            this.JT = false;
            this.build();
         });
         this.f("Fetch preview", () -> this.c.u(JsonConfigurationSupport680.c(this.c.n))).v = true;
      } else if (!this.E.isEmpty()) {
         switch (this.E) {
            case "New":
               this.m("Save as new config", "Saves your current settings. Nothing is loaded.");
               break;
            case "Duplicate":
               this.m("Duplicate “" + this.c.q + "”", "Name the copy.");
               break;
            default:
               this.m(this.E + " “" + this.c.q + "”", "");
         }

         this.d = this.w("Config name", this.J, 32, var1x -> this.J = var1x);
         this.f("Cancel", () -> {
            this.E = "";
            this.build();
         });
         this.f(this.E.equals("Rename") ? "Rename" : "Save", this::V).v = true;
      } else if (this.M) {
         this.u.p();
      } else {
         this.c.Y();
      }

      this.v = this.M ? "Discover" : "My Configs";

      for (GuiDrawingSupport533 var6 : this.K) {
         if (!(var6 instanceof BooleanControlSupport525)) {
            var6.N = (var6.N & !this.JP);
         }
      }

      if (this.r != null) {
         this.layout();
      }
   }

   private void S() {
      this.c.y = (!this.c.y);
      this.c.C();
      this.c.w = List.of();
      this.c.c(false);
   }

   void F() {
      this.M$asvoid();
   }

   private void M$asvoid() {
      int var1 = this.JC != null && this.JC.M ? 1 : 0;
      this.Ja = 0;
      this.build();
      if (var1 != 0) {
         this.p(this.JC);
      }
   }

   void V(String var1, String var2) {
      this.E = var1;
      this.J = var2;
      this.f = 0;
      this.build();
      if (this.d != null) {
         this.p(this.d);
      }
   }

   private void V() {
      this.X.D();
      String var1 = com.blacklistclient.JsonConfigurationSupport420.Y(this.J);

      try {
         if (this.E.equals("Rename")) {
            this.L.v(this.c.q, var1);
         } else if (this.E.equals("Duplicate")) {
            this.L.b(this.c.q, var1);
         } else {
            this.L.f(var1, false);
         }

         this.c.q = var1;
         this.E = "";
         this.JK = "Saved " + var1;
         this.build();
      } catch (IOException var3) {
         this.JK = var3.getMessage();
         ClientLog.L("Config", "Config {} failed: {}", this.E, var3.toString());
         this.build();
      }
   }

   void b(String var1) {
      if (!this.JP) {
         this.W();
         this.M = var1.equals("Discover");
         this.c.g = null;
         this.JT = false;
         this.JE = false;
         this.E = "";
         this.t = null;
         this.u.I();
         this.f = this.Ja = 0;
         this.Jr = "";
         this.JK = "";
         ClientLog.G("GUI", "Configs switched to {}", this.M ? "Discover" : "My Configs");
         if (this.M && !this.u.f) {
            this.u.k();
         } else {
            this.build();
         }
      }
   }

   boolean f() {
      return this.M && !this.e;
   }

   void s(String var1, String var2, Runnable var3) {
      this.V(var1, var2, var3, "", null);
   }

   void W(String var1, String var2, Runnable var3) {
      this.V(var1, var2, var3, "", null);
      this.Q = true;
      this.build();
   }

   void V(String var1, String var2, Runnable var3, String var4, Runnable var5) {
      this.Jp = var1;
      this.k = var2;
      this.t = var3;
      this.Q = false;
      this.q = "Cancel";
      this.Jb = var4;
      this.Y = var5;
      this.f = 0;
      this.build();
   }

   void U(String var1, String var2, Runnable var3, String var4) {
      this.V(var1, var2, var3, "", null);
      this.q = var4;
      this.build();
   }

   private void I(Runnable var1) {
      this.t = this.Y = null;
      this.JT = false;
      var1.run();
   }

   void y(String var1, CompletableFuture<JsonObject> var2, Consumer<JsonObject> var3) {
      if (this.JP) {
         var2.cancel(true);
      } else {
         this.JP = true;
         this.JK = var1;
         this.build();
         com.blacklistclient.JsonConfigurationSupport347.h("API", com.blacklistclient.JsonConfigurationSupport347.q.M);
         this.o.P(var2, (var3x, var4) -> {
            this.JP = false;
            if (var4 != null) {
               com.blacklistclient.JsonConfigurationSupport347.h("API", com.blacklistclient.JsonConfigurationSupport347.q.t);
               this.JK = this.Jd.v(var4);
               ClientLog.L("API", "Config request failed: {}", this.JK);
               ClientSupport719 var5 = HttpTransportSupport492.E(var4);
               if (var5.X().equals("REVISION_CONFLICT") && !var1.equals("Loading cloud items...")) {
                  this.c.c(true);
                  return;
               }

               if (var5.M() == 403 && this.c.y) {
                  this.c.P();
               }

               if (var5.M() == 401 || var5.M() == 503 || var5.X().equals("NETWORK")) {
                  this.Jd.s();
               }
            } else {
               try {
                  var3.accept(var3x);
                  com.blacklistclient.JsonConfigurationSupport347.h("API", com.blacklistclient.JsonConfigurationSupport347.q.f);
               } catch (RuntimeException var6) {
                  this.JK = "Invalid server response. Nothing was loaded locally.";
                  ClientLog.L("API", "Invalid config response: {}", var6.toString());
               }
            }

            this.build();
         });
      }
   }

   @Override
   protected boolean showTitle() {
      return false;
   }

   @Override
   protected boolean contentShown() {
      return this.e;
   }

   @Override
   protected int bodyTop() {
      return this.r.bodyTop() + this.Jg;
   }

   private int M$asint() {
      return this.r.right();
   }

   private boolean a() {
      return this.M ? this.u.U != null : this.c.M != null || this.c.q != null;
   }

   @Override
   protected void layout() {
      int var1 = this.r.contentX();
      int var2 = this.r.right() - var1;
      int var3 = Math.min(68, Math.max(1, var2 - 60));
      int var4 = Math.min(180, Math.max(1, var2 - var3));
      this.JC.bounds(var1 + var3, this.r.bodyTop(), var4);
      this.JC.w = 20;
      ClientData556.Type_r var5 = ClientData556.x(var2, this.Jx.stream().map(var0 -> GuiDrawingSupport746.C(var0.O, GuiDrawingSupport746.c.M) + 12).toList());
      this.Jg = 27 + var5.height() + 8;

      for (int var6 = 0; var6 < this.Jx.size(); var6++) {
         GuiDrawingSupport549 var7 = this.Jx.get(var6);
         ClientData556.v var8 = var5.cells().get(var6);
         var7.x = true;
         var7.bounds(var1 + var8.x(), this.r.bodyTop() + 27 + var8.y(), var8.width());
         var7.w = 24;
      }

      super.layout();
      ClientData310 var12 = ClientData310.calculate(var2, this.J2.size());
      int var13 = Math.max(1, this.r.bottom() - this.bodyTop());
      this.g = var12.height();
      this.Ja = Math.clamp(this.Ja, 0, Math.max(0, this.g - var13));
      int var14 = (int)Math.round(this.V.a(this.Ja, 150));

      for (int var9 = 0; var9 < this.J2.size(); var9++) {
         GuiDrawingSupport549 var10 = this.J2.get(var9);
         var10.bounds(var1 + var12.x(var9), this.bodyTop() + var12.y(var9) - var14, var12.cardWidth());
         var10.w = 48;
         List<com.blacklistclient.GuiDrawingSupport549> var11 = this.JB.getOrDefault(var10, List.of());
         X(var10, var11);
      }
   }

   static void X(GuiDrawingSupport549 var0, List<GuiDrawingSupport549> var1) {
      int var2 = var1.stream().mapToInt(var0x -> var0x.L ? 36 : 46).sum();
      int var3 = Math.max(0, var1.size() - 1) * 4;
      int var4 = var0.d - GuiDrawingSupport549.p(var0.d) - 6 - var3;
      double var5 = Math.min(1.0, (double)Math.max(1, var4) / Math.max(1, var2));
      int var7 = var1.stream().mapToInt(var2x -> Math.max(1, (int)((var2x.L ? 36 : 46) * var5))).sum() + var3;
      int var8 = var0.D + var0.d - 6 - var7;

      for (GuiDrawingSupport549 var10 : var1) {
         int var11 = Math.max(1, (int)((var10.L ? 36 : 46) * var5));
         var10.bounds(var8, var0.g + 31, var11);
         var10.w = 14;
         var10.I = var0.I;
         var8 += var11 + 4;
      }
   }

   @Override
   protected void renderExtra(class_332 var1, int var2, int var3) {
      GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X("Configs", Math.max(1, this.JC.D - this.r.contentX() - 6), GuiDrawingSupport746.c.v), this.r.contentX(), this.r.bodyTop() + 3, ClientData346.H, GuiDrawingSupport746.c.v);
      this.JC.render(var1, var2, var3);

      for (GuiDrawingSupport549 var5 : this.Jx) {
         var5.render(var1, var2, var3);
      }

      var1.method_44379(this.r.contentX(), this.bodyTop(), this.M$asint(), this.r.bottom());

      try {
         int var12 = var3 >= this.bodyTop() && var3 < this.r.bottom() ? var2 : -1;

         for (GuiDrawingSupport549 var6 : this.J2) {
            if (var6.g + var6.w > this.bodyTop() && var6.g < this.r.bottom()) {
               var6.render(var1, var12, var3);

               for (GuiDrawingSupport549 var8 : this.JB.getOrDefault(var6, List.of())) {
                  var8.render(var1, var12, var3);
               }
            }
         }
      } finally {
         var1.method_44380();
      }

      com.blacklistclient.GuiDrawingSupport601.t(var1, this.M$asint() - 3, this.bodyTop(), Math.max(1, this.r.bottom() - this.bodyTop()), this.g, (int)Math.round(this.V.u()));
      if (this.J2.isEmpty()) {
         GuiDrawingSupport746.G(var1, this.JP ? "Loading..." : "No configs found", this.r.contentX() + 8, this.bodyTop() + 8, ClientData346.PH);
      }
   }

   @Override
   protected boolean accepts(GuiDrawingSupport533 var1, double var2, double var4) {
      if (this.J2.contains(var1) && this.JB.getOrDefault(var1, List.of()).stream().anyMatch(var4x -> var4x.contains(var2, var4))) {
         return false;
      } else {
         return !this.J2.contains(var1) && !this.JB.values().stream().anyMatch(var1x -> var1x.contains(var1))
            ? super.accepts(var1, var2, var4)
            : !this.e && var1.contains(var2, var4) && var4 >= this.bodyTop() && var4 < this.r.bottom() && var2 < this.M$asint();
      }
   }

   @Override
   protected void focusChanged(GuiDrawingSupport533 var1) {
      if (!this.J2.contains(var1) && !this.JB.values().stream().anyMatch(var1x -> var1x.contains(var1))) {
         super.focusChanged(var1);
      } else {
         if (var1.g < this.bodyTop()) {
            this.Ja = this.Ja - (this.bodyTop() - var1.g);
         } else if (var1.g + var1.w > this.r.bottom()) {
            this.Ja = this.Ja + (var1.g + var1.w - this.r.bottom());
         }

         this.V.w(this.Ja);
         this.layout();
      }
   }

   @Override
   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (!this.N()
         && (this.r.columns() || !this.a())
         && var1 >= this.r.contentX()
         && var1 < this.M$asint()
         && var3 >= this.bodyTop()
         && var3 < this.r.bottom()) {
         this.Ja -= (int)(var7 * 27.0);
         this.layout();
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   @Override
   protected void dismissDialog() {
      if (this.e && !this.JP) {
         if (this.a() && !this.JE && this.t == null && this.c.g == null && !this.JT && this.E.isEmpty()) {
            this.c.M = null;
            this.c.q = null;
            this.u.I();
         } else if (this.JE) {
            this.JE = false;
         } else if (this.t != null) {
            this.t = this.Y = null;
         } else if (this.c.g != null) {
            this.c.g = null;
         } else {
            this.JT = false;
            this.E = "";
         }

         this.build();
      }
   }

   @Override
   public boolean method_25404(class_11908 var1) {
      if (ClientSupport644.i(var1) == 256 && this.e && !this.JP) {
         this.dismissDialog();
         return true;
      } else {
         return super.method_25404(var1);
      }
   }

   public void method_25393() {
      this.u.e();
   }

   @Override
   void suspend() {
      this.JP = false;
      this.o.K();
      super.suspend();
   }
}
