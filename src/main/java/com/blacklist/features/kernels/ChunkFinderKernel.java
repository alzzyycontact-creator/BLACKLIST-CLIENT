package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ChunkFinderContract;

public final class ChunkFinderKernel implements ChunkFinderContract {
   public static int a;
   public static boolean b;

   @Override
   public int midpoint(long var1, int var3) {
      return (int)Math.round((double)var1 / var3);
   }
}
