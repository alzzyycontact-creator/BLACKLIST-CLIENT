package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.DoubleAnchorContract;

public final class DoubleAnchorKernel implements DoubleAnchorContract {
   public static int a;
   public static boolean b;

   @Override
   public int delay(double var1) {
      return Math.max(1, (int)Math.ceil(var1 / 50.0));
   }

   @Override
   public boolean repeat(int var1, boolean var2) {
      return var2 && var1 < 2;
   }
}
