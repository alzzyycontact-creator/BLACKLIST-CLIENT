package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.KnockbackDelayContract;

public final class KnockbackDelayKernel implements KnockbackDelayContract {
   public static int a;
   public static boolean b;

   @Override
   public int ticks(double var1, double var3, double var5) {
      double var7 = Math.min(var1, var3);
      double var9 = var7 + Math.abs(var3 - var1) * Math.clamp(var5, 0.0, 1.0);
      return (int)Math.ceil(Math.clamp(var9, 0.0, 1000.0) / 50.0);
   }
}
