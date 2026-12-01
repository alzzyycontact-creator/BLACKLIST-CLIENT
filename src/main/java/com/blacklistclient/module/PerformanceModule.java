package com.blacklistclient.module;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.ClientSupport244;
import com.blacklistclient.RenderPipelineSupport540;
import com.blacklistclient.ClientLog;
import com.blacklistclient.JsonConfigurationSupport624;
import com.blacklistclient.RenderPipelineSupport686;
import java.util.List;
import net.minecraft.class_4063;
import net.minecraft.class_4066;
import net.minecraft.class_6597;

public final class PerformanceModule extends Module {
   private static PerformanceModule G;
   public final ChoiceSetting S = this.addSetting(
      new ChoiceSetting(
         "Chunk Updates",
         "Balanced threads terrain updates but keeps player edits immediate; Threaded may delay visible block updates",
         "Balanced",
         "Balanced",
         "Threaded",
         "Unchanged"
      )
   );
   public final BooleanSetting g = this.addSetting(
      new BooleanSetting("Streaming FPS Limit", "Cap gameplay FPS to leave GPU headroom for recording; never raises Minecraft's existing limit", false)
   );
   public final NumericSetting u = this.addSetting(new NumericSetting("Streaming FPS", "Gameplay frame limit while recording or streaming", 120.0, 30.0, 240.0, 1.0));
   public final BooleanSetting d = this.addSetting(
      new BooleanSetting("Aggressive Mode", "Applies the reductions below together while Performance is on. Your video, effect and module settings stay as saved", false)
   );
   public final BooleanSetting N = this.addSetting(
      new BooleanSetting(
         "Single Color Blocks",
         "Draws solid and cutout terrain in one color with its shapes, face shading and light. Water and glass keep their textures",
         false
      )
   );
   public final ClientSupport572 J = this.addSetting(new ClientSupport572("Block Color", "Terrain color for Single Color Blocks", -4932926));
   public final ChoiceSetting A = this.addSetting(
      new ChoiceSetting("Particles", "Caps Minecraft's particle setting; Unchanged keeps your video setting", "Decreased", "Unchanged", "Decreased", "Minimal")
   );
   public final ChoiceSetting M = this.addSetting(
      new ChoiceSetting("Client Effects", "Caps BlackList effect detail and glow; Unchanged keeps your Render quality choices", "Low", "Unchanged", "Low", "Off")
   );
   public final BooleanSetting b = this.addSetting(new BooleanSetting("Hide Clouds", "Skips cloud rendering", true));
   public final NumericSetting R = this.addSetting(new NumericSetting("Entity Distance", "Share of your entity render distance; 100 keeps it", 100.0, 25.0, 100.0, 5.0));

   public PerformanceModule() {
      super(
         "Performance",
         "Render quality for client effects always applies. Turn the module on for smoother chunk updates and an optional recording FPS cap",
         Category.PLAYER,
         -1
      );
      G = this;
      this.u.O(this.g::getValue);
      this.S.a(var1 -> this.b());
      this.g.a(var1 -> this.b());
      this.u.a(var1 -> this.b());

      for (Setting var2 : this.O()) {
         if (var2 != this.d) {
            var2.O(this.d::getValue);
         }

         var2.a(var1 -> this.b());
      }

      this.J.O(() -> this.d.getValue() && this.N.getValue());
      RenderPipelineSupport686.k = PerformanceModule::t;
   }

   public List<Setting<?>> Z() {
      return List.of(this.S, this.g, this.u);
   }

   public List<Setting<?>> O() {
      return List.of(this.d, this.N, this.J, this.A, this.M, this.b, this.R);
   }

