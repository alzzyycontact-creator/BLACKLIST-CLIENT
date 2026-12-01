package com.blacklistclient.module;

import com.blacklistclient.ClientData346;
import com.blacklistclient.ClientSupport417;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport628;
import com.blacklistclient.RenderPipelineSupport686;
import com.blacklistclient.ClientSupport735;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_276;
import net.minecraft.class_5636;

public final class SkyShaderModule extends Module {
   private static SkyShaderModule f;
   private final ChoiceSetting M = this.addSetting(
      new ChoiceSetting(
         "Mode",
         "BlackList sky shader",
         "Core Caustic",
         "Water",
         "Caustic",
         "Nebula",
         "Aurora",
         "Starfall",
         "BlackHole",
         "Plasma",
         "Voronoi",
         "Core Caustic",
         "Core Nebula",
         "Sunset",
         "Thunderstorm",
         "Volcano",
         "Sandstorm",
         "Christmas"
      )
   );
   private final NumericSetting y = this.P("Speed", "Animation speed", 1.2, 0.1, 5.0, 0.1);
   private final NumericSetting C = this.P("Scale", "Pattern scale", 5.0, 1.0, 20.0, 0.5);
   private final NumericSetting h = this.P("Intensity", "Pattern intensity", 0.01, 0.001, 0.05, 0.001);
   private final NumericSetting Q = this.P("Alpha", "Sky opacity", 1.0, 0.3, 1.0, 0.05);
   private final BooleanSetting r = this.addSetting(new BooleanSetting("Theme Color", "Use the client accent", true));
   private final ClientSupport572 l = this.addSetting(new ClientSupport572("Custom Color", "Sky tint", -1));
   private final NumericSetting G = this.P("Lightning Rate", "How often lightning strikes", 1.0, 0.25, 3.0, 0.05);
   private final ClientSupport417 j = new ClientSupport417();
   private final HashMap<String, com.blacklistclient.SkyShaderUniformWriter> D = new HashMap<>();
   private final HashSet<String> H = new HashSet<>();
   private int v = -1;
   private Object I;
   private double k = Double.NaN;
   private String U;
   private boolean s;
   private boolean e;
   private String N;
   private String t;
   private int E;
   private float Y;
   private int p;

   public SkyShaderModule() {
      super("Sky Shader", "Show animated sky effects", Category.VISUALS, -1);
      f = this;
      this.l.O(() -> !this.r.getValue());
      this.C.O(() -> !this.H() && !this.M.G("BlackHole"));
      this.h.O(() -> !this.H());
      this.Q.O(() -> !this.H());
      this.G.O(() -> this.M.G("Thunderstorm") || this.M.G("Volcano"));
   }

   private NumericSetting P(String var1, String var2, double var3, double var5, double var7, double var9) {
      return this.addSetting(new NumericSetting(var1, var2, var3, var5, var7, var9));
   }

   public static SkyShaderModule y() {
      return f;
   }

   public ChoiceSetting i() {
      return this.M;
   }

   public List<Setting<?>> q() {
      return List.of(this.r, this.l, this.h, this.Q);
   }

   public List<Setting<?>> D() {
      return List.of(this.y, this.C, this.G);
   }

   private boolean H() {
      return this.M.G("Core Caustic")
         || this.M.G("Core Nebula")
         || this.M.G("Sunset")
         || this.M.G("Thunderstorm")
         || this.M.G("Volcano")
         || this.M.G("Sandstorm")
         || this.M.G("Christmas");
   }

   public int r() {
      return this.r.getValue() ? ClientData346.a : this.l.getValue();
   }

   public float B() {
      return this.y.getValue().floatValue();
   }

   public float z() {
      return this.C.getValue().floatValue();
   }

   public float c() {
      return this.h.getValue().floatValue();
   }

   public float S() {
      return this.G.getValue().floatValue();
   }

   public float g$asfloat() {
      return this.H() ? 1.0F : this.Q.getValue().floatValue();
   }

   public int u() {
      String var1 = this.M.getValue();
      int var2 = this.r();
      float var3 = this.c();
      if (!var1.equals(this.t) || var2 != this.E || var3 != this.Y) {
         this.t = var1;
         this.E = var2;
         this.Y = var3;
         this.p = ClientSupport735.V(var1, var2, var3);
      }

      return this.p;
   }

