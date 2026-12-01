package com.blacklistclient;

import com.blacklistclient.module.PlayerModelModule;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_591;

public final class MinecraftClientSupport295 {
   private static final class_2960 d = z("models/emotes/diamond_pickaxe/mesh.bin");
   private static final class_2960 T = z("models/emotes/diamond_pickaxe/albedo.png");
   private static float[] u;
   private static long W = -1L;
   private static long n = -1L;

   private MinecraftClientSupport295() {
   }

   private static class_2960 z(String var0) {
      return class_2960.method_60655("blacklist-client", var0);
   }

   public static boolean V(class_591 var0, class_10055 var1, class_4587 var2, class_11659 var3, int var4) {
      ClientContract604 var5 = (ClientContract604)var1;
      float var6 = var5.blacklist$emoteWeight();
      if (!(var6 <= 0.0F) && "crypto_rock".equals(var5.blacklist$emoteProp())) {
         PlayerModelModule var7 = PlayerModelModule.h$asPlayerModelModule();
         if (var7 != null && var7.g(var1)) {
            return false;
         }

         if (!s()) {
            return false;
         }

         float[] var8 = var5.blacklist$emoteSample();
         int var9 = JsonConfigurationSupport283.x.z.ordinal() * 10;
         double var10 = J(var8[var9 + 7], 1.0) * var6;
         if (var10 < 0.001) {
            return true;
         }

         var2.method_22903();

         try {
            var0.method_63512().method_22703(var2);
            ClientData825.i(
               var2,
               J(var8[var9], 0.0),
               J(var8[var9 + 1], 0.0),
               J(var8[var9 + 2], 0.0),
               J(var8[var9 + 3], 0.0),
               J(var8[var9 + 4], 0.0),
               J(var8[var9 + 5], 0.0),
               var10
            );
            float[] var12 = u;
            var3.method_73483(var2, class_12249.method_75982(T), (var2x, var3x) -> VertexDrawingSupport822.L(var12, var2x, var3x, var4));
            ClientSupport277.L("Pickaxe quads", var12.length / 8 / 4);
         } finally {
            var2.method_22909();
         }

         return true;
      } else {
         return false;
      }
   }

   private static double J(float var0, double var1) {
      return Float.isNaN(var0) ? var1 : var0;
   }

   private static boolean s() {
      if (n == RenderPipelineSupport686.g) {
         return false;
      }

      if (u != null && W == RenderPipelineSupport686.g) {
         return true;
      }

      try (InputStream var0 = class_310.method_1551().method_1478().getResourceOrThrow(d).method_14482()) {
         class_310.method_1551().method_1478().getResourceOrThrow(T);
         u = ClientSupport324.l(ResourceLoadingSupport806.k(var0));
         W = RenderPipelineSupport686.g;
         ClientLog.G("Emotes", "Pickaxe ready: {} quads, resource generation {}", u.length / 8 / 4, W);
         return true;
      } catch (IOException | RuntimeException var5) {
         n = RenderPipelineSupport686.g;
         u = null;
         ClientLog.u("Emotes", "Pickaxe model unavailable; Crypto Mining shows held items until resource reload", var5);
         return false;
      }
   }
}
