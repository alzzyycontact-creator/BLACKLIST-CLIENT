package com.blacklistclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.blacklistclient.module.ClientSupport562;

public final class JsonValueSupport745 {
   public static Object N(com.blacklistclient.module.Setting<?> var0, JsonElement var1, boolean var2) {
      if (var1 != null && var1.isJsonPrimitive()) {
         JsonPrimitive var3 = var1.getAsJsonPrimitive();
         if (var0 instanceof com.blacklistclient.module.BooleanSetting) {
            if (!var3.isBoolean()) {
               throw new IllegalArgumentException("Expected boolean");
            } else {
               return var3.getAsBoolean();
            }
         } else if (var0 instanceof ClientSupport562 var8) {
            if (!var3.isString()) {
               throw new IllegalArgumentException("Expected text");
            } else {
               return var8.I(var3.getAsString());
            }
         } else if (var0 instanceof com.blacklistclient.module.ChoiceSetting var7) {
            if (var3.isString() && var7.acceptsValue(var3.getAsString())) {
               return var3.getAsString();
            } else {
               throw new IllegalArgumentException("Unsupported mode");
            }
         } else {
            if (var2 && !var3.isNumber()) {
               throw new IllegalArgumentException("Expected number");
            }

            double var4 = var3.getAsDouble();
            if (!Double.isFinite(var4)) {
               throw new IllegalArgumentException("Nonfinite setting");
            }

            if (var0 instanceof com.blacklistclient.module.NumericSetting var9) {
               if (!var2 || !(var4 < var9.A()) && !(var4 > var9.G())) {
                  return var4;
               } else {
                  throw new IllegalArgumentException("Setting outside range");
               }
            } else if (!var2 || var4 == Math.rint(var4) && !(var4 < -2.1474836E9F) && !(var4 > 2.147483647E9)) {
               int var6 = var3.getAsInt();
               if (!(var0 instanceof com.blacklistclient.module.ClientSupport589) || var6 >= -1 && var6 <= 348) {
                  return var6;
               } else {
                  throw new IllegalArgumentException("Invalid keybind");
               }
            } else {
               throw new IllegalArgumentException("Expected integer");
            }
         }
      } else {
         throw new IllegalArgumentException("Expected setting primitive");
      }
   }

   public static void E(com.blacklistclient.module.Setting var0, JsonElement var1) {
      var0.setValue(N(var0, var1, false));
   }
}
