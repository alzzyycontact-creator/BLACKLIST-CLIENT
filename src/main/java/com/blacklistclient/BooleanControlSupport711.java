package com.blacklistclient;

import com.blacklistclient.update.UpdateConsentKeys;
import com.blacklistclient.update.UpdateRuntime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_3675;

final class BooleanControlSupport711 extends GuiDrawingSupport682 {
   private String u = "Interface";
   private boolean o;
   private final Map<GuiDrawingSupport533, BooleanSupplier> U = new IdentityHashMap<>();
   private GuiDrawingSupport549 V;
   private GuiDrawingSupport549 J;
   private GuiDrawingSupport549 Y;
   private final UpdateConsentKeys Q = new UpdateConsentKeys();
   private final List<BooleanControlSupport711.Type_u> q = new ArrayList<>();
   private final ClientState615 c = new ClientState615(0.0);
   private com.blacklistclient.GuiDrawingSupport518.Type_l k;
   private final Map<GuiDrawingSupport549, com.blacklistclient.GuiDrawingSupport518.Type_l> L = new LinkedHashMap<>();
   private com.blacklistclient.module.NumericSetting M;
   private com.blacklistclient.module.NumericSetting g;
   private com.blacklistclient.module.NumericSetting d;
   private com.blacklistclient.module.BooleanSetting t;
   private com.blacklistclient.module.ChoiceSetting E;

   void A(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      this.k = var1;
   }

   BooleanControlSupport711() {
      super("Interface");
   }

   boolean V() {
      return this.u.equals("HUD");
   }

   void C(String var1) {
      this.u = var1;
   }

   @Override
   protected void build() {
      this.o();
      this.q.clear();
      this.L.clear();
      this.U.clear();
      this.M = this.g = this.d = null;
      this.t = null;
      this.E = null;
      this.V = this.J = this.Y = null;
      this.v = this.u.equals("Interface") ? "GUI Settings" : this.u;

      for (String var4 : new String[]{"Interface", "HUD", "Account", "Updates"}) {
         this.S(var4.equals("Interface") ? "GUI Settings" : var4, this.u.equals(var4), () -> {
            if (!this.u.equals(var4)) {
               this.u = var4;
               this.f = 0;
               this.W();
               ClientLog.G("GUI", "Settings switched to {}", var4);
               this.build();
            }
         });
      }

      switch (this.u) {
         case "Interface":
            this.m();
            break;
         case "HUD":
            this.v();
            break;
         case "Account":
            this.P();
            break;
         case "Updates":
            this.J();
            break;
         default:
            throw new IllegalStateException("Unknown settings section");
      }
   }

   private void P() {
      this.d("Minecraft", () -> this.X.c$asclass_310().method_1548().method_1676());
      this.d("BlackList account", () -> "".isBlank() ? "Signed in" : "");
      this.u(new BooleanControlSupport525("Discord"));
      JsonConfigurationSupport624 var1 = BlackListClient.b().e();
      com.blacklistclient.module.BooleanSetting var2 = new com.blacklistclient.module.BooleanSetting(
         "Discord activity", "Show BlackList Client, your version and server on Discord. Needs the Discord desktop app", var1.F().G4
      );
      var2.a(var2x -> {
         if (!var1.M(var2x)) {
            var2.setValue(var1.F().G4);
         }
      });
      this.u(new GuiDrawingSupport529(var2));
   }

   private void J() {
      this.Q.begin(this::Y);
      this.d("Version", () -> ResourceLoadingSupport654.v);
      this.d("New version", UpdateRuntime::offeredVersion);
      this.U.put(this.F.getLast(), () -> !UpdateRuntime.offeredVersion().isEmpty());
      this.d("Status", UpdateRuntime::status);
      JsonConfigurationSupport789 var1 = BlackListClient.b().e().F();
      com.blacklistclient.module.BooleanSetting var2 = new com.blacklistclient.module.BooleanSetting("Automatic checks", "Check for a new version after startup", var1.N);
      var2.a(var2x -> {
         if (!UpdateRuntime.automatic(var2x)) {
            var2.setValue(var1.N);
         }
      });
      this.u(new GuiDrawingSupport529(var2));
      Object var3 = new Object();
      this.V = this.E(var3, UpdateRuntime::primary);
      this.J = this.E(var3, UpdateRuntime::secondary);
      this.Y = this.E(var3, UpdateRuntime::skip);
      this.Y.O = "Skip this release";
      this.U.put(this.Y, UpdateRuntime::skippable);
      this.C();
      this.o(UpdateRuntime::statusDetail);
      this.U.put(this.F.getLast(), () -> !UpdateRuntime.statusDetail().isEmpty());
      this.u(new BooleanControlSupport525("What's new", () -> !UpdateRuntime.releaseNotes().isEmpty()));
      this.o(UpdateRuntime::releaseNotes);
      this.U.put(this.F.getLast(), () -> !UpdateRuntime.releaseNotes().isEmpty());
   }

