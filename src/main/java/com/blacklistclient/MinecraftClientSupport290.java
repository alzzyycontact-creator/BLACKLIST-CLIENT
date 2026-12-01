package com.blacklistclient;

import java.util.ArrayList;
import net.minecraft.class_1041;
import net.minecraft.class_1268;
import net.minecraft.class_310;

public final class MinecraftClientSupport290 {
   private static final RenderPipelineSupport766 N = new RenderPipelineSupport766("ViewModel outline");
   private static class_1268 W;
   private static class_1268 D;
   private static boolean v;

   public static void k(class_1268 var0, class_1268 var1) {
      W = var0;
      D = var1;
   }

   private static boolean H$asboolean() {
      class_310 var0 = class_310.method_1551();
      return RenderSystemSupport270.f() && var0.field_1690.method_31044().method_31034() && !var0.field_1690.field_1842;
   }

   public static boolean V() {
      if (!H$asboolean()) {
         H$asvoid();
         return false;
      } else {
         v = true;
         return N.P();
      }
   }

   public static void q() {
      if (!H$asboolean()) {
         H$asvoid();
      } else {
         class_1041 var0 = class_310.method_1551().method_22683();
         double var1 = (double)var0.method_4489() / Math.max(1, var0.method_4486());
         float var3 = (float)Math.max(2.0, var1);
         int var4 = (int)Math.ceil(var3 * 2.0F) + 2;
         ArrayList<com.blacklistclient.RenderPipelineSupport766.Type_e> var5 = new ArrayList<>(2);

         for (class_1268 var9 : class_1268.values()) {
            RenderSystemSupport270.s var10 = RenderSystemSupport270.n(var9);
            if (var10 != null) {
               int var11 = var9 == W ? AwtGeometrySupport329.D(ClientData346.a, 0.95) : (var9 == D ? -922746881 : 1627389951);
               var5.add(
                  new RenderPipelineSupport766.Type_e(
                     (int)Math.floor(var10.x() * var1) - var4,
                     (int)Math.floor(var10.y() * var1) - var4,
                     (int)Math.ceil(var10.width() * var1) + var4 * 2,
                     (int)Math.ceil(var10.height() * var1) + var4 * 2,
                     new ClientData251.e(var11, var11, var3, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, false)
                  )
               );
            }
         }

         N.b(var5);
      }
   }

   public static void H$asvoid() {
      if (v) {
         v = false;
         D = null;
         W = null;
         N.close();
      }
   }

   private MinecraftClientSupport290() {
   }
}
