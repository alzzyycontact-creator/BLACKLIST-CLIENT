package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.HoleEspContract;

public final class HoleEspKernel implements HoleEspContract {
   public static int a;
   public static boolean b;

   @Override
   public int opacity(int var1, double var2, boolean var4, double var5, double var7) {
      double var9 = var4 ? 0.9 + 0.1 * Math.sin(var5 * 2.15 + var7 * Math.PI * 2.0) : 1.0;
      return (int)Math.round(var1 * var2 * var9);
   }
}
