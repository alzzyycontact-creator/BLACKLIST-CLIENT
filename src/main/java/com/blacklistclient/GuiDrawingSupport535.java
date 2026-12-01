package com.blacklistclient;

import com.blacklistclient.module.Module;
import net.minecraft.class_332;

final class GuiDrawingSupport535 extends GuiDrawingSupport533 {
   private final String G;
   private final Module x;
   private final ClientState615 r;

   GuiDrawingSupport535(String var1, Module var2) {
      this.G = var1;
      this.x = var2;
      this.w = 26;
      this.r = new ClientState615(var2.isEnabled() ? 1.0 : 0.0);
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      String var4 = this.G.isEmpty() ? (this.x.isEnabled() ? "Enabled" : "Disabled") : this.G;
      double var5 = this.r.a(this.x.isEnabled() ? 1.0 : 0.0, 180);
      int var7 = AwtGeometrySupport329.W(ClientData346.t, ClientData515.readableAccent(ClientData346.P(this.D), ClientData346.d), var5);
      GuiDrawingSupport746.c var8 = GuiDrawingSupport746.c.M;
      GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(var4, this.d - 38, var8), this.D + 4, this.g + (this.w - var8.b()) / 2, var7, var8);
      GuiDrawingSupport601.s(var1, this.D + this.d - 28, this.g + (this.w - 13) / 2, var5);
      if (this.M && this.q) {
         GuiDrawingSupport601.C(var1, this.D + this.d - 28, this.g + (this.w - 13) / 2, 24, 13, 6);
      }
   }

   @Override
   public boolean click(double var1, double var3, int var5) {
      if (var5 == 0 && this.contains(var1, var3)) {
         this.o();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int var1) {
      if (this.I && this.N && this.M && (var1 == 257 || var1 == 32)) {
         this.o();
         return true;
      } else {
         return false;
      }
   }

   private void o() {
      this.x.toggle();
      MinecraftClientSupport282.b(this.x.isEnabled() ? MinecraftClientSupport282.d.d : MinecraftClientSupport282.d.n);
   }
}
