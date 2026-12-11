package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.MobEspContract;

public final class MobEspKernel implements MobEspContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean show(boolean var1, boolean var2, boolean var3) {
      return var1 ? var2 : var3;
   }
}
