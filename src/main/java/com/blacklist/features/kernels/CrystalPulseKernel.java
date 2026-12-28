package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CrystalPulseContract;

public final class CrystalPulseKernel implements CrystalPulseContract {
   public static int a;
   public static boolean b;

   @Override
   public int tint(int[] var1, double var2, float var4) {
      double var5 = 0.5 + 0.5 * Math.sin(var2);
      int var7 = var1[0];
      int var8 = var1[1];
      int var9 = (int)((var7 >> 16 & 0xFF) * (1.0 - var5) + (var8 >> 16 & 0xFF) * var5);
      int var10 = (int)((var7 >> 8 & 0xFF) * (1.0 - var5) + (var8 >> 8 & 0xFF) * var5);
      int var11 = (int)((var7 & 0xFF) * (1.0 - var5) + (var8 & 0xFF) * var5);
      return Math.clamp((long)Math.round(var4 * 255.0F), 0, 255) << 24 | var9 << 16 | var10 << 8 | var11;
   }
}
