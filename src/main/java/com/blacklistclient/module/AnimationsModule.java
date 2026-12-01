package com.blacklistclient.module;

import com.google.gson.JsonObject;
import com.blacklistclient.ClientSupport276;
import com.blacklistclient.ClientSupport333;
import com.blacklistclient.ClientLog;
import com.blacklistclient.JsonConfigurationSupport624;
import com.blacklistclient.ClientSupport628;
import com.blacklistclient.ClientData760;
import java.util.List;
import net.minecraft.class_1306;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_7833;

public class AnimationsModule extends Module {
   private final ChoiceSetting g = this.addSetting(new ChoiceSetting("Swing", "Swing preset", "Module 6", ClientData760.K) {
      @Override
      public String getDisplayName() {
         return "Mode";
      }

      @Override
      public void setValue(String var1) {
         super.setValue(AnimationsModule.q(var1));
      }
   });
   private final BooleanSetting j = this.H("Only with aura", "Use swing presets while Kill Aura has a target", false);
   private final NumericSetting I = this.B("Legacy Strength", "Classic preset strength", 20.0, 20.0, 75.0, 0.1);
   private final NumericSetting H = this.B("Swing Strength", "Preset movement strength", 8.0, 1.0, 10.0, 0.1);
   private final NumericSetting Y = this.B("Angle", "Module 2 and Module 4 angle", 100.0, 0.0, 360.0, 1.0);
   private final NumericSetting o = this.B("Turn", "Shift and Break turn", 0.0, -90.0, 90.0, 0.5);
   private final NumericSetting w = this.B("Down Strength", "Additional downward swing movement", 0.0, 0.0, 1.0, 0.05);
   private final NumericSetting p = this.B("Distance", "Preset depth", 0.25, 0.0, 0.8, 0.01);
   private final BooleanSetting s = this.H("Smooth Motion", "Ease swing progress", true);
   private final NumericSetting R = this.B("Smooth Amount", "Blend cubic easing", 0.65, 0.0, 1.0, 0.05);
   private final NumericSetting G = this.B("Motion Curve", "Progress curve exponent", 1.0, 0.45, 2.5, 0.05);
   private final BooleanSetting P = this.H("Item 360", "Continuously rotate held items", false);
   private final ChoiceSetting Z = this.addSetting(new ChoiceSetting("Spin Axis", "Continuous spin axis", "X", "X", "Y", "Z"));
   private final NumericSetting h = this.B("Spin Speed", "Continuous spin speed", 3.6, 0.2, 12.0, 0.1);
   private final BooleanSetting J = this.H("Slow", "Override local hand swing duration", false);
   private final NumericSetting T = this.B("Speed", "Swing duration in ticks", 12.0, 1.0, 50.0, 1.0);
   private final ClientData760.s n = new ClientData760.s();
   private Object a;
   private Object t;
   private final ClientSupport276 A = new ClientSupport276();
   private static AnimationsModule r;
   public static int C;
   private static final String[] b;

   public AnimationsModule() {
      super("Animations", "Customize swing presets and held-item spin", Category.VISUALS, -1);
      r = this;
      this.I.O(() -> this.g.G("Mode 2") || this.g.G("Mode 3") || this.g.G("Mode 4"));
      this.H.O(() -> {
         return (((switch ((String)this.g.getValue()) {
            case "Module 1", "Module 2", "Module 3", "Module 4", "Module 6", "Module 7", "Shift", "Break", "Lunge", "Spear", "Jelly", "Shake" -> 1;
            default -> 0;
         })) != 0);
      });
      this.w.O(() -> {
         return (((switch ((String)this.g.getValue()) {
            case "Mode 1", "Mode 2", "Mode 3", "Mode 4", "Mode 5", "Module 8" -> 0;
            default -> 1;
         })) != 0);
      });
      this.p.O(() -> {
         return (((switch ((String)this.g.getValue()) {
            case "Module 2", "Module 4", "Slant", "Triangle", "Shift", "Break", "Lunge", "Spear", "Down", "Jelly", "Shake" -> 1;
            default -> 0;
         })) != 0);
      });
      this.Y.O(() -> this.g.G("Module 2") || this.g.G("Module 4"));
      this.o.O(() -> this.g.G("Shift") || this.g.G("Break"));
      this.R.O(this.s::getValue);
      this.Z.O(this.P::getValue);
      this.h.O(this.P::getValue);
      this.T.O(this.J::getValue);
      this.g.a(var1 -> this.n.T());
      this.B("Duration", "Retained legacy value", 1.0, 0.25, 3.0, 0.05).O(() -> false);
      this.B("Strength", "Retained legacy value", 1.0, 0.0, 3.0, 0.05).O(() -> false);
      this.H("Only During Swing", "Retained legacy value", false).O(() -> false);
      this.H("Equip Motion", "Retained legacy value", false).O(() -> false);
      this.H("Animate Offhand", "Retained legacy value", false).O(() -> false);
   }

