package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CustomFovContract;

public final class CustomFovKernel implements CustomFovContract {
   private double b = -1.0;
   private long X;
   public static int l;

   @Override
   public float multiplier(
      float var1, int var2, double var3, boolean var5, boolean var6, double var7, double var9, long var11
   ) {
      if (var2 <= 0) {
         return var1;
      } else {
         double var14 = var3 + var9 * Math.min(1.0, var7 / 0.2825);
         double var16 = this.X == 0L ? 0.0 : Math.max(0L, var11 - this.X) / 1.0E9;
         this.X = var11;
         if (this.b < 0.0) {
            this.b = var2;
         }

         if (var5) {
            this.b = this.b + (var14 - this.b) * -Math.expm1(-12.0 * var16);
            if (Math.abs(this.b - var14) < 0.05) {
               this.b = var14;
            }
         } else {
            this.b = var14;
         }

         return (float)(this.b / var2) * (var6 ? 1.0F : var1);
      }
   }
}