   public boolean g$asboolean() {
      if (!this.isEnabled()) {
         return false;
      }

      CustomSkyModule var1 = CustomSkyModule.M$asCustomSkyModule();
      return this.isRuntimeActive()
         && this.isInGame()
         && (var1 == null || !var1.isOperational())
         && CustomSkyModule.z(getMc().field_1687.method_8597().comp_5220())
         && getMc().field_1773.method_19418().method_19334() == class_5636.field_27888
         && (this.v != RenderPipelineSupport686.g || !this.H.contains(this.M.getValue()));
   }

   public void g$asvoid() {
      this.e = false;
   }

   public boolean O() {
      return !this.isEnabled() ? false : this.e && this.g$asboolean() && this.M.getValue().equals(this.N);
   }

   @Override
   public void onEnable() {
      this.w();
      ClientLog.G("SkyShader", "Enabled; mode={}; CustomSky takes precedence when enabled", this.M.getValue());
   }

   @Override
   public void onDisable() {
      this.w();
   }

   @Override
   public void onTick() {
      if (this.I != getMc().field_1687) {
         this.w();
         this.I = getMc().field_1687;
      }

      CustomSkyModule var1 = CustomSkyModule.M$asCustomSkyModule();
      int var2 = var1 != null && var1.isOperational() ? 1 : 0;
      boolean var4 = false;
      int var3 = var2;
      int var10000 = Integer.signum(var3);
      if (((var10000 | -var10000) >>> 31 ^ 1) == 0) {
         boolean var6 = false;
         byte var5 = (byte)((this.s) ? 1 : 0);
         var10000 = Integer.signum(var5);
         if ((var10000 | -var10000) >>> 31 == 0) {
            ClientLog.G("SkyShader", "CustomSky is enabled; BlackList sky is suspended without changing either preference");
         }
      }

      this.s = ((var2) != 0);
      boolean var8 = false;
      int var7 = var2;
      var10000 = Integer.signum(var7);
      if (((var10000 | -var10000) >>> 31 ^ 1) == 0) {
         this.I();
         this.k = Double.NaN;
      }
   }

   public boolean g(class_276 var1) {
      if (this.isEnabled()) {
         this.e = false;
         if (!this.g$asboolean()) {
            return false;
         }

         String var2 = this.M.getValue();

         try {
            if (this.v != RenderPipelineSupport686.g) {
               this.w();
               this.v = RenderPipelineSupport686.g;
               this.I = getMc().field_1687;
            }

            if (!var2.equals(this.U)) {
               this.k = Double.NaN;
               this.U = var2;
               ClientLog.G("SkyShader", "Rendering BlackList shader {}; full-screen coverage, vanilla celestial/dark-disc/cloud suppression after success", var2);
            }
            String var3 = switch (var2) {
               case "Core Caustic" -> "core_caustic";
               case "Core Nebula" -> "core_nebula";
               default -> var2.toLowerCase(Locale.ROOT);
            };
            com.blacklistclient.SkyShaderUniformWriter var13 = this.D.computeIfAbsent(var2, var2x -> new com.blacklistclient.SkyShaderUniformWriter(var3, this));
            double var14 = ClientSupport628.x();
            this.j.t = Double.isNaN(this.k) ? 0.0 : Math.clamp(var14 - this.k, 0.0, 0.1);
            this.k = var14;
            this.j.X = var1;
            var13.render(this.j);
            this.e = true;
            this.N = var2;
            return true;
         } catch (RuntimeException | IOException var11) {
            this.H.add(var2);
            this.I();
            ClientLog.u("SkyShader", var2 + " failed; vanilla sky until resource reload or disable/enable", var11);
            return false;
         } finally {
            this.j.X = null;
         }
      } else {
         return false;
      }
   }

   private void I() {
      for (com.blacklistclient.SkyShaderUniformWriter var2 : this.D.values()) {
         var2.close();
      }

      this.j.z.close();
   }

   public void w() {
      this.e = false;
      this.N = null;
      this.I();
      this.D.clear();
      this.H.clear();
      this.v = -1;
      this.I = null;
      this.U = null;
      this.k = Double.NaN;
      this.s = false;
   }
}