   private NumericSetting B(String var1, String var2, double var3, double var5, double var7, double var9) {
      return this.addSetting(new NumericSetting(var1, var2, var3, var5, var7, var9));
   }

   private BooleanSetting H(String var1, String var2, boolean var3) {
      return this.addSetting(new BooleanSetting(var1, var2, var3));
   }

   public static AnimationsModule W() {
      return r;
   }

   public List<Setting<?>> O$asList() {
      return List.of(this.g, this.j, this.I, this.H, this.Y, this.o, this.w, this.p, this.s, this.J, this.T);
   }

   public List<Setting<?>> T() {
      return List.of(this.R, this.G, this.P, this.Z, this.h);
   }

   @Override
   public String getDisplayName() {
      return "SwingAnimation";
   }

   public String c() {
      return this.g.getValue();
   }

   private boolean g() {
      AuraModule var1 = AuraModule.R();
      return var1 != null && var1.B$asclass_1309() != null;
   }

   public boolean A(class_1306 var1) {
      if (!this.isEnabled()) {
         return false;
      }

      class_746 var2 = getMc().field_1724;
      return this.isRuntimeActive() && var2 != null && var2.method_6068() == var1;
   }

   public boolean a(class_1306 var1) {
      return !this.isEnabled() ? false : this.A(var1) && (!this.j.getValue() || this.g());
   }

   public boolean q() {
      return false;
   }

   public boolean F() {
      return this.isEnabled() ? this.J.getValue() : false;
   }

   public int h(int var1) {
      if (this.isEnabled()) {
         return this.J.getValue() ? this.T.getValue().intValue() : var1;
      } else {
         return var1;
      }
   }

   private void O$asvoid() {
      class_310 var1 = getMc();
      if (this.a != var1.field_1724 || this.t != var1.field_1687) {
         this.n.T();
         this.A.K();
         this.a = var1.field_1724;
         this.t = var1.field_1687;
      }
   }

   public void b(class_4587 var1, class_1306 var2, float var3) {
      if (this.isEnabled()) {
         this.O$asvoid();
         ClientData760.m(
            var1,
            this.g.getValue(),
            var2 == class_1306.field_6182,
            var3,
            new ClientData760.v(
               this.I.getValue().floatValue(),
               this.H.getValue().floatValue(),
               this.Y.getValue().floatValue(),
               this.o.getValue().floatValue(),
               this.w.getValue().floatValue(),
               this.p.getValue().floatValue(),
               this.s.getValue(),
               this.R.getValue().floatValue(),
               this.G.getValue().floatValue()
            ),
            this.n
         );
      }
   }

