package com.blacklistclient;

import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Vector2f;

public final class GuiDrawingSupport601 {
   private static final class_2960 z = class_2960.method_60655("blacklist-client", "textures/gui/glass/fill.png");
   private static final class_2960 Y = class_2960.method_60655("blacklist-client", "textures/gui/glass/rim.png");
   private static final int[] N = new int[]{0, 48, 80};
   private static final int[] U = new int[]{48, 32, 48};
   static final double i = 6.0;

   private GuiDrawingSupport601() {
   }

   private static void a(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var7 = ClientSupport373.R(var7);
      if (var4 > 0 && var5 > 0 && var7 >>> 24 != 0) {
         int var8 = Math.min(var6, Math.min(var4, var5) / 2);

         for (int var9 = 0; var9 < 3; var9++) {
            int var10 = var9 == 0 ? var3 : (var9 == 1 ? var3 + var8 : var3 + var5 - var8);
            int var11 = var9 == 1 ? var5 - 2 * var8 : var8;
            if (var11 > 0) {
               for (int var12 = 0; var12 < 3; var12++) {
                  int var13 = var12 == 0 ? var2 : (var12 == 1 ? var2 + var8 : var2 + var4 - var8);
                  int var14 = var12 == 1 ? var4 - 2 * var8 : var8;
                  if (var14 > 0) {
                     var0.method_25293(
                        class_10799.field_56883,
                        var1,
                        var13,
                        var10,
                        N[var12],
                        N[var9],
                        var14,
                        var11,
                        U[var12],
                        U[var9],
                        128,
                        128,
                        var1.equals(Y) ? AwtGeometrySupport329.R(var7, var9 == 0 ? 1.0 : (var9 == 1 ? 0.55 : 0.28)) : var7
                     );
                  }
               }
            }
         }
      }
   }

   public static void B(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      RenderPipelineSupport779.r(var0, var1, var2, var3, var4, var5, var6);
   }

   static void S(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      a(var0, z, var1, var2, var3, var4, var5, var6);
   }

   static void t(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      a(var0, Y, var1, var2, var3, var4, var5, var6);
   }

   public static void i(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, double var8) {
      B(var0, var1, var2, var3, var4, var5, AwtGeometrySupport329.W(var6, var7, 0.6));
      RenderPipelineSupport779.A(var0, var1, var2, var3, var4, var5, AwtGeometrySupport329.R(ClientData346.o, var8), AwtGeometrySupport329.R(ClientData346.J, var8));
   }

   public static void W(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, double var7) {
      i(var0, var1, var2, var3, var4, var5, var6, var6, var7);
   }

   public static void W(class_332 var0, int var1, int var2, int var3, int var4) {
      T(var0, var1, var2, var3, var4);
      Y(var0, var1, var2, var3, var4);
   }

   public static void T(class_332 var0, int var1, int var2, int var3, int var4) {
      int var5 = class_310.method_1551().field_1687 != null ? 1 : 0;
      int var6 = var5 != 0 && !GuiDrawingSupport532.T() && RenderPipelineSupport686.P$asboolean() ? 1 : 0;
      if (var6 != 0) {
         Vector2f var7 = var0.method_51448().transformPosition(var1, var2, new Vector2f());
         float var8 = var3 * var0.method_51448().m00();
         float var9 = var3 * var0.method_51448().m01();
         float var10 = var4 * var0.method_51448().m10();
         float var11 = var4 * var0.method_51448().m11();
         RenderPipelineSupport686.A(
            Math.round(var7.x + Math.min(0.0F, var8) + Math.min(0.0F, var10)),
            Math.round(var7.y + Math.min(0.0F, var9) + Math.min(0.0F, var11)),
            Math.round(Math.abs(var8) + Math.abs(var10)),
            Math.round(Math.abs(var9) + Math.abs(var11))
         );
      }

      o(var0, var1, var2, var3, var4);
      B(var0, var1, var2, var3, var4, ClientData346.j, var5 != 0 && var6 == 0 ? ClientData346.X() : ClientData346.Z);
      if (ClientData346.d()) {
         RenderPipelineSupport779.F(var0, var1, var2, var3, var4 * 0.5F, ClientData346.j, AwtGeometrySupport329.D(ClientData346.a, 0.07 * ClientData346.v()), AwtGeometrySupport329.D(ClientData346.a, 0.0));
      }
   }

