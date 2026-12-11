package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ArmorTrimHiderContract;
import com.blacklist.loader.contracts.ArmorTrimHiderContract.MaterialData;
import java.util.Random;

public final class ArmorTrimHiderKernel implements ArmorTrimHiderContract {
   public static int a;
   public static boolean b;

   @Override
   public MaterialData select(String var1, int var2, int var3) {
      Random var4 = new Random(var1.hashCode());
      return new MaterialData(var4.nextInt(var2), var4.nextInt(var3));
   }
}
