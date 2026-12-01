package com.blacklistclient.module;

import com.blacklistclient.ClientData274;
import com.blacklistclient.VectorGeometrySupport320;
import com.blacklistclient.ClientData346;
import com.blacklistclient.RenderPipelineSupport415;
import com.blacklistclient.ClientLog;
import com.blacklistclient.RenderSystemSupport765;
import com.blacklistclient.BinaryBufferSupport771;
import com.blacklistclient.RenderPipelineSupport783;
import java.util.List;
import net.minecraft.class_10042;
import net.minecraft.class_10055;

public final class SelfVisualsModule extends Module {
   private static SelfVisualsModule O;
   public final ChoiceSetting Q = this.addSetting(
      new ChoiceSetting(
         "Style",
         "Player material",
         "Rainbow Outline",
         "Rainbow Outline",
         "Hologram",
         "Comets",
         "Outline",
         "Liquid Glass",
         "Solid",
         "Glow",
         "Metallic",
         "Camo",
         "Marble",
         "Glitter",
         "Ghost"
      )
   );
   public final NumericSetting L = this.addSetting(new NumericSetting("Rainbow Speed", "Cycles per second", 0.18, 0.0, 2.0, 0.01));
   public final ChoiceSetting d = this.addSetting(new ChoiceSetting("Direction", "Gradient flow", "Downward", "Downward", "Upward", "Horizontal", "Static"));
   public final NumericSetting G = this.addSetting(new NumericSetting("Gradient Scale", "Rainbow cycles per block", 0.5, 0.1, 2.0, 0.05));
   public final NumericSetting q = this.addSetting(new NumericSetting("Saturation", "Rainbow saturation", 0.62, 0.0, 1.0, 0.02));
   public final NumericSetting C = this.addSetting(new NumericSetting("Brightness", "Rainbow brightness", 0.95, 0.1, 1.0, 0.025));
   public final NumericSetting S = this.addSetting(new NumericSetting("Model Opacity", "Body opacity", 1.0, 0.05, 1.0, 0.05));
   public final BooleanSetting a = this.addSetting(new BooleanSetting("Outline", "Screen-space silhouette outline", true));
   public final ClientSupport572 i = this.addSetting(new ClientSupport572("Outline Color", "Silhouette border", -1));
   public final NumericSetting x = this.addSetting(new NumericSetting("Outline Thickness", "Screen pixels", 1.5, 0.5, 5.0, 0.5));
   public final NumericSetting Y = this.addSetting(new NumericSetting("Outline Opacity", "Border opacity", 0.7, 0.0, 1.0, 0.05));
   public final BooleanSetting F = this.addSetting(new BooleanSetting("Outline Bloom", "Soft halo outside border", false));
   public final BooleanSetting z = this.addSetting(new BooleanSetting("Model Bloom", "Explicit body glow", false));
   public final BooleanSetting R = this.addSetting(new BooleanSetting("Affect Cape", "Apply Rainbow Outline to your Minecraft cape", false));
   public final NumericSetting E = this.addSetting(new NumericSetting("Comet Size", "Core radius in blocks", 0.055, 0.025, 0.12, 0.005));
   public final NumericSetting W = this.addSetting(new NumericSetting("Orbit Speed", "Orbits per second", 0.32, 0.05, 1.2, 0.01));
   public final NumericSetting s = this.addSetting(new NumericSetting("Orbit Radius", "Blocks; kept outside the current body", 0.52, 0.3, 1.0, 0.01));
   public final NumericSetting u = this.addSetting(new NumericSetting("Trail Length", "Seconds of previous orbit positions", 0.24, 0.08, 0.6, 0.01));
   public final NumericSetting g = this.addSetting(new NumericSetting("Glow Intensity", "Halo and trail brightness", 1.0, 0.2, 2.0, 0.05));
   public final BooleanSetting l = this.addSetting(new BooleanSetting("Comet Bloom", "Submit comets to the shared bloom pass", true));
   public final BooleanSetting U = this.addSetting(new BooleanSetting("Theme Colors", "Use current theme accents for comets", true));
   public final ClientSupport572 V = this.addSetting(new ClientSupport572("Comet Color", "Core and trail head", ClientData346.a));
   public final ClientSupport572 J = this.addSetting(new ClientSupport572("Tail Color", "Faded trail end", ClientData346.f));
   public final NumericSetting m = this.addSetting(new NumericSetting("Glass Opacity", "Liquid surface opacity", 0.62, 0.1, 1.0, 0.02));
   public final NumericSetting r = this.addSetting(new NumericSetting("Refraction Strength", "Screen displacement in pixels", 3.5, 0.0, 12.0, 0.25));
   public final NumericSetting h = this.addSetting(new NumericSetting("Surface Flow", "Fluid surface motion speed", 0.65, 0.0, 2.0, 0.05));
   public final NumericSetting B = this.addSetting(new NumericSetting("Gloss", "Broad soft reflections to tight highlights", 0.78, 0.0, 1.0, 0.02));
   public final NumericSetting K = this.addSetting(new NumericSetting("Edge Highlight", "Viewing-angle surface highlights", 0.8, 0.0, 1.0, 0.02));
   public final NumericSetting v = this.addSetting(new NumericSetting("Iridescence", "Mild viewing-angle interference", 0.18, 0.0, 1.0, 0.02));
   public final BooleanSetting j = this.addSetting(new BooleanSetting("Enhanced Refraction", "Local scene refraction where effects quality permits", true));
   public final BooleanSetting D = this.addSetting(new BooleanSetting("Theme Palette", "Use current theme accents for chams colors", false));
   public final ClientSupport572 f = this.addSetting(new ClientSupport572("Primary Color", "Main chams color", -15814));
   public final ClientSupport572 X = this.addSetting(new ClientSupport572("Secondary Color", "Pattern, vein and shadow color", -14018044));
   public final NumericSetting A = this.addSetting(new NumericSetting("Shading", "Flat color to fully lit faces", 0.6, 0.0, 1.0, 0.05));
   public final NumericSetting w = this.addSetting(new NumericSetting("Pattern Scale", "Pattern cells per skin area", 1.0, 0.25, 4.0, 0.05));
   public final NumericSetting T = this.addSetting(new NumericSetting("Pattern Speed", "Pattern drift and twinkle cycles per second", 0.25, 0.0, 2.0, 0.05));
   private static final List<String> y = List.of("Solid", "Glow", "Metallic", "Camo", "Marble", "Glitter", "Ghost");
   public final BooleanSetting I = this.addSetting(new BooleanSetting("Affect Armor", "Apply material to armor", false));
   public final BooleanSetting P = this.addSetting(new BooleanSetting("Affect Held Items", "Apply material to equipped items", false));
   public final BooleanSetting M = this.addSetting(new BooleanSetting("First Person Arms", "Apply material to arms independently of held items", false));
   public final BooleanSetting e = this.addSetting(new BooleanSetting("Third Person", "Style the local player in third person", true));

