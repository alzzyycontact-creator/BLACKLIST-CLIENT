package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.PlayerEspContract;

public final class PlayerEspKernel implements PlayerEspContract {
   public static int a;
   public static boolean b;

   @Override
   public int passes(boolean var1, boolean var2) {
      return var2 ? 3 : (var1 ? 2 : 1);
   }
}
