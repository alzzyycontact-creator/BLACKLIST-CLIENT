package com.blacklistclient;

import com.google.gson.JsonObject;
import java.util.UUID;
import net.minecraft.class_1011;
import net.minecraft.class_2960;

public final class JsonConfigurationSupport725 {
   public static JsonConfigurationSupport725.k p;

   public static JsonConfigurationSupport725.k o(UUID var0, UUID var1) {
      return var1.equals(var0) ? p : null;
   }

   public static JsonConfigurationSupport725.k x(String var0, JsonConfigurationSupport726 var1, class_1011 var2, class_1011 var3) {
      return new JsonConfigurationSupport725.k(BinaryBufferSupport667.r(var0 + "/skin", var2), BinaryBufferSupport667.r(var0 + "/cape", var3), var1.slim(), var1.hideCape(), var1.name(), var1.cosmetics());
   }

   public static void l() {
      if (p != null) {
         p.close();
      }

      p = null;
   }

   private JsonConfigurationSupport725() {
   }

   public record k(class_2960 skin, class_2960 cape, boolean slim, boolean hideCape, String name, JsonObject cosmetics) {
      void close() {
         BinaryBufferSupport667.G(this.skin);
         BinaryBufferSupport667.G(this.cape);
      }
   }
}
