package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CreamyKeysContract;

public final class CreamyKeysKernel implements CreamyKeysContract {
   public static int a;
   public static boolean b;

   @Override
   public int sample(int var1) {
      if (var1 >= 65 && var1 <= 90) {
         return (var1 - 65) % 12;
      } else {
         return var1 >= 48 && var1 <= 57 ? (26 + var1 - 48) % 12 : Math.floorMod(var1 * 17, 12);
      }
   }

   @Override
   public float stablePitch(int var1) {
      return 0.982F + Math.floorMod(var1 * 13, 19) * 0.002F;
   }
}
