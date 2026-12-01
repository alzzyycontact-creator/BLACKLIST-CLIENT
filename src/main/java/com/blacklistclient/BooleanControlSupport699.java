package com.blacklistclient;

import com.blacklistclient.module.FakeSpawnerModule;
import com.blacklistclient.module.HUDModule;
import com.blacklistclient.module.Module;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public final class BooleanControlSupport699 extends ClientSupport677 {
   static final int w = 8;
   static final int N = 6;
   static final int X = 20;
   static final int S = 14;
   static final int m = 36;
   static final int z = 46;
   static final int v = 20;
   static final int W = 18;
   static final int s = 90;
   static final int F = 122;
   static final int d = 160;
   private static final int h = -401337324;
   private static final int R = -16119286;
   private final class_437 D;
   private final List<BooleanControlSupport699.Type_z> Q = new ArrayList<>();
   private final ClientState615 L = new ClientState615(0.0);
   private final Matrix3x2f t = new Matrix3x2f();
   private ClientData328 P;
   private GuiDrawingSupport545 Y;
   private BooleanControlSupport699.Type_k g;
   private BooleanControlSupport699.Type_k l;
   private BooleanControlSupport699.Type_t c;
   private String M = "";
   private String i = "";
   private int k;
   private int r;
   private long C;
   private BooleanControlSupport699.Type_z b;
   private int a;
   private int u;
   private boolean B;
   private boolean n;
   private boolean o;

   public static class_437 y(class_437 var0) {
      return U().Z ? new BooleanControlSupport699(var0) : new GuiDrawingSupport697(var0);
   }

   public static boolean K(class_437 var0) {
      return var0 instanceof GuiDrawingSupport697 || var0 instanceof BooleanControlSupport699;
   }

   private static JsonConfigurationSupport323 U() {
      return BlackListClient.b().e().F().M;
   }

   public BooleanControlSupport699(class_437 var1) {
      super("BlackList client");
      this.D = var1;
   }

   static int a(int var0, int var1) {
      int var2 = Math.max(1, var1);
      return Math.clamp((var0 - 16 - (var2 - 1) * 6) / var2, 90, 122);
   }

   static int[] E(int var0, int var1, int var2) {
      int var3 = Math.max(1, (var2 - 16 + 6) / (var1 + 6));
      return new int[]{8 + var0 % var3 * (var1 + 6), 36 + var0 / var3 * 160};
   }

   static int[] p(int var0, int var1, int var2, int var3, int var4) {
      return new int[]{Math.clamp(var0, 24 - var2, Math.max(24 - var2, var3 - 24)), Math.clamp(var1, 0, Math.max(0, var4 - 20))};
   }

   protected void method_25426() {
      this.P = this.K();
      this.t.set(this.P.transform());
      this.B = false;
      if (!this.n) {
         this.n = true;
         this.L.w(0.0);
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.R);
      }

      this.L.a(1.0, this.d());
      if (this.Q.isEmpty()) {
         this.I();
      }

      this.y();
      String var1 = this.Y == null ? null : this.Y.h;
      this.Y = new GuiDrawingSupport545("Search modules...", var1x -> {
         this.M = var1x;

         for (BooleanControlSupport699.Type_z var3 : this.Q) {
            var3.X();
            var3.E = 0;
         }
      }, 64);
      this.Y.R = "search";
      this.Y.h = var1 == null ? this.M : var1;
      this.g = new BooleanControlSupport699.Type_k(() -> "Settings", this::N, true);
      this.l = new BooleanControlSupport699.Type_k(() -> "Reset layout", this::i, true);
      this.c = new BooleanControlSupport699.Type_t(this::s$asvoid);
      this.h();
      ClientLog.v("GUI", "Legacy ClickGUI opened, {} panels, workspace {}x{}", this.Q.size(), this.P.width(), this.P.height());
   }

   private ClientData328 K() {
      return ClientData328.from(this.field_22787.method_22683(), BlackListClient.b().e().F().f);
   }

   private int d() {
      return BlackListClient.b().e().F().G;
   }

   private void I() {
      this.Q.clear();

      for (ClientState802 var4 : ClientState802.values()) {
         if (var4 != ClientState802.e) {
            this.Q.add(new BooleanControlSupport699.Type_z(var4));
         }
      }

      this.Q.add(new BooleanControlSupport699.Type_z(ClientState802.e));
   }

   private void y() {
      ArrayList<com.blacklistclient.BooleanControlSupport699.Type_z> var1 = new ArrayList<>(this.Q);
      var1.sort(Comparator.comparingInt(var0 -> var0.N));
      int var2 = this.K().width();
      int var3 = a(var2, var1.size());

      for (int var4 = 0; var4 < var1.size(); var4++) {
         BooleanControlSupport699.Type_z var5 = (BooleanControlSupport699.Type_z)var1.get(var4);
         JsonConfigurationSupport323.y var6 = U().F(var5.d.name());
         int[] var7 = var6 == null ? E(var4, var3, var2) : new int[]{var6.x(), var6.y()};
         var5.l = var7[0];
         var5.F = var7[1];
         var5.G = !(var6 != null && !var6.open());
         var5.X();
      }
   }

   private void i() {
      U().k();
      this.y();
      this.o = true;
      this.L();
      MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
      ClientLog.G("GUI", "Legacy ClickGUI panel layout reset to the default row");
   }

   private void s$asvoid() {
      if (U().Z) {
         U().Z = false;
         this.C = System.nanoTime();
         this.o = true;
         this.L();
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.n);
         ClientLog.G("GUI", "Legacy ClickGUI disabled from the footer switch");
      }
   }

   private void N() {
      this.W();
      this.field_22787.method_1507(GuiDrawingSupport697.Q(this, "Interface"));
   }

   private void L(Module var1) {
      this.W();
      JsonConfigurationSupport442.k = ClientState802.w(var1).name();
      JsonConfigurationSupport442.Z = new JsonConfigurationSupport442.y("Modules", var1.getName(), "", 0, 0);
      this.field_22787.method_1507(new GuiDrawingSupport697(this));
   }

   private void i(BooleanControlSupport699.Type_z var1) {
      try {
         U().A(var1.d.name(), new JsonConfigurationSupport323.y(var1.l, var1.F, var1.G));
      } catch (IllegalArgumentException var3) {
         ClientLog.L("GUI", "Legacy panel {} place not saved: {}", var1.d.name(), var3.getMessage());
      }

      this.o = true;
   }

   private void L() {
      if (this.o) {
         BlackListClient.b().e().g();
         this.o = false;
      }
   }

   public void method_25419() {
      if (!this.B) {
         this.B = true;
         this.W();
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.Y);
         this.field_22787.method_1507(this.D);
      }
   }

   public void method_25432() {
      this.W();
      this.L();
      BlackListClient.b().e().U();
      ClientLog.v("GUI", "Legacy ClickGUI closed; preference and profile saves queued");
   }

   public void method_25393() {
      int var1 = this.C != 0L && System.nanoTime() - this.C < 100000000L ? 1 : 0;
      if (!this.B && var1 == 0 && !U().Z) {
         this.B = true;
         ClientLog.G("GUI", "Legacy ClickGUI turned off; opening the workspace ClickGUI");
         this.field_22787.method_1507(new GuiDrawingSupport697(this.D));
      } else {
         for (BooleanControlSupport699.Type_z var3 : this.Q) {
            for (BooleanControlSupport699.Type_r var5 : var3.h) {
               var5.p();
            }
         }
      }
   }

   private void W() {
      if (this.G != null) {
         this.G.blur();
      }

      this.G = this.y = null;
   }

   private void h() {
      ClientData328 var1 = this.K();
      if (!var1.equals(this.P) && this.b == null && this.y == null) {
         this.P = var1;
      }

      int var2 = a(this.P.width(), this.Q.size());
      this.Y.bounds(this.P.width() / 2 - 95, 8, 190);
      this.Y.w = 20;
      this.g.bounds(this.Y.D + this.Y.d + 6, 8, 58);
      this.g.w = 20;
      this.l.bounds(this.g.D + this.g.d + 4, 8, 72);
      this.l.w = 20;
      this.i = ClientSupport647.S(BlackListClient.b().V());
      this.r = GuiDrawingSupport746.O(this.i, GuiDrawingSupport746.Type_r.M) + GuiDrawingSupport746.O(" = menu", GuiDrawingSupport746.Type_r.M) + 22;
      int var3 = this.c.k();
      this.k = (this.P.width() - this.r - 6 - var3) / 2;
      this.c.bounds(this.k + this.r + 6, this.u(), var3);
      this.c.w = 18;
      this.K.clear();
      this.K.add(this.Y);
      this.K.add(this.g);
      this.K.add(this.l);
      this.K.add(this.c);

      for (BooleanControlSupport699.Type_z var5 : this.Q) {
         int[] var6 = p(var5.l, var5.F, var5.u, this.P.width(), this.P.height());
         if (var5 != this.b) {
            var5.l = var6[0];
            var5.F = var6[1];
         }

         var5.S(var2, this.P.height());
         if (var5.Y()) {
            for (BooleanControlSupport699.Type_r var8 : var5.h) {
               if (var8.Q) {
                  for (GuiDrawingSupport533 var10 : var8.N) {
                     if (var10.I) {
                        this.K.add(var10);
                     }
                  }
               }
            }
         }
      }
   }

   private Vector2f p(double var1, double var3) {
      return new Matrix3x2f(this.t).invert().transformPosition((float)var1, (float)var3, new Vector2f());
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      if (this.field_22787.field_1687 == null) {
         super.method_25420(var1, var2, var3, var4);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      long var5 = ClientSupport277.X();
      this.h();
      JsonConfigurationSupport789 var7 = BlackListClient.b().e().F();
      double var8 = this.L.a(this.B ? 0.0 : 1.0, var7.G);
      this.t.set(this.P.transform()).mul(ClientSupport655.X(var7.K, var8, this.P.width() / 2.0, this.P.height() / 2.0));
      if (var7.K.equals("Slide")) {
         this.t.translate(0.0F, (float)((1.0 - var8) * 8.0));
      }

      Vector2f var10 = this.p(var2, var3);
      var2 = Math.round(var10.x);
      var3 = Math.round(var10.y);
      var1.method_51448().pushMatrix();
      var1.method_51448().mul(this.t);

      try (ClientSupport373 var11 = ClientSupport373.O(var8)) {
         int var12 = U().b;
         this.Y.render(var1, var2, var3);
         this.g.render(var1, var2, var3);
         this.l.render(var1, var2, var3);
         BooleanControlSupport699.Type_z var13 = this.O(var2, var3);
         this.c.render(var1, var13 == null ? var2 : -1, var3);

         for (BooleanControlSupport699.Type_z var15 : this.Q) {
            if (var15.Y()) {
               var15.M(var1, var15 == var13 ? var2 : -1, var3, var12);
            }
         }

         if (this.G instanceof GuiDrawingSupport529 var25 && var25.j()) {
            var25.S(var1, var2, var3);
         }

         String var26 = var13 != null ? var13.v(var2, var3) : (this.c.contains(var2, var3) ? "Turn off to switch back to the workspace ClickGUI" : null);
         this.U(var1, var26, var12);
      } finally {
         var1.method_51448().popMatrix();
      }

      ClientSupport277.w("Legacy ClickGUI", var5);
   }

   private int u() {
      return this.P.height() - 46 + 20;
   }

   private void U(class_332 var1, String var2, int var3) {
      String var4 = var2 != null && !var2.isBlank() ? var2 : "Left click toggles · Right click opens settings · Middle click stars · Drag a title to move it";
      var4 = GuiDrawingSupport746.J(var4, this.P.width() - 40);
      int var5 = GuiDrawingSupport746.r(var4);
      int var6 = this.u();
      GuiDrawingSupport746.G(var1, var4, (this.P.width() - var5) / 2, var6 - 13, ClientData346.PH);
      GuiDrawingSupport746.Type_r var7 = GuiDrawingSupport746.Type_r.M;
      int var8 = this.k;
      int var9 = this.r;
      GuiDrawingSupport414.N(var1, var8 - 1, var6 - 1, var9 + 2, 20.0F, 10.0F, var3 | 0xFF000000);
      GuiDrawingSupport414.N(var1, var8, var6, var9, 18.0F, 9.0F, -268106488);
      GuiDrawingSupport746.N(var1, this.i, var8 + 11, var6 + 5, ClientData515.readableAccent(var3, -16448248), var7);
      GuiDrawingSupport746.N(var1, " = menu", var8 + 11 + GuiDrawingSupport746.O(this.i, var7), var6 + 5, -1, var7);
   }

   private BooleanControlSupport699.Type_z O(double var1, double var3) {
      for (int var5 = this.Q.size() - 1; var5 >= 0; var5--) {
         if (this.Q.get(var5).Y() && this.Q.get(var5).S(var1, var3)) {
            return this.Q.get(var5);
         }
      }

      return null;
   }

   private void I(BooleanControlSupport699.Type_z var1) {
      this.Q.remove(var1);
      this.Q.add(var1);
   }

   @Override
   public boolean method_25402(class_11909 var1, boolean var2) {
      if (this.B) {
         return true;
      }

      Vector2f var3 = this.p(var1.comp_4798(), var1.comp_4799());
      double var4 = var3.x;
      double var6 = var3.y;
      int var8 = ClientSupport644.m(var1);
      this.h();
      if (this.G != null && this.G.captureMouse(var8)) {
         return true;
      }

      if (var8 > 1 && BlackListClient.b().V() == ClientSupport647.K(var8)) {
         this.method_25419();
         return true;
      }

      if (this.G instanceof GuiDrawingSupport529 var9 && var9.p(var4, var6)) {
         if (var9.b(var4, var6, var8)) {
            this.y = var9;
         }

         return true;
      } else {
         BooleanControlSupport699.Type_z var12 = this.O(var4, var6);
         if (var12 != null) {
            this.I(var12);
            return var12.N(var4, var6, var8);
         }

         for (GuiDrawingSupport533 var11 : List.of(this.Y, this.g, this.l, this.c)) {
            if (var11.contains(var4, var6)) {
               this.C(var11);
               var11.click(var4, var6, var8);
               return true;
            }
         }

         this.W();
         return false;
      }
   }

   private void C(GuiDrawingSupport533 var1) {
      if (this.G != null && this.G != var1) {
         this.G.blur();
      }

      this.G = var1;
      var1.M = true;
      var1.q = false;
   }

   @Override
   public boolean method_25403(class_11909 var1, double var2, double var4) {
      if (this.B) {
         return true;
      } else {
         Vector2f var6 = this.p(var1.comp_4798(), var1.comp_4799());
         if (this.b != null) {
            int[] var7 = p(Math.round(var6.x) - this.a, Math.round(var6.y) - this.u, this.b.u, this.P.width(), this.P.height());
            this.b.l = var7[0];
            this.b.F = var7[1];
            return true;
         } else if (this.y != null) {
            this.y.drag(var6.x, var6.y);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean method_25406(class_11909 var1) {
      if (this.b != null) {
         this.i(this.b);
         this.L();
         ClientLog.v("GUI", "Legacy panel {} moved to {}, {}", this.b.d.t, this.b.l, this.b.F);
         this.b = null;
      }

      if (this.y != null) {
         this.y.release();
      }

      this.y = null;
      return true;
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.B) {
         return true;
      } else {
         Vector2f var9 = this.p(var1, var3);
         if (this.G instanceof GuiDrawingSupport529 var10 && var10.p(var9.x, var9.y)) {
            var10.V(var7);
            return true;
         } else {
            BooleanControlSupport699.Type_z var12 = this.O(var9.x, var9.y);
            if (var12 == null) {
               return false;
            }

            var12.E = var12.E - (int)Math.round(var7 * 20.0);
            this.h();
            return true;
         }
      }
   }

   public boolean s$asboolean() {
      return GuiDrawingSupport697.Z(this.G);
   }

   @Override
   public boolean method_25404(class_11908 var1) {
      if (this.B) {
         return true;
      } else {
         return GuiDrawingSupport697.A(ClientSupport644.i(var1), this.G, null, this::method_25419) ? true : super.method_25404(var1);
      }
   }

   @Override
   public boolean method_25400(class_11905 var1) {
      if (this.B) {
         return true;
      } else if (super.method_25400(var1)) {
         return true;
      } else if ((this.G == null || this.G == this.Y) && Character.isLetterOrDigit(var1.comp_4793())) {
         this.C(this.Y);
         return this.Y.character(var1.comp_4793());
      } else {
         return false;
      }
   }

   @Override
   protected void focusChanged(GuiDrawingSupport533 var1) {
      for (BooleanControlSupport699.Type_z var3 : this.Q) {
         for (BooleanControlSupport699.Type_r var5 : var3.h) {
            if (var5.Q && var5.N.contains(var1)) {
               if (var1.g < var3.Z()) {
                  var3.E = var3.E - (var3.Z() - var1.g);
               } else if (var1.g + var1.w > var3.q) {
                  var3.E = var3.E + (var1.g + var1.w - var3.q);
               }

               this.h();
               return;
            }
         }
      }
   }

   private static final class Type_k extends GuiDrawingSupport533 {
      private final Supplier<String> B;
      private final Runnable k;
      private final boolean J;

      Type_k(Supplier<String> var1, Runnable var2, boolean var3) {
         this.B = var1;
         this.k = var2;
         this.J = var3;
         this.w = 14;
      }

      @Override
      public void render(class_332 var1, int var2, int var3) {
         if (this.I) {
            boolean var4 = this.contains(var2, var3);
            int var5 = this.M && this.q ? 1 : 0;
            if (this.J) {
               GuiDrawingSupport414.Z(var1, this.D - 1, this.g - 1, this.d + 2, this.w + 2, -16119286);
               GuiDrawingSupport414.Z(var1, this.D, this.g, this.d, this.w, var4 ? -266330076 : -401337324);
            } else if (var4) {
               GuiDrawingSupport414.Z(var1, this.D, this.g, this.d, this.w, 419430399);
            }

            if (var5 != 0) {
               GuiDrawingSupport414.a(var1, this.D, this.g, this.d, this.w, ClientData346.H);
            }

            String var6 = GuiDrawingSupport746.J(this.B.get(), this.d - 8);
            GuiDrawingSupport746.G(var1, var6, this.D + (this.d - GuiDrawingSupport746.r(var6)) / 2, this.g + (this.w - 8) / 2, !var4 && !this.J ? ClientData346.PH : -1);
         }
      }

      @Override
      public boolean click(double var1, double var3, int var5) {
         if (var5 == 0 && this.contains(var1, var3)) {
            MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
            this.k.run();
            return false;
         } else {
            return false;
         }
      }

      @Override
      public boolean key(int var1) {
         if (var1 != 257 && var1 != 335 && var1 != 32) {
            return false;
         }

         this.k.run();
         return true;
      }
   }

   private final class Type_r {
      final Module X;
      final List<GuiDrawingSupport533> N = new ArrayList<>();
      final Map<GuiDrawingSupport533, BooleanSupplier> c = new IdentityHashMap<>();
      final Set<String> r = new HashSet<>();
      boolean Q;
      int Y;
      String x;

      Type_r(Module var2) {
         this.X = var2;
      }

      boolean f(GuiDrawingSupport533 var1) {
         BooleanSupplier var2 = this.c.get(var1);
         return var2 == null || var2.getAsBoolean();
      }

      int z() {
         int var1 = 5;

         for (GuiDrawingSupport533 var3 : this.N) {
            if (var3.I) {
               var1 += var3.w + 2;
            }
         }

         return var1;
      }

      void A(int var1) {
         switch (var1) {
            case 0:
               this.X.toggle();
               MinecraftClientSupport282.b(this.X.isEnabled() ? MinecraftClientSupport282.d.d : MinecraftClientSupport282.d.n);
               break;
            case 1:
               this.Q = (!this.Q);
               if (this.Q) {
                  this.e();
               } else if (this.N.contains(BooleanControlSupport699.this.G)) {
                  BooleanControlSupport699.this.W();
               }

               MinecraftClientSupport282.b(this.Q ? MinecraftClientSupport282.d.D : MinecraftClientSupport282.d.g);
               break;
            case 2:
               JsonConfigurationSupport789 var2 = BlackListClient.b().e().F();
               var2.p(this.X.getName(), !var2.H(this.X.getName()));
               BlackListClient.b().e().g();

               for (BooleanControlSupport699.Type_z var4 : BooleanControlSupport699.this.Q) {
                  var4.X();
               }

               MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
         }
      }

      void p() {
         if (this.Q && this.X instanceof ChooseASkyEffectAndAdjustItsAppearanceModule var1 && !Objects.equals(this.x, var1.s().getValue())) {
            this.e();
         }
      }

      void e() {
         if (this.N.contains(BooleanControlSupport699.this.G)) {
            BooleanControlSupport699.this.W();
         }

         this.N.clear();
         this.c.clear();
         this.x = this.X instanceof ChooseASkyEffectAndAdjustItsAppearanceModule var1 ? var1.s().getValue() : null;
         List<com.blacklistclient.ClientData369.u> var8 = ClientData369.T(this.X);
         Iterator var9 = var8.iterator();

         while (true) {
            ClientData369.u var3;
            BooleanSupplier var4;
            do {
               if (!var9.hasNext()) {
                  if (!(this.X instanceof ChooseASkyEffectAndAdjustItsAppearanceModule)) {
                     com.blacklistclient.module.ClientSupport589 var10 = new com.blacklistclient.module.ClientSupport589(
                        this.X instanceof HUDModule ? "Toggle HUD" : "Bind",
                        "Press a key or mouse button. For left or right click, click this field again. Escape/Delete clears the binding",
                        this.X.getKeyBind()
                     );
                     var10.a(this.X::setKeyBind);
                     this.G(new GuiDrawingSupport529(var10), null);
                     if (this.X.keybindMode() != null) {
                        this.G(new GuiDrawingSupport529(this.X.keybindMode()), null);
                     }
                  }

                  this.G(new BooleanControlSupport699.Type_k(() -> "Reset settings", () -> {
                     for (com.blacklistclient.module.Setting var2 : this.X.getSettings()) {
                        var2.T();
                     }

                     if (this.X instanceof FakeSpawnerModule var3x) {
                        var3x.P();
                     }

                     this.e();
                     MinecraftClientSupport282.b(MinecraftClientSupport282.d.q);
                  }, false), null);
                  this.G(new BooleanControlSupport699.Type_k(() -> "Open full editor", () -> BooleanControlSupport699.this.L(this.X), false), null);
                  return;
               }

               var3 = (ClientData369.u)var9.next();
               final ClientData369.u group = var3;
               var4 = () -> group.settings().stream().anyMatch(com.blacklistclient.module.Setting::B);
               if (!group.collapsed()) {
                  break;
               }

               String var5 = group.title().toLowerCase(Locale.ROOT);
               BooleanControlSupport699.Type_k var6 = new BooleanControlSupport699.Type_k(() -> (this.r.contains(group.title()) ? "Hide " : "Show ") + var5, () -> {
                  if (!this.r.remove(group.title())) {
                     this.r.add(group.title());
                  }

                  this.e();
               }, false);
               this.G(var6, var4);
            } while (!this.r.contains(var3.title()));

            if (var8.size() > 1) {
               this.G(new BooleanControlSupport699.f(var3.title()), var4);
            }

            for (com.blacklistclient.module.Setting var12 : var3.settings()) {
               if (!(var12 instanceof com.blacklistclient.module.NumericSetting var7 && var7.m())) {
                  GuiDrawingSupport529 var13 = new GuiDrawingSupport529(var12);
                  this.G(var13, var13::L);
               }
            }
         }
      }

      private void G(GuiDrawingSupport533 var1, BooleanSupplier var2) {
         this.N.add(var1);
         if (var2 != null) {
            this.c.put(var1, var2);
         }
      }
   }

   private static final class Type_t extends GuiDrawingSupport533 {
      private static final String e = "Legacy";
      private static final int J = 18;
      private static final int y = 10;
      private final Runnable Y;
      private final ClientState615 H = new ClientState615(1.0);

      Type_t(Runnable var1) {
         this.Y = var1;
         this.w = 18;
      }

      int k() {
         return 11 + GuiDrawingSupport746.O("Legacy", GuiDrawingSupport746.Type_r.M) + 6 + 18 + 8;
      }

      @Override
      public void render(class_332 var1, int var2, int var3) {
         boolean var4 = this.contains(var2, var3);
         double var5 = this.H.a(BooleanControlSupport699.U().Z ? 1.0 : 0.0, 100);
         GuiDrawingSupport414.N(var1, this.D - 1, this.g - 1, this.d + 2, this.w + 2, this.w / 2 + 1, var4 ? -12961216 : -14803422);
         GuiDrawingSupport414.N(var1, this.D, this.g, this.d, this.w, this.w / 2, -268106488);
         if (this.M && this.q) {
            GuiDrawingSupport414.a(var1, this.D, this.g, this.d, this.w, ClientData346.H);
         }

         GuiDrawingSupport746.N(var1, "Legacy", this.D + 11, this.g + 5, var4 ? -1 : ClientData346.PH, GuiDrawingSupport746.Type_r.M);
         int var7 = this.D + this.d - 8 - 18;
         int var8 = this.g + (this.w - 10) / 2;
         int var9 = BooleanControlSupport699.U().b | 0xFF000000;
         GuiDrawingSupport414.N(var1, var7, var8, 18.0F, 10.0F, 5.0F, AwtGeometrySupport329.W(-13420994, var9, var5));
         int var10 = var7 + 5 + (int)Math.round(8.0 * var5);
         GuiDrawingSupport414.Q(var1, var10, var8 + 5, 3, -1);
      }

      @Override
      public boolean click(double var1, double var3, int var5) {
         if (var5 == 0 && this.contains(var1, var3)) {
            this.Y.run();
         }

         return false;
      }

      @Override
      public boolean key(int var1) {
         if (var1 != 257 && var1 != 335 && var1 != 32) {
            return false;
         }

         this.Y.run();
         return true;
      }
   }

   private final class Type_z {
      final ClientState802 d;
      final Map<Module, BooleanControlSupport699.Type_r> W = new IdentityHashMap<>();
      final List<BooleanControlSupport699.Type_r> h = new ArrayList<>();
      final ClientState615 w = new ClientState615(-1.0);
      final ClientState615 j = new ClientState615(0.0);
      final ClientState615 V = new ClientState615(0.0);
      final int N;
      int l;
      int F;
      int u = 90;
      int E;
      int q;
      int I;
      boolean G = true;

      Type_z(ClientState802 var2) {
         this.d = var2;
         this.N = BooleanControlSupport699.this.Q.size();
      }

      void X() {
         this.h.clear();
         List<com.blacklistclient.module.Module> var1 = BlackListClient.b().G().Y();
         JsonConfigurationSupport789 var2 = BlackListClient.b().e().F();

         for (Module var4 : this.d.T(var1, "", var2)) {
            if (BooleanControlSupport699.this.M.isBlank() || ClientData622.H(var4, BooleanControlSupport699.this.M) != Integer.MAX_VALUE) {
               this.h.add(this.W.computeIfAbsent(var4, var1x -> BooleanControlSupport699.this.new Type_r(var1x)));
            }
         }
      }

      boolean Y() {
         return !this.h.isEmpty();
      }

      int Z() {
         return this.F + 20;
      }

      boolean S(double var1, double var3) {
         return GuiDrawingSupport414.X(var1, var3, this.l, this.F, this.u, 20 + (this.G ? this.q - this.Z() : 0));
      }

      void S(int var1, int var2) {
         boolean var3 = this.h.stream().anyMatch(var0 -> var0.Q);
         int var4 = var3 ? Math.max(var1, 160) : var1;
         if (this.w.u() < 0.0) {
            this.w.w(var4);
         }

         this.u = (int)Math.round(this.w.a(var4, 200));
         this.I = 0;

         for (BooleanControlSupport699.Type_r var6 : this.h) {
            for (GuiDrawingSupport533 var8 : var6.N) {
               var8.I = (this.G && var6.Q && var6.f(var8));
            }

            this.I = this.I + 14 + (var6.Q ? var6.z() : 0);
         }

         int var12 = Math.max(14, var2 - 46 - this.Z());
         this.q = this.Z() + (this.G ? Math.min(this.I, var12) : 0);
         this.E = Math.clamp(this.E, 0, Math.max(0, this.I - (this.q - this.Z())));
         int var13 = this.Z() - this.E;

         for (BooleanControlSupport699.Type_r var16 : this.h) {
            var16.Y = var13;
            var13 += 14;
            if (var16.Q) {
               var13 += 2;

               for (GuiDrawingSupport533 var10 : var16.N) {
                  if (var10.I) {
                     var10.bounds(this.l + 4, var13, this.u - 8);
                     if (var10 instanceof GuiDrawingSupport529 var11) {
                        var11.Z(6, BooleanControlSupport699.this.P.height() - 40);
                     }

                     var13 += var10.w + 2;
                  }
               }

               var13 += 3;
            }
         }
      }

      void M(class_332 var1, int var2, int var3, int var4) {
         int var5 = 20 + this.q - this.Z();
         GuiDrawingSupport414.Z(var1, this.l - 1, this.F - 1, this.u + 2, var5 + 2, -16119286);
         GuiDrawingSupport414.Z(var1, this.l, this.F, this.u, var5, -401337324);
         String var6 = GuiDrawingSupport746.H(this.d.t, (int)((this.u - 10) / 1.2F), GuiDrawingSupport746.Type_r.V);
         var1.method_51448().pushMatrix();

         try {
            var1.method_51448().translate(this.l + this.u / 2.0F, this.F + 5);
            var1.method_51448().scale(1.2F, 1.2F);
            GuiDrawingSupport746.N(var1, var6, -GuiDrawingSupport746.O(var6, GuiDrawingSupport746.Type_r.V) / 2, 0, -1, GuiDrawingSupport746.Type_r.V);
         } finally {
            var1.method_51448().popMatrix();
         }

         if (this.G) {
            int var7 = var3 >= this.Z() && var3 < this.q ? 1 : 0;
            BooleanControlSupport699.Type_r var8 = null;
            if (var7 != 0) {
               for (BooleanControlSupport699.Type_r var10 : this.h) {
                  if (GuiDrawingSupport414.X(var2, var3, this.l, var10.Y, this.u, 14)) {
                     var8 = var10;
                     break;
                  }
               }
            }

            int var29 = this.Z() - this.E;
            if (var8 != null) {
               if (this.V.u() < 0.05) {
                  this.j.w(var8.Y - var29);
               }

               this.j.a(var8.Y - var29, 160);
            }

            double var30 = this.V.a(var8 == null ? 0.0 : 1.0, 160);
            var1.method_44379(this.l, this.Z(), this.l + this.u, this.q);

            try {
               JsonConfigurationSupport789 var12 = BlackListClient.b().e().F();

               for (BooleanControlSupport699.Type_r var14 : this.h) {
                  int var15 = var14.Y + 14 + (var14.Q ? var14.z() : 0);
                  if (var15 >= this.Z() && var14.Y <= this.q && var14.X.isEnabled()) {
                     GuiDrawingSupport414.Z(var1, this.l, var14.Y, this.u, 14, var4 | 0xFF000000);
                  }
               }

               if (var30 > 0.01) {
                  GuiDrawingSupport414.Z(var1, this.l, var29 + (int)Math.round(this.j.u()), this.u, 14, AwtGeometrySupport329.R(419430399, var30));
               }

               for (BooleanControlSupport699.Type_r var34 : this.h) {
                  int var36 = var34.Y + 14 + (var34.Q ? var34.z() : 0);
                  if (var36 >= this.Z() && var34.Y <= this.q) {
                     boolean var16 = var34.X.isEnabled();
                     int var17 = var16 ? ClientData515.controlInk(var4 | 0xFF000000) : -1;
                     String var18 = GuiDrawingSupport746.J(var34.X.getDisplayName(), this.u - 14);
                     GuiDrawingSupport746.G(var1, var18, this.l + (this.u - GuiDrawingSupport746.r(var18)) / 2, var34.Y + 3, var17);
                     if (var12.H(var34.X.getName()) && this.d != ClientState802.e) {
                        GuiDrawingSupport414.Z(var1, this.l + 3, var34.Y + 5, 3, 3, var16 ? var17 : AwtGeometrySupport329.D(var4, 0.9));
                     }

                     if (var34.Q) {
                        int var19 = var34.z();
                        GuiDrawingSupport414.Z(var1, this.l, var34.Y + 14, this.u, var19, 1342177280);
                        GuiDrawingSupport414.Z(var1, this.l, var34.Y + 14, 1, var19, var4 | 0xFF000000);

                        for (GuiDrawingSupport533 var21 : var34.N) {
                           if (var21.I) {
                              var21.render(var1, var7 != 0 ? var2 : -1, var3);
                           }
                        }
                     }
                  }
               }
            } finally {
               var1.method_44380();
            }

            int var31 = this.q - this.Z();
            if (this.I > var31 && var31 > 0) {
               int var33 = Math.max(12, var31 * var31 / this.I);
               int var35 = var31 - var33;
               int var37 = this.Z() + (int)Math.round(var35 * ((double)this.E / (this.I - var31)));
               GuiDrawingSupport414.Z(var1, this.l + this.u - 2, var37, 2, var33, AwtGeometrySupport329.D(var4, 0.8));
            }
         }
      }

      String v(int var1, int var2) {
         if (var2 < this.Z()) {
            return "Drag to move · Right click folds " + this.d.t;
         }

         for (BooleanControlSupport699.Type_r var4 : this.h) {
            if (GuiDrawingSupport414.X(var1, var2, this.l, var4.Y, this.u, 14)) {
               String var8 = var4.X.getDescription();
               return var8.isBlank() ? var4.X.getDisplayName() : var8;
            }

            if (var4.Q) {
               for (GuiDrawingSupport533 var7 : var4.N) {
                  if (var7.I && var7.contains(var1, var2)) {
                     return var7 instanceof GuiDrawingSupport529 var5 ? var5.J() : "";
                  }
               }
            }
         }

         return "";
      }

      boolean N(double var1, double var3, int var5) {
         if (var3 < this.Z()) {
            if (var5 == 0) {
               BooleanControlSupport699.this.W();
               BooleanControlSupport699.this.b = this;
               BooleanControlSupport699.this.a = (int)Math.round(var1) - this.l;
               BooleanControlSupport699.this.u = (int)Math.round(var3) - this.F;
            } else if (var5 == 1) {
               this.G = (!this.G);
               BooleanControlSupport699.this.i(this);
               BooleanControlSupport699.this.L();
               MinecraftClientSupport282.b(this.G ? MinecraftClientSupport282.d.D : MinecraftClientSupport282.d.g);
            }

            return true;
         } else if (this.G && !(var3 >= this.q)) {
            for (BooleanControlSupport699.Type_r var7 : this.h) {
               if (GuiDrawingSupport414.X(var1, var3, this.l, var7.Y, this.u, 14)) {
                  var7.A(var5);
                  return true;
               }

               if (var7.Q) {
                  for (GuiDrawingSupport533 var9 : var7.N) {
                     if (var9.I && var9.contains(var1, var3)) {
                        BooleanControlSupport699.this.C(var9);
                        if (var9.click(var1, var3, var5)) {
                           BooleanControlSupport699.this.y = var9;
                        }

                        return true;
                     }
                  }
               }
            }

            BooleanControlSupport699.this.W();
            return true;
         } else {
            return true;
         }
      }
   }

   private static final class f extends GuiDrawingSupport533 {
      private final String S;

      f(String var1) {
         this.S = var1;
         this.w = 12;
      }

      @Override
      public boolean contains(double var1, double var3) {
         return false;
      }

      @Override
      public void render(class_332 var1, int var2, int var3) {
         if (this.I) {
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.S.toUpperCase(Locale.ROOT), this.d - 4, GuiDrawingSupport746.c.H), this.D + 2, this.g + 2, ClientData346.t, GuiDrawingSupport746.c.H);
         }
      }
   }
}
