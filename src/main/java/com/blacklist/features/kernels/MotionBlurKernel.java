package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.MotionBlurContract;

public final class MotionBlurKernel implements MotionBlurContract {
   public static int a;
   public static boolean b;

   @Override
   public float retention(double var1, boolean var3, double var4, double var6) {
      double var8 = Math.clamp(var1 / 100.0, 0.05, 0.95);
      if (var3 && var4 > 0.0) {
         var8 = Math.pow(var8, var4 * 60.0);
      }

      return (float)Math.clamp(var8 * var6, 0.0, 0.97);
   }
}
