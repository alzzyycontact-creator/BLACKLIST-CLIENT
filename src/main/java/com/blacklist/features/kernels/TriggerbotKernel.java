package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.TriggerbotContract;

public final class TriggerbotKernel implements TriggerbotContract {
   public static int a;
   public static boolean b;

   @Override
   public double limit(double var1, double var3) {
      return Math.min(var1, var3);
   }
}
