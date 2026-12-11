package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.FakeLootDropContract;
import java.util.Map;

public final class FakeLootDropKernel implements FakeLootDropContract {
   private volatile Map<Integer, Integer> X = Map.of();
   public static int b;
   public static boolean k;

   @Override
   public void configure(Map<Integer, Integer> var1) {
      this.X = Map.copyOf(var1);
   }

   @Override
   public int target(int var1) {
      return this.X.getOrDefault(var1, var1);
   }
}
