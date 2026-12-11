package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StepContract;

public final class SpeedMineKernel implements StepContract {
   public static int a;
   public static boolean b;

   @Override
   public double apply(double var1, double var3) {
      return Math.max(0.0, var3) * 20.0;
   }
}
