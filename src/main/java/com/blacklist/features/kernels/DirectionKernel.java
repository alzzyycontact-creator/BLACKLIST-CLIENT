package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.DirectionContract;
import com.blacklist.loader.contracts.DirectionContract.CallbackLA;

public final class DirectionKernel implements DirectionContract {
   private static final String[] X = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
   public static int b;

   @Override
   public int draw(float var1, CallbackLA var2) {
      var1 = (var1 % 360.0F + 360.0F) % 360.0F;

      for (byte var4 = 0; var4 < 360; var4 += 15) {
         float var5 = (var4 - var1 + 540.0F) % 360.0F - 180.0F;
         float var6 = 100.0F + var5 * 1.6F;
         if (!(var6 < -10.0F) && !(var6 > 210.0F)) {
            float var7 = 1.0F - Math.min(1.0F, Math.abs(var5) / 62.0F);
            if (var4 % 45 == 0) {
               var2.label(X[var4 / 45], var6, var7);
            } else {
               var2.tick(var6, var7);
            }
         }
      }

      return Math.round(var1) % 360;
   }
}