   public boolean d() {
      return this.Q.G("Liquid Glass");
   }

   public boolean P() {
      return y.contains(this.Q.getValue());
   }

   private boolean c() {
      return this.Q.G("Camo") || this.Q.G("Marble") || this.Q.G("Glitter");
   }

   public int N$asint() {
      return this.D.getValue() ? ClientData346.a : this.f.getValue();
   }

   public int J() {
      return this.D.getValue() ? ClientData346.f : this.X.getValue();
   }

   public RenderPipelineSupport415.Type_y A() {
      if (this.isEnabled()) {
         return switch ((String)this.Q.getValue()) {
            case "Rainbow Outline" -> RenderPipelineSupport415.Type_y.O;
            case "Hologram" -> RenderPipelineSupport415.Type_y.I;
            case "Liquid Glass" -> RenderPipelineSupport415.Type_y.D;
            case "Solid" -> RenderPipelineSupport415.Type_y.p;
            case "Glow" -> RenderPipelineSupport415.Type_y.M;
            case "Metallic" -> RenderPipelineSupport415.Type_y.r;
            case "Camo" -> RenderPipelineSupport415.Type_y.y;
            case "Marble" -> RenderPipelineSupport415.Type_y.Z;
            case "Glitter" -> RenderPipelineSupport415.Type_y.X;
            case "Ghost" -> RenderPipelineSupport415.Type_y.x;
            default -> null;
         };
      } else {
         return null;
      }
   }

   public double S() {
      return this.d() ? this.m.getValue() : this.S.getValue();
   }

   public boolean s() {
      return !this.Q.G("Comets") && !this.Q.G("Outline");
   }

   public boolean T() {
      return this.s() || this.Q.G("Outline");
   }

