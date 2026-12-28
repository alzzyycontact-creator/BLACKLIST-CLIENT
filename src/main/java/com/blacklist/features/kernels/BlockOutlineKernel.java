package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.BlockOutlineContract;

public final class BlockOutlineKernel implements BlockOutlineContract {
   public static int a;
   public static boolean b;

   @Override
   public double visibility(double var1, double var3, boolean var5, boolean var6) {
      if (!var6) {
         return var5 ? 1.0 : 0.0;
      } else {
         return var5 ? Math.min(1.0, var1 + var3 / 0.2) : Math.max(0.0, var1 - var3 / 0.16);
      }
   }
}
