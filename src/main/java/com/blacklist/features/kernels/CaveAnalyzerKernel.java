package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CaveAnalyzerContract;

public final class CaveAnalyzerKernel implements CaveAnalyzerContract {
   public static int a;
   public static boolean b;

   @Override
   public float opacityAt(double var1, float var3) {
      if (var3 <= 0.0F) {
         return 0.0F;
      } else {
         float var4 = (float)var1;
         return k((var4 - 5.0F) / 7.0F) * (1.0F - k((var4 - var3 * 0.8F) / (var3 * 0.2F)));
      }
   }

   private static float k(float var0) {
      var0 = Math.clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }
}