   public static void z(class_332 var0, int var1, int var2, int var3, int var4) {
      BlackListClient var5 = BlackListClient.b();
      int var6 = var5 != null && !var5.e().F().k ? 0 : 1;
      double var7 = var6 != 0 ? 0.5 + 0.5 * Math.sin(System.nanoTime() / 1.0E9 * 1.6) : 0.5;
      a(var0, var1, var2, var3, var4, ClientData346.j, 14.0F, AwtGeometrySupport329.D(ClientData346.a, (0.12 + 0.05 * var7) * ClientData346.v()));
   }

   public static void Y(class_332 var0, int var1, int var2, int var3, int var4) {
      if (ClientData346.d()) {
         RenderPipelineSupport779.A(var0, var1, var2, var3, var4, ClientData346.j, AwtGeometrySupport329.W(ClientData346.o, AwtGeometrySupport329.D(ClientData346.a, 0.5), 0.65 * ClientData346.v()), ClientData346.J);
      } else {
         RenderPipelineSupport779.A(var0, var1, var2, var3, var4, ClientData346.j, ClientData346.o, ClientData346.J);
      }
   }

   public static void N(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, double var7) {
      if (ClientData346.d() && var7 > 0.0) {
         RenderPipelineSupport779.K(var0, var1, var2, var3, var4, var5, 10.0F + 6.0F * (float)var7, AwtGeometrySupport329.R(ClientData346.PX, 0.35 * var7), AwtGeometrySupport329.R(ClientData346.PX, 0.7 * var7));
      }

      B(var0, var1, var2, var3, var4, var5, var6);
      RenderPipelineSupport779.A(var0, var1, var2, var3, var4, var5, ClientData346.o, ClientData346.o);
   }

   public static void a(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (ClientData346.d() && RenderPipelineSupport686.O != RenderPipelineSupport686.t.A) {
         RenderPipelineSupport779.K(var0, var1, var2, var3, var4, var5, var6, var7, var7);
      }
   }

   public static void T(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (ClientData346.d()) {
         BlackListClient var7 = BlackListClient.b();
         double var8 = var7 != null && !var7.e().F().k ? 0.0 : System.nanoTime() / 1.0E9 / 6.0;
         RenderPipelineSupport779.X(var0, var1, var2, var3, var4, var5, RenderPipelineSupport686.O == RenderPipelineSupport686.t.A ? 0.0F : 6.0F, var8, var6);
      }
   }

   public static void x(class_332 var0, int var1, int var2, int var3, int var4, double var5) {
      j(var0, var1, var2, var3, var4, ClientData346.d() ? Math.min(8, var4 / 2) : ClientData346.m, var5);
   }

   public static void j(class_332 var0, int var1, int var2, int var3, int var4, int var5, double var6) {
      if (!ClientData346.d()) {
         W(var0, var1, var2, var3, var4, var5, ClientData346.B, 0.5 + 0.6 * var6);
         if (var6 > 0.001) {
            RenderPipelineSupport779.A(var0, var1, var2, var3, var4, var5, AwtGeometrySupport329.D(ClientData346.H, 0.45 * var6), AwtGeometrySupport329.D(ClientData346.H, 0.25 * var6));
         }
      } else {
         int var8 = ClientData346.X(var1, ClientData346.B);
         if (var6 > 0.001) {
            RenderPipelineSupport779.K(var0, var1, var2, var3, var4, var5, 7.0F, AwtGeometrySupport329.D(var8, 0.24 * var6), AwtGeometrySupport329.D(var8, 0.24 * var6));
         }

         B(var0, var1, var2, var3, var4, var5, AwtGeometrySupport329.W(ClientData346.B, ClientData346.K, 0.5 * var6));
         RenderPipelineSupport779.A(var0, var1, var2, var3, var4, var5, AwtGeometrySupport329.W(ClientData346.o, AwtGeometrySupport329.D(var8, 0.9), var6), AwtGeometrySupport329.W(ClientData346.J, AwtGeometrySupport329.D(var8, 0.9), var6));
      }
   }

   public static void F(class_332 var0, int var1, int var2, int var3, int var4) {
      if (ClientData346.d()) {
         N(var0, var1, var2, var3, var4, ClientData346.U, AwtGeometrySupport329.W(ClientData346.M, ClientData346.g | 0xFF000000, 0.35), 1.0);
      } else {
         B(var0, var1, var2, var3, var4, ClientData346.V, ClientData346.I);
         GuiDrawingSupport414.q(var0, var1, var2 + 4, Math.max(0, var4 - 8), true, ClientData346.o);
      }
   }

