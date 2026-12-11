package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AnchorAuraContract;

public final class CrystalMacroKernel implements AnchorAuraContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean ready(int var1, int var2) {
      return var1 >= Math.max(1, var2);
   }
}
