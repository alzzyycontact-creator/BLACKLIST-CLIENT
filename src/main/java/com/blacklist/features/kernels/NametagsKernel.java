package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.NametagsContract;

public final class NametagsKernel implements NametagsContract {
   public static int a;
   public static boolean b;

   @Override
   public String join(String var1, String var2) {
      return var1 == null ? var2 : (var2 == null ? var1 : var1 + "  " + var2);
   }

   @Override
   public String ping(int var1) {
      return var1 + "ms";
   }
}
