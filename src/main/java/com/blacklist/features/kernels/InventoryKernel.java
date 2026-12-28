package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.InventoryContract;

public final class InventoryKernel implements InventoryContract {
   private static final int l = 36;
   private static final int k = 2;
   private static final int a = 6;
   public static int b;
   public static boolean X;

   @Override
   public int sourceSlot(int var1) {
      return 9 + var1;
   }

   @Override
   public float x(int var1) {
      return 6 + var1 % 9 * 38;
   }

   @Override
   public float y(int var1) {
      return 6 + var1 / 9 * 38;
   }

   @Override
   public float width() {
      return 352.0F;
   }

   @Override
   public float height(boolean var1, boolean var2) {
      return var1 && var2 ? 0.0F : 124.0F;
   }

   @Override
   public float durability(int var1, int var2) {
      return 1.0F - (float)var1 / Math.max(1, var2);
   }
}
