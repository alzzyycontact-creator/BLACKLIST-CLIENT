package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.RolesContract;

public final class RolesKernel implements RolesContract {
   public static int a;
   public static boolean b;

   @Override
   public String level(int var1) {
      return "+".repeat(Math.clamp((long)var1, 0, 3));
   }

   @Override
   public boolean wears(boolean var1, boolean var2, boolean var3) {
      return var1 || var2 && var3;
   }
}
