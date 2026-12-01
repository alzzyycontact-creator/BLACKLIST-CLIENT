package com.blacklistclient;

import com.blacklistclient.module.AstralWeaponTrailsModule;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.class_10444;
import net.minecraft.class_10799;
import net.minecraft.class_11659;
import net.minecraft.class_12247;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_777;
import net.minecraft.class_811;
import net.minecraft.class_2350.class_2351;
import org.joml.Vector3fc;

public final class RenderPipelineSupport767 {
   private static final VectorGeometrySupport360[] M = new VectorGeometrySupport360[]{new VectorGeometrySupport360(), new VectorGeometrySupport360()};
   private static final ClientSupport748[] t = new ClientSupport748[]{new ClientSupport748(), new ClientSupport748()};
   private static final LinkedHashMap<class_777, VectorGeometrySupport289.r> k = new LinkedHashMap<>();
   private static final IdentityHashMap<float[], VectorGeometrySupport289.r> j = new IdentityHashMap<>();
   private static int u = -1;
   private static boolean F;
   private static boolean h;

   public static void K() {
      for (VectorGeometrySupport360 var3 : M) {
         var3.p();
      }

      for (ClientSupport748 var7 : t) {
         var7.g();
      }

      k.clear();
      j.clear();
      h = false;
      F = false;
   }

   public static void t(class_1268 var0) {
      int var1 = var0 == class_1268.field_5808 ? 0 : 1;
      M[var1].p();
      t[var1].g();
   }

   public static int h() {
      return M[0].A() + M[1].A();
   }

   public static void n(double var0, double var2) {
      for (VectorGeometrySupport360 var7 : M) {
         var7.x(var0, var2);
      }
   }

   private static boolean u(class_1799 var0) {
      AstralWeaponTrailsModule var1 = AstralWeaponTrailsModule.k();
      return var1 != null && var1.e(var0);
   }

   public static void J(
      class_10444 var0,
      class_4587 var1,
      class_11659 var2,
      class_11659 var3,
      class_1799 var4,
      class_811 var5,
      class_1268 var6,
      float var7,
      float var8,
      int var9,
      int var10,
      int var11
   ) {
      if (u(var4) && var5.method_29998() && !F) {
         RenderPipelineSupport767.Type_k var12 = new RenderPipelineSupport767.Type_k();
         class_11659 var13 = (class_11659)Proxy.newProxyInstance(class_11659.class.getClassLoader(), new Class[]{class_11659.class}, (var2x, var3x, var4x) -> {
            if (var3x.getName().equals("submitItem")) {
               try {
                  List<net.minecraft.class_777> var5x = RenderPipelineSupport415.z(var4x[6]);
                  var12.q((class_4587)var4x[0], var5x);
               } catch (RuntimeException var7x) {
                  l(var7x);
               }
            }

            try {
               return var3x.invoke(var2, var4x);
            } catch (InvocationTargetException var6x) {
               throw var6x.getCause();
            }
         });
         var0.method_65604(var1, var13, var9, var10, var11);
         if (var12.m != null) {
            S(var6, var4, var12.j, var12.m, var7, var7 > 0.0F, var3);
         } else if (!h) {
            h = true;
            ClientLog.v("WeaponTrails", "No usable native sword blade quads; this model keeps ordinary rendering without a guessed trail attachment");
         }
      } else {
         var0.method_65604(var1, var2, var9, var10, var11);
      }
   }

   public static void P(class_1268 var0, class_1799 var1, float[] var2, int var3, class_4587 var4, float var5, boolean var6, class_11659 var7) {
      if (u(var1) && !F) {
         try {
            VectorGeometrySupport289.r var8 = j.get(var2);
            if (var8 == null) {
               var8 = VectorGeometrySupport289.s(var2);
               if (var8 == null) {
                  return;
               }

               if (j.size() >= 12) {
                  j.clear();
               }

               j.put(var2, var8);
            }

            S(var0, var1, var8, var8.transform(var4.method_23760().method_23761(), var3), var5, var6, var7);
         } catch (RuntimeException var9) {
            l(var9);
         }
      }
   }