   private GuiDrawingSupport549 E(Object var1, Runnable var2) {
      GuiDrawingSupport549 var3 = new GuiDrawingSupport549("", var2);
      var3.x = true;
      var3.U = var1;
      var3.w = 24;
      this.u(var3);
      return var3;
   }

   private void C() {
      if (this.V != null) {
         this.V.O = UpdateRuntime.primaryLabel();
         this.V.N = UpdateRuntime.primaryEnabled();
         this.J.O = UpdateRuntime.secondaryLabel();
         this.J.N = UpdateRuntime.secondaryEnabled();
      }
   }

   private boolean Y(int var1) {
      return class_3675.method_15987(this.X.c$asclass_310().method_22683(), var1);
   }

   @Override
   protected boolean componentShown(GuiDrawingSupport533 var1) {
      BooleanSupplier var2 = this.U.get(var1);
      return (var2 == null || var2.getAsBoolean()) && super.componentShown(var1);
   }

   private void r(Runnable var1) {
      var1.run();
      BlackListClient.b().e().g();
   }

   private void T(String var1, String var2, GuiDrawingSupport533... var3) {
      GuiDrawingSupport530 var4 = new GuiDrawingSupport530(var1, var2);
      this.u(var4);

      for (GuiDrawingSupport533 var8 : var3) {
         this.u(var8);
      }

      this.q.add(new BooleanControlSupport711.Type_u(var4, List.of(var3)));
   }

