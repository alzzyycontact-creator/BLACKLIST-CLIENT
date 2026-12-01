package com.blacklistclient;

import com.blacklistclient.module.Module;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class BooleanControlSupport485 {
   public static final int P = 64;
   private static long N = -1L;
   private final BooleanSupplier n;
   private final Predicate<com.blacklistclient.GuiDrawingSupport518.Type_l> o;
   private final List<Module> y;
   private final BooleanControlSupport297 B;
   private final ArrayDeque<BooleanControlSupport485.g> C = new ArrayDeque<>();
   private final ArrayDeque<BooleanControlSupport485.g> b = new ArrayDeque<>();
   private BooleanControlSupport485.g O;
   private long L = JsonConfigurationSupport442.o;
   private long G;
   private boolean j;
   private boolean w;
   private String r = "Saved";

   public BooleanControlSupport485(BooleanSupplier var1, Predicate<com.blacklistclient.GuiDrawingSupport518.Type_l> var2) {
      this(var1, var2, List.of());
   }

   public BooleanControlSupport485(BooleanSupplier var1, Predicate<com.blacklistclient.GuiDrawingSupport518.Type_l> var2, List<Module> var3) {
      this.y = List.copyOf(var3);
      this.n = var1;
      this.o = var2;
      this.j = (N == JsonConfigurationSupport442.o);
      if (this.j) {
         this.r = "Save failed. Retry";
      }

      this.B = new BooleanControlSupport297(this::i, var0 -> {}, () -> {});
      this.B.b(var2);
   }

   public BooleanControlSupport297 j() {
      return this.B;
   }

   public com.blacklistclient.GuiDrawingSupport518.Type_l t() {
      return this.B.r();
   }

   public boolean l() {
      return !this.C.isEmpty();
   }

   public boolean y() {
      return !this.b.isEmpty();
   }

   public int E() {
      return this.C.size();
   }

   public boolean k() {
      return this.j;
   }

   public String Z$asString() {
      return this.r;
   }

   public void V(com.blacklistclient.GuiDrawingSupport518.Type_l var1) {
      this.B.H(var1);
      this.i();
   }

   public void r() {
      this.Z$asboolean();
      if (this.O == null) {
         this.O = BooleanControlSupport485.g.capture(this.y);
      }
   }

   public void s() {
      this.w = true;
   }

   public void b(Runnable var1) {
      this.r();
      var1.run();
      this.i();
   }

   public boolean i() {
      if (this.L != JsonConfigurationSupport442.o) {
         this.Z$asboolean();
         return true;
      }

      byte var1 = (byte)((this.w) ? 1 : 0);
      if (this.O != null) {
         if (!this.O.equals(BooleanControlSupport485.g.capture(this.y))) {
            i(this.C, this.O);
            this.b.clear();
            var1 = 1;
         }

         this.O = null;
      }

      this.j = this.j | (var1 != 0);
      this.w = false;
      return var1 != 0 ? this.f() : !this.j;
   }

   public boolean f() {
      if (!this.j) {
         return true;
      } else {
         this.G++;
         if (this.n.getAsBoolean()) {
            this.j = false;
            N = -1L;
            this.r = "Saved";
            ClientLog.v("HUD editor", "Saved completed workspace edit");
            return true;
         } else {
            N = this.L;
            this.r = "Save failed. Retry";
            ClientLog.L("HUD editor", "Workspace save failed; pending edits retained for retry");
            return false;
         }
      }
   }

   public boolean g() {
      return this.X(this.C, this.b);
   }

   public boolean n() {
      return this.X(this.b, this.C);
   }

   private boolean X(ArrayDeque<BooleanControlSupport485.g> var1, ArrayDeque<BooleanControlSupport485.g> var2) {
      this.B.u(0);
      this.i();
      if (var1.isEmpty()) {
         return false;
      }

      i(var2, BooleanControlSupport485.g.capture(this.y));
      ((BooleanControlSupport485.g)var1.removeLast()).restore();
      this.j = true;
      this.f();
      return true;
   }

   private static void i(ArrayDeque<BooleanControlSupport485.g> var0, BooleanControlSupport485.g var1) {
      if (var0.size() == 64) {
         var0.removeFirst();
      }

      var0.addLast(var1);
   }

   public void A(int var1, int var2, int var3, int var4) {
      com.blacklistclient.GuiDrawingSupport518.Type_l var5 = this.t();
      if (var5 != null && !this.o.test(var5)) {
         this.b(() -> var5.e(ClientData303.o(var5.l(var3) + var1, var5.N(), var3), ClientData303.o(var5.M(var4) + var2, var5.E(), var4), var3, var4));
      }
   }

   public void H() {
      this.b(() -> com.blacklistclient.GuiDrawingSupport518.z(var1 -> !this.o.test(var1)));
   }

   public void M(boolean var1, boolean var2) {
      JsonConfigurationSupport442.j var3 = JsonConfigurationSupport442.l;
      if (var3.snapping() != var1 || var3.grid() != var2) {
         JsonConfigurationSupport442.l = new JsonConfigurationSupport442.j(var3.panel(), var3.collapsed(), var1, var2);
         this.j = true;
         this.f();
      }
   }

   public boolean Z$asboolean() {
      if (this.L == JsonConfigurationSupport442.o) {
         return false;
      }

      this.B.P(true, true);
      this.C.clear();
      this.b.clear();
      this.O = null;
      this.j = this.w = false;
      this.r = "Saved";
      this.L = JsonConfigurationSupport442.o;
      return true;
   }

   public void v() {
      this.B.u(0);
      this.i();
   }

   public void C() {
      long var1 = this.G;
      this.B.u();
      this.i();
      if (this.G == var1) {
         this.f();
      }
   }

   public record Type_w(ClientData303.z dock, ClientData303.z panel, ClientData303.z body, ClientData303.z retry, List<ClientData303.z> tools, int width, int height) {
      public Type_w(ClientData303.z dock, ClientData303.z panel, ClientData303.z body, ClientData303.z retry, List<ClientData303.z> tools, int width, int height) {
         tools = List.copyOf(tools);
         this.dock = dock;
         this.panel = panel;
         this.body = body;
         this.retry = retry;
         this.tools = tools;
         this.width = width;
         this.height = height;
      }

      public static BooleanControlSupport485.Type_w calculate(int var0, int var1, BooleanControlSupport485.k var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         if (!var6) {
            return new BooleanControlSupport485.Type_w(null, null, null, null, List.of(), var0, var1);
         }

         int var8 = Math.min(12, Math.max(0, var0 / 4));
         int var9 = Math.max(1, Math.min(340, var0 - var8 * 2));
         ClientData303.z var10 = new ClientData303.z((var0 - var9) / 2, Math.max(0, var1 - var8 - 42), var9, Math.min(42, var1));
         ArrayList<com.blacklistclient.ClientData303.z> var11 = new ArrayList<>();
         int var12 = Math.max(2, var9 - 172);
         int[] var13 = new int[]{var12 / 2 + 4, 28, 28, 28, var12 - var12 / 2 - 4, 56};
         double var14 = Math.min(1.0, (double)Math.max(1, var9 - 32) / Arrays.stream(var13).sum());
         int var16 = var10.x() + 6;

         for (int var20 : var13) {
            int var21 = Math.max(1, (int)Math.floor(var20 * var14));
            var11.add(new ClientData303.z(var16, var10.y() + 6, var21, Math.min(30, var10.height())));
            var16 += var21 + 4;
         }

         ClientData303.z var26 = var7 ? new ClientData303.z((var0 - Math.min(208, var9)) / 2, Math.max(0, var10.y() - 29), Math.min(208, var9), 22) : null;
         if (var2 == BooleanControlSupport485.k.G) {
            return new BooleanControlSupport485.Type_w(var10, null, null, var26, var11, var0, var1);
         }

         int var27 = Math.max(1, Math.min(var2 == BooleanControlSupport485.k.d ? 268 : 260, var0 - var8 * 2));
         int var28 = header(var2);
         int var29 = Math.max(1, var10.y() - (var7 ? 40 : 12) - var8);
         int var30 = Math.min(var28 + Math.min(Math.max(0, var3), 280) + 10, var29);
         int var22 = Math.clamp(var4 < 0 ? var10.x() : var4, var8, Math.max(var8, var0 - var8 - var27));
         int var23 = Math.clamp(var5 < 0 ? var10.y() - var30 - 12 : var5, var8, Math.max(var8, var10.y() - (var7 ? 40 : 12) - var30));
         ClientData303.z var24 = new ClientData303.z(var22, var23, var27, var30);
         ClientData303.z var25 = new ClientData303.z(var22 + 10, var23 + Math.min(var28, var30), Math.max(1, var27 - 20), Math.max(0, var30 - var28 - 10));
         return new BooleanControlSupport485.Type_w(var10, var24, var25, var26, var11, var0, var1);
      }

      public static int header(BooleanControlSupport485.k var0) {
         return var0 == BooleanControlSupport485.k.d ? 78 : (var0 != BooleanControlSupport485.k.Q && var0 != BooleanControlSupport485.k.A ? 45 : 76);
      }

      public boolean panelContains(double var1, double var3) {
         return this.panel != null && this.panel.contains(var1, var3, 0);
      }

      public boolean canvasContains(double var1, double var3) {
         return var1 >= 0.0
            && var1 < this.width
            && var3 >= 0.0
            && var3 < this.height
            && !this.panelContains(var1, var3)
            && (this.dock == null || !this.dock.contains(var1, var3, 0))
            && (this.retry == null || !this.retry.contains(var1, var3, 0));
      }

      public boolean controlContains(ClientData303.z var1, double var2, double var4) {
         return this.body != null && this.body.contains(var2, var4, 0) && var1.contains(var2, var4, 0);
      }
   }

   public record g(Map<String, JsonConfigurationSupport442.v> positions, Map<String, JsonConfigurationSupport442.s> styles, Map<com.blacklistclient.module.Setting<?>, Object> settings, Map<Module, Boolean> owners) {
      public g(Map<String, JsonConfigurationSupport442.v> positions, Map<String, JsonConfigurationSupport442.s> styles, Map<com.blacklistclient.module.Setting<?>, Object> settings, Map<Module, Boolean> owners) {
         positions = Map.copyOf(positions);
         styles = Map.copyOf(styles);
         settings = Map.copyOf(settings);
         owners = Map.copyOf(owners);
         this.positions = positions;
         this.styles = styles;
         this.settings = settings;
         this.owners = owners;
      }

      public static BooleanControlSupport485.g capture() {
         return capture(List.of());
      }

      public static BooleanControlSupport485.g capture(List<Module> var0) {
         LinkedHashMap var1 = new LinkedHashMap();
         LinkedHashMap<com.blacklistclient.module.Module, java.lang.Boolean> var2 = new LinkedHashMap<>();

         for (Module var4 : var0) {
            var2.put(var4, var4.isEnabled());

            for (com.blacklistclient.module.Setting var6 : var4.getSettings()) {
               var1.put(var6, var6.getValue());
            }
         }

         return new BooleanControlSupport485.g(JsonConfigurationSupport442.J, JsonConfigurationSupport442.S, var1, var2);
      }

      private static void restoreSetting(com.blacklistclient.module.Setting<?> var0, Object var1) {
         if (!Objects.equals(var0.getValue(), var1)) {
            ((com.blacklistclient.module.Setting)var0).setValue(var1);
         }
      }

      public void restore() {
         JsonConfigurationSupport442.J.clear();
         JsonConfigurationSupport442.J.putAll(this.positions);
         JsonConfigurationSupport442.S.clear();
         JsonConfigurationSupport442.S.putAll(this.styles);
         this.settings.forEach(BooleanControlSupport485.g::restoreSetting);
         this.owners.forEach((var0, var1) -> {
            if (var0.isEnabled() != var1) {
               var0.setEnabled(var1);
            }
         });
      }
   }

   public enum k {
      G,
      d,
      Q,
      A,
      X;
   }
}
