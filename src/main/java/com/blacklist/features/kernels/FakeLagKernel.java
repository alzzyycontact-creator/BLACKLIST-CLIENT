package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FakeLagContract;

public final class FakeLagKernel implements FakeLagContract {
   public static int a;
   public static boolean b;

   @Override
   public int ticks(int var1) {
      return Math.clamp((long)((var1 + 49) / 50), 1, 20);
   }
}
