package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.RegionMapContract;

public final class RegionMapKernel implements RegionMapContract {
   public static int a;

   @Override
   public float across(String var1, int var2) {
      return switch (var1) {
         case "Close" -> 6.0F;
         case "Far" -> 14.0F;
         case "World" -> var2;
         default -> 9.0F;
      };
   }

   @Override
   public float arrow(float var1, float var2, double var3, double var5, float var7) {
      return Math.clamp(var1 + var2 / 2.0F + (float)((var3 - var5) * var7), var1 + 5.0F, var1 + var2 - 5.0F);
   }
}