   private void m() {
      JsonConfigurationSupport789 var1 = BlackListClient.b().e().F();
      this.T("Main color", "Choose the main GUI theme.", new BooleanControlSupport537(() -> var1.Gr, var2x -> this.r(() -> var1.Gr = var2x)));
      com.blacklistclient.module.ClientSupport572 var2 = new com.blacklistclient.module.ClientSupport572("Primary", "Primary theme color", ClientData346.a);
      var2.a(var0 -> ClientData346.a = var0);
      com.blacklistclient.module.ClientSupport572 var3 = new com.blacklistclient.module.ClientSupport572("Secondary", "Secondary theme color", ClientData346.f);
      var3.a(var0 -> ClientData346.f = var0);
      GuiDrawingSupport549 var4 = new GuiDrawingSupport549("Reset palette", () -> {
         ClientData346.a = -1381654;
         ClientData346.f = -6250336;
         this.build();
      });
      var4.r = true;
      com.blacklistclient.module.BooleanSetting var5 = new com.blacklistclient.module.BooleanSetting("Animation gradient", "Animate the GUI accent between primary and secondary", var1.O);
      var5.a(var2x -> this.r(() -> var1.O = var2x));
      this.T("Accent color", "Accent colors of the GUI.", new PaletteColorWidget(var1x -> {
         ClientData346.a = var1x;
         var2.setValue(var1x);
      }), new GuiDrawingSupport529(var2), new GuiDrawingSupport529(var3), new GuiDrawingSupport529(var5), var4);
      com.blacklistclient.module.ChoiceSetting var6 = new com.blacklistclient.module.ChoiceSetting("Open", "How the GUI appears", var1.K, ClientSupport655.I.toArray(String[]::new));
      var6.a(var2x -> this.r(() -> var1.K = var2x));
      com.blacklistclient.module.ChoiceSetting var7 = new com.blacklistclient.module.ChoiceSetting(
         "Close",
         "How the GUI leaves. Reverse plays the opening backwards; the others break the window apart. Reduced motion always uses Reverse",
         var1.R,
         JsonConfigurationSupport789.h.toArray(String[]::new)
      );
      var7.a(var2x -> this.r(() -> var1.R = var2x));
      com.blacklistclient.module.NumericSetting var8 = new com.blacklistclient.module.NumericSetting(
         "Speed", "Opening and closing duration in milliseconds. Breaking effects take about twice as long", var1.G, 100.0, 1000.0, 10.0
      );
      var8.a(var2x -> this.r(() -> var1.G = var2x.intValue()));
      this.T("Animation", "GUI open/close animations.", new GuiDrawingSupport529(var6), new GuiDrawingSupport529(var7), new GuiDrawingSupport529(var8));
      com.blacklistclient.module.NumericSetting var9 = new com.blacklistclient.module.NumericSetting("Opacity", "Window and navigation opacity", var1.G7 * 100.0, 0.0, 100.0, 1.0);
      var9.a(var2x -> this.r(() -> var1.G7 = var2x / 100.0));
      this.T("Transparent", "Make your GUI transparent.", new GuiDrawingSupport529(var9));
      com.blacklistclient.module.ChoiceSetting var10 = new com.blacklistclient.module.ChoiceSetting(
         "Style", "What the GUI draws behind its window. Dim darkens the world without light", var1.L, JsonConfigurationSupport789.Y.toArray(String[]::new)
      );
      var10.a(var2x -> this.r(() -> var1.L = var2x));
      com.blacklistclient.module.NumericSetting var11 = new com.blacklistclient.module.NumericSetting(
         "Dim", "How much the backdrop darkens the world, in percent. Not used with None", var1.X * 100.0, 0.0, 90.0, 1.0
      );
      var11.a(var2x -> this.r(() -> var1.X = var2x / 100.0));
      com.blacklistclient.module.NumericSetting var12 = new com.blacklistclient.module.NumericSetting(
         "Blur",
         "Blur behind the glass while in a world: 0 is none, 2 the usual strength, 4 the heaviest. Needs Blur quality on in the Performance module",
         var1.p,
         0.0,
         4.0,
         1.0
      );
      var12.a(var2x -> this.r(() -> var1.p = var2x.intValue()));
      com.blacklistclient.module.ChoiceSetting var13 = new com.blacklistclient.module.ChoiceSetting(
         "Blur area", "Blur only behind the window, or the whole world while the GUI is open", var1.T, JsonConfigurationSupport789.C.toArray(String[]::new)
      );
      var13.a(var2x -> this.r(() -> var1.T = var2x));
      this.T("Backdrop", "Shown behind the GUI.", new GuiDrawingSupport529(var10), new GuiDrawingSupport529(var11), new GuiDrawingSupport529(var12), new GuiDrawingSupport550(var13));
      com.blacklistclient.module.ChoiceSetting var14 = new com.blacklistclient.module.ChoiceSetting(
         "Cards", "Module cards: Filled, an Outline only, or Flat without a contour", var1.F, JsonConfigurationSupport789.v.toArray(String[]::new)
      );
      var14.a(var2x -> this.r(() -> var1.F = var2x));
      com.blacklistclient.module.ChoiceSetting var15 = new com.blacklistclient.module.ChoiceSetting(
         "Enabled cards",
         "How an enabled module stands out: a Glow with an accent wash, only the Tint, an accent Text title, or None",
         var1.J,
         JsonConfigurationSupport789.b.toArray(String[]::new)
      );
      var15.a(var2x -> this.r(() -> var1.J = var2x));
      com.blacklistclient.module.ChoiceSetting var16 = new com.blacklistclient.module.ChoiceSetting("Switches", "Pill, Square or Minimal switches", var1.y, JsonConfigurationSupport789.V.toArray(String[]::new));
      var16.a(var2x -> this.r(() -> var1.y = var2x));
      com.blacklistclient.module.ChoiceSetting var17 = new com.blacklistclient.module.ChoiceSetting("Sliders", "Pill, Minimal or Classic sliders", var1.GE, JsonConfigurationSupport789.D.toArray(String[]::new));
      var17.a(var2x -> this.r(() -> var1.GE = var2x));
      com.blacklistclient.module.NumericSetting var18 = new com.blacklistclient.module.NumericSetting(
         "Rounding", "Corner rounding of the window, cards and controls, in percent. 0 gives square corners", var1.P * 100.0, 0.0, 200.0, 5.0
      );
      var18.a(var2x -> this.r(() -> var1.P = var2x / 100.0));
      com.blacklistclient.module.BooleanSetting var19 = new com.blacklistclient.module.BooleanSetting("Accent glow", "A soft accent glow breathing around the window", var1.S);
      var19.a(var2x -> this.r(() -> var1.S = var2x));
      com.blacklistclient.module.BooleanSetting var20 = new com.blacklistclient.module.BooleanSetting("Ripple", "A ripple spreads from the pointer when you click a module card", var1.i);
      var20.a(var2x -> this.r(() -> var1.i = var2x));
      com.blacklistclient.module.BooleanSetting var21 = new com.blacklistclient.module.BooleanSetting("Hover lift", "Module cards rise a little under the pointer", var1.g);
      var21.a(var2x -> this.r(() -> var1.g = var2x));
      this.T(
         "Style",
         "Look of cards, controls and effects.",
         new GuiDrawingSupport529(var14),
         new GuiDrawingSupport529(var15),
         new GuiDrawingSupport529(var16),
         new GuiDrawingSupport529(var17),
         new GuiDrawingSupport529(var18),
         new GuiDrawingSupport529(var19),
         new GuiDrawingSupport529(var20),
         new GuiDrawingSupport529(var21)
      );
      com.blacklistclient.module.NumericSetting var22 = new com.blacklistclient.module.NumericSetting("Intensity", "Glow strength", RenderPipelineSupport686.V, 0.0, 2.0, 0.05);
      var22.a(var0 -> RenderPipelineSupport686.V = var0.floatValue());
      com.blacklistclient.module.NumericSetting var23 = new com.blacklistclient.module.NumericSetting("Radius", "Halo spread", RenderPipelineSupport686.f, 0.5, 3.0, 0.1);
      var23.a(var0 -> RenderPipelineSupport686.f = var0.floatValue());
      this.T("Bloom", "Shared world glow.", new GuiDrawingSupport529(var22), new GuiDrawingSupport529(var23));
      BlackListClient var24 = BlackListClient.b();
      com.blacklistclient.module.ClientSupport589 var25 = new com.blacklistclient.module.ClientSupport589(
            "ClickUI keybind",
            "Open or close ClickUI with a key or a middle or side mouse button. Escape/Delete clears the binding; right click restores Right Shift.",
            344
         )
         .P();
      var25.J(var24.V());
      var25.a(var24::n);
      com.blacklistclient.module.NumericSetting var26 = new com.blacklistclient.module.NumericSetting(
         "Scale", "ClickUI size in percent. Larger sizes are limited by the window size.", var1.f * 100.0, 50.0, 200.0, 5.0
      );
      var26.a(var2x -> this.r(() -> var1.f = var2x / 100.0));
      GuiDrawingSupport549 var27 = new GuiDrawingSupport549("Reset scale", () -> var26.q(100.0));
      var27.r = true;
      this.T("ClickUI", "Shortcut and size of the client interface.", new GuiDrawingSupport529(var25), new GuiDrawingSupport529(var26), var27);
      com.blacklistclient.module.BooleanSetting var28 = new com.blacklistclient.module.BooleanSetting(
         "Custom main menu", "Use the client title screen and menu backgrounds instead of vanilla", var1.A
      );
      var28.a(var2x -> {
         this.r(() -> var1.A = var2x);
         ClientLog.G("GUI", "Custom main menu {}", var2x ? "enabled" : "disabled");
      });
      this.T("Main menu", "Client title screen outside worlds.", new GuiDrawingSupport529(var28));
      com.blacklistclient.module.BooleanSetting var29 = new com.blacklistclient.module.BooleanSetting(
         "Legacy layout",
         "Floating category panels: left click toggles a module, right click drops down its settings. Applies the next time you open the GUI",
         var1.M.Z
      );
      var29.a(var2x -> {
         this.r(() -> var1.M.Z = var2x);
         ClientLog.G("GUI", "Legacy ClickGUI {}", var2x ? "enabled" : "disabled");
      });
      com.blacklistclient.module.ClientSupport572 var30 = new com.blacklistclient.module.ClientSupport572(
         "Panel color", "Enabled module rows and the menu key outline in the legacy layout", var1.M.b
      );
      var30.a(var2x -> this.r(() -> var1.M.b = var2x));
      GuiDrawingSupport549 var31 = new GuiDrawingSupport549("Reset panel layout", () -> this.r(var1.M::k));
      var31.r = true;
      this.T("Legacy ClickGUI", "Classic panels with drop-down settings.", new GuiDrawingSupport529(var29), new GuiDrawingSupport529(var30), var31);
      if (!com.blacklistclient.module.ClientSupport580.l()) {
         com.blacklistclient.module.BooleanSetting var32 = new com.blacklistclient.module.BooleanSetting(
            "Legit mode", "Stop and hide everything the Legit edition does not have. Your modules come back when you switch it off with the key below", false
         );
         var32.a(var1x -> {
            if (var1x) {
               var24.V(true);
            }
         });
         com.blacklistclient.module.ClientSupport589 var33 = new com.blacklistclient.module.ClientSupport589(
               "Switch key", "Press this key three times quickly to switch Legit mode on or off. Keyboard keys only; clearing it restores /", var1.e
            )
            .P();
         var33.a(var3x -> {
            if (ClientSupport647.D(var3x)) {
               this.r(() -> var1.e = var3x);
            } else {
               var33.J(47);
            }
         });
         this.T("Legit mode", "Play as the Legit edition without changing clients.", new GuiDrawingSupport529(var32), new GuiDrawingSupport529(var33));
      }
   }

