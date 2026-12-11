package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FreelookContract;

public final class FreelookKernel implements FreelookContract {
   public static int a;
   public static boolean b;

   @Override
   public float pitch(float var1, double var2, float var4, boolean var5) {
      return Math.clamp(var1 + (float)var2 * (0.15F * var4 / 100.0F) * (var5 ? -1 : 1), -90.0F, 90.0F);
   }

   @Override
   public float yaw(float var1, double var2, float var4) {
      return var1 + (float)var2 * (0.15F * var4 / 100.0F);
   }
}
