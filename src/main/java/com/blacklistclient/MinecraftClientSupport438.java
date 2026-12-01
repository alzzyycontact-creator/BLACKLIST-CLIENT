package com.blacklistclient;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_9209;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public class MinecraftClientSupport438 {
   private static final MinecraftClientSupport438 S = new MinecraftClientSupport438();
   public boolean p;

   private MinecraftClientSupport438() {
   }

   public static MinecraftClientSupport438 B$ashs() {
      return S;
   }

   public void H() {
      MinecraftClientSupport616.i().A$asvoid();
   }

   public void K() {
      MinecraftClientSupport616.i().P();
   }

   public void v() {
      MinecraftClientSupport616.i().clearQueue();
   }

   public String B$asString() {
      return MinecraftClientSupport616.i().pendingLabel();
   }

   public void u(class_310 var1) {
      if (var1 != null && var1.field_1687 != null) {
         for (class_1297 var3 : var1.field_1687.method_18112()) {
            if (var3 instanceof class_1542 var4) {
               class_1799 var5 = var4.method_6983();
               class_9209 var6 = (class_9209)var5.method_58694(class_9334.field_49646);
               int var7 = MinecraftClientSupport616.i().c(var6);
               boolean var8 = var5.method_31574(class_1802.field_8791);
               if (!this.p && var7 > 0 || var8) {
                  String var9 = var8 ? "Wither Skull (Lose)" : Integer.toString(var7);
                  VectorGeometrySupport816.M(var1, VectorGeometrySupport440.Type_q.C, "Odd/Even", var4, var9, var9, this.p);
               }
            }
         }
      }

      if (!this.p) {
         MinecraftClientSupport616.i().clearQueue();
      } else {
         MinecraftClientSupport616.i().tick(var1);
      }
   }
}
