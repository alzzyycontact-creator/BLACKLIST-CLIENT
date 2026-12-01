package com.blacklistclient;

import net.minecraft.class_332;

public final class GuiDrawingSupport530 extends GuiDrawingSupport533 {
   private final String e;
   private final String G;

   public GuiDrawingSupport530(String var1, String var2) {
      this.e = var1;
      this.G = var2;
      this.N = false;
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      if (ClientData346.d()) {
         GuiDrawingSupport601.N(var1, this.D, this.g, this.d, this.w, ClientData346.U, ClientData346.M, 0.6);
      } else {
         GuiDrawingSupport601.W(var1, this.D, this.g, this.d, this.w, 6, ClientData346.M, 0.3);
      }

      GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.e, this.d - 20, GuiDrawingSupport746.c.e), this.D + 10, this.g + 8, ClientData346.H, GuiDrawingSupport746.c.e);
      GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.G, this.d - 20, GuiDrawingSupport746.c.M), this.D + 10, this.g + 21, ClientData346.PH, GuiDrawingSupport746.c.M);
   }
}
