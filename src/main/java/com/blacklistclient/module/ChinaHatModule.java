package com.blacklistclient.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklistclient.RenderPipelineSupport260;
import com.blacklistclient.RenderSystemSupport304;
import com.blacklistclient.AwtGeometrySupport329;
import com.blacklistclient.ClientData346;
import com.blacklistclient.WorldEffectRenderer;
import com.blacklistclient.RenderPipelineSupport392;
import com.blacklistclient.RenderPipelineSupport415;
import com.blacklistclient.ClientState607;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport628;
import com.blacklistclient.VertexDrawingSupport688;
import com.blacklistclient.ParticleSpawnParameters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_10017;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_638;
import net.minecraft.class_742;
import org.joml.Matrix4f;

public final class ChinaHatModule extends Module {
   private static ChinaHatModule h;
   private final BooleanSetting P = this.addSetting(new BooleanSetting("Cone", "Wear the cone hat", true));
   private final BooleanSetting g = this.addSetting(new BooleanSetting("Kippah", "Wear the kippah", false));
   private final BooleanSetting D = this.addSetting(new BooleanSetting("Crown", "Wear the crown", false));
   private final BooleanSetting J = this.addSetting(new BooleanSetting("Halo", "Wear the halo", false));
   private final BooleanSetting b = this.addSetting(new BooleanSetting("Horns", "Wear the fiery horns", false));
   private final BooleanSetting m = this.addSetting(new BooleanSetting("Dominus", "Wear the Dominus hood", false));
   private final ClientSupport572 n = this.addSetting(new ClientSupport572("Kippah Color", "Skullcap fabric color", -15258800));
   private final ClientSupport572 U = this.addSetting(new ClientSupport572("BlackList Color", "BL emblem embroidery", -7517));
   private final NumericSetting s = this.addSetting(S("Kippah Size", "Skullcap radius in blocks", 0.22, 0.15, 0.3, 0.01));
   private final NumericSetting z = this.addSetting(S("Kippah Height", "Rounded dome height in blocks", 0.08, 0.03, 0.14, 0.01));
   private final NumericSetting v = this.addSetting(new NumericSetting("Kippah Offset", "Clearance above the head in blocks", 0.005, 0.0, 0.1, 0.005) {
      @Override
      public String getValueAsString() {
         return String.format(Locale.ROOT, "%.3f", this.getValue());
      }
   });
   private final NumericSetting i = this.addSetting(S("Kippah Opacity", "Kippah fabric transparency", 1.0, 0.1, 1.0, 0.05));
   private final NumericSetting H = this.addSetting(S("Accessory Size", "Crown, halo, horns or Dominus scale", 1.0, 0.6, 1.4, 0.05));
   private final NumericSetting E = this.addSetting(S("Accessory Opacity", "Crown or halo transparency", 1.0, 0.1, 1.0, 0.05));
   private final BooleanSetting e = this.addSetting(new BooleanSetting("Self", "Show your hat in third person", true));
   private final BooleanSetting r = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; never advertises their hats", false));
   private final BooleanSetting N = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme gradient", true));
   private final ClientSupport572 T = this.addSetting(new ClientSupport572("Top Color", "Cone tip color", -3429889));
   private final ClientSupport572 O = this.addSetting(new ClientSupport572("Rim Color", "Brim color", -8890948));
   private final NumericSetting B = this.addSetting(new NumericSetting("Radius", "Brim radius in blocks", 0.6, 0.25, 1.0, 0.05));
   private final NumericSetting t = this.addSetting(new NumericSetting("Height", "Cone height in blocks", 0.3, 0.1, 0.7, 0.05));
   private final NumericSetting W = this.addSetting(new NumericSetting("Offset", "Height above the head", 0.04, 0.0, 0.5, 0.01));
   private final NumericSetting o = this.addSetting(new NumericSetting("Opacity", "Cone transparency", 0.65, 0.1, 1.0, 0.05));
   private final BooleanSetting y = this.addSetting(new BooleanSetting("Outline", "Fine outline on the cone brim and kippah hem", true));
   private final ClientSupport572 M = this.addSetting(new ClientSupport572("Horn Color", "Horn and thorn color", -61184));
   private final BooleanSetting C = this.addSetting(new BooleanSetting("Horn Theme", "Horns use the theme's second color", false));
   private final ClientSupport572 A = this.addSetting(new ClientSupport572("Fire Color", "Outer flames and the horn tips", -42752));
   private final ClientSupport572 p = this.addSetting(new ClientSupport572("Fire Core Color", "Bright inner flames and the hottest tip points", -2304));
   private final BooleanSetting L = this.addSetting(new BooleanSetting("Fire Theme", "Fire uses the theme accent", false));
   private final NumericSetting I = this.addSetting(S("Fire Size", "Width and height of the fire between the horns", 1.0, 0.5, 2.0, 0.05));
   private final NumericSetting Q = this.addSetting(S("Fire Heat", "How fast and high the flames rise", 1.0, 0.5, 2.0, 0.05));
   private final ClientSupport572 u = this.addSetting(new ClientSupport572("Dominus Color", "Tints the hood and wings; white keeps the original shading", -1));
   private final List<ChinaHatModule.Type_v> S = new ArrayList<>();
   private List<ChinaHatModule.Type_w> R = List.of();
   private class_638 q;
   private final Map<Integer, RenderPipelineSupport392> w = new HashMap<>();
   private final Set<Integer> Z = new HashSet<>();
   private long K;
   private long Y = -1L;

