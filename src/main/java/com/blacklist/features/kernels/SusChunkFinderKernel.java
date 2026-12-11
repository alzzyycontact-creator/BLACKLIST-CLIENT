package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StorageEspBypassContract;

public final class SusChunkFinderKernel implements StorageEspBypassContract {
   public static int a;
   public static boolean b;

   @Override
   public int color(String var1) {
      return var1.equals("minecraft:amethyst_cluster") ? -4879617 : 0;
   }
}
