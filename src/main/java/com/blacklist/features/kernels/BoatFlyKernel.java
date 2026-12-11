package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.BoatFlyContract;

public final class BoatFlyKernel implements BoatFlyContract {
   public static int a;
   public static boolean b;

   @Override
   public double velocity(double var1, double var3) {
      return Math.clamp(var1, -1.0, 1.0) * var3 / 20.0;
   }
}
