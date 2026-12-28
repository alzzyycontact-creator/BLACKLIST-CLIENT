package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AutoWalkContract;
import com.blacklist.loader.contracts.AutoWalkContract.DataLA;

public final class AutoWalkKernel implements AutoWalkContract {
   public static int a;

   @Override
   public DataLA ahead(double var1, double var3, float var5, String var6) {
      double var8 = Math.toRadians(var5);
      double var10 = -Math.sin(var8);
      double var12 = Math.cos(var8);
      double var14;
      double var16;
      switch (var6) {
         case "Backwards":
            var14 = -var10;
            var16 = -var12;
            break;
         case "Left":
            var14 = -var12;
            var16 = var10;
            break;
         case "Right":
            var14 = var12;
            var16 = -var10;
            break;
         default:
            var14 = var10;
            var16 = var12;
      }

      int var18 = (int)Math.floor(var1 + var14 * 2.0);
      int var20 = (int)Math.floor(var3 + var16 * 2.0);
      return new DataLA(var18 >> 4, var20 >> 4);
   }
}
