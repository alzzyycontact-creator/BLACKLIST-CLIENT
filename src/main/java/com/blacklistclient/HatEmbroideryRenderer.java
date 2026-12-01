package com.blacklistclient;

import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class HatEmbroideryRenderer {
   public static final int S = 16;
   public static final double P = 0.25;
   public static final double W = 0.0315;
   public static final double m = 0.085;
   private static final double c = 0.028;
   private static final int k = 48;
   private static final int h = 12;
   private static final int s = 8;
   private static final int l = 10;
   private static HatEmbroideryRenderer.x H;

   private HatEmbroideryRenderer() {
   }

   public static List<HatEmbroideryRenderer.g> J(double var0, double var2, double var4) {
      HatEmbroideryRenderer.x var6 = H;
      if (var6 != null && var6.radius == var0 && var6.height == var2 && var6.offset == var4) {
         return var6.quads;
      }

      List<com.blacklistclient.HatEmbroideryRenderer.g> var7 = y(var0, var2, var4);
      H = new HatEmbroideryRenderer.x(var0, var2, var4, var7);
      return var7;
   }

   private static double[] H(double var0) {
      double var2 = Math.signum(var0);
      double var4 = Math.abs(var0);
      double var6 = 0.222;
      if (var4 <= var6) {
         return new double[]{var0, 0.0, 0.0, 1.0};
      } else {
         double var8 = var4 - var6;
         double var10 = 0.0439822971502571;
         if (var8 <= var10) {
            double var12 = var8 / 0.028;
            return new double[]{var2 * (var6 + 0.028 * Math.sin(var12)), 0.028 * (Math.cos(var12) - 1.0), var2 * Math.sin(var12), Math.cos(var12)};
         } else {
            return new double[]{var2 * 0.25, -0.028 - (var8 - var10), var2, 0.0};
         }
      }
   }

   private static double[] e(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = Math.min(1.0, Math.hypot(var0, var2));
      double[] var14 = H(var0 * var4);
      double[] var15 = H(0.085 + var2 * var4);
      double var16 = var14[2];
      double var18 = var14[3] * var15[3];
      double var20 = var15[2];
      double var22 = Math.sqrt(var16 * var16 + var18 * var18 + var20 * var20);
      var16 /= var22;
      var18 /= var22;
      var20 /= var22;
      double var24 = var6 * Math.max(0.0, 1.0 - var12 * var12) * var14[3] * var15[3];
      double var26 = 0.0315 + var8 + var24 + var10;
      return new double[]{var14[0] + var16 * var26, var14[1] + var15[1] + var18 * var26, var15[0] + var20 * var26, var16, var18, var20, var12};
   }

   private static double r(double var0, double var2, double var4) {
      return 0.66 + 0.3 * Math.max(0.0, var2) + 0.14 * Math.max(0.0, var0 * -0.5 + var4 * -0.3 + var2 * 0.6);
   }

   private static HatEmbroideryRenderer.r v(double var0, double var2, double var4, double var6, double var8, double var10) {
      double[] var12 = e(var2 * Math.cos(var0), var2 * Math.sin(var0), var4, var6, var8, 0.0);
      return new HatEmbroideryRenderer.r(var12[0], var12[1], var12[2], r(var12[3], var12[4], var12[5]) * var10);
   }

   private static List<HatEmbroideryRenderer.g> y(double var0, double var2, double var4) {
      ArrayList<com.blacklistclient.HatEmbroideryRenderer.g> var6 = new ArrayList<>(816);
      double var7 = 0.1308996938995747;

      for (int var9 = 0; var9 < 12; var9++) {
         double var10 = var9 / 12.0;
         double var12 = (var9 + 1) / 12.0;

         for (int var14 = 0; var14 < 48; var14++) {
            var6.add(
               new HatEmbroideryRenderer.g(
                  v(var14 * var7, var10, var0, var2, var4, a(var14, var9)),
                  v(var14 * var7, var12, var0, var2, var4, a(var14, var9 + 1)),
                  v((var14 + 1) * var7, var12, var0, var2, var4, a(var14 + 1, var9 + 1)),
                  v((var14 + 1) * var7, var10, var0, var2, var4, a(var14 + 1, var9)),
                  false,
                  false
               )
            );
         }
      }

      double var18 = 0.0315 + var4 - 0.001;

      for (int var11 = 0; var11 < 48; var11++) {
         HatEmbroideryRenderer.r var20 = v(var11 * var7, 1.0, var0, var2, var4, 0.7);
         HatEmbroideryRenderer.r var13 = v((var11 + 1) * var7, 1.0, var0, var2, var4, 0.7);
         var6.add(new HatEmbroideryRenderer.g(var20, I(var20, var11 * var7, var0, var2, var4, var18), I(var13, (var11 + 1) * var7, var0, var2, var4, var18), var13, false, false));
      }

      i(var6, var0, var2, var4);

      for (int var19 = 0; var19 < 96; var19++) {
         double var21 = var19 * var7 / 2.0;
         double var22 = (var19 + 1) * var7 / 2.0;
         double var16 = var19 % 2 == 0 ? 1.06 : 0.88;
         var6.add(
            new HatEmbroideryRenderer.g(
               s(var21, 0.875, var0, var2, var4, var16),
               s(var21, 0.965, var0, var2, var4, var16),
               s(var22, 0.965, var0, var2, var4, var16),
               s(var22, 0.875, var0, var2, var4, var16),
               false,
               true
            )
         );
      }

      return List.copyOf(var6);
   }

   private static double a(int var0, int var1) {
      double var2 = Math.floorMod(var0, 6) == 0 && var1 > 0 ? 0.78 : 1.0;
      return var2 * (var1 % 2 == 0 ? 1.02 : 0.97);
   }

   private static HatEmbroideryRenderer.r I(HatEmbroideryRenderer.r var0, double var1, double var3, double var5, double var7, double var9) {
      double[] var11 = e(Math.cos(var1), Math.sin(var1), var3, var5, var7, -var9);
      return new HatEmbroideryRenderer.r(var11[0], var11[1], var11[2], var0.light * 0.75);
   }

   private static HatEmbroideryRenderer.r s(double var0, double var2, double var4, double var6, double var8, double var10) {
      double[] var12 = e(var2 * Math.cos(var0), var2 * Math.sin(var0), var4, var6, var8, 0.0035);
      return new HatEmbroideryRenderer.r(var12[0], var12[1], var12[2], r(var12[3], var12[4], var12[5]) * var10);
   }

   private static void i(List<HatEmbroideryRenderer.g> quads, double radius, double height, double offset) {
      for (BlackListBrandShape.Run run : BlackListBrandShape.EMBLEM_RUNS) {
         double x1 = run.x() * 0.72;
         double z1 = run.y() * 0.72;
         double x2 = (run.x() + run.width()) * 0.72;
         double z2 = (run.y() + run.height()) * 0.72;
         quads.add(new HatEmbroideryRenderer.g(
            k(x1, z1, radius, height, offset, 0.0045),
            k(x2, z1, radius, height, offset, 0.0045),
            k(x2, z2, radius, height, offset, 0.0045),
            k(x1, z2, radius, height, offset, 0.0045),
            true, false
         ));
      }
   }

   private static HatEmbroideryRenderer.r k(double var0, double var2, double var4, double var6, double var8, double var10) {
      double[] var12 = e(var0, var2, var4, var6, var8, var10);
      return new HatEmbroideryRenderer.r(var12[0], var12[1], var12[2], r(var12[3], var12[4], var12[5]) * 1.1);
   }

   public static void H(VectorGeometrySupport410 var0, Matrix4f var1, double var2, double var4, double var6, int var8, int var9, boolean var10, double var11) {
      List<com.blacklistclient.HatEmbroideryRenderer.g> var13 = J(var2, var4, var6);
      int var14 = AwtGeometrySupport329.W(var8, var9, 0.72);
      var0.blend(ParticleSpawnParameters.Blend.G);
      var0.solid((var8 >>> 24) / 255.0 >= 0.995);

      try {
         for (HatEmbroideryRenderer.g var16 : var13) {
            if (!var16.hem || var10) {
               int var17 = var16.symbol ? var9 : (var16.hem ? var14 : var8);
               c(var0, var1, var16.a, var17, var11);
               c(var0, var1, var16.b, var17, var11);
               c(var0, var1, var16.c, var17, var11);
               c(var0, var1, var16.d, var17, var11);
            }
         }
      } finally {
         var0.solid(false);
      }
   }

   private static void c(VectorGeometrySupport410 var0, Matrix4f var1, HatEmbroideryRenderer.r var2, int var3, double var4) {
      var0.modelVertex(var1, (float)var2.x, (float)(-0.5 - var2.rise), (float)var2.z, h(var3, var2.light * var4));
   }

   static int h(int var0, double var1) {
      return var0 & 0xFF000000 | Y(var0 >> 16, var1) << 16 | Y(var0 >> 8, var1) << 8 | Y(var0, var1);
   }

   private static int Y(int var0, double var1) {
      return Math.min((int)((var0 & 0xFF) * var1), 255);
   }

   public record g(HatEmbroideryRenderer.r a, HatEmbroideryRenderer.r b, HatEmbroideryRenderer.r c, HatEmbroideryRenderer.r d, boolean symbol, boolean hem) {
   }

   public record r(double x, double rise, double z, double light) {
   }

   private record x(double radius, double height, double offset, List<HatEmbroideryRenderer.g> quads) {
   }
}
