package com.blacklistclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_6367;
import net.minecraft.class_8030;

public final class GuiCloseSnapshotEffect {
   private static final VertexFormat b = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .build();
   private static final RenderPipeline w = RenderPipeline.builder(new Snippet[]{class_10799.field_56863})
      .withLocation(class_2960.method_60655("blacklist-client", "gui_exit_snapshot"))
      .withVertexShader(class_2960.method_60655("blacklist-client", "gui/snapshot"))
      .withFragmentShader(class_2960.method_60655("blacklist-client", "gui/snapshot"))
      .withSampler("Sampler0")
      .withVertexFormat(b, class_5596.field_27382)
      .build();
   static final double a = 2.0;
   static final double j = 1.6;
   private static class_6367 N;
   private static boolean Y;
   private static int U = -1;
   private final String c;
   private final long C;
   private final double e;
   private final List<GuiCloseSnapshotEffect.Type_b> z;
   private final List<GuiCloseSnapshotEffect.Type_a> h = new ArrayList<>();
   private boolean B;

   private GuiCloseSnapshotEffect(String var1, List<GuiCloseSnapshotEffect.Type_b> var2, int var3) {
      this.c = var1;
      this.z = List.copyOf(var2);
      this.C = System.nanoTime();
      this.e = var3 * (var1.equals("CRT") ? 1.6 : 2.0) * 1000000.0;
      Random var4 = new Random(this.C);

      for (int var5 = 0; var5 < var2.size(); var5++) {
         this.x(var5, (GuiCloseSnapshotEffect.Type_b)var2.get(var5), var4);
      }
   }

   static GuiCloseSnapshotEffect w(String var0, List<GuiCloseSnapshotEffect.Type_b> var1, int var2) {
      if (!var1.isEmpty() && P()) {
         ClientLog.G("GUI", "{} close effect over {} window(s), {} ms", var0, var1.size(), Math.round(var2 * (var0.equals("CRT") ? 1.6 : 2.0)));
         return new GuiCloseSnapshotEffect(var0, var1, var2);
      } else {
         return null;
      }
   }

   private static boolean P() {
      if (U != RenderPipelineSupport686.g) {
         v();
         U = RenderPipelineSupport686.g;
         Y = false;
      }

      if (Y) {
         return false;
      }

      try {
         class_276 var0 = class_310.method_1551().method_1522();
         if (N == null || N.field_1482 != var0.field_1482 || N.field_1481 != var0.field_1481) {
            v();
            RenderPipelineSupport350.a(w);
            N = new class_6367("BlackList ClickGUI exit", var0.field_1482, var0.field_1481, false);
         }

         if (!BinaryBufferSupport771.g(N)) {
            RenderPipelineSupport686.B(N);
         }

         return true;
      } catch (RuntimeException var1) {
         Y = true;
         v();
         ClientLog.u("GUI", "Close effect unavailable; ClickGUI plays its reverse motion until resource reload", var1);
         return false;
      }
   }

   double X() {
      return Math.clamp((System.nanoTime() - this.C) / this.e, 0.0, 1.0);
   }

   boolean k() {
      return this.X() >= 1.0;
   }

   public static void v() {
      if (N != null) {
         N.method_1238();
         N = null;
      }
   }

