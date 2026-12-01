package com.blacklistclient;

import com.blacklistclient.module.Module;
import java.util.List;
import net.minecraft.class_12075;
import net.minecraft.class_310;

final class MinecraftClientSupport353 {
   private static List<MinecraftClientSupport542> f = List.of();

   static void X(List<Module> var0) {
      f = var0.stream().filter(var0x -> var0x instanceof MinecraftClientSupport542).map(var0x -> (MinecraftClientSupport542)var0x).toList();
   }

   static void X(class_310 var0) {
      for (MinecraftClientSupport542 var2 : f) {
         if (y(var2)) {
            RenderSystemSupport765.y(var2.effectName(), () -> var2.tick(var0));
         }
      }
   }

   static void i(float var0, class_12075 var1) {
      for (MinecraftClientSupport542 var3 : f) {
         if (y(var3)) {
            RenderSystemSupport765.y(var3.effectName(), () -> {
               long var3x = ClientSupport277.X();

               try {
                  var3.prepare(var0, var1);
               } finally {
                  ClientSupport277.w(var3.effectName() + " preparation CPU", var3x);
               }
            });
         }
      }
   }

   static void r(WorldEffectRenderer var0, boolean var1) {
      if (!var1 || ClientSupport244.r != RenderPipelineSupport686.t.A) {
         for (MinecraftClientSupport542 var3 : f) {
            if (y(var3)) {
               RenderSystemSupport765.y(var3.effectName(), () -> {
                  long var3x = ClientSupport277.X();

                  try {
                     var3.render(var0, var1);
                  } finally {
                     var0.I(false);
                     var0.blend(ParticleSpawnParameters.Blend.G);
                     ClientSupport277.w(var3.effectName() + (var1 ? " glow CPU" : " base CPU"), var3x);
                  }
               });
            }
         }
      }
   }

   private static boolean y(MinecraftClientSupport542 var0) {
      return !(var0 instanceof Module var1 && !var1.isRuntimeActive());
   }

   static boolean p() {
      return ClientSupport244.r != RenderPipelineSupport686.t.A && f.stream().anyMatch(var0 -> y(var0) && !RenderSystemSupport765.J(var0.effectName()) && var0.glowing());
   }

   static boolean s() {
      return ClientSupport244.r != RenderPipelineSupport686.t.A && f.stream().anyMatch(var0 -> y(var0) && !RenderSystemSupport765.J(var0.effectName()) && var0.soft());
   }

   static void V() {
      for (MinecraftClientSupport542 var1 : f) {
         i(var1.effectName());
      }
   }

   static void i(String var0) {
      for (MinecraftClientSupport542 var2 : f) {
         if (var2.effectName().equals(var0)) {
            try {
               var2.clear();
            } catch (RuntimeException var4) {
               ClientLog.O("Render", "Effect cleanup failed: " + var0, var4);
            }
         }
      }
   }

   private MinecraftClientSupport353() {
   }
}
