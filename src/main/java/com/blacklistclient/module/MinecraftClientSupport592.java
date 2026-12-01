package com.blacklistclient.module;

import com.blacklistclient.VectorGeometrySupport440;
import com.blacklistclient.MinecraftClientSupport602;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport647;
import com.blacklistclient.VectorGeometrySupport816;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2315;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public abstract class MinecraftClientSupport592 extends Module {
   private static final List<MinecraftClientSupport592> R = new ArrayList<>();
   private static boolean y;
   private final MinecraftClientSupport602.n n;
   private final List<MinecraftClientSupport592.j> V = new ArrayList<>();
   private final Map<ClientSupport589, Boolean> l = new IdentityHashMap<>();
   private final List<MinecraftClientSupport592.d> F = new ArrayList<>();
   private final List<Entry<String, VectorGeometrySupport440.Type_q>> m = new ArrayList<>();

   protected MinecraftClientSupport592(String var1, String var2, MinecraftClientSupport602.n var3) {
      super(var1, var2, Category.PLAYER, -1);
      this.n = var3;
      synchronized (R) {
         R.add(this);
      }
   }

   public final MinecraftClientSupport602.n m$asq_n() {
      return this.n;
   }

   protected final MinecraftClientSupport602 u() {
      return MinecraftClientSupport602.U();
   }

   protected final ClientSupport589 o(String var1, String var2, Runnable var3) {
      return this.O(var1, var2, var3, false);
   }

   protected final ClientSupport589 O(String var1, String var2, Runnable var3, boolean var4) {
      ClientSupport589 var5 = this.addSetting(new ClientSupport589(var1, var2, -1));
      this.V.add(new MinecraftClientSupport592.j(var5, var3, var4));
      return var5;
   }

   protected final ClientSupport589 t$aslw(String var1, VectorGeometrySupport440.Type_q var2) {
      return this.o(var1, "Look at a dispenser and press to assign it as the " + var2.c + " table", () -> y(VectorGeometrySupport440.f$ashu().H(getMc(), var2)));
   }

   public final List<MinecraftClientSupport592.d> z() {
      return List.copyOf(this.F);
   }

   public final List<Setting<?>> A() {
      ArrayList<Setting<?>> var1 = new ArrayList<>();

      for (MinecraftClientSupport592.j var3 : this.V) {
         var1.add(var3.key());
      }

      return var1;
   }

   protected final void y(String var1, Runnable var2) {
      this.F.add(new MinecraftClientSupport592.d(var1, var2));
   }

   protected final void B(String var1, Runnable var2, Supplier<String> var3) {
      this.F.add(new MinecraftClientSupport592.d(var1, var2, var3));
   }

   protected static String F(String var0, String var1) {
      String var2 = var0.startsWith("Select ") ? var0.substring(7) : var0;
      String var3 = Character.toUpperCase(var2.charAt(0)) + var2.substring(1) + " selected";
      return var1 != null && !var1.isBlank() ? var3 + ": " + var1 : var3;
   }

   protected final void e(String var1, VectorGeometrySupport440.Type_q var2) {
      String var3 = var1.startsWith("Select ") ? var1.substring(7) : var1;
      this.m.add(Map.entry(Character.toUpperCase(var3.charAt(0)) + var3.substring(1), var2));
      this.B(
         var1,
         () -> BoundingBoxSupport566.Q(
            "Right-click the " + var2.c + " dispenser (Esc cancels)",
            var0x -> var0x.method_26204() instanceof class_2315,
            "That is not a dispenser",
            var1x -> {
               VectorGeometrySupport440 var2x = VectorGeometrySupport440.f$ashu();
               VectorGeometrySupport440.Type_x var3x = var2x.J(var2x.N(getMc(), var1x), var2);
               return var3x.message();
            }
         ),
         () -> {
            int var2x = VectorGeometrySupport440.f$ashu().m(var2).size();
            if (var2x == 0) {
               return var1;
            }

            String var3x = F(var1, "");
            return var2x == 1 ? var3x : var2x + " " + var3x.replace("table selected", "tables selected");
         }
      );
   }

   protected final void I() {
      this.y(
         "Remove a table",
         () -> BoundingBoxSupport566.Q(
            "Right-click the dispenser to remove (Esc cancels)", var0 -> var0.method_26204() instanceof class_2315, "That is not a dispenser", var0 -> {
               VectorGeometrySupport440 var1 = VectorGeometrySupport440.f$ashu();
               return var1.d(var1.N(getMc(), var0)).message();
            }
         )
      );
   }

   protected final void v(String var1, String var2, Predicate<class_1799> var3, String var4, Function<class_1799, String> var5) {
      this.y(var1, () -> BoundingBoxSupport566.o("Click the " + var2 + " in your inventory (Esc cancels)", var3, var4, var5));
   }

   protected final void b(String var1, String var2, Predicate<class_1799> var3, String var4, Function<class_1799, String> var5, Supplier<String> var6) {
      this.B(var1, () -> BoundingBoxSupport566.o("Click the " + var2 + " in your inventory (Esc cancels)", var3, var4, var5), () -> {
         String var2x = (String)var6.get();
         return var2x == null ? var1 : F(var1, var2x);
      });
   }

   protected final void q() {
      this.I();
      this.y("Open game log", GuiDrawingSupport565::O);
      this.y("Stop all games", MinecraftClientSupport592::U);
   }

   public String setupHint() {
      return "Press a Select button, then right-click the block or click the item. It flashes green when chosen. Press a selected button again to change it.";
   }

   public static void U() {
      MinecraftClientSupport602.U().e();
      List<MinecraftClientSupport592> var0;
      synchronized (R) {
         var0 = List.copyOf(R);
      }

      for (MinecraftClientSupport592 var2 : var0) {
         if (var2.isEnabled()) {
            var2.disable();
         }
      }

      m("All casino games stopped");
   }

   public static MinecraftClientSupport592 m$asr() {
      List<MinecraftClientSupport592> var0;
      synchronized (R) {
         var0 = List.copyOf(R);
      }

      MinecraftClientSupport592 var5 = null;

      for (MinecraftClientSupport592 var3 : var0) {
         if (var3.isEnabled()) {
            if (var3.n != MinecraftClientSupport602.n.q) {
               return var3;
            }

            var5 = var3;
         }
      }

      return var5;
   }

   public final List<String[]> D$asList() {
      ArrayList<java.lang.String[]> var1 = new ArrayList<>();
      if (this.n != MinecraftClientSupport602.n.q) {
         MinecraftClientSupport602 var2 = this.u();
         String var3 = this.getStatus();
         var1.add(new String[]{this.targetName(), var3.isEmpty() ? "-" : var3});
         if (var2.y$asboolean()) {
            var1.add(new String[]{"State", "Paused: unassigned dispenser"});
         } else if (MinecraftClientSupport602.K()) {
            var1.add(new String[]{"State", "Swapping cards"});
         }

         for (var var5 : this.m) {
            int var6 = VectorGeometrySupport440.f$ashu().m((VectorGeometrySupport440.Type_q)var5.getValue()).size();
            var1.add(new String[]{(String)var5.getKey(), var6 == 0 ? "Not selected" : (var6 == 1 ? "Selected" : var6 + " selected")});
         }
      }

      this.addHudRows(var1);
      return var1;
   }

   protected String targetName() {
      return "Target";
   }

   protected void addHudRows(List<String[]> var1) {
   }

   public String setupSummary() {
      if (getMc() != null && getMc().field_1687 != null) {
         StringBuilder var1 = new StringBuilder();

         for (var var3 : this.m) {
            if (!var1.isEmpty()) {
               var1.append('\n');
            }

            var1.append(t$asString((String)var3.getKey(), (VectorGeometrySupport440.Type_q)var3.getValue()));
         }

         return var1.toString();
      } else {
         return "Join a world to select tables";
      }
   }

   protected static String t$asString(String var0, VectorGeometrySupport440.Type_q var1) {
      List<java.lang.String> var2 = VectorGeometrySupport440.f$ashu().m(var1);
      if (var2.isEmpty()) {
         return var0 + ": none selected";
      }

      StringBuilder var3 = new StringBuilder(var0).append(": ");

      for (int var4 = 0; var4 < var2.size(); var4++) {
         class_2338 var5 = VectorGeometrySupport440.f$ashu().j((String)var2.get(var4));
         if (var4 > 0) {
            var3.append(", ");
         }

         if (var4 == 3) {
            var3.append("+").append(var2.size() - 3).append(" more");
            break;
         }

         var3.append(var5.method_10263()).append(" ").append(var5.method_10264()).append(" ").append(var5.method_10260());
      }

      return var3.toString();
   }

   protected static String a(class_1792 var0) {
      return var0.method_63680().getString();
   }

   protected final ClientSupport589 j() {
      return this.o("Remove Bind", "Look at an assigned dispenser and press to remove its game assignment", () -> y(VectorGeometrySupport440.f$ashu().E(getMc())));
   }

   protected final ClientSupport589 x() {
      return this.o("Log Bind", "Open the recent game log", GuiDrawingSupport565::t);
   }

   protected final ClientSupport589 D$aslw() {
      return this.O("Stop Bind", "Stop every casino game and drop pending actions", MinecraftClientSupport592::U, true);
   }

   private static void y(VectorGeometrySupport440.Type_x var0) {
      m(var0.message());
   }

   protected static void m(String var0) {
      if (var0 != null && !var0.isBlank()) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1724 != null) {
            var1.field_1724.method_7353(class_2561.method_43470(var0), true);
         }

         VectorGeometrySupport816.E("Casino", var0);
      }
   }

   private static void J(MinecraftClientSupport602.n var0) {
      if (!y) {
         y = true;

         try {
            List<MinecraftClientSupport592> var1;
            synchronized (R) {
               var1 = List.copyOf(R);
            }

            for (MinecraftClientSupport592 var3 : var1) {
               if (var3.n != MinecraftClientSupport602.n.q) {
                  int var4 = var3.n == var0 ? 1 : 0;
                  if (var4 != 0 && !var3.isEnabled()) {
                     var3.enable();
                  } else if (var4 == 0 && var3.isEnabled()) {
                     var3.disable();
                  }
               }
            }
         } finally {
            y = false;
         }
      }
   }

   @Override
   public void onEnable() {
      MinecraftClientSupport602 var1 = this.u();
      var1.a();
      this.l.clear();
      this.applySettings();
      if (this.n != MinecraftClientSupport602.n.q) {
         var1.C(this.n);
         ClientLog.G("Rig", "{} enabled", this.getName());
      }
   }

   @Override
   public void onDisable() {
      this.l.clear();
      MinecraftClientSupport602 var1 = this.u();
      if (this.n != MinecraftClientSupport602.n.q && var1.D() == this.n) {
         var1.x();
         VectorGeometrySupport440.f$ashu().D();
         ClientLog.G("Rig", "{} disabled; game state released", this.getName());
      }

      this.releaseExtra();
   }

   protected void releaseExtra() {
   }

   protected abstract void applySettings();

   @Override
   public void onTick() {
      class_310 var1 = getMc();
      this.u().E(var1);
      this.h(var1);
      this.afterTick(var1);
   }

   protected void afterTick(class_310 var1) {
   }

   private void h(class_310 var1) {
      if (var1.method_22683() != null) {
         int var2 = var1.field_1755 != null ? 1 : 0;
         long var3 = var1.method_22683().method_4490();

         for (MinecraftClientSupport592.j var6 : this.V) {
            int var7 = var6.key().getValue();
            int var8 = var7 > 0 && ClientSupport647.m(var3, var7) ? 1 : 0;
            boolean var9 = this.l.getOrDefault(var6.key(), false);
            this.l.put(var6.key(), Boolean.valueOf(((var8) != 0)));
            if (var8 != 0 && !var9 && (var2 == 0 || var6.inScreen() || this.screenAllowsBinds(var1))) {
               try {
                  var6.action().run();
               } catch (RuntimeException var11) {
                  ClientLog.u("Rig", this.getName() + " bind failed", var11);
               }
            }
         }
      }
   }

   protected boolean screenAllowsBinds(class_310 var1) {
      return false;
   }

   @Override
   public String getStatus() {
      MinecraftClientSupport602 var1 = this.u();
      return var1.D() == this.n ? var1.k(this.n) : "";
   }

   static {
      MinecraftClientSupport602.U().y(MinecraftClientSupport592::J);
   }

   public record d(String label, Runnable run, Supplier<String> current) {
      public d(String var1, Runnable var2) {
         this(var1, var2, () -> var1);
      }

      public String currentLabel() {
         try {
            String var1 = this.current.get();
            return var1 != null && !var1.isBlank() ? var1 : this.label;
         } catch (RuntimeException var2) {
            return this.label;
         }
      }
   }

   private record j(ClientSupport589 key, Runnable action, boolean inScreen) {
   }
}
