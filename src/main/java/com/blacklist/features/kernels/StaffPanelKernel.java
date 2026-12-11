package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StaffPanelContract;

public final class StaffPanelKernel implements StaffPanelContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean sameOwner(String var1, String var2) {
      return var1.equals(var2)
         || var1.length() >= 4 && var2.contains(var1)
         || var2.length() >= 4 && var1.contains(var2);
   }
}
