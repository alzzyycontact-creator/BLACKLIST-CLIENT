package com.blacklistclient;

import com.blacklistclient.module.AmbientParticlesModule;
import com.blacklistclient.module.BlockOverlayModule;
import com.blacklistclient.module.ChamsModule;
import com.blacklistclient.module.ChinaHatModule;
import com.blacklistclient.module.DamageMarkersModule;
import com.blacklistclient.module.HitFXModule;
import com.blacklistclient.module.JumpFXModule;
import com.blacklistclient.module.KillFXModule;
import com.blacklistclient.module.LineGlyphsModule;
import com.blacklistclient.module.OrderDropperModule;
import com.blacklistclient.module.PearlParticlesModule;
import com.blacklistclient.module.PlayerModelModule;
import com.blacklistclient.module.SelfVisualsModule;
import com.blacklistclient.module.SkyShaderModule;
import com.blacklistclient.module.TargetAuraModule;
import com.blacklistclient.module.WingsModule;
import com.blacklistclient.module.WorldLyricsModule;
import com.blacklistclient.module.VectorGeometrySupport563;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterBlockOutlineExtraction;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeBlockOutline;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeEntities;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeTranslucent;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.minecraft.class_10017;
import net.minecraft.class_11658;
import net.minecraft.class_12075;
import net.minecraft.class_1309;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_638;

public final class RenderSystemSupport765 {
   public static final ParticleSimulation i = new ParticleSimulation();
   public static final VectorGeometrySupport286 L = new VectorGeometrySupport286();
   public static final VectorGeometrySupport651 O = new VectorGeometrySupport651();
   public static final VectorGeometrySupport348 h = new VectorGeometrySupport348();
   private static List<VectorGeometrySupport744> q = List.of();
   private static RenderSystemSupport304 M;
   private static class_638 N;
   private static boolean c;
   private static int j = -1;
   private static class_1309 z;
   private static double f;
   private static class_11658 g;
   private static float U;
   private static class_10017 K;
   private static RenderPipelineSupport415.Type_y d;
   private static double S;
   private static double k;
   private static int t;
   private static boolean u;
   private static boolean B;
   private static Boolean a;
   private static final Set<String> w = new HashSet<>();
   private static int l = -1;

   static void y(String var0, Runnable var1) {
      if (l != RenderPipelineSupport686.g) {
         w.clear();
         l = RenderPipelineSupport686.g;
      }

      if (!w.contains(var0)) {
         try {
            var1.run();
         } catch (RuntimeException var4) {
            w.add(var0);
            MinecraftClientSupport353.i(var0);
            if (var0.equals("Chams")) {
               ChamsModule var3 = ChamsModule.K();
               if (var3 != null) {
                  var3.n();
               }
            }

            if (var0.equals("CrystalChams")) {
               CrystalChamsModule var5 = CrystalChamsModule.X();
               if (var5 != null) {
                  var5.g();
               }
            }

            if (var0.equals("Pets")) {
               PetsModule var6 = PetsModule.F();
               if (var6 != null) {
                  var6.p();
               }
            }

            if (var0.equals("CryptoPets")) {
               CryptoPetsModule var7 = CryptoPetsModule.M$asCryptoPetsModule();
               if (var7 != null) {
                  var7.M$asvoid();
               }
            }

            if (var0.equals("EmoteProps")) {
               RenderPipelineSupport472.b();
            }

            if (var0.equals("PlayerModel")) {
               PlayerModelModule var8 = PlayerModelModule.h$asPlayerModelModule();
               if (var8 != null) {
                  var8.X$asvoid();
               }
            }

            if (var0.equals("SnowGround")) {
               SnowGroundModule var9 = SnowGroundModule.R();
               if (var9 != null) {
                  var9.K$asvoid();
               }
            }

            if (var0.equals("KillFX")) {
               KillFXModule var10 = KillFXModule.y();
               if (var10 != null) {
                  var10.w();
               }
            }

            if (M != null) {
               M.j();
            }

            ClientLog.u("Render", "Cosmetic stage=" + var0 + "; isolated until resource reload", var4);
         }
      }
   }

