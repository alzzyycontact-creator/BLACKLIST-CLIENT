package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.PanicOrderContract;

public final class PanicOrderKernel implements PanicOrderContract {
   public static int a;
   public static boolean b;

   @Override
   public String command(String var1, String var2) {
      if (var1 != null && var1.matches("[A-Za-z0-9_]{1,16}") && var2 != null) {
         String var3 = var2.strip().replaceAll("\\s+", " ");
         return var3.matches("[A-Za-z0-9_:][A-Za-z0-9_:. /-]{0,63}") && !var3.contains("/")
            ? "orders " + var1 + " " + var3
            : null;
      } else {
         return null;
      }
   }
}
