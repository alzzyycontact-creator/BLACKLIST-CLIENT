package com.blacklist.basefinding;

public final class ScanBudget {
   private static long deadline;

   private ScanBudget() {
   }

   public static void beginTick() {
      deadline = 0L;
   }

   public static boolean exhausted() {
      long now = System.nanoTime();
      if (deadline == 0L) {
         deadline = now + 3000000L;
      }

      return now >= deadline;
   }
}
