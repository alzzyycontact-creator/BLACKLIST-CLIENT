package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.DiscordPresenceContract;

public final class DiscordPresenceKernel implements DiscordPresenceContract {
   public static int a;
   public static boolean b;

   @Override
   public String detail(String var1, String var2) {
      return var2 == null ? var1 : "Config " + var2 + " · " + var1;
   }

   @Override
   public String location(boolean var1, boolean var2, String var3) {
      if (!var1) {
         return "In the menus";
      } else if (var2) {
         return "Singleplayer";
      } else {
         return var3 == null ? "Multiplayer" : "On " + var3;
      }
   }
}
