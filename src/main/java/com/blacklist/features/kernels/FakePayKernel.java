package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FakePayContract;

public final class FakePayKernel implements FakePayContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean claims(String var1, String var2) {
      if (var1 != null && !var2.isBlank()) {
         String var3 = var1.strip().split("\\s+", 2)[0];
         if (var3.startsWith("/")) {
            var3 = var3.substring(1);
         }

         return var3.equalsIgnoreCase(var2.strip());
      } else {
         return false;
      }
   }
}
