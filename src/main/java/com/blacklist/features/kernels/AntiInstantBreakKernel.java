package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AntiInstantBreakContract;

public final class AntiInstantBreakKernel implements AntiInstantBreakContract {
   public static int a;
   public static boolean b;

   @Override
   public float limit(float var1, float var2) {
      return Math.min(var1, Math.max(0.1F, Math.min(0.95F, var2)));
   }
}
