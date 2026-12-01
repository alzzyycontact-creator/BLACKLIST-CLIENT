package com.blacklistclient.module;

import com.blacklistclient.KillEffectRenderer;
import com.blacklistclient.ClientSupport277;
import com.blacklistclient.RenderSystemSupport304;
import com.blacklistclient.ClientData346;
import com.blacklistclient.WorldEffectRenderer;
import com.blacklistclient.VectorGeometrySupport389;
import com.blacklistclient.RenderPipelineSupport415;
import com.blacklistclient.VectorGeometrySupport447;
import com.blacklistclient.RenderPipelineSupport466;
import com.blacklistclient.RenderPipelineSupport491;
import com.blacklistclient.VectorGeometrySupport506;
import com.blacklistclient.ClientLog;
import com.blacklistclient.VectorGeometrySupport626;
import com.blacklistclient.ClientSupport628;
import com.blacklistclient.RenderPipelineSupport686;
import com.blacklistclient.KillEffectState;
import com.blacklistclient.RenderSystemSupport765;
import com.blacklistclient.VectorGeometrySupport819;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_12075;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2663;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_7920;
import net.minecraft.class_8143;
import org.joml.Vector3f;

public final class KillFXModule extends Module {
   public static final int X = 4;
   public static final double s = 0.45;
   private static KillFXModule Q;
   private final ChoiceSetting Y = this.addSetting(
      new ChoiceSetting(
         "Style",
         "Choose a finisher or vary each kill",
         "Random",
         "Random",
         "Execution",
         "Singularity",
         "Soul Pyre",
         "BlackList",
         "Tung Tung",
         "Tung Tung Floss",
         "Sakura",
         "Shatter",
         "Rug Pull"
      )
   );
   private final ChoiceSetting Z = this.addSetting(new ChoiceSetting("Colors", "Authored palettes, your theme or custom colors", "Style", "Style", "Theme", "Custom"));
   private final ClientSupport572 m = this.addSetting(new ClientSupport572("Primary Color", "Main energy color", -10101505));
   private final ClientSupport572 D = this.addSetting(new ClientSupport572("Secondary Color", "Trail and impact color", -32547));
   private final BooleanSetting u = this.addSetting(new BooleanSetting("Bloom", "Use the shared world bloom pass", true));
   private final BooleanSetting t = this.addSetting(new BooleanSetting("Sound", "Local windup and finishing cues", true));
   private final NumericSetting r = this.addSetting(new NumericSetting("Volume", "Local sound volume", 0.55, 0.0, 1.0, 0.05));
   private final NumericSetting S = this.addSetting(new NumericSetting("Render Distance", "Maximum distance in blocks", 48.0, 8.0, 64.0, 4.0));
   private final com.blacklistclient.ClientSupport640 p = new com.blacklistclient.ClientSupport640();
   private final VectorGeometrySupport626 j = new VectorGeometrySupport626();
   private final ArrayList<KillFXModule.Type_d> d = new ArrayList<>();
   private List<KillFXModule.x> o = List.of();
   private Object a;
   private Object R;
   private int f = -1;
   private int J = -1;
   private long i;
   private class_243 g;
   private RenderPipelineSupport466 K;
   private class_12075 h;
   private static final RenderStateDataKey<KillFXModule.Type_p> b = RenderStateDataKey.create(() -> "BlackList KillFX confirmed victim");

   public KillFXModule() {
      super("KillFX", "Play cinematic finishers when a player you damaged dies", Category.VISUALS, -1);
      Q = this;
      this.m.O(() -> this.Z.G("Custom"));
      this.D.O(() -> this.Z.G("Custom"));
      this.r.O(() -> this.t.getValue());
      this.Y.a(var1 -> {
         this.w();
         ClientLog.G("KillFX", "Style changed: {}; active finishers cleared", var1);
      });
   }

   public static KillFXModule y() {
      return Q;
   }

   public List<Setting<?>> t() {
      return List.of(this.Y, this.Z, this.m, this.D);
   }

   public Setting<?> b() {
      return this.Y;
   }

   public List<Setting<?>> H() {
      return List.of(this.u, this.t, this.r);
   }

