package com.blacklistclient;

import com.blacklistclient.module.ChamsModule;
import com.blacklistclient.module.KillFXModule;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.system.MemoryStack;

public final class RenderPipelineSupport686 {
   public static RenderPipelineSupport686.t O = RenderPipelineSupport686.t.Q;
   public static RenderPipelineSupport686.t r = RenderPipelineSupport686.t.Q;
   public static Supplier<RenderPipelineSupport686.t> k = () -> null;
   private static RenderPipelineSupport686.t h;
   public static class_276 X;
   private static final ClientContract759 J = new ClientContract759();
   private static final ClientContract759 I = new ClientContract759();
   private static final ClientContract759 B = new ClientContract759();
   private static final ClientContract759 H = new ClientContract759();
   private static boolean K;
   private static boolean G;
   private static long A;
   private static long c = -1L;
   public static int g;
   private static RenderPipelineSupport686.t m;
   private static RenderPipelineSupport686.t i;
   public static float V = 0.55F;
   public static float f = 1.0F;
   private static GpuBuffer S;
   private static boolean T;
   private static final List<int[]> z = new ArrayList<>();
   private static float n = 1.0F;
   private static int F;
   private static int b = 2;

   public static RenderPipelineSupport686.t x() {
      RenderPipelineSupport686.t var0 = h;
      return var0 != null && var0.ordinal() < O.ordinal() ? var0 : O;
   }

   private static class_276 i$asclass_276() {
      return X != null ? X : class_310.method_1551().method_1522();
   }

   public static int z(RenderPipelineSupport686.t var0) {
      if (var0 == RenderPipelineSupport686.t.A) {
         return 0;
      }

      int var1 = var0.t * 2 + 1;
      if (var0.ordinal() >= RenderPipelineSupport686.t.Q.ordinal()) {
         var1 += RenderPipelineSupport686.t.Q.t * 2 + 1;
      }

      if (var0.ordinal() >= RenderPipelineSupport686.t.S.ordinal()) {
         var1 += var0.t * 2 + 1;
      }

      return var1;
   }

   static int D(RenderPipelineSupport686.t var0) {
      return var0 == RenderPipelineSupport686.t.A ? 0 : (var0.ordinal() >= RenderPipelineSupport686.t.S.ordinal() ? 3 : (var0 == RenderPipelineSupport686.t.Q ? 2 : 1));
   }

   static float a(float var0, int var1) {
      if (var1 >= 1 && Float.isFinite(var0) && !(var0 < 0.0F)) {
         return var0 / var1;
      } else {
         throw new IllegalArgumentException("Invalid blur footprint");
      }
   }

   public static void H() {
      T = false;
      z.clear();
      O(2);
   }

   public static void O(int var0) {
      b = Math.clamp(var0, 0, 4);

      n = switch (b) {
         case 1 -> 0.6F;
         default -> 1.0F;
         case 3 -> 1.4F;
         case 4 -> 1.8F;
      };
      F = b >= 3 ? 1 : 0;
   }

   public static boolean P$asboolean() {
      return r != RenderPipelineSupport686.t.A && b > 0;
   }

   public static void i$asvoid() {
      if (b > 0) {
         T = true;
      }
   }

   public static void A(int var0, int var1, int var2, int var3) {
      if (b > 0 && z.size() < 32) {
         z.add(new int[]{var0, var1, var2, var3});
      }
   }

   public static void r() {
      RenderPipelineSupport779.n();
      RenderPipelineSupport605.d();
      if (!BinaryBufferSupport771.t()) {
         c(class_310.method_1551().method_1522());
      } else {
         if (T || !z.isEmpty()) {
            O();
         }
      }
   }

   private static void c(class_276 var0) {
      if (T) {
         Y(var0);
      } else {
         for (int[] var2 : z) {
            k(var0, var2[0], var2[1], var2[2], var2[3]);
         }
      }
   }

   public static GpuTextureView I() {
      return O() ? I.d.method_71639() : null;
   }

   public static boolean i$asboolean() {
      return T;
   }

   public static List<int[]> m$asList() {
      return Collections.unmodifiableList(z);
   }

   public static void E() {
      A++;
      h = k.get();
      ClientSupport244.C(h);
      RenderPipelineSupport686.t var0 = x();
      if (m != var0) {
         J.close();
         B.close();
         H.close();
         ClientLog.G("Bloom", "Quality changed: {}", var0);
         m = var0;
      }

      if (i != r) {
         if (r == RenderPipelineSupport686.t.A) {
            I.close();
         }

         ClientLog.v("Blur", "Quality: {}", r);
         i = r;
      }
   }

