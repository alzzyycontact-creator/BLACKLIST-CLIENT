package com.blacklistclient.module;

import com.blacklist.obf.q4031f93fe72647cb.LivingEntityAccessor065;
import com.blacklistclient.BlackListClient;
import com.blacklistclient.VectorGeometrySupport261;
import com.blacklistclient.BooleanControlSupport299;
import com.blacklistclient.MinecraftClientSupport376;
import com.blacklistclient.ClientState396;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport647;
import com.blacklistclient.ClientState694;
import com.blacklistclient.MinecraftClientSupport749;
import com.blacklistclient.VectorGeometrySupport776;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_12125;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1320;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_243;
import net.minecraft.class_5134;
import net.minecraft.class_638;
import net.minecraft.class_642;
import net.minecraft.class_746;
import net.minecraft.class_7924;
import net.minecraft.class_9334;
import net.minecraft.class_1322.class_1323;

public final class LungeSwapModule extends Module {
   private static LungeSwapModule I;
   public static final int A = 10;
   public static final int R = 12;
   public static final double t = 0.4;
   private final ChoiceSetting o = this.addSetting(
      new ChoiceSetting("Mode", "Legit waits for full charges like vanilla; Blatant jabs as soon as the server accepts it", "Legit", "Legit", "Blatant")
   );
   private final ClientSupport589 v = this.addSetting(new ClientSupport589("Activation Key", "Press to swap to your Lunge spear and jab; separate from the module toggle", 86));
   private final BooleanSetting j = this.addSetting(new BooleanSetting("Swap Back", "Return after the jab; Blatant always returns", true));
   private final BooleanSetting F = this.addSetting(new BooleanSetting("Swap Back To Slot", "Return to a fixed hotbar slot instead of your previous one", false));
   private final NumericSetting a = this.addSetting(new NumericSetting("Swap Back Slot", "Hotbar slot to return to", 1.0, 1.0, 9.0, 1.0));
   private final BooleanSetting k = this.addSetting(new BooleanSetting("Hold To Lunge", "Keep jabbing while the activation key is held", false));
   private final BooleanSetting f = this.addSetting(
      new BooleanSetting(
         "Charge After Swap", "On a server that resets charge on a swap, hold the spear until its own charge is ready. Off always jabs in the swap tick", true
      )
   );
   private final ChoiceSetting x = this.addSetting(
      new ChoiceSetting(
         "Swap Rule",
         "How the server treats charge across a swap. Detect jabs in the swap tick and waits for the spear's charge on a server where that did not lunge",
         "Detect",
         "Detect",
         "Kept",
         "Reset"
      )
   );
   private final NumericSetting q = this.addSetting(
      new NumericSetting(
         "Jab Delay",
         "Fewest ticks from your press to the swap and jab; your held item keeps charging meanwhile. 0 jabs in the press tick",
         0.0,
         0.0,
         10.0,
         1.0
      )
   );
   private final NumericSetting Y = this.addSetting(new NumericSetting("Jab Delay Max", "Most ticks from your press to the swap and jab", 0.0, 0.0, 10.0, 1.0));
   private final NumericSetting X = this.addSetting(
      new NumericSetting("Swap Back Delay", "Fewest ticks after the jab before you return to your slot. 1 is the next tick", 1.0, 1.0, 20.0, 1.0)
   );
   private final NumericSetting J = this.addSetting(new NumericSetting("Swap Back Delay Max", "Most ticks after the jab before you return to your slot", 1.0, 1.0, 20.0, 1.0));
   private final NumericSetting Z = this.addSetting(new NumericSetting("Hold Interval", "Fewest extra ticks between lunges while Hold To Lunge is held", 0.0, 0.0, 40.0, 1.0));
   private final NumericSetting c = this.addSetting(new NumericSetting("Hold Interval Max", "Most extra ticks between lunges while Hold To Lunge is held", 0.0, 0.0, 40.0, 1.0));
   private static final Map<String, Boolean> p = new HashMap<>();
   private LungeSwapModule.h P = LungeSwapModule.h.e;
   private boolean N;
   private int l;
   private int r;
   private int M;
   private int y = -1;
   private int D = -1;
   private int b;
   private int O;
   private int m;
   private int K;
   private int i;
   private ClientState694.j n = ClientState694.j.A;
   private String u = "";
   private String Q = "";
   private float C;
   private class_746 V;
   private class_638 e;
   private String s = "Ready";
   private String L = "";
   private int g;
   private int T;
   private double d;
   private boolean S;
   private boolean E;
   private class_243 z = class_243.field_1353;

