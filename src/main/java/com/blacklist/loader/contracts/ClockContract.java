package com.blacklist.loader.contracts;

import java.time.LocalTime;

public interface ClockContract {
   String text(ClockContract.FpsData var1);

   default String unit(ClockContract.FpsData var1) {
      return "";
   }

   default void click(long var1) {
   }

   default void timeUpdate(long var1) {
   }

   default void tickPosition(double var1, double var3) {
   }

   default void resetWorld() {
   }

   public record FpsData(int fps, LocalTime localTime, int x, int y, int z, float yaw, int ping, long nanoTime) {
   }
}
