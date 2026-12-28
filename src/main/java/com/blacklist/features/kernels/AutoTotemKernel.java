package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AutoTotemContract;

public final class AutoTotemKernel implements AutoTotemContract {
   public static int a;
   public static boolean b;

   @Override
   public int destination(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, int var6) {
      if (var1 || !var2 && !var3) {
         return var4 && !var5 && var6 >= 0 && var6 < 9 ? var6 : -1;
      } else {
         return 40;
      }
   }
}
