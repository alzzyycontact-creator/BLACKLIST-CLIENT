package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.BlockEntityEspContract;

public final class BlockEntityDebugKernel implements BlockEntityEspContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean includes(double var1, double var3) {
      return var1 >= 0.0 && var1 <= var3 * var3;
   }
}
