package com.blacklist.basefinding;

/** Cooperative client-thread scan slices. A slice begins on the first budget check,
 * not at tick entry (ordinary game work must not consume the scanning allowance).
 * Callers must preserve cursors when yielding; a budget is not a hard preemption.
 */
public final class ScanBudget {
   static final long TICK_NANOS = 3_000_000L;
   private static long allowance = TICK_NANOS;
   private static long started;
   private static boolean running;

   private ScanBudget() {}

   public static void beginTick() {
      allowance = TICK_NANOS;
      running = false;
   }

   /** Independent equal shares prevent an early scanner from starving later scanners.
    * Unused shares are deliberately not redistributed. */
   public static void beginModule(int activeScanners) {
      allowance = TICK_NANOS / Math.max(1, activeScanners);
      running = false;
   }

   public static boolean exhausted() {
      return exhaustedAt(System.nanoTime());
   }

   static boolean exhaustedAt(long now) {
      if (!running) {
         started = now;
         running = true;
      }
      return now - started >= allowance;
   }
}
