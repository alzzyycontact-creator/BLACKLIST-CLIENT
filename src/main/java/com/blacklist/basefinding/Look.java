package com.blacklist.basefinding;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class Look {
   public static int BG = -804450540;
   public static int EDGE = 1023410175;
   public static boolean accentOverride;
   public static int ACCENT = -7570433;
   public static final int TEXT = -920584;
   public static final int MUTED = -7432797;
   public static final int TRACK = 1090519039;
   public static final int GOOD = -11870592;
   public static final int WARN = -14249;
   public static final int ORANGE = -24765;
   public static final int BAD = -43928;
   private static final float TAG_SIZE = 9.5F;

   private Look() {
   }

   public static void apply(float hue, float tint, float opacity, boolean accentOnly) {
      int a = MathHelper.clamp(Math.round(opacity * 255.0F), 60, 255);
      int base = tint <= 0.001F ? 855828 : MathHelper.hsvToRgb(hue, 0.35F + 0.45F * tint, 0.07F + 0.16F * tint) & 16777215;
      BG = a << 24 | base;
      EDGE = tint <= 0.001F ? 1023410175 : 2013265920 | MathHelper.hsvToRgb(hue, 0.3F + 0.5F * tint, 1.0F) & 16777215;
      ACCENT = 0xFF000000 | MathHelper.hsvToRgb(hue, 0.62F, 1.0F) & 16777215;
      accentOverride = accentOnly;
   }

   public static int rgb(float hue) {
      return MathHelper.hsvToRgb(hue, 0.78F, 1.0F) & 16777215;
   }

   public static int withAlpha(int argb, int a) {
      return Math.max(0, Math.min(255, a)) << 24 | argb & 16777215;
   }

   public static int health(float frac) {
      return frac > 0.6F ? -11870592 : (frac > 0.3F ? -14249 : -43928);
   }

   public static void rrect(DrawContext g, int x1, int y1, int x2, int y2, int c) {
      Ui.round(g, x1, y1, x2, y2, c);
   }

   public static void plate(DrawContext g, int x1, int y1, int x2, int y2) {
      Ui.panel(g, x1, y1, x2, y2, Ui.radius, BG, EDGE, 0, false);
   }

   public static void panel(DrawContext g, int x1, int y1, int x2, int y2, int accent) {
      Ui.panel(g, x1, y1, x2, y2, Ui.radius, BG, EDGE, withAlpha(accent, 96), false);
      Ui.corners(g, x1 + 2, y1 + 3, x1 + 4, y2 - 3, 1, 0xFF000000 | accent & 16777215, true, true, true, true);
   }

   public static int tagWidth(String text) {
      int cut = text.indexOf("  ");
      String head = cut < 0 ? text : text.substring(0, cut);
      String tail = cut < 0 ? "" : text.substring(cut).trim();
      float w = SdfText.width(SdfText.Face.BOLD, head, 9.5F);
      if (!tail.isEmpty()) {
         w += 6.0F + SdfText.width(SdfText.Face.SANS, tail, 9.5F);
      }

      return (int)Math.ceil(w) + 20;
   }

   public static int tag(DrawContext g, TextRenderer tr, String text, int cx, int y, int accent) {
      int cut = text.indexOf("  ");
      String head = cut < 0 ? text : text.substring(0, cut);
      String tail = cut < 0 ? "" : text.substring(cut).trim();
      int w = tagWidth(text);
      int h = 14;
      int x1 = cx - w / 2;
      Ui.corners(g, x1, y, x1 + w, y + h, 7, 520093695, true, true, true, true);
      Ui.corners(g, x1 + 1, y + 1, x1 + w - 1, y + h - 1, 6, -435154666, true, true, true, true);
      Ui.corners(g, x1 + 6, y + 5, x1 + 10, y + 9, 2, 0xFF000000 | accent & 16777215, true, true, true, true);
      float tx = x1 + 14;
      tx += SdfText.draw(g, SdfText.Face.BOLD, head, tx, y + 2.5F, 9.5F, -1);
      if (!tail.isEmpty()) {
         SdfText.draw(g, SdfText.Face.SANS, tail, tx + 6.0F, y + 2.5F, 9.5F, -4932922);
      }

      return w;
   }

   public static void tagClamped(DrawContext g, TextRenderer tr, String text, int cx, int y, int accent) {
      int w = tagWidth(text);
      int x = MathHelper.clamp(cx, w / 2 + 2, Math.max(w / 2 + 2, Projector.width() - w / 2 - 2));
      int yy = MathHelper.clamp(y, 2, Math.max(2, Projector.height() - 16));
      tag(g, tr, text, x, yy, accent);
   }

   public static void bar(DrawContext g, int x, int y, int w, int h, double frac, int color) {
      int r = Math.max(0, h / 2);
      Ui.corners(g, x, y, x + w, y + h, r, 1090519039, true, true, true, true);
      int f = (int)Math.round(w * MathHelper.clamp(frac, 0.0, 1.0));
      if (f > 0) {
         Ui.gradient(g, x, y, x + f, y + h, r, Ui.mix(0xFF000000 | color & 16777215, -16777216, 0.25F), 0xFF000000 | color & 16777215);
      }
   }
}
