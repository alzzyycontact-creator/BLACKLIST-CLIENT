package com.blacklistclient;

import net.minecraft.class_12125;
import net.minecraft.class_12126;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_636;
import net.minecraft.class_9334;
import org.jspecify.annotations.Nullable;

public final class ClientSupport758 {
   public static void M(class_1309 var0, class_1268 var1) {
      var0.method_6104(var1);
   }

   public static void H(class_1309 var0, class_1268 var1) {
      var0.method_6104(var1);
   }

   public static boolean l(class_1309 var0) {
      return var0.field_6252;
   }

   public static @Nullable class_1268 z(class_1309 var0) {
      return var0.field_6252 ? var0.field_6266 : null;
   }

   public static int P(class_1309 var0) {
      return var0.field_6279;
   }

   public static boolean E(class_1309 var0) {
      return var0.field_6252 && var0.field_6279 < 0;
   }

   public static class_12126 t(class_1799 var0) {
      return var0.method_75218();
   }

   public static void N(class_636 var0, class_1799 var1) {
      var0.method_75407((class_12125)var1.method_58694(class_9334.field_63631));
   }

   private ClientSupport758() {
   }
}
