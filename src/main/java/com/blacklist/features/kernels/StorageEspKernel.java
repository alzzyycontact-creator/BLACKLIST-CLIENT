package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StorageEspContract;

public final class StorageEspKernel implements StorageEspContract {
   public static int a;
   public static boolean b;

   @Override
   public int tint(int var1, boolean var2, int var3) {
      int var4 = var2 ? 6579300 : var1 & 16777215;
      return Math.clamp((long)var3, 0, 255) << 24 | var4;
   }
}