   public void g(class_4587 var1) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.P.getValue()) {
            this.O$asvoid();
            float var2 = (float)Math.toDegrees(this.A.u(ClientSupport628.x(), this.h.getValue() / 4.0) % (Math.PI * 2));

            ClientSupport333.W(var1, switch ((String)this.Z.getValue()) {
               case "Y" -> class_7833.field_40716.rotationDegrees(var2);
               case "Z" -> class_7833.field_40718.rotationDegrees(var2);
               default -> class_7833.field_40714.rotationDegrees(var2);
            });
         }
      }
   }

   @Override
   public void onEnable() {
      this.y();
      ClientLog.G("SwingAnimation", "Activated preset {}", this.g.getValue());
   }

   @Override
   public void onDisable() {
      this.y();
      ClientLog.G("SwingAnimation", "Cleared swing cycle and item spin state");
   }

   private void y() {
      this.n.T();
      this.a = this.t = null;
      this.A.K();
   }

   public static String q(String var0) {
      String var2 = var0;
      byte var3 = -1;
      int var1 = EmotesModule.X;
      switch (var2.hashCode()) {
         case -1955878649:
            String[] var4 = b;
            if (!var2.equals(var4[1])) {
               break;
            }

            var3 = 0;
            if (var1 == 0) {
               break;
            }

            JsonConfigurationSupport624.F = !(JsonConfigurationSupport624.F);
         case -1085510111:
            String[] var5 = b;
            if (!var2.equals(var5[11])) {
               break;
            }

            var3 = 1;
            if (var1 == 0) {
               break;
            }
         case 2433880:
            String[] var6 = b;
            if (!var2.equals(var6[6])) {
               break;
            }

            var3 = 2;
            if (var1 == 0) {
               break;
            }
         case 80301850:
            String[] var7 = b;
            if (!var2.equals(var7[2])) {
               break;
            }

            var3 = 3;
            if (var1 == 0) {
               break;
            }
         case -1814666802:
            String[] var8 = b;
            if (!var2.equals(var8[4])) {
               break;
            }

            var3 = 4;
            if (var1 == 0) {
               break;
            }
         case 79367:
            String[] var9 = b;
            if (!var2.equals(var9[12])) {
               break;
            }

            var3 = 5;
            if (var1 == 0) {
               break;
            }
         case -138073504:
            String[] var10 = b;
            if (!var2.equals(var10[8])) {
               break;
            }

            var3 = 6;
            if (var1 == 0) {
               break;
            }
         case 81225479:
            String[] var11 = b;
            if (!var2.equals(var11[10])) {
               break;
            }

            var3 = 7;
            if (var1 == 0) {
               break;
            }
         case 2583650:
            String[] var12 = b;
            if (var2.equals(var12[9])) {
               var3 = 8;
            }
      }
      return switch (var3) {
         case 0, 1, 2 -> {
            String[] var17 = b;
            yield var17[13];
         }
         case 3 -> {
            String[] var16 = b;
            yield var16[3];
         }
         case 4, 5 -> {
            String[] var15 = b;
            yield var15[7];
         }
         case 6 -> {
            String[] var14 = b;
            yield var14[0];
         }
         case 7 -> {
            String[] var13 = b;
            yield var13[5];
         }
         case 8 -> b[14];
         default -> var0;
      };
   }

   public static void o(JsonObject var0) {
      if (var0.has("Swing") && var0.get("Swing").isJsonPrimitive() && var0.getAsJsonPrimitive("Swing").isString()) {
         var0.addProperty("Swing", q(var0.get("Swing").getAsString()));
      }

      if (var0.has("Swing Speed")) {
         if (!var0.has("Duration")) {
            try {
               double var1 = var0.get("Swing Speed").getAsDouble();
               if (Double.isFinite(var1)) {
                  var0.addProperty("Duration", Math.clamp(var1 / 6.0, 0.25, 3.0));
               }
            } catch (RuntimeException var3) {
            }
         }

         var0.remove("Swing Speed");
      }
   }
   static {
      String[] var5 = new String[15];
      int var3 = 0;
      String var2 = "i\fA~j*\u0006j\fWv+u\u0005w\u0014Lk/\u0006i\fA~j+\u0006w\u000eJt>q\u0006i\fA~j-\u0004j\fK~\bi\fAn&|@\u0012\bw\u000eJt>q@\u0016\u0004w\u0013Lu\u0005p\u0014Lh>\u0007`\u0006Cz?u\u0014\u0003k\u000fA";
      int var4 = "i\fA~j*\u0006j\fWv+u\u0005w\u0014Lk/\u0006i\fA~j+\u0006w\u000eJt>q\u0006i\fA~j-\u0004j\fK~\bi\fAn&|@\u0012\bw\u000eJt>q@\u0016\u0004w\u0013Lu\u0005p\u0014Lh>\u0007`\u0006Cz?u\u0014\u0003k\u000fA"
         .length();
      char var1 = 6;
      int var7 = -1;

      label24:
      while (true) {
         String var10000 = var2.substring(++var7, var7 + var1);
         byte var10001 = -1;

         while (true) {
            String var12 = a(a(var10000));
            switch (var10001) {
               case 0:
                  var5[var3++] = var12;
                  if ((var7 += var1) >= var4) {
                     b = var5;
                     break label24;
                  }

                  var1 = var2.charAt(var7);
                  break;
               default:
                  var5[var3++] = var12;
                  if ((var7 += var1) < var4) {
                     var1 = var2.charAt(var7);
                     continue label24;
                  }

                  var2 = "i\fA~j(\u0006i\fA~j,";
                  var4 = "i\fA~j(\u0006i\fA~j,".length();
                  var1 = 6;
                  var7 = -1;
            }

            var10000 = var2.substring(++var7, var7 + var1);
            var10001 = 0;
         }
      }
   }

   // $VF: synthetic method
   private static char[] a(String var0) {
      char[] var10000 = var0.toCharArray();
      if (var10000.length < 2) {
         var10000[0] = (char)(var10000[0] ^ 96);
      }

      return var10000;
   }

   // $VF: synthetic method
   private static String a(char[] var0) {
      int var10002 = var0.length;
      char[] var10001 = var0;
      int var10000 = var10002;

      for (int var1 = 0; var10000 > var1; var1++) {
         var10001[var1] = (char)(var10001[var1] ^ switch (var1 % 7) {
            case 0 -> 36;
            case 1 -> 99;
            case 2 -> 37;
            case 3 -> 27;
            case 4 -> 74;
            case 5 -> 25;
            default -> 96;
         });
      }

      return new String(var10001).intern();
   }
}
