package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ClockContract;
import com.blacklist.loader.contracts.ClockContract.FpsData;
import java.util.Locale;

public final class TpsKernel implements ClockContract {
   private long b;
   private float X = 20.0F;
   public static int l;
   public static boolean k;

   @Override
   public void timeUpdate(long var1) {
      double var3 = (var1 - this.b) / 1.0E9;
      if (this.b != 0L && var3 > 0.05) {
         this.X = 0.7F * this.X + 0.3F * (float)Math.min(20.0, 20.0 / var3);
      }

      this.b = var1;
   }

   @Override
   public void resetWorld() {
      this.b = 0L;
      this.X = 20.0F;
   }

   @Override
   public String text(FpsData var1) {
      return String.format(Locale.ROOT, "%.1f", this.X);
   }

   @Override
   public String unit(FpsData var1) {
      return "TPS";
   }
}