   public static void C(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      if (ClientData346.d()) {
         RenderPipelineSupport779.X(var0, var1 - 1, var2 - 1, var3 + 2, var4 + 2, var5 + 1, AwtGeometrySupport329.D(ClientData346.X(var1, ClientData346.M), 0.85));
      } else {
         RenderPipelineSupport779.A(var0, var1 - 1, var2 - 1, var3 + 2, var4 + 2, var5 + 1, AwtGeometrySupport329.R(ClientData346.H, 0.55), AwtGeometrySupport329.R(ClientData346.H, 0.3));
      }
   }

   public static void F(class_332 var0, int var1, int var2, int var3, int var4, double var5, boolean var7) {
      W(var0, var1, var2, var3, var4, ClientData346.m, AwtGeometrySupport329.W(ClientData346.M, ClientData346.K, var7 ? 1.0 : var5), 0.6 + var5 * 0.4);
   }

   public static void E(class_332 var0, int var1, int var2, boolean var3) {
      s(var0, var1, var2, var3 ? 1.0 : 0.0);
   }

   public static void s(class_332 var0, int var1, int var2, double var3) {
      c(var0, var1, var2, var3, ClientData346.P(var1), ClientData515.controlInk(ClientData346.d) == -15132391);
   }

   public static void c(class_332 var0, int var1, int var2, double var3, int var5, boolean var6) {
      double var7 = Math.clamp(var3, 0.0, 1.0);
      int var9 = ClientData515.readableAccent(var5, ClientData346.M | 0xFF000000);
      int var10 = ClientData515.controlInk(var9);
      if (ClientData346.d()) {
         var10 = ClientData515.contrast(-1, var9) >= 2.2 ? -1 : -15132388;
         int var17 = var6 ? -2894888 : AwtGeometrySupport329.W(ClientData346.C | 0xFF000000, ClientData346.H, 0.12);
         int var18 = var6 ? -1 : -3552816;
         switch (ClientData346.x().switches()) {
            case "Square":
               v(var0, var1, var2, var7, var9, var17, AwtGeometrySupport329.W(var18, var10, var7), var6);
               return;
            case "Minimal":
               v(var0, var1, var2, var7, var9, var17, var6);
               return;
            default:
               if (var7 > 0.01) {
                  a(var0, var1, var2, 24.0F, 13.0F, 6.5F, 5.0F, AwtGeometrySupport329.D(var9, 0.35 * var7));
               }

               RenderPipelineSupport779.r(var0, var1, var2, 24.0F, 13.0F, 6.5F, AwtGeometrySupport329.W(var17, var9, var7));
               if (var7 > 0.01) {
                  RenderPipelineSupport779.u(var0, var1, var2, 24.0F, 13.0F, 6.5F, AwtGeometrySupport329.D(ClientData346.f, 0.0), AwtGeometrySupport329.D(ClientData346.f, 0.55 * var7));
               }

               if (var7 < 0.999) {
                  RenderPipelineSupport779.A(var0, var1, var2, 24.0F, 13.0F, 6.5F, AwtGeometrySupport329.R(ClientData346.o, 1.0 - var7), AwtGeometrySupport329.R(ClientData346.J, 1.0 - var7));
               }

               float var19 = (float)(3.15 * (1.0 - Math.abs(var7 * 2.0 - 1.0)));
               float var20 = 9.0F + var19;
               float var15 = var1 + 2 + (float)(11.0 * var7) - var19 * (float)var7;
               RenderPipelineSupport779.K(var0, var15, var2 + 2, var20, 9.0F, 4.5F, 3.0F, 1207959552, 1509949440);
               RenderPipelineSupport779.r(var0, var15, var2 + 2, var20, 9.0F, 4.5F, AwtGeometrySupport329.W(var18, var10, var7));
               if (var6) {
                  RenderPipelineSupport779.A(var0, var15, var2 + 2, var20, 9.0F, 4.5F, 469762048, 704643072);
               }
         }
      } else {
         int var11 = AwtGeometrySupport329.W(var6 ? -9143678 : -12961217, var9, var7);
         W(var0, var1 + 1, var2 + 1, 22, 12, 6, var11, 0.35);
         int var12 = var1 + 3 + (int)Math.round(var7 * 10.0);
         B(var0, var12, var2 + 3, 8, 8, 4, 939524096);
         B(var0, var12, var2 + 3, 8, 8, 4, AwtGeometrySupport329.W(-1776408, var10, var7));
      }
   }

