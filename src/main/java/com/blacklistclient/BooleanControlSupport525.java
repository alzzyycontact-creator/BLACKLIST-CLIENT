package com.blacklistclient;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.class_332;

public final class BooleanControlSupport525 extends GuiDrawingSupport533 {
   private final String U;
   private final BooleanSupplier J;
   private final boolean p;
   private final boolean S;

   public BooleanControlSupport525(String var1) {
      this(var1, () -> true);
   }

   public BooleanControlSupport525(String var1, BooleanSupplier var2) {
      this(var1, var2, false);
   }

   public BooleanControlSupport525(String var1, BooleanSupplier var2, boolean var3) {
      this(var1, var2, var3, false);
   }

   private BooleanControlSupport525(String var1, BooleanSupplier var2, boolean var3, boolean var4) {
      this.U = var1;
      this.J = var2;
      this.p = var3;
      this.S = var4;
      this.w = var3 ? 16 : (var4 ? 26 : 22);
      this.N = false;
   }

   public static BooleanControlSupport525 q(String var0) {
      return new BooleanControlSupport525(var0, () -> true, false, true);
   }

   public boolean H() {
      return this.J.getAsBoolean();
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      if (this.I) {
         if (this.S) {
            GuiDrawingSupport746.c var9 = GuiDrawingSupport746.c.t;
            String var10 = GuiDrawingSupport746.X(this.U.toUpperCase(Locale.ROOT), this.d - 48, var9);
            int var11 = GuiDrawingSupport746.C(var10, var9);
            int var12 = this.D + (this.d - var11) / 2;
            int var8 = this.g + 11;
            GuiDrawingSupport746.X(var1, var10, var12, var8 - var9.b() / 2, ClientData346.t, var9);
            GuiDrawingSupport414.q(var1, this.D + 4, var8, var12 - 8 - (this.D + 4), false, ClientData346.o);
            GuiDrawingSupport414.q(var1, var12 + var11 + 8, var8, this.D + this.d - 4 - (var12 + var11 + 8), false, ClientData346.o);
         } else if (this.p) {
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.U, this.d, GuiDrawingSupport746.c.E), this.D, this.g + 3, ClientData346.H, GuiDrawingSupport746.c.E);
         } else {
            GuiDrawingSupport746.c var4 = GuiDrawingSupport746.c.H;
            String var5 = GuiDrawingSupport746.X(this.U.toUpperCase(Locale.ROOT), this.d - 8, var4);
            int var6 = this.g + this.w - var4.b() - 2;
            GuiDrawingSupport746.X(var1, var5, this.D + 4, var6, ClientData346.t, var4);
            if (ClientData346.d()) {
               int var7 = this.D + 4 + GuiDrawingSupport746.C(var5, var4) + 6;
               GuiDrawingSupport414.q(var1, var7, var6 + var4.b() / 2, this.D + this.d - 4 - var7, false, ClientData346.o);
            }
         }
      }
   }
}
