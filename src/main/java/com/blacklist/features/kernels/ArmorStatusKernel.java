package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ArmorStatusContract;
import com.blacklist.loader.contracts.ArmorStatusContract.WidthData;

public final class ArmorStatusKernel implements ArmorStatusContract {
   public static int a;
   public static boolean b;

   @Override
   public WidthData layout(boolean var1, String var2, float var3, int var4, boolean var5, float var6) {
      boolean var7 = var2.startsWith("Bar");
      boolean var8 = !var2.equals("Bar");
      if (var4 == 0) {
         return new WidthData(120.0F, 0.0F, 0.0F, var1, var7, var8);
      } else if (var1) {
         float var10 = Math.max(var7 ? 46.0F : 0.0F, var8 ? var6 : 0.0F);
         return new WidthData(56.0F + var10, 10 + var4 * 36, 0.0F, true, var7, var8);
      } else {
         float var9 = Math.max(var8 ? 34.0F : 28.0F, var3 + 2.0F);
         return new WidthData(
            14.0F + var4 * var9 + (var5 ? 11 : 0),
            10.0F + var3 + (var7 ? 7 : 2) + (var8 ? 14 : 0),
            var9,
            false,
            var7,
            var8
         );
      }
   }

   @Override
   public float fraction(int var1, int var2) {
      return 1.0F - (float)var2 / Math.max(1, var1);
   }

   @Override
   public String label(String var1, int var2, int var3) {
      return var1.equals("Remaining")
         ? Integer.toString(var2 - var3)
         : Math.round(this.fraction(var2, var3) * 100.0F) + "%";
   }
}