   public List<Setting<?>> m$asList() {
      ChoiceSetting var1 = new ChoiceSetting("Bloom", "Glow quality for effects that request bloom", RenderPipelineSupport686.O.name(), "Off", "Low", "Medium", "High", "Ultra");
      var1.a(var0 -> RenderPipelineSupport686.O = RenderPipelineSupport686.t.valueOf(var0));
      ChoiceSetting var2 = new ChoiceSetting("Blur", "Blur quality behind the ClickGUI window and HUD panels", RenderPipelineSupport686.r.name(), "Off", "Low", "Medium", "High", "Ultra");
      var2.a(var0 -> RenderPipelineSupport686.r = RenderPipelineSupport686.t.valueOf(var0));
      RenderPipelineSupport686.t var3 = ClientSupport244.M();
      ChoiceSetting var4 = new ChoiceSetting(
         "Effects",
         "Particle detail, glow and refraction for trails and weather",
         var3 == RenderPipelineSupport686.t.Q ? "Balanced" : var3.name(),
         "Off",
         "Low",
         "Balanced",
         "High",
         "Ultra"
      );
      var4.a(var1x -> {
         JsonConfigurationSupport624 var2x = BlackListClient.b().e();
         RenderPipelineSupport686.t var3x = var1x.equals("Balanced") ? RenderPipelineSupport686.t.Q : RenderPipelineSupport686.t.valueOf(var1x);
         if (!var2x.I(var3x)) {
            RenderPipelineSupport686.t var4x = var2x.F().Z;
            var4.setValue(var4x == RenderPipelineSupport686.t.Q ? "Balanced" : var4x.name());
         }
      });
      BooleanSetting var5 = new BooleanSetting("Soft particles", "Fade glow and smoke where they meet solid surfaces", RenderPipelineSupport540.B);
      var5.a(var1x -> {
         JsonConfigurationSupport624 var2x = BlackListClient.b().e();
         if (!var2x.p(var1x)) {
            var5.setValue(var2x.F().l);
         }
      });
      return List.of(var1, var2, var4, var5);
   }

   public static class_6597 b(class_6597 var0) {
      if (G != null && G.isEnabled()) {
         PerformanceModule var1 = G;
         if (var1 == null || !var1.isRuntimeActive()) {
            return var0;
         } else if (var1.S.G("Threaded")) {
            return class_6597.field_34788;
         } else {
            return var1.S.G("Balanced") && var0 == class_6597.field_34790 ? class_6597.field_34789 : var0;
         }
      } else {
         return var0;
      }
   }

   private static PerformanceModule m$asPerformanceModule() {
      PerformanceModule var0 = G;
      return var0 != null && var0.isRuntimeActive() && var0.d.getValue() ? var0 : null;
   }

   public static boolean w() {
      if (G != null && G.isEnabled()) {
         PerformanceModule var0 = m$asPerformanceModule();
         return var0 != null && var0.N.getValue();
      } else {
         return false;
      }
   }

   public static int o() {
      PerformanceModule var0 = G;
      return var0 == null ? -4932926 : var0.J.getValue();
   }

   public static class_4066 Y(class_4066 var0) {
      if (G != null && G.isEnabled()) {
         PerformanceModule var1 = m$asPerformanceModule();
         if (var1 != null && !var1.A.G("Unchanged")) {
            class_4066 var2 = var1.A.G("Minimal") ? class_4066.field_18199 : class_4066.field_18198;
            return var0.ordinal() >= var2.ordinal() ? var0 : var2;
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static class_4063 D(class_4063 var0) {
      if (G != null && G.isEnabled()) {
         PerformanceModule var1 = m$asPerformanceModule();
         return var1 != null && var1.b.getValue() ? class_4063.field_18162 : var0;
      } else {
         return var0;
      }
   }

   public static double z(double var0) {
      if (G != null && G.isEnabled()) {
         PerformanceModule var2 = m$asPerformanceModule();
         return var2 == null ? var0 : var0 * var2.R.getValue() / 100.0;
      } else {
         return var0;
      }
   }

   public static RenderPipelineSupport686.t t() {
      if (G != null && G.isEnabled()) {
         PerformanceModule var0 = m$asPerformanceModule();
         if (var0 != null && !var0.M.G("Unchanged")) {
            return var0.M.G("Off") ? RenderPipelineSupport686.t.A : RenderPipelineSupport686.t.Y;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static int B(int var0) {
      if (G != null && G.isEnabled()) {
         PerformanceModule var1 = G;
         return var1 != null && var1.isRuntimeActive() && var1.g.getValue() ? Math.min(var0, var1.u.getValue().intValue()) : var0;
      } else {
         return var0;
      }
   }

   private void b() {
      if (this.isRuntimeActive()) {
         this.p();
      }
   }

   private void p() {
      ClientLog.G("Performance", "Chunk updates={}; recording FPS limit={}", this.S.getValue(), this.g.getValue() ? this.u.getValue().intValue() : "off");
      if (this.d.getValue()) {
         ClientLog.G(
            "Performance",
            "Aggressive: single color={} ({}), particles={}, client effects={}, clouds={}, entity distance={}%",
            this.N.getValue(),
            this.J.getValueAsString(),
            this.A.getValue(),
            this.M.getValue(),
            this.b.getValue() ? "hidden" : "unchanged",
            this.R.getValue().intValue()
         );
      }
   }

   @Override
   public void onEnable() {
      this.p();
   }

   @Override
   public void onDisable() {
      ClientLog.G("Performance", "Native render policy released; video preferences retained");
   }
}
