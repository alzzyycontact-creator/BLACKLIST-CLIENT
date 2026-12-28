package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.PearlNameTagsContract;

public final class PearlNameTagsKernel implements PearlNameTagsContract {
   public static int a;
   public static boolean b;

   @Override
   public float opacityAt(double var1) {
      float var3 = Math.clamp((float)((var1 - 1.5) / 2.5), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }
}
