package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.BlockEspContract;

public final class BlockEspKernel implements BlockEspContract {
   public static int a;
   public static boolean b;

   @Override
   public int tint(int var1, int var2) {
      return var1 & 16777215 | Math.clamp((long)var2, 0, 255) << 24;
   }
}
