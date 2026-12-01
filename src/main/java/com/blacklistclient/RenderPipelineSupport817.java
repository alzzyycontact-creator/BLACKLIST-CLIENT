package com.blacklistclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.class_10799;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public final class RenderPipelineSupport817 {
   public static final String v = "Banana";
   private static final class_2960 c = class_2960.method_60655("blacklist-client", "models/player/banana/mesh.bin");
   private static final class_1921 d = class_1921.method_75940(
      "blacklist_banana_player",
      class_12247.method_75927(
            RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
               .withLocation(class_2960.method_60655("blacklist-client", "banana_player"))
               .withFragmentShader(class_2960.method_60655("blacklist-client", "particle/sprite"))
               .withVertexFormat(class_290.field_1575, class_5596.field_27379)
               .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
               .withDepthWrite(true)
               .withoutBlend()
               .withCull(true)
               .build()
         )
         .method_75934("Sampler0", class_2960.method_60655("blacklist-client", "models/player/banana/albedo.png"))
         .method_75938()
   );
   private static ResourceLoadingSupport326.Type_b C;
   private static long w = -1L;

   public static boolean m() {
      return C != null && w == RenderPipelineSupport686.g;
   }

   public static ResourceLoadingSupport326.Type_b Y() {
      if (!m()) {
         throw new IllegalStateException("Banana asset is not prepared");
      } else {
         return C;
      }
   }

   public static void g() {
      if (!m()) {
         C = null;

         try (InputStream var0 = class_310.method_1551().method_1478().getResourceOrThrow(c).method_14482()) {
            ResourceLoadingSupport326.Type_b var1 = ResourceLoadingSupport326.g(var0);
            RenderPipelineSupport350.a(d.method_73243());
            C = var1;
            w = RenderPipelineSupport686.g;
            ClientLog.v("Banana", "Mesh ready: {} triangles, {} vertices, {} bones, resource generation {}", C.triangles(), C.vertices(), 11, w);
         } catch (IOException var5) {
            throw new IllegalStateException("Banana asset load failed; reload resources to retry", var5);
         }
      }
   }

   public static void X(class_4587 var0, RenderSystemSupport304 var1, Matrix4f var2, ResourceLoadingSupport326 var3) {
      if (m()) {
         Matrix4f var4 = new Matrix4f(var0.method_23760().method_23761()).mul(var2);
         WorldEffectRenderer.h(var1, d, var4, var3.y(), var3.a());
         ClientSupport277.V("Banana triangles", var3.a().length / 3);
      }
   }

   private RenderPipelineSupport817() {
   }
}
