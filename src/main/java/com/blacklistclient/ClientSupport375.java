package com.blacklistclient;

public final class ClientSupport375 {
   private ClientSupport375() {
   }

   public static void V(String var0) {
      if (var0 != null && !var0.isBlank()) {
         ClientLog.v("Rig/Swap", "{}", var0.replace('\r', ' ').replace('\n', ' '));
      }
   }
}
