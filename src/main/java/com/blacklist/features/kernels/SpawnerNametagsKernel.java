package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.SpawnerNametagsContract;

public final class SpawnerNametagsKernel implements SpawnerNametagsContract {
   public static int a;
   public static boolean b;

   @Override
   public String caption(String var1, boolean var2, double var3) {
      String var5 = var1 != null && !var1.isEmpty() ? var1 + " spawner" : "Spawner";
      return var2 ? var5 + " · " + (int)Math.sqrt(var3) + "m" : var5;
   }
}
