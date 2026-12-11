package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.HitboxContract;

public final class HitboxKernel implements HitboxContract {
   public static int a;
   public static boolean b;

   @Override
   public double margin(double var1) {
      return Math.clamp(var1, 0.0, 2.0);
   }
}
