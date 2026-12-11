package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ClockContract;
import com.blacklist.loader.contracts.ClockContract.FpsData;
import java.util.Locale;

public final class SpeedKernel implements ClockContract {
   private double l = Double.NaN;
   private double k;
   private double a;
   public static int b;
   public static boolean X;

   @Override
   public void tickPosition(double var1, double var3) {
      if (Double.isFinite(this.l)) {
         this.a = this.a + (20.0 * Math.hypot(var1 - this.l, var3 - this.k) - this.a) * 0.5;
      }

      this.l = var1;
      this.k = var3;
   }

   @Override
   public void resetWorld() {
      this.l = Double.NaN;
      this.a = 0.0;
   }

   @Override
   public String text(FpsData var1) {
      return String.format(Locale.ROOT, "%.1f", this.a);
   }

   @Override
   public String unit(FpsData var1) {
      return "b/s";
   }
}
