package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.GambleRiggerContract;
import java.util.random.RandomGenerator;

public final class GambleRiggerKernel implements GambleRiggerContract {
   public static int a;

   @Override
   public int select(
      int[] var1, boolean[] var2, boolean[] var3, boolean var4, double var5, Boolean var7, RandomGenerator var8
   ) {
      Boolean var10 = var7;
      if (var7 == null && !var4) {
         var10 = var8.nextDouble() * 100.0 < var5;
      }

      int[] var11 = new int[81];
      int var12 = 0;

      for (int var13 = 0; var13 < 9; var13++) {
         if (var2[var13]) {
            for (int var14 = 0; var14 < 9; var14++) {
               if (var3[var14] && (var10 == null || var1[var13] >= var1[var14] == var10)) {
                  var11[var12++] = var13 * 9 + var14;
               }
            }
         }
      }

      return var12 == 0 ? -1 : var11[var8.nextInt(var12)];
   }
}
