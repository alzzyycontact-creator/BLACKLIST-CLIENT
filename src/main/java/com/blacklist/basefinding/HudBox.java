package com.blacklist.basefinding;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class HudBox {
   public static final int TOP = 22;
   public static final int LINE = 12;
   public static final int PAD = 8;
   private static final int BG = -485486314;
   private static final int EDGE = 352321535;
   private static final int BADGE = 788529151;
   private static final float TITLE = 10.5F;

   private HudBox() {
   }

   public static int height(int rows) {
      return 22 + Math.max(1, rows) * 12 + 4;
   }

   public static int width(int min, String title, Iterable<String> rows) {
      TextRenderer font = MinecraftClient.getInstance().textRenderer;
      int w = Math.max(min, (int)SdfText.width(SdfText.Face.BOLD, title, 10.5F) + 16 + 34);
      if (rows != null) {
         for (String r : rows) {
            w = Math.max(w, font.getWidth(r) + 16 + 10);
         }
      }

      return w;
   }

   public static void frame(DrawContext g, int x, int y, int w, int h, String title, String right) {
      Ui.round(g, x, y, x + w, y + h, 352321535);
      Ui.round(g, x + 1, y + 1, x + w - 1, y + h - 1, -485486314);
      Ui.corners(g, x + 8, y + 8, x + 8 + 6, y + 14, 2, 0xFF000000 | Look.ACCENT & 16777215, true, true, true, true);
      SdfText.draw(g, SdfText.Face.BOLD, title, x + 8 + 11, y + 6, 10.5F, -1);
      if (right != null && !right.isEmpty()) {
         float tw = SdfText.width(SdfText.Face.BOLD, right, 9.0F);
         int bw = (int)Math.ceil(tw) + 10;
         int bx = x + w - 8 - bw + 2;
         Ui.corners(g, bx, y + 5, bx + bw, y + 17, 6, 788529151, true, true, true, true);
         SdfText.draw(g, SdfText.Face.BOLD, right, bx + 5, y + 7, 9.0F, -1);
      }
   }

   public static void frame(DrawContext g, int x, int y, int w, int h, String title) {
      frame(g, x, y, w, h, title, null);
   }

   public static void row(DrawContext g, int x, int y, int i, String text, int color) {
      g.drawText(MinecraftClient.getInstance().textRenderer, text, x + 8, y + 22 + i * 12, color, true);
   }

   public static void item(DrawContext g, int x, int y, int i, String text, int marker, int color) {
      int yy = y + 22 + i * 12;
      Ui.corners(g, x + 8, yy + 2, x + 8 + 5, yy + 7, 1, 0xFF000000 | marker & 16777215, true, true, true, true);
      g.drawText(MinecraftClient.getInstance().textRenderer, text, x + 8 + 10, yy, color, true);
   }

   public static void item(DrawContext g, int x, int y, int i, String text, int marker, String note) {
      item(g, x, y, i, text, marker, -1);
      if (note != null && !note.isEmpty()) {
         TextRenderer font = MinecraftClient.getInstance().textRenderer;
         g.drawText(font, note, x + 8 + 10 + font.getWidth(text) + 5, y + 22 + i * 12, -7432797, true);
      }
   }

   public static void row(DrawContext g, int x, int y, int i, String label, int labelColor, String value, int valueColor) {
      TextRenderer font = MinecraftClient.getInstance().textRenderer;
      int yy = y + 22 + i * 12;
      g.drawText(font, label, x + 8, yy, labelColor, true);
      g.drawText(font, value, x + 8 + font.getWidth(label) + 6, yy, valueColor, true);
   }
}
