package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ModuleListContract;

public final class ModuleListKernel implements ModuleListContract {
   public static int a;

   @Override
   public int compare(String var1, String var2, int var3, float var4, String var5, int var6, float var7) {
      return switch (var1) {
         case "Alphabetical" -> var2.compareTo(var5);
         case "Category" -> var3 == var6 ? var2.compareTo(var5) : Integer.compare(var3, var6);
         default -> Float.compare(var7, var4);
      };
   }
}