   private static void S(class_1268 var0, class_1799 var1, VectorGeometrySupport289.r var2, VectorGeometrySupport289.r var3, float var4, boolean var5, class_11659 var6) {
      AstralWeaponTrailsModule var7 = AstralWeaponTrailsModule.k();
      if (u(var1) && !F) {
         long var8 = ClientSupport277.X();

         try {
            if (u != RenderPipelineSupport686.g) {
               K();
               u = RenderPipelineSupport686.g;
            }

            int var10 = var0 == class_1268.field_5808 ? 0 : 1;
            VectorGeometrySupport360 var11 = M[var10];
            VectorGeometrySupport484.b var12 = var7.o();
            ClientSupport277.V("Weapon trail blade captures", 1L);
            ClientSupport277.V("Weapon trail active captures", var5 && var4 > 0.0F ? 1L : 0L);
            ClientSupport277.L(var10 == 0 ? "Weapon trail main swing (milli)" : "Weapon trail offhand swing (milli)", Math.round(var4 * 1000.0F));
            var11.r(t[var10].i(var1, var2), var3.root(), var3.tip(), ClientSupport628.x(), var4, var5, var12.duration(), var7.i());
            VectorGeometrySupport484.m var13 = VectorGeometrySupport484.v(var11.K(), ClientSupport628.x(), var12);
            ClientSupport277.L("Weapon trail history", h());
            ClientSupport277.V("Weapon trail vertices", var13.vertices());
            if (var13.vertices() != 0) {
               RenderPipelineSupport767.p.m();
               if (!var13.body().Q()) {
                  s(var6, var13.body(), false);
               }

               if (!var13.light().Q()) {
                  s(var6, var13.light(), true);
               }

               return;
            }
         } catch (RuntimeException var17) {
            l(var17);
            return;
         } finally {
            ClientSupport277.w("Weapon trails", var8);
         }
      }
   }

   private static void s(class_11659 var0, VectorGeometrySupport484.p var1, boolean var2) {
      var0.method_73529(var2 ? 3 : 2).method_73483(new class_4587(), RenderPipelineSupport767.p.e(var2), (var1x, var2x) -> {
         try {
            for (int var3 = 0; var3 < var1.C(); var3++) {
               var2x.method_56824(var1x, var1.z(var3), var1.h(var3), var1.l(var3)).method_39415(var1.p(var3));
            }
         } catch (RuntimeException var4) {
            l(var4);
         }
      });
   }

   private static void l(RuntimeException var0) {
      for (VectorGeometrySupport360 var4 : M) {
         var4.p();
      }

      if (!F) {
         ClientLog.u("WeaponTrails", "Native blade capture/submission failed; trails suspended until toggle or resource reload", var0);
      }

      F = true;
   }

   private RenderPipelineSupport767() {
   }

   private static final class Type_k {
      VectorGeometrySupport289.r m;
      VectorGeometrySupport289.r j;

      void q(class_4587 var1, List<class_777> var2) {
         if (!var2.isEmpty()) {
            class_777 var3 = (class_777)var2.getFirst();
            VectorGeometrySupport289.r var4 = RenderPipelineSupport767.k.get(var3);
            if (var4 == null) {
               ArrayList<net.minecraft.class_243> var5 = new ArrayList<>(Math.min(4096, var2.size() * 4));

               for (class_777 var7 : var2) {
                  if (var7.comp_3723().method_10166() != class_2351.field_11051) {
                     for (int var8 = 0; var8 < 4 && var5.size() < 4096; var8++) {
                        Vector3fc var9 = var7.method_76648(var8);
                        var5.add(new class_243(var9.x(), var9.y(), var9.z()));
                     }
                  }
               }

               if (var5.size() < 4) {
                  for (class_777 var12 : var2) {
                     for (int var13 = 0; var13 < 4 && var5.size() < 4096; var13++) {
                        Vector3fc var14 = var12.method_76648(var13);
                        var5.add(new class_243(var14.x(), var14.y(), var14.z()));
                     }
                  }
               }

               var4 = VectorGeometrySupport289.y(var5);
               if (var4 == null) {
                  return;
               }

               if (RenderPipelineSupport767.k.size() >= 32) {
                  RenderPipelineSupport767.k.remove(RenderPipelineSupport767.k.keySet().iterator().next());
               }

               RenderPipelineSupport767.k.put(var3, var4);
            }

            VectorGeometrySupport289.r var10 = var4.transform(var1.method_23760().method_23761(), 1);
            if (this.m == null || var10.length() > this.m.length()) {
               this.m = var10;
               this.j = var4;
            }
         }
      }
   }

   private static final class p {
      private static final class_1921 a = i(false);
      private static final class_1921 C = i(true);
      private static int E = -1;

      private static class_1921 i(boolean var0) {
         RenderPipeline var1 = RenderPipeline.builder(new Snippet[]{class_10799.field_56860})
            .withLocation(class_2960.method_60655("blacklist-client", var0 ? "weapon_trail_light" : "weapon_trail_body"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(var0 ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT)
            .withCull(false)
            .build();
         return class_1921.method_75940(
            var0 ? "blacklist_weapon_trail_light" : "blacklist_weapon_trail_body", class_12247.method_75927(var1).method_75937().method_75938()
         );
      }

      static class_1921 e(boolean var0) {
         return var0 ? C : a;
      }

      static void m() {
         if (E != RenderPipelineSupport686.g) {
            RenderPipelineSupport350.a(a.method_73243());
            RenderPipelineSupport350.a(C.method_73243());
            E = RenderPipelineSupport686.g;
            ClientLog.v("WeaponTrails", "Native depth-tested hand ribbon materials validated for generation {}", E);
         }
      }
   }
}
