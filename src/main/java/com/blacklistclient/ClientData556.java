package com.blacklistclient;

import java.util.ArrayList;
import java.util.List;

public final class ClientData556 {
   public static final int B = 24;
   public static final int r = 6;

   public static ClientData556.Type_r x(int var0, List<Integer> var1) {
      int var2 = Math.max(1, var0);
      int var3 = 0;
      byte var4 = 0;
      ArrayList<com.blacklistclient.ClientData556.v> var5 = new ArrayList<>();

      for (int var7 : var1) {
         int var8 = Math.clamp(var7, 1, var2);
         if (var3 > 0 && var3 + var8 > var2) {
            var3 = 0;
            var4 += 30;
         }

         var5.add(new ClientData556.v(var3, var4, var8));
         var3 += var8 + 6;
      }

      return new ClientData556.Type_r(List.copyOf(var5), var5.isEmpty() ? 0 : var4 + 24);
   }

   public static ClientData556.Type_r b(int var0, List<Integer> var1) {
      int var2 = Math.max(1, var0);
      ClientData556.Type_r var3 = x(var2, var1);
      ArrayList<com.blacklistclient.ClientData556.v> var4 = new ArrayList<>();
      int var5 = 0;

      while (var5 < var3.cells().size()) {
         int var6 = var3.cells().get(var5).y();
         int var7 = var5;

         while (var7 < var3.cells().size() && var3.cells().get(var7).y() == var6) {
            var7++;
         }

         ClientData556.v var8 = var3.cells().get(var7 - 1);
         int var9 = Math.max(0, var2 - (var8.x() + var8.width()));
         int var10 = var7 - var5;

         for (int var11 = 0; var11 < var10; var11++) {
            ClientData556.v var12 = var3.cells().get(var5 + var11);
            int var13 = var9 * var11 / var10;
            int var14 = var9 * (var11 + 1) / var10 - var13;
            var4.add(new ClientData556.v(var12.x() + var13, var6, var12.width() + var14));
         }

         var5 = var7;
      }

      return new ClientData556.Type_r(List.copyOf(var4), var3.height());
   }

   private ClientData556() {
   }

   public record Type_r(List<ClientData556.v> cells, int height) {
   }

   public record v(int x, int y, int width) {
   }
}
