package com.blacklistclient;

import net.minecraft.class_243;

public final class VectorGeometrySupport361 {
   private VectorGeometrySupport361.n t;
   private boolean N;
   private boolean e;
   private class_243 h;

   public void g() {
      this.t = null;
      this.N = this.e = false;
      this.h = null;
   }

   public VectorGeometrySupport361.y M(VectorGeometrySupport361.n var1) {
      VectorGeometrySupport361.y var2 = this.r(var1);
      if (var1.eligible && var1.grounded && this.N) {
         this.h = var1.position;
      }

      return var2;
   }

   public VectorGeometrySupport361.y r(VectorGeometrySupport361.n var1) {
      if (this.t != null
         && this.t.world == var1.world
         && this.t.player == var1.player
         && var1.eligible
         && this.t.eligible
         && !(this.t.position.method_1025(var1.position) > 16.0)) {
         VectorGeometrySupport361.y var2 = VectorGeometrySupport361.y.NONE;
         if (var1.grounded) {
            if (this.N && this.e) {
               var2 = new VectorGeometrySupport361.y(VectorGeometrySupport361.z.W, var1.position);
            }

            this.N = true;
            this.e = false;
            this.h = null;
         } else if (this.N) {
            if (this.h != null && var1.position.field_1351 > this.h.field_1351 + 0.001) {
               var2 = new VectorGeometrySupport361.y(VectorGeometrySupport361.z.Z, this.h);
            }

            this.e = (this.e | (this.t.position.method_1025(var1.position) > 1.0E-6));
            this.h = null;
         }

         this.t = var1;
         return var2;
      } else {
         this.g();
         this.t = var1;
         return VectorGeometrySupport361.y.NONE;
      }
   }

   public static boolean T(String var0, VectorGeometrySupport361.z var1) {
      return var1 != VectorGeometrySupport361.z.Q && (var0.equals("Both") || var0.equals(var1 == VectorGeometrySupport361.z.Z ? "Jump" : "Land"));
   }

   public record n(Object world, Object player, class_243 position, boolean grounded, boolean eligible) {
   }

   public record y(VectorGeometrySupport361.z event, class_243 source) {
      public static final VectorGeometrySupport361.y NONE = new VectorGeometrySupport361.y(VectorGeometrySupport361.z.Q, class_243.field_1353);
   }

   public enum z {
      Q,
      Z,
      W;
   }
}