   public LungeSwapModule() {
      super("Lunge Swap", "Swap to your Lunge spear and jab with an activation key", Category.COMBAT, -1);
      I = this;
      this.j.O(this::A);
      this.F.O(this::t);
      this.a.O(() -> this.t() && this.F.getValue());
      this.x.O(this.f::getValue);
      this.q.m(this.Y).M("Jab Delay");
      this.X.m(this.J).M("Swap Back Delay");
      this.Z.m(this.c).M("Hold Interval");
      this.X.O(this::t);
      this.J.O(this::t);
      this.Z.O(this.k::getValue);
      this.c.O(this.k::getValue);
      this.o.a(var1 -> this.M(true));
      this.v.a(var1 -> {
         this.M(true);
         this.g = 0;
      });
      this.x.a(var1 -> this.M(true));
   }

   private boolean A() {
      return this.o.G("Legit");
   }

   private boolean f() {
      return this.o.G("Blatant");
   }

   private boolean t() {
      return this.f() || this.j.getValue();
   }

   public static int v(boolean var0) {
      return ClientState694.S(var0);
   }

   public static int F(double var0, double var2, double var4) {
      return ClientState396.x((int)var0, (int)var2, var4);
   }

   private int A(NumericSetting var1, NumericSetting var2) {
      return F(var1.getValue(), var2.getValue(), ThreadLocalRandom.current().nextDouble());
   }

   public static int J(boolean var0, boolean var1, int var2, int var3, int var4, int var5) {
      int var6 = var1 ? var2 : var3;
      return var0 && var4 == var5 && var6 >= 0 && var6 < 9 && var6 != var4 ? var6 : -1;
   }

   public static ClientState694.j A(boolean var0, String var1, Boolean var2, boolean var3) {
      if (!var0 || "Kept".equals(var1)) {
         return ClientState694.j.A;
      } else if ("Reset".equals(var1)) {
         return ClientState694.j.E;
      } else if (var2 != null) {
         return var2 ? ClientState694.j.E : ClientState694.j.A;
      } else {
         return var3 ? ClientState694.j.E : ClientState694.j.A;
      }
   }

   public static void T(int var0) {
      if (I != null && I.isEnabled()) {
         LungeSwapModule var1 = I;
         if (var1 != null && var1.isRuntimeActive() && ClientSupport647.A(var0) && var0 == var1.v.getValue()) {
            var1.N = true;
         }
      }
   }

