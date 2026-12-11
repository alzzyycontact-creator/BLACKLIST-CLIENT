package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.RadioContract;

public final class RadioKernel implements RadioContract {
   public static int a;
   public static boolean b;

   @Override
   public int step(boolean var1, boolean var2) {
      return var1 ? 1 : (var2 ? -1 : 0);
   }

   @Override
   public String label(String var1, String var2, String var3) {
      if ("FAILED".equals(var1)) {
         return "Offline";
      } else if (!"CONNECTING".equals(var1) && !var3.isEmpty()) {
         return var3.length() > 32 ? var3.substring(0, 31).strip() + "…" : var3;
      } else {
         return var2;
      }
   }
}
