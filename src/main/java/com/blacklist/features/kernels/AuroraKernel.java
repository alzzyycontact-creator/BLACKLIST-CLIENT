package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AuroraContract;

public final class AuroraKernel implements AuroraContract {
   public static int a;
   public static boolean b;

   @Override
   public int tint(int[] var1, double var2, float var4) {
      double var5 = (var2 - Math.floor(var2)) * var1.length;
      int var7 = var1[(int)var5];
      int var8 = var1[((int)var5 + 1) % var1.length];
      double var9 = var5 - (int)var5;
      var9 = var9 * var9 * (3.0 - 2.0 * var9);
      int var11 = (int)((var7 >> 16 & 0xFF) * (1.0 - var9) + (var8 >> 16 & 0xFF) * var9);
      int var12 = (int)((var7 >> 8 & 0xFF) * (1.0 - var9) + (var8 >> 8 & 0xFF) * var9);
      int var13 = (int)((var7 & 0xFF) * (1.0 - var9) + (var8 & 0xFF) * var9);
      return Math.clamp((long)Math.round(var4 * 255.0F), 0, 255) << 24 | var11 << 16 | var12 << 8 | var13;
   }
}
