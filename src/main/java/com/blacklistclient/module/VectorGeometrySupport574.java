package com.blacklistclient.module;

import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class VectorGeometrySupport574 {
   public float j;
   public float l;

   public VectorGeometrySupport574(float var1, float var2) {
      this.j = var1;
      this.l = var2;
   }

   public VectorGeometrySupport574 g() {
      return new VectorGeometrySupport574(this.j, this.l);
   }

   public float o(VectorGeometrySupport574 var1) {
      return Math.abs(class_3532.method_15393(this.j - var1.j)) + Math.abs(class_3532.method_15393(this.l - var1.l));
   }

   public class_243 q() {
      return VectorGeometrySupport561.w(this.j, this.l);
   }

   @Override
   public String toString() {
      return "Rotation(yaw=" + this.j + ", pitch=" + this.l + ")";
   }
}