   void Z(class_332 var1) {
      if (N != null) {
         double var2 = this.X();
         class_1041 var4 = class_310.method_1551().method_22683();
         float var5 = var4.method_4495();
         float var6 = N.field_1482;
         float var7 = N.field_1481;
         class_11231 var8 = class_11231.method_70900(N.method_71639(), RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
         ArrayList<com.blacklistclient.GuiCloseSnapshotEffect.v> var9 = new ArrayList<>();
         float var10 = Float.MAX_VALUE;
         float var11 = Float.MAX_VALUE;
         float var12 = -Float.MAX_VALUE;
         float var13 = -Float.MAX_VALUE;

         for (GuiCloseSnapshotEffect.Type_a var15 : this.h) {
            float[] var16 = var15.at(this, var2);
            if (var16 != null) {
               GuiCloseSnapshotEffect.Type_b var17 = this.z.get(var15.window);
               float var18 = var17.x + var17.width / 2.0F;
               float var19 = var17.y + var17.height / 2.0F;
               GuiCloseSnapshotEffect.v var20 = new GuiCloseSnapshotEffect.v(new float[16], var16[8], var17);

               for (int var21 = 0; var21 < 4; var21++) {
                  var20.data[var21 * 4] = var16[var21 * 2];
                  var20.data[var21 * 4 + 1] = var16[var21 * 2 + 1];
                  var20.data[var21 * 4 + 2] = var15.xs[var21] - var18;
                  var20.data[var21 * 4 + 3] = var15.ys[var21] - var19;
                  var10 = Math.min(var10, var16[var21 * 2]);
                  var11 = Math.min(var11, var16[var21 * 2 + 1]);
                  var12 = Math.max(var12, var16[var21 * 2]);
                  var13 = Math.max(var13, var16[var21 * 2 + 1]);
               }

               var9.add(var20);
            }
         }

         if (!this.B) {
            this.B = true;
            ClientLog.v("GUI", "{} close effect drawing {} of {} pieces at {}", this.c, var9.size(), this.h.size(), String.format(Locale.ROOT, "%.2f", var2));
         }

         if (!var9.isEmpty()) {
            int var22 = (int)Math.floor(var10);
            int var23 = (int)Math.floor(var11);
            class_8030 var24 = new class_8030(var22, var23, (int)Math.ceil(var12) - var22 + 1, (int)Math.ceil(var13) - var23 + 1);
            var1.field_59826.method_70919(new GuiCloseSnapshotEffect.Type_e(var8, List.copyOf(var9), var5, var6, var7, var24));
         }

         if (this.c.equals("CRT")) {
            this.q(var1, var2);
         }
      }
   }

   private void q(class_332 var1, double var2) {
      double var4 = Math.min(1.0, var2 / 0.55);
      double var6 = 0.9 * var4 * (1.0 - A(0.85, 1.0, var2));
      if (!(var6 < 0.01)) {
         for (GuiCloseSnapshotEffect.Type_b var9 : this.z) {
            float[] var10 = z(var2);
            float var11 = var9.x + var9.width / 2.0F;
            float var12 = var9.y + var9.height / 2.0F;
            float var13 = var9.width * var10[0];
            float var14 = Math.max(1.0F, var9.height * var10[1]);
            RenderPipelineSupport779.r(var1, var11 - var13 / 2.0F, var12 - var14 / 2.0F, var13, var14, Math.min(var9.radius, Math.min(var13, var14) / 2.0F), AwtGeometrySupport329.D(-1, var6));
         }
      }
   }

   private static float[] z(double var0) {
      double var2 = Math.min(1.0, var0 / 0.55);
      float var4 = (float)(1.0 - ClientState615.y.R.f(var2) * 0.99);
      float var5 = var0 < 0.55 ? 1.0F : (float)Math.max(0.003, 1.0 - ClientState615.y.R.f((var0 - 0.55) / 0.45));
      return new float[]{var5, var4};
   }

   private static double A(double var0, double var2, double var4) {
      double var6 = Math.clamp((var4 - var0) / (var2 - var0), 0.0, 1.0);
      return var6 * var6 * (3.0 - 2.0 * var6);
   }

   private void x(int var1, GuiCloseSnapshotEffect.Type_b var2, Random var3) {
      switch (this.c) {
         case "Shatter":
            this.Q(var1, var2, var3);
            break;
         case "Slice":
            byte var16 = 7;

            for (int var17 = 0; var17 < var16; var17++) {
               float var18 = var2.y + var2.height * var17 / var16;
               float var19 = var2.y + var2.height * (var17 + 1) / var16;
               this.h
                  .add(
                     new GuiCloseSnapshotEffect.Type_a(
                        var1,
                        new float[]{var2.x, var2.x, var2.x + var2.width, var2.x + var2.width},
                        new float[]{var18, var19, var19, var18},
                        var17 % 2 == 0 ? -1.0F : 1.0F,
                        var17 - (var16 - 1) / 2.0F,
                        0.0F,
                        0.06F * var17,
                        var3.nextFloat()
                     )
                  );
            }
            break;
         case "Crumble":
         case "Implode":
            float var6 = Math.max(18.0F, Math.min(var2.width, var2.height) / (this.c.equals("Crumble") ? 9 : 6));
            int var7 = Math.max(2, Math.round(var2.width / var6));
            int var8 = Math.max(2, Math.round(var2.height / var6));

            for (int var9 = 0; var9 < var8; var9++) {
               for (int var10 = 0; var10 < var7; var10++) {
                  float var11 = var2.x + var2.width * var10 / var7;
                  float var12 = var2.x + var2.width * (var10 + 1) / var7;
                  float var13 = var2.y + var2.height * var9 / var8;
                  float var14 = var2.y + var2.height * (var9 + 1) / var8;
                  float var15 = this.c.equals("Crumble") ? 0.42F * (1.0F - (var9 + 0.5F) / var8) + 0.12F * var3.nextFloat() : 0.22F * var3.nextFloat();
                  this.h
                     .add(
                        new GuiCloseSnapshotEffect.Type_a(
                           var1,
                           new float[]{var11, var11, var12, var12},
                           new float[]{var13, var14, var14, var13},
                           var3.nextFloat() - 0.5F,
                           var3.nextFloat() - 0.5F,
                           var3.nextFloat() * 2.0F - 1.0F,
                           var15,
                           var3.nextFloat()
                        )
                     );
               }
            }
            break;
         default:
            this.h
               .add(
                  new GuiCloseSnapshotEffect.Type_a(
                     var1,
                     new float[]{var2.x, var2.x, var2.x + var2.width, var2.x + var2.width},
                     new float[]{var2.y, var2.y + var2.height, var2.y + var2.height, var2.y},
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
      }
   }

   private void Q(int var1, GuiCloseSnapshotEffect.Type_b var2, Random var3) {
      int var4 = Math.clamp(Math.round(5.0F * var2.width / Math.max(1.0F, var2.height)), 3, 9);
      byte var5 = 5;
      float[][] var6 = new float[var5 + 1][var4 + 1];
      float[][] var7 = new float[var5 + 1][var4 + 1];
      float var8 = var2.width / var4;
      float var9 = var2.height / var5;

      for (int var10 = 0; var10 <= var5; var10++) {
         for (int var11 = 0; var11 <= var4; var11++) {
            int var12 = var10 > 0 && var10 < var5 && var11 > 0 && var11 < var4 ? 1 : 0;
            var6[var10][var11] = var2.x + var11 * var8 + (var12 != 0 ? (var3.nextFloat() - 0.5F) * 0.64F * var8 : 0.0F);
            var7[var10][var11] = var2.y + var10 * var9 + (var12 != 0 ? (var3.nextFloat() - 0.5F) * 0.64F * var9 : 0.0F);
         }
      }

      float var28 = var2.x + var2.width * (0.4F + 0.2F * var3.nextFloat());
      float var29 = var2.y + var2.height * (0.4F + 0.2F * var3.nextFloat());
      float var30 = (float)Math.hypot(var2.width, var2.height) / 2.0F;

      for (int var13 = 0; var13 < var5; var13++) {
         for (int var14 = 0; var14 < var4; var14++) {
            float[][] var15 = new float[][]{
               {var6[var13][var14], var7[var13][var14]},
               {var6[var13 + 1][var14], var7[var13 + 1][var14]},
               {var6[var13 + 1][var14 + 1], var7[var13 + 1][var14 + 1]},
               {var6[var13][var14 + 1], var7[var13][var14 + 1]}
            };
            int[][] var16 = var3.nextBoolean() ? new int[][]{{0, 1, 2}, {0, 2, 3}} : new int[][]{{0, 1, 3}, {1, 2, 3}};

            for (int[] var20 : var16) {
               float[] var21 = new float[]{var15[var20[0]][0], var15[var20[1]][0], var15[var20[2]][0], var15[var20[2]][0]};
               float[] var22 = new float[]{var15[var20[0]][1], var15[var20[1]][1], var15[var20[2]][1], var15[var20[2]][1]};
               float var23 = (var21[0] + var21[1] + var21[2]) / 3.0F;
               float var24 = (var22[0] + var22[1] + var22[2]) / 3.0F;
               float var25 = var23 - var28;
               float var26 = var24 - var29;
               float var27 = (float)Math.hypot(var25, var26);
               if (var27 < 0.001F) {
                  var25 = var3.nextFloat() - 0.5F;
                  var26 = -0.5F;
                  var27 = (float)Math.hypot(var25, var26);
               }

               this.h
                  .add(
                     new GuiCloseSnapshotEffect.Type_a(
                        var1,
                        var21,
                        var22,
                        var25 / var27,
                        var26 / var27,
                        var3.nextFloat() * 2.0F - 1.0F,
                        0.18F * Math.min(1.0F, var27 / var30),
                        var3.nextFloat()
                     )
                  );
            }
         }
      }
   }

   private record Type_a(int window, float[] xs, float[] ys, float dirX, float dirY, float spin, float delay, float speed) {
      float[] at(GuiCloseSnapshotEffect var1, double var2) {
         double var4 = Math.clamp((var2 - this.delay) / Math.max(0.001, 1.0F - this.delay), 0.0, 1.0);
         GuiCloseSnapshotEffect.Type_b var6 = var1.z.get(this.window);
         float var7 = 0.0F;
         float var8 = 0.0F;
         int var9 = this.xs[2] == this.xs[3] && this.ys[2] == this.ys[3] ? 3 : 4;

         for (int var10 = 0; var10 < var9; var10++) {
            var7 += this.xs[var10] / var9;
            var8 += this.ys[var10] / var9;
         }

         float var29 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         float var13 = 1.0F;
         double var14 = 1.0;
         float var16 = Math.max(var6.width, var6.height);
         switch (var1.c) {
            case "Shatter":
               float var37 = (float)(ClientState615.y.E.f(var4) * (0.35 + 0.45 * this.speed) * var16 * 0.9);
               var29 = this.dirX * var37;
               var11 = this.dirY * var37 + (float)(var4 * var4 * var6.height * 0.9);
               var12 = (float)(this.spin * 2.4 * var4);
               var13 = (float)(1.0 - 0.25 * var4);
               var14 = 1.0 - GuiCloseSnapshotEffect.A(0.55, 1.0, var4);
               break;
            case "Crumble":
               double var36 = var4 * var4;
               var29 = (float)(this.dirX * 1.2 * (this.xs[3] - this.xs[0]) * var4);
               var11 = (float)(var36 * (var6.height * 0.9 + 60.0));
               var12 = (float)(this.spin * 1.4 * var4);
               var14 = 1.0 - GuiCloseSnapshotEffect.A(0.6, 1.0, var4);
               break;
            case "Slice":
               var29 = (float)(this.dirX * ClientState615.y.R.f(var4) * var6.width * 0.75);
               var11 = (float)(this.dirY * 4.0F * var4);
               var14 = 1.0 - GuiCloseSnapshotEffect.A(0.35, 1.0, var4);
               break;
            case "Implode":
               double var35 = ClientState615.y.R.f(var4);
               float var40 = var6.x + var6.width / 2.0F;
               float var42 = var6.y + var6.height / 2.0F;
               double var44 = var35 * 1.6;
               float var25 = (float)((var7 - var40) * (1.0 - var35));
               float var26 = (float)((var8 - var42) * (1.0 - var35));
               float var27 = (float)(var25 * Math.cos(var44) - var26 * Math.sin(var44));
               float var28 = (float)(var25 * Math.sin(var44) + var26 * Math.cos(var44));
               var29 = var40 + var27 - var7;
               var11 = var42 + var28 - var8;
               var12 = (float)(var44 + this.spin * 0.6 * var35);
               var13 = (float)(1.0 - var35);
               var14 = 1.0 - GuiCloseSnapshotEffect.A(0.5, 1.0, var4);
               break;
            default:
               float[] var19 = GuiCloseSnapshotEffect.z(var2);
               float var20 = var6.x + var6.width / 2.0F;
               float var21 = var6.y + var6.height / 2.0F;
               float[] var22 = new float[9];

               for (int var23 = 0; var23 < 4; var23++) {
                  var22[var23 * 2] = var20 + (this.xs[var23] - var20) * var19[0];
                  var22[var23 * 2 + 1] = var21 + (this.ys[var23] - var21) * var19[1];
               }

               var22[8] = (float)(1.0 - GuiCloseSnapshotEffect.A(0.85, 1.0, var2));
               return var22[8] <= 0.002F ? null : var22;
         }

         if (!(var14 <= 0.002) && !(var13 <= 0.002F)) {
            float var33 = (float)Math.cos(var12);
            float var34 = (float)Math.sin(var12);
            float[] var38 = new float[9];

            for (int var39 = 0; var39 < 4; var39++) {
               float var41 = (this.xs[var39] - var7) * var13;
               float var43 = (this.ys[var39] - var8) * var13;
               var38[var39 * 2] = var7 + var29 + var41 * var33 - var43 * var34;
               var38[var39 * 2 + 1] = var8 + var11 + var41 * var34 + var43 * var33;
            }

            var38[8] = (float)var14;
            return var38;
         } else {
            return null;
         }
      }
   }

   record Type_b(float x, float y, float width, float height, float radius) {
   }

   private record Type_e(class_11231 textureSetup, List<GuiCloseSnapshotEffect.v> quads, float guiScale, float textureWidth, float textureHeight, class_8030 bounds)
      implements class_11244 {
      public RenderPipeline comp_4055() {
         return GuiCloseSnapshotEffect.w;
      }

      public class_8030 comp_4069() {
         return null;
      }

      public void method_70917(class_4588 var1) {
         for (GuiCloseSnapshotEffect.v var3 : this.quads) {
            GuiCloseSnapshotEffect.Type_b var4 = var3.window;
            float var5 = var4.x() + var4.width() / 2.0F;
            float var6 = var4.y() + var4.height() / 2.0F;
            int var7 = Math.clamp(Math.round(var3.alpha * 255.0F), 0, 255) << 24 | 16777215;

            for (int var8 = 0; var8 < 4; var8++) {
               float var9 = var3.data[var8 * 4 + 2];
               float var10 = var3.data[var8 * 4 + 3];
               float var11 = (var5 + var9) * this.guiScale / this.textureWidth;
               float var12 = 1.0F - (var6 + var10) * this.guiScale / this.textureHeight;
               var1.method_22912(var3.data[var8 * 4], var3.data[var8 * 4 + 1], var4.radius())
                  .method_22913(var11, var12)
                  .method_39415(var7)
                  .method_60796(fixed(var9), fixed(var10))
                  .method_22921(fixed(var4.width() / 2.0F), fixed(var4.height() / 2.0F));
            }
         }
      }

      private static int fixed(float var0) {
         return Math.clamp(Math.round(var0 * 16.0F), -32768, 32767);
      }

      public class_11231 comp_4056() {
         return this.textureSetup;
      }

      public class_8030 comp_4274() {
         return this.bounds;
      }
   }

   private record v(float[] data, float alpha, GuiCloseSnapshotEffect.Type_b window) {
   }
}
