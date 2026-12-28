package com.blacklist.basefinding;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import com.blacklist.render.ZoomFactor;
import java.util.HashSet;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.LoggerFactory;

public final class WorldGfx {
   private static final RenderPipeline PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("pameska", "pipeline/esp"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false)
         .build()
   );
   private static final RenderPipeline DEPTH_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("pameska", "pipeline/esp_depth"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build()
   );
   private static final RenderPipeline TEXT_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("pameska", "pipeline/world_text"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withCull(false)
         .build()
   );
   private static final BufferAllocator TEXT_ALLOCATOR = new BufferAllocator(262144);
   private static BufferBuilder textBuf;
   private static final RenderPipeline SHADER_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[0])
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
         .withUniform("Projection", UniformType.UNIFORM_BUFFER)
         .withLocation(Identifier.of("pameska", "pipeline/world_marker"))
         .withVertexShader(Identifier.of("pameska", "core/ui_shape"))
         .withFragmentShader(Identifier.of("pameska", "core/world_marker"))
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthWrite(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false)
         .build()
   );
   private static final BufferAllocator ALLOCATOR = new BufferAllocator(262144);
   private static final BufferAllocator DEPTH_ALLOCATOR = new BufferAllocator(131072);
   private static final BufferAllocator SHADER_ALLOCATOR = new BufferAllocator(65536);
   private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   private static final Vector3f MODEL_OFFSET = new Vector3f();
   private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   private static final Matrix4f MAT = new Matrix4f();
   private static final Vector3f TMP = new Vector3f();
   private static final Set<String> LOGGED = new HashSet<>();
   private static BufferBuilder buf;
   private static BufferBuilder plainBuf;
   private static BufferBuilder depthBuf;
   private static final Vector3f CAM_RIGHT = new Vector3f(1.0F, 0.0F, 0.0F);
   private static final Vector3f CAM_UP = new Vector3f(0.0F, 1.0F, 0.0F);
   private static BufferBuilder sbuf;
   private static double cx;
   private static double cy;
   private static double cz;
   private static double pxPerUnit;
   private static float guiScale = 1.0F;

   private WorldGfx() {
   }

   public static void init() {
   }

   public static void begin(MinecraftClient mc, MatrixStack stack, Vec3d cam) {
      MAT.set(stack.peek().getPositionMatrix());
      cx = cam.x;
      cy = cam.y;
      cz = cam.z;
      double fbH = Math.max(1, mc.getWindow().getFramebufferHeight());
      pxPerUnit = 2.0 * Math.tan(Math.toRadians(((Integer)mc.options.getFov().getValue()).intValue()) / 2.0) / ZoomFactor.factor() / fbH;
      guiScale = mc.getWindow().getScaleFactor();
      plainBuf = new BufferBuilder(ALLOCATOR, PIPELINE.getVertexFormatMode(), PIPELINE.getVertexFormat());
      depthBuf = new BufferBuilder(DEPTH_ALLOCATOR, DEPTH_PIPELINE.getVertexFormatMode(), DEPTH_PIPELINE.getVertexFormat());
      textBuf = new BufferBuilder(TEXT_ALLOCATOR, TEXT_PIPELINE.getVertexFormatMode(), TEXT_PIPELINE.getVertexFormat());
      buf = plainBuf;
      MAT.getRow(0, CAM_RIGHT);
      MAT.getRow(1, CAM_UP);
      sbuf = new BufferBuilder(SHADER_ALLOCATOR, SHADER_PIPELINE.getVertexFormatMode(), SHADER_PIPELINE.getVertexFormat());
   }

   public static void end(MinecraftClient mc) {
      BufferBuilder b = plainBuf;
      BufferBuilder d = depthBuf;
      BufferBuilder sb = sbuf;
      BufferBuilder text = textBuf;
      buf = null;
      plainBuf = null;
      depthBuf = null;
      sbuf = null;
      textBuf = null;
      flush(mc, text, TEXT_PIPELINE, "pameska world text");
      flush(mc, d, DEPTH_PIPELINE, "pameska depth");
      flush(mc, b, PIPELINE, "pameska esp");
      flush(mc, sb, SHADER_PIPELINE, "pameska markers");
   }

   private static void flush(MinecraftClient mc, BufferBuilder b, RenderPipeline pipeline, String label) {
      if (b != null) {
         BuiltBuffer built = b.endNullable();
         if (built != null) {
            try {
               DrawParameters dp = built.getDrawParameters();
               VertexFormat format = dp.format();
               GpuBuffer vertices = format.uploadImmediateVertexBuffer(built.getBuffer());
               GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
                  .write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
               Framebuffer fb = mc.getFramebuffer();
               RenderPass pass = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(() -> label, RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : fb.getColorAttachmentView(), OptionalInt.empty(),
                     RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : fb.getDepthAttachmentView(), OptionalDouble.empty());

               try {
                  pass.setPipeline(pipeline);
                  RenderSystem.bindDefaultUniforms(pass);
                  pass.setUniform("DynamicTransforms", transforms);
                  pass.setVertexBuffer(0, vertices);
                  int ic = dp.indexCount();
                  if (ic > 0) {
                     ShapeIndexBuffer seq = RenderSystem.getSequentialBuffer(DrawMode.QUADS);
                     GpuBuffer idx = seq.getIndexBuffer(ic);
                     pass.setIndexBuffer(idx, seq.getIndexType());
                     pass.drawIndexed(0, 0, ic, 1);
                  }
               } catch (Throwable var20) {
                  if (pass != null) {
                     try {
                        pass.close();
                     } catch (Throwable var19) {
                        var20.addSuppressed(var19);
                     }
                  }

                  throw var20;
               }

               if (pass != null) {
                  pass.close();
               }
            } catch (Throwable var21) {
               if (LOGGED.add(label)) {
                  LoggerFactory.getLogger("pameska").error("WorldGfx flush failed for " + label, var21);
               }
            } finally {
               built.close();
            }
         }
      }
   }

   public static boolean active() {
      return buf != null;
   }

   public static void box(double x1, double y1, double z1, double x2, double y2, double z2, int line, int fill, int thickness, boolean glow) {
      if (buf != null) {
         if (fill >>> 24 != 0) {
            fillBox(x1, y1, z1, x2, y2, z2, fill);
         }

         double dx = (x1 + x2) / 2.0 - cx;
         double dy = (y1 + y2) / 2.0 - cy;
         double dz = (z1 + z2) / 2.0 - cz;
         double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
         double w = dist * pxPerUnit * Math.max(1.5, thickness * guiScale * 0.75);
         if (glow) {
            edges(x1, y1, z1, x2, y2, z2, w * 3.5, line & 16777215 | 939524096);
         }

         edges(x1, y1, z1, x2, y2, z2, w, line);
      }
   }

   public static void ghostBlock(double x1, double y1, double z1, double x2, double y2, double z2, int rgb, int alpha, int faceMask) {
      if (buf != null && alpha > 0) {
         int a = Math.min(255, alpha) << 24;
         int top = shade(rgb, 1.0F) & 16777215 | a;
         int ns = shade(rgb, 0.8F) & 16777215 | a;
         int ew = shade(rgb, 0.62F) & 16777215 | a;
         int bot = shade(rgb, 0.45F) & 16777215 | a;
         if ((faceMask & 2) != 0) {
            quad(x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, top);
         }

         if ((faceMask & 1) != 0) {
            quad(x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, bot);
         }

         if ((faceMask & 4) != 0) {
            quad(x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, ns);
         }

         if ((faceMask & 8) != 0) {
            quad(x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, ns);
         }

         if ((faceMask & 16) != 0) {
            quad(x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, ew);
         }

         if ((faceMask & 32) != 0) {
            quad(x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, ew);
         }
      }
   }

   public static void cornerBox(double x1, double y1, double z1, double x2, double y2, double z2, int line, int fill, int thickness, double len) {
      if (buf != null) {
         if (fill >>> 24 != 0) {
            fillBox(x1, y1, z1, x2, y2, z2, fill);
         }

         double dx = (x1 + x2) / 2.0 - cx;
         double dy = (y1 + y2) / 2.0 - cy;
         double dz = (z1 + z2) / 2.0 - cz;
         double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
         double w = dist * pxPerUnit * Math.max(1.5, thickness * guiScale * 0.75);
         double lx = Math.min(len, (x2 - x1) / 2.0);
         double ly = Math.min(len, (y2 - y1) / 2.0);
         double lz = Math.min(len, (z2 - z1) / 2.0);

         for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
               for (int k = 0; k < 2; k++) {
                  double x = i == 0 ? x1 : x2;
                  double y = j == 0 ? y1 : y2;
                  double z = k == 0 ? z1 : z2;
                  double sx = i == 0 ? 1.0 : -1.0;
                  double sy = j == 0 ? 1.0 : -1.0;
                  double sz = k == 0 ? 1.0 : -1.0;
                  ribbon(Math.min(x, x + sx * lx), y, z, Math.max(x, x + sx * lx), y, z, 0, w, line);
                  ribbon(x, Math.min(y, y + sy * ly), z, x, Math.max(y, y + sy * ly), z, 1, w, line);
                  ribbon(x, y, Math.min(z, z + sz * lz), x, y, Math.max(z, z + sz * lz), 2, w, line);
               }
            }
         }
      }
   }

   public static void shadedBox(double x1, double y1, double z1, double x2, double y2, double z2, int rgb, int fillAlpha, int line, int thickness, boolean glow) {
      if (buf != null) {
         if (fillAlpha > 0) {
            int top = Math.min(255, fillAlpha) << 24 | rgb & 16777215;
            int ns = fillAlpha * 4 / 5 << 24 | rgb & 16777215;
            int ew = fillAlpha * 3 / 5 << 24 | rgb & 16777215;
            int bot = fillAlpha * 2 / 5 << 24 | rgb & 16777215;
            quad(x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, bot);
            quad(x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, top);
            quad(x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, ns);
            quad(x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, ns);
            quad(x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, ew);
            quad(x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, ew);
         }

         box(x1, y1, z1, x2, y2, z2, line, 0, thickness, glow);
      }
   }

   public static void solidBox(double x1, double y1, double z1, double x2, double y2, double z2, int rgb) {
      if (buf != null) {
         int top = shade(rgb, 1.0F);
         int ns = shade(rgb, 0.8F);
         int ew = shade(rgb, 0.62F);
         int bot = shade(rgb, 0.45F);
         if (cy > y2) {
            quad(x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, top);
         }

         if (cy < y1) {
            quad(x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, bot);
         }

         if (cz < z1) {
            quad(x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, ns);
         }

         if (cz > z2) {
            quad(x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, ns);
         }

         if (cx < x1) {
            quad(x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, ew);
         }

         if (cx > x2) {
            quad(x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, ew);
         }
      }
   }

   public static void solidTri(double x0, double y0, double z0, double x1, double y1, double z1, double x2, double y2, double z2, int rgb) {
      solidTriColored(x0, y0, z0, rgb, x1, y1, z1, rgb, x2, y2, z2, rgb);
   }

   public static void solidTriColored(
      double x0, double y0, double z0, int rgb0, double x1, double y1, double z1, int rgb1, double x2, double y2, double z2, int rgb2
   ) {
      if (buf != null) {
         float shadeF = 0.85F + 0.15F * (float)Math.max(-1.0, Math.min(1.0, (cy - (y0 + y1 + y2) / 3.0) * 0.05));
         int c0 = shade(rgb0, shadeF);
         int c1 = shade(rgb1, shadeF);
         int c2 = shade(rgb2, shadeF);
         v(x0, y0, z0, c0);
         v(x1, y1, z1, c1);
         v(x2, y2, z2, c2);
         v(x2, y2, z2, c2);
      }
   }

   public static void quadArgb(
      double x1,
      double y1,
      double z1,
      int c1,
      double x2,
      double y2,
      double z2,
      int c2,
      double x3,
      double y3,
      double z3,
      int c3,
      double x4,
      double y4,
      double z4,
      int c4
   ) {
      if (buf != null) {
         v(x1, y1, z1, c1);
         v(x2, y2, z2, c2);
         v(x3, y3, z3, c3);
         v(x4, y4, z4, c4);
      }
   }

   private static void quadWorld(
      double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, int argb
   ) {
      quad(x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4, argb);
   }

   private static int shade(int rgb, float f) {
      int r = Math.min(255, (int)((rgb >> 16 & 0xFF) * f));
      int g = Math.min(255, (int)((rgb >> 8 & 0xFF) * f));
      int b = Math.min(255, (int)((rgb & 0xFF) * f));
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   public static void square(double x1, double z1, double x2, double z2, double y, int line, int fill, int thickness) {
      if (buf != null) {
         if (fill >>> 24 != 0) {
            quad(x1, y, z1, x2, y, z1, x2, y, z2, x1, y, z2, fill);
         }

         double dx = (x1 + x2) / 2.0 - cx;
         double dy = y - cy;
         double dz = (z1 + z2) / 2.0 - cz;
         double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
         double w = dist * pxPerUnit * Math.max(1.5, thickness * guiScale * 0.75);
         ribbon(x1, y, z1, x2, y, z1, 0, w, line);
         ribbon(x1, y, z2, x2, y, z2, 0, w, line);
         ribbon(x1, y, z1, x1, y, z2, 2, w, line);
         ribbon(x2, y, z1, x2, y, z2, 2, w, line);
      }
   }

   public static void ring(double x, double y, double z, double inner, double outer, int argb, int segments) {
      if (buf != null && !(outer <= 0.0) && argb >>> 24 != 0) {
         int n = Math.max(8, segments);
         double step = (Math.PI * 2) / n;

         for (int i = 0; i < n; i++) {
            double a0 = i * step;
            double a1 = (i + 1) * step;
            double c0 = Math.cos(a0);
            double s0 = Math.sin(a0);
            double c1 = Math.cos(a1);
            double s1 = Math.sin(a1);
            quad(
               x + c0 * inner, y, z + s0 * inner, x + c0 * outer, y, z + s0 * outer, x + c1 * outer, y, z + s1 * outer, x + c1 * inner, y, z + s1 * inner, argb
            );
         }
      }
   }

   public static void dot(double x, double y, double z, int argb) {
      if (buf != null) {
         double dx = x - cx;
         double dy = y - cy;
         double dz = z - cz;
         double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
         double h = dist * pxPerUnit * 3.0 * guiScale;
         quad(x - h, y, z - h, x + h, y, z - h, x + h, y, z + h, x - h, y, z + h, argb);
      }
   }

   public static void setDepthTest(boolean on) {
      if (plainBuf != null) {
         buf = on ? depthBuf : plainBuf;
      }
   }

   public static void gradientQuad(
      double ax,
      double ay,
      double az,
      int ca,
      double bx,
      double by,
      double bz,
      int cb,
      double cx2,
      double cy2,
      double cz2,
      int cc,
      double dx,
      double dy,
      double dz,
      int cd
   ) {
      if (buf != null) {
         v(ax, ay, az, ca);
         v(bx, by, bz, cb);
         v(cx2, cy2, cz2, cc);
         v(dx, dy, dz, cd);
      }
   }

   public static void textMesh(Vec3d origin, Vec3d right, Vec3d up, Vec3d normal, float[] vertices, byte[] lighting, double scale, double thickness, int argb) {
      if (textBuf != null) {
         BufferBuilder previous = buf;
         buf = textBuf;

         try {
            for (int face = 0; face < lighting.length; face++) {
               int light = lighting[face];
               int color = argb & 0xFF000000 | (argb >> 16 & 0xFF) * light / 100 << 16 | (argb >> 8 & 0xFF) * light / 100 << 8 | (argb & 0xFF) * light / 100;

               for (int i = face * 12; i < face * 12 + 12; i += 3) {
                  double x = vertices[i] * scale;
                  double y = vertices[i + 1] * scale;
                  double z = vertices[i + 2] * thickness;
                  v(
                     origin.x + right.x * x + up.x * y + normal.x * z,
                     origin.y + right.y * x + up.y * y + normal.y * z,
                     origin.z + right.z * x + up.z * y + normal.z * z,
                     color
                  );
               }
            }
         } finally {
            buf = previous;
         }
      }
   }

   public static void billboardPoly(double x, double y, double z, double size, double rot, float[] poly, int centerArgb, int edgeArgb) {
      if (buf != null && poly.length >= 6 && (centerArgb | edgeArgb) >>> 24 != 0) {
         double cs = Math.cos(rot) * size;
         double sn = Math.sin(rot) * size;
         int n = poly.length / 2;
         double rx = CAM_RIGHT.x;
         double ry = CAM_RIGHT.y;
         double rz = CAM_RIGHT.z;
         double ux = CAM_UP.x;
         double uy = CAM_UP.y;
         double uz = CAM_UP.z;
         double px0 = 0.0;
         double py0 = 0.0;
         double pz0 = 0.0;

         for (int i = 0; i <= n; i++) {
            float lx = poly[i % n * 2];
            float ly = poly[i % n * 2 + 1];
            double qx = lx * cs - ly * sn;
            double qy = lx * sn + ly * cs;
            double wx = x + rx * qx + ux * qy;
            double wy = y + ry * qx + uy * qy;
            double wz = z + rz * qx + uz * qy;
            if (i > 0) {
               v(x, y, z, centerArgb);
               v(px0, py0, pz0, edgeArgb);
               v(wx, wy, wz, edgeArgb);
               v(wx, wy, wz, edgeArgb);
            }

            px0 = wx;
            py0 = wy;
            pz0 = wz;
         }
      }
   }

   public static void glowSquare(double x1, double z1, double x2, double z2, double y, int argb, int fillPct, int thickness) {
      if (sbuf != null) {
         int c = ShaderUi.pack(argb, Math.round(Math.max(0, Math.min(100, fillPct)) * 15.0F / 100.0F) << 2 | Math.max(0, Math.min(3, thickness - 1)));
         squareQuad(x1, y, z1, x2, y, z1, x2, y, z2, x1, y, z2, c);
      }
   }

   public static void glowBox(double x1, double y1, double z1, double x2, double y2, double z2, int argb, int fillPct, int thickness) {
      if (sbuf != null) {
         int c = ShaderUi.pack(argb, Math.round(Math.max(0, Math.min(100, fillPct)) * 15.0F / 100.0F) << 2 | Math.max(0, Math.min(3, thickness - 1)));
         squareQuad(x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, c);
         squareQuad(x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, c);
         squareQuad(x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, c);
         squareQuad(x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, c);
         squareQuad(x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, c);
         squareQuad(x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, c);
      }
   }

   public static void glowDot(double x, double y, double z, int argb) {
      if (sbuf != null) {
         double dx = x - cx;
         double dy = y - cy;
         double dz = z - cz;
         double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
         double h = dist * pxPerUnit * 5.0 * guiScale;
         int c = ShaderUi.pack(argb, 0);
         sv(x - h, y, z - h, 2.0F, 2.0F, c);
         sv(x + h, y, z - h, 3.0F, 2.0F, c);
         sv(x + h, y, z + h, 3.0F, 3.0F, c);
         sv(x - h, y, z + h, 2.0F, 3.0F, c);
      }
   }

   private static void squareQuad(
      double ax, double ay, double az, double bx, double by, double bz, double cx2, double cy2, double cz2, double dx, double dy, double dz, int argb
   ) {
      sv(ax, ay, az, 0.0F, 0.0F, argb);
      sv(bx, by, bz, 1.0F, 0.0F, argb);
      sv(cx2, cy2, cz2, 1.0F, 1.0F, argb);
      sv(dx, dy, dz, 0.0F, 1.0F, argb);
   }

   private static void sv(double x, double y, double z, float u, float v, int argb) {
      TMP.set((float)(x - cx), (float)(y - cy), (float)(z - cz));
      MAT.transformPosition(TMP);
      sbuf.vertex(TMP.x, TMP.y, TMP.z).texture(u, v).color(argb);
   }

   private static void edges(double x1, double y1, double z1, double x2, double y2, double z2, double w, int c) {
      double[] xs = new double[]{x1, x2};
      double[] ys = new double[]{y1, y2};
      double[] zs = new double[]{z1, z2};

      for (int a = 0; a < 2; a++) {
         for (int b = 0; b < 2; b++) {
            ribbon(x1, ys[a], zs[b], x2, ys[a], zs[b], 0, w, c);
            ribbon(xs[a], y1, zs[b], xs[a], y2, zs[b], 1, w, c);
            ribbon(xs[a], ys[b], z1, xs[a], ys[b], z2, 2, w, c);
         }
      }
   }

   private static void ribbon(double ax, double ay, double az, double bx, double by, double bz, int axis, double w, int c) {
      double h = w * 0.5;
      if (axis == 0) {
         ax -= h;
         bx += h;
      } else if (axis == 1) {
         ay -= h;
         by += h;
      } else {
         az -= h;
         bz += h;
      }

      for (int k = 0; k < 2; k++) {
         int perp = (axis + 1 + k) % 3;
         double ox = perp == 0 ? h : 0.0;
         double oy = perp == 1 ? h : 0.0;
         double oz = perp == 2 ? h : 0.0;
         quad(ax - ox, ay - oy, az - oz, bx - ox, by - oy, bz - oz, bx + ox, by + oy, bz + oz, ax + ox, ay + oy, az + oz, c);
      }
   }

   public static void line(double ax, double ay, double az, double bx, double by, double bz, int argb, int thickness, boolean glow) {
      if (buf != null) {
         double mx = (ax + bx) / 2.0 - cx;
         double my = (ay + by) / 2.0 - cy;
         double mz = (az + bz) / 2.0 - cz;
         double dist = Math.max(1.0, Math.sqrt(mx * mx + my * my + mz * mz));
         double w = dist * pxPerUnit * Math.max(1.5, thickness * guiScale * 0.75);
         double dx = bx - ax;
         double dy = by - ay;
         double dz = bz - az;
         double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (!(len < 1.0E-6)) {
            dx /= len;
            dy /= len;
            dz /= len;
            double px = -dz;
            double py = 0.0;
            double pz = dx;
            double pl = Math.sqrt(px * px + dx * dx);
            if (pl < 1.0E-6) {
               px = 1.0;
               pz = 0.0;
               pl = 1.0;
            }

            px /= pl;
            pz /= pl;
            double qx = dy * pz - dz * py;
            double qy = dz * px - dx * pz;
            double qz = dx * py - dy * px;
            if (glow) {
               crossQuads(ax, ay, az, bx, by, bz, px, py, pz, qx, qy, qz, w * 1.75, argb & 16777215 | 939524096);
            }

            crossQuads(ax, ay, az, bx, by, bz, px, py, pz, qx, qy, qz, w * 0.5, argb);
         }
      }
   }

   private static void crossQuads(
      double ax, double ay, double az, double bx, double by, double bz, double px, double py, double pz, double qx, double qy, double qz, double h, int c
   ) {
      quad(
         ax - px * h,
         ay - py * h,
         az - pz * h,
         bx - px * h,
         by - py * h,
         bz - pz * h,
         bx + px * h,
         by + py * h,
         bz + pz * h,
         ax + px * h,
         ay + py * h,
         az + pz * h,
         c
      );
      quad(
         ax - qx * h,
         ay - qy * h,
         az - qz * h,
         bx - qx * h,
         by - qy * h,
         bz - qz * h,
         bx + qx * h,
         by + qy * h,
         bz + qz * h,
         ax + qx * h,
         ay + qy * h,
         az + qz * h,
         c
      );
   }

   private static void fillBox(double x1, double y1, double z1, double x2, double y2, double z2, int c) {
      quad(x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, c);
      quad(x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, c);
      quad(x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, c);
      quad(x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, c);
      quad(x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, c);
      quad(x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, c);
   }

   private static void quad(
      double ax, double ay, double az, double bx, double by, double bz, double cx2, double cy2, double cz2, double dx, double dy, double dz, int argb
   ) {
      v(ax, ay, az, argb);
      v(bx, by, bz, argb);
      v(cx2, cy2, cz2, argb);
      v(dx, dy, dz, argb);
   }

   private static void v(double x, double y, double z, int argb) {
      TMP.set((float)(x - cx), (float)(y - cy), (float)(z - cz));
      MAT.transformPosition(TMP);
      buf.vertex(TMP.x, TMP.y, TMP.z).color(argb);
   }
}