   public boolean k() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.P != LungeSwapModule.h.e && this.V != null && this.V == getMc().field_1724;
   }

   @Override
   public Module.p getTickPhase() {
      return Module.p.P;
   }

   @Override
   public Set<ClientState575> getNetworkImpacts() {
      return Set.of(ClientState575.Y, ClientState575.F);
   }

   @Override
   public String getStatus() {
      if (!this.isEnabled()) {
         return "";
      } else {
         return this.P == LungeSwapModule.h.e && !this.L.isEmpty() ? ClientSupport647.S(this.v.getValue()) + " also triggers " + this.L : this.s;
      }
   }

   @Override
   public void onEnable() {
      this.o$asvoid();
      this.V = mc.field_1724;
      this.e = mc.field_1687;
      this.s = "Ready";
      this.L = "";
      this.g = 0;
      ClientLog.G(
         "LungeSwap",
         "Enabled; mode={}, activation key={}, hold={}, charge after swap={}, swap rule={}, jab delay {}-{}, swap back delay {}-{}, hold interval {}-{} ticks",
         this.o.getValue(),
         this.v.getValue(),
         this.k.getValue(),
         this.f.getValue(),
         this.x.getValue(),
         this.q.getValue().intValue(),
         this.Y.getValue().intValue(),
         this.X.getValue().intValue(),
         this.J.getValue().intValue(),
         this.Z.getValue().intValue(),
         this.c.getValue().intValue()
      );
   }

   @Override
   public void onDisable() {
      this.M(true);
      this.V = null;
      this.e = null;
   }

   private boolean o$asboolean() {
      return this.isInGame()
         && this.V == mc.field_1724
         && this.e == mc.field_1687
         && mc.field_1724.method_5805()
         && !mc.field_1724.method_7325()
         && mc.field_1755 == null
         && (VectorGeometrySupport261.q(mc) || VectorGeometrySupport776.o$asboolean() && VectorGeometrySupport261.x(mc, VectorGeometrySupport776.z.u));
   }

   @Override
   public void onTick() {
      boolean var1 = this.N;
      this.N = false;
      if (--this.g <= 0) {
         this.g = 20;
         this.q();
      }

      if (this.V != mc.field_1724 || this.e != mc.field_1687) {
         this.M(false);
         this.V = mc.field_1724;
         this.e = mc.field_1687;
         this.T = 0;
      }

      if (this.T > 0) {
         this.x();
      }

      if (!this.o$asboolean()) {
         this.M(true);
         this.s = "Paused";
      } else {
         boolean var2 = ClientSupport647.m(mc.method_22683().method_4490(), this.v.getValue());
         boolean var6 = false;
         int var5 = this.M;
         if ((-Integer.signum(var5) >>> 31 ^ 1) == 0 && (!var2 || var1)) {
            this.M = 0;
         }

         label60:
         if (this.P == LungeSwapModule.h.e) {
            if (!var1) {
               if (!this.k.getValue() || !var2) {
                  break label60;
               }

               int var10000 = this.M;
               byte var8 = 1;
               int var7 = this.M;
               this.M = var7 - var8;
               boolean var10 = false;
               int var9 = var10000;
               if (-Integer.signum(var9) >>> 31 != 0) {
                  break label60;
               }
            }

            this.K(var1);
         }

         if (this.P == LungeSwapModule.h.a) {
            this.T$asvoid();
         } else if (this.P == LungeSwapModule.h.B) {
            this.K();
         } else {
            if (this.P == LungeSwapModule.h.X) {
               int var11 = --this.r;
               boolean var4 = false;
               int var3 = var11;
               if (-Integer.signum(var3) >>> 31 == 0) {
                  this.R();
                  if (this.k.getValue() && var2) {
                     this.M = this.A(this.Z, this.c);
                  }

                  this.s = "Ready";
                  return;
               }
            }

            if (this.P == LungeSwapModule.h.e && !ClientSupport647.A(this.v.getValue())) {
               this.s = "Set an Activation Key";
            }
         }
      }
   }

   public static String j(Module var0, int var1, Iterable<Module> var2) {
      if (!ClientSupport647.A(var1)) {
         return "";
      }

      if (var0.getKeyBind() == var1) {
         return "the Lunge Swap toggle";
      }

      for (Module var4 : var2) {
         if (var4 != var0) {
            if (var4.getKeyBind() == var1) {
               return var4.getName();
            }

            for (Setting var6 : var4.getSettings()) {
               if (var6 instanceof ClientSupport589 var7 && var7.getValue() == var1) {
                  return var4.getName();
               }
            }
         }
      }

      return "";
   }

   private void q() {
      BlackListClient var1 = BlackListClient.b();
      int var2 = this.v.getValue();
      String var3 = var1 != null && var1.G() != null ? j(this, var2, var1.G().M()) : "";
      if (!var3.isEmpty() && !var3.equals(this.L)) {
         ClientLog.L(
            "LungeSwap",
            "Activation Key {} is also bound to {}; one press triggers both, and a movement module such as Fly cancels the lunge. Rebind one of them",
            ClientSupport647.S(var2),
            var3
         );
      }

      this.L = var3;
   }

   private void x() {
      class_746 var1 = mc.field_1724;
      this.d = Math.max(this.d, var1.method_18798().method_37267());
      if (--this.T <= 0) {
         int var2 = this.d >= 0.4 ? 1 : 0;
         ClientLog.G(
            "LungeSwap",
            "Jab result: peak horizontal speed {} blocks/tick, moved {} blocks in {} ticks ({})",
            String.format(Locale.ROOT, "%.3f", this.d),
            String.format(Locale.ROOT, "%.2f", var1.method_73189().method_1020(this.z).method_37267()),
            12,
            var2 != 0 ? "lunge push arrived" : "no lunge push; the server refused it or another movement owner replaced it"
         );
         if (this.S && this.f.getValue() && this.x.G("Detect")) {
            String var3 = this.S();
            Boolean var4 = p.get(var3);
            p.put(var3, var2 == 0);
            if (var2 == 0 && !Boolean.TRUE.equals(var4)) {
               ClientLog.G("LungeSwap", "A swap-tick jab did not lunge on {}; later presses there wait for the spear's own charge", var3);
            } else if (var2 != 0 && var4 == null) {
               ClientLog.G("LungeSwap", "{} keeps the charge across a swap; presses there jab in the swap tick", var3);
            }
         }
      }
   }

   private String S() {
      class_642 var1 = mc.method_1558();
      return var1 != null ? var1.field_3761 : (mc.method_1496() ? "singleplayer" : "this server");
   }

   private void K(boolean var1) {
      String var2 = this.T$asString();
      if (var2 != null) {
         this.s = var2;
         if (var1) {
            ClientLog.G("LungeSwap", "Press refused: {}", var2);
         }
      } else if (this.I() == null) {
         this.s = "No Lunge spear in hotbar";
         if (var1) {
            ClientLog.G("LungeSwap", "Press ignored: no Lunge spear in the hotbar");
         }
      } else {
         this.y = mc.field_1724.method_31548().method_67532();
         this.u = mc.field_1724.method_6047().method_7964().getString();
         this.C = mc.field_1724.method_7261(0.0F);
         this.n = A(this.f.getValue(), this.x.getValue(), p.get(this.S()), MinecraftClientSupport749.l());
         this.b = this.O = 0;
         this.m = -1;
         this.Q = "";
         this.l = this.A(this.q, this.Y);
         this.P = LungeSwapModule.h.a;
      }
   }

   private String T$asString() {
      class_746 var1 = mc.field_1724;
      return ClientState694.P(var1.method_7344().method_7586(), var1.method_31549().field_7477, var1.method_5799(), var1.method_5765(), var1.method_6128());
   }

   private ClientState694.o I() {
      class_746 var1 = mc.field_1724;
      class_1799 var2 = var1.method_6047();
      ArrayList<com.blacklistclient.ClientState694.b> var3 = new ArrayList<>();

      for (int var4 = 0; var4 < 9; var4++) {
         int var5 = this.h(var4);
         if (var5 > 0) {
            class_1799 var6 = var1.method_31548().method_5438(var4);
            if (var6.method_45435(this.e.method_45162())) {
               var3.add(
                  new ClientState694.b(
                     var4,
                     X(var1, var6),
                     (Float)var6.method_58695(class_9334.field_63635, 0.0F),
                     var5,
                     var6.method_7963() ? var6.method_7936() - var6.method_7919() : Integer.MAX_VALUE,
                     var6.method_63692(),
                     class_1799.method_7984(var6, var2)
                  )
               );
            }
         }
      }

      return ClientState694.T(var3, var1.method_31548().method_67532(), this.n, ((LivingEntityAccessor065)var1).blacklistAttackStrengthTicker(), var1.method_7279(), this.f());
   }

   private static float X(class_746 var0, class_1799 var1) {
      class_1324 var2 = var0.method_5996(class_5134.field_23723);
      if (var2 == null) {
         return var0.method_7279();
      }

      ArrayList<net.minecraft.class_1322> var3 = new ArrayList<>();

      for (class_1322 var5 : var2.method_6195()) {
         if (!var5.comp_2447().equals(class_1792.field_8001)) {
            var3.add(var5);
         }
      }

      var1.method_57354(class_1304.field_6173, (var1x, var2x) -> {
         if (var1x.equals(class_5134.field_23723)) {
            var3.add(var2x);
         }
      });
      double var10 = var2.method_6201();

      for (class_1322 var9 : var3) {
         if (var9.comp_2450() == class_1323.field_6328) {
            var10 += var9.comp_2449();
         }
      }

      double var6 = var10;

      for (class_1322 var13 : var3) {
         if (var13.comp_2450() == class_1323.field_6330) {
            var6 += var10 * var13.comp_2449();
         }
      }

      for (class_1322 var14 : var3) {
         if (var14.comp_2450() == class_1323.field_6331) {
            var6 *= 1.0 + var14.comp_2449();
         }
      }

      return (float)(1.0 / ((class_1320)var2.method_6198().comp_349()).method_6165(var6) * 20.0);
   }

   private void T$asvoid() {
      ClientState694.o var1 = this.I();
      if (var1 == null) {
         this.o$asvoid();
         this.s = "No Lunge spear in hotbar";
      } else {
         if (this.m < 0) {
            this.m = var1.ticks();
            ClientLog.G(
               "LungeSwap",
               "Press: {} rule, slot {} (Lunge {}) from slot {} ({}, charge {}); {}",
               this.n,
               var1.slot() + 1,
               var1.lunge(),
               this.y + 1,
               this.u,
               j(this.C),
               var1.ticks() == 0 ? (var1.swap() ? "swap and jab now" : "jab now") : "server needs " + var1.ticks() + " more ticks"
            );
         }

         this.D = var1.slot();
         if (this.l > 0) {
            this.l--;
            this.s = "Lunge in " + ClientState694.L(Math.max(this.l + 1, var1.ticks()));
            this.B("Jab Delay");
         } else if (var1.ticks() > 0 && !var1.resets()) {
            this.b++;
            this.s = "Lunge in " + ClientState694.L(var1.ticks());
            this.B("charge");
            if (this.b > this.m + 10 + 2) {
               this.h("the charge never passed");
            }
         } else if (!this.w()) {
            String var2 = this.X();
            if (var2 != null) {
               this.B(var2);
               this.s = "Waiting for " + var2;
               if (++this.O > 10) {
                  this.h(var2);
               }
            } else {
               this.s = "Lunging";
               BooleanControlSupport299.y(this, this::N, () -> this.X() == null && this.P == LungeSwapModule.h.a);
            }
         }
      }
   }

   private boolean w() {
      if (!VectorGeometrySupport776.o$asboolean()) {
         return false;
      }

      VectorGeometrySupport776.B("a Lunge Swap jab");
      this.B("your look");
      this.s = "Lunging";
      return true;
   }

   private String X() {
      if (!this.isRuntimeActive() || !this.o$asboolean()) {
         return "the game";
      } else if (!MinecraftClientSupport376.o(this)) {
         return "the hotbar";
      } else if (!VectorGeometrySupport261.R(mc, mc.field_1724)) {
         return "free hands";
      } else if (this.A() && VectorGeometrySupport261.v(mc) > 0) {
         return "the miss delay";
      } else if (this.T$asString() != null) {
         return "the Lunge conditions";
      } else {
         return this.D >= 0 && this.A(this.D) ? null : "the spear";
      }
   }

   private void B(String var1) {
      if (!var1.equals(this.Q)) {
         this.Q = var1;
         ClientLog.G("LungeSwap", "Jab held by {}", var1);
      }
   }

   private void h(String var1) {
      ClientLog.G("LungeSwap", "Press lapsed after {} ticks, held by {}", this.b + this.O, var1);
      this.M(true);
      this.s = "Lunge blocked by " + var1;
   }

   private void N() {
      ClientState694.o var1 = this.I();
      if (this.P == LungeSwapModule.h.a && var1 != null && (var1.ticks() <= 0 || var1.resets()) && this.X() == null) {
         class_746 var2 = mc.field_1724;
         this.D = var1.slot();
         boolean var3 = var1.swap();
         if (var1.resets()) {
            this.i = ClientState694.U(this.x(this.D), false, this.n, 0, 0.0F, this.f());
            var2.method_31548().method_61496(this.D);
            this.P = LungeSwapModule.h.B;
            this.K = 0;
            this.s = "Charging spear " + ClientState694.L(this.i);
            ClientLog.G("LungeSwap", "Selected spear slot {}; the server restarts its charge, so the jab waits {} ticks", this.D + 1, this.i);
         } else {
            this.E = (var3 && !class_1799.method_7984(var2.method_6047(), var2.method_31548().method_5438(this.D)));
            var2.method_31548().method_61496(this.D);
            this.p(var3);
         }
      }
   }

   private ClientState694.b x(int var1) {
      class_746 var2 = mc.field_1724;
      class_1799 var3 = var2.method_31548().method_5438(var1);
      return new ClientState694.b(var1, X(var2, var3), (Float)var3.method_58695(class_9334.field_63635, 0.0F), this.h(var1), 0, false, false);
   }

   private void K() {
      class_746 var1 = mc.field_1724;
      this.K++;
      if (var1.method_31548().method_67532() == this.D && this.A(this.D)) {
         int var2 = this.i - this.K;
         if (var2 > 0) {
            this.s = "Charging spear " + ClientState694.L(var2);
         } else if (!this.w()) {
            String var3 = this.X();
            if (var3 != null) {
               this.B(var3);
               this.s = "Waiting for " + var3;
               if (++this.O > 10) {
                  ClientLog.G("LungeSwap", "Charged jab lapsed, held by {}", var3);
                  BooleanControlSupport299.p(this);
                  this.R();
                  this.s = "Lunge blocked by " + var3;
               }
            } else {
               BooleanControlSupport299.y(this, () -> {
                  if (this.P == LungeSwapModule.h.B && this.X() == null) {
                     this.p(true);
                  }
               }, () -> this.P == LungeSwapModule.h.B && this.X() == null);
            }
         }
      } else {
         ClientLog.G("LungeSwap", "Charge interrupted after {} ticks: slot {} selected", this.K, var1.method_31548().method_67532() + 1);
         BooleanControlSupport299.p(this);
         this.o$asvoid();
         this.s = "Swap interrupted";
      }
   }

   private void p(boolean var1) {
      class_746 var2 = mc.field_1724;
      class_1799 var3 = var2.method_31548().method_5438(this.D);
      int var4 = var1 && this.P == LungeSwapModule.h.a ? 1 : 0;
      if (var3.method_45435(this.e.method_45162())) {
         mc.field_1761.method_75407((class_12125)var3.method_58694(class_9334.field_63631));
         var2.method_6104(class_1268.field_5808);
         this.s = "Lunged";
         this.T = 12;
         this.d = 0.0;
         this.z = var2.method_73189();
         this.S = (var4 != 0 && this.E);
      } else {
         this.s = "Spear not enabled here";
      }

      int var5 = this.b + this.O + this.K;
      this.P = LungeSwapModule.h.X;
      this.r = this.A(this.X, this.J);
      ClientLog.G(
         "LungeSwap",
         "{}: {} {} rule, slot {} ({}, charge {}) to spear slot {} (Lunge {}) {} ticks after the press{}; food {}, ground {}, sprint {}",
         this.s,
         this.o.getValue(),
         this.n,
         this.y + 1,
         this.u,
         j(this.C),
         this.D + 1,
         this.h(this.D),
         var5,
         var4 != 0 ? ", swapped in the jab tick" : (var1 ? ", spear charged after the swap" : ", spear already held"),
         var2.method_7344().method_7586(),
         var2.method_24828(),
         var2.method_5624()
      );
      if (this.r > 1) {
         ClientLog.G("LungeSwap", "Swap back in {} ticks", this.r);
      }
   }

   private void R() {
      class_746 var1 = getMc() == null ? null : mc.field_1724;
      if (var1 != null && var1 == this.V && var1.method_73183() == this.e) {
         int var2 = J(this.t(), this.F.getValue(), this.a.getValue().intValue() - 1, this.y, var1.method_31548().method_67532(), this.D);
         if (var2 >= 0) {
            var1.method_31548().method_61496(var2);
         }
      }

      this.o$asvoid();
   }

   private void M(boolean var1) {
      BooleanControlSupport299.p(this);
      if (this.P != LungeSwapModule.h.e) {
         ClientLog.G("LungeSwap", "Cancelled at {}; restore={}, status {}", this.P, var1, this.s);
      }

      if (!var1 || this.P != LungeSwapModule.h.X && this.P != LungeSwapModule.h.B) {
         this.o$asvoid();
      } else {
         this.R();
      }
   }

   private void o$asvoid() {
      this.P = LungeSwapModule.h.e;
      this.E = false;
      this.y = this.D = -1;
      this.l = this.r = 0;
      this.b = this.O = this.K = this.i = 0;
      this.m = -1;
      this.N = false;
      this.Q = "";
   }

   private boolean A(int var1) {
      return this.h(var1) > 0;
   }

   private int h(int var1) {
      if (var1 >= 0 && var1 < 9 && mc.field_1724 != null && mc.field_1687 != null) {
         class_1799 var2 = mc.field_1724.method_31548().method_5438(var1);
         if (!var2.method_57826(class_9334.field_63631)) {
            return 0;
         }

         var var3 = mc.field_1687.method_30349().method_30530(class_7924.field_41265).method_46746(class_1893.field_63420);
         return var3.<Integer>map(var1x -> class_1890.method_8225(var1x, var2)).orElse(0);
      } else {
         return 0;
      }
   }

   private static String j(double var0) {
      return String.format(Locale.ROOT, "%.2f", var0);
   }

   public enum h {
      e,
      a,
      B,
      X;
   }
}