   public boolean W() {
      return !this.isEnabled() ? false : this.Q.G("Rainbow Outline") && this.R.getValue();
   }

   public SelfVisualsModule() {
      super("SelfVisuals", "Style your player with colors and comets", Category.VISUALS, -1);
      O = this;

      for (Setting var4 : new Setting[]{this.L, this.d, this.G, this.q, this.C}) {
         var4.O(() -> this.Q.G("Rainbow Outline"));
      }

      this.L.O(() -> this.Q.G("Rainbow Outline") && !this.d.G("Static"));

      for (Setting var17 : new Setting[]{this.i, this.x, this.Y, this.F}) {
         var17.O(() -> this.T() && this.a.getValue());
      }

      this.R.O(() -> this.Q.G("Rainbow Outline"));
      this.D.O(this::P);
      this.f.O(() -> this.P() && !this.D.getValue());
      this.X.O(() -> (this.c() || this.Q.G("Metallic")) && !this.D.getValue());
      this.A.O(() -> this.P() && !this.Q.G("Glow") && !this.Q.G("Ghost"));
      this.w.O(this::c);
      this.T.O(this::c);

      for (Setting var18 : new Setting[]{this.S, this.a, this.z, this.I, this.P, this.M}) {
         var18.O(this::s);
      }

      this.S.O(() -> this.s() && !this.d());
      this.P.O(() -> this.s() && !this.d());

      for (Setting var19 : new Setting[]{this.m, this.h, this.B, this.K, this.v, this.j}) {
         var19.O(this::d);
      }

      this.r.O(() -> this.d() && this.j.getValue());
      this.a.O(this::T);

      for (Setting var20 : new Setting[]{this.E, this.W, this.s, this.u, this.g, this.l, this.U}) {
         var20.O(() -> this.Q.G("Comets"));
      }

      this.V.O(() -> this.Q.G("Comets") && !this.U.getValue());
      this.J.O(() -> this.Q.G("Comets") && !this.U.getValue());
      this.Q.a(var0 -> {
         VectorGeometrySupport320.Y();
         ClientLog.G("SelfVisuals", "Style: {}", var0);
      });
   }

   public List<Setting<?>> I() {
      return List.of(this.Q, this.e, this.a, this.I, this.P, this.M, this.R);
   }

   public List<Setting<?>> i() {
      return List.of(
         this.G,
         this.q,
         this.C,
         this.D,
         this.f,
         this.X,
         this.A,
         this.w,
         this.S,
         this.i,
         this.x,
         this.Y,
         this.F,
         this.z,
         this.E,
         this.g,
         this.l,
         this.U,
         this.V,
         this.J,
         this.m,
         this.B,
         this.K,
         this.v
      );
   }

   public List<Setting<?>> N$asList() {
      return List.of(this.d, this.L, this.T, this.W, this.s, this.u, this.h);
   }

   public List<Setting<?>> h() {
      return List.of(this.j, this.r);
   }

   public static SelfVisualsModule o() {
      return O;
   }

   public boolean Q() {
      return !this.isEnabled()
         ? false
         : RenderSystemSupport765.l()
            && RenderSystemSupport765.U("SelfVisuals")
            && this.isOperational()
            && (!this.d() || PlayerModelModule.h$asPlayerModelModule() == null || !PlayerModelModule.h$asPlayerModelModule().X$asboolean())
            && this.e.getValue()
            && this.isInGame()
            && !mc.field_1690.method_31044().method_31034();
   }

   public static boolean Q(class_10042 var0) {
      if (O != null && O.isEnabled()) {
         SelfVisualsModule var1 = O;
         return var1 != null
            && var1.Q()
            && var1.s()
            && !BinaryBufferSupport771.E$asboolean()
            && RenderSystemSupport765.L(var0)
            && (!var1.d() || ClientData274.s())
            && var0 instanceof class_10055 var2
            && var2.field_53528 == getMc().field_1724.method_5628();
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      VectorGeometrySupport320.Y();
      ClientLog.G("SelfVisuals", "Style: {}; third-person: {}; first-person arms: {}", this.Q.getValue(), this.e.getValue(), this.M.getValue());
   }

   @Override
   public void onDisable() {
      VectorGeometrySupport320.Y();
      RenderPipelineSupport415.A();
      RenderPipelineSupport783.E();
   }
}