   public ChinaHatModule() {
      super("China Hat", "Wear any mix of cone, kippah, crown, halo, fiery horns and Dominus", Category.VISUALS, -1);
      h = this;

      for (Setting var4 : new Setting[]{this.n, this.U, this.s, this.z, this.v, this.i}) {
         var4.O(this.g::getValue);
      }

      for (Setting var14 : new Setting[]{this.N, this.B, this.t, this.W}) {
         var14.O(this.P::getValue);
      }

      this.N.M("Cone Theme");
      this.B.M("Cone Radius");
      this.t.M("Cone Height");
      this.W.M("Cone Offset");
      this.H.O(() -> this.D.getValue() || this.J.getValue() || this.b.getValue() || this.m.getValue());
      this.u.O(this.m::getValue);
      this.E.O(() -> this.D.getValue() || this.J.getValue());
      this.o.O(this.P::getValue);
      this.y.O(() -> this.P.getValue() || this.g.getValue());

      for (Setting var15 : new Setting[]{this.C, this.L, this.I, this.Q}) {
         var15.O(this.b::getValue);
      }

      this.M.O(() -> this.b.getValue() && !this.C.getValue());

      for (Setting var16 : new Setting[]{this.A, this.p}) {
         var16.O(() -> this.b.getValue() && !this.L.getValue());
      }

      this.T.O(() -> this.P.getValue() && !this.N.getValue());
      this.O.O(() -> this.P.getValue() && !this.N.getValue());
   }

   @Override
   public String getDisplayName() {
      return "Hats";
   }

   @Override
   public List<String> getSearchAliases() {
      return List.of("China Hat");
   }

   public static void w(JsonObject var0) {
      JsonElement var1 = var0.remove("Mode");
      if (var1 != null && var1.isJsonPrimitive() && var1.getAsJsonPrimitive().isString()) {
         List<java.lang.String> var2 = List.of("Cone", "Kippah", "Crown", "Halo", "Horns", "Dominus");
         String var3 = var1.getAsString();
         if (var2.contains(var3) && !var2.stream().anyMatch(var0::has)) {
            for (String var5 : var2) {
               var0.addProperty(var5, var5.equals(var3));
            }
         }
      }
   }