   private static int f(int var0, int var1) {
      if (var1 != 3) {
         return var0 % var1;
      }

      return switch (var0) {
         case 0, 5, 8 -> 0;
         case 1, 4, 6, 9 -> 1;
         default -> 2;
      };
   }

   private static int q(int[] var0) {
      int var1 = 0;

      for (int var2 = 1; var2 < var0.length; var2++) {
         if (var0[var2] < var0[var1]) {
            var1 = var2;
         }
      }

      return var1;
   }

   @Override
   protected boolean layoutCustomContent() {
      if (this.u.equals("Interface") && !this.q.isEmpty()) {
         int var1 = this.A - this.C - 16;
         int var2 = var1 >= 470 ? 3 : (var1 >= 320 ? 2 : 1);
         int[] var3 = new int[var2];
         int[] var4 = new int[var2];
         if (var2 == 3) {
            var4[0] = (var1 - 16) * 31 / 100;
            var4[1] = (var1 - 16) * 38 / 100;
            var4[2] = var1 - 16 - var4[0] - var4[1];
         } else {
            Arrays.fill(var4, Math.max(1, (var1 - 8 * (var2 - 1)) / var2));
         }

         this.R = 0;
         int[] var5 = new int[this.q.size()];

         for (int var6 = 0; var6 < this.q.size(); var6++) {
            BooleanControlSupport711.Type_u var7 = this.q.get(var6);
            int var8 = var2 == 3 ? f(var6, var2) : q(var3);
            var5[var6] = var8;
            var7.panel.w = 40 + var7.controls.stream().mapToInt(var0 -> var0.w + 4).sum();
            var3[var8] += var7.panel.w + 8;
            this.R = Math.max(this.R, var3[var8] - 8);
         }

         this.f = Math.clamp(this.f, 0, Math.max(0, this.R - (this.l - this.i)));
         int var16 = (int)Math.round(this.c.a(this.f, 150));
         Arrays.fill(var3, 0);

         for (int var17 = 0; var17 < this.q.size(); var17++) {
            BooleanControlSupport711.Type_u var18 = this.q.get(var17);
            int var9 = var5[var17];
            int var10 = this.C + 8;

            for (int var11 = 0; var11 < var9; var11++) {
               var10 += var4[var11] + 8;
            }

            int var19 = this.i + var3[var9] - var16;
            var18.panel.bounds(var10, var19, var4[var9]);
            int var12 = var19 + 36;

            for (GuiDrawingSupport533 var14 : var18.controls) {
               var14.bounds(var10 + 6, var12, Math.max(1, var4[var9] - 12));
               if (var14 instanceof GuiDrawingSupport529 var15) {
                  var15.Z(this.r.top() + 12, this.l);
               }

               var12 += var14.w + 4;
            }

            var3[var9] += var18.panel.w + 8;
         }

         return true;
      } else {
         return false;
      }
   }

