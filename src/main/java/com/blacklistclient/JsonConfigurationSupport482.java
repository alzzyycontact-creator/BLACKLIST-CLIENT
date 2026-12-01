package com.blacklistclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklistclient.module.AimAssistModule;
import com.blacklistclient.module.AnimationsModule;
import com.blacklistclient.module.AutoClickerModule;
import com.blacklistclient.module.AutoSellModule;
import com.blacklistclient.module.ChinaHatModule;
import com.blacklistclient.module.CustomCrosshairModule;
import com.blacklistclient.module.FakePayModule;
import com.blacklistclient.module.JesusModule;
import com.blacklistclient.module.Module;
import com.blacklistclient.module.PlayerModelModule;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public record JsonConfigurationSupport482(boolean enabled, int keybind, Map<com.blacklistclient.module.Setting<?>, Object> settings, JsonObject archive) {
   public static JsonConfigurationSupport482 decode(Module var0, JsonObject var1) {
      if (var0 instanceof AimAssistModule) {
         var1 = JsonConfigurationSupport507.t(var1);
      }

      if (var0 instanceof PlayerModelModule) {
         var1 = JsonConfigurationSupport507.S(var1);
      }

      if (var0 instanceof JesusModule) {
         var1 = JsonConfigurationSupport507.G(var1);
      }

      JsonConfigurationSupport507.T$asvoid(var1);
      boolean var2 = var1.has("enabled") ? JsonConfigurationSupport420.o(var1.get("enabled")) : var0.isEnabled();
      int var3 = var0.getKeyBind();
      if (var1.has("keybind")) {
         JsonElement var4 = var1.get("keybind");
         if (!var4.isJsonPrimitive()) {
            throw new IllegalArgumentException("Invalid module keybind");
         }

         double var5 = var4.getAsDouble();
         if (!Double.isFinite(var5) || var5 != Math.rint(var5) || var5 < -1.0 || var5 > 348.0) {
            throw new IllegalArgumentException("Invalid module keybind");
         }

         var3 = (int)var5;
      }

      JsonObject var11 = var1.has("settings") ? var1.getAsJsonObject("settings").deepCopy() : new JsonObject();
      if (var0 instanceof AutoClickerModule) {
         AutoClickerModule.p(var11);
      }

      if (var0 instanceof FakePayModule) {
         FakePayModule.H(var11);
      }

      if (var0 instanceof CustomCrosshairModule) {
         CustomCrosshairModule.H(var11);
      }

      if (var0 instanceof AnimationsModule) {
         AnimationsModule.o(var11);
      }

      if (var0 instanceof ChinaHatModule) {
         ChinaHatModule.w(var11);
      }

      if (var0 instanceof AutoSellModule) {
         JsonConfigurationSupport452.S(var11);
      }

      LinkedHashMap var12 = new LinkedHashMap();

      for (var var7 : var11.entrySet()) {
         com.blacklistclient.module.Setting var8 = var0.getSettings().stream().filter(var1x -> var1x.R().equals(var7.getKey())).findFirst().orElse(null);
         if (var8 == null) {
            ClientLog.G("Config", "Unknown setting {}.{} ignored; its value is kept for future saves", var0.getName(), var7.getKey());
         } else {
            try {
               var12.put(var8, JsonValueSupport745.N(var8, (JsonElement)var7.getValue(), true));
            } catch (RuntimeException var10) {
               ClientLog.L("Config", "Invalid {}.{}; keeping prior/default value: {}", var0.getName(), var8.R(), var10.toString());
            }
         }
      }

      JsonObject var13 = var1.has("legacySettings") ? var1.getAsJsonObject("legacySettings").deepCopy() : null;
      return new JsonConfigurationSupport482(var2, var3, Collections.unmodifiableMap(var12), var13);
   }

   public void apply(Module var1) {
      boolean var2 = var1.isEnabled();
      int var3 = var1.getKeyBind();
      LinkedHashMap<com.blacklistclient.module.Setting<?>, Object> var4 = new LinkedHashMap<>();

      for (com.blacklistclient.module.Setting var6 : var1.getSettings()) {
         var4.put(var6, var6.getValue());
      }

      try {
         if (var2) {
            var1.disable();
         }

         var1.setKeyBind(this.keybind);
         this.settings.forEach((var0, var1x) -> ((com.blacklistclient.module.Setting)var0).setValue(var1x));
         var1.setEnabled(this.enabled);
      } catch (RuntimeException var10) {
         RuntimeException var11 = var10;
         var1.setKeyBind(var3);

         for (var var7 : var4.entrySet()) {
            try {
               ((com.blacklistclient.module.Setting)var7.getKey()).setValue(var7.getValue());
            } catch (RuntimeException var9) {
               var11.addSuppressed(var9);
            }
         }

         var1.setEnabled(var2);
         throw var11;
      }
   }
}
