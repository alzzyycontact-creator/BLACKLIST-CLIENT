package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.TargetEspContract;

public final class TargetEspKernel implements TargetEspContract {
   public static int a;
   public static boolean b;

   @Override
   public float visibility(float var1) {
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   @Override
   public float paletteMix(float var1, float var2) {
      return 0.5F + 0.5F * (float)Math.sin(var1 * (Math.PI * 2) + var2 * 0.65F);
   }
}
