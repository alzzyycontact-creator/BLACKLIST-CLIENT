package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CoordSnapperContract;

public final class CoordSnapperKernel implements CoordSnapperContract {
   public static int a;

   @Override
   public String format(String var1, int var2, int var3, int var4) {
      return switch (var1) {
         case "JSON" -> "{\"x\": " + var2 + ", \"y\": " + var3 + ", \"z\": " + var4 + "}";
         case "Command" -> "/tp " + var2 + " " + var3 + " " + var4;
         default -> var2 + " " + var3 + " " + var4;
      };
   }
}