   public List<Setting<?>> x$asList() {
      return List.of(this.S);
   }

   public String j$asString() {
      return switch ((String)this.Y.getValue()) {
         case "Execution" -> "Lifts the victim into a double helix, slices the body and drops the skinned pieces onto terrain.";
         case "Singularity" -> "Twists the body into a collapsing star vortex, then releases a sharp ring of light.";
         case "Soul Pyre" -> "Burns the skin away in glowing fragments while spiralling soul embers rise from the body.";
         case "BlackList" -> "Frames a glowing BL emblem with six floating skinned parts facing your view.";
         case "Tung Tung" -> "Summons a towering Tung Tung Sahur, who raises his wooden bat and slams the victim to the ground.";
         case "Tung Tung Floss" -> "Sahur crouches, jumps onto the fallen player and dances the Floss with swinging arms and counter-swaying hips.";
         case "Sakura" -> "A petal shockwave drops the victim, the body blooms into a swirling sphere under a pillar of light, then bursts and settles into a glowing yin-yang seal.";
         case "Shatter" -> "Frost climbs the frozen victim and cracks of light spread before the body shatters into ice shards and tumbling pieces that melt away.";
         case "Rug Pull" -> "A trading chart pumps from $0 to $1,000 beside the victim, then a red candle crashes through the floor, the rug is yanked away and the profit drops to -$67,000 while a headline falls from the sky and floats in front of the chart.";
         default -> "Varies between all finishers without repeating the last animation.";
      };
   }

   @Override
   public void onEnable() {
      this.w();
      ClientLog.G("KillFX", "Enabled: {}; server death events only, four playing finishers maximum", this.Y.getValue());
   }

   @Override
   public void onDisable() {
      this.w();
   }

   public void w() {
      this.p.E();
      this.d.clear();
      this.o = List.of();
      this.j.l();
      if (this.K != null) {
         this.K.close();
         this.K = null;
      }

      this.h = null;
      this.a = this.R = null;
      this.g = null;
      this.f = -1;
   }

   private boolean l() {
      class_310 var1 = getMc();
      if (this.isRuntimeActive() && var1.field_1687 != null && var1.field_1724 != null) {
         if (this.a != var1.field_1687
            || this.R != var1.field_1724
            || this.f != RenderPipelineSupport686.g
            || this.g != null && this.g.method_1025(var1.field_1724.method_73189()) > 256.0) {
            this.w();
            this.a = var1.field_1687;
            this.R = var1.field_1724;
            this.f = RenderPipelineSupport686.g;
         }

         this.g = var1.field_1724.method_73189();
         return true;
      } else {
         this.w();
         return false;
      }
   }

   public void a(class_8143 var1) {
      if (this.isEnabled()) {
         if (this.l()) {
            class_310 var2 = getMc();
            class_1297 var3 = var2.field_1687.method_8469(var1.comp_1267());
            if (var3 instanceof class_1657 && var3 != var2.field_1724) {
               this.p.u(var3, var1.comp_1269() == var2.field_1724.method_5628(), ClientSupport628.K());
            }
         }
      }
   }

