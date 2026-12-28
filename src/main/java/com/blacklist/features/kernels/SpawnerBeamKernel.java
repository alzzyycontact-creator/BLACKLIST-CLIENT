package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.SpawnerBeamContract;

public final class SpawnerBeamKernel implements SpawnerBeamContract {
   public static int a;
   public static boolean b;

   @Override
   public float hue(double var1, double var3, double var5) {
      return (float)((var1 * var3 * 0.08 + var5 / (Math.PI * 2) * 0.12) % 1.0);
   }
}
