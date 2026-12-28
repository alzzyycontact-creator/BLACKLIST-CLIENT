package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.GoliathRtpContract;

public final class GoliathRtpKernel implements GoliathRtpContract {
   public static int a;

   @Override
   public int best(int var1, int[] var2, int[] var3) {
      double var5 = 0.0;
      int var7 = -1;

      for (int var8 = 0; var8 < var2.length; var8++) {
         if (var1 != var8 && var3[var8] > 0) {
            double var9 = (double)var2[var8] / var3[var8];
            if (var9 > var5) {
               var7 = var8;
               var5 = var9;
            }
         }
      }

      return var7;
   }
}
