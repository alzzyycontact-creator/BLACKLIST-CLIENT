package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CrosshairContract;
import com.blacklist.loader.contracts.CrosshairContract.CallbackLA;

public final class CrosshairKernel implements CrosshairContract {
   public static int a;

   @Override
   public void draw(
      CallbackLA var1,
      String var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      int var8,
      int var9,
      boolean var10
   ) {
      switch (var2) {
         case "Dot":
            k(var1, var3, var4, Math.max(1.5F, var5 * 0.35F), var8, var9);
            break;
         case "T-Shape":
            k(var1, var3, var4, var5, var6, var7, var8, var9, false);
            break;
         case "Circle":
            if (var9 != 0) {
               var1.ring(var3, var4, var5, var6 + 2.0F, var9);
            }

            var1.ring(var3, var4, var5, var6, var8);
            break;
         case "Brackets":
            k(var1, var3, var4, var5, var6, var7, var8, var9);
            break;
         case "Chevron":
            if (var9 != 0) {
               var1.chevron(var3, var4 + var5 * 0.15F, var5 + 2.0F, var6 + 2.0F, 0.0F, var9);
            }

            var1.chevron(var3, var4 + var5 * 0.15F, var5, var6, 0.0F, var8);
            break;
         case "67":
            var1.digits(var3, var4, var5, var8);
            break;
         default:
            k(var1, var3, var4, var5, var6, var7, var8, var9, true);
      }

      if (var10 && !var2.equals("Dot") && !var2.equals("67")) {
         k(var1, var3, var4, Math.max(1.2F, var6 * 0.8F), var8, var9);
      }
   }

   private static void k(CallbackLA var0, float var1, float var2, float var3, int var4, int var5) {
      if (var5 != 0) {
         var0.circle(var1, var2, var3 + 1.0F, var5);
      }

      var0.circle(var1, var2, var3, var4);
   }

   private static void k(
      CallbackLA var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, boolean var8
   ) {
      if (var7 != 0) {
         k(var0, var1, var2, var3, var4 + 2.0F, var5, var7, var8);
      }

      k(var0, var1, var2, var3, var4, var5, var6, var8);
   }

   private static void k(
      CallbackLA var0, float var1, float var2, float var3, float var4, float var5, int var6, boolean var7
   ) {
      var0.line(var1 + var5, var2, var1 + var5 + var3, var2, var4, var6);
      var0.line(var1 - var5, var2, var1 - var5 - var3, var2, var4, var6);
      if (var7) {
         var0.line(var1, var2 - var5, var1, var2 - var5 - var3, var4, var6);
      }

      var0.line(var1, var2 + var5, var1, var2 + var5 + var3, var4, var6);
   }

   private static void k(
      CallbackLA var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7
   ) {
      float var8 = Math.max(2.0F, var3 * 0.5F);
      float var9 = var3 + var5 * 0.4F;
      if (var7 != 0) {
         k(var0, var1, var2, var9, var8, var4 + 2.0F, var7);
      }

      k(var0, var1, var2, var9, var8, var4, var6);
   }

   private static void k(CallbackLA var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      for (byte var8 = -1; var8 <= 1; var8 += 2) {
         byte var9 = -1;

         while (var9 <= 1) {
            float var10 = var1 + var8 * var3;
            float var11 = var2 + var9 * var3;
            var0.line(var10, var11, var10 - var8 * var4, var11, var5, var6);
            var0.line(var10, var11, var10, var11 - var9 * var4, var5, var6);
            var9 += 2;
            if (false) {
               break;
            }
         }
      }
   }
}
