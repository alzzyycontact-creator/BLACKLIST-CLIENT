package com.blacklistclient;

import com.blacklistclient.account.MicrosoftAccounts;
import com.blacklistclient.module.AimAssistModule;
import com.blacklistclient.module.AutoPearlCatchModule;
import com.blacklistclient.module.AutoReconnectModule;
import com.blacklistclient.module.ClickPulseModule;
import com.blacklistclient.module.CustomCrosshairModule;
import com.blacklistclient.module.FreecamModule;
import com.blacklistclient.module.FreelookModule;
import com.blacklistclient.module.LungeSwapModule;
import com.blacklistclient.module.Module;
import com.blacklistclient.module.SwordModelsModule;
import com.blacklistclient.module.WTapModule;
import com.blacklistclient.module.WindChargeHopModule;
import com.blacklistclient.module.WorldMenuModule;
import com.blacklistclient.module.VectorGeometrySupport563;
import com.blacklistclient.update.UpdateRuntime;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_642;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlackListClient implements ClientModInitializer {
   public static final String s = "blacklist-client";
   public static final String z = ResourceLoadingSupport654.v;
   public static final Logger p = LoggerFactory.getLogger("blacklist-client");
   public static boolean q = false;
   private static BlackListClient P;
   private com.blacklistclient.module.ModuleRegistry e;
   private JsonConfigurationSupport624 E;
   private JsonConfigurationSupport797 F;
   private GuiDrawingSupport518 X;
   private class_304 S;
   private class_304 N;
   private final ClientSupport501<Module> Y = new ClientSupport501<>(349);
   private final ClientSupport501<JsonConfigurationSupport496.w> x = new ClientSupport501<>(349);
   private boolean d = false;
   private boolean G = false;
   private volatile boolean V;
   public static final class_11900 J = class_11900.method_74698(class_2960.method_60655("blacklist-client", "main"));
   public static final class_11900 U = class_11900.method_74698(class_2960.method_60655("blacklist-client", "editing"));
   private int r = -1;
   private class_642 Z;
   private String c;
   private final com.blacklistclient.module.ClientSupport580.v O = new com.blacklistclient.module.ClientSupport580.v();

   public void onInitializeClient() {
      P = this;
      p.info("BlackListClient v{} by Alzzyy - loading...", z);
      JsonConfigurationSupport729.b();
      this.e = new com.blacklistclient.module.ModuleRegistry();
      this.e.H();
      this.E = new JsonConfigurationSupport624();
      this.E.J();
      com.blacklistclient.module.ClientSupport580.M(this.E.F().u);
      MicrosoftAccounts.INSTANCE.start(class_310.method_1551());
      UpdateRuntime.start();
      this.F = new JsonConfigurationSupport797(this.E.F().G4);
      this.X = new GuiDrawingSupport518();
      this.X.J();
      GuiDrawingSupport780.T().J();
      VectorGeometrySupport563.k();
      com.blacklistclient.module.VectorGeometrySupport585.T();
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var1 -> {
         this.F.close();
         JsonConfigurationSupport729.N();
         this.V = true;
         this.I();
         this.E.r();
         MicrosoftAccounts.INSTANCE.stop();
         UpdateRuntime.stop();
      });
      RenderPipelineSupport632.e();
      RenderSystemSupport765.f();
      this.S = KeyBindingHelper.registerKeyBinding(new class_304("key.blacklist-client.open_gui", class_307.field_1668, ClientSupport644.m(344), J));
      this.N = KeyBindingHelper.registerKeyBinding(new class_304("key.blacklist-client.open_editor", class_307.field_1668, ClientSupport644.m(-1), U));
      ClientLog.G("Input", "Module shortcuts use ClickGUI/profile keybinds only; legacy Minecraft module shortcuts are ignored");
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var1, var2) -> {
         JsonConfigurationSupport729.K();
         if (!this.V) {
            var2.execute(() -> {
               if (!this.V && (var2.method_1562() == null || var2.method_1562() == var1)) {
                  this.I();
               }
            });
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(this::a);
      p.info("BlackListClient v{} loaded! {} modules registered.", z, this.e.M().size());
      ClientLog.G("Startup", "Press RIGHT SHIFT to open the GUI");
   }

   public void c(boolean var1) {
      if (this.F != null) {
         this.F.O(var1);
      }
   }

   private void p(class_310 var1) {
      if (this.F != null) {
         class_642 var2 = var1.method_1558();
         int var3 = var1.field_1687 != null ? 1 : 0;
         boolean var4 = var1.method_1496();
         String var5 = var2 == null ? null : var2.field_3761;
         int var6 = (var3 != 0 ? 1 : 0) | (var4 ? 2 : 0);
         if (var6 != this.r || var2 != this.Z || !Objects.equals(var5, this.c)) {
            this.r = var6;
            this.Z = var2;
            this.c = var5;
            this.F.z(JsonConfigurationSupport797.z(((var3) != 0), var4, var2 != null && var2.method_52811(), var2 != null && var2.method_2994(), var5));
         }
      }
   }

   private void I() {
      this.Y.e();
      this.x.e();

      for (Module var2 : this.e.M()) {
         var2.suspendForDisconnect();
      }

      this.E.h$asvoid();
   }

   public boolean z(int var1) {
      class_310 var2 = class_310.method_1551();
      class_437 var3 = var2.field_1755;
      int var4 = var2.method_18506() != null ? 1 : 0;
      if (!this.V && this.E != null && var4 == 0 && !WorldMenuModule.V() && com.blacklistclient.module.ClientSupport580.D(var3)) {
         if (!this.O.u(var1, this.E.F().e, System.nanoTime() / 1000000L)) {
            return false;
         }

         this.V(!com.blacklistclient.module.ClientSupport580.l());

         while (var2.field_1690.field_1845.method_1436()) {
         }

         return true;
      } else {
         this.O.u();
         return false;
      }
   }

   public void V(boolean var1) {
      if (var1 != com.blacklistclient.module.ClientSupport580.l()) {
         this.e.x(var1);
         this.E.F().u = var1;
         this.E.g();
         this.Y.e();
         this.x.e();
         class_310 var2 = class_310.method_1551();
         class_437 var3 = var2.field_1755;
         if (!(var3 instanceof class_408) && !(var3 instanceof GuiDrawingSupport697) && !(var3 instanceof BooleanControlSupport699)) {
            WorldMenuModule.H();
         } else {
            var2.method_1507(null);
         }

         if (var1) {
            GuiDrawingSupport780.T().Q();
         } else {
            GuiDrawingSupport780.T().m("Legit mode", false);
         }
      }
   }

   public void g(int var1) {
      GuiDrawingSupport394.Y(var1);
      CustomCrosshairModule.X(var1);
      ClickPulseModule.n(var1);
      int var2 = ClientSupport647.K(var1);
      if (var2 != -1) {
         if (WorldMenuModule.A()) {
            this.Y.h(var2);
            this.x.h(var2);
         } else {
            this.r(var2);
         }
      }
   }

   public void r(int var1) {
      class_310 var2 = class_310.method_1551();
      if (!this.V && var2.field_1724 != null && var2.field_1755 == null && var2.method_18506() == null && var2.method_1569() && !WorldMenuModule.V()) {
         this.Y.D(var1);
         this.x.D(var1);
         LungeSwapModule.T(var1);
         AutoPearlCatchModule.v(var1);
         WindChargeHopModule.J(var1);
         SwordModelsModule var3 = SwordModelsModule.X();
         if (var3 != null) {
            var3.o(var1);
         }
      } else {
         this.Y.h(var1);
         this.x.h(var1);
      }
   }

   private void a(class_310 var1) {
      FreecamModule.H();
      FreelookModule.n();

      for (Module var3 : this.e.M()) {
         var3.validateHeldBind();
      }

      this.e.Z();
      AutoReconnectModule.A(var1);
      AimAssistModule.t$asvoid();
      WTapModule.K();
      GuiDrawingSupport518.c(var1);
      JsonConfigurationSupport729.i(var1);
      MinecraftClientSupport338.m();
      this.p(var1);
      MinecraftClientSupport273.v(var1);
      HttpTransportSupport492.n.x();
      if (var1.field_1755 instanceof class_442) {
         q = true;
      }

      if (!this.G && var1.field_1755 instanceof class_442) {
         this.G = true;
      }

      if (this.G && var1.field_1755 instanceof class_442) {
      }

      this.Y.G();
      long var13 = var1.method_22683().method_4490();

      for (Module var5 : this.e.Y()) {
         int var6 = var5.getKeyBind();
         if (ClientSupport647.A(var6)) {
            this.Y.x(var5, var6, ClientSupport647.m(var13, var6));
         }
      }

      List<com.blacklistclient.module.Module> var14 = this.Y.Y();
      this.x.G();

      for (JsonConfigurationSupport496.w var17 : this.E.F().j.i(this.e.Y())) {
         this.x.x(var17, var17.code(), ClientSupport647.m(var13, var17.code()));
      }

      List<com.blacklistclient.JsonConfigurationSupport496.w> var16 = this.x.Y();
      int var18 = var1.field_1755 == null && var1.method_18506() == null && var1.method_1569() && !WorldMenuModule.V() ? 1 : 0;
      boolean var7 = this.S.method_1436();
      byte var8 = 0;

      while (this.N.method_1436()) {
         var8 = 1;
      }

      if (var1.field_1724 != null) {
         if (var8 != 0 && var18 != 0 && !var7 && var1.field_1687 != null) {
            var1.method_1507(new BooleanControlSupport696(null));
         } else {
            if (!this.d) {
               this.d = true;
               var1.field_1690.method_42454().method_41748(0.0);
               var1.field_1690.method_42448().method_41748(false);
               ClientLog.G("Startup", "Applied BlackList defaults: dynamic FOV off, view bobbing off");
            }

            if (var7) {
               if (var1.field_1755 instanceof GuiDrawingSupport697 var9) {
                  var9.method_25419();
               } else if (var1.field_1755 instanceof BooleanControlSupport699 var10) {
                  var10.method_25419();
               } else if (!WorldMenuModule.H()) {
                  var1.method_1507(BooleanControlSupport699.y(null));
               }
            }

            if (var18 != 0 && !var7 && var1.field_1755 == null) {
               for (Module var21 : var14) {
                  if (var21 instanceof FreecamModule var24 && var24.D()) {
                     if (!var24.I$asboolean()) {
                        continue;
                     }
                  } else if (var21 instanceof FreelookModule var12 && var12.E()) {
                     if (!var12.V()) {
                        continue;
                     }
                  } else if (var21.holdsKeybind()) {
                     if (!var21.activateHeldBind()) {
                        continue;
                     }
                  } else {
                     var21.toggle();
                  }

                  GuiDrawingSupport780.T().m(var21.getDisplayName(), var21.isEnabled());
               }

               for (JsonConfigurationSupport496.w var22 : var16) {
                  z(var22);
               }
            }
         }
      }
   }

   private static void z(JsonConfigurationSupport496.w var0) {
      com.blacklistclient.module.Setting var1 = var0.setting();
      String var2 = var0.module().getDisplayName() + " " + var1.getDisplayName();
      if (!var1.B()) {
         ClientLog.v("Input", "Setting shortcut {} skipped while the setting is hidden", var2);
      } else {
         try {
            if (var1 instanceof com.blacklistclient.module.BooleanSetting var3) {
               var3.h();
               GuiDrawingSupport780.T().m(var2, var3.getValue());
            } else if (var1 instanceof com.blacklistclient.module.ChoiceSetting var4) {
               var4.P();
               GuiDrawingSupport780.T().z(var4.getModeLabel(var4.getValue()), var2, GuiDrawingSupport780.s.R, 2000L);
            }

            ClientLog.v("Input", "Setting shortcut changed {} to {}", var2, var1.getValueAsString());
         } catch (RuntimeException var5) {
            ClientLog.L("Input", "Setting shortcut for {} was rejected: {}", var2, var5.toString());
         }
      }
   }

   public static BlackListClient b() {
      return P;
   }

   public com.blacklistclient.module.ModuleRegistry G() {
      return this.e;
   }

   public JsonConfigurationSupport624 e() {
      return this.E;
   }

   public int V() {
      if (this.S == null) {
         return 344;
      }

      class_306 var1 = KeyBindingHelper.getBoundKeyOf(this.S);

      return switch (var1.method_1442()) {
         case field_1668 -> ClientSupport644.H(var1.method_1444());
         case field_1672 -> ClientSupport647.K(ClientSupport644.I(var1.method_1444()));
         default -> -1;
      };
   }

   public void n(int var1) {
      if (this.S != null && var1 >= -1 && var1 <= 348) {
         this.S.method_1422(ClientSupport647.X(var1) ? class_307.field_1672.method_1447(ClientSupport644.t(ClientSupport647.W(var1))) : class_307.field_1668.method_1447(ClientSupport644.m(var1)));
         this.S.method_23481(false);
         class_304.method_1426();

         while (this.S.method_1436()) {
         }

         class_310.method_1551().field_1690.method_1640();
         ClientLog.G("Input", "ClickUI shortcut changed to {}", this.S.method_16007().getString());
      }
   }
}
