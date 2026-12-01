package com.blacklistclient;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ClientSupport481 {
   private static final ClientSupport481 o = new ClientSupport481();
   public boolean W;

   private ClientSupport481() {
   }

   public static ClientSupport481 g() {
      return o;
   }
}