   private static void m$asvoid() {
      if (!G) {
         for (RenderPipeline var3 : new RenderPipeline[]{RenderPipelineSupport350.y, RenderPipelineSupport350.D, RenderPipelineSupport350.f, RenderPipelineSupport350.X}) {
            RenderPipelineSupport350.a(var3);
         }

         G = true;
         ClientLog.G("Shader", "Post pipelines initialized");
      }
   }

   public static void L(RenderPipeline var0, class_276 var1, class_276 var2) {
      l(var0, var1, var2, 1.0F);
   }

   private static void l(RenderPipeline var0, class_276 var1, class_276 var2, float var3) {
      int var4 = var0 != RenderPipelineSupport350.f ? 1 : 0;
      if (var4 != 0) {
         if (S == null) {
            S = RenderSystem.getDevice().createBuffer(() -> "BlackList post parameters", 136, 16L);
         }

         MemoryStack var5 = MemoryStack.stackPush();

         try {
            ByteBuffer var6 = var5.malloc(16);
            int var7 = Math.max(1, D(x()));
            var6.putFloat(V / var7).putFloat(var3).putFloat(a(var3, var2.field_1482)).putFloat(a(var3, var2.field_1481)).flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(S.slice(), var6);
         } catch (Throwable var10) {
            if (var5 != null) {
               try {
                  var5.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (var5 != null) {
            var5.close();
         }
      }

      RenderPass var12 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "BlackList post " + var0.getLocation(), var2.method_71639(), OptionalInt.empty());

      try {
         RenderPipelineSupport805.l(var12, var0);
         if (var4 != 0) {
            var12.setUniform("PostParameters", S.slice());
         }

         RenderPipelineSupport805.R(var12, "Source", var1.method_71639(), RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
         var12.draw(0, 3);
         ClientSupport277.V("Post fullscreen draws", 1L);
      } catch (Throwable var11) {
         if (var12 != null) {
            try {
               var12.close();
            } catch (Throwable var8) {
               var11.addSuppressed(var8);
            }
         }

         throw var11;
      }

      if (var12 != null) {
         var12.close();
      }
   }

   public static void B(class_276 var0) {
      m$asvoid();
      L(RenderPipelineSupport350.f, class_310.method_1551().method_1522(), var0);
   }

   private static void c(class_276 var0, ClientContract759 var1, RenderPipelineSupport686.t var2) {
      S(var0, var1, var2, 1.0F);
   }

   private static void S(class_276 var0, ClientContract759 var1, RenderPipelineSupport686.t var2, float var3) {
      H(var0, var1, var2, var3, 0);
   }

   private static void H(class_276 var0, ClientContract759 var1, RenderPipelineSupport686.t var2, float var3, int var4) {
      l(RenderPipelineSupport350.y, var0, var1.F, var3);
      l(RenderPipelineSupport350.D, var1.F, var1.d, var3);

      for (int var5 = 1; var5 < var2.t + var4; var5++) {
         l(RenderPipelineSupport350.y, var1.d, var1.F, var3);
         l(RenderPipelineSupport350.D, var1.F, var1.d, var3);
      }
   }

   public static class_276 m$asclass_276() {
      RenderPipelineSupport686.t var0 = x();
      if (!K && var0 != RenderPipelineSupport686.t.A) {
         try {
            m$asvoid();
            class_276 var1 = class_310.method_1551().method_1522();
            J.V(var1.field_1482, var1.field_1481, var0.V, true);
            J.V.method_29329(var1);
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(J.V.method_30277(), 0);
            return J.V;
         } catch (RuntimeException var2) {
            f("Bloom", var2);
            return null;
         }
      } else {
         return null;
      }
   }

   public static void s() {
      RenderPipelineSupport686.t var0 = x();
      if (!K && var0 != RenderPipelineSupport686.t.A && J.V != null) {
         long var1 = ClientSupport277.X();

         try {
            S(J.V, J, var0, f);
            class_276 var3 = i$asclass_276();
            L(RenderPipelineSupport350.X, J.d, var3);
            if (var0.ordinal() >= RenderPipelineSupport686.t.Q.ordinal()) {
               B.V(var3.field_1482, var3.field_1481, Math.max(4, var0.V * 2), false);
               S(J.d, B, RenderPipelineSupport686.t.Q, f);
               L(RenderPipelineSupport350.X, B.d, var3);
            }

            if (var0.ordinal() >= RenderPipelineSupport686.t.S.ordinal()) {
               H.V(var3.field_1482, var3.field_1481, Math.max(8, var0.V * 4), false);
               S(B.d, H, var0, f);
               L(RenderPipelineSupport350.X, H.d, var3);
            }
         } catch (RuntimeException var7) {
            f("Bloom", var7);
         } finally {
            ClientSupport277.w("Bloom", var1);
         }
      }
   }

   private static boolean O() {
      if (K || r == RenderPipelineSupport686.t.A) {
         return false;
      }

      if (c == A) {
         return true;
      }

      long var0 = ClientSupport277.X();

      try {
         m$asvoid();
         class_276 var2 = class_310.method_1551().method_1522();
         I.V(var2.field_1482, var2.field_1481, r.V, false);
         H(var2, I, r, n, F);
         c = A;
         return true;
      } catch (RuntimeException var7) {
         f("Blur", var7);
         return false;
      } finally {
         ClientSupport277.w("Blur", var0);
      }
   }

   private static void Y(class_276 var0) {
      if (O()) {
         try {
            L(RenderPipelineSupport350.f, I.d, var0);
         } catch (RuntimeException var2) {
            f("Blur", var2);
         }
      }
   }

   private static void k(class_276 var0, int var1, int var2, int var3, int var4) {
      if (O()) {
         class_310 var5 = class_310.method_1551();
         class_276 var6 = var0;
         int var7 = var5.method_22683().method_4495();

         try {
            RenderPass var8 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "BlackList HUD blur region", var6.method_71639(), OptionalInt.empty());

            try {
               RenderPipelineSupport805.l(var8, RenderPipelineSupport350.f);
               RenderPipelineSupport805.R(var8, "Source", I.d.method_71639(), RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
               var8.enableScissor(
                  Math.max(0, var1 * var7),
                  Math.max(0, var6.field_1481 - (var2 + var4) * var7),
                  Math.max(0, Math.min(var3 * var7, var6.field_1482 - var1 * var7)),
                  Math.max(0, Math.min(var4 * var7, var6.field_1481 - var2 * var7))
               );
               var8.draw(0, 3);
               ClientSupport277.V("Post fullscreen draws", 1L);
            } catch (Throwable var12) {
               if (var8 != null) {
                  try {
                     var8.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if (var8 != null) {
               var8.close();
            }
         } catch (RuntimeException var13) {
            f("Blur", var13);
         }
      }
   }

   private static void f(String var0, RuntimeException var1) {
      K = true;
      ClientLog.u(var0, "Post-processing disabled for this session; see shader/compiler diagnostics", var1);
      b();
   }

   public static void b() {
      J.close();
      B.close();
      H.close();
      I.close();
      RenderPipelineSupport287.P();
      RenderPipelineSupport258.M();
      RenderPipelineSupport783.E();
      MinecraftClientSupport432.c$asvoid();
      ChamsModule var0 = ChamsModule.K();
      if (var0 != null) {
         var0.n();
      }

      RenderPipelineSupport415.A();
      if (S != null) {
         S.close();
         S = null;
      }

      G = false;
      c = -1L;
   }

   public static void P$asvoid() {
      g++;
      BinaryBufferSupport771.R();
      MinecraftClientSupport353.V();
      RenderSystemSupport765.y("Scene resource cleanup", RenderSystemSupport425::Q);
      RenderSystemSupport765.y("Refraction cleanup", RenderPipelineSupport411::H);
      RenderPipelineSupport779.h();
      RenderPipelineSupport605.L();
      RenderPipelineSupport540.m();
      RenderSystemSupport765.h.e();
      KillFXModule var0 = KillFXModule.y();
      if (var0 != null) {
         var0.w();
      }

      b();
      K = false;
      ClientLog.G("Shader", "Resources reloaded; post pipelines will be checked on next use");
   }

   public enum t {
      A(0, 0),
      Y(4, 1),
      Q(2, 1),
      S(2, 2),
      J(1, 2);

      final int V;
      final int t;

      t(int var3, int var4) {
         this.V = var3;
         this.t = var4;
      }
   }
}