   static boolean J(String var0) {
      return !U(var0);
   }

   public static boolean U(String var0) {
      return l != RenderPipelineSupport686.g || !w.contains(var0);
   }

   private static void v(String var0, WorldEffectRenderer var1, Runnable var2) {
      y(var0, () -> {
         try {
            var2.run();
         } finally {
            var1.I(false);
            var1.blend(ParticleSpawnParameters.Blend.G);
         }
      });
   }

   private static void U(WorldExtractionContext var0) {
      ClientSupport249.W(var0.frustum());
      g = var0.worldState();
      B = false;

      for (VectorGeometrySupport744 var2 : q) {
         y(var2.V(), () -> var2.U(var0));
      }

      U = var0.tickCounter().method_60637(false);
      class_12075 var17 = g.field_63082;
      ClientData274.u(var17);
      MinecraftClientSupport353.i(U, var17);
      PlayerModelModule var18 = PlayerModelModule.h$asPlayerModelModule();
      if (var18 != null) {
         y("PlayerModel", () -> var18.w(U, var17.field_63078));
      }

      JumpFXModule var3 = JumpFXModule.p();
      if (var3 != null) {
         y("JumpFX", var3::I);
      }

      KillFXModule var4 = KillFXModule.y();
      if (var4 != null) {
         y("KillFX", () -> var4.j(var17));
      }

      CrystalChamsModule var5 = CrystalChamsModule.X();
      if (var5 != null) {
         y("CrystalChams", () -> var5.E(U));
      }

      PetsModule var6 = PetsModule.F();
      if (var6 != null) {
         y("Pets", () -> var6.V(U, var17));
      }

      CryptoPetsModule var7 = CryptoPetsModule.M$asCryptoPetsModule();
      if (var7 != null) {
         y("CryptoPets", () -> var7.I(U, var17));
      }

      y("EmoteProps", () -> RenderPipelineSupport472.P(U));
      SnowGroundModule var8 = SnowGroundModule.R();
      if (var8 != null) {
         y("SnowGround", () -> var8.J(U, var17));
      }

      y("Trails", () -> L.j(var17.field_63078, U));
      y("Body Trails", () -> O.n(var17.field_63078, U));
      y("GhostEcho", () -> h.c(var17.field_63078));
      y("Comets", () -> VectorGeometrySupport320.i(U));
      y("HitZone", VectorGeometrySupport563::h);
      TargetAuraModule var9 = TargetAuraModule.p();
      if (var9 != null) {
         y("TargetAura", () -> var9.G(U));
      }

      y("Particles", () -> i.c(var17.field_63078, U, var0.frustum()));
      AmbientParticlesModule var10 = AmbientParticlesModule.q();
      if (var10 != null && var10.isOperational()) {
         y("Ambient Particles", () -> var10.r().G(var17.field_63078, U, var0.frustum()));
      }

      ChamsModule var11 = ChamsModule.K();
      if (var11 != null) {
         y("Chams", () -> var11.t(U));
      }

      ChinaHatModule var12 = ChinaHatModule.h();
      if (var12 != null) {
         y("ChinaHat", () -> var12.d(U));
      }

      WingsModule var13 = WingsModule.B();
      if (var13 != null) {
         y("Wings", () -> var13.d(U));
      }

      DamageMarkersModule var14 = DamageMarkersModule.g();
      if (var14 != null) {
         y("DamageMarkers", () -> var14.k(var17));
      }

      WorldLyricsModule var15 = WorldLyricsModule.k();
      if (var15 != null) {
         y("WorldLyrics", () -> var15.Y(var17));
      }

      K = null;
      SelfVisualsModule var16 = SelfVisualsModule.o();
      d = null;
      u = false;
      k = 0.0;
      if (var16 != null && var16.Q() && var16.T()) {
         y("SelfVisuals", () -> {
            K = RenderPipelineSupport415.i(class_310.method_1551().field_1724, U);
            d = !var16.s() ? null : (var16.A() == null ? RenderPipelineSupport415.Type_y.V : var16.A());
            S = var16.S();
            t = ClientData346.a;
            k = var16.d() && var16.j.getValue() ? var16.r.getValue() : 0.0;
            u = !(!var16.s() || !var16.z.getValue() || var16.d() && ClientSupport244.r == RenderPipelineSupport686.t.A);
         });
      }
   }

