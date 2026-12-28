package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ClockContract;
import com.blacklist.loader.contracts.ClockContract.FpsData;

public final class CoordinatesKernel implements ClockContract {
   private static final String[] X = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
   public static int b;
   public static boolean k;

   @Override
   public String text(FpsData var1) {
      return var1.x() + ", " + var1.y() + ", " + var1.z();
   }

   @Override
   public String unit(FpsData var1) {
      return X[Math.floorMod(Math.round(var1.yaw() / 45.0F), 8)];
   }
}
