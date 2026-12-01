package com.blacklistclient;

public record ClientState257(ClientState257.d state, JsonConfigurationSupport732 account) {
   private static volatile ClientState257 current = new ClientState257(ClientState257.d.k, null);

   public static ClientState257 current() {
      return current;
   }

   static void publish(ClientState257.d var0, JsonConfigurationSupport732 var1) {
      current = new ClientState257(var0, var0 == ClientState257.d.f ? var1 : null);
   }

   public enum d {
      k("Discord activity off", -8354674),
      q("Discord offline", -8354674),
      f("Online", -14441126);

      private final String X;
      private final int c;

      d(String var3, int var4) {
         this.X = var3;
         this.c = var4;
      }

      public String V() {
         return this.X;
      }

      public int Y() {
         return this.c;
      }
   }
}
