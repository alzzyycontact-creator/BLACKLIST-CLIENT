package com.blacklist.basefinding;

import net.minecraft.client.gui.DrawContext;

public final class Ui {
   public static int radius = 4;
   public static final int SELECTED_ALPHA = 102;

   private Ui() {
   }

   private static int inset(int d, int r) {
      if (d >= r) {
         return 0;
      } else {
         double dy = r - d - 0.5;
         return (int)Math.round(r - Math.sqrt((double)r * r - dy * dy));
      }
   }

   public static int cornerInset(int d, int r) {
      return inset(d, r);
   }

   public static int mix(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int aa = a >>> 24;
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int ba = b >>> 24;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      return Math.round(aa + (ba - aa) * t) << 24 | Math.round(ar + (br - ar) * t) << 16 | Math.round(ag + (bg - ag) * t) << 8 | Math.round(ab + (bb - ab) * t);
   }

   public static void gradient(DrawContext g, int x1, int y1, int x2, int y2, int r, int left, int right) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0) {
         r = Math.min(r, Math.min(w, h) / 2);
         if (left == right) {
            ShaderUi.shape(g, ShaderUi.Mode.FLAT, x1, y1, x2, y2, r, left);
         } else {
            ShaderUi.shape(g, ShaderUi.Mode.RAMP_DOWN, x1, y1, x2, y2, r, left);
            ShaderUi.shape(g, ShaderUi.Mode.RAMP_UP, x1, y1, x2, y2, r, right);
         }
      }
   }

   public static void hueStrip(DrawContext g, int x1, int y1, int x2, int y2, int r) {
      ShaderUi.shape(g, ShaderUi.Mode.HUE, x1, y1, x2, y2, Math.min(r, Math.min(x2 - x1, y2 - y1) / 2), -1);
   }

   public static void wheel(DrawContext g, int x1, int y1, int x2, int y2, float brightness) {
      ShaderUi.shape(g, ShaderUi.Mode.WHEEL, x1, y1, x2, y2, Math.round(Math.max(0.0F, Math.min(1.0F, brightness)) * 63.0F), -1);
   }

   /** The six-argument shape several finders use: radius defaults, no glow. */
   public static void panel(DrawContext g, int x1, int y1, int x2, int y2, int fill) {
      panel(g, x1, y1, x2, y2, radius, fill, 0x30FFFFFF, 0);
   }

   public static void panel(DrawContext g, int x1, int y1, int x2, int y2, int r, int fill, int edge, int glow) {
      panel(g, x1, y1, x2, y2, r, fill, edge, glow, true);
   }

   public static void panel(DrawContext g, int x1, int y1, int x2, int y2, int r, int fill, int edge, int glow, boolean allowBlob) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0) {
         r = Math.min(r, Math.min(w, h) / 2);
         boolean blob = allowBlob && ShaderUi.blob && w >= 40 && h >= 24;
         float gs = ShaderUi.glow;
         if (gs > 0.02F && glow >>> 24 != 0 && w >= 24 && h >= 14) {
            int a = Math.min(255, Math.round((glow >>> 24) * gs / 0.6F));
            ShaderUi.halo(g, x1, y1, x2, y2, r, 6 + Math.round(8.0F * gs), a << 24 | glow & 16777215, blob);
         }

         ShaderUi.shape(g, ShaderUi.Mode.PANEL, x1, y1, x2, y2, r, fill, blob);
         ShaderUi.shape(g, ShaderUi.Mode.RING, x1, y1, x2, y2, r, edge, blob);
      }
   }

   public static void selected(DrawContext g, int x1, int y1, int x2, int y2, int r, int fill, int seed) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0 && fill >>> 24 != 0) {
         r = Math.min(r, Math.min(w, h) / 2);
         ShaderUi.shape(g, ShaderUi.Mode.FLAT, x1, y1, x2, y2, r, 1711276032 | fill & 16777215);
      }
   }

   public static void selected(DrawContext g, int x1, int y1, int x2, int y2, int r, int fill, String name) {
      selected(g, x1, y1, x2, y2, r, fill, 0);
   }

   public static void selected(DrawContext g, int x1, int y1, int x2, int y2, int r, int fill) {
      selected(g, x1, y1, x2, y2, r, fill, 0);
   }

   public static void round(DrawContext g, int x1, int y1, int x2, int y2, int c) {
      corners(g, x1, y1, x2, y2, radius, c, true, true, true, true);
   }

   public static void corners(DrawContext g, int x1, int y1, int x2, int y2, int r, int c, boolean tl, boolean tr, boolean br, boolean bl) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w > 0 && h > 0 && c >>> 24 != 0) {
         r = Math.min(r, Math.min(w, h) / 2);
         if (r > 0 && (tl || tr || br || bl)) {
            if (tl && tr && br && bl) {
               ShaderUi.shape(g, ShaderUi.Mode.FLAT, x1, y1, x2, y2, r, c);
            } else if (tl == tr && bl == br) {
               g.enableScissor(x1, y1, x2, y2);
               ShaderUi.shape(g, ShaderUi.Mode.FLAT, x1, tl ? y1 : y1 - r, x2, bl ? y2 : y2 + r, r, c);
               g.disableScissor();
            } else if (tl == bl && tr == br) {
               g.enableScissor(x1, y1, x2, y2);
               ShaderUi.shape(g, ShaderUi.Mode.FLAT, tl ? x1 : x1 - r, y1, tr ? x2 : x2 + r, y2, r, c);
               g.disableScissor();
            } else {
               cornersLegacy(g, x1, y1, x2, y2, r, c, tl, tr, br, bl);
            }
         } else {
            g.fill(x1, y1, x2, y2, c);
         }
      }
   }

   private static void cornersLegacy(DrawContext g, int x1, int y1, int x2, int y2, int r, int c, boolean tl, boolean tr, boolean br, boolean bl) {
      int h = y2 - y1;

      for (int d = 0; d < r; d++) {
         int o = inset(d, r);
         g.fill(x1 + (tl ? o : 0), y1 + d, x2 - (tr ? o : 0), y1 + d + 1, c);
         g.fill(x1 + (bl ? o : 0), y2 - 1 - d, x2 - (br ? o : 0), y2 - d, c);
      }

      if (h - 2 * r > 0) {
         g.fill(x1, y1 + r, x2, y2 - r, c);
      }
   }

   public static void ring(DrawContext g, int x1, int y1, int x2, int y2, int r, int c) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w >= 2 && h >= 2 && c >>> 24 != 0) {
         ShaderUi.shape(g, ShaderUi.Mode.RING, x1, y1, x2, y2, Math.min(r, Math.min(w, h) / 2), c);
      }
   }

   public static void outline(DrawContext g, int x1, int y1, int x2, int y2, int c) {
      outline(g, x1, y1, x2, y2, c, true, true, true, true);
   }

   public static void outline(DrawContext g, int x1, int y1, int x2, int y2, int c, boolean tl, boolean tr, boolean br, boolean bl) {
      int w = x2 - x1;
      int h = y2 - y1;
      if (w >= 2 && h >= 2 && c >>> 24 != 0) {
         int r = Math.min(radius, Math.min(w, h) / 2);
         if (tl && tr && br && bl) {
            ShaderUi.shape(g, ShaderUi.Mode.RING, x1, y1, x2, y2, r, c);
         } else {
            outlineLegacy(g, x1, y1, x2, y2, c, tl, tr, br, bl);
         }
      }
   }

   private static void outlineLegacy(DrawContext g, int x1, int y1, int x2, int y2, int c, boolean tl, boolean tr, boolean br, boolean bl) {
      int w = x2 - x1;
      int h = y2 - y1;
      int r = Math.min(radius, Math.min(w, h) / 2);
      if (r <= 1) {
         Gfx.outline(g, x1, y1, x2, y2, 1, c);
      } else {
         int ri = r - 1;

         for (int d = 0; d < r; d++) {
            ring(g, x1, x2, y1 + d, d, r, ri, tl, tr, c);
            ring(g, x1, x2, y2 - 1 - d, d, r, ri, bl, br, c);
         }

         if (h - 2 * r > 0) {
            g.fill(x1, y1 + r, x1 + 1, y2 - r, c);
            g.fill(x2 - 1, y1 + r, x2, y2 - r, c);
         }
      }
   }

   private static void ring(DrawContext g, int x1, int x2, int y, int d, int r, int ri, boolean roundL, boolean roundR, int c) {
      int oL = roundL ? inset(d, r) : 0;
      int oR = roundR ? inset(d, r) : 0;
      if (d == 0) {
         g.fill(x1 + oL, y, x2 - oR, y + 1, c);
      } else {
         int iL = 1 + (roundL ? inset(d - 1, ri) : 0);
         int iR = 1 + (roundR ? inset(d - 1, ri) : 0);
         g.fill(x1 + oL, y, x1 + Math.max(oL + 1, iL), y + 1, c);
         g.fill(x2 - Math.max(oR + 1, iR), y, x2 - oR, y + 1, c);
      }
   }
}
