package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AirJumpContract;

public final class HighJumpKernel implements AirJumpContract {
   public static int a;
   public static boolean b;

   @Override
   public void apply(double[] var1, double var2, double var4, double var6, double var8) {
      var1[1] = var6;
   }
}