   private static NumericSetting S(String var0, String var1, double var2, double var4, double var6, double var8) {
      return new NumericSetting(var0, var1, var2, var4, var6, var8) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
         }
      };
   }

   private List<ClientState607.r> X() {
      if (this.D.getValue()) {
         return this.J.getValue() ? List.of(ClientState607.r.g, ClientState607.r.s) : List.of(ClientState607.r.g);
      } else {
         return this.J.getValue() ? List.of(ClientState607.r.s) : List.of();
      }
   }

   private ChinaHatModule.Type_y B$asChinaHatModule_y() {
      int var1 = this.L.getValue() ? ClientData346.a : this.A.getValue();
      return new ChinaHatModule.Type_y(
         this.C.getValue() ? ClientData346.f : this.M.getValue(), var1, this.L.getValue() ? RenderPipelineSupport260.G(ClientData346.a) : this.p.getValue(), this.I.getValue(), this.Q.getValue()
      );
   }

   public List<Setting<?>> L() {
      return List.of(this.P, this.g, this.D, this.J, this.b, this.m);
   }

   public Setting<?> B$aslb() {
      return this.e;
   }

   public static ChinaHatModule h() {
      return h;
   }

   @Override
   public void onEnable() {
      ClientLog.G(
         "ChinaHat",
         "Cosmetic enabled; hats={}, cached geometry, depth tested; Kippah, Crown, Halo, Horns and Dominus follow vanilla head pose",
         this.L().stream().filter(var0 -> Boolean.TRUE.equals(var0.getValue())).map(Setting::R).toList()
      );
   }

   private JsonObject c() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("version", 1);
      var1.addProperty("enabled", this.isOperational());
      var1.addProperty("top", this.N.getValue() ? ClientData346.a : this.T.getValue());
      var1.addProperty("rim", this.N.getValue() ? ClientData346.f : this.O.getValue());
      var1.addProperty("radius", this.B.getValue());
      var1.addProperty("height", this.t.getValue());
      var1.addProperty("offset", this.W.getValue());
      var1.addProperty("opacity", this.o.getValue());
      var1.addProperty("outline", this.y.getValue());
      return var1;
   }

   public List<ChinaHatModule.a> Y() {
      if (this.isOperational() && this.e.getValue()) {
         ArrayList<com.blacklistclient.module.ChinaHatModule.a> var1 = new ArrayList<>(6);
         if (this.b.getValue()) {
            double var2 = this.H.getValue();
            double var4 = (0.24F + RenderPipelineSupport392.s(1.0, this.Q.getValue()) * this.I.getValue()) * var2;
            var1.add(new ChinaHatModule.a(false, var2, Math.max(RenderPipelineSupport260.A(var2), var4), 0.0, -1, 0, false, null, this.B$asChinaHatModule_y()));
         }

         if (this.m.getValue()) {
            var1.add(new ChinaHatModule.a(false, this.H.getValue(), VertexDrawingSupport688.f(this.H.getValue()), 0.0, this.u.getValue() | 0xFF000000, 0, false, null, null, true));
         }

         for (ClientState607.r var3 : this.X()) {
            var1.add(new ChinaHatModule.a(false, this.H.getValue(), ClientState607.a(var3, this.H.getValue()), 0.0, AwtGeometrySupport329.D(16777215, this.E.getValue()), 0, false, var3));
         }

         if (this.g.getValue()) {
            var1.add(
               new ChinaHatModule.a(
                  true,
                  this.s.getValue(),
                  this.z.getValue(),
                  this.v.getValue(),
                  AwtGeometrySupport329.D(this.n.getValue(), this.i.getValue()),
                  AwtGeometrySupport329.D(this.U.getValue(), this.i.getValue()),
                  this.y.getValue()
               )
            );
         }

         double var7 = this.o.getValue();
         if (this.P.getValue()) {
            var1.add(
               new ChinaHatModule.a(
                  false,
                  this.B.getValue(),
                  this.t.getValue(),
                  this.W.getValue(),
                  AwtGeometrySupport329.D(this.N.getValue() ? ClientData346.a : this.T.getValue(), var7),
                  AwtGeometrySupport329.D(this.N.getValue() ? ClientData346.f : this.O.getValue(), var7),
                  this.y.getValue()
               )
            );
         }

         return var1;
      } else {
         return List.of();
      }
   }

   public List<Setting<?>> E() {
      return List.of(this.e, this.r);
   }

   public List<Setting<?>> a() {
      return List.of(this.N, this.T, this.O, this.n, this.U, this.i, this.C, this.M, this.L, this.A, this.p, this.u, this.o, this.E, this.y, this.I, this.Q);
   }

   public List<Setting<?>> o() {
      return List.of(this.B, this.t, this.W, this.s, this.z, this.v, this.H);
   }

   @Override
   public void onDisable() {
      this.R = List.of();
      this.q = null;
      this.w.clear();
      this.Y = -1L;
      this.Z.clear();
      this.S.clear();
   }

   public boolean n(int var1) {
      return !this.isEnabled() ? false : this.isOperational() && this.Z.contains(var1);
   }

   public void d(float var1) {
      if (this.isEnabled()) {
         if (this.q != null && this.q != mc.field_1687) {
            this.w.clear();
         }

         this.R = List.of();
         this.q = null;
         this.Y = -1L;
         this.Z.clear();
         if (!this.isInGame()) {
            this.w.clear();
         } else {
            ArrayList<com.blacklistclient.module.ChinaHatModule.Type_w> var2 = new ArrayList<>();
            JsonObject var3 = this.c();
            var3.addProperty("enabled", this.isEnabled());
            List<com.blacklistclient.ClientState607.r> var4 = this.X();
            RenderPipelineSupport260.a var5 = this.b.getValue() ? RenderPipelineSupport260.q() : null;
            ChinaHatModule.Type_y var6 = var5 == null ? null : this.B$asChinaHatModule_y();
            int var7 = this.m.getValue() && VertexDrawingSupport688.x() != null ? 1 : 0;
            int var8 = var4.size() + (var5 != null ? 1 : 0) + (var7 != 0 ? 1 : 0) + (this.g.getValue() ? 1 : 0);
            int var9 = 0;

            for (class_742 var11 : mc.field_1687.method_18456()) {
               JsonObject var12 = var3;
               if ((
                     var11 == mc.field_1724
                        ? this.isOperational() && this.e.getValue() && !mc.field_1690.method_31044().method_31034()
                        : this.isOperational() && this.r.getValue()
                  )
                  && var12.get("enabled").getAsBoolean()) {
                  int var13 = AwtGeometrySupport329.D(var12.get("top").getAsInt(), var12.get("opacity").getAsDouble());
                  int var14 = AwtGeometrySupport329.D(var12.get("rim").getAsInt(), var12.get("opacity").getAsDouble());
                  if (var11.method_5805()
                     && !var11.method_5767()
                     && !var11.method_7325()
                     && !var11.method_5681()
                     && !var11.method_6128()
                     && !var11.method_20448()
                     && !var11.method_6113()
                     && !(var11.method_5858(mc.field_1724) > 2304.0)) {
                     int var15 = var8 <= 0 || var11 != mc.field_1724 && var9 + var8 > 16 ? 0 : 1;
                     if (var15 != 0 || this.P.getValue()) {
                        if (var15 != 0 && var11 != mc.field_1724) {
                           var9 += var8;
                        }

                        class_10017 var16 = RenderPipelineSupport415.i(var11, var1);
                        double var17 = 0.28
                           + 0.72 * mc.field_1687.method_22335(class_2338.method_49638(var11.method_5836(var1)), mc.field_1687.method_8594()) / 15.0;
                        if (var15 != 0) {
                           if (var5 != null) {
                              RenderPipelineSupport392 var19 = this.w.computeIfAbsent(var11.method_5628(), var0 -> new RenderPipelineSupport392(var0.intValue()));
                              var2.add(
                                 new ChinaHatModule.Type_w(false, null, var16, this.H.getValue(), 0.0, 0.0, -1, 0, false, null, var6, var19, false, var17)
                              );
                           }

                           if (var7 != 0) {
                              var2.add(
                                 new ChinaHatModule.Type_w(
                                    false, null, var16, this.H.getValue(), 0.0, 0.0, this.u.getValue() | 0xFF000000, 0, false, null, null, null, true, var17
                                 )
                              );
                              this.Z.add(var11.method_5628());
                           }

                           for (ClientState607.r var20 : var4) {
                              var2.add(
                                 new ChinaHatModule.Type_w(
                                    false,
                                    null,
                                    var16,
                                    this.H.getValue(),
                                    0.0,
                                    0.0,
                                    AwtGeometrySupport329.D(16777215, this.E.getValue()),
                                    0,
                                    false,
                                    var20,
                                    null,
                                    null,
                                    false,
                                    var17
                                 )
                              );
                           }

                           if (this.g.getValue()) {
                              double var22 = this.i.getValue();
                              var2.add(
                                 new ChinaHatModule.Type_w(
                                    true,
                                    null,
                                    var16,
                                    this.s.getValue(),
                                    this.z.getValue(),
                                    this.v.getValue(),
                                    AwtGeometrySupport329.D(this.n.getValue(), var22),
                                    AwtGeometrySupport329.D(this.U.getValue(), var22),
                                    this.y.getValue(),
                                    var17
                                 )
                              );
                           }
                        }

                        if (this.P.getValue()) {
                           class_243 var23 = var11.method_30950(var1).method_1031(0.0, var11.method_17682() + var12.get("offset").getAsDouble(), 0.0);
                           var2.add(
                              new ChinaHatModule.Type_w(
                                 false,
                                 var23,
                                 var16,
                                 var12.get("radius").getAsDouble(),
                                 var12.get("height").getAsDouble(),
                                 var12.get("offset").getAsDouble(),
                                 var13,
                                 var14,
                                 var12.get("outline").getAsBoolean(),
                                 var17
                              )
                           );
                        }
                     }
                  }
               }
            }

            this.q = mc.field_1687;
            this.R = List.copyOf(var2);
            this.w.values().removeIf(var1x -> var2.stream().noneMatch(var1xx -> var1xx.fire == var1x));
         }
      }
   }

   public void R(WorldEffectRenderer var1, float var2) {
      if (this.isEnabled()) {
         this.K++;
         this.S.clear();
         if (this.q == mc.field_1687) {
            var1.blend(ParticleSpawnParameters.Blend.G);
            double var3 = ClientSupport628.x();
            byte var5 = 0;

            for (ChinaHatModule.Type_w var7 : this.R) {
               if (var7.dominus) {
                  if (var7.model != null) {
                     var1.i(var7.model, var7.radius, var7.top);
                  }
               } else if (var7.horns != null) {
                  if (var5 != 0 || (var5 = (byte)((RenderPipelineSupport260.i(var7.horns.horn(), var7.horns.fire(), var7.horns.core())) ? 1 : 0)) != 0) {
                     Matrix4f var13 = var7.model == null ? null : var1.x(var7.model, var7.radius);
                     if (var13 != null) {
                        var7.fire.r.set(var13);
                        var7.fire.l = this.Y = this.K;
                     }
                  }
               } else if (var7.accessory != null) {
                  if (var7.model != null) {
                     double var8 = (var7.top >>> 24) / 255.0;
                     Matrix4f var10 = var1.f(var7.model, var7.accessory, var7.radius, var8, var7.lit, var3);
                     if (var10 != null && var7.accessory == ClientState607.r.s) {
                        this.S.add(new ChinaHatModule.Type_v(var10, var7.radius, var8));
                        this.Y = this.K;
                     }
                  }
               } else if (var7.kippah && var7.model != null) {
                  var1.V(var7.model, var7.radius, var7.height, var7.offset, var7.top, var7.rim, var7.outline, var7.lit);
               } else if (!var7.kippah) {
                  var1.J(var7.model, var7.base, var7.radius, var7.height, var7.offset, var7.top, var7.rim, var7.outline);
               }
            }

            for (ChinaHatModule.Type_w var12 : this.R) {
               if (var12.fire != null && var12.fire.l == this.K) {
                  var1.X(var12.fire, var12.fire.r, var12.radius, var12.horns.size(), var12.horns.heat(), var12.horns.fire(), var12.horns.core(), var3);
               }
            }
         }
      }
   }

   public boolean p() {
      return !this.isEnabled() ? false : this.isOperational() && this.q == mc.field_1687 && this.Y == this.K;
   }

   public void A(WorldEffectRenderer var1, RenderSystemSupport304 var2) {
      if (this.isEnabled()) {
         if (this.p()) {
            double var3 = ClientSupport628.x();

            for (ChinaHatModule.Type_v var6 : this.S) {
               var1.v(var6.head, var6.scale, var6.opacity, var3);
            }

            for (ChinaHatModule.Type_w var9 : this.R) {
               if (var9.fire != null && var9.fire.l == this.K) {
                  var1.B(var9.fire.r, var9.radius);
               }
            }

            for (ChinaHatModule.Type_w var10 : this.R) {
               if (var10.fire != null && var10.fire.l == this.K) {
                  var1.j(var10.fire, var10.horns.fire(), var10.horns.core(), 0.6);
               }
            }

            var2.P();
         }
      }
   }

   private record Type_v(Matrix4f head, double scale, double opacity) {
   }

   private record Type_w(
      boolean kippah,
      class_243 base,
      class_10017 model,
      double radius,
      double height,
      double offset,
      int top,
      int rim,
      boolean outline,
      ClientState607.r accessory,
      ChinaHatModule.Type_y horns,
      RenderPipelineSupport392 fire,
      boolean dominus,
      double lit
   ) {
      Type_w(boolean var1, class_243 var2, class_10017 var3, double var4, double var6, double var8, int var10, int var11, boolean var12, double var13) {
         this(var1, var2, var3, var4, var6, var8, var10, var11, var12, null, null, null, false, var13);
      }
   }

   public record Type_y(int horn, int fire, int core, double size, double heat) {
   }

   public record a(
      boolean kippah,
      double radius,
      double height,
      double offset,
      int top,
      int rim,
      boolean outline,
      ClientState607.r accessory,
      ChinaHatModule.Type_y horns,
      boolean dominus
   ) {
      public a(boolean var1, double var2, double var4, double var6, int var8, int var9, boolean var10) {
         this(var1, var2, var4, var6, var8, var9, var10, null, null, false);
      }

      public a(boolean var1, double var2, double var4, double var6, int var8, int var9, boolean var10, ClientState607.r var11) {
         this(var1, var2, var4, var6, var8, var9, var10, var11, null, false);
      }

      public a(boolean var1, double var2, double var4, double var6, int var8, int var9, boolean var10, ClientState607.r var11, ChinaHatModule.Type_y var12) {
         this(var1, var2, var4, var6, var8, var9, var10, var11, var12, false);
      }

      public double rise() {
         return this.offset + this.height;
      }

      public String label() {
         return this.dominus ? "Dominus" : (this.horns != null ? "Horns" : (this.accessory != null ? this.accessory.X : (this.kippah ? "Kippah" : "Cone")));
      }
   }
}
