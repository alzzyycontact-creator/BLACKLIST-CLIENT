package com.blacklistclient;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklistclient.module.AmbientParticlesModule;
import com.blacklistclient.module.CustomSkyModule;
import com.blacklistclient.module.HitFXModule;
import com.blacklistclient.module.JumpFXModule;
import com.blacklistclient.module.Module;
import com.blacklistclient.module.PlayerTrailModule;
import com.blacklistclient.module.SelfVisualsModule;
import com.blacklistclient.module.TargetAuraModule;
import com.blacklistclient.module.WorldColorModule;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

public final class JsonConfigurationSupport337 {
   private static final Gson R = new Gson();
   private boolean k;
   private boolean q;
   private String c = "";
   private JsonObject x;
   private int r = 3;

   public boolean C() {
      return this.k && this.q;
   }

   public void s(String var1, String var2) {
      if (this.k && this.c.equals(var1)) {
         this.c = JsonConfigurationSupport420.Y(var2);
      }
   }

   public JsonObject z() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("active", this.k);
      var1.addProperty("version", this.r);
      if (this.k && this.x != null) {
         var1.addProperty("profile", this.c);
         var1.add("previous", this.x.deepCopy());
      }

      return var1;
   }

   public static JsonConfigurationSupport337 w(JsonObject var0) {
      JsonConfigurationSupport337 var1 = new JsonConfigurationSupport337();

      try {
         if (!JsonConfigurationSupport420.o(var0.get("active"))) {
            return var1;
         }

         String var2 = JsonConfigurationSupport420.Y(JsonConfigurationSupport420.f(var0, "profile", 128));
         JsonObject var3 = var0.getAsJsonObject("previous");
         if (var0.has("version")) {
            JsonConfigurationSupport420.X(var0.get("version"), 1.0, 3.0, true);
         }

         int var4 = var0.has("version") ? var0.get("version").getAsInt() : 1;
         if (var3 == null || var3.size() != (var4 == 1 ? 6 : 8)) {
            throw new IllegalArgumentException("Incomplete restore journal");
         }

         var1.r = var4;
         var1.k = true;
         var1.c = var2;
         var1.x = var3.deepCopy();
      } catch (RuntimeException var5) {
         ClientLog.L("BlackList Preset", "Invalid local restore journal ignored; profile values retained: {}", var5.toString());
      }

      return var1;
   }

   private static <T extends Module> T y(List<Module> var0, Class<T> var1) {
      return var0.stream()
         .filter(var1::isInstance)
         .map(var1::cast)
         .findFirst()
         .orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + var1.getSimpleName()));
   }

   private static JsonConfigurationSupport337.g P(List<Module> var0, Class<? extends Module> var1, Object... var2) {
      Module var3 = y(var0, var1);
      LinkedHashMap var4 = new LinkedHashMap();

      for (byte var5 = 0; var5 < var2.length; var5 += 2) {
         String var6 = (String)var2[var5];
         com.blacklistclient.module.Setting var7 = var3.getSettings()
            .stream()
            .filter(var1x -> var1x.R().equals(var6))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Missing preset field: " + var3.getName() + "/" + var6));
         Object var8 = JsonValueSupport745.N(var7, R.toJsonTree(var2[var5 + 1]), true);
         var4.put(var7, var8);
      }

      return new JsonConfigurationSupport337.g(var3, var4);
   }

   private static List<JsonConfigurationSupport337.g> K(List<Module> var0) {
      return List.of(
         P(
            var0,
            CustomSkyModule.class,
            "Sky Style",
            "Nebula",
            "Nebula Brightness",
            0.75,
            "Nebula Saturation",
            0.85,
            "Nebula Intensity",
            0.65,
            "Nebula Motion",
            "Flow",
            "Nebula Animation Speed",
            1.0,
            "Nebula Flow Strength",
            0.35,
            "Nebula Scale",
            1.0,
            "Nebula Color",
            -1,
            "Nebula Rotation Speed",
            0.02,
            "Match Fog",
            true,
            "Clouds",
            false
         ),
         P(
            var0,
            SelfVisualsModule.class,
            "Style",
            "Outline",
            "Model Opacity",
            0.85,
            "Outline",
            true,
            "Outline Color",
            -988929,
            "Outline Thickness",
            1.5,
            "Outline Opacity",
            0.8,
            "Outline Bloom",
            true,
            "Model Bloom",
            false,
            "Third Person",
            true
         ),
         P(
            var0,
            PlayerTrailModule.class,
            "Style",
            "Glow",
            "Player",
            true,
            "Width",
            0.09,
            "Lifetime",
            0.8,
            "Bloom",
            true,
            "Smoothing",
            true,
            "Color",
            -2043905,
            "Gradient",
            -7909428,
            "Trail Particles",
            true
         ),
         P(
            var0,
            TargetAuraModule.class,
            "Style",
            "Halo",
            "Speed",
            0.45,
            "Width",
            0.035,
            "Particles Per Second",
            12.0,
            "Bloom",
            true,
            "Theme Colors",
            false,
            "Color",
            -1780481,
            "Gradient",
            -7054365
         ),
         P(
            var0,
            HitFXModule.class,
            "Preset",
            "Energy",
            "Particles",
            true,
            "Hit Rings",
            true,
            "Amount",
            14.0,
            "Size",
            0.07,
            "Lifetime",
            0.6,
            "Bloom",
            true,
            "Color",
            -2571009,
            "Gradient",
            -7977523,
            "Ring Size",
            0.7,
            "Ring Fade",
            0.55
         ),
         P(
            var0,
            JumpFXModule.class,
            "Mode",
            "Terrain",
            "Color Theme",
            "Custom",
            "Color",
            -3758859,
            "Maximum Radius",
            3.0,
            "Pulse Duration",
            0.9,
            "Opacity",
            0.7,
            "Glow Intensity",
            0.55
         ),
         P(
            var0,
            WorldColorModule.class,
            "Ambient Color",
            -5342721,
            "Ambient Strength",
            0.65,
            "Tint",
            -1517057,
            "Shadow Tint",
            -3363084,
            "Highlight Tint",
            -923393,
            "Saturation",
            0.85,
            "Contrast",
            1.0,
            "Exposure",
            0.05,
            "Gamma",
            1.0,
            "Vignette",
            0.08
         ),
         P(
            var0,
            AmbientParticlesModule.class,
            "Style",
            "Both",
            "Radius",
            12.0,
            "Height",
            10.0,
            "Density",
            160.0,
            "Lifetime",
            5.0,
            "Speed",
            1.5,
            "Size",
            0.05,
            "Comet Count",
            12.0,
            "Vertical Travel",
            3.0,
            "Sideways Travel",
            2.5,
            "Motion Period",
            5.0,
            "Maximum Particles",
            1536.0,
            "Trail Length",
            0.8,
            "Trail Width",
            0.025,
            "Color",
            -1517057,
            "Tail Color",
            -6794006,
            "Opacity",
            0.7,
            "Bloom",
            true
         )
      );
   }

   private static JsonObject N(List<JsonConfigurationSupport337.g> var0) {
      JsonObject var1 = new JsonObject();

      for (JsonConfigurationSupport337.g var3 : var0) {
         JsonObject var4 = new JsonObject();
         var4.addProperty("enabled", var3.module.isEnabled());
         JsonObject var5 = new JsonObject();
         var3.values.keySet().forEach(var1x -> var5.add(var1x.R(), R.toJsonTree(var1x.getValue())));
         var4.add("settings", var5);
         var1.add(var3.module.getName(), var4);
      }

      return var1;
   }

   private static List<JsonConfigurationSupport337.g> X(List<JsonConfigurationSupport337.g> var0, JsonObject var1) {
      if (var1 != null && var1.size() == var0.size()) {
         ArrayList<com.blacklistclient.JsonConfigurationSupport337.g> var2 = new ArrayList<>();

         for (JsonConfigurationSupport337.g var4 : var0) {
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

            var2.add(new JsonConfigurationSupport337.g(var4.module, var7));
         }

         return var2;
      } else {
         throw new IllegalArgumentException("Invalid restore journal");
      }
   }

   private static void E(List<JsonConfigurationSupport337.g> var0, JsonObject var1) {
      for (JsonConfigurationSupport337.g var3 : var0) {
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

   private static void s(BooleanSupplier var0, RuntimeException var1) {
      try {
         if (!var0.getAsBoolean()) {
            ClientLog.L("BlackList Preset", "Recovery preference save failed; in-memory state retained for retry");
         }
      } catch (RuntimeException var3) {
         var1.addSuppressed(var3);
      }
   }

   public boolean X(boolean var1, List<Module> var2, String var3, BooleanSupplier var4) {
      if (var1 == this.C()) {
         return true;
      }

      try {
         List<com.blacklistclient.JsonConfigurationSupport337.g> var5 = K(var2);
         if (var1) {
            this.r = 3;
            this.x = N(var5);
            this.c = JsonConfigurationSupport420.Y(var3);
            this.k = true;

            try {
               if (!var4.getAsBoolean()) {
                  this.k = false;
                  this.x = null;
                  this.c = "";
                  return false;
               }
            } catch (RuntimeException var13) {
               this.k = false;
               this.x = null;
               this.c = "";
               throw var13;
            }

            this.q = true;

            try {
               E(var5, null);
            } catch (RuntimeException var12) {
               try {
                  E(X(var5, this.x), this.x);
                  this.k = this.q = false;
               } catch (RuntimeException var10) {
                  var12.addSuppressed(var10);
               }

               s(var4, var12);
               throw var12;
            }
         } else {
            List<com.blacklistclient.JsonConfigurationSupport337.g> var6 = X(var5, this.x);
            this.k = false;

            try {
               if (!var4.getAsBoolean()) {
                  this.k = true;
                  return false;
               }
            } catch (RuntimeException var14) {
               this.k = true;
               throw var14;
            }

            try {
               E(var6, this.x);
               this.q = false;
               this.x = null;
               this.c = "";
            } catch (RuntimeException var11) {
               this.k = true;

               try {
                  E(var5, null);
               } catch (RuntimeException var9) {
                  var11.addSuppressed(var9);
               }

               s(var4, var11);
               throw var11;
            }
         }

         ClientLog.G("BlackList Preset", var1 ? "Enabled eight cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored");
         return true;
      } catch (RuntimeException var15) {
         ClientLog.u("BlackList Preset", "Could not change cosmetic preset; restore journal retained where needed", var15);
         return false;
      }
   }

   public boolean q(List<Module> var1, String var2, BooleanSupplier var3) {
      if (this.k && !this.q) {
         try {
            if (!this.c.equals(var2)) {
               throw new IllegalArgumentException("Active profile changed outside the client");
            }

            List<com.blacklistclient.JsonConfigurationSupport337.g> var4 = K(var1);
            if (this.r < 3 && !this.a(var4, var3)) {
               return false;
            }

            List<com.blacklistclient.JsonConfigurationSupport337.g> var5 = X(var4, this.x);

            try {
               E(var4, null);
               this.q = true;
            } catch (RuntimeException var9) {
               try {
                  E(var5, this.x);
               } catch (RuntimeException var8) {
                  var9.addSuppressed(var8);
                  this.q = true;
                  ClientLog.u("BlackList Preset", "Preset recovery failed; local restore journal retained for Off retry", var9);
                  return false;
               }

               throw var9;
            }

            ClientLog.G("BlackList Preset", "Resumed local cosmetic preset for {}", this.c);
            return true;
         } catch (RuntimeException var10) {
            this.k = this.q = false;
            this.x = null;
            this.c = "";
            s(var3, var10);
            ClientLog.u("BlackList Preset", "Could not resume preset; loaded profile retained", var10);
            return false;
         }
      } else {
         return true;
      }
   }

   private boolean a(List<JsonConfigurationSupport337.g> var1, BooleanSupplier var2) {
      JsonObject var3 = N(var1);
      Set<java.lang.String> var4 = Set.of("Sky Style", "Nebula Brightness", "Nebula Saturation", "Nebula Intensity");
      Set<java.lang.String> var5 = Set.of("Vertical Travel", "Sideways Travel", "Motion Period", "Maximum Particles");
      int var6 = 0;

      for (JsonConfigurationSupport337.g var8 : var1) {
         if (this.r != 1 || !(var8.module instanceof WorldColorModule) && !(var8.module instanceof AmbientParticlesModule)) {
            JsonObject var9 = this.x.getAsJsonObject(var8.module.getName());
            JsonConfigurationSupport420.o(var9.get("enabled"));
            JsonObject var10 = var9.getAsJsonObject("settings");
            var var11 = this.r == 1 && var8.module instanceof CustomSkyModule
               ? var4
               : var8.values
                  .keySet()
                  .stream()
                  .map(com.blacklistclient.module.Setting::R)
                  .filter(var2x -> !(var8.module instanceof AmbientParticlesModule) || !var5.contains(var2x))
                  .collect(Collectors.toSet());
            if (!var10.keySet().equals(var11)) {
               throw new IllegalArgumentException("Invalid legacy restore fields");
            }

            JsonObject var12 = var3.getAsJsonObject(var8.module.getName());
            var12.add("enabled", var9.get("enabled").deepCopy());

            for (com.blacklistclient.module.Setting var14 : var8.values.keySet()) {
               if (var10.has(var14.R())) {
                  JsonValueSupport745.N(var14, var10.get(var14.R()), true);
                  var12.getAsJsonObject("settings").add(var14.R(), var10.get(var14.R()).deepCopy());
               }
            }

            var6++;
         }
      }

      if (var6 != this.x.size()) {
         throw new IllegalArgumentException("Invalid legacy restore modules");
      }

      JsonObject var16 = this.x;
      int var17 = this.r;
      this.x = var3;
      this.r = 3;

      try {
         if (var2.getAsBoolean()) {
            return true;
         }
      } catch (RuntimeException var15) {
         ClientLog.L("BlackList Preset", "Preset journal upgrade save failed; loaded profile retained: {}", var15.toString());
      }

      this.x = var16;
      this.r = var17;
      return false;
   }

   public void s(List<Module> var1, BooleanSupplier var2) {
      if (this.C() && !this.X(false, var1, this.c, var2)) {
         throw new IllegalStateException("BlackList Preset restore/save failed; configuration load cancelled");
      }
   }

   public void E(Module var1, JsonObject var2) {
      if (this.C() && this.x != null && this.x.has(var1.getName())) {
         JsonObject var3 = this.x.getAsJsonObject(var1.getName());
         var2.add("enabled", var3.get("enabled").deepCopy());
         JsonObject var4 = var2.getAsJsonObject("settings");
         var3.getAsJsonObject("settings").entrySet().forEach(var1x -> var4.add((String)var1x.getKey(), ((JsonElement)var1x.getValue()).deepCopy()));
      }
   }

   private record g(Module module, Map<com.blacklistclient.module.Setting<?>, Object> values) {
   }
}
