package com.blacklist.loader.contracts;

public interface AutoToolContract {
   boolean better(AutoToolContract.SpeedData var1, AutoToolContract.SpeedData var2, String var3);

   public record SpeedData(float speed, boolean correct, int fortune, int silkTouch, double durability) {
   }
}
