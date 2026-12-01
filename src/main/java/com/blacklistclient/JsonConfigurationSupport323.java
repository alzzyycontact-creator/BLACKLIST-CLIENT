package com.blacklistclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class JsonConfigurationSupport323 {
   public static final int D = -12564250;
   static final int r = 16384;
   static final int J = 32;
   public boolean Z;
   public int b = -12564250;
   private final Map<String, JsonConfigurationSupport323.y> p = new LinkedHashMap<>();

   public JsonConfigurationSupport323.y F(String var1) {
      return this.p.get(var1);
   }

   public void A(String var1, JsonConfigurationSupport323.y var2) {
      if (var1 != null && var1.matches("[A-Z][A-Z0-9_]{0,31}")) {
         if (Math.abs(var2.x()) > 16384 || Math.abs(var2.y()) > 16384) {
            throw new IllegalArgumentException("Panel position out of range");
         }

         if (this.p.size() < 32 || this.p.containsKey(var1)) {
            this.p.put(var1, var2);
         }
      } else {
         throw new IllegalArgumentException("Invalid panel identifier");
      }
   }

   public void k() {
      this.p.clear();
   }

   public int v() {
      return this.p.size();
   }

   public JsonObject t() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("enabled", this.Z);
      var1.addProperty("color", this.b);
      JsonObject var2 = new JsonObject();
      this.p.forEach((var1x, var2x) -> {
         JsonObject var3 = new JsonObject();
         var3.addProperty("x", var2x.x());
         var3.addProperty("y", var2x.y());
         var3.addProperty("open", var2x.open());
         var2.add(var1x, var3);
      });
      var1.add("panels", var2);
      return var1;
   }

   public static JsonConfigurationSupport323 Z(JsonObject var0) {
      JsonConfigurationSupport323 var1 = new JsonConfigurationSupport323();

      try {
         if (var0.has("enabled")) {
            var1.Z = JsonConfigurationSupport420.o(var0.get("enabled"));
         }
      } catch (RuntimeException var12) {
      }

      try {
         JsonElement var2 = var0.get("color");
         if (var2 != null && var2.isJsonPrimitive() && var2.getAsJsonPrimitive().isNumber()) {
            long var3 = var2.getAsLong();
            if (var3 >= -2147483648L && var3 <= 4294967295L) {
               var1.b = (int)var3;
            }
         }
      } catch (RuntimeException var11) {
      }

      try {
         JsonObject var15 = var0.getAsJsonObject("panels");
         if (var15 != null && var15.size() <= 32) {
            for (var var4 : var15.entrySet()) {
               try {
                  JsonObject var5 = ((JsonElement)var4.getValue()).getAsJsonObject();
                  if (var5.get("x").getAsJsonPrimitive().isNumber() && var5.get("y").getAsJsonPrimitive().isNumber()) {
                     double var6 = var5.get("x").getAsDouble();
                     double var8 = var5.get("y").getAsDouble();
                     if (var6 == Math.rint(var6) && var8 == Math.rint(var8)) {
                        int var10 = var5.has("open") && !JsonConfigurationSupport420.o(var5.get("open")) ? 0 : 1;
                        var1.A((String)var4.getKey(), new JsonConfigurationSupport323.y((int)var6, (int)var8, ((var10) != 0)));
                     }
                  }
               } catch (RuntimeException var13) {
               }
            }
         }
      } catch (RuntimeException var14) {
      }

      return var1;
   }

   public record y(int x, int y, boolean open) {
   }
}
