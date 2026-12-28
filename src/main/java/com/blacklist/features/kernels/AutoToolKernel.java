package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.AutoToolContract;
import com.blacklist.loader.contracts.AutoToolContract.SpeedData;

public final class AutoToolKernel implements AutoToolContract {
   public static int a;

   @Override
   public boolean better(SpeedData var1, SpeedData var2, String var3) {
      int var5 = switch (var3) {
         case "Fortune" -> Integer.compare(var1.fortune(), var2.fortune());
         case "Silk Touch" -> Integer.compare(var1.silkTouch(), var2.silkTouch());
         case "Durability" -> Double.compare(var1.durability(), var2.durability());
         default -> Float.compare(var1.speed(), var2.speed());
      };
      if (var5 != 0) {
         return var5 > 0;
      } else if (var1.correct() != var2.correct()) {
         return var1.correct();
      } else {
         int var6 = Float.compare(var1.speed(), var2.speed());
         return var6 != 0 ? var6 > 0 : Double.compare(var1.durability(), var2.durability()) > 0;
      }
   }
}
