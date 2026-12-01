package com.blacklistclient.module;

import com.blacklistclient.JsonConfigurationSupport283;
import com.blacklistclient.RenderSystemSupport304;
import com.blacklistclient.ResourceLoadingSupport326;
import com.blacklistclient.ClientSupport391;
import com.blacklistclient.ClientSupport437;
import com.blacklistclient.RenderPipelineSupport491;
import com.blacklistclient.ClientContract604;
import com.blacklistclient.ClientLog;
import com.blacklistclient.ClientSupport635;
import com.blacklistclient.RenderPipelineSupport686;
import com.blacklistclient.VectorGeometrySupport776;
import com.blacklistclient.RenderPipelineSupport817;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_1306;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import org.joml.Matrix4f;

public final class PlayerModelModule extends Module {
   private static PlayerModelModule c;
   private final ChoiceSetting n = this.addSetting(
      O()
         ? new ChoiceSetting("Character", "Which character replaces your body", "Tung Tung Tung Sahur", "Tung Tung Tung Sahur", "Banana")
         : new ChoiceSetting("Character", "Which character replaces your body", "Tung Tung Tung Sahur", "Tung Tung Tung Sahur")
   );
   private final NumericSetting J = this.addSetting(new NumericSetting("Scale", "Visual character size", 1.0, 0.5, 2.0, 0.05));
   private final BooleanSetting s = this.addSetting(new BooleanSetting("Show Timing", "Show CPU model submission timing", false));
   private Object M;
   private Object k;
   private long S;
   private long i;
   private long z;
   private boolean v;
   private class_10042 Y;
   private int t = -1;
   private final Matrix4f H = new Matrix4f();
   private float x;
   private boolean G;
   private ClientSupport391 g;
   private ResourceLoadingSupport326 u;
   private final Matrix4f A = new Matrix4f();
   private final float[] E = new float[JsonConfigurationSupport283.w];
   private boolean B;

   public static boolean O() {
      return PlayerModelModule.class.getResource("/assets/blacklist-client/models/player/banana/mesh.bin") != null;
   }

   public PlayerModelModule() {
      super("Player Model", "Replace your rendered player with a character", Category.VISUALS, -1);
      c = this;
      this.n.a(var1 -> {
         this.B();
         ClientLog.v("PlayerModel", "Character changed to {}", var1);
      });
   }

   public static PlayerModelModule h$asPlayerModelModule() {
      return c;
   }

   public List<Setting<?>> f() {
      return List.of(this.n, this.J);
   }

   public List<Setting<?>> g() {
      return List.of(this.s);
   }

   private boolean q() {
      return "Banana".equals(this.n.getValue());
   }

   public boolean X$asboolean() {
      return !this.isEnabled() ? false : this.isRuntimeActive() && this.t != RenderPipelineSupport686.g && (this.q() ? RenderPipelineSupport817.m() && this.u != null : RenderPipelineSupport491.x());
   }

   public boolean g(class_10017 var1) {
      return !this.isEnabled() ? false : this.X$asboolean() && this.Y == var1;
   }

   public void S(class_10042 var1) {
      if (this.isEnabled()) {
         this.Y = var1;
      }
   }

   @Override
   public void onEnable() {
      this.B();

      try {
         this.h$asvoid();
      } catch (Exception var2) {
         ClientLog.u("PlayerModel", "Mesh stage failed; retaining native body", var2);
         this.setEnabled(false);
      }
   }

   private void h$asvoid() {
      if (this.q()) {
         RenderPipelineSupport817.g();
         if (this.u == null || this.u.R() != RenderPipelineSupport817.Y()) {
            this.u = new ResourceLoadingSupport326(RenderPipelineSupport817.Y());
         }

         ClientLog.v("PlayerModel", "Banana ready: {} triangles, {} vertices, scale={}", this.u.R().triangles(), this.u.R().vertices(), this.J.getValue());
      } else {
         RenderPipelineSupport491.H();
         if (this.g == null || this.g.a() != RenderPipelineSupport491.S()) {
            this.g = new ClientSupport391(RenderPipelineSupport491.S());
         }

         ClientLog.v("PlayerModel", "Sahur ready: walk rig, {} triangles, scale={}", this.g.Y().triangles(), this.J.getValue());
      }
   }

   @Override
   public void onDisable() {
      this.B();
   }

   public void B() {
      this.v = false;
      this.Y = null;
      this.M = this.k = null;
      this.z = this.i = 0L;
   }

   public void X$asvoid() {
      this.B();
      this.t = RenderPipelineSupport686.g;
   }

