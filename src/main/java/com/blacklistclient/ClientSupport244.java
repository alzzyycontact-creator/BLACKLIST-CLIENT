package com.blacklistclient;

public final class ClientSupport244 {
   public static RenderPipelineSupport686.t r = RenderPipelineSupport686.t.Q;
   private static RenderPipelineSupport686.t M;
   private static RenderPipelineSupport686.t s;

   public static int Y(int var0) {
      if (var0 <= 0) {
         return 0;
      }

      double var1 = switch (r) {
         case A, Q -> 0.7;
         case Y -> 0.45;
         case S -> 0.9;
         case J -> 1.0;
      };
      return Math.max(1, (int)Math.ceil(var0 * var1));
   }

   public static boolean E() {
      return r.ordinal() >= RenderPipelineSupport686.t.Q.ordinal();
   }

   public static void C(RenderPipelineSupport686.t var0) {
      if (M != null && r != s) {
         M = r;
      }

      if (var0 == null) {
         if (M != null) {
            r = M;
            s = null;
            M = null;
         }
      } else {
         if (M == null) {
            M = r;
         }

         r = var0.ordinal() < M.ordinal() ? var0 : M;
         s = r;
      }
   }

   public static RenderPipelineSupport686.t M() {
      return M != null && r == s ? M : r;
   }

   private ClientSupport244() {
   }
}
