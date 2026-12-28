package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.RelogMethodContract;

public final class RelogMethodKernel implements RelogMethodContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean available(boolean var1, boolean var2, String var3) {
      return var1 && !var2 && var3 != null && !var3.isBlank();
   }
}
