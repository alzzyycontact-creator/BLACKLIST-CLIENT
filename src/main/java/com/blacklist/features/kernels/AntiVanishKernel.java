package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AntiVanishContract;

public final class AntiVanishKernel implements AntiVanishContract {
   public static int a;
   public static boolean b;

   @Override
   public String command(boolean var1, boolean var2) {
      if (var1) {
         return "supervanish:sv list";
      } else {
         return var2 ? "sv list" : "";
      }
   }
}
