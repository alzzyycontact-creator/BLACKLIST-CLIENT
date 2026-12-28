package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.RadarContract;

public final class RadarKernel implements RadarContract {
   public static int a;
   public static boolean b;

   @Override
   public float screenX(float var1, float var2, float var3) {
      return (float)(-var1 * Math.sin(var3) + var2 * Math.cos(var3));
   }

   @Override
   public float screenY(float var1, float var2, float var3) {
      return (float)(-(var1 * Math.cos(var3) + var2 * Math.sin(var3)));
   }
}