   public static boolean l() {
      return !c;
   }

   public static boolean L(class_10017 var0) {
      return K != null && d != null && g != null && g.field_61735.contains(var0);
   }

   public static void f() {
      MinecraftClientSupport353.X(BlackListClient.b().G().M());
      q = BlackListClient.b().G().M().stream().filter(var0 -> var0 instanceof VectorGeometrySupport744.m).map(var0 -> ((VectorGeometrySupport744.m)var0).placementHighlight()).toList();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
         JumpFXModule var1 = JumpFXModule.p();
         if (var1 != null && !var0.method_1493()) {
            var1.v();
         }

         if (!var0.method_1493()) {
            MinecraftClientSupport353.X(var0);
         }
      });
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)var0 -> {
         RenderPipelineSupport658.N();
         if (var0.field_1687 != N) {
            MinecraftClientSupport353.V();
            y("Scene resource cleanup", RenderSystemSupport425::Q);
            y("Refraction cleanup", RenderPipelineSupport411::H);
            RenderPipelineSupport497.o();
            MinecraftClientSupport432.c$asvoid();
            RenderPipelineSupport658.E();
            CrystalChamsModule var1 = CrystalChamsModule.X();
            if (var1 != null) {
               var1.g();
            }

            PetsModule var2 = PetsModule.F();
            if (var2 != null) {
               var2.p();
            }

            CryptoPetsModule var3 = CryptoPetsModule.M$asCryptoPetsModule();
            if (var3 != null) {
               var3.M$asvoid();
            }

            DamageMarkersModule var4 = DamageMarkersModule.g();
            if (var4 != null) {
               var4.H();
            }

            WorldLyricsModule var5 = WorldLyricsModule.k();
            if (var5 != null) {
               var5.y();
            }

            KillFXModule var6 = KillFXModule.y();
            if (var6 != null) {
               var6.w();
            }

            q.forEach(VectorGeometrySupport744::p);
            N = var0.field_1687;
            g = null;
            K = null;
            i.q();
            L.f();
            O.d$asvoid();
            h.e();
            VectorGeometrySupport320.Y();
            AmbientParticlesModule var7 = AmbientParticlesModule.q();
            if (var7 != null) {
               var7.a();
            }

            JumpFXModule var8 = JumpFXModule.p();
            if (var8 != null) {
               var8.w();
            }

            BlockOverlayModule var9 = BlockOverlayModule.Q();
            if (var9 != null) {
               var9.Z();
            }

            RenderPipelineSupport287.z();
            RenderPipelineSupport258.M();
            RenderPipelineSupport664.X();
            RenderPipelineSupport783.E();
            RenderPipelineSupport790.P();
            RenderPipelineSupport540.m();
            RenderPipelineSupport415.A();
            ChamsModule var10 = ChamsModule.K();
            if (var10 != null) {
               var10.n();
            }

            PlayerModelModule var11 = PlayerModelModule.h$asPlayerModelModule();
            if (var11 != null) {
               var11.B();
            }

            z = null;
            com.blacklistclient.GuiDrawingSupport518.q();
            com.blacklistclient.GuiDrawingSupport518.Y();
            ClientLog.v("Render", "World changed; transient effects cleared");
         }

         if (!var0.method_1493()) {
            ClientSupport628.q();
            h.D();
            i.o(1.0, (var1x, var2x) -> VectorGeometrySupport447.c(var0.field_1687, var1x, var2x));
            L.b();
            O.n();
            KillFXModule var12 = KillFXModule.y();
            if (var12 != null) {
               y("KillFX", () -> var12.j$asvoid());
            }
         }
      });
      WorldRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((AfterBlockOutlineExtraction)(var0, var1) -> {
         BlockOverlayModule var2 = BlockOverlayModule.Q();
         if (var2 != null) {
            var2.b(var0, var1);
         }
      });
      WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((BeforeBlockOutline)(var0, var1) -> {
         BlockOverlayModule var2 = BlockOverlayModule.Q();
         return var2 == null || BinaryBufferSupport771.E$asboolean() || !var2.n(var1.comp_4932(), var0.worldState());
      });
      WorldRenderEvents.END_EXTRACTION.register(RenderSystemSupport765::U);
      WorldRenderEvents.BEFORE_ENTITIES.register((BeforeEntities)var0 -> BinaryBufferSupport771.I());
      WorldRenderEvents.BEFORE_TRANSLUCENT.register((BeforeTranslucent)var0 -> BinaryBufferSupport771.i(() -> X(var0)));
      WorldRenderEvents.END_MAIN.register((EndMain)var0 -> BinaryBufferSupport771.o(var0, () -> B(var0)));
      RenderPipelineSupport664.O();
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> {
         BinaryBufferSupport771.H();
         MinecraftClientSupport353.V();
         y("Scene resource cleanup", RenderSystemSupport425::Q);
         y("Refraction cleanup", RenderPipelineSupport411::H);
         RenderPipelineSupport497.o();
         RenderPipelineSupport658.E();
         DamageMarkersModule var1 = DamageMarkersModule.g();
         if (var1 != null) {
            var1.H();
         }

         WorldLyricsModule var2 = WorldLyricsModule.k();
         if (var2 != null) {
            var2.C();
         }

         KillFXModule var3 = KillFXModule.y();
         if (var3 != null) {
            var3.w();
         }

         q.forEach(VectorGeometrySupport744::p);
         RenderPipelineSupport686.b();
         RenderPipelineSupport540.m();
         RenderPipelineSupport664.X();
         RenderPipelineSupport783.E();
         RenderPipelineSupport790.P();
         ChamsModule var4 = ChamsModule.K();
         if (var4 != null) {
            var4.n();
         }

         h.e();
         VectorGeometrySupport320.Y();
         AmbientParticlesModule var5 = AmbientParticlesModule.q();
         if (var5 != null) {
            var5.a();
         }

         JumpFXModule var6 = JumpFXModule.p();
         if (var6 != null) {
            var6.w();
         }

         BlockOverlayModule var7 = BlockOverlayModule.Q();
         if (var7 != null) {
            var7.Z();
         }

         LineGlyphsModule var8 = LineGlyphsModule.a();
         if (var8 != null) {
            var8.s();
         }

         PearlParticlesModule var9 = PearlParticlesModule.U();
         if (var9 != null) {
            var9.R();
         }

         SkyShaderModule var10 = SkyShaderModule.y();
         if (var10 != null) {
            var10.w();
         }

         SnowGroundModule var11 = SnowGroundModule.R();
         if (var11 != null) {
            var11.L();
         }

         RenderPipelineSupport555.y();
         RenderPipelineSupport693.d();
         RenderPipelineSupport691.S();
         GuiCloseSnapshotEffect.v();
         if (M != null) {
            M.close();
         }
      });
      ClientLog.G("Render", "Shared effects initialized; depth-tested ribbons, particle pool, bloom and blur");
   }

   public static void P(class_1309 var0) {
      t(var0);
      HitFXModule var1 = HitFXModule.getInstance();
      if (var1 != null && var1.isOperational()) {
         var1.u(var0);
      }
   }

   public static void t(class_1309 var0) {
      z = var0;
      f = ClientSupport628.K();
   }

   public static class_1309 X() {
      return z != null && z.method_5805() && z.method_73183() == class_310.method_1551().field_1687 && ClientSupport628.K() - f < 3.0 ? z : null;
   }

   private static void H() {
      RenderSystemSupport425.x();
      RenderPipelineSupport411.v();
      if (j != RenderPipelineSupport686.g) {
         j = RenderPipelineSupport686.g;
         RenderPipelineSupport350.a(RenderPipelineSupport350.L);
         WorldEffectRenderer.L();
      }
   }

   private static void X(WorldRenderContext var0) {
      if (j != RenderPipelineSupport686.g) {
         c = false;
      }

      if (!c && var0.matrices() != null && var0.worldState() == g) {
         if (class_310.method_1551().field_1687 != null) {
            if (M == null) {
               M = new RenderSystemSupport304();
            }

            GpuTextureView var1 = RenderSystem.outputColorTextureOverride;
            GpuTextureView var2 = RenderSystem.outputDepthTextureOverride;
            String var3 = "shader initialization before translucent terrain";

            try {
               H();
               B = true;
               class_10017 var4 = K;
               var3 = "SelfVisuals outline mask / player material before translucent terrain";
               m(var0, var4);
               var3 = "Comets before translucent terrain";
               WorldEffectRenderer var5 = new WorldEffectRenderer(var0.matrices(), M, var0.worldState().field_63082);
               v("Comets", var5, () -> {
                  VectorGeometrySupport320.p(var5, false);
                  M.P();
               });
               RenderSystemSupport425.G();
               RenderSystemSupport425.c();
               if (var4 != null && u || VectorGeometrySupport320.C()) {
                  RenderSystemSupport425.S();
               }
            } catch (RuntimeException var9) {
               c = true;
               ClientLog.u("Render", "VisualRuntime stage=" + var3 + "; output attachments restored; retry on resource reload", var9);
            } finally {
               RenderSystem.outputColorTextureOverride = var1;
               RenderSystem.outputDepthTextureOverride = var2;
            }
         }
      }
   }

   private static void m(WorldRenderContext var0, class_10017 var1) {
      if (var1 != null && !Boolean.valueOf(B).equals(a)) {
         a = B;
         if (B) {
            ClientLog.G("SelfVisuals", "Drawing before translucent terrain; glass, water and ice blend over the player");
         } else {
            ClientLog.L("SelfVisuals", "Hook before translucent terrain did not run; drawing at END_MAIN, where glass hides the player");
         }
      }

      y("SelfVisuals outline", () -> RenderPipelineSupport783.I(var0.matrices(), var1));
      if (var1 != null && d == RenderPipelineSupport415.Type_y.D && k > 0.0 && ClientData274.s()) {
         y("Liquid Glass refraction", () -> RenderPipelineSupport411.b("Liquid Glass", () -> {
            try {
               RenderPipelineSupport415.o(var1, var0.matrices(), M, RenderPipelineSupport415.Type_y.C, -1, S, true, false);
               M.P();
            } finally {
               M.j();
            }
         }, k));
      }

      if (var1 != null && d != null && (d != RenderPipelineSupport415.Type_y.D || ClientData274.s())) {
         y("SelfVisuals", () -> {
            long var2 = ClientSupport277.X();
            RenderPipelineSupport415.x(var1, var0.matrices(), M, d, t, S, true);
            M.P();
            RenderSystemSupport425.G();
            RenderSystemSupport425.c();
            ClientSupport277.w("SelfVisuals body material", var2);
         });
      }
   }

   private static void B(WorldRenderContext var0) {
      if (j != RenderPipelineSupport686.g) {
         c = false;
      }

      if (!c && var0.matrices() != null && var0.worldState() == g) {
         class_310 var1 = class_310.method_1551();
         if (var1.field_1687 != null) {
            if (M == null) {
               M = new RenderSystemSupport304();
            }

            GpuTextureView var2 = RenderSystem.outputColorTextureOverride;
            GpuTextureView var3 = RenderSystem.outputDepthTextureOverride;
            String var4 = "shader initialization";

            try {
               if (B) {
                  RenderSystemSupport425.G();
                  RenderSystemSupport425.c();
               } else {
                  H();
               }

               float var5 = U;
               WorldEffectRenderer var6 = new WorldEffectRenderer(var0.matrices(), M, var0.worldState().field_63082);
               var4 = "Wings Ender Dragon opaque pass";
               WingsModule var7 = WingsModule.B();
               if (var7 != null && var7.isOperational() && var7.j()) {
                  y("Wings", () -> {
                     if (var7.L(var0.matrices(), M)) {
                        M.P();
                        RenderSystemSupport425.G();
                        RenderSystemSupport425.c();
                     }
                  });
               }

               AmbientParticlesModule var8 = AmbientParticlesModule.q();
               int var9 = var8 != null && var8.isOperational() && !w.contains("Ambient Particles") ? 1 : 0;
               RenderPipelineSupport540.s(!w.contains("Particles") && i.A() || var9 != 0 && var8.r().y() || MinecraftClientSupport353.s());
               var4 = "Particles/Trails/Body Trails/TargetAura/GhostEcho/Comets/HitZone/BlockOverlay base geometry";
               o(var0, var6, var5, false);
               PlayerModelModule var10 = PlayerModelModule.h$asPlayerModelModule();
               if (var10 != null) {
                  y("PlayerModel", () -> var10.J(var0.matrices(), M));
               }

               OrderDropperModule var11 = OrderDropperModule.I$asOrderDropperModule();
               if (var11 != null) {
                  y("Order Dropper", () -> var11.M(var0.matrices(), M, var0.worldState().field_63082.field_63078));
               }

               M.P();
               RenderSystemSupport425.G();
               RenderSystemSupport425.c();
               var4 = "Chams nearest-surface gradient silhouette";
               ChamsModule var12 = ChamsModule.K();
               if (var12 != null) {
                  y("Chams", () -> BinaryBufferSupport771.D(() -> var12.N(var0.matrices(), M, var5)));
               }

               class_10017 var13 = K;
               var4 = "SelfVisuals outline mask / player material";
               if (!B) {
                  m(var0, var13);
               }

               TargetAuraModule var14 = TargetAuraModule.p();
               DamageMarkersModule var15 = DamageMarkersModule.g();
               if (var15 != null) {
                  y("DamageMarkers", () -> var15.N(var0.matrices(), var0.worldState().field_63082));
               }

               WorldLyricsModule var16 = WorldLyricsModule.k();
               if (var16 != null) {
                  y("WorldLyrics", () -> var16.p(var0.matrices(), var0.worldState().field_63082, false));
               }

               JumpFXModule var17 = JumpFXModule.p();
               BlockOverlayModule var18 = BlockOverlayModule.Q();
               KillFXModule var19 = KillFXModule.y();
               var4 = "ChinaHat after player materials";
               ChinaHatModule var20 = ChinaHatModule.h();
               if (var20 != null) {
                  y("ChinaHat", () -> {
                     var20.R(var6, var5);
                     M.P();
                  });
               }

               var4 = "Wings after player materials";
               if (var7 != null && var7.isOperational() && !var7.j()) {
                  v("Wings", var6, () -> var7.C(var6, M));
               }

               class_276 var21 = !MinecraftClientSupport353.p()
                     && !E(ClientSupport628.x())
                     && (w.contains("Particles") || !i.o())
                     && (var9 == 0 || !var8.r().f())
                     && (w.contains("Trails") || !L.x())
                     && (w.contains("Body Trails") || !O.U())
                     && (w.contains("BlockOverlay") || var18 == null || !var18.i(var0.worldState()))
                     && !q.stream().anyMatch(var1x -> !w.contains(var1x.V()) && var1x.b(var0.worldState()))
                     && (w.contains("Comets") || !VectorGeometrySupport320.C())
                     && (w.contains("JumpFX") || var17 == null || !var17.n())
                     && (w.contains("KillFX") || var19 == null || !var19.E())
                     && (w.contains("HitZone") || !VectorGeometrySupport563.v())
                     && (w.contains("GhostEcho") || !h.h())
                     && (w.contains("TargetAura") || var14 == null || !var14.z())
                     && (w.contains("SelfVisuals") || var13 == null || !u || !U("SelfVisuals bloom"))
                     && (w.contains("Wings") || var7 == null || !var7.k())
                     && (w.contains("ChinaHat") || var20 == null || !var20.p())
                     && (w.contains("WorldLyrics") || var16 == null || !var16.S())
                  ? null
                  : RenderPipelineSupport686.m$asclass_276();
               var4 = "explicit bloom mask / composite";
               if (var21 != null) {
                  RenderSystem.outputColorTextureOverride = var21.method_71639();
                  RenderSystem.outputDepthTextureOverride = var21.method_71640();
                  o(var0, var6, var5, true);
                  if (var16 != null && var16.S()) {
                     y("WorldLyrics", () -> var16.p(var0.matrices(), var0.worldState().field_63082, true));
                  }

                  if (var7 != null && var7.k()) {
                     v("Wings", var6, () -> var7.i(var6, M));
                  }

                  if (var20 != null && !w.contains("ChinaHat") && var20.p()) {
                     y("ChinaHat", () -> var20.A(var6, M));
                  }

                  GpuTextureView var22 = B ? RenderSystemSupport425.K() : null;
                  if (var22 != null) {
                     RenderSystem.outputDepthTextureOverride = var22;
                  }

                  if (B) {
                     v("Comets", var6, () -> {
                        VectorGeometrySupport320.p(var6, true);
                        M.P();
                     });
                  }

                  if (var13 != null && u) {
                     y("SelfVisuals bloom", () -> {
                        RenderPipelineSupport415.o(var13, var0.matrices(), M, d == RenderPipelineSupport415.Type_y.D ? RenderPipelineSupport415.Type_y.w : d, t, d == RenderPipelineSupport415.Type_y.D ? S * 0.25 : 0.25, true, false);
                        M.P();
                     });
                  }

                  RenderSystem.outputColorTextureOverride = var2;
                  RenderSystem.outputDepthTextureOverride = var3;
                  RenderPipelineSupport686.s();
               }
            } catch (RuntimeException var28) {
               c = true;
               ClientLog.u("Render", "VisualRuntime stage=" + var4 + "; output attachments restored; retry on resource reload", var28);
            } finally {
               RenderSystem.outputColorTextureOverride = var2;
               RenderSystem.outputDepthTextureOverride = var3;
               DamageMarkersModule var24 = DamageMarkersModule.g();
               if (var24 != null) {
                  var24.R();
               }

               WorldLyricsModule var25 = WorldLyricsModule.k();
               if (var25 != null) {
                  var25.n();
               }

               if (M != null) {
                  M.W();
               }

               y("Refraction cleanup", RenderPipelineSupport411::z);
               y("Scene resource cleanup", RenderSystemSupport425::releaseUnused);
            }
         }
      }
   }

   public static void G(class_332 var0) {
      if (l()) {
         PetsModule var1 = PetsModule.F();
         if (var1 != null) {
            y("Pets", () -> var1.i(var0));
         }
      }
   }

   private static boolean E(double var0) {
      LineGlyphsModule var2 = LineGlyphsModule.a();
      PearlParticlesModule var3 = PearlParticlesModule.U();
      CrystalChamsModule var4 = CrystalChamsModule.X();
      PetsModule var5 = PetsModule.F();
      CryptoPetsModule var6 = CryptoPetsModule.M$asCryptoPetsModule();
      return !w.contains("Pets") && var5 != null && var5.D$asboolean()
         || !w.contains("CryptoPets") && var6 != null && var6.r()
         || !w.contains("CrystalChams") && var4 != null && var4.U()
         || !w.contains("LineGlyphs") && var2 != null && var2.D(var0)
         || !w.contains("PearlParticles") && var3 != null && var3.l(var0);
   }

   private static void o(WorldRenderContext var0, WorldEffectRenderer var1, float var2, boolean var3) {
      RenderSystemSupport304 var4 = M;
      MinecraftClientSupport353.r(var1, var3);

      for (VectorGeometrySupport744 var6 : q) {
         v(var6.V(), var1, () -> var6.G(var1, var3, var0.worldState()));
      }

      SnowGroundModule var16 = SnowGroundModule.R();
      if (!var3 && var16 != null) {
         v("SnowGround", var1, () -> var16.E(var1));
      }

      CrystalChamsModule var17 = CrystalChamsModule.X();
      if (var17 != null) {
         v("CrystalChams", var1, () -> var17.u(var1, var3));
      }

      PetsModule var7 = PetsModule.F();
      if (var7 != null) {
         v("Pets", var1, () -> var7.p(var1, var3));
      }

      CryptoPetsModule var8 = CryptoPetsModule.M$asCryptoPetsModule();
      if (var8 != null) {
         v("CryptoPets", var1, () -> var8.m(var1, var3));
      }

      v("EmoteProps", var1, () -> RenderPipelineSupport472.j(var1, var3));
      v("Particles", var1, () -> i.v(var1, var0.worldState().field_63082.field_63078, var2, var3));
      v("Trails", var1, () -> L.t(var1, var2, var3));
      v("Body Trails", var1, () -> O.l(var1, var3));
      if (!B) {
         v("Comets", var1, () -> VectorGeometrySupport320.p(var1, var3));
      }

      AmbientParticlesModule var9 = AmbientParticlesModule.q();
      if (var9 != null && var9.isOperational()) {
         v("Ambient Particles", var1, () -> var9.r().E(var1, var0.worldState().field_63082.field_63078, var2, var3));
      }

      JumpFXModule var10 = JumpFXModule.p();
      if (var10 != null) {
         v("JumpFX", var1, () -> var10.Y(var1, var3));
      }

      KillFXModule var11 = KillFXModule.y();
      if (var11 != null) {
         v("KillFX", var1, () -> var11.E(var1, var0.matrices(), var4, var3));
      }

      BlockOverlayModule var12 = BlockOverlayModule.Q();
      if (var12 != null) {
         v("BlockOverlay", var1, () -> var12.E(var1, var3, var0.worldState()));
      }

      v("HitZone", var1, () -> VectorGeometrySupport563.b(var1, var3));
      TargetAuraModule var13 = TargetAuraModule.p();
      if (var13 != null) {
         v("TargetAura", var1, () -> var13.G(var1, var2, var3));
      }

      v("GhostEcho", var1, () -> h.I(var0.matrices(), var4, var3));
      LineGlyphsModule var14 = LineGlyphsModule.a();
      if (var14 != null) {
         y("LineGlyphs", () -> var14.d(var0.matrices(), var4, var0.worldState().field_63082, ClientSupport628.x(), var3));
      }

      PearlParticlesModule var15 = PearlParticlesModule.U();
      if (var15 != null) {
         y("PearlParticles", () -> var15.L(var0.matrices(), var4, var0.worldState().field_63082, ClientSupport628.x(), var3));
      }

      y("Shared geometry", var4::P);
   }
}
