package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AimAssistContract;

public final class SwordPvpBotKernel implements AimAssistContract {
   public static int a;
   public static boolean b;

   @Override
   public float advance(float var1, double var2) {
      return (float)Math.clamp((double)var1, -Math.abs(var2), Math.abs(var2));
   }
}
