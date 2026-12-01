package com.blacklistclient;

public final class ClientSupport373 implements AutoCloseable {
   private static final ThreadLocal<Double> Y = ThreadLocal.withInitial(() -> 1.0);
   private final double B = Y.get();
   private boolean e;

   private ClientSupport373(double var1) {
      Y.set(this.B * Math.clamp(var1, 0.0, 1.0));
   }

   public static ClientSupport373 O(double var0) {
      return new ClientSupport373(var0);
   }

   public static int R(int var0) {
      return AwtGeometrySupport329.R(var0, Y.get());
   }

   @Override
   public void close() {
      if (!this.e) {
         Y.set(this.B);
         this.e = true;
      }
   }
}
