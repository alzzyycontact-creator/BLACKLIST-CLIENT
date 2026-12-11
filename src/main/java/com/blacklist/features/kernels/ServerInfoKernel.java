package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ServerInfoContract;
import java.util.Locale;

public final class ServerInfoKernel implements ServerInfoContract {
   public static int a;
   public static boolean b;

   @Override
   public int bars(int var1) {
      return var1 <= 0 ? 0 : (var1 < 80 ? 4 : (var1 < 150 ? 3 : (var1 < 300 ? 2 : 1)));
   }

   @Override
   public String duration(long var1) {
      return var1 >= 3600L
         ? String.format(Locale.ROOT, "%d:%02d:%02d", var1 / 3600L, var1 / 60L % 60L, var1 % 60L)
         : String.format(Locale.ROOT, "%d:%02d", var1 / 60L, var1 % 60L);
   }
}
