package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AntiGhostBlockContract;

public final class AntiGhostBlockKernel implements AntiGhostBlockContract {
   public static int a;
   public static boolean b;

   @Override
   public long timeoutNanos(long var1) {
      return Math.max(2000L, Math.max(0L, var1) * 3L + 500L) * 1000000L;
   }
}
