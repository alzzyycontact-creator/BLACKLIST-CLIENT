package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.LumaContract;

public final class LumaKernel implements LumaContract {
   public static int a;
   public static boolean b;

   @Override
   public int mix(int var1, int var2, float var3) {
      int var4 = Math.round(k(var3, var1 >> 16 & 0xFF, var2 >> 16 & 0xFF));
      int var5 = Math.round(k(var3, var1 >> 8 & 0xFF, var2 >> 8 & 0xFF));
      int var6 = Math.round(k(var3, var1 & 0xFF, var2 & 0xFF));
      return 0xFF000000 | var4 << 16 | var5 << 8 | var6;
   }

   private static float k(float var0, float var1, float var2) {
      return var1 + var0 * (var2 - var1);
   }
}