   private static void v(class_332 var0, int var1, int var2, double var3, int var5, int var6, int var7, boolean var8) {
      if (var3 > 0.01) {
         a(var0, var1, var2, 24.0F, 13.0F, 2.5F, 5.0F, AwtGeometrySupport329.D(var5, 0.3 * var3));
      }

      RenderPipelineSupport779.r(var0, var1, var2, 24.0F, 13.0F, 2.5F, AwtGeometrySupport329.W(var6, var5, var3));
      if (var3 < 0.999) {
         RenderPipelineSupport779.A(var0, var1, var2, 24.0F, 13.0F, 2.5F, AwtGeometrySupport329.R(ClientData346.o, 1.0 - var3), AwtGeometrySupport329.R(ClientData346.J, 1.0 - var3));
      }

      float var9 = var1 + 2 + (float)(11.0 * var3);
      RenderPipelineSupport779.K(var0, var9, var2 + 2, 9.0F, 9.0F, 1.5F, 2.5F, 1073741824, 1342177280);
      RenderPipelineSupport779.r(var0, var9, var2 + 2, 9.0F, 9.0F, 1.5F, var7);
      if (var8) {
         RenderPipelineSupport779.A(var0, var9, var2 + 2, 9.0F, 9.0F, 1.5F, 469762048, 704643072);
      }
   }

   private static void v(class_332 var0, int var1, int var2, double var3, int var5, int var6, boolean var7) {
      RenderPipelineSupport779.r(var0, var1 + 1, var2 + 4, 22.0F, 5.0F, 2.5F, AwtGeometrySupport329.W(var6, AwtGeometrySupport329.D(var5, 0.55), var3));
      float var8 = 5.5F;
      float var9 = var1 + 1 + var8 + (float)((22.0F - 2.0F * var8) * var3);
      RenderPipelineSupport779.K(var0, var9 - var8, var2 + 1, 2.0F * var8, 2.0F * var8, var8, 2.5F, 1073741824, 1342177280);
      int var10 = AwtGeometrySupport329.W(var7 ? -1 : -1776408, var5 | 0xFF000000, var3);
      RenderPipelineSupport779.r(var0, var9 - var8, var2 + 1, 2.0F * var8, 2.0F * var8, var8, var10);
      float var11 = var8 * 0.42F;
      RenderPipelineSupport779.r(var0, var9 - var11, var2 + 1 + var8 - var11, 2.0F * var11, 2.0F * var11, var11, AwtGeometrySupport329.W(AwtGeometrySupport329.D(ClientData346.d, 0.6), -1, var3));
   }

   public static void t(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      if (var4 > var3) {
         int var6 = Math.min(var3, Math.max(18, var3 * var3 / var4));
         int var7 = (int)((double)(var3 - var6) * var5 / (var4 - var3));
         B(var0, var1, var2 + var7, 2, var6, 1, ClientData346.d() ? AwtGeometrySupport329.D(ClientData346.PH, 0.4) : -2139654281);
      }
   }

   public static void e(class_332 var0, int var1, int var2, int var3, int var4, double var5) {
      W(var0, var1, var2, var3, var4, ClientData346.X, AwtGeometrySupport329.R(ClientData346.Z, var5), var5 * 0.7);
   }

   public static void l(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      a(var0, var1, var2, var3, var4, ClientData346.V, var5);
   }

   public static void a(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      RenderPipelineSupport779.A(var0, var1, var2, var3, var4, var5, var6, AwtGeometrySupport329.R(var6, 0.28));
   }

   public static void o(class_332 var0, int var1, int var2, int var3, int var4) {
      f(var0, var1, var2, var3, var4, ClientData346.j);
   }

   public static void f(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      if (ClientData346.d()) {
         RenderPipelineSupport779.K(var0, var1, var2, var3, var4, var5, 30.0F, AwtGeometrySupport329.R(ClientData346.PX, 0.25), ClientData346.PX);
         RenderPipelineSupport779.K(var0, var1, var2, var3, var4, var5, 6.0F, AwtGeometrySupport329.R(ClientData346.PX, 0.45), AwtGeometrySupport329.R(ClientData346.PX, 0.7));
      } else {
         for (byte var6 = 8; var6 >= 2; var6 -= 2) {
            B(var0, var1 - var6, var2 - var6 + 5, var3 + var6 * 2, var4 + var6 * 2, ClientData346.j + var6, 150994944);
         }
      }
   }
}