   public void t(class_2663 var1) {
      if (this.isEnabled()) {
         if (this.l()) {
            class_310 var2 = getMc();
            if (var1.method_11469(var2.field_1687) instanceof class_742 var4 && var4 != var2.field_1724) {
               if (var1.method_11470() == 35) {
                  this.p.y(var4);
                  this.d.removeIf(var1x -> var1x.B == var4);
                  this.o = this.o.stream().filter(var1x -> var1x.owner.B != var4).toList();
               } else if (var1.method_11470() == 3 && this.p.M(var4, ClientSupport628.K())) {
                  if (!(var4.method_73189().method_1025(var2.field_1724.method_73189()) > this.S.getValue() * this.S.getValue())) {
                     double var5 = ClientSupport628.K();
                     KillEffectState.w var7 = this.x$asu8_w();
                     int var8 = var7 == KillEffectState.w.I ? -19633 : (var7 == KillEffectState.w.R ? -5144321 : -10101505);
                     int var9 = var7 == KillEffectState.w.I ? -8915729 : (var7 == KillEffectState.w.R ? -8328705 : -32547);
                     if (var7 == KillEffectState.w.Y) {
                        var8 = -8474625;
                        var9 = -1444097;
                     }

                     if (var7 == KillEffectState.w.e || var7 == KillEffectState.w.K) {
                        var8 = -18594;
                        var9 = -5188;
                     }

                     if (var7 == KillEffectState.w.y) {
                        var8 = -22842;
                        var9 = -3337;
                     }

                     if (var7 == KillEffectState.w.v) {
                        var8 = -7938817;
                        var9 = -1114881;
                     }

                     if (var7 == KillEffectState.w.G) {
                        var8 = -13242230;
                        var9 = -50360;
                     }

                     if (this.Z.G("Custom")) {
                        var8 = this.m.getValue();
                        var9 = this.D.getValue();
                     } else if (this.Z.G("Theme")) {
                        var8 = ClientData346.a;
                        var9 = ClientData346.f;
                     }

                     long var10 = var4.method_5667().getMostSignificantBits() ^ var4.method_5667().getLeastSignificantBits() ^ ++this.i;
                     double var12 = Math.toRadians(var4.field_6283);
                     KillEffectState var14 = new KillEffectState(var7, var4.method_73189(), var12, var5, var10, var4.method_52814().comp_1629() == class_7920.field_41122);
                     List<com.blacklistclient.module.KillFXModule.Type_d> var15 = this.d.stream().filter(var0 -> !var0.J()).toList();
                     if (var15.size() >= 4) {
                        ((KillFXModule.Type_d)var15.getFirst()).K(var5);
                        ClientLog.v("KillFX", "Finisher limit reached; retiring the oldest ({}) over {}s", ((KillFXModule.Type_d)var15.getFirst()).a.q, 0.45);
                     }

                     while (this.d.size() >= 8) {
                        this.d.removeFirst();
                     }

                     KillFXModule.Type_d var16 = new KillFXModule.Type_d(var4, var14, var8, var9, this.u.getValue(), this.t.getValue(), this.r.getValue());
                     this.d.add(var16);
                     this.N(
                        var16,
                        var7 == KillEffectState.w.I
                           ? class_3417.field_15013
                           : (
                              var7 == KillEffectState.w.y
                                 ? class_3417.field_42556
                                 : (
                                    var7 == KillEffectState.w.v
                                       ? class_3417.field_27853
                                       : (
                                          var7 == KillEffectState.w.G
                                             ? (class_3414)class_3417.field_14725.comp_349()
                                             : (var7 == KillEffectState.w.K ? class_3417.field_14706 : (var7 == KillEffectState.w.e ? class_3417.field_14649 : class_3417.field_43154))
                                       )
                                 )
                           ),
                        0.8F
                     );
                     ClientLog.v("KillFX", "Confirmed player death: id={}, style={}, source=recent observed server damage", var4.method_5628(), var7);
                  }
               }
            }
         }
      }
   }

   private KillEffectState.w x$asu8_w() {
      if (!this.Y.G("Random")) {
         return switch ((String)this.Y.getValue()) {
            case "Execution" -> KillEffectState.w.H;
            case "Singularity" -> KillEffectState.w.R;
            case "BlackList" -> KillEffectState.w.Y;
            case "Tung Tung" -> KillEffectState.w.e;
            case "Tung Tung Floss" -> KillEffectState.w.K;
            case "Sakura" -> KillEffectState.w.y;
            case "Shatter" -> KillEffectState.w.v;
            case "Rug Pull" -> KillEffectState.w.G;
            default -> KillEffectState.w.I;
         };
      } else {
         int var1 = KillEffectState.w.values().length;
         int var2 = Math.floorMod(this.i * 31L + Double.doubleToLongBits(ClientSupport628.K()), var1);
         if (var2 == this.J) {
            var2 = (var2 + 1) % var1;
         }

         this.J = var2;
         return KillEffectState.w.values()[var2];
      }
   }

