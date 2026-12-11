package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.TunnelBaseFinderContract;

public final class TunnelBaseFinderKernel implements TunnelBaseFinderContract {
   public static int a;
   public static boolean b;

   @Override
   public int capacity(int var1) {
      return Math.clamp((long)var1, 1, 256);
   }
}