   public void w(float var1, class_243 var2) {
      if (this.isEnabled()) {
         this.v = false;
         if (this.isRuntimeActive() && this.isInGame() && this.t != RenderPipelineSupport686.g) {
            if (this.q() ? !RenderPipelineSupport817.m() || this.u == null || this.u.R() != RenderPipelineSupport817.Y() : !RenderPipelineSupport491.x() || this.g == null || this.g.a() != RenderPipelineSupport491.S()) {
               this.h$asvoid();
            }

            if (this.X$asboolean() && this.isInGame()) {
               class_746 var3 = mc.field_1724;
               if (this.M != var3 || this.k != mc.field_1687) {
                  class_10042 var4 = this.Y;
                  this.B();
                  this.Y = var4;
                  this.M = var3;
                  this.k = mc.field_1687;
               }

               if (!mc.field_1690.method_31044().method_31034() || VectorGeometrySupport776.d()) {
                  if (this.Y != null) {
                     this.x = this.J.getValue().floatValue();
                     this.G = var3.method_18276();
                     if (this.q()) {
                        this.u(var3, var1, var2);
                        this.v = true;
                     } else {
                        this.g.f(this.Y.field_53450, this.Y.field_53451);
                        ClientSupport437.Y(
                           this.H,
                           RenderPipelineSupport491.S(),
                           (float)(class_3532.method_16436(var1, var3.field_6038, var3.method_23317()) - var2.field_1352),
                           (float)(class_3532.method_16436(var1, var3.field_5971, var3.method_23318()) - var2.field_1351),
                           (float)(class_3532.method_16436(var1, var3.field_5989, var3.method_23321()) - var2.field_1350),
                           (float)Math.toRadians(Feature3DUIModule.n(var3, class_3532.method_17821(var1, var3.field_6220, var3.field_6283), var1)),
                           this.x,
                           this.G
                        );
                        this.v = true;
                     }
                  }
               }
            }
         }
      }
   }

   private void u(class_746 var1, float var2, class_243 var3) {
      long var4 = System.nanoTime();
      float[] var6 = null;
      float var7 = 0.0F;
      if (this.Y instanceof ClientContract604 var8 && var8.blacklist$emoteWeight() > 0.0F) {
         var6 = var8.blacklist$emoteSample();
         var7 = var8.blacklist$emoteWeight();
      }

      ResourceLoadingSupport326.U(this.E, this.Y.field_53450, this.Y.field_53451, this.Y.field_53328, this.Y.field_53447, this.Y.field_53448, this.G);
      if (var6 != null) {
         ResourceLoadingSupport326.K(this.E, var6, var7);
      }

      this.u.N(this.E, 1.0F - var7);
      if (var6 != null && !this.B) {
         ClientLog.v("PlayerModel", "Banana emote started");
      }

      this.B = (var6 != null);
      float var10 = var6 != null ? this.Y.field_53446 : Feature3DUIModule.n(var1, class_3532.method_17821(var2, var1.field_6220, var1.field_6283), var2);
      ClientSupport635.m(
         this.A,
         this.u.R(),
         (float)(class_3532.method_16436(var2, var1.field_6038, var1.method_23317()) - var3.field_1352),
         (float)(class_3532.method_16436(var2, var1.field_5971, var1.method_23318()) - var3.field_1351),
         (float)(class_3532.method_16436(var2, var1.field_5989, var1.method_23321()) - var3.field_1350),
         (float)Math.toRadians(var10),
         this.x,
         var6,
         var7
      );
      if (this.s.getValue()) {
         this.i = this.i + (System.nanoTime() - var4);
      }
   }

   public void J(class_4587 var1, RenderSystemSupport304 var2) {
      if (this.isEnabled()) {
         if (this.v && this.X$asboolean() && this.M == mc.field_1724 && this.k == mc.field_1687) {
            long var3 = System.nanoTime();

            try {
               if (this.q()) {
                  RenderPipelineSupport817.X(var1, var2, this.A, this.u);
               } else {
                  RenderPipelineSupport491.a(var1, var2, this.H, this.g.X(), this.g.Y().colors());
               }
            } catch (RuntimeException var6) {
               ClientLog.u("PlayerModel", "Submission failed; restoring native body", var6);
               this.setEnabled(false);
            }

            if (this.s.getValue()) {
               this.i = this.i + (System.nanoTime() - var3);
               this.z++;
               if (System.nanoTime() - this.S > 1000000000L) {
                  mc.field_1724
                     .method_7353(
                        class_2561.method_43470(
                           String.format(Locale.ROOT, "%s: %.3f ms CPU/frame", this.n.getValue(), this.i / 1000000.0 / Math.max(1L, this.z))
                        ),
                        true
                     );
                  this.S = System.nanoTime();
                  this.i = this.z = 0L;
               }
            }
         }
      }
   }

   public boolean o(class_10017 var1, class_1306 var2, class_4587 var3) {
      if (this.isEnabled()) {
         if (this.g(var1) && this.v) {
            int var4 = var2 == class_1306.field_6183 ? 1 : 0;
            if (this.q()) {
               float var5 = this.Y instanceof ClientContract604 var6 ? var6.blacklist$emoteWeight() : 0.0F;
               ClientSupport635.e(
                  var3,
                  this.u.R(),
                  this.u.W(((var4) != 0)),
                  ((var4) != 0),
                  this.x,
                  this.G,
                  this.Y.field_53453,
                  var5 > 0.0F ? ((ClientContract604)this.Y).blacklist$emoteSample() : null,
                  var5
               );
               return true;
            } else {
               ClientSupport437.D(var3, RenderPipelineSupport491.S(), ((var4) != 0), this.g.x(((var4) != 0), ClientSupport437.m(((var4) != 0))), this.x, this.G, this.Y.field_53453);
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
