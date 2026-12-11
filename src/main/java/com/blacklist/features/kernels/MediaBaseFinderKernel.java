package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.MediaBaseFinderContract;

public final class MediaBaseFinderKernel implements MediaBaseFinderContract {
   public static int a;
   public static boolean b;

   @Override
   public boolean matches(String var1) {
      return var1 != null && var1.contains("\ud83d\udcf9");
   }
}
