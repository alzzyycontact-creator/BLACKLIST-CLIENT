package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StaffLiveContract;

public final class StaffLiveKernel implements StaffLiveContract {
   public static int a;
   public static boolean b;

   @Override
   public String subtitle(String var1, String var2) {
      return var2 != null && !var2.isBlank() ? var1 + "  ·  " + var2 : "Live on " + var1;
   }
}
