package com.blacklistclient;

public final class ClientSupport786 {
   private final String a;

   private ClientSupport786(String var1) {
      this.a = var1 == null ? "Rig" : "Rig/" + var1;
   }

   public static ClientSupport786 A(String var0) {
      return new ClientSupport786(var0);
   }

   public void K(String var1, Object... var2) {
      ClientLog.v(this.a, var1, u(var2));
   }

   public void B(String var1, Object... var2) {
      ClientLog.G(this.a, var1, u(var2));
   }

   public void S(String var1, Object... var2) {
      ClientLog.L(this.a, var1, u(var2));
   }

   public void M(String var1, Object... var2) {
      ClientLog.L(this.a, var1, var2);
   }

   private static Object[] u(Object[] var0) {
      return var0 == null ? new Object[0] : var0;
   }
}
