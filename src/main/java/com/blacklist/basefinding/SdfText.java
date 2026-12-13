package com.blacklist.basefinding;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public final class SdfText {
   public static final float BASE = 10.0F;
   public static final float BASELINE = 0.7F;
   private static final SdfText.FontData[] FONTS = new SdfText.FontData[SdfText.Face.values().length];

   private SdfText() {
   }

   private static SdfText.FontData load(String name) {
      SdfText.FontData f = new SdfText.FontData();
      f.tex = Identifier.of("pameska", "textures/gui/font/sdf_" + name + ".png");
      String path = "/assets/pameska/font/sdf_" + name + ".metrics";

      try {
         SdfText.FontData var14;
         try (InputStream in = SdfText.class.getResourceAsStream(path)) {
            if (in != null) {
               BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

               String line;
               while ((line = r.readLine()) != null) {
                  String[] t = line.trim().split("\\s+");
                  if (t.length != 0) {
                     String var7 = t[0];
                     switch (var7) {
                        case "font":
                           f.texW = Integer.parseInt(t[1]);
                           f.texH = Integer.parseInt(t[2]);
                           f.em = Integer.parseInt(t[3]);
                           break;
                        case "g":
                           SdfText.Glyph g = new SdfText.Glyph();
                           int cp = Integer.parseInt(t[1]);
                           g.u = Integer.parseInt(t[2]);
                           g.v = Integer.parseInt(t[3]);
                           g.w = Integer.parseInt(t[4]);
                           g.h = Integer.parseInt(t[5]);
                           g.xo = Integer.parseInt(t[6]);
                           g.yo = Integer.parseInt(t[7]);
                           g.adv = Float.parseFloat(t[8]);
                           f.glyphs.put(cp, g);
                           break;
                        case "k":
                           f.kern.put(Integer.parseInt(t[1]) << 16 | Integer.parseInt(t[2]), Float.parseFloat(t[3]));
                     }
                  }
               }

               f.fallback = f.glyphs.get(63);
               f.ok = f.texW > 0 && f.em > 0 && f.fallback != null;
               return f;
            }

            var14 = f;
         }

         return var14;
      } catch (Exception var13) {
         f.ok = false;
         return f;
      }
   }

   private static SdfText.Glyph glyph(SdfText.FontData f, int cp) {
      SdfText.Glyph g = f.glyphs.get(cp);
      return g != null ? g : f.fallback;
   }

   private static boolean needsFallback(SdfText.FontData f, String text) {
      return text.codePoints().anyMatch(cp -> !f.glyphs.containsKey(cp));
   }

   private static Text nativeText(SdfText.Face face, String text) {
      return switch (face) {
         case BOLD -> Fonts.bold(text);
         case SERIF -> Fonts.serif(text);
         case SERIF_ITALIC -> Fonts.serifItalic(text);
         default -> Fonts.sans(text);
      };
   }

   public static float width(SdfText.Face face, String s, float size) {
      SdfText.FontData f = FONTS[face.ordinal()];
      if (s.isEmpty()) {
         return 0.0F;
      } else if (f.ok && !needsFallback(f, s)) {
         float pen = 0.0F;
         int prev = 0;

         for (int i = 0; i < s.length(); i++) {
            int cp = s.charAt(i);
            SdfText.Glyph g = glyph(f, cp);
            if (g != null) {
               if (prev != 0) {
                  Float k = f.kern.get(prev << 16 | cp);
                  if (k != null) {
                     pen += k;
                  }
               }

               pen += g.adv;
               prev = cp;
            }
         }

         return pen * size / f.em;
      } else {
         return MinecraftClient.getInstance().textRenderer.getWidth(nativeText(face, s)) * size / 10.0F;
      }
   }

   public static float draw(DrawContext g, SdfText.Face face, String s, float x, float y, float size, int argb) {
      SdfText.FontData f = FONTS[face.ordinal()];
      if (!s.isEmpty() && argb >>> 24 >= 6) {
         if (f.ok && !needsFallback(f, s)) {
            float k = size / f.em;
            Matrix3x2fStack m = g.getMatrices();
            m.pushMatrix();
            m.translate(x, y);
            m.scale(k, k);
            float base = 0.7F * size / k;
            float pen = 0.0F;
            int prev = 0;

            for (int i = 0; i < s.length(); i++) {
               int cp = s.charAt(i);
               SdfText.Glyph gl = glyph(f, cp);
               if (gl != null) {
                  if (prev != 0) {
                     Float kn = f.kern.get(prev << 16 | cp);
                     if (kn != null) {
                        pen += kn;
                     }
                  }

                  if (gl.w > 0) {
                     g.drawTexture(
                        ShaderUi.textPipeline(),
                        f.tex,
                        Math.round(pen) + gl.xo,
                        Math.round(base) + gl.yo,
                        gl.u,
                        gl.v,
                        gl.w,
                        gl.h,
                        gl.w,
                        gl.h,
                        f.texW,
                        f.texH,
                        argb
                     );
                  }

                  pen += gl.adv;
                  prev = cp;
               }
            }

            m.popMatrix();
            return pen * k;
         } else {
            Matrix3x2fStack pose = g.getMatrices();
            pose.pushMatrix();

            try {
               pose.translate(x, y);
               pose.scale(size / 10.0F, size / 10.0F);
               g.drawText(MinecraftClient.getInstance().textRenderer, nativeText(face, s), 0, 0, argb, false);
            } finally {
               pose.popMatrix();
            }

            return width(face, s, size);
         }
      } else {
         return width(face, s, size);
      }
   }

   public static float draw(DrawContext g, SdfText.Face face, String s, float x, float y, int argb) {
      return draw(g, face, s, x, y, 10.0F, argb);
   }

   public static void centered(DrawContext g, SdfText.Face face, String s, float cx, float y, float size, int argb) {
      draw(g, face, s, cx - width(face, s, size) / 2.0F, y, size, argb);
   }

   public static int w(String s) {
      return (int)Math.ceil(width(SdfText.Face.SANS, s, 10.0F));
   }

   public static void ui(DrawContext g, String s, float x, float y, int color, boolean shadow) {
      if (shadow) {
         draw(g, SdfText.Face.SANS, s, x + 1.0F, y + 1.0F, 10.0F, color & 0xFF000000 | (color & 16579836) >> 2);
      }

      draw(g, SdfText.Face.SANS, s, x, y, 10.0F, color);
   }

   public static String trim(String s, int max, boolean fromEnd) {
      if (w(s) <= max) {
         return s;
      } else {
         String t = s;

         while (!t.isEmpty() && w(t) > max) {
            t = fromEnd ? t.substring(1) : t.substring(0, t.length() - 1);
         }

         return t;
      }
   }

   public static String trim(String s, int max) {
      return trim(s, max, false);
   }

   static {
      FONTS[SdfText.Face.SANS.ordinal()] = load("sans");
      FONTS[SdfText.Face.BOLD.ordinal()] = load("bold");
      FONTS[SdfText.Face.SERIF.ordinal()] = load("serif");
      FONTS[SdfText.Face.SERIF_ITALIC.ordinal()] = load("serif_italic");
   }

   public static enum Face {
      SANS,
      BOLD,
      SERIF,
      SERIF_ITALIC;
   }

   private static final class FontData {
      Identifier tex;
      int texW;
      int texH;
      int em;
      final Map<Integer, SdfText.Glyph> glyphs = new HashMap<>();
      final Map<Integer, Float> kern = new HashMap<>();
      SdfText.Glyph fallback;
      boolean ok;
   }

   private static final class Glyph {
      int u;
      int v;
      int w;
      int h;
      int xo;
      int yo;
      float adv;
   }
}
