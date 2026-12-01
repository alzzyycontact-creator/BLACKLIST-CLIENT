package com.blacklistclient;

import com.blacklistclient.module.Module;
import com.blacklistclient.module.StreamProofModule;

public final class ClientSupport623 {
   private static volatile boolean D;
   private static volatile boolean Y;

   private ClientSupport623() {
   }

   public static boolean X(Module var0) {
      return Y && StreamProofModule.e.contains(var0.getClass()) ? true : D && StreamProofModule.w.contains(var0.getClass());
   }

   public static boolean u() {
      return Y;
   }

   static void B(boolean var0) {
      Y = var0;
   }

   static boolean r() {
      return D;
   }

   static void u(boolean var0) {
      D = var0;
   }
}
