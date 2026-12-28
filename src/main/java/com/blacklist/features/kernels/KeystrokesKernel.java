package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.KeystrokesContract;
import com.blacklist.loader.contracts.KeystrokesContract.CallbackLA;

public final class KeystrokesKernel implements KeystrokesContract {
   public static int a;
   public static boolean b;

   @Override
   public float draw(CallbackLA var1, boolean var2, boolean var3, boolean var4, int var5, int var6) {
      var1.drawKey(0, "W", 29.0F, 0.0F, 26.0F, 26.0F);
      var1.drawKey(1, "A", 0.0F, 29.0F, 26.0F, 26.0F);
      var1.drawKey(2, "S", 29.0F, 29.0F, 26.0F, 26.0F);
      var1.drawKey(3, "D", 58.0F, 29.0F, 26.0F, 26.0F);
      float var7 = 58.0F;
      if (var2) {
         var1.drawKey(4, var3 ? "LMB " + var5 : "LMB", 0.0F, var7, 40.5F, 26.0F);
         var1.drawKey(5, var3 ? "RMB " + var6 : "RMB", 43.5F, var7, 40.5F, 26.0F);
         var7 += 29.0F;
      }

      if (var4) {
         var1.drawKey(6, "", 0.0F, var7, 84.0F, 15.6F);
         var7 += 18.6F;
      }

      return var7 - 3.0F;
   }
}