   private void v() {
      this.v = this.k == null ? "HUD overlays" : "HUD / " + com.blacklistclient.GuiDrawingSupport518.L(this.k.s);
      if (this.k == null) {
         this.s("Open HUD editor", () -> this.X.R$asvoid());
         this.text("Use Editor for placement and previews. Chat dragging remains available.");

         for (com.blacklistclient.GuiDrawingSupport518.Type_l var8 : com.blacklistclient.GuiDrawingSupport518.A()) {
            GuiDrawingSupport549 var11 = this.s(com.blacklistclient.GuiDrawingSupport518.L(var8.s), () -> {
               this.k = var8;
               this.f = 0;
               this.W();
               this.build();
            });
            var11.T = com.blacklistclient.GuiDrawingSupport518.L(var8);
            var11.j = true;
            var11.w = 34;
            var11.W = com.blacklistclient.GuiDrawingSupport518.B(var8);
            var11.Y = () -> {
               com.blacklistclient.GuiDrawingSupport518.F(var8, !com.blacklistclient.GuiDrawingSupport518.B(var8));
               ClientLog.v("HUD editor", "{} visibility={}", var8.s, com.blacklistclient.GuiDrawingSupport518.B(var8));
            };
            this.L.put(var11, var8);
         }

         this.u(new BooleanControlSupport525("Placement guides"));
         com.blacklistclient.module.BooleanSetting var6 = new com.blacklistclient.module.BooleanSetting("Snap", "Snap to viewport edges and center while dragging", JsonConfigurationSupport442.l.snapping());
         var6.a(var0 -> JsonConfigurationSupport442.l = new JsonConfigurationSupport442.j(JsonConfigurationSupport442.l.panel(), JsonConfigurationSupport442.l.collapsed(), var0, JsonConfigurationSupport442.l.grid()));
         this.u(new GuiDrawingSupport529(var6));
         com.blacklistclient.module.BooleanSetting var9 = new com.blacklistclient.module.BooleanSetting("8px Grid", "Optional grid; Alt bypasses grid and snapping", JsonConfigurationSupport442.l.grid());
         var9.a(var0 -> JsonConfigurationSupport442.l = new JsonConfigurationSupport442.j(JsonConfigurationSupport442.l.panel(), JsonConfigurationSupport442.l.collapsed(), JsonConfigurationSupport442.l.snapping(), var0));
         this.u(new GuiDrawingSupport529(var9));
      } else {
         com.blacklistclient.GuiDrawingSupport518.Type_l var1 = this.k;
         var1.O(this.field_22789, this.field_22790);
         this.s("All HUD overlays", () -> {
            this.k = null;
            this.f = 0;
            this.W();
            this.build();
         });
         this.text(com.blacklistclient.GuiDrawingSupport518.L(var1) + ". Visibility restores the required module and content toggle.");
         this.t = new com.blacklistclient.module.BooleanSetting("Visible", "Hide only this overlay; restoring enables its content", com.blacklistclient.GuiDrawingSupport518.B(var1));
         this.t.a(var2 -> {
            if (!this.o) {
               com.blacklistclient.GuiDrawingSupport518.F(var1, var2);
            }
         });
         this.M = new com.blacklistclient.module.NumericSetting("X", "Layout origin in GUI pixels", var1.l(this.field_22789), 0.0, this.field_22789, 1.0);
         this.g = new com.blacklistclient.module.NumericSetting("Y", "Layout origin in GUI pixels", var1.M(this.field_22790), 0.0, this.field_22790, 1.0);
         this.M.a(var2 -> {
            if (!this.o) {
               var1.e(var2.intValue(), var1.M(this.field_22790), this.field_22789, this.field_22790);
            }
         });
         this.g.a(var2 -> {
            if (!this.o) {
               var1.e(var1.l(this.field_22789), var2.intValue(), this.field_22789, this.field_22790);
            }
         });
         this.d = new com.blacklistclient.module.NumericSetting("Scale", "Uniform content scale", var1.S(), 0.5, 2.5, 0.05);
         this.d.a(var2 -> {
            if (!this.o) {
               var1.V(var2);
            }
         });
         this.E = new com.blacklistclient.module.ChoiceSetting(
            "Alignment",
            "Normalized screen anchor",
            G(var1),
            "Free",
            "Top left",
            "Top center",
            "Top right",
            "Center left",
            "Center",
            "Center right",
            "Bottom left",
            "Bottom center",
            "Bottom right"
         );
         this.E.a(var2 -> {
            if (!this.o && !var2.equals("Free")) {
               int var3x = this.E.e().indexOf(var2) - 1;
               JsonConfigurationSupport442.J.put(var1.s, new JsonConfigurationSupport442.v(var3x % 3 * 0.5, var3x / 3 * 0.5));
            }
         });
         this.u(new BooleanControlSupport525("Placement"));

         for (com.blacklistclient.module.Setting var3 : List.of(this.t, this.M, this.g, this.d, this.E)) {
            this.u(new GuiDrawingSupport529(var3));
         }

         List<com.blacklistclient.module.Setting<?>> var7 = com.blacklistclient.GuiDrawingSupport518.J$asList(var1);
         if (!var7.isEmpty()) {
            this.u(new BooleanControlSupport525("Appearance"));
         }

         for (com.blacklistclient.module.Setting var4 : var7) {
            this.u(new GuiDrawingSupport529(var4, true));
         }

         if (var1.s.equals("crosshair")) {
            this.s("Center crosshair", () -> {
               var1.v();
               this.build();
            });
         }

         this.s("Reset placement", () -> {
            var1.x();
            this.build();
         });
      }
   }

