package com.blacklist.basefinding;

import java.util.BitSet;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunction.UnblendedNoisePos;
import net.minecraft.world.gen.noise.NoiseConfig;

public final class SeedCaves {
   public static final int CELL = 4;
   private static volatile WrapperLookup lookup;
   private final DensityFunction density;
   private final DensityFunction surface;
   public final long seed;

   private SeedCaves(long seed, NoiseConfig state) {
      this.seed = seed;
      this.density = state.getNoiseRouter().finalDensity();
      this.surface = state.getNoiseRouter().preliminarySurfaceLevel();
   }

   public static SeedCaves create(long seed) {
      WrapperLookup provider = lookup;
      if (provider == null) {
         lookup = provider = BuiltinRegistries.createWrapperLookup();
      }

      return new SeedCaves(seed, NoiseConfig.create(provider, ChunkGeneratorSettings.OVERWORLD, seed));
   }

   public static Long parseSeed(String text) {
      String s = text == null ? "" : text.trim();
      if (s.isEmpty()) {
         return null;
      } else {
         try {
            return Long.parseLong(s);
         } catch (NumberFormatException var3) {
            return (long)s.hashCode();
         }
      }
   }

   public int surfaceY(int x, int z) {
      return (int)Math.floor(this.surface.sample(new UnblendedNoisePos(x, 0, z)));
   }

   public double density(int x, int y, int z) {
      return this.density.sample(new UnblendedNoisePos(x, y, z));
   }

   public boolean air(int x, int y, int z) {
      return this.density.sample(new UnblendedNoisePos(x, y, z)) < 0.0;
   }

   public BitSet chunk(int chunkX, int chunkZ, int minY, int maxY, int cover) {
      int bx = chunkX << 4;
      int bz = chunkZ << 4;
      int layers = Math.max(0, (maxY - minY) / 4 + 1);
      BitSet cells = new BitSet(layers * 16);

      for (int cx = 0; cx < 4; cx++) {
         for (int cz = 0; cz < 4; cz++) {
            int x = bx + cx * 4 + 2;
            int z = bz + cz * 4 + 2;
            int top = Math.min(maxY, this.surfaceY(x, z) - cover);

            for (int cy = 0; cy < layers; cy++) {
               int y = minY + cy * 4;
               if (y + 4 > top) {
                  break;
               }

               if (Thread.currentThread().isInterrupted()) {
                  return cells;
               }

               if (this.air(x, y + 2, z)) {
                  cells.set((cy * 4 + cz) * 4 + cx);
               }
            }
         }
      }

      return cells;
   }
}
