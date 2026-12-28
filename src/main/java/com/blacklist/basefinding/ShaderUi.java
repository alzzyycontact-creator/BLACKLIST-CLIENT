package com.blacklist.basefinding;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public final class ShaderUi {
   private static final String NS = "pameska";
   private static final Identifier DUMMY = Identifier.of("pameska", "textures/gui/icons/crown.png");
   private static final RenderPipeline[] SOLID = new RenderPipeline[ShaderUi.Mode.values().length];
   private static final RenderPipeline[] BLOB = new RenderPipeline[ShaderUi.Mode.values().length];
   public static boolean blob;
   public static float glow;
   public static final float PILL_R = -1.0F;

   private ShaderUi() {
   }

   private static RenderPipeline build(String shader) {
      Builder builder = RenderPipeline.builder(new Snippet[0])
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
         .withUniform("Projection", UniformType.UNIFORM_BUFFER)
         .withLocation(Identifier.of("pameska", "pipeline/ui_" + shader))
         .withVertexShader(Identifier.of("pameska", "core/ui_shape"))
         .withFragmentShader(Identifier.of("pameska", "core/ui_" + shader))
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthWrite(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false);
      if (shader.equals("text")) {
         builder.withSampler("Sampler0");
      }

      return RenderPipelines.register(builder.build());
   }

   public static void init() {
   }

   static int pack(int argb, int param) {
      param = Math.max(0, Math.min(63, param));
      int a = argb >>> 24;
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      r = r & 252 | param >> 4 & 3;
      g = g & 252 | param >> 2 & 3;
      b = b & 252 | param & 3;
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static void quad(DrawContext g, RenderPipeline pipe, int x1, int y1, int x2, int y2, int packed) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0 && pipe != null) {
         g.drawTexture(pipe, DUMMY, x1, y1, -1.0F, -1.0F, w, h, 2, 2, 1, 1, packed);
      }
   }

   public static void shape(DrawContext g, ShaderUi.Mode mode, int x1, int y1, int x2, int y2, int radius, int argb, boolean blobShape) {
      if (argb >>> 24 != 0) {
         RenderPipeline p = blobShape && BLOB[mode.ordinal()] != null ? BLOB[mode.ordinal()] : SOLID[mode.ordinal()];
         quad(g, p, x1, y1, x2, y2, pack(argb, radius));
      }
   }

   public static void shape(DrawContext g, ShaderUi.Mode mode, int x1, int y1, int x2, int y2, int radius, int argb) {
      shape(g, mode, x1, y1, x2, y2, radius, argb, false);
   }

   public static void halo(DrawContext g, int x1, int y1, int x2, int y2, int radius, int spread, int argb, boolean blobShape) {
      if (argb >>> 24 != 0 && spread >= 2) {
         spread = Math.min(14, spread) & -2;
         radius = Math.min(14, radius) & -2;
         RenderPipeline p = blobShape && BLOB[ShaderUi.Mode.GLOW.ordinal()] != null ? BLOB[ShaderUi.Mode.GLOW.ordinal()] : SOLID[ShaderUi.Mode.GLOW.ordinal()];
         quad(g, p, x1 - spread, y1 - spread, x2 + spread, y2 + spread, pack(argb, spread / 2 << 3 | radius / 2));
      }
   }

   public static void slice(DrawContext g, boolean ring, int index, float cx, float cy, float rOut, float rIn, int argb) {
      if (argb >>> 24 != 0) {
         int ro = Math.max(2, Math.round(rOut));
         int r = ro + 8;
         int ratio = Math.max(0, Math.min(15, Math.round(rIn / ro * 40.0F)));
         int x1 = Math.round(cx) - r;
         int y1 = Math.round(cy) - r;
         quad(g, SOLID[(ring ? ShaderUi.Mode.SLICE_RING : ShaderUi.Mode.SLICE).ordinal()], x1, y1, x1 + 2 * r, y1 + 2 * r, pack(argb, ratio << 2 | index));
      }
   }

   public static void segment(DrawContext g, boolean ring, int index, int n, float cx, float cy, float rOut, int argb) {
      if (argb >>> 24 != 0) {
         int ro = Math.max(4, Math.round(rOut));
         int r = ro + 10;
         int x1 = Math.round(cx) - r;
         int y1 = Math.round(cy) - r;
         int code = Math.max(2, Math.min(9, n)) - 2 << 3 | index & 7;
         quad(g, SOLID[(ring ? ShaderUi.Mode.SEG_RING : ShaderUi.Mode.SEG).ordinal()], x1, y1, x1 + 2 * r, y1 + 2 * r, pack(argb, code));
      }
   }

   public static RenderPipeline textPipeline() {
      return SOLID[ShaderUi.Mode.TEXT.ordinal()];
   }

   public static void line(DrawContext g, double x1, double y1, double x2, double y2, float width, int argb) {
      if (argb >>> 24 != 0) {
         double dx = x2 - x1;
         double dy = y2 - y1;
         double len = Math.hypot(dx, dy);
         if (len > 0.5 && !(len > 20000.0)) {
            float hw = Math.max(0.5F, width / 2.0F);
            int code = Math.max(1, Math.min(63, Math.round(hw * 4.0F)));
            int L = 2 * (int)Math.ceil(len / 2.0) + 8;
            int H = 2 * (int)Math.ceil(hw + 4.0F);
            Matrix3x2fStack m = g.getMatrices();
            m.pushMatrix();
            m.translate((float)((x1 + x2) / 2.0), (float)((y1 + y2) / 2.0));
            m.rotate((float)Math.atan2(dy, dx));
            quad(g, SOLID[ShaderUi.Mode.LINE.ordinal()], -L / 2, -H / 2, L / 2, H / 2, pack(argb, code));
            m.popMatrix();
         }
      }
   }

   public static void blob(DrawContext g, int cx, int cy, int hw, int hh, int seed, int fill, int edge) {
      quad(g, SOLID[ShaderUi.Mode.BLOBX.ordinal()], cx - hw, cy - hh, cx + hw, cy + hh, pack(fill, seed));
      quad(g, SOLID[ShaderUi.Mode.BLOBX_RING.ordinal()], cx - hw, cy - hh, cx + hw, cy + hh, pack(edge, seed));
   }

   public static float poseScale(DrawContext g) {
      Matrix3x2fStack m = g.getMatrices();
      float k = (float)Math.sqrt(m.m00() * m.m00() + m.m01() * m.m01());
      return k < 1.0E-4F ? 1.0F : k;
   }

   private static void fquad(DrawContext g, RenderPipeline pipe, float x, float y, float w, float h, int packed) {
      if (pipe != null && !(w < 0.01F) && !(h < 0.01F)) {
         int bw = Math.max(1, (int)Math.ceil(w - 0.001));
         int bh = Math.max(1, (int)Math.ceil(h - 0.001));
         Matrix3x2fStack m = g.getMatrices();
         m.pushMatrix();
         m.translate(x, y);
         m.scale(w / bw, h / bh);
         quad(g, pipe, 0, 0, bw, bh, packed);
         m.popMatrix();
      }
   }

   private static int radiusCode(float radius, float k) {
      return radius < 0.0F ? 63 : Math.max(0, Math.min(62, Math.round(radius * k * 4.0F)));
   }

   public static void fancy(DrawContext g, ShaderUi.Mode mode, float x, float y, float w, float h, float radius, int argb) {
      if (argb >>> 24 != 0 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float k = poseScale(g);
         float pad = 1.0F / k;
         fquad(g, SOLID[mode.ordinal()], x - pad, y - pad, w + 2.0F * pad, h + 2.0F * pad, pack(argb, radiusCode(radius, k)));
      }
   }

   public static void knob(DrawContext g, float cx, float cy, float r, int argb) {
      if (argb >>> 24 != 0 && !(r <= 0.0F)) {
         float pad = 1.0F / poseScale(g);
         float s = 2.0F * (r + pad);
         fquad(g, SOLID[ShaderUi.Mode.KNOB.ordinal()], cx - r - pad, cy - r - pad, s, s, pack(argb, 0));
      }
   }

   public static void spot(DrawContext g, float cx, float cy, float rx, float ry, int sharp, int argb) {
      if (argb >>> 24 != 0 && !(rx <= 0.0F) && !(ry <= 0.0F)) {
         fquad(g, SOLID[ShaderUi.Mode.SPOT.ordinal()], cx - rx, cy - ry, rx * 2.0F, ry * 2.0F, pack(argb, sharp));
      }
   }

   public static void shadow(DrawContext g, float x, float y, float w, float h, int spread, int argb) {
      if (argb >>> 24 != 0) {
         float k = poseScale(g);
         int code = Math.max(2, Math.min(63, Math.round(spread * k)));
         float inf = code / k;
         fquad(g, SOLID[ShaderUi.Mode.SHADOW.ordinal()], x - inf, y - inf, w + 2.0F * inf, h + 2.0F * inf, pack(argb, code));
      }
   }

   public static void bokeh(DrawContext g, float cx, float cy, float r, int fill, int argb) {
      if (argb >>> 24 != 0 && !(r <= 0.5F)) {
         float s = 2.0F * (r + 3.0F / poseScale(g));
         fquad(g, SOLID[ShaderUi.Mode.BOKEH.ordinal()], cx - s / 2.0F, cy - s / 2.0F, s, s, pack(argb, fill));
      }
   }

   public static void crescent(DrawContext g, float x, float y, float size, int argb) {
      if (argb >>> 24 != 0) {
         float pad = 3.0F / poseScale(g);
         fquad(g, SOLID[ShaderUi.Mode.CRESCENT.ordinal()], x - pad, y - pad, size + 2.0F * pad, size + 2.0F * pad, pack(argb, 0));
      }
   }

   public static void backdrop(DrawContext g, int w, int h, int argb, int dots) {
      if (argb >>> 24 != 0 && w > 0 && h > 0) {
         quad(g, SOLID[ShaderUi.Mode.BACKDROP.ordinal()], 0, 0, w, h, pack(argb, dots));
      }
   }

   public static void cardLight(DrawContext g, float x, float y, float w, float h, int radius, float lx, float ly, int reach, int alpha) {
      if (alpha > 0 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float k = poseScale(g);
         float pad = 1.0F / k;
         int r = Math.max(0, Math.min(255, Math.round(Math.max(0.0F, Math.min(1.0F, lx)) * 255.0F)));
         int gg = Math.max(0, Math.min(255, Math.round(Math.max(0.0F, Math.min(1.0F, ly)) * 255.0F)));
         int rad = Math.max(0, Math.min(15, Math.round(radius * k)));
         int b = rad << 4 | Math.max(0, Math.min(15, reach));
         int argb = Math.min(255, alpha) << 24 | r << 16 | gg << 8 | b;
         fquad(g, SOLID[ShaderUi.Mode.CARD_LIGHT.ordinal()], x - pad, y - pad, w + 2.0F * pad, h + 2.0F * pad, argb);
      }
   }

   static {
      for (ShaderUi.Mode m : ShaderUi.Mode.values()) {
         String n = m.name().toLowerCase(Locale.ROOT);
         SOLID[m.ordinal()] = build(n);
         if (m == ShaderUi.Mode.PANEL || m == ShaderUi.Mode.RING || m == ShaderUi.Mode.GLOW) {
            BLOB[m.ordinal()] = build(n + "_blob");
         }
      }

      blob = true;
      glow = 0.6F;
   }

   public static enum Mode {
      FLAT,
      PANEL,
      RING,
      GLOW,
      RAMP_UP,
      RAMP_DOWN,
      HUE,
      SLICE,
      SLICE_RING,
      SEG,
      SEG_RING,
      TEXT,
      LINE,
      BLOBX,
      BLOBX_RING,
      WHEEL,
      GLASS,
      GLASS_EDGE,
      PILL,
      PILL_RING,
      GRAD,
      KNOB,
      SPOT,
      CARD_LIGHT,
      BOKEH,
      BACKDROP,
      CRESCENT,
      SHADOW;
   }
}
