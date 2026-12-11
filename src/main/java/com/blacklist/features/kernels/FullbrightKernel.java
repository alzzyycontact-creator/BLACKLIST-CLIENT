package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FullbrightContract;

public final class FullbrightKernel implements FullbrightContract {
   public static int a;
   public static boolean b;

   @Override
   public double blend(double var1, double var3, float var5) {
      float var6 = var5 * var5 * (3.0F - 2.0F * var5);
      return var1 + (var3 - var1) * var6;
   }
}
