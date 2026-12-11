package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.EasyPlaceContract;

public final class EasyPlaceKernel implements EasyPlaceContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean ready(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5) {
      return var1 && var2 && var3 && var4 && !var5;
   }
}
