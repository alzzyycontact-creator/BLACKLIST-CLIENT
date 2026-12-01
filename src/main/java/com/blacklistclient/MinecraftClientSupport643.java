package com.blacklistclient;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class MinecraftClientSupport643 {
   private static final MinecraftClientSupport643 V = new MinecraftClientSupport643();
   public boolean e;

   private MinecraftClientSupport643() {
   }

   public static MinecraftClientSupport643 j() {
      return V;
   }

   public void K(int var1) {
      MinecraftClientSupport625.Y().queueForce(var1);
   }

   public void A(int... var1) {
      MinecraftClientSupport625.Y().queueForceSequence(var1);
   }

   public void a() {
      MinecraftClientSupport625.Y().clearQueue();
   }

   public boolean p() {
      return MinecraftClientSupport625.Y().getPendingValue() != -1;
   }

   public int c() {
      return MinecraftClientSupport625.Y().getPendingValue();
   }

   public String r() {
      return MinecraftClientSupport625.Y().pendingLabel();
   }

   public void F(class_310 var1) {
      if (!this.e) {
         MinecraftClientSupport625.Y().clearQueue();
      } else {
         MinecraftClientSupport625.Y().tick(var1);
      }
   }
}
