package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StepContract;

public final class FastEatKernel implements StepContract {
   public static int a;
   public static boolean b;

   @Override
   public double apply(double var1, double var3) {
      return Math.min(var1, Math.max(1.0, var3));
   }
}
