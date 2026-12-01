package com.blacklistclient.module;

import com.blacklistclient.BooleanControlSupport522;
import com.blacklistclient.ClientLog;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_238;

public class ItemESPModule extends Module {
   private final NumericSetting Y = this.addSetting(new NumericSetting("Range", "Max render range", 48.0, 8.0, 128.0, 8.0));
   private final NumericSetting s = this.addSetting(new NumericSetting("Max Items", "Nearest drops drawn", 128.0, 16.0, 512.0, 16.0));
   private final ChoiceSetting V = this.addSetting(new ChoiceSetting("Mode", "Drop highlight style", "Corners", "Box", "Corners", "Filled"));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("XP Orbs", "Include experience orbs", false));
   private final BooleanSetting b = this.addSetting(new BooleanSetting("Labels", "Item name, count and distance within 24 blocks", true));
   private final BooleanControlSupport522 B = new BooleanControlSupport522(var1 -> this.addSetting(var1));

   public ItemESPModule() {
      super("ItemESP", "Highlight dropped items and experience orbs", Category.RENDER, -1);
      this.B.N(() -> true, () -> true, () -> true, () -> this.V.G("Filled"));
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)var1 -> this.u());
   }

   private void u() {
      if (this.isEnabled()) {
         if (this.isOperational() && this.isInGame()) {
            float var1 = mc.method_61966().method_60637(false);

            try {
               int var2 = 0;

               for (class_1297 var4 : BooleanControlSupport522.Q(
                  mc.field_1687.method_18112(),
                  mc.field_1724,
                  this.Y.getValue(),
                  this.s.getValue().intValue(),
                  var1x -> var1x instanceof class_1542 || this.z.getValue() && var1x instanceof class_1303
               )) {
                  double var5 = mc.field_1724.method_5739(var4);
                  int var7 = this.B.C(var4 instanceof class_1542 ? -3627265 : -7677757, var5, this.Y.getValue(), 1.0, var4.method_5628());
                  class_238 var8 = BooleanControlSupport522.F(var4, var1);
                  this.B.X(var8, this.V.getValue(), var7);
                  if (this.b.getValue() && var5 <= 24.0 && var4 instanceof class_1542 var9 && var2++ < 24) {
                     class_1799 var10 = var9.method_6983();
                     this.B
                        .n(
                           var8.method_1005().method_1031(0.0, var8.method_17940() * 0.5 + 0.18, 0.0),
                           var10.method_7964().getString() + " ×" + var10.method_7947() + " · " + (int)var5 + "m",
                           var7
                        );
                  }
               }
            } catch (RuntimeException var11) {
               ClientLog.O("ESP", "Item overlay failed", var11);
            }
         }
      }
   }

   public List<Setting<?>> U() {
      return List.of(this.V, this.Y, this.z, this.b);
   }

   public List<Setting<?>> D() {
      ArrayList var1 = new ArrayList<>(this.B.v());
      var1.addAll(this.B.P());
      var1.addAll(this.B.t$asList());
      return List.copyOf(var1);
   }

   public List<Setting<?>> d() {
      return List.of(this.s);
   }
}
