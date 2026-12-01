package com.blacklistclient;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklistclient.module.ChinaHatModule;
import com.blacklistclient.module.CustomSkyModule;
import com.blacklistclient.module.HitFXModule;
import com.blacklistclient.module.JumpFXModule;
import com.blacklistclient.module.Module;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class JsonConfigurationSupport358 {
   private static final Gson w = new Gson();
   private boolean u;
   private boolean V;
   private String G = "";
   private JsonObject f;

   public boolean B() {
      return this.u && this.V;
   }

   public void e(String var1, String var2) {
      if (this.u && this.G.equals(var1)) {
         this.G = JsonConfigurationSupport420.Y(var2);
      }
   }

   public JsonObject z() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("active", this.u);
      if (this.u && this.f != null) {
         var1.addProperty("profile", this.G);
         var1.add("previous", this.f.deepCopy());
      }

      return var1;
   }

   public static JsonConfigurationSupport358 f(JsonObject var0) {
      JsonConfigurationSupport358 var1 = new JsonConfigurationSupport358();

      try {
         if (!JsonConfigurationSupport420.o(var0.get("active"))) {
            return var1;
         }

         String var2 = JsonConfigurationSupport420.Y(JsonConfigurationSupport420.f(var0, "profile", 128));
         JsonObject var3 = var0.getAsJsonObject("previous");
         if (var3 == null || var3.size() != 4) {
            throw new IllegalArgumentException("Incomplete restore journal");
         }

         if (var3.get("China Hat") instanceof JsonObject var4 && var4.get("settings") instanceof JsonObject var5) {
            ChinaHatModule.w(var5);
         }

         var1.u = true;
         var1.G = var2;
         var1.f = var3.deepCopy();
      } catch (RuntimeException var7) {
         ClientLog.L("Israel mode", "Invalid local restore journal ignored; profile values retained: {}", var7.toString());
      }

      return var1;
   }

   private static <T extends Module> T M(List<Module> var0, Class<T> var1) {
      return var0.stream()
         .filter(var1::isInstance)
         .map(var1::cast)
         .findFirst()
         .orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + var1.getSimpleName()));
   }

   private static List<JsonConfigurationSupport358.k> u(List<Module> var0) {
      CustomSkyModule var1 = M(var0, CustomSkyModule.class);
      ChinaHatModule var2 = M(var0, ChinaHatModule.class);
      JumpFXModule var3 = M(var0, JumpFXModule.class);
      HitFXModule var4 = M(var0, HitFXModule.class);
      LinkedHashMap<com.blacklistclient.module.Setting<?>, Object> var5 = new LinkedHashMap<>();

      for (com.blacklistclient.module.Setting var7 : var2.L()) {
         var5.put(var7, var7.R().equals("Kippah"));
      }

      var5.put(var2.B$aslb(), true);
      return List.of(
         new JsonConfigurationSupport358.k(var1, Map.of(var1.r(), "Israel Flag")),
         new JsonConfigurationSupport358.k(var2, var5),
         new JsonConfigurationSupport358.k(var3, Map.of(var3.K(), "BlackList")),
         new JsonConfigurationSupport358.k(var4, Map.of(var4.h(), "Cash", var4.particleSetting(), true))
      );
   }

   private static JsonObject C(List<JsonConfigurationSupport358.k> var0) {
      JsonObject var1 = new JsonObject();

      for (JsonConfigurationSupport358.k var3 : var0) {
         JsonObject var4 = new JsonObject();
         var4.addProperty("enabled", var3.module.isEnabled());
         JsonObject var5 = new JsonObject();
         var3.values.keySet().forEach(var1x -> var5.add(var1x.R(), w.toJsonTree(var1x.getValue())));
         var4.add("settings", var5);
         var1.add(var3.module.getName(), var4);
      }

      return var1;
   }

   private static List<JsonConfigurationSupport358.k> p(List<JsonConfigurationSupport358.k> var0, JsonObject var1) {
      if (var1 != null && var1.size() == var0.size()) {
         ArrayList<com.blacklistclient.JsonConfigurationSupport358.k> var2 = new ArrayList<>();

         for (JsonConfigurationSupport358.k var4 : var0) {
            JsonObject var5 = var1.getAsJsonObject(var4.module.getName());
            JsonConfigurationSupport420.o(var5.get("enabled"));
            JsonObject var6 = var5.getAsJsonObject("settings");
            if (var6.size() != var4.values.size()) {
               throw new IllegalArgumentException("Unexpected restore settings");
            }

            LinkedHashMap var7 = new LinkedHashMap();

            for (com.blacklistclient.module.Setting var9 : var4.values.keySet()) {
               var7.put(var9, JsonValueSupport745.N(var9, var6.get(var9.R()), true));
            }

            var2.add(new JsonConfigurationSupport358.k(var4.module, var7));
         }

         return var2;
      } else {
         throw new IllegalArgumentException("Invalid restore journal");
      }
   }

   private static void T(List<JsonConfigurationSupport358.k> var0, JsonObject var1) {
      for (JsonConfigurationSupport358.k var3 : var0) {
         var3.values.forEach((var0x, var1x) -> {
            if (!Objects.equals(var0x.getValue(), var1x)) {
               ((com.blacklistclient.module.Setting<? super Object>)var0x).setValue(var1x);
            }
         });
         int var4 = var1 != null && !JsonConfigurationSupport420.o(var1.getAsJsonObject(var3.module.getName()).get("enabled")) ? 0 : 1;
         var3.module.setEnabled(((var4) != 0));
         if (((var3.module.isEnabled()) ? 1 : 0) != var4) {
            throw new IllegalStateException("Cosmetic activation failed: " + var3.module.getName());
         }
      }
   }

   public boolean m(boolean var1, List<Module> var2, String var3, BooleanSupplier var4) {
      if (var1 == this.B()) {
         return true;
      }

      try {
         List<com.blacklistclient.JsonConfigurationSupport358.k> var5 = u(var2);
         if (var1) {
            this.f = C(var5);
            this.G = JsonConfigurationSupport420.Y(var3);
            this.u = true;
            if (!var4.getAsBoolean()) {
               this.u = false;
               this.f = null;
               return false;
            }

            this.V = true;

            try {
               T(var5, null);
            } catch (RuntimeException var12) {
               try {
                  T(p(var5, this.f), this.f);
                  this.u = this.V = false;
               } catch (RuntimeException var10) {
                  var12.addSuppressed(var10);
               }

               var4.getAsBoolean();
               throw var12;
            }
         } else {
            List<com.blacklistclient.JsonConfigurationSupport358.k> var6 = p(var5, this.f);
            this.u = false;
            if (!var4.getAsBoolean()) {
               this.u = true;
               return false;
            }

            try {
               T(var6, this.f);
               this.V = false;
               this.f = null;
               this.G = "";
            } catch (RuntimeException var11) {
               this.u = true;

               try {
                  T(var5, null);
               } catch (RuntimeException var9) {
                  var11.addSuppressed(var9);
               }

               var4.getAsBoolean();
               throw var11;
            }
         }

         ClientLog.G("Israel mode", var1 ? "Enabled four cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored");
         return true;
      } catch (RuntimeException var13) {
         ClientLog.u("Israel mode", "Could not change cosmetic preset; restore journal retained where needed", var13);
         return false;
      }
   }

   public boolean N(List<Module> var1, String var2, BooleanSupplier var3) {
      if (this.u && !this.V) {
         try {
            if (!this.G.equals(var2)) {
               throw new IllegalArgumentException("Active profile changed outside the client");
            }

            List<com.blacklistclient.JsonConfigurationSupport358.k> var4 = u(var1);
            List<com.blacklistclient.JsonConfigurationSupport358.k> var5 = p(var4, this.f);

            try {
               T(var4, null);
               this.V = true;
            } catch (RuntimeException var9) {
               try {
                  T(var5, this.f);
               } catch (RuntimeException var8) {
                  var9.addSuppressed(var8);
                  this.V = true;
                  ClientLog.u("Israel mode", "Preset recovery failed; local restore journal retained for Off retry", var9);
                  return false;
               }

               throw var9;
            }

            ClientLog.G("Israel mode", "Resumed local cosmetic preset for {}", this.G);
            return true;
         } catch (RuntimeException var10) {
            this.u = this.V = false;
            this.f = null;
            this.G = "";
            var3.getAsBoolean();
            ClientLog.u("Israel mode", "Could not resume preset; loaded profile retained", var10);
            return false;
         }
      } else {
         return true;
      }
   }

   public void n(List<Module> var1, BooleanSupplier var2) {
      if (this.B() && !this.m(false, var1, this.G, var2)) {
         throw new IllegalStateException("Israel mode restore/save failed; configuration load cancelled");
      }
   }

   public void C(Module var1, JsonObject var2) {
      if (this.B() && this.f != null && this.f.has(var1.getName())) {
         JsonObject var3 = this.f.getAsJsonObject(var1.getName());
         var2.add("enabled", var3.get("enabled").deepCopy());
         JsonObject var4 = var2.getAsJsonObject("settings");
         var3.getAsJsonObject("settings").entrySet().forEach(var1x -> var4.add((String)var1x.getKey(), ((JsonElement)var1x.getValue()).deepCopy()));
      }
   }

   private record k(Module module, Map<com.blacklistclient.module.Setting<?>, Object> values) {
   }
}
