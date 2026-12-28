package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AutoTpaContract;

public final class AutoTpaKernel implements AutoTpaContract {
   public static int a;
   public static boolean b;

   @Override
   public String command(boolean var1, String var2) {
      return var2 != null && var2.matches("[A-Za-z0-9_]{1,16}") ? (var1 ? "tpahere " : "tpa ") + var2 : "";
   }
}
