package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AnimationsContract;

public final class AnimationsKernel implements AnimationsContract {
   public static int a;

   @Override
   public float curve(String var1, float var2) {
      return switch (var1) {
         case "Smooth" -> 0.5F - 0.5F * (float)Math.cos(Math.PI * var2);
         case "Snappy" -> 1.0F - (1.0F - var2) * (1.0F - var2) * (1.0F - var2);
         case "Heavy" -> var2 * var2;
         default -> var2;
      };
   }
}
