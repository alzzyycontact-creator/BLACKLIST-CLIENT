package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.SpotifyContract;
import java.util.Locale;

public final class SpotifyKernel implements SpotifyContract {
   public static int a;
   public static boolean b;

   @Override
   public String time(long var1) {
      long var3 = Math.max(0L, var1) / 1000L;
      return var3 >= 3600L
         ? String.format(Locale.ROOT, "%d:%02d:%02d", var3 / 3600L, var3 / 60L % 60L, var3 % 60L)
         : String.format(Locale.ROOT, "%d:%02d", var3 / 60L, var3 % 60L);
   }

   @Override
   public double seek(double var1, long var3) {
      return Math.clamp(var1, 0.0, 1.0) * var3;
   }
}
