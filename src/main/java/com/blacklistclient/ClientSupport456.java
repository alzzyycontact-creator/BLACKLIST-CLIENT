package com.blacklistclient;

import com.blacklistclient.module.HUDModule;

public final class ClientSupport456 {
   public static GuiDrawingSupport746.Type_r D(String var0) {
      return switch (var0) {
         case "SF Pro" -> GuiDrawingSupport746.Type_r.d;
         case "Minecraft" -> GuiDrawingSupport746.Type_r.r;
         default -> GuiDrawingSupport746.Type_r.V;
      };
   }

   public static GuiDrawingSupport746.Type_r o() {
      HUDModule var0 = HUDModule.y();
      return D(var0 == null ? "Inter" : var0.a.getValue());
   }

   public static double g() {
      return o() == GuiDrawingSupport746.Type_r.r ? 9.0 : 11.0;
   }

   public static int x(String var0, double var1) {
      return (int)Math.ceil(GuiDrawingSupport746.z(var0, o()) * var1 / g());
   }

   public static String t(String var0, double var1, double var3) {
      return GuiDrawingSupport746.n(var0, Math.max(0, (int)Math.floor(var1 * g() / var3)), o());
   }

   public static double i(String var0) {
      return switch (var0) {
         case "SF Pro" -> 5.25;
         case "Minecraft" -> 4.5;
         default -> 5.125;
      };
   }

   public static double y(double var0, double var2, double var4) {
      HUDModule var6 = HUDModule.y();
      String var7 = var6 == null ? "Inter" : var6.a.getValue();
      return var0 + var2 / 2.0 - i(var7) * var4 / g();
   }

   private ClientSupport456() {
   }
}
