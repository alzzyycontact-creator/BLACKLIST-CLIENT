package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AnchorMacroContract;

public final class AnchorMacroKernel implements AnchorMacroContract {
   public static int a;

   @Override
   public int readyAt(int var1, int var2) {
      return var1 + Math.clamp((long)var2, 0, 20);
   }

   @Override
   public int slot(boolean[] var1, int var2) {
      if (var2 >= 0 && var2 < var1.length && var1[var2]) {
         return var2;
      } else {
         for (int var4 = 0; var4 < var1.length; var4++) {
            if (var1[var4]) {
               return var4;
            }
         }

         return -1;
      }
   }
}
