package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ToggleSprintContract;

public final class ToggleSprintKernel implements ToggleSprintContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean hold(boolean var1, boolean var2) {
      return var1 && !var2;
   }
}
