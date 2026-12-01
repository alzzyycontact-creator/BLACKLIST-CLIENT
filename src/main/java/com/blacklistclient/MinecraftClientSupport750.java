package com.blacklistclient;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class MinecraftClientSupport750 {
   private static final MinecraftClientSupport750 C = new MinecraftClientSupport750();
   public boolean V;

   private MinecraftClientSupport750() {
   }

   public static MinecraftClientSupport750 D() {
      return C;
   }

   public void T(int var1) {
      ClientSupport630.f().queueForce(var1);
   }

   public void G(int... var1) {
      ClientSupport630.f().queueForceSequence(var1);
   }

   public void T$asvoid() {
      ClientSupport630.f().clearQueue();
   }

   public boolean G() {
      return ClientSupport630.f().getPendingValue() != -1;
   }

   public int T$asint() {
      return ClientSupport630.f().getPendingValue();
   }

   public String Y() {
      return ClientSupport630.f().pendingLabel();
   }

   public void A(class_310 var1) {
      if (!this.V) {
         ClientSupport630.f().clearQueue();
         if (ClientSupport630.f().isSwapActive()) {
            ClientSupport630.f().tick(var1);
         }
      } else {
         ClientSupport630.f().tick(var1);
      }
   }
}
