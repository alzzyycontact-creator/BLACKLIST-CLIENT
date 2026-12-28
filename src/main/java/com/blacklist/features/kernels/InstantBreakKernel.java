package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StepContract;

public final class InstantBreakKernel implements StepContract {
   public static int a;
   public static boolean b;

   @Override
   public double apply(double var1, double var3) {
      return 1024.0;
   }
}
