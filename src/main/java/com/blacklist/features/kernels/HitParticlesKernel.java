package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.HitParticlesContract;

public final class HitParticlesKernel implements HitParticlesContract {
   public static int a;
   public static boolean b;

   @Override
   public float fadeAlpha(float var1) {
      var1 = Math.clamp(var1, 0.0F, 1.0F);
      return var1 < 0.12F ? var1 / 0.12F : 1.0F - (float)Math.pow(Math.clamp((var1 - 0.12F) / 0.88F, 0.0F, 1.0F), 2.0);
   }
}
