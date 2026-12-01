package com.blacklistclient;

import com.blacklistclient.module.HandChamsModule;
import net.minecraft.class_310;

public final class MinecraftClientSupport432 {
   private static final RenderPipelineSupport766 E = new RenderPipelineSupport766("HandChams");
   private static ClientData251.e j;
   private static Object J;
   private static Object H;

   public static boolean c$asboolean() {
      class_310 var0 = class_310.method_1551();
      HandChamsModule var1 = HandChamsModule.Z();
      return var1 != null
         && var1.isRuntimeActive()
         && var0.field_1687 != null
         && var0.field_1724 != null
         && var0.field_1690.method_31044().method_31034()
         && !var0.field_1690.field_1842
         && !var0.field_1724.method_6113()
         && !var0.field_1724.method_7325();
   }

   public static boolean Y() {
      if (!c$asboolean()) {
         c$asvoid();
         return false;
      }

      class_310 var0 = class_310.method_1551();
      if (J != var0.field_1687 || H != var0.field_1724) {
         c$asvoid();
      }

      J = var0.field_1687;
      H = var0.field_1724;
      j = HandChamsModule.Z().C.g(false);
      if (E.P()) {
         return true;
      }

      j = null;
      return false;
   }

   public static void J() {
      if (j != null) {
         if (c$asboolean() && J == class_310.method_1551().field_1687 && H == class_310.method_1551().field_1724) {
            ClientData251.e var0 = j;
            j = null;
            E.H(var0);
         } else {
            c$asvoid();
         }
      }
   }

   public static void P() {
      if (!c$asboolean() || J != null && (J != class_310.method_1551().field_1687 || H != class_310.method_1551().field_1724)) {
         c$asvoid();
      }
   }

   public static void c$asvoid() {
      j = null;
      H = null;
      J = null;
      E.close();
   }

   private MinecraftClientSupport432() {
   }
}