   public void j$asvoid() {
      if (this.isEnabled()) {
         if (this.l()) {
            class_310 var1 = getMc();
            double var2 = ClientSupport628.K();
            this.p.I(var2, var1x -> var1x instanceof class_1297 var2x && !var2x.method_31481() && var2x.method_73183() == var1.field_1687);
            this.d.removeIf(var2x -> var2x.a.X(var2) || var2x.J() && var2 - var2x.q >= 0.45);

            for (KillFXModule.Type_d var5 : this.d) {
               if (var5.p && !var5.B.method_31481() && var5.B.method_5805() && !var5.J()) {
                  var5.K(var2);
                  ClientLog.v("KillFX", "Victim id={} alive again; retiring its {} finisher", var5.B.method_5628(), var5.a.q);
               }

               var5.p = (var5.p | !var5.B.method_5805());
               var5.a.t(var2, (var1x, var2x) -> VectorGeometrySupport447.c(var1.field_1687, var1x, var2x));
               KillFXModule.Type_t[] var6 = v(var5.a.q);

               while (var5.i < var6.length && var2 - var5.a.l >= var6[var5.i].time()) {
                  KillFXModule.Type_t var7 = var6[var5.i++];
                  var5.b = true;
                  if (!var5.J()) {
                     this.N(var5, var7.event(), var7.pitch());
                  }
               }
            }
         }
      }
   }

