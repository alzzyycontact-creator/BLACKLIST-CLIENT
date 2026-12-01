package com.blacklistclient;

import net.minecraft.class_2338;
import net.minecraft.class_238;

public final class BoundingBoxSupport612 {
   public static final int u = 4;

   public static boolean i(class_2338 var0, int var1, BoundingBoxSupport612.d var2) {
      int var3 = var1 == 1 ? 1 : 0;
      int var4 = var1 == 2 ? 1 : 0;
      int var5 = var1 == 0 ? 1 : 3;
      int var6 = 0;

      while (var6 < var5) {
         class_2338 var7 = var0.method_10069(var3 * var6, 0, var4 * var6);
         if (var2.z(var7) != BoundingBoxSupport612.z.r) {
            return false;
         }

         if (var1 == 2 || var2.z(var7.method_10095()) == BoundingBoxSupport612.z.S && var2.z(var7.method_10072()) == BoundingBoxSupport612.z.S) {
            if (var1 == 1 || var2.z(var7.method_10078()) == BoundingBoxSupport612.z.S && var2.z(var7.method_10067()) == BoundingBoxSupport612.z.S) {
               var6++;
               continue;
            }

            return false;
         }

         return false;
      }

      return var1 == 0 || var2.z(var0.method_10069(-var3, 0, -var4)) == BoundingBoxSupport612.z.S && var2.z(var0.method_10069(var3 * 3, 0, var4 * 3)) == BoundingBoxSupport612.z.S;
   }

   public static int z(class_2338 var0, int var1, BoundingBoxSupport612.d var2) {
      if (var0.method_10264() <= var1 - 3 && var2.z(var0) == BoundingBoxSupport612.z.r) {
         for (int var3 = 0; var3 < 3; var3++) {
            byte var4 = 1;

            for (int var5 = 0; var5 < 4; var5++) {
               if (!i(var0.method_10086(var5), var3, var2)) {
                  var4 = 0;
                  break;
               }
            }

            if (var4 != 0) {
               return var3;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static class_238 h(class_2338 var0, int var1) {
      return new class_238(
         var0.method_10263(),
         var0.method_10264(),
         var0.method_10260(),
         var0.method_10263() + (var1 == 1 ? 3 : 1),
         var0.method_10264() + 4,
         var0.method_10260() + (var1 == 2 ? 3 : 1)
      );
   }

   private BoundingBoxSupport612() {
   }

   @FunctionalInterface
   public interface d {
      BoundingBoxSupport612.z z(class_2338 var1);
   }

   public enum z {
      r,
      S,
      B;
   }
}
