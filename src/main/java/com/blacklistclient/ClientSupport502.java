package com.blacklistclient;

import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_12249;
import net.minecraft.class_4587;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_7833;

public final class ClientSupport502 extends class_591 {
   private final class_572<class_10034> Z;
   private final class_630 q;
   private final class_630 G;
   private final class_630 B;
   private final class_630 o;
   private final class_630 M;
   private final class_630 U;
   private final class_10055 k = new class_10055();
   private VertexDrawingSupport407.o R;
   private float g;
   private float O;
   private float t;

   public ClientSupport502(class_630 var1) {
      this(var1, false);
   }

   public ClientSupport502(class_630 var1, boolean var2) {
      super(var1, var2);
      this.Z = new class_572<>(var1, class_12249::method_76000);
      this.q = var1.method_32086("head");
      this.G = var1.method_32086("body");
      this.B = var1.method_32086("right_arm");
      this.o = var1.method_32086("left_arm");
      this.M = var1.method_32086("right_leg");
      this.U = var1.method_32086("left_leg");
   }

   public void W(ClientState823.Type_k var1) {
      this.o(var1, null);
   }

   public void o(ClientState823.Type_k var1, ClientState823.h var2) {
      this.k.field_53328 = var1.ageInTicks();
      this.k.field_53450 = var1.walkPosition();
      this.k.field_53451 = var1.walkSpeed();
      this.k.field_53447 = (float)Math.toDegrees(var1.headYaw());
      this.k.field_53448 = (float)Math.toDegrees(var1.headPitch());
      this.k.field_53410 = (var2 != null && var2.crouch());
      VertexDrawingSupport407.o(this.k, var1);
      this.Z.method_17087(this.k);
      if (var2 != null && !(var2.weight() <= 0.0F)) {
         float var3 = var2.weight();
         m(this.B, var2.rightArmX(), var2.rightArmZ(), var3);
         m(this.o, var2.leftArmX(), var2.leftArmZ(), var3);
         m(this.M, var2.rightLegX(), var2.rightLegZ(), var3);
         m(this.U, var2.leftLegX(), var2.leftLegZ(), var3);
         this.q.field_3674 = this.q.field_3674 + var2.headRoll() * var3;
      }
   }

   private static void m(class_630 var0, float var1, float var2, float var3) {
      var0.field_3654 = var0.field_3654 + (var1 - var0.field_3654) * var3;
      var0.field_3674 = var0.field_3674 + (var2 - var0.field_3674) * var3;
   }

   public void C(float var1, float var2, float var3) {
      this.g = var1;
      this.O = var2;
      this.t = var3;
   }

   public void A(class_4587 var1) {
      if (this.g != 0.0F || this.O != 0.0F || this.t != 0.0F) {
         var1.method_46416(this.O, this.t, 0.0F);
         var1.method_49278(class_7833.field_40718.rotation(this.g), 0.0F, -1.251F, 0.0F);
      }
   }

   class_10055 P() {
      return this.k;
   }

   class_630 l$asclass_630() {
      return this.q;
   }

   class_630 v() {
      return this.G;
   }

   class_630 t() {
      return this.M;
   }

   class_630 b() {
      return this.U;
   }

   void x(VertexDrawingSupport407.o var1) {
      this.R = var1;
      ClientData821 var2 = var1 == null ? null : var1.korblox();
      this.q.field_3665 = !(var1 != null && var1.headless());
      this.M.field_3665 = !(var2 != null && var2.right());
      this.U.field_3665 = !(var2 != null && var2.left());
   }

   VertexDrawingSupport407.o l$asgm_o() {
      return this.R;
   }
}
