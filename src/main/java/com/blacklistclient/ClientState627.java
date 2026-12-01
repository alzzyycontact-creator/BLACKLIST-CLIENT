package com.blacklistclient;

public final class ClientState627 {
   public static ClientState627.o c(int var0, boolean var1, boolean var2) {
      if (var1 && var0 >= 0 && var0 <= 20) {
         return var2 ? ClientState627.o.i : ClientState627.o.j;
      } else {
         return ClientState627.o.M;
      }
   }

   private ClientState627() {
   }

   public enum o {
      M,
      j,
      i;
   }
}
