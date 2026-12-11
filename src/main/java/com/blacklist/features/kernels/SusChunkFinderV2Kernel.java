package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.StorageEspBypassContract;

public final class SusChunkFinderV2Kernel implements StorageEspBypassContract {
   public static int a;

   @Override
   public int color(String var1) {
      return switch (var1) {
         case "minecraft:amethyst_cluster" -> -4879617;
         case "minecraft:cocoa", "minecraft:bee_nest", "minecraft:beehive", "minecraft:kelp", "minecraft:bamboo", "minecraft:vine", "minecraft:cave_vines", "minecraft:cave_vines_plant" -> -9184870;
         default -> 0;
      };
   }
}
