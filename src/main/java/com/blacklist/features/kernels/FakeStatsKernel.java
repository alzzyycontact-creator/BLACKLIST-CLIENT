package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FakeStatsContract;

public final class FakeStatsKernel implements FakeStatsContract {
   public static int a;

   @Override
   public boolean matches(int var1, int var2, String var3, String[] var4) {
      if (var1 > 0) {
         return var2 + 1 == var1;
      } else {
         for (String var9 : var4) {
            if (var3.contains(var9)) {
               return true;
            }
         }

         return false;
      }
   }
}
