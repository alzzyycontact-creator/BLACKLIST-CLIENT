package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.JumpCirclesContract;

public final class JumpCirclesKernel implements JumpCirclesContract {
   public static int a;
   public static boolean b;

   @Override
   public float easeOutBack(float var1) {
      var1 = Math.clamp(var1, 0.0F, 1.0F);
      float var2 = 2.2F;
      float var3 = var2 + 1.0F;
      float var4 = var1 - 1.0F;
      return 1.0F + var3 * var4 * var4 * var4 + var2 * var4 * var4;
   }
}
