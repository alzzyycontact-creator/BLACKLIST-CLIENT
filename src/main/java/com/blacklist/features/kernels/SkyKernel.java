package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.SkyContract;

public final class SkyKernel implements SkyContract {
   public static int a;
   public static boolean b;

   @Override
   public float toDusk(float var1, float var2) {
      return (float)Math.pow(1.0F - Math.min(var1, 1.0F), 0.9 + 1.8 * var2);
   }

   @Override
   public float toHorizon(float var1, float var2, float var3) {
      return (float)Math.pow(1.0F - Math.min(var1, 1.0F), 3.0F + 6.0F * var2) * (0.45F + 0.55F * var3);
   }
}
