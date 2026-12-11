package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.WatermarkContract;
import com.blacklist.loader.contracts.WatermarkContract.CallbackLA;

public final class WatermarkKernel implements WatermarkContract {
   private static final float X = 0.05284553F;
   public static int b;
   public static boolean k;

   @Override
   public float width() {
      return 44.8374F;
   }

   @Override
   public void draw(CallbackLA var1, float var2, float var3, float var4, int var5, int var6) {
      float var7 = var2 + 10.0F - 1.1097561F;
      float var8 = var3 + (var4 - 13.0F) / 2.0F - 1.1097561F;
      var1.draw(var7 + 0.5F, var8 + 1.0F, 27.056911F, 15.219513F, 1493172224, 1493172224, 0.4F);
      var1.draw(var7, var8, 27.056911F, 15.219513F, var5, var6, 0.0F);
   }
}
