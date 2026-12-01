package com.blacklistclient;

import net.minecraft.class_310;
import net.minecraft.class_437;

public interface MinecraftClientSupport637 {
   void blacklistOpenMenuPopup();

   ClientSupport509 blacklistMenuPopup();

   boolean blacklistDrawingMenuPopup();

   static ClientSupport509 P(class_437 var0) {
      return var0 instanceof MinecraftClientSupport637 var1 ? var1.blacklistMenuPopup() : null;
   }

   static ClientData477.g A(class_437 var0) {
      if (class_310.method_1551().field_1687 != null) {
         return ClientData477.g.REST;
      }

      ClientSupport509 var1 = P(var0);
      return var1 == null ? ClientData477.g.REST : var1.V();
   }

   static boolean x() {
      class_310 var0 = class_310.method_1551();
      JsonConfigurationSupport789 var1 = BlackListClient.b().e().F();
      return var1.k && var1.U != ClientState690.r.y && (Double)var0.field_1690.method_45581().method_41753() > 0.0;
   }
}