   private static String G(com.blacklistclient.GuiDrawingSupport518.Type_l var0) {
      JsonConfigurationSupport442.v var1 = JsonConfigurationSupport442.J.get(var0.s);
      if (var1 == null) {
         return var0.s.equals("crosshair") ? "Center" : "Free";
      }

      int var2 = (int)Math.round(var1.x() * 2.0);
      int var3 = (int)Math.round(var1.y() * 2.0);
      return Math.abs(var1.x() - var2 * 0.5) < 0.001 && Math.abs(var1.y() - var3 * 0.5) < 0.001
         ? List.of("Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right")
            .get(var3 * 3 + var2)
         : "Free";
   }

   @Override
   protected void renderExtra(class_332 var1, int var2, int var3) {
      if (this.u.equals("Updates")) {
         this.Q.reconcile(this::Y);
      }

      for (var var5 : this.L.entrySet()) {
         ((GuiDrawingSupport549)var5.getKey()).W = com.blacklistclient.GuiDrawingSupport518.B((com.blacklistclient.GuiDrawingSupport518.Type_l)var5.getValue());
         ((GuiDrawingSupport549)var5.getKey()).T = com.blacklistclient.GuiDrawingSupport518.L((com.blacklistclient.GuiDrawingSupport518.Type_l)var5.getValue());
      }

      if (this.k != null && this.M != null) {
         this.o = true;

         try {
            this.M.q((double)this.k.l(this.field_22789));
            this.g.q((double)this.k.M(this.field_22790));
            this.d.q(this.k.S());
            this.t.setValue(com.blacklistclient.GuiDrawingSupport518.B(this.k));
            this.E.setValue(G(this.k));
         } finally {
            this.o = false;
         }
      }
   }

   @Override
   protected void layout() {
      this.C();
      super.layout();
      this.A = this.u.equals("Interface") ? this.r.right() : Math.min(this.r.right(), this.C + 440);
      this.q();
   }

   @Override
   public boolean method_25402(class_11909 var1, boolean var2) {
      return !var2
            || this.V == null
            || !this.V.contains(var1.comp_4798(), var1.comp_4799())
               && !this.J.contains(var1.comp_4798(), var1.comp_4799())
               && !this.Y.contains(var1.comp_4798(), var1.comp_4799())
         ? super.method_25402(var1, var2)
         : true;
   }

   @Override
   public boolean method_25404(class_11908 var1) {
      return this.u.equals("Updates") && !this.Q.press(var1.comp_4795()) ? true : super.method_25404(var1);
   }

   private record Type_u(GuiDrawingSupport530 panel, List<GuiDrawingSupport533> controls) {
   }
}
