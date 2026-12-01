package com.blacklistclient.module;

import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientData683;
import com.blacklistclient.ClientData821;
import net.minecraft.class_11890;
import net.minecraft.class_1657;
import net.minecraft.class_310;

public final class HeadlessKorbloxModule extends Module {
   public static final int d = -14935272;
   public static final int m = -10178636;
   private static HeadlessKorbloxModule a;
   public final BooleanSetting w = this.addSetting(new BooleanSetting("Self", "Wear it on your own player", true));
   public final BooleanSetting u = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; only you see it", false));
   public final BooleanSetting N = this.addSetting(new BooleanSetting("Headless", "Hide the head and hat layer like Roblox's Headless Horseman", true));
   public final BooleanSetting x = this.addSetting(
      new BooleanSetting("Hide Helmets", "Also hide helmets, carved pumpkins and skulls so no head shows; off lets them float like Roblox hats", true)
   );
   public final BooleanSetting z = this.addSetting(new BooleanSetting("Korblox", "Swap a leg for the Korblox Deathspeaker bone spike", true));
   public final ChoiceSetting c = this.addSetting(new ChoiceSetting("Leg", "Which leg becomes the bone spike; Roblox's is the right", "Right", "Right", "Left", "Both"));
   public final NumericSetting i = this.addSetting(
      new NumericSetting("Length", "Spike length; 1 matches the Roblox leg, the longest reaches the foot", 1.0, 0.6, Math.floor(ClientData683.D() * 20.0) / 20.0, 0.05)
   );
   public final NumericSetting G = this.addSetting(new NumericSetting("Thickness", "Spike and hip knob width", 1.0, 0.6, 1.5, 0.05));
   public final ClientSupport572 s = this.addSetting(new ClientSupport572("Hip Color", "Color at the hip knob", -14935272));
   public final ClientSupport572 W = this.addSetting(new ClientSupport572("Tip Color", "Color the bone fades to at its point", -10178636));
   public final NumericSetting H = this.addSetting(new NumericSetting("Tip Glow", "How brightly the point glows in the dark", 0.3, 0.0, 1.0, 0.05));
   private ClientData821 b;

   public HeadlessKorbloxModule() {
      super("Headless Korblox", "Go headless and swap a leg for the Korblox bone spike, like the Roblox combo", Category.VISUALS, -1);
      a = this;
      this.x.O(this.N::getValue);

      for (Setting var4 : new Setting[]{this.c, this.i, this.G, this.s, this.W, this.H}) {
         var4.O(this.z::getValue);
      }

      this.N.a(var0 -> ClientLog.G("Headless", "Headless={}", var0));
      this.x.a(var0 -> ClientLog.G("Headless", "Hide Helmets={}", var0));
      this.z.a(var0 -> ClientLog.G("Korblox", "Korblox={}", var0));
   }

   public static HeadlessKorbloxModule e() {
      return a;
   }

   @Override
   public void onEnable() {
      ClientLog.G(
         "Headless",
         "Enabled; headless={}, hideHelmets={}, korblox={}, leg={}, self={}, others={}",
         this.N.getValue(),
         this.x.getValue(),
         this.z.getValue(),
         this.c.getValue(),
         this.w.getValue(),
         this.u.getValue()
      );
   }

   public int o(class_11890 var1) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.N.getValue() && this.H(var1)) {
            return this.x.getValue() ? 2 : 1;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public ClientData821 n(class_11890 var1) {
      if (this.isEnabled()) {
         return this.isRuntimeActive() && this.z.getValue() && this.H(var1) ? this.J() : null;
      } else {
         return null;
      }
   }

   public boolean s() {
      return !this.isEnabled() ? false : this.isOperational() && this.w.getValue() && this.N.getValue();
   }

   public ClientData821 w() {
      if (this.isEnabled()) {
         return this.isOperational() && this.w.getValue() && this.z.getValue() ? this.J() : null;
      } else {
         return null;
      }
   }

   private boolean H(class_11890 var1) {
      class_310 var2 = getMc();
      return var2 != null && var1 == var2.field_1724 ? this.w.getValue() : this.u.getValue() && var1 instanceof class_1657 var3 && !var3.method_7325();
   }

   private ClientData821 J() {
      int var1 = this.c.G("Both") ? 3 : (this.c.G("Left") ? 2 : 1);
      int var2 = this.s.getValue();
      int var3 = this.W.getValue();
      float var4 = this.H.getValue().floatValue();
      float var5 = this.i.getValue().floatValue();
      float var6 = this.G.getValue().floatValue();
      ClientData821 var7 = this.b;
      if (var7 == null
         || var7.legs() != var1
         || var7.hip() != var2
         || var7.tip() != var3
         || var7.glow() != var4
         || var7.length() != var5
         || var7.thickness() != var6) {
         this.b = var7 = new ClientData821(var1, var2, var3, var4, var5, var6);
      }

      return var7;
   }
}
