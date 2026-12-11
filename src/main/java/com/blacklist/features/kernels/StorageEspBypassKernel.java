package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StorageEspBypassContract;

public final class StorageEspBypassKernel implements StorageEspBypassContract {
   public static int a;

   @Override
   public int color(String var1) {
      return switch (var1) {
         case "minecraft:chest", "minecraft:trapped_chest", "minecraft:barrel" -> -18355;
         case "minecraft:ender_chest" -> -11481180;
         case "minecraft:spawner" -> -1346221;
         default -> var1.startsWith("minecraft:") && var1.endsWith("shulker_box") ? -4879617 : 0;
      };
   }
}