   private static KillFXModule.Type_t[] v(KillEffectState.w var0) {
      return switch (var0) {
         case H -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(0.85, (class_3414)class_3417.field_14896.comp_349(), 1.25F)};
         case R -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(1.9, (class_3414)class_3417.field_23117.comp_349(), 1.25F)};
         case K -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(1.62, class_3417.field_14794, 1.25F)};
         case e -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(1.56, class_3417.field_14833, 1.25F)};
         case Y -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(1.85, class_3417.field_43154, 1.25F)};
         case I -> new KillFXModule.Type_t[]{new KillFXModule.Type_t(1.25, class_3417.field_19344, 1.25F)};
         case y -> new KillFXModule.Type_t[]{
            new KillFXModule.Type_t(1.0, class_3417.field_14703, 1.4F),
            new KillFXModule.Type_t(3.2, (class_3414)class_3417.field_49049.comp_349(), 1.1F),
            new KillFXModule.Type_t(5.0, class_3417.field_26980, 0.9F)
         };
         case v -> new KillFXModule.Type_t[]{
            new KillFXModule.Type_t(0.95, class_3417.field_26980, 1.6F),
            new KillFXModule.Type_t(1.32, class_3417.field_15081, 0.75F),
            new KillFXModule.Type_t(1.87, class_3417.field_26943, 1.3F)
         };
         case G -> new KillFXModule.Type_t[]{
            new KillFXModule.Type_t(0.7, (class_3414)class_3417.field_14725.comp_349(), 0.75F),
            new KillFXModule.Type_t(1.1, (class_3414)class_3417.field_14725.comp_349(), 0.9F),
            new KillFXModule.Type_t(1.45, (class_3414)class_3417.field_14725.comp_349(), 1.05F),
            new KillFXModule.Type_t(1.75, (class_3414)class_3417.field_14725.comp_349(), 1.25F),
            new KillFXModule.Type_t(2.0, (class_3414)class_3417.field_14725.comp_349(), 1.5F),
            new KillFXModule.Type_t(2.3, class_3417.field_14627, 1.6F),
            new KillFXModule.Type_t(2.6, (class_3414)class_3417.field_14624.comp_349(), 0.5F),
            new KillFXModule.Type_t(2.64, (class_3414)class_3417.field_18310.comp_349(), 0.5F),
            new KillFXModule.Type_t(2.82, class_3417.field_49924, 0.8F),
            new KillFXModule.Type_t(3.25, class_3417.field_15008, 0.85F)
         };
      };
   }

   private void N(KillFXModule.Type_d var1, class_3414 var2, float var3) {
      if (var1.Z && !(var1.w <= 0.0) && getMc().field_1687 != null) {
         class_243 var4 = var1.a.z;
         float var10006 = (float)var1.w;
         getMc().field_1687.method_8486(var4.field_1352, var4.field_1351, var4.field_1350, var2, class_3419.field_15248, var10006, var3, false);
      }
   }

   public void j(class_12075 var1) {
      if (this.isEnabled()) {
         class_243 var2 = var1.field_63078;
         if (this.K != null) {
            this.K.i();
         }

         this.h = null;
         this.o = List.of();
         if (this.l() && !this.d.isEmpty()) {
            ArrayList<com.blacklistclient.RenderPipelineSupport466.u> var3 = new ArrayList<>();
            Vector3f var4 = var1.field_63081.transform(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f var5 = var1.field_63081.transform(new Vector3f(0.0F, 1.0F, 0.0F));
            class_243 var6 = new class_243(var4.x, var4.y, var4.z);
            class_243 var7 = new class_243(var5.x, var5.y, var5.z);
            this.j.t();
            ArrayList<com.blacklistclient.module.KillFXModule.x> var8 = new ArrayList<>();

            for (KillFXModule.Type_d var10 : this.d) {
               if (!(var10.a.z.method_1025(var2) > this.S.getValue() * this.S.getValue())) {
                  if (var10.z == null) {
                     if (!(RenderPipelineSupport415.i(var10.B, 1.0F) instanceof class_10055 var12)) {
                        ClientLog.O("KillFX", "Native avatar snapshot unavailable; leaving original corpse visible", null);
                        continue;
                     }

                     var10.z = var12;
                  }

                  double var20 = Math.max(0.0, ClientSupport628.x() - var10.a.l);
                  VectorGeometrySupport819.l var13 = var10.a.q == KillEffectState.w.Y ? VectorGeometrySupport819.U(VectorGeometrySupport819.h(var10.a, var20), var2, var6, var7) : (var10.a.E() != null ? var10.a.E().a(var2, ClientSupport628.x()) : VectorGeometrySupport819.G);
                  KillEffectState.s[] var14 = new KillEffectState.s[6];
                  double var15 = var10.S(ClientSupport628.x());
                  if (var10.a.E() != null) {
                     if (this.K == null) {
                        this.K = new RenderPipelineSupport466();
                     }

                     if (this.K.c()) {
                        try {
                           var10.a.E().h(var13, var20, var15, this.K::h, var3);
                        } catch (RuntimeException var19) {
                           ClientLog.O("KillFX", "Rug Pull chart labels failed; the chart continues without text", var19);
                        }
                     }
                  }

                  for (int var17 = 0; var17 < var14.length; var17++) {
                     KillEffectState.s var18 = var10.a.S(var17, var20, ClientSupport628.C(), var13);
                     var14[var17] = var15 >= 1.0
                        ? var18
                        : new KillEffectState.s(
                           var18.position(),
                           var18.rx(),
                           var18.ry(),
                           var18.rz(),
                           var18.scale(),
                           var18.alpha() * var15,
                           var18.dissolve(),
                           var18.landed(),
                           var18.orientation(),
                           var18.stretch()
                        );
                  }

                  VectorGeometrySupport506.Type_c var21 = null;
                  VectorGeometrySupport389.Type_j var22 = null;
                  if (var10.a.q == KillEffectState.w.e) {
                     RenderPipelineSupport491.g();
                     if (var10.N == null) {
                        var10.N = new VectorGeometrySupport506(RenderPipelineSupport491.S());
                        ClientLog.v("KillFX", "Tung Tung ready: shared Sahur mesh, height={} blocks, articulated bat strike at {}s", 3.6, 1.56);
                     }

                     var21 = var10.N.g(var10.a, var20, var2);
                  }

                  if (var10.a.q == KillEffectState.w.K) {
                     RenderPipelineSupport491.g();
                     if (var10.T == null) {
                        var10.T = new VectorGeometrySupport389(RenderPipelineSupport491.S());
                        ClientLog.v("KillFX", "Tung Tung Floss ready: articulated jump, landing at {}s, four Floss cycles, expiry={}s", 1.62, 7.5);
                     }

                     var22 = var10.T.a(var10.a, var20, var2);
                  }

                  var8.add(new KillFXModule.x(var10, var10.z, var14, var20, var2, var13, var21, var22, this.f, var15));
               }
            }

            this.o = List.copyOf(var8);
            if (this.K != null) {
               this.K.R(var3, var1);
               this.h = var1;
            }
         }
      }
   }

   public boolean u() {
      return !this.d.isEmpty();
   }

   public void H(class_1297 var1, class_10017 var2) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && var1.method_73183() == this.a) {
            for (KillFXModule.Type_d var4 : this.d) {
               if (var4.B == var1) {
                  ((net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState)(Object)var2).setData(b, new KillFXModule.Type_p(var1, this.a, this.f));
                  return;
               }
            }
         }
      }
   }

   public boolean B(class_10017 var1) {
      if (!this.isEnabled()) {
         return false;
      }

      if (this.isRuntimeActive() && RenderSystemSupport765.l() && RenderSystemSupport765.U("KillFX") && !RenderPipelineSupport415.a()) {
         KillFXModule.Type_p var2 = (KillFXModule.Type_p)((net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState)(Object)var1).getData(b);
         if (var2 != null && var2.world == getMc().field_1687 && var2.generation == RenderPipelineSupport686.g) {
            for (KillFXModule.x var4 : this.o) {
               if (var4.owner.B == var2.victim
                  && this.d.contains(var4.owner)
                  && var4.generation == var2.generation
                  && (var4.age < 0.25 || var1 instanceof class_10042 var5 && var5.field_53449 > 0.0F)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean E() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.o.stream().anyMatch(var0 -> var0.owner.h);
   }

   public void E(WorldEffectRenderer var1, class_4587 var2, RenderSystemSupport304 var3, boolean var4) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive()) {
            long var5 = ClientSupport277.X();

            try {
               for (KillFXModule.x var8 : this.o) {
                  if (var8.generation == RenderPipelineSupport686.g && (!var4 || var8.owner.h)) {
                     this.j.T(var8.skin, var8.owner.a, var8.parts, var8.camera, var2, var3, var8.owner.O, var4);
                     if (!var4 && var8.strike != null) {
                        RenderPipelineSupport491.L(var2, var3, var8.strike.transform(), var8.strike.vertices(), var8.strike.colors(), var8.strike.opacity() * var8.fade);
                     }

                     if (!var4 && var8.floss != null) {
                        RenderPipelineSupport491.L(var2, var3, var8.floss.transform(), var8.floss.vertices(), var8.floss.colors(), var8.floss.opacity() * var8.fade);
                     }

                     KillEffectRenderer.z(var1, var8.owner.a, var8.parts, var8.age, var8.owner.O, var8.owner.l, var4, var8.fade, var8.starPlane, var8.strike, var8.floss);
                  }
               }

               if (!var4 && this.K != null && this.h != null) {
                  this.K.A(var2, this.h, false, false, 1.0);
               }
            } finally {
               ClientSupport277.w("KillFX", var5);
            }
         }
      }
   }

   private static final class Type_d {
      final class_742 B;
      final KillEffectState a;
      final int O;
      final int l;
      final boolean h;
      final boolean Z;
      final double w;
      class_10055 z;
      VectorGeometrySupport506 N;
      VectorGeometrySupport389 T;
      boolean b;
      boolean p;
      int i;
      double q = Double.NaN;

      Type_d(class_742 var1, KillEffectState var2, int var3, int var4, boolean var5, boolean var6, double var7) {
         this.B = var1;
         this.a = var2;
         this.O = var3;
         this.l = var4;
         this.h = var5;
         this.Z = var6;
         this.w = var7;
      }

      boolean J() {
         return !Double.isNaN(this.q);
      }

      void K(double var1) {
         if (!this.J()) {
            this.q = var1;
         }
      }

      double S(double var1) {
         return this.J() ? 1.0 - KillEffectState.S((var1 - this.q) / 0.45) : 1.0;
      }
   }

   private record Type_p(Object victim, Object world, int generation) {
   }

   private record Type_t(double time, class_3414 event, float pitch) {
   }

   private record x(
      KillFXModule.Type_d owner, class_10055 skin, KillEffectState.s[] parts, double age, class_243 camera, VectorGeometrySupport819.l starPlane, VectorGeometrySupport506.Type_c strike, VectorGeometrySupport389.Type_j floss, int generation, double fade
   ) {
   }
}
